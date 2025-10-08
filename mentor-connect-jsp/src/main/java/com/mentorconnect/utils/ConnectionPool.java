package com.mentorconnect.utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.logging.Logger;


public class ConnectionPool {
    private static final Logger logger = Logger.getLogger(ConnectionPool.class.getName());

    private static final String DB_URL = "jdbc:mysql://localhost:3306/mentorconnect?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&disableAbandonedConnectionCleanup=true";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "Chandigarh1436@";

    private static ConnectionPool instance;

    private final int maxConnections;
    private final int initialConnections;
    private final long connectionTimeout;
    private final long validationTimeout;
    private final long maxIdleTime;

    private final List<PooledConnection> availableConnections;
    private final List<PooledConnection> usedConnections;
    private final Semaphore connectionSemaphore;

    private volatile boolean shutdownRequested = false;
    private Thread validatorThread;
    
    
    private ConnectionPool(int initialConnections, int maxConnections, long connectionTimeout, 
                          long validationTimeout, long maxIdleTime) {
        this.initialConnections = initialConnections;
        this.maxConnections = maxConnections;
        this.connectionTimeout = connectionTimeout;
        this.validationTimeout = validationTimeout;
        this.maxIdleTime = maxIdleTime;
        
        this.availableConnections = new ArrayList<>();
        this.usedConnections = new ArrayList<>();
        this.connectionSemaphore = new Semaphore(maxConnections, true);

        initializePool();

        startValidationThread();
    }
    
    
    private void initializePool() {
        try {

            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
                logger.info("MySQL JDBC Driver registered successfully");
            } catch (ClassNotFoundException e) {
                logger.log(Level.SEVERE, "MySQL JDBC Driver not found", e);
                throw new SQLException("MySQL JDBC Driver not found", e);
            }

            for (int i = 0; i < initialConnections; i++) {
                Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
                availableConnections.add(new PooledConnection(conn));
            }
            
            logger.info("Connection pool initialized with " + initialConnections + " connections");
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Failed to initialize connection pool", e);
        }
    }
    
    
    private void startValidationThread() {
        validatorThread = new Thread(() -> {
            logger.info("Connection validator thread started");
            
            while (!shutdownRequested) {
                try {

                    Thread.sleep(60000);
                    
                    synchronized (this) {

                        List<PooledConnection> invalidConnections = new ArrayList<>();
                        
                        for (PooledConnection conn : availableConnections) {
                            if (!conn.isValid() || conn.isIdle(maxIdleTime)) {
                                invalidConnections.add(conn);
                            }
                        }

                        for (PooledConnection conn : invalidConnections) {
                            availableConnections.remove(conn);
                            conn.reallyClose();
                            logger.fine("Removed invalid or idle connection from pool");
                        }
                    }
                } catch (InterruptedException e) {
                    if (shutdownRequested) {
                        logger.info("Connection validator thread interrupted for shutdown");
                    } else {
                        logger.log(Level.WARNING, "Connection validator thread interrupted", e);
                    }
                    Thread.currentThread().interrupt();
                    break;
                } catch (Exception e) {
                    logger.log(Level.WARNING, "Error in connection validator thread", e);
                }
            }
            
            logger.info("Connection validator thread stopped");
        });
        
        validatorThread.setDaemon(true);
        validatorThread.setName("connection-pool-validator");
        validatorThread.start();
    }
    
    
    public static synchronized ConnectionPool getInstance() {
        if (instance == null) {

            instance = new ConnectionPool(5, 20, 30000, 5000, 600000);
        }
        return instance;
    }
    
    
    public synchronized Connection getConnection() throws SQLException {
        try {

            if (!connectionSemaphore.tryAcquire(connectionTimeout, TimeUnit.MILLISECONDS)) {
                throw new SQLException("Timeout waiting for connection");
            }
            
            PooledConnection conn = null;

            if (!availableConnections.isEmpty()) {
                conn = availableConnections.remove(availableConnections.size() - 1);

                if (!conn.isValid()) {
                    conn.reallyClose();
                    conn = null;
                }
            }

            if (conn == null) {
                Connection rawConn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
                conn = new PooledConnection(rawConn);
            }

            usedConnections.add(conn);
            
            return conn;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new SQLException("Interrupted while waiting for connection", e);
        }
    }
    
    
    private synchronized void releaseConnection(PooledConnection conn) {

        usedConnections.remove(conn);

        if (conn.isValid() && !shutdownRequested) {
            availableConnections.add(conn);
        } else {
            conn.reallyClose();
        }

        connectionSemaphore.release();
    }
    
    
    public synchronized void shutdown() {
        logger.info("Shutting down connection pool");
        shutdownRequested = true;

        if (validatorThread != null) {
            validatorThread.interrupt();
        }

        for (PooledConnection conn : availableConnections) {
            conn.reallyClose();
        }
        availableConnections.clear();
        
        for (PooledConnection conn : usedConnections) {
            conn.reallyClose();
        }
        usedConnections.clear();

        instance = null;
        
        logger.info("Connection pool shutdown complete");
    }
    
    
    public synchronized int getAvailableConnectionCount() {
        return availableConnections.size();
    }
    
    
    public synchronized int getUsedConnectionCount() {
        return usedConnections.size();
    }
    
    
    private class PooledConnection implements java.sql.Connection {
        private final Connection realConnection;
        private final long creationTime;
        private volatile long lastUsedTime;
        private volatile boolean closed = false;
        
        public PooledConnection(Connection realConnection) {
            this.realConnection = realConnection;
            this.creationTime = System.currentTimeMillis();
            this.lastUsedTime = creationTime;
        }
        
        
        public boolean isValid() {
            try {
                return !closed && realConnection != null && !realConnection.isClosed() && 
                       realConnection.isValid((int)(validationTimeout / 1000));
            } catch (SQLException e) {
                return false;
            }
        }
        
        
        public boolean isIdle(long maxIdle) {
            return (System.currentTimeMillis() - lastUsedTime) > maxIdle;
        }
        
        
        private void updateLastUsedTime() {
            lastUsedTime = System.currentTimeMillis();
        }
        
        
        public void reallyClose() {
            if (!closed) {
                closed = true;
                try {
                    if (realConnection != null && !realConnection.isClosed()) {
                        realConnection.close();
                    }
                } catch (SQLException e) {
                    logger.log(Level.WARNING, "Error closing real connection", e);
                }
            }
        }

        
        @Override
        public void close() throws SQLException {
            if (!closed) {

                releaseConnection(this);
            }
        }


        
        @Override
        public boolean isWrapperFor(Class<?> iface) throws SQLException {
            updateLastUsedTime();
            return realConnection.isWrapperFor(iface);
        }

        @Override
        public <T> T unwrap(Class<T> iface) throws SQLException {
            updateLastUsedTime();
            return realConnection.unwrap(iface);
        }

        @Override
        public void abort(java.util.concurrent.Executor executor) throws SQLException {
            updateLastUsedTime();
            realConnection.abort(executor);
        }

        @Override
        public void commit() throws SQLException {
            updateLastUsedTime();
            realConnection.commit();
        }

        @Override
        public java.sql.Array createArrayOf(String typeName, Object[] elements) throws SQLException {
            updateLastUsedTime();
            return realConnection.createArrayOf(typeName, elements);
        }

        @Override
        public java.sql.Blob createBlob() throws SQLException {
            updateLastUsedTime();
            return realConnection.createBlob();
        }

        @Override
        public java.sql.Clob createClob() throws SQLException {
            updateLastUsedTime();
            return realConnection.createClob();
        }

        @Override
        public java.sql.NClob createNClob() throws SQLException {
            updateLastUsedTime();
            return realConnection.createNClob();
        }

        @Override
        public java.sql.SQLXML createSQLXML() throws SQLException {
            updateLastUsedTime();
            return realConnection.createSQLXML();
        }

        @Override
        public java.sql.Statement createStatement() throws SQLException {
            updateLastUsedTime();
            return realConnection.createStatement();
        }

        @Override
        public java.sql.Statement createStatement(int resultSetType, int resultSetConcurrency) throws SQLException {
            updateLastUsedTime();
            return realConnection.createStatement(resultSetType, resultSetConcurrency);
        }

        @Override
        public java.sql.Statement createStatement(int resultSetType, int resultSetConcurrency, int resultSetHoldability) throws SQLException {
            updateLastUsedTime();
            return realConnection.createStatement(resultSetType, resultSetConcurrency, resultSetHoldability);
        }

        @Override
        public java.sql.Struct createStruct(String typeName, Object[] attributes) throws SQLException {
            updateLastUsedTime();
            return realConnection.createStruct(typeName, attributes);
        }

        @Override
        public boolean getAutoCommit() throws SQLException {
            updateLastUsedTime();
            return realConnection.getAutoCommit();
        }

        @Override
        public String getCatalog() throws SQLException {
            updateLastUsedTime();
            return realConnection.getCatalog();
        }

        @Override
        public java.util.Properties getClientInfo() throws SQLException {
            updateLastUsedTime();
            return realConnection.getClientInfo();
        }

        @Override
        public String getClientInfo(String name) throws SQLException {
            updateLastUsedTime();
            return realConnection.getClientInfo(name);
        }

        @Override
        public int getHoldability() throws SQLException {
            updateLastUsedTime();
            return realConnection.getHoldability();
        }

        @Override
        public java.sql.DatabaseMetaData getMetaData() throws SQLException {
            updateLastUsedTime();
            return realConnection.getMetaData();
        }

        @Override
        public int getNetworkTimeout() throws SQLException {
            updateLastUsedTime();
            return realConnection.getNetworkTimeout();
        }

        @Override
        public String getSchema() throws SQLException {
            updateLastUsedTime();
            return realConnection.getSchema();
        }

        @Override
        public int getTransactionIsolation() throws SQLException {
            updateLastUsedTime();
            return realConnection.getTransactionIsolation();
        }

        @Override
        public java.util.Map<String, Class<?>> getTypeMap() throws SQLException {
            updateLastUsedTime();
            return realConnection.getTypeMap();
        }

        @Override
        public java.sql.SQLWarning getWarnings() throws SQLException {
            updateLastUsedTime();
            return realConnection.getWarnings();
        }

        @Override
        public boolean isClosed() throws SQLException {
            return closed || realConnection.isClosed();
        }

        @Override
        public boolean isReadOnly() throws SQLException {
            updateLastUsedTime();
            return realConnection.isReadOnly();
        }

        @Override
        public boolean isValid(int timeout) throws SQLException {
            updateLastUsedTime();
            return realConnection.isValid(timeout);
        }

        @Override
        public String nativeSQL(String sql) throws SQLException {
            updateLastUsedTime();
            return realConnection.nativeSQL(sql);
        }

        @Override
        public java.sql.CallableStatement prepareCall(String sql) throws SQLException {
            updateLastUsedTime();
            return realConnection.prepareCall(sql);
        }

        @Override
        public java.sql.CallableStatement prepareCall(String sql, int resultSetType, int resultSetConcurrency) throws SQLException {
            updateLastUsedTime();
            return realConnection.prepareCall(sql, resultSetType, resultSetConcurrency);
        }

        @Override
        public java.sql.CallableStatement prepareCall(String sql, int resultSetType, int resultSetConcurrency, int resultSetHoldability) throws SQLException {
            updateLastUsedTime();
            return realConnection.prepareCall(sql, resultSetType, resultSetConcurrency, resultSetHoldability);
        }

        @Override
        public java.sql.PreparedStatement prepareStatement(String sql) throws SQLException {
            updateLastUsedTime();
            return realConnection.prepareStatement(sql);
        }

        @Override
        public java.sql.PreparedStatement prepareStatement(String sql, int autoGeneratedKeys) throws SQLException {
            updateLastUsedTime();
            return realConnection.prepareStatement(sql, autoGeneratedKeys);
        }

        @Override
        public java.sql.PreparedStatement prepareStatement(String sql, int[] columnIndexes) throws SQLException {
            updateLastUsedTime();
            return realConnection.prepareStatement(sql, columnIndexes);
        }

        @Override
        public java.sql.PreparedStatement prepareStatement(String sql, String[] columnNames) throws SQLException {
            updateLastUsedTime();
            return realConnection.prepareStatement(sql, columnNames);
        }

        @Override
        public java.sql.PreparedStatement prepareStatement(String sql, int resultSetType, int resultSetConcurrency) throws SQLException {
            updateLastUsedTime();
            return realConnection.prepareStatement(sql, resultSetType, resultSetConcurrency);
        }

        @Override
        public java.sql.PreparedStatement prepareStatement(String sql, int resultSetType, int resultSetConcurrency, int resultSetHoldability) throws SQLException {
            updateLastUsedTime();
            return realConnection.prepareStatement(sql, resultSetType, resultSetConcurrency, resultSetHoldability);
        }

        @Override
        public void releaseSavepoint(java.sql.Savepoint savepoint) throws SQLException {
            updateLastUsedTime();
            realConnection.releaseSavepoint(savepoint);
        }

        @Override
        public void rollback() throws SQLException {
            updateLastUsedTime();
            realConnection.rollback();
        }

        @Override
        public void rollback(java.sql.Savepoint savepoint) throws SQLException {
            updateLastUsedTime();
            realConnection.rollback(savepoint);
        }

        @Override
        public void setAutoCommit(boolean autoCommit) throws SQLException {
            updateLastUsedTime();
            realConnection.setAutoCommit(autoCommit);
        }

        @Override
        public void setCatalog(String catalog) throws SQLException {
            updateLastUsedTime();
            realConnection.setCatalog(catalog);
        }

        @Override
        public void setClientInfo(java.util.Properties properties) throws java.sql.SQLClientInfoException {
            updateLastUsedTime();
            realConnection.setClientInfo(properties);
        }

        @Override
        public void setClientInfo(String name, String value) throws java.sql.SQLClientInfoException {
            updateLastUsedTime();
            realConnection.setClientInfo(name, value);
        }

        @Override
        public void setHoldability(int holdability) throws SQLException {
            updateLastUsedTime();
            realConnection.setHoldability(holdability);
        }

        @Override
        public void setNetworkTimeout(java.util.concurrent.Executor executor, int milliseconds) throws SQLException {
            updateLastUsedTime();
            realConnection.setNetworkTimeout(executor, milliseconds);
        }

        @Override
        public void setReadOnly(boolean readOnly) throws SQLException {
            updateLastUsedTime();
            realConnection.setReadOnly(readOnly);
        }

        @Override
        public java.sql.Savepoint setSavepoint() throws SQLException {
            updateLastUsedTime();
            return realConnection.setSavepoint();
        }

        @Override
        public java.sql.Savepoint setSavepoint(String name) throws SQLException {
            updateLastUsedTime();
            return realConnection.setSavepoint(name);
        }

        @Override
        public void setSchema(String schema) throws SQLException {
            updateLastUsedTime();
            realConnection.setSchema(schema);
        }

        @Override
        public void setTransactionIsolation(int level) throws SQLException {
            updateLastUsedTime();
            realConnection.setTransactionIsolation(level);
        }

        @Override
        public void setTypeMap(java.util.Map<String, Class<?>> map) throws SQLException {
            updateLastUsedTime();
            realConnection.setTypeMap(map);
        }

        @Override
        public void clearWarnings() throws SQLException {
            updateLastUsedTime();
            realConnection.clearWarnings();
        }
    }
}


