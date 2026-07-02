-- ================================
-- 1) CREATE DATABASE
-- ================================
DROP DATABASE IF EXISTS university_erp;
CREATE DATABASE university_erp;
USE university_erp;


-- ================================
-- 2) USERS TABLE (LOGIN + ROLES)
-- ================================
CREATE TABLE users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    role ENUM('ADMIN', 'TEACHER', 'STUDENT') NOT NULL,
    full_name VARCHAR(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Sample Login Users
INSERT INTO users (username, password, role, full_name) VALUES
('admin', 'admin', 'ADMIN', 'System Administrator'),
('teacher1', 'password', 'TEACHER', 'Dr. Rahul Sharma'),
('student1', 'password', 'STUDENT', 'Harshit Boudh');


-- ================================
-- 3) COURSES TABLE
-- ================================
CREATE TABLE courses (
    course_id INT AUTO_INCREMENT PRIMARY KEY,
    course_code VARCHAR(20) UNIQUE NOT NULL,
    course_name VARCHAR(100) NOT NULL,
    credits INT NOT NULL,
    teacher_id INT,
    FOREIGN KEY (teacher_id) REFERENCES users(user_id) ON DELETE SET NULL
);

-- Sample Courses
INSERT INTO courses (course_code, course_name, credits, teacher_id) VALUES
('CSE101', 'Programming in Java', 4, 2),
('CSE102', 'Data Structures', 4, 2),
('CSE103', 'Database Management', 3, 2);


-- ================================
-- 4) ENROLLMENT TABLE
-- ================================
CREATE TABLE enrollments (
    enrollment_id INT AUTO_INCREMENT PRIMARY KEY,
    student_id INT NOT NULL,
    course_id INT NOT NULL,
    enrollment_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (student_id) REFERENCES users(user_id) ON DELETE CASCADE,
    FOREIGN KEY (course_id) REFERENCES courses(course_id) ON DELETE CASCADE
);

-- Enroll student in courses
INSERT INTO enrollments (student_id, course_id) VALUES
(3, 1),
(3, 2),
(3, 3);


-- ================================
-- 5) GRADES TABLE
-- ================================
CREATE TABLE grades (
    grade_id INT AUTO_INCREMENT PRIMARY KEY,
    enrollment_id INT NOT NULL,
    grade VARCHAR(5),
    grade_point DECIMAL(3,1),
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (enrollment_id) REFERENCES enrollments(enrollment_id) ON DELETE CASCADE
);

-- Sample Grades
INSERT INTO grades (enrollment_id, grade, grade_point) VALUES
(1, 'A', 9.0),
(2, 'B', 8.0),
(3, 'A+', 10.0);


-- ================================
-- 6) ATTENDANCE TABLE
-- ================================
CREATE TABLE attendance (
    attendance_id INT AUTO_INCREMENT PRIMARY KEY,
    enrollment_id INT NOT NULL,
    date DATE NOT NULL,
    status ENUM('PRESENT','ABSENT','LATE') NOT NULL,
    FOREIGN KEY (enrollment_id) REFERENCES enrollments(enrollment_id) ON DELETE CASCADE
);

-- Sample Attendance Records
INSERT INTO attendance (enrollment_id, date, status) VALUES
(1, '2025-02-10', 'PRESENT'),
(1, '2025-02-11', 'ABSENT'),
(2, '2025-02-10', 'PRESENT'),
(3, '2025-02-10', 'PRESENT');


-- ================================
-- 7) TEST VIEW QUERY (OPTIONAL)
-- ================================
SELECT u.full_name AS student, c.course_name, g.grade, g.grade_point
FROM users u
JOIN enrollments e ON u.user_id = e.student_id
LEFT JOIN grades g ON e.enrollment_id = g.enrollment_id
JOIN courses c ON e.course_id = c.course_id
WHERE u.role = 'STUDENT' AND u.username = 'student1';
