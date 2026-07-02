-- ================================
-- UNIVERSITY ERP - COMPLETE DATABASE SETUP (FIXED)
-- ================================
-- Database: auth_db and erp_db
-- All users password: admin123
-- Hash: 65536:o762EglHu3PsggAlotLnfQ==:C8MAFi7Oo6ohPIJEAEhDuWUHn4AAt54LM+BFPwV2GzA=

-- Drop existing databases
DROP DATABASE IF EXISTS auth_db;
DROP DATABASE IF EXISTS erp_db;

-- ================================
-- 1) CREATE AUTHENTICATION DATABASE
-- ================================
CREATE DATABASE auth_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE auth_db;

-- Users table for authentication (separate from ERP)
CREATE TABLE users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password_hash VARCHAR(512) NOT NULL,
    role ENUM('ADMIN', 'INSTRUCTOR', 'STUDENT') NOT NULL,
    status ENUM('ACTIVE', 'INACTIVE') DEFAULT 'ACTIVE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Insert users with correct hashed password 'admin123'
INSERT INTO users (username, password_hash, role, status) VALUES
('admin', '65536:o762EglHu3PsggAlotLnfQ==:C8MAFi7Oo6ohPIJEAEhDuWUHn4AAt54LM+BFPwV2GzA=', 'ADMIN', 'ACTIVE'),
('teacher1', '65536:o762EglHu3PsggAlotLnfQ==:C8MAFi7Oo6ohPIJEAEhDuWUHn4AAt54LM+BFPwV2GzA=', 'INSTRUCTOR', 'ACTIVE'),
('student1', '65536:o762EglHu3PsggAlotLnfQ==:C8MAFi7Oo6ohPIJEAEhDuWUHn4AAt54LM+BFPwV2GzA=', 'STUDENT', 'ACTIVE');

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

INSERT INTO settings (setting_key, setting_value) VALUES
('maintenance_mode', 'false'),
('registration_deadline', '2025-12-31');

-- Students table
CREATE TABLE students (
    user_id INT PRIMARY KEY,
    roll_no VARCHAR(20) UNIQUE NOT NULL,
    program VARCHAR(100) NOT NULL,
    year INT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Add student data
INSERT INTO students (user_id, roll_no, program, year) VALUES
(3, 'CSE2024001', 'Computer Science', 2);

-- Instructors table
CREATE TABLE instructors (
    user_id INT PRIMARY KEY,
    department VARCHAR(100) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Add instructor data
INSERT INTO instructors (user_id, department) VALUES
(2, 'Computer Science');

-- Courses table
CREATE TABLE courses (
    id INT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(20) UNIQUE NOT NULL,
    title VARCHAR(100) NOT NULL,
    credits INT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO courses (code, title, credits) VALUES
('CSE101', 'Programming in Java', 4),
('CSE102', 'Data Structures', 4),
('CSE103', 'Database Management', 3);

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
    FOREIGN KEY (course_id) REFERENCES courses (id) ON DELETE CASCADE,
    FOREIGN KEY (instructor_id) REFERENCES instructors (user_id) ON DELETE CASCADE
);

INSERT INTO sections (course_id, instructor_id, day_time, room, capacity, semester, year) VALUES
(1, 2, 'Mon-Wed 10:00-11:30', 'A101', 50, 'Spring 2025', 2025),
(2, 2, 'Tue-Thu 14:00-15:30', 'A102', 50, 'Spring 2025', 2025),
(3, 2, 'Wed-Fri 11:00-12:30', 'A103', 40, 'Spring 2025', 2025);

-- Enrollments table
CREATE TABLE enrollments (
    id INT AUTO_INCREMENT PRIMARY KEY,
    student_id INT NOT NULL,
    section_id INT NOT NULL,
    status ENUM('ENROLLED', 'DROPPED', 'COMPLETED') DEFAULT 'ENROLLED',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY unique_enrollment (student_id, section_id),
    FOREIGN KEY (student_id) REFERENCES students (user_id) ON DELETE CASCADE,
    FOREIGN KEY (section_id) REFERENCES sections (id) ON DELETE CASCADE
);

INSERT INTO enrollments (student_id, section_id, status) VALUES
(3, 1, 'ENROLLED'),
(3, 2, 'ENROLLED'),
(3, 3, 'ENROLLED');

-- Grades table
CREATE TABLE grades (
    id INT AUTO_INCREMENT PRIMARY KEY,
    enrollment_id INT NOT NULL UNIQUE,
    component VARCHAR(50),
    score DOUBLE,
    final_grade DOUBLE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (enrollment_id) REFERENCES enrollments (id) ON DELETE CASCADE
);

INSERT INTO grades (enrollment_id, component, score, final_grade) VALUES
(1, 'Final', 85.0, 85.0),
(2, 'Final', 78.0, 78.0),
(3, 'Final', 92.0, 92.0);

-- ================================
-- LOGIN CREDENTIALS
-- ================================
-- Username: admin, Password: admin123
-- Username: teacher1, Password: admin123
-- Username: student1, Password: admin123
