package edu.univ.erp.service;

import edu.univ.erp.auth.Session;
import edu.univ.erp.data.DBConfig;
import edu.univ.erp.domain.Grade;
import edu.univ.erp.domain.Section;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class InstructorService {
    private static int instructor_operation_check = 0;
    private static int section_fetch_status = 0;
    private static int grade_operation_status = 0;


    public static List<Integer> getMySectionsIds() {
        section_fetch_status = 0;
        List<Integer> sections = new ArrayList<>();
        int instructorId = Session.getInstance().getUserId();

        try (Connection conn = DBConfig.erp();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT id FROM sections WHERE instructor_id = ?")) {
            ps.setInt(1, instructorId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                sections.add(rs.getInt("id"));
            }
            section_fetch_status = 1;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return sections;
    }

    public static List<Integer> getMySectionsIdsForTerm(String semester, Integer year) {
        List<Integer> sections = new ArrayList<>();
        int instructorId = Session.getInstance().getUserId();

        String sql = "SELECT id FROM sections WHERE instructor_id = ?";
        boolean filter = semester != null && year != null;
        if (filter) sql += " AND semester = ? AND year = ?";

        try (Connection conn = DBConfig.erp();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, instructorId);
            if (filter) {
                ps.setString(2, semester);
                ps.setInt(3, year);
            }
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                sections.add(rs.getInt("id"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return sections;
    }

    public static int importGradesFromCSV(int sectionId, String filePath) {
        if (!AccessControl.canModify() || !AccessControl.canAccessSection(sectionId, Session.getInstance().getUserId())) {
            return 0;
        }

        java.nio.file.Path p = java.nio.file.Paths.get(filePath);
        try (java.sql.Connection conn = DBConfig.erp()) {
            java.util.List<String> lines = java.nio.file.Files.readAllLines(p);
            conn.setAutoCommit(false);
            int updated = 0;
            for (String line : lines) {
                if (line.trim().isEmpty()) continue;
                if (line.toLowerCase().startsWith("roll") || line.toLowerCase().startsWith("student")) continue; 
                String[] cols = line.split(",");
                if (cols.length < 3) continue;
                String roll = cols[0].trim();
                String comp = cols[1].trim().toLowerCase().replaceAll("\\s+", "");
                double score = 0.0;
                try { score = Double.parseDouble(cols[2].trim()); } catch (NumberFormatException nfe) { continue; }

                try (java.sql.PreparedStatement ps = conn.prepareStatement(
                        "SELECT e.id FROM enrollments e JOIN students s ON e.student_id = s.user_id WHERE e.section_id = ? AND s.roll_no = ? AND e.status = 'ENROLLED'")) {
                    ps.setInt(1, sectionId);
                    ps.setString(2, roll);
                    java.sql.ResultSet rs = ps.executeQuery();
                    if (rs.next()) {
                        int enrollmentId = rs.getInt(1);
                        try (java.sql.PreparedStatement ups = conn.prepareStatement(
                                "INSERT INTO grades (enrollment_id, component, score) VALUES (?, ?, ?) ON DUPLICATE KEY UPDATE score = ?")) {
                            ups.setInt(1, enrollmentId);
                            ups.setString(2, comp);
                            ups.setDouble(3, score);
                            ups.setDouble(4, score);
                            int u = ups.executeUpdate();
                            if (u > 0) updated++;
                        }
                    }
                }
            }
            conn.commit();
            return updated;
        } catch (Exception ex) {
            ex.printStackTrace();
            return 0;
        }
    }
    
    public static List<Section> getInstructorSections(int instructorId) {
        List<Section> sections = new ArrayList<>();
        
        if (instructorId != Session.getInstance().getUserId() && !Session.getInstance().is_admin()) {
            return sections;
        }

        try (Connection conn = DBConfig.erp();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT id, course_id, instructor_id, day_time, room, capacity, semester, year FROM sections WHERE instructor_id = ?")) {
            ps.setInt(1, instructorId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Section s = new Section(
                    rs.getInt("id"),
                    rs.getInt("course_id"),
                    rs.getInt("instructor_id"),
                    rs.getString("day_time"),
                    rs.getString("room"),
                    rs.getInt("capacity"),
                    rs.getString("semester"),
                    rs.getInt("year")
                );
                sections.add(s);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return sections;
    }

    public static boolean enterScore(int enrollmentId, String component, double score) {
        grade_operation_status = 0;
        if (!AccessControl.canModify()) {
            return false;
        }

        int instructorId = Session.getInstance().getUserId();
        try (Connection conn = DBConfig.erp()) {
            PreparedStatement checkPs = conn.prepareStatement(
                    "SELECT s.instructor_id FROM enrollments e JOIN sections s ON e.section_id = s.id WHERE e.id = ?");
            checkPs.setInt(1, enrollmentId);
            ResultSet rs = checkPs.executeQuery();
            if (!rs.next() || rs.getInt("instructor_id") != instructorId) {
                return false;
            }

                PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO grades (enrollment_id, component, score) VALUES (?, ?, ?) " +
                    "ON DUPLICATE KEY UPDATE score = ?");
                ps.setInt(1, enrollmentId);
                ps.setString(2, component);
                ps.setDouble(3, score);
                ps.setDouble(4, score);

                System.out.println("DEBUG enterScore: enrollmentId=" + enrollmentId + " component=" + component + " score=" + score);
                int rowsAffected = ps.executeUpdate();
                System.out.println("DEBUG enterScore: rowsAffected=" + rowsAffected);
                if (rowsAffected > 0) {
                    grade_operation_status = 1;
                }
                return rowsAffected > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static Map<Integer, Double> computeFinalGrades(int sectionId) {
        if (!AccessControl.canModify()) {
            return new HashMap<>();
        }

        int instructorId = Session.getInstance().getUserId();
        Map<Integer, Double> finalGrades = new HashMap<>();

        if (!AccessControl.canAccessSection(sectionId, instructorId)) {
            return finalGrades;
        }

        try (Connection conn = DBConfig.erp()) {
            PreparedStatement ps = conn.prepareStatement(
                    "SELECT e.id as enrollment_id, e.student_id, " +
                    "COALESCE(AVG(CASE WHEN g.component = 'quiz' THEN g.score END), 0) as quiz_avg, " +
                    "COALESCE(MAX(CASE WHEN g.component = 'midterm' THEN g.score END), 0) as midterm_avg, " +
                    "COALESCE(MAX(CASE WHEN g.component = 'endsem' THEN g.score END), 0) as endsem_avg " +
                    "FROM enrollments e " +
                    "LEFT JOIN grades g ON e.id = g.enrollment_id " +
                    "WHERE e.section_id = ? AND e.status = 'ENROLLED' " +
                    "GROUP BY e.id");

            ps.setInt(1, sectionId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                int enrollmentId = rs.getInt("enrollment_id");
                int studentId = rs.getInt("student_id");
                double quizAvg = rs.getDouble("quiz_avg");
                double midtermAvg = rs.getDouble("midterm_avg");
                double endsemAvg = rs.getDouble("endsem_avg");
                double finalGrade = (0.20 * quizAvg) + (0.30 * midtermAvg) + (0.50 * endsemAvg);
                System.out.println("DEBUG computeFinalGrades: enrollmentId=" + enrollmentId +
                    " quiz_avg=" + quizAvg + " midterm_avg=" + midtermAvg + " endsem_avg=" + endsemAvg +
                    " final=" + finalGrade);

                updateFinalGrade(conn, enrollmentId, finalGrade);

                finalGrades.put(studentId, finalGrade);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return finalGrades;
    }

    public static List<Grade> getSectionGrades(int sectionId) {
        List<Grade> grades = new ArrayList<>();
        int instructorId = Session.getInstance().getUserId();

        if (!AccessControl.canAccessSection(sectionId, instructorId)) {
            return grades;
        }

        try (Connection conn = DBConfig.erp();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT g.id, g.enrollment_id, g.component, g.score, g.final_grade " +
                     "FROM grades g " +
                     "JOIN enrollments e ON g.enrollment_id = e.id " +
                     "WHERE e.section_id = ?")) {

            ps.setInt(1, sectionId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Grade grade = new Grade();
                grade.setId(rs.getInt("id"));
                grade.setEnrollmentId(rs.getInt("enrollment_id"));
                grade.setComponent(rs.getString("component"));
                grade.setScore(rs.getDouble("score"));
                if (!rs.wasNull()) {
                    grade.setFinalGrade(rs.getDouble("final_grade"));
                }
                grades.add(grade);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return grades;
    }

    public static Map<String, Double> getSectionStatistics(int sectionId, String component) {
        Map<String, Double> stats = new HashMap<>();
        int instructorId = Session.getInstance().getUserId();

        if (!AccessControl.canAccessSection(sectionId, instructorId)) {
            return stats;
        }

        try (Connection conn = DBConfig.erp();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT AVG(score) as avg_score, MAX(score) as max_score, MIN(score) as min_score, COUNT(*) as count " +
                     "FROM grades g JOIN enrollments e ON g.enrollment_id = e.id " +
                     "WHERE e.section_id = ? AND g.component = ?")) {

            ps.setInt(1, sectionId);
            ps.setString(2, component);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                stats.put("average", rs.getDouble("avg_score"));
                stats.put("maximum", rs.getDouble("max_score"));
                stats.put("minimum", rs.getDouble("min_score"));

                double variance = calculateVariance(conn, sectionId, component);
                stats.put("standardDeviation", Math.sqrt(variance));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return stats;
    }

    public static boolean exportGradesToCSV(int sectionId, String filePath) {
        java.util.List<String> lines = new java.util.ArrayList<>();
        lines.add("Roll No,Student ID,Course Code,Course Title,Component,Score,FinalGrade");

        try (java.sql.Connection conn = edu.univ.erp.data.DBConfig.erp();
             java.sql.PreparedStatement ps = conn.prepareStatement(
                     "SELECT s.roll_no, e.student_id, c.code, c.title, g.component, g.score, g.final_grade " +
                     "FROM enrollments e JOIN students s ON e.student_id = s.user_id " +
                     "JOIN sections sec ON e.section_id = sec.id " +
                     "JOIN courses c ON sec.course_id = c.id " +
                     "LEFT JOIN grades g ON e.id = g.enrollment_id " +
                     "WHERE sec.id = ? ORDER BY s.roll_no")) {

            ps.setInt(1, sectionId);
            java.sql.ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                String roll = rs.getString(1);
                int studentId = rs.getInt(2);
                String code = rs.getString(3);
                String title = rs.getString(4);
                String comp = rs.getString(5);
                String score = rs.getObject(6) == null ? "" : String.format("%.2f", rs.getDouble(6));
                String finalG = rs.getObject(7) == null ? "" : String.format("%.2f", rs.getDouble(7));
                String line = String.format("%s,%d,%s,%s,%s,%s,%s",
                        escapeCsv(roll), studentId, escapeCsv(code), escapeCsv(title), escapeCsv(comp == null ? "" : comp), score, finalG);
                lines.add(line);
            }

            edu.univ.erp.util.CSVExporter.exportLines(new java.io.File(filePath).toPath(), lines);
            return true;
        } catch (Exception ex) {
            ex.printStackTrace();
            return false;
        }
    }

    private static String escapeCsv(String s) {
        if (s == null) return "";
        String out = s.replace("\"", "\"\"");
        if (out.contains(",") || out.contains("\n") || out.contains("\"")) {
            return "\"" + out + "\"";
        }
        return out;
    }

    public static java.util.Map<Integer, Double> computeFinalGradesWithWeights(int sectionId,
                                                                              double w1, String comp1,
                                                                              double w2, String comp2,
                                                                              double w3, String comp3) {
        if (!AccessControl.canModify()) {
            return new java.util.HashMap<>();
        }

        int instructorId = Session.getInstance().getUserId();
        java.util.Map<Integer, Double> finalGrades = new java.util.HashMap<>();

        if (!AccessControl.canAccessSection(sectionId, instructorId)) {
            return finalGrades;
        }

        try (java.sql.Connection conn = DBConfig.erp()) {
            java.sql.PreparedStatement ps = conn.prepareStatement(
                    "SELECT e.id as enrollment_id, e.student_id, " +
                    "COALESCE(AVG(CASE WHEN g.component = ? THEN g.score END), 0) as comp1_avg, " +
                    "COALESCE(AVG(CASE WHEN g.component = ? THEN g.score END), 0) as comp2_avg, " +
                    "COALESCE(AVG(CASE WHEN g.component = ? THEN g.score END), 0) as comp3_avg " +
                    "FROM enrollments e LEFT JOIN grades g ON e.id = g.enrollment_id " +
                    "WHERE e.section_id = ? AND e.status = 'ENROLLED' GROUP BY e.id");

            ps.setString(1, comp1);
            ps.setString(2, comp2);
            ps.setString(3, comp3);
            ps.setInt(4, sectionId);

            java.sql.ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                int enrollmentId = rs.getInt("enrollment_id");
                int studentId = rs.getInt("student_id");
                double a1 = rs.getDouble("comp1_avg");
                double a2 = rs.getDouble("comp2_avg");
                double a3 = rs.getDouble("comp3_avg");

                double finalGrade = (w1 * a1) + (w2 * a2) + (w3 * a3);

                System.out.println("DEBUG computeFinalGradesWithWeights: enrollmentId=" + enrollmentId +
                        " comp1_avg=" + a1 + " comp2_avg=" + a2 + " comp3_avg=" + a3 +
                        " w1=" + w1 + " w2=" + w2 + " w3=" + w3 + " final=" + finalGrade);

                updateFinalGrade(conn, enrollmentId, finalGrade);
                finalGrades.put(studentId, finalGrade);
            }

        } catch (java.sql.SQLException e) {
            e.printStackTrace();
        }

        return finalGrades;
    }

    private static void updateFinalGrade(Connection conn, int enrollmentId, double finalGrade) throws SQLException {
        PreparedStatement ps = conn.prepareStatement(
            "INSERT INTO grades (enrollment_id, component, final_grade) VALUES (?, 'final', ?) " +
            "ON DUPLICATE KEY UPDATE final_grade = ?");
        ps.setInt(1, enrollmentId);
        ps.setDouble(2, finalGrade);
        ps.setDouble(3, finalGrade);
        int rows = ps.executeUpdate();
        System.out.println("DEBUG updateFinalGrade: enrollmentId=" + enrollmentId + " finalGrade=" + finalGrade + " rowsAffected=" + rows);
    }

    private static double calculateVariance(Connection conn, int sectionId, String component) throws SQLException {
        PreparedStatement ps = conn.prepareStatement(
                "SELECT score FROM grades g JOIN enrollments e ON g.enrollment_id = e.id " +
                "WHERE e.section_id = ? AND g.component = ?");
        ps.setInt(1, sectionId);
        ps.setString(2, component);
        ResultSet rs = ps.executeQuery();

        List<Double> scores = new ArrayList<>();
        while (rs.next()) {
            scores.add(rs.getDouble("score"));
        }

        if (scores.size() <= 1) {
            return 0.0;
        }

        double mean = scores.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
        double variance = scores.stream().mapToDouble(score -> Math.pow(score - mean, 2)).average().orElse(0.0);
        return variance;
    }

    public static boolean hasFinalGrade(int enrollmentId) {
        try (Connection conn = DBConfig.erp();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT COUNT(*) FROM grades WHERE enrollment_id = ? AND component = 'final' AND final_grade IS NOT NULL")) {

            ps.setInt(1, enrollmentId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}

