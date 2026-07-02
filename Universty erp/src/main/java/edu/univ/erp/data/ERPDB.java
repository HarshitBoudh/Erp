package edu.univ.erp.data;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ERPDB {

    public static String get_setting(String settingKey) {
        try (Connection conn = DBConfig.erp();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT setting_value FROM settings WHERE setting_key = ?")) {

            ps.setString(1, settingKey);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getString("setting_value");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static boolean set_setting(String settingKey, String settingValue) {
        try (Connection conn = DBConfig.erp()) {
            PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO settings (setting_key, setting_value) VALUES (?, ?) " +
                    "ON DUPLICATE KEY UPDATE setting_value = ?");

            ps.setString(1, settingKey);
            ps.setString(2, settingValue);
            ps.setString(3, settingValue);

            int rowsAffected = ps.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean delete_setting(String settingKey) {
        try (Connection conn = DBConfig.erp();
             PreparedStatement ps = conn.prepareStatement(
                     "DELETE FROM settings WHERE setting_key = ?")) {

            ps.setString(1, settingKey);
            int rowsAffected = ps.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean setting_exist(String settingKey) {
        String value = get_setting(settingKey);
        return value != null;
    }

    public static String get_all_setting() {
        StringBuilder settingsReport = new StringBuilder();
        try (Connection conn = DBConfig.erp();
             PreparedStatement ps = conn.prepareStatement("SELECT setting_key, setting_value FROM settings")) {

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                String key = rs.getString("setting_key");
                String value = rs.getString("setting_value");
                settingsReport.append(String.format("%s: %s%n", key, value));
            }

        } catch (SQLException e) {
            e.printStackTrace();
            settingsReport.append("Error retrieving system settings.");
        }

        return settingsReport.toString();
    }

    public static boolean init_setting() {
        String[] defaultSettings = {
            "maintenance_mode", "false",
            "registration_deadline", ""
        };

        boolean allSettingsPresent = true;

        for (int i = 0; i < defaultSettings.length; i += 2) {
            String key = defaultSettings[i];
            if (!setting_exist(key)) {
                boolean success = set_setting(key, defaultSettings[i + 1]);
                if (!success) {
                    allSettingsPresent = false;
                }
            }
        }

        return allSettingsPresent;
    }
}

