package edu.univ.erp.db;

import edu.univ.erp.data.DBConfig;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class MigrationRunner {
    public static void main(String[] args) {
        String path = "sql/fix_grades_schema.sql";
        System.out.println("Running migration from: " + path);
        try {
            String sql = new String(Files.readAllBytes(Paths.get(path)), java.nio.charset.StandardCharsets.UTF_8);
            String[] parts = sql.split(";\s*\r?\n");

            try (Connection conn = DBConfig.erp(); Statement st = conn.createStatement()) {
                conn.setAutoCommit(false);
                for (String part : parts) {
                    String stmt = part.trim();
                    if (stmt.isEmpty()) continue;
                    System.out.println("Executing statement: " + (stmt.length() > 80 ? stmt.substring(0, 80) + "..." : stmt));
                    st.execute(stmt);
                }
                conn.commit();
                System.out.println("Migration applied successfully.");
            }
        } catch (IOException e) {
            System.err.println("Failed to read migration file: " + e.getMessage());
            e.printStackTrace();
        } catch (SQLException e) {
            System.err.println("SQL error during migration: " + e.getMessage());
            e.printStackTrace();
        }
    }
}


