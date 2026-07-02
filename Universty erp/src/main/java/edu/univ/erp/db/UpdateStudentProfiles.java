package edu.univ.erp.db;

import edu.univ.erp.data.DBConfig;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class UpdateStudentProfiles {
    public static void main(String[] args) throws Exception {
        if (args.length < 3 || args.length % 3 != 0) {
            System.out.println("Usage: UpdateStudentProfiles <oldUsername> <newUsername> <year> [repeated...]");
            return;
        }

        try (Connection aconn = DBConfig.auth(); Connection econn = DBConfig.erp()) {
            aconn.setAutoCommit(false);
            econn.setAutoCommit(false);

            for (int i = 0; i < args.length; i += 3) {
                String oldU = args[i];
                String newU = args[i+1];
                int year = Integer.parseInt(args[i+2]);

                Integer userId = null;
                try (PreparedStatement ps = aconn.prepareStatement("SELECT user_id FROM users WHERE username = ?")) {
                    ps.setString(1, oldU);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) userId = rs.getInt(1);
                    }
                }

                if (userId == null) {
                    System.out.println("User not found in auth DB: " + oldU);
                    continue;
                }

                try (PreparedStatement up = aconn.prepareStatement("UPDATE users SET username = ? WHERE user_id = ?")) {
                    up.setString(1, newU);
                    up.setInt(2, userId);
                    int rows = up.executeUpdate();
                    System.out.println("Updated users.username for user_id=" + userId + ": rows=" + rows);
                }

                try (PreparedStatement up2 = econn.prepareStatement("UPDATE students SET year = ? WHERE user_id = ?")) {
                    up2.setInt(1, year);
                    up2.setInt(2, userId);
                    int rows = up2.executeUpdate();
                    System.out.println("Updated students.year for user_id=" + userId + ": rows=" + rows);
                }
            }

            aconn.commit();
            econn.commit();
            System.out.println("Done updating student profiles.");
        }
    }
}
