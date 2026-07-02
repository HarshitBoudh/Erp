package edu.univ.erp.db;

import edu.univ.erp.data.DBConfig;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;


public class CreateSectionAndEnrollStudents {
    public static void main(String[] args) throws Exception {
        if (args.length < 2) {
            System.out.println("Usage: CreateSectionAndEnrollStudents <instructor_username> <num_students>");
            return;
        }
        String instrUser = args[0];
        int num = Integer.parseInt(args[1]);

        try (Connection aconn = DBConfig.auth(); Connection econn = DBConfig.erp()) {
            aconn.setAutoCommit(false);
            econn.setAutoCommit(false);

            int instrId = -1;
            try (PreparedStatement ps = aconn.prepareStatement("SELECT user_id, role FROM users WHERE username = ?")) {
                ps.setString(1, instrUser);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        instrId = rs.getInt("user_id");
                    } else {
                        throw new IllegalStateException("Auth user not found: " + instrUser);
                    }
                }
            }

            System.out.println("Instructor user_id=" + instrId);

            try (PreparedStatement ps = econn.prepareStatement("SELECT user_id FROM instructors WHERE user_id = ?")) {
                ps.setInt(1, instrId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        try (PreparedStatement ins = econn.prepareStatement("INSERT INTO instructors (user_id, department) VALUES (?, ?)")) {
                            ins.setInt(1, instrId);
                            ins.setString(2, "Computer Science");
                            ins.executeUpdate();
                            System.out.println("Inserted instructor row for user_id=" + instrId);
                        }
                    } else {
                        System.out.println("Instructor row already exists for user_id=" + instrId);
                    }
                }
            }

            int sectionId;
            try (PreparedStatement ps = econn.prepareStatement("INSERT INTO sections (course_id, instructor_id, day_time, room, capacity, semester, year) VALUES (?, ?, ?, ?, ?, ?, ?)", Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, 1);
                ps.setInt(2, instrId);
                ps.setString(3, "Mon-Wed 09:00-10:30");
                ps.setString(4, "R201");
                ps.setInt(5, 30);
                ps.setString(6, "Fall");
                ps.setInt(7, 2025);
                ps.executeUpdate();
                try (ResultSet g = ps.getGeneratedKeys()) {
                    if (g.next()) sectionId = g.getInt(1);
                    else throw new IllegalStateException("Failed to create section");
                }
            }
            System.out.println("Created section id=" + sectionId + " for instructor=" + instrId);

            String sampleHash = null;
            try (PreparedStatement ps = aconn.prepareStatement("SELECT password_hash FROM users WHERE username = 'admin'")) {
                try (ResultSet rs = ps.executeQuery()) { if (rs.next()) sampleHash = rs.getString(1); }
            }

            for (int i = 1; i <= num; i++) {
                String uname = instrUser + "_s" + (100 + i);
                int userId;
                try (PreparedStatement ps = aconn.prepareStatement("INSERT INTO users (username, password_hash, role, status) VALUES (?, ?, 'STUDENT', 'ACTIVE')", Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, uname);
                    ps.setString(2, sampleHash == null ? "" : sampleHash);
                    ps.executeUpdate();
                    try (ResultSet g = ps.getGeneratedKeys()) { g.next(); userId = g.getInt(1); }
                }

                String roll = instrUser.toUpperCase() + "_" + System.currentTimeMillis() + "_" + i;
                try (PreparedStatement ps = econn.prepareStatement("INSERT INTO students (user_id, roll_no, program, year) VALUES (?, ?, ?, ?)", Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, userId);
                    ps.setString(2, roll);
                    ps.setString(3, "Computer Science");
                    ps.setInt(4, 1);
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = econn.prepareStatement("INSERT INTO enrollments (student_id, section_id, status) VALUES (?, ?, 'ENROLLED')")) {
                    ps.setInt(1, userId);
                    ps.setInt(2, sectionId);
                    ps.executeUpdate();
                }

                System.out.println("Created student " + uname + " (user_id=" + userId + ") roll=" + roll + " and enrolled in section=" + sectionId);
            }

            try (PreparedStatement ps = econn.prepareStatement("UPDATE sections SET enrolled_students = (SELECT COUNT(*) FROM enrollments WHERE section_id = ?) WHERE id = ?")) {
                ps.setInt(1, sectionId);
                ps.setInt(2, sectionId);
                ps.executeUpdate();
            }

            aconn.commit();
            econn.commit();

            System.out.println("Done. Created " + num + " students and enrolled them in section " + sectionId);
        }
    }
}


