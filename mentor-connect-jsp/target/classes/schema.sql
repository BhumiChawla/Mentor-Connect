CREATE DATABASE IF NOT EXISTS mentorconnect;
USE mentorconnect;

CREATE TABLE IF NOT EXISTS users (
    id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    role VARCHAR(20) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS mentors (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL,
    image_url VARCHAR(255),
    rating DECIMAL(3,2) DEFAULT 0.0,
    availability VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS mentor_skills (
    id INT PRIMARY KEY AUTO_INCREMENT,
    mentor_id INT NOT NULL,
    skill VARCHAR(50) NOT NULL,
    FOREIGN KEY (mentor_id) REFERENCES mentors(id),
    UNIQUE KEY unique_mentor_skill (mentor_id, skill)
);

CREATE TABLE IF NOT EXISTS bookings (
    id INT PRIMARY KEY AUTO_INCREMENT,
    mentor_id INT NOT NULL,
    student_name VARCHAR(100) NOT NULL,
    student_email VARCHAR(100) NOT NULL,
    study_year INT NOT NULL,
    course VARCHAR(100) NOT NULL,
    skill VARCHAR(50) NOT NULL,
    meeting_time DATETIME NOT NULL,
    status VARCHAR(20) DEFAULT 'PENDING',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (mentor_id) REFERENCES mentors(id)
);

CREATE TABLE IF NOT EXISTS mentor_data (
    id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL,
    profile_image VARCHAR(255),
    expertise TEXT,
    years_experience INT DEFAULT 0,
    education VARCHAR(255),
    status VARCHAR(20) DEFAULT 'PENDING',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL
);

INSERT INTO users (username, password, email, role) VALUES
('admin', 'admin123', 'admin@mentorconnect.com', 'ADMIN'),
('mentor1', 'mentor123', 'mentor1@example.com', 'MENTOR'),
('student1', 'student123', 'student1@example.com', 'STUDENT')
ON DUPLICATE KEY UPDATE username=username;

INSERT INTO mentors (name, email, image_url, rating) VALUES
('John Doe', 'john@mentorconnect.com', 'john-jpg.jpg', 4.5),
('Jane Smith', 'jane@mentorconnect.com', 'jennifer-wisdom-png.webp', 4.8);

INSERT INTO mentor_skills (mentor_id, skill) VALUES
(1, 'Java'),
(1, 'Spring'),
(2, 'Python'),
(2, 'Machine Learning');