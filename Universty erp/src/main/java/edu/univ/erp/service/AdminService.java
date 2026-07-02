package edu.univ.erp.service;

import edu.univ.erp.auth.password_hasher;
import edu.univ.erp.auth.Session;
import edu.univ.erp.data.ERPDB;
import edu.univ.erp.data.DBConfig;
import edu.univ.erp.domain.Course;
import edu.univ.erp.domain.Instructor;
import edu.univ.erp.domain.Section;
import edu.univ.erp.domain.Student;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * AdminService handles all administrative operations including user management,
 * course and section creation, instructor assignment, and system settings.
 * All methods enforce admin-only access control.
 */
public class AdminService {
    private static int admin_operation_check = 0;
    private static int user_creation_status = 0;
    private static int course_operation_status = 0;
    private static int section_operation_status = 0;

    /**
     * Creates a new user account (Student or Instructor) with hashed password in Auth DB
     * and corresponding profile in ERP DB.
     * 
     * @param username the login username
     * @param role the user role ("STUDENT" or "INSTRUCTOR")
     * @param password the plain-text password to hash
     * @param rollNumber student roll number (ignored for instructors)
     * @param program student program (ignored for instructors)
     * @param year student year (ignored for instructors)
     * @param department instructor department (ignored for students)
     * @return true if user creation successful
     */
    public static boolean createUser(String username, String role, String password, 
                                    String rollNumber, String program, int year, String department) {
        if (!Session.getInstance().is_admin()) {
            return false; // Admin access required
        }

        if (username == null || username.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            return false; // Validation
        }

        try {
            String passwordHash = password_hasher.hash(password);

            Connection authConn = DBConfig.auth();
            Connection erpConn = DBConfig.erp();
            authConn.setAutoCommit(false);
            erpConn.setAutoCommit(false);

            try {
                // Insert into Auth DB and get generated user ID
                PreparedStatement authPs = authConn.prepareStatement(
                    "INSERT INTO users (username, role, password_hash, status) VALUES (?, ?, ?, 'ACTIVE')",
                    PreparedStatement.RETURN_GENERATED_KEYS
                );
                authPs.setString(1, username.trim());
                authPs.setString(2, role);
                authPs.setString(3, passwordHash);
                authPs.executeUpdate();

                ResultSet generatedKeys = authPs.getGeneratedKeys();
                if (!generatedKeys.next()) {
                    throw new SQLException("Failed to retrieve generated user ID");
                }
                int userId = generatedKeys.getInt(1);

                // Insert profile into ERP DB based on role
                if ("STUDENT".equals(role)) {
                    if (rollNumber == null || rollNumber.trim().isEmpty() || program == null || program.trim().isEmpty() || year < 1) {
                        throw new IllegalArgumentException("Invalid student details");
                    }
                    PreparedStatement studentPs = erpConn.prepareStatement(
                        "INSERT INTO students (user_id, roll_no, program, year) VALUES (?, ?, ?, ?)"
                    );
                    studentPs.setInt(1, userId);
                    studentPs.setString(2, rollNumber.trim());
                    studentPs.setString(3, program.trim());
                    studentPs.setInt(4, year);
                    studentPs.executeUpdate();
                } else if ("INSTRUCTOR".equals(role)) {
                    if (department == null || department.trim().isEmpty()) {
                        throw new IllegalArgumentException("Invalid instructor details");
                    }
                    PreparedStatement instructorPs = erpConn.prepareStatement(
                        "INSERT INTO instructors (user_id, department) VALUES (?, ?)"
                    );
                    instructorPs.setInt(1, userId);
                    instructorPs.setString(2, department.trim());
                    instructorPs.executeUpdate();
                } else {
                    throw new IllegalArgumentException("Invalid role: " + role);
                }

                // Commit both transactions
                authConn.commit();
                erpConn.commit();
                return true;

            } catch (SQLException e) {
                authConn.rollback();
                erpConn.rollback();
                throw e;
            } finally {
                authConn.setAutoCommit(true);
                erpConn.setAutoCommit(true);
                authConn.close();
                erpConn.close();
            }

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Creates a new course in the system.
     * 
     * @param code the unique course code (e.g., "CS101")
     * @param title the course title
     * @param credits the number of credits
     * @return true if course created successfully
     */
    public static boolean createCourse(String code, String title, int credits) {
        course_operation_status = 0;
        if (!Session.getInstance().is_admin()) {
            return false;
        }

        if (code == null || code.trim().isEmpty() || title == null || title.trim().isEmpty() || credits < 1) {
            return false; // Validation
        }

        try (Connection conn = DBConfig.erp();
             PreparedStatement ps = conn.prepareStatement(
                 "INSERT INTO courses (code, title, credits) VALUES (?, ?, ?)"
             )) {
            ps.setString(1, code.trim());
            ps.setString(2, title.trim());
            ps.setInt(3, credits);
            boolean result = ps.executeUpdate() > 0;
            if (result) {
                course_operation_status = 1;
            }
            return result;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Creates a new section for a course.
     * 
     * @param courseId the ID of the course
     * @param instructorId the ID of the assigned instructor
     * @param dayTime the schedule (e.g., "Mon-Wed 10:00-11:30")
     * @param room the room number
     * @param capacity the maximum number of students
     * @param semester the semester name (e.g., "Fall")
     * @param year the academic year
     * @return true if section created successfully
     */
    public static boolean createSection(int courseId, int instructorId, String dayTime, 
                                       String room, int capacity, String semester, int year) {
        section_operation_status = 0;
        if (!Session.getInstance().is_admin()) {
            System.err.println("DEBUG createSection: User is not admin");
            return false;
        }

        if (courseId < 1 || instructorId < 1 || dayTime == null || dayTime.trim().isEmpty() ||
            room == null || room.trim().isEmpty() || capacity < 1 || semester == null || semester.trim().isEmpty() || year < 1900) {
            System.err.println("DEBUG createSection: Validation failed - courseId=" + courseId + " instructorId=" + instructorId + 
                " dayTime=" + dayTime + " room=" + room + " capacity=" + capacity + " semester=" + semester + " year=" + year);
            return false;
        }

        try (Connection conn = DBConfig.erp();
             PreparedStatement ps = conn.prepareStatement(
                 "INSERT INTO sections (course_id, instructor_id, day_time, room, capacity, semester, year) " +
                 "VALUES (?, ?, ?, ?, ?, ?, ?)"
             )) {
            ps.setInt(1, courseId);
            ps.setInt(2, instructorId);
            ps.setString(3, dayTime.trim());
            ps.setString(4, room.trim());
            ps.setInt(5, capacity);
            ps.setString(6, semester.trim());
            ps.setInt(7, year);
            int result = ps.executeUpdate();
            System.out.println("DEBUG createSection: Execution successful - rows affected: " + result);
            if (result > 0) {
                section_operation_status = 1;
            }
            return result > 0;
        } catch (SQLException e) {
            System.err.println("DEBUG createSection: SQLException - " + e.getMessage());
            e.printStackTrace();
            return false;
        } catch (Exception e) {
            System.err.println("DEBUG createSection: Exception - " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Assigns an instructor to an existing section.
     * 
     * @param sectionId the ID of the section
     * @param instructorId the ID of the instructor to assign
     * @return true if assignment successful
     */
    public static boolean assignInstructorToSection(int sectionId, int instructorId) {
        if (!Session.getInstance().is_admin()) {
            return false;
        }

        if (sectionId < 1 || instructorId < 1) {
            return false;
        }

        try (Connection conn = DBConfig.erp();
             PreparedStatement ps = conn.prepareStatement(
                 "UPDATE sections SET instructor_id = ? WHERE id = ?"
             )) {
            ps.setInt(1, instructorId);
            ps.setInt(2, sectionId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Toggles the maintenance mode setting.
     * 
     * @param enabled true to enable, false to disable
     * @return true if toggle successful
     */
    public static boolean toggleMaintenanceMode(boolean enabled) {
        if (!Session.getInstance().is_admin()) {
            return false;
        }

        ERPDB.set_setting("maintenance_mode", enabled ? "true" : "false");
        return true;
    }

    /**
     * Retrieves all courses in the system.
     * 
     * @return list of Course objects
     */
    public static List<Course> getAllCourses() {
        if (!Session.getInstance().is_admin()) {
            return new ArrayList<>();
        }

        List<Course> courses = new ArrayList<>();
        try (Connection conn = DBConfig.erp();
             PreparedStatement ps = conn.prepareStatement(
                 "SELECT id, code, title, credits FROM courses ORDER BY code"
             );
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Course course = new Course();
                course.setId(rs.getInt("id"));
                course.setCode(rs.getString("code"));
                course.setTitle(rs.getString("title"));
                course.setCredits(rs.getInt("credits"));
                courses.add(course);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return courses;
    }

    /**
     * Retrieves all sections in the system.
     * 
     * @return list of Section objects
     */
    public static List<Section> getAllSections() {
        if (!Session.getInstance().is_admin()) {
            return new ArrayList<>();
        }

        List<Section> sections = new ArrayList<>();
        try (Connection conn = DBConfig.erp();
             PreparedStatement ps = conn.prepareStatement(
                 "SELECT s.id, s.course_id, s.instructor_id, s.day_time, s.room, s.capacity, s.semester, s.year, " +
                 "COALESCE(COUNT(e.id), 0) as enrolled_count " +
                 "FROM sections s LEFT JOIN enrollments e ON s.id = e.section_id AND e.status = 'ENROLLED' " +
                 "GROUP BY s.id ORDER BY s.year DESC, s.semester"
             );
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Section section = new Section();
                section.setId(rs.getInt("id"));
                section.setCourseId(rs.getInt("course_id"));
                section.setInstructorId(rs.getInt("instructor_id"));
                section.setDayTime(rs.getString("day_time"));
                section.setRoom(rs.getString("room"));
                section.setCapacity(rs.getInt("capacity"));
                section.setSemester(rs.getString("semester"));
                section.setYear(rs.getInt("year"));
                section.setEnrolledStudents(rs.getInt("enrolled_count"));
                sections.add(section);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return sections;
    }

    /**
     * Retrieves all students in the system.
     * 
     * @return list of Student objects
     */
    public static List<Student> getAllStudents() {
        if (!Session.getInstance().is_admin()) {
            return new ArrayList<>();
        }

        List<Student> students = new ArrayList<>();
        try (Connection conn = DBConfig.erp();
             PreparedStatement ps = conn.prepareStatement(
                 "SELECT user_id, roll_no, program, year FROM students ORDER BY year, roll_no"
             );
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Student student = new Student();
                student.setUserId(rs.getInt("user_id"));
                student.setRollNumber(rs.getString("roll_no"));
                student.setProgram(rs.getString("program"));
                student.setYear(rs.getInt("year"));
                students.add(student);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return students;
    }

    /**
     * Retrieves all instructors in the system.
     * 
     * @return list of Instructor objects
     */
    public static List<Instructor> getAllInstructors() {
        if (!Session.getInstance().is_admin()) {
            return new ArrayList<>();
        }

        List<Instructor> instructors = new ArrayList<>();
        try (Connection conn = DBConfig.erp();
             PreparedStatement ps = conn.prepareStatement(
                 "SELECT user_id, department FROM instructors ORDER BY department"
             );
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Instructor instructor = new Instructor();
                instructor.setUserId(rs.getInt("user_id"));
                instructor.setDepartment(rs.getString("department"));
                instructors.add(instructor);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return instructors;
    }

    /**
     * Deletes a user account from both Auth and ERP databases.
     * 
     * @param userId the ID of the user to delete
     * @return true if deletion successful
     */
    public static boolean deleteUser(int userId) {
        if (!Session.getInstance().is_admin()) {
            return false;
        }

        try {
            Connection authConn = DBConfig.auth();
            Connection erpConn = DBConfig.erp();
            authConn.setAutoCommit(false);
            erpConn.setAutoCommit(false);

            try {
                // First delete enrollments (if student)
                try (PreparedStatement ps = erpConn.prepareStatement("DELETE FROM enrollments WHERE student_id = ?")) {
                    ps.setInt(1, userId);
                    ps.executeUpdate();
                }

                // Delete grades related to enrollments (if needed)
                try (PreparedStatement ps = erpConn.prepareStatement(
                    "DELETE FROM grades WHERE enrollment_id IN (SELECT id FROM enrollments WHERE student_id = ?)")) {
                    ps.setInt(1, userId);
                    ps.executeUpdate();
                }

                // Delete student profile
                try (PreparedStatement ps = erpConn.prepareStatement("DELETE FROM students WHERE user_id = ?")) {
                    ps.setInt(1, userId);
                    ps.executeUpdate();
                }

                // Delete instructor profile
                try (PreparedStatement ps = erpConn.prepareStatement("DELETE FROM instructors WHERE user_id = ?")) {
                    ps.setInt(1, userId);
                    ps.executeUpdate();
                }

                // Delete from Auth DB
                try (PreparedStatement ps = authConn.prepareStatement("DELETE FROM users WHERE user_id = ?")) {
                    ps.setInt(1, userId);
                    ps.executeUpdate();
                }

                authConn.commit();
                erpConn.commit();
                System.out.println("Successfully deleted user_id=" + userId);
                return true;

            } catch (SQLException e) {
                authConn.rollback();
                erpConn.rollback();
                System.err.println("Delete failed: " + e.getMessage());
                throw e;
            } finally {
                authConn.setAutoCommit(true);
                erpConn.setAutoCommit(true);
                authConn.close();
                erpConn.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Gets the total number of active students.
     * 
     * @return count of active students
     */
    public static int getTotalStudents() {
        if (!Session.getInstance().is_admin()) {
            return 0;
        }

        try (Connection conn = DBConfig.erp();
             PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM students")) {
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    /**
     * Gets the total number of active sections.
     * 
     * @return count of active sections
     */
    public static int getTotalSections() {
        if (!Session.getInstance().is_admin()) {
            return 0;
        }

        try (Connection conn = DBConfig.erp();
             PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM sections")) {
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    /**
     * Gets the current registration deadline.
     * 
     * @return registration deadline as string (or null if not set)
     */
    public static String getRegistrationDeadline() {
        return ERPDB.get_setting("registration_deadline");
    }

    // ========== UPDATE METHODS ==========

    /**
     * Updates a course's information.
     */
    public static boolean updateCourse(int courseId, String code, String title, int credits) {
        if (!Session.getInstance().is_admin()) {
            return false;
        }

        if (courseId < 1 || code == null || code.trim().isEmpty() || 
            title == null || title.trim().isEmpty() || credits < 1) {
            return false;
        }

        try (Connection conn = DBConfig.erp();
             PreparedStatement ps = conn.prepareStatement(
                 "UPDATE courses SET code = ?, title = ?, credits = ? WHERE id = ?"
             )) {
            ps.setString(1, code.trim());
            ps.setString(2, title.trim());
            ps.setInt(3, credits);
            ps.setInt(4, courseId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Updates a student's information.
     */
    public static boolean updateStudent(int userId, String rollNumber, String program, int year) {
        if (!Session.getInstance().is_admin()) {
            return false;
        }

        if (userId < 1 || rollNumber == null || rollNumber.trim().isEmpty() || 
            program == null || program.trim().isEmpty() || year < 1900) {
            return false;
        }

        try (Connection conn = DBConfig.erp();
             PreparedStatement ps = conn.prepareStatement(
                 "UPDATE students SET roll_number = ?, program = ?, year = ? WHERE user_id = ?"
             )) {
            ps.setString(1, rollNumber.trim());
            ps.setString(2, program.trim());
            ps.setInt(3, year);
            ps.setInt(4, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Updates an instructor's information.
     */
    public static boolean updateInstructor(int userId, String department) {
        if (!Session.getInstance().is_admin()) {
            return false;
        }

        if (userId < 1 || department == null || department.trim().isEmpty()) {
            return false;
        }

        try (Connection conn = DBConfig.erp();
             PreparedStatement ps = conn.prepareStatement(
                 "UPDATE instructors SET department = ? WHERE user_id = ?"
             )) {
            ps.setString(1, department.trim());
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Updates a section's information.
     */
    public static boolean updateSection(int sectionId, int courseId, int instructorId, 
                                       String dayTime, String room, int capacity) {
        if (!Session.getInstance().is_admin()) {
            return false;
        }

        if (sectionId < 1 || courseId < 1 || instructorId < 1 || 
            dayTime == null || dayTime.trim().isEmpty() || 
            room == null || room.trim().isEmpty() || capacity < 1) {
            return false;
        }

        try (Connection conn = DBConfig.erp();
             PreparedStatement ps = conn.prepareStatement(
                 "UPDATE sections SET course_id = ?, instructor_id = ?, day_time = ?, room = ?, capacity = ? WHERE id = ?"
             )) {
            ps.setInt(1, courseId);
            ps.setInt(2, instructorId);
            ps.setString(3, dayTime.trim());
            ps.setString(4, room.trim());
            ps.setInt(5, capacity);
            ps.setInt(6, sectionId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean reassignInstructor(int sectionId, int newInstructorId) {
        if (!Session.getInstance().is_admin()) {
            return false;
        }

        if (sectionId < 1 || newInstructorId < 1) {
            return false;
        }

        try (Connection conn = DBConfig.erp();
             PreparedStatement ps = conn.prepareStatement(
                 "UPDATE sections SET instructor_id = ? WHERE id = ?"
             )) {
            ps.setInt(1, newInstructorId);
            ps.setInt(2, sectionId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Drops a student from a section by updating enrollment status.
     * @param enrollmentId the enrollment record ID
     * @return true if successfully dropped
     */
    public static boolean dropStudentFromSection(int enrollmentId) {
        if (!Session.getInstance().is_admin()) {
            return false;
        }

        if (enrollmentId < 1) {
            return false;
        }

        try (Connection conn = DBConfig.erp();
             PreparedStatement ps = conn.prepareStatement(
                 "UPDATE enrollments SET status = 'DROPPED' WHERE id = ?"
             )) {
            ps.setInt(1, enrollmentId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}