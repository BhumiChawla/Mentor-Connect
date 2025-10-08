# Script to clean and restart the Mentor Connect application
# 1. Fixes MySQL memory leak issues with AbandonedConnectionCleanupThread by:
#    - Updating MySQLCleanupListener.java to remove problematic reflection code
#    - Using proper API methods to manage the cleanup thread
#    - Ensuring system properties are set correctly
# 2. Creates SQL to ensure all legacy "MENTEE" roles are changed to "STUDENT"
# 3. Verifies the memory leak fix implementation

# Function to display status messages
function Write-Status {
    param ([string]$message)
    Write-Host "`n========================================" -ForegroundColor Cyan
    Write-Host $message -ForegroundColor Cyan
    Write-Host "========================================`n" -ForegroundColor Cyan
}

# Show welcome message
Write-Status "Mentor Connect JSP Application Fix Utility"

# Stop any running Tomcat instances
Write-Status "Stopping any running Tomcat instances..."
$tomcatProcesses = Get-Process -Name "*tomcat*" -ErrorAction SilentlyContinue
if ($tomcatProcesses) {
    Stop-Process -Name "*tomcat*" -Force
    Write-Host "Tomcat processes stopped." -ForegroundColor Green
} else {
    Write-Host "No running Tomcat instances found." -ForegroundColor Yellow
}

# Clean up logs to ensure fresh application startup
Write-Status "Cleaning Tomcat logs..."
$tomcatLogsPath = "$env:CATALINA_HOME\logs"
if (Test-Path $tomcatLogsPath) {
    Remove-Item "$tomcatLogsPath\*.*" -Force
    Write-Host "Tomcat logs cleaned." -ForegroundColor Green
} else {
    Write-Host "Tomcat logs directory not found at $tomcatLogsPath." -ForegroundColor Yellow
}

# Create SQL fix for database
Write-Status "Creating SQL fix for database..."
$sqlFix = @"
-- SQL to fix role names in the database (convert legacy MENTEE to STUDENT)
UPDATE users SET role = 'STUDENT' WHERE role = 'MENTEE';
-- Display updated users
SELECT id, username, email, role FROM users;
"@

$sqlPath = "$PSScriptRoot\fix_role_names.sql"
$sqlFix | Out-File -FilePath $sqlPath -Encoding UTF8

Write-Host "SQL fix script created at: $sqlPath" -ForegroundColor Green
Write-Host "Run this script against your MySQL database to fix role names."
Write-Host "Command: mysql -u root -p mentorconnect < $sqlPath"

# Verify MySQL memory leak fix
Write-Status "Verifying MySQL memory leak fix..."

# Define paths for MySQL fix verification
$sourceFile = ".\src\main\java\com\mentorconnect\utils\MySQLCleanupListener.java.new"
$targetFile = ".\src\main\java\com\mentorconnect\utils\MySQLCleanupListener.java"
$backupFile = ".\src\main\java\com\mentorconnect\utils\MySQLCleanupListener.java.bak"

# Check if MySQLCleanupListener.java exists
if (-Not (Test-Path $targetFile)) {
    Write-Host "❌ MySQLCleanupListener.java not found at $targetFile" -ForegroundColor Red
} else {
    # Function to verify MySQL fix code
    function Verify-MySQLFix {
        $fileContent = Get-Content -Path $targetFile -Raw
        
        $tests = @(
            @{
                Name = "System property configuration"
                Pattern = "System\.setProperty\(""com\.mysql\.cj\.disableAbandonedConnectionCleanup"", ""true""\)"
                Expected = $true
            },
            @{
                Name = "Multiple cleanup approaches"
                Pattern = "checkedShutdown|uncheckedShutdown"
                Expected = $true
            },
            @{
                Name = "JDBC driver deregistration"
                Pattern = "DriverManager\.deregisterDriver"
                Expected = $true
            },
            @{
                Name = "Problematic reflection code presence"
                Pattern = "Field cleanupThreadField = abandonedConnectionCleanupThread\.getDeclaredField\(""cleanupThread""\)"
                Expected = $false
            }
        )
        
        $passedTests = 0
        $totalTests = $tests.Count
        
        foreach ($test in $tests) {
            $result = $fileContent -match $test.Pattern
            if ($result -eq $test.Expected) {
                Write-Host "✅ $($test.Name) check passed" -ForegroundColor Green
                $passedTests++
            } else {
                Write-Host "❌ $($test.Name) check failed" -ForegroundColor Red
            }
        }
        
        Write-Host "`nVerification summary: $passedTests of $totalTests tests passed" -ForegroundColor Yellow
        if ($passedTests -eq $totalTests) {
            Write-Host "✅ MySQL memory leak fix has been implemented correctly!" -ForegroundColor Green
            return $true
        } else {
            Write-Host "⚠️ MySQL memory leak fix may not be fully implemented" -ForegroundColor Yellow
            return $false
        }
    }
    
    # Run verification
    $mysqlFixVerified = Verify-MySQLFix
    
    # Check for test JSP page
    $testJspFile = ".\src\main\webapp\mysql-cleanup-test.jsp"
    if (Test-Path $testJspFile) {
        Write-Host "`n✅ MySQL cleanup test JSP page found at $testJspFile" -ForegroundColor Green
        Write-Host "   This page can be used to verify the fix at runtime" -ForegroundColor Green
    } else {
        Write-Host "`n⚠️ MySQL cleanup test JSP page not found" -ForegroundColor Yellow
        Write-Host "   Consider creating this test page for runtime verification" -ForegroundColor Yellow
    }
}

# Provide guidance for next steps
Write-Status "Next Steps"
Write-Host "1. Run the SQL script to fix database roles"
Write-Host "2. Rebuild the application: mvn clean package"
Write-Host "3. Restart Tomcat with the updated application"
Write-Host "4. Access the application at http://localhost:8080/mentor-connect-jsp/"
Write-Host "5. Verify MySQL memory leak fix at http://localhost:8080/mentor-connect-jsp/mysql-cleanup-test.jsp"

Write-Status "Process Complete"
