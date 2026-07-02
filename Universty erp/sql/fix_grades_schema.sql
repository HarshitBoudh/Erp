-- Fix grades table schema to support multiple components per enrollment
-- Dropping old grades data and recreating table with correct constraints

-- Delete old data (for test environment)
DELETE FROM grades;

-- Recreate grades table with correct constraints
DROP TABLE IF EXISTS grades;

CREATE TABLE grades (
    id INT AUTO_INCREMENT PRIMARY KEY,
    enrollment_id INT NOT NULL,
    component VARCHAR(50) NOT NULL,
    score DOUBLE,
    final_grade DOUBLE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY unique_enrollment_component (enrollment_id, component),
    FOREIGN KEY (enrollment_id) REFERENCES enrollments (id) ON DELETE CASCADE
);

-- Sample final grades (optional)
INSERT INTO grades (enrollment_id, component, score, final_grade) VALUES
(1, 'final', 85.0, 85.0),
(2, 'final', 78.0, 78.0);
