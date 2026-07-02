package edu.univ.erp.service;

import edu.univ.erp.auth.Session;
import edu.univ.erp.data.DBConfig;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class StudentService {
    private static int student_operation_check = 0;
    private static int enrollment_operation_status = 0;
    private static int course_fetch_status = 0;

    public static boolean registerForSection(int studentId, int sectionId) {
        enrollment_operation_status = 0;
        if (!AccessControl.canModify()) {
            return false;
        }

        if (studentId != Session.getInstance().getUserId() && !Session.getInstance().is_admin()) {
            return false;
        }

        try (Connection conn = DBConfig.erp()) {
            conn.setAutoCommit(false);

            try {
                PreparedStatement checkExisting = conn.prepareStatement(
                    "SELECT COUNT(*) FROM enrollments WHERE student_id = ? AND section_id = ? AND status = 'ENROLLED'"
                );
                checkExisting.setInt(1, studentId);
                checkExisting.setInt(2, sectionId);
                ResultSet rs = checkExisting.executeQuery();
                rs.next();
                
                if (rs.getInt(1) > 0) {
                    conn.rollback();
                    return false;
                }

                PreparedStatement checkCapacity = conn.prepareStatement(
                    "SELECT s.capacity - COALESCE(enrolled.count, 0) as available_seats " +
                    "FROM sections s " +
                    "LEFT JOIN (SELECT section_id, COUNT(*) as count FROM enrollments WHERE status = 'ENROLLED' GROUP BY section_id) enrolled " +
                    "ON s.id = enrolled.section_id " +
                    "WHERE s.id = ?"
                );
                checkCapacity.setInt(1, sectionId);
                rs = checkCapacity.executeQuery();
                
                if (!rs.next() || rs.getInt("available_seats") <= 0) {
                    conn.rollback();
                    return false;
                }

                PreparedStatement registerStmt = conn.prepareStatement(
                    "INSERT INTO enrollments (student_id, section_id, status) VALUES (?, ?, 'ENROLLED')"
                );
                registerStmt.setInt(1, studentId);
                registerStmt.setInt(2, sectionId);
                
                int rowsAffected = registerStmt.executeUpdate();
                
                if (rowsAffected > 0) {
                    conn.commit();
                    enrollment_operation_status = 1;
                    return true;
                } else {
                    conn.rollback();
                    return false;
                }

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean dropFromSection(int studentId, int sectionId) {
        if (!AccessControl.canModify()) {
            return false; 
        }

        if (studentId != Session.getInstance().getUserId() && !Session.getInstance().is_admin()) {
            return false; 
        }
        String deadline = edu.univ.erp.data.ERPDB.get_setting("registration_deadline");
        if (deadline != null && !deadline.trim().isEmpty()) {
            try {
                java.time.LocalDate dl = java.time.LocalDate.parse(deadline);
                if (java.time.LocalDate.now().isAfter(dl)) {
                    return false; 
                }
            } catch (java.time.format.DateTimeParseException e) {
            }
        }

        try (Connection conn = DBConfig.erp()) {
            PreparedStatement stmt = conn.prepareStatement(
                "UPDATE enrollments SET status = 'DROPPED' WHERE student_id = ? AND section_id = ? AND status = 'ENROLLED'"
            );
            stmt.setInt(1, studentId);
            stmt.setInt(2, sectionId);

            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static List<Integer> getEnrolledSections(int studentId) {
        course_fetch_status = 0;
        List<Integer> enrolledSections = new ArrayList<>();

        try (Connection conn = DBConfig.erp();
             PreparedStatement stmt = conn.prepareStatement(
                 "SELECT section_id FROM enrollments WHERE student_id = ? AND status = 'ENROLLED'"
             )) {

            stmt.setInt(1, studentId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                enrolledSections.add(rs.getInt("section_id"));
            }
            course_fetch_status = 1;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return enrolledSections;
    }
    
    public static boolean is_studentEnrolled(int studentId, int sectionId) {
        try (Connection conn = DBConfig.erp();
             PreparedStatement stmt = conn.prepareStatement(
                 "SELECT COUNT(*) FROM enrollments WHERE student_id = ? AND section_id = ? AND status = 'ENROLLED'"
             )) {

            stmt.setInt(1, studentId);
            stmt.setInt(2, sectionId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public static int getAvailableSeats(int sectionId) {
        try (Connection conn = DBConfig.erp();
             PreparedStatement stmt = conn.prepareStatement(
                 "SELECT s.capacity - COALESCE(enrolled.count, 0) as available_seats " +
                 "FROM sections s " +
                 "LEFT JOIN (SELECT section_id, COUNT(*) as count FROM enrollments WHERE status = 'ENROLLED' GROUP BY section_id) enrolled " +
                 "ON s.id = enrolled.section_id " +
                 "WHERE s.id = ?"
             )) {

            stmt.setInt(1, sectionId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt("available_seats");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1; 
    }

    public static List<Integer> getAvailableSectionsForRegistration(int studentId) {
        List<Integer> availableSections = new ArrayList<>();

        try (Connection conn = DBConfig.erp();
             PreparedStatement stmt = conn.prepareStatement(
                 "SELECT s.id FROM sections s " +
                 "LEFT JOIN enrollments e ON s.id = e.section_id AND e.student_id = ? AND e.status = 'ENROLLED' " +
                 "LEFT JOIN (SELECT section_id, COUNT(*) as enrolled_count FROM enrollments WHERE status = 'ENROLLED' GROUP BY section_id) enrolled ON s.id = enrolled.section_id " +
                 "WHERE e.student_id IS NULL AND (s.capacity - COALESCE(enrolled.enrolled_count, 0)) > 0"
             )) {

            stmt.setInt(1, studentId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                availableSections.add(rs.getInt("id"));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return availableSections;
    }
}

