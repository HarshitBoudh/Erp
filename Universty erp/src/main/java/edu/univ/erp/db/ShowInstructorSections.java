package edu.univ.erp.db;

import edu.univ.erp.data.DBConfig;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class ShowInstructorSections {
    public static void main(String[] args) {
        if (args.length < 1) {
            System.out.println("Usage: ShowInstructorSections <username>");
            return;
        }
        String username = args[0];
        try (Connection aconn = DBConfig.auth()) {
            try (PreparedStatement ps = aconn.prepareStatement("SELECT user_id, role FROM users WHERE username = ?")) {
                ps.setString(1, username);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        System.out.println("No auth user found with username='" + username + "'");
                        return;
                    }
                    int userId = rs.getInt("user_id");
                    String role = null;
                    try { role = rs.getString("role"); } catch (Exception ignore) {}
                    System.out.println("Auth user_id=" + userId + " role=" + role);

                    try (Connection econn = DBConfig.erp()) {
                        try (PreparedStatement sps = econn.prepareStatement(
                                "SELECT id, course_id, day_time, room, capacity, semester, year FROM sections WHERE instructor_id = ?")) {
                            sps.setInt(1, userId);
                            try (ResultSet srs = sps.executeQuery()) {
                                boolean any = false;
                                while (srs.next()) {
                                    any = true;
                                    System.out.printf("Section id=%d course_id=%d day_time=%s room=%s capacity=%d semester=%s year=%s\n",
                                            srs.getInt("id"), srs.getInt("course_id"), srs.getString("day_time"), srs.getString("room"), srs.getInt("capacity"), srs.getString("semester"), srs.getObject("year") == null ? "" : srs.getString("year") );
                                }
                                if (!any) System.out.println("No sections found for instructor user_id=" + userId);
                            }
                        }
                    }
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
}


