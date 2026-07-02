package edu.univ.erp.db;

import edu.univ.erp.data.DBConfig;
import edu.univ.erp.auth.Session;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class TestAddSectionDiagnostic {
    public static void main(String[] args) {
        System.out.println("=== Add Section Diagnostic Test ===\n");
        
        try {
            // Step 1: Test database connection
            System.out.println("Step 1: Testing database connection...");
            if (!DBConfig.test_connection()) {
                System.out.println("ERROR: Database connection failed!");
                return;
            }
            System.out.println("✓ Database connection successful\n");
            
            // Step 2: Initialize admin session
            System.out.println("Step 2: Initializing admin session...");
            Session session = Session.getInstance();
            session.authenticate("admin", "admin123");
            if (!session.is_authenticated()) {
                System.out.println("ERROR: Admin authentication failed!");
                return;
            }
            System.out.println("✓ Admin authenticated: " + session.getRole() + "\n");
            
            // Step 3: Check available courses
            System.out.println("Step 3: Checking available courses...");
            try (Connection conn = DBConfig.erp();
                 PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM courses")) {
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    int courseCount = rs.getInt(1);
                    System.out.println("✓ Found " + courseCount + " courses\n");
                    if (courseCount == 0) {
                        System.out.println("WARNING: No courses available. Creating a test course...");
                        createTestCourse();
                    }
                }
            }
            
            // Step 4: Check available instructors
            System.out.println("Step 4: Checking available instructors...");
            try (Connection conn = DBConfig.erp();
                 PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM instructors")) {
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    int instrCount = rs.getInt(1);
                    System.out.println("✓ Found " + instrCount + " instructors\n");
                    if (instrCount == 0) {
                        System.out.println("WARNING: No instructors available. Creating a test instructor...");
                        createTestInstructor();
                    }
                }
            }
            
            // Step 5: Get a valid course and instructor
            System.out.println("Step 5: Getting valid course and instructor IDs...");
            int courseId = 0, instructorId = 0;
            try (Connection conn = DBConfig.erp();
                 PreparedStatement ps1 = conn.prepareStatement("SELECT id FROM courses LIMIT 1");
                 PreparedStatement ps2 = conn.prepareStatement("SELECT user_id FROM instructors LIMIT 1")) {
                
                ResultSet rs1 = ps1.executeQuery();
                if (rs1.next()) {
                    courseId = rs1.getInt(1);
                    System.out.println("✓ Course ID: " + courseId);
                }
                
                ResultSet rs2 = ps2.executeQuery();
                if (rs2.next()) {
                    instructorId = rs2.getInt(1);
                    System.out.println("✓ Instructor ID: " + instructorId + "\n");
                }
            }
            
            if (courseId == 0 || instructorId == 0) {
                System.out.println("ERROR: Could not find valid course or instructor!");
                return;
            }
            
            // Step 6: Insert a test section directly
            System.out.println("Step 6: Inserting test section directly into database...");
            try (Connection conn = DBConfig.erp();
                 PreparedStatement ps = conn.prepareStatement(
                     "INSERT INTO sections (course_id, instructor_id, day_time, room, capacity, semester, year) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)"
                 )) {
                ps.setInt(1, courseId);
                ps.setInt(2, instructorId);
                ps.setString(3, "MWF 10:00-11:00");
                ps.setString(4, "Room 101");
                ps.setInt(5, 30);
                ps.setString(6, "Fall");
                ps.setInt(7, 2024);
                
                int result = ps.executeUpdate();
                System.out.println("✓ Insert result: " + result + " rows affected\n");
                
                if (result > 0) {
                    System.out.println("SUCCESS: Section created successfully!");
                    
                    // Step 7: Verify the section was added
                    System.out.println("\nStep 7: Verifying section was added...");
                    try (PreparedStatement ps2 = conn.prepareStatement(
                         "SELECT COUNT(*) FROM sections WHERE course_id = ? AND instructor_id = ?")) {
                        ps2.setInt(1, courseId);
                        ps2.setInt(2, instructorId);
                        ResultSet rs = ps2.executeQuery();
                        if (rs.next()) {
                            int sectionCount = rs.getInt(1);
                            System.out.println("✓ Sections for this course/instructor combo: " + sectionCount);
                        }
                    }
                } else {
                    System.out.println("ERROR: Insert returned 0 rows affected!");
                }
            }
            
        } catch (Exception e) {
            System.out.println("ERROR: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private static void createTestCourse() {
        try (Connection conn = DBConfig.erp();
             PreparedStatement ps = conn.prepareStatement(
                 "INSERT INTO courses (code, title, credits) VALUES (?, ?, ?)"
             )) {
            ps.setString(1, "TEST101");
            ps.setString(2, "Test Course");
            ps.setInt(3, 3);
            ps.executeUpdate();
            System.out.println("✓ Test course created\n");
        } catch (Exception e) {
            System.out.println("ERROR creating test course: " + e.getMessage() + "\n");
        }
    }
    
    private static void createTestInstructor() {
        try {
            // First create user in auth_db
            try (Connection authConn = DBConfig.auth();
                 PreparedStatement ps = authConn.prepareStatement(
                     "INSERT INTO users (username, password_hash, role) VALUES (?, ?, ?)"
                 )) {
                ps.setString(1, "test_instructor");
                ps.setString(2, "test_hash");
                ps.setString(3, "INSTRUCTOR");
                ps.executeUpdate();
            }
            
            // Get the user ID
            int userId = 0;
            try (Connection authConn = DBConfig.auth();
                 PreparedStatement ps = authConn.prepareStatement(
                     "SELECT id FROM users WHERE username = ?"
                 )) {
                ps.setString(1, "test_instructor");
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    userId = rs.getInt(1);
                }
            }
            
            // Create instructor record in erp_db
            if (userId > 0) {
                try (Connection conn = DBConfig.erp();
                     PreparedStatement ps = conn.prepareStatement(
                         "INSERT INTO instructors (user_id, department) VALUES (?, ?)"
                     )) {
                    ps.setInt(1, userId);
                    ps.setString(2, "Test Department");
                    ps.executeUpdate();
                    System.out.println("✓ Test instructor created\n");
                }
            }
        } catch (Exception e) {
            System.out.println("ERROR creating test instructor: " + e.getMessage() + "\n");
        }
    }
}
