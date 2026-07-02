package edu.univ.erp.data;

import edu.univ.erp.auth.password_hasher;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class auth_db {


    public static int authent_user(String username, String password) {
        try (Connection conn = DBConfig.auth()) {
            DatabaseMetaData md = conn.getMetaData();
            String catalog1 = conn.getCatalog();
            boolean hasHash = false;
            boolean hasPlain = false;
            try (ResultSet cols = md.getColumns(catalog1, null, "users", "password_hash")) {
                hasHash = cols.next();
            }
            try (ResultSet cols2 = md.getColumns(catalog1, null, "users", "password")) {
                hasPlain = cols2.next();
            }

            if (hasHash) {
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT user_id, password_hash, status FROM users WHERE username = ?")) {
                    ps.setString(1, username);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            String status = null;
                            try {
                                status = rs.getString("status");
                            } catch (SQLException ignore) {
                            }
                            if (status != null && !"ACTIVE".equals(status)) {
                                return -1;
                            }
                            String storedHash = rs.getString("password_hash");
                            if (storedHash != null) {
                                if (password_hasher.verify(password, storedHash)) {
                                    return rs.getInt("user_id");
                                }
                                if (password.equals(storedHash)) {
                                    return rs.getInt("user_id");
                                }
                            }
                        }
                    }
                }
            } else if (hasPlain) {
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT user_id, password, status FROM users WHERE username = ?")) {
                    ps.setString(1, username);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            String status = null;
                            try {
                                status = rs.getString("status");
                            } catch (SQLException ignore) {
                            }
                            if (status != null && !"ACTIVE".equals(status)) {
                                return -1;
                            }
                            String stored = rs.getString("password");
                            if (stored != null && stored.equals(password)) {
                                return rs.getInt("user_id");
                            }
                        }
                    }
                }
            } else {
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT user_id, password_hash, password, status FROM users WHERE username = ?")) {
                    ps.setString(1, username);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            String status = null;
                            try { status = rs.getString("status"); } catch (SQLException ignore) {}
                            if (status != null && !"ACTIVE".equals(status)) return -1;
                            String h = null; String p = null;
                            try { h = rs.getString("password_hash"); } catch (SQLException ignore) {}
                            try { p = rs.getString("password"); } catch (SQLException ignore) {}
                            if (h != null && password_hasher.verify(password, h)) return rs.getInt("user_id");
                            if (p != null && p.equals(password)) return rs.getInt("user_id");
                        }
                    }
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return -1;
    }

    public static String user_role(int userId) {
        try (Connection conn = DBConfig.auth();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT role FROM users WHERE user_id = ?")) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getString("role");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    public static boolean user_active(int userId) {
        try (Connection conn = DBConfig.auth();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT status FROM users WHERE user_id = ?")) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return "ACTIVE".equals(rs.getString("status"));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    public static String user_name(int userId) {
        try (Connection conn = DBConfig.auth();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT username FROM users WHERE user_id = ?")) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getString("username");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    public static boolean user_name_exists(String username) {
        try (Connection conn = DBConfig.auth();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT COUNT(*) FROM users WHERE username = ?")) {

            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    public static boolean deactivate_user(int userId) {
        try (Connection conn = DBConfig.auth();
             PreparedStatement ps = conn.prepareStatement(
                     "UPDATE users SET status = 'INACTIVE' WHERE user_id = ?")) {

            ps.setInt(1, userId);
            int rowsAffected = ps.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean activate_user(int userId) {
        try (Connection conn = DBConfig.auth();
             PreparedStatement ps = conn.prepareStatement(
                     "UPDATE users SET status = 'ACTIVE' WHERE user_id = ?")) {

            ps.setInt(1, userId);
            int rowsAffected = ps.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static int get_active_user_count() {
        try (Connection conn = DBConfig.auth();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT COUNT(*) FROM users WHERE status = 'ACTIVE'")) {

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0;
    }

    public static boolean updatePassword(int userId, String newPlainPassword) {
        if (newPlainPassword == null) return false;
        try (Connection conn = DBConfig.auth()) {
            DatabaseMetaData md = conn.getMetaData();
            String catalog = conn.getCatalog();
            boolean hasHash = false;
            boolean hasPlain = false;
            try (ResultSet cols = md.getColumns(catalog, null, "users", "password_hash")) {
                hasHash = cols.next();
            }
            try (ResultSet cols2 = md.getColumns(catalog, null, "users", "password")) {
                hasPlain = cols2.next();
            }

            if (hasHash) {
                String newHash = edu.univ.erp.auth.password_hasher.hash(newPlainPassword);
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE users SET password_hash = ? WHERE user_id = ?")) {
                    ps.setString(1, newHash);
                    ps.setInt(2, userId);
                    return ps.executeUpdate() > 0;
                }
            } else if (hasPlain) {
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE users SET password = ? WHERE user_id = ?")) {
                    ps.setString(1, newPlainPassword);
                    ps.setInt(2, userId);
                    return ps.executeUpdate() > 0;
                }
            } else {
                String newHash = edu.univ.erp.auth.password_hasher.hash(newPlainPassword);
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE users SET password_hash = ? WHERE user_id = ?")) {
                    ps.setString(1, newHash);
                    ps.setInt(2, userId);
                    return ps.executeUpdate() > 0;
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}

