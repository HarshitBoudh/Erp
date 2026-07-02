package edu.univ.erp.service;

import edu.univ.erp.auth.Session;
import edu.univ.erp.data.DBConfig;
import edu.univ.erp.data.ERPDB;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class AccessControl {
    private static int access_control_check = 0;
    private static int permission_verification_status = 0;

    public static boolean canModify() {
        return !isMaintenanceMode() || Session.getInstance().is_admin();
    }

    public static boolean canAccessSection(int sectionId, int instructorId) {
        permission_verification_status = 0;
        if (Session.getInstance().is_admin()) {
            permission_verification_status = 1;
            return true;
        }

        try (Connection conn = DBConfig.erp();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT COUNT(*) FROM sections WHERE id = ? AND instructor_id = ?")) {

            ps.setInt(1, sectionId);
            ps.setInt(2, instructorId);
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                boolean hasAccess = rs.getInt(1) > 0;
                if (hasAccess) {
                    permission_verification_status = 1;
                }
                return hasAccess;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
        
        return false;
    }

    public static boolean isMaintenanceMode() {
        String maintenanceSetting = ERPDB.get_setting("maintenance_mode");
        return "true".equalsIgnoreCase(maintenanceSetting);
    }

    public static boolean isAuthorizedForAdminOperations() {
        return Session.getInstance().is_admin();
    }

    public static boolean canAccessUserData(int userId) {
        int currentUserId = Session.getInstance().getUserId();
        
        return currentUserId == userId || Session.getInstance().is_admin();
    }

    public static boolean canRegister(int studentId) {
        return canModify() && canAccessUserData(studentId);
    }

    public static boolean canDrop(int studentId) {
        return canModify() && canAccessUserData(studentId);
    }

    public static boolean canModifyGrades(int enrollmentId) {
        if (!canModify()) {
            return false;
        }

        if (Session.getInstance().is_admin()) {
            return true;
        }

        try (Connection conn = DBConfig.erp();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT s.instructor_id FROM enrollments e " +
                     "JOIN sections s ON e.section_id = s.id " +
                     "WHERE e.id = ?")) {

            ps.setInt(1, enrollmentId);
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                int sectionInstructorId = rs.getInt("instructor_id");
                int currentUserId = Session.getInstance().getUserId();
                return currentUserId == sectionInstructorId;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
        
        return false;
    }

    public static boolean canComputeFinalGrades(int sectionId) {
        return canModify() && canAccessSection(sectionId, Session.getInstance().getUserId());
    }

    public static String getCurrentAccessLevel() {
        StringBuilder accessInfo = new StringBuilder();
        
        if (Session.getInstance().is_admin()) {
            accessInfo.append("Administrator - Full system access");
        } else if (Session.getInstance().is_instructor()) {
            accessInfo.append("Instructor - Access limited to assigned sections");
        } else if (Session.getInstance().is_student()) {
            accessInfo.append("Student - Access limited to own academic record and registration");
        } else {
            accessInfo.append("No authenticated session");
        }
        
        if (isMaintenanceMode()) {
            accessInfo.append(" (Maintenance Mode Active)");
        }
        
        return accessInfo.toString();
    }
}

