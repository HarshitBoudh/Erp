-- ================================
-- COMPLETE UNIVERSITY ERP DATABASE SETUP
-- ================================

-- Drop existing databases
DROP DATABASE IF EXISTS auth_db;
DROP DATABASE IF EXISTS erp_db;

-- ================================
-- 1) CREATE AUTHENTICATION DATABASE
-- ================================
CREATE DATABASE auth_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE auth_db;

-- Users table for authentication
CREATE TABLE users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password_hash VARCHAR(512) NOT NULL,
    role ENUM('ADMIN', 'INSTRUCTOR', 'STUDENT') NOT NULL,
    status ENUM('ACTIVE', 'INACTIVE') DEFAULT 'ACTIVE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Insert admin user
INSERT INTO users (username, password_hash, role, status) VALUES
('root', '65536:K7tJRIH/Vy1k5dmXFXjjWQ==:ZW6Q1a4jypYgVyubI6pj+UjlpiBTTY5vveVY8is0dRI=', 'ADMIN', 'ACTIVE'),
('admin', '65536:K7tJRIH/Vy1k5dmXFXjjWQ==:ZW6Q1a4jypYgVyubI6pj+UjlpiBTTY5vveVY8is0dRI=', 'ADMIN', 'ACTIVE');

-- ================================
-- 2) CREATE MAIN ERP DATABASE
-- ================================
CREATE DATABASE erp_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE erp_db;

-- Settings table for system configuration
CREATE TABLE settings (
    setting_key VARCHAR(100) PRIMARY KEY,
    setting_value TEXT
);

-- Insert default settings
INSERT INTO settings (setting_key, setting_value) VALUES
('maintenance_mode', 'false'),
('registration_deadline', '');

-- Students table
CREATE TABLE students (
    user_id INT PRIMARY KEY,
    roll_no VARCHAR(20) UNIQUE NOT NULL,
    program VARCHAR(100) NOT NULL,
    year INT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Instructors table
CREATE TABLE instructors (
    user_id INT PRIMARY KEY,
    department VARCHAR(100) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Courses table
CREATE TABLE courses (
    id INT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(20) UNIQUE NOT NULL,
    title VARCHAR(100) NOT NULL,
    credits INT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Sections table
CREATE TABLE sections (
    id INT AUTO_INCREMENT PRIMARY KEY,
    course_id INT NOT NULL,
    instructor_id INT NOT NULL,
    day_time VARCHAR(100),
    room VARCHAR(50),
    capacity INT,
    enrolled_students INT DEFAULT 0,
    semester VARCHAR(20),
    year INT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (course_id) REFERENCES courses (id),
    FOREIGN KEY (instructor_id) REFERENCES instructors (user_id)
);

-- Enrollments table
CREATE TABLE enrollments (
    id INT AUTO_INCREMENT PRIMARY KEY,
    student_id INT NOT NULL,
    section_id INT NOT NULL,
    status ENUM('ENROLLED', 'DROPPED', 'COMPLETED') DEFAULT 'ENROLLED',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (student_id) REFERENCES students (user_id),
    FOREIGN KEY (section_id) REFERENCES sections (id)
);

-- Grades table
CREATE TABLE grades (
    id INT AUTO_INCREMENT PRIMARY KEY,
    enrollment_id INT NOT NULL UNIQUE,
    component VARCHAR(50),
    score DOUBLE,
    final_grade DOUBLE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (enrollment_id) REFERENCES enrollments (id)
);

-- ================================
-- LOGIN CREDENTIALS
-- ================================
-- Username: root
-- Password: Harshit@1108
--
-- OR
--
-- Username: admin
-- Password: Harshit@1108
