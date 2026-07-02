package edu.univ.erp.util;

import edu.univ.erp.data.DBConfig;

import java.io.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Date;


public class DatabaseBackupRestore {

    
    public static String backupDatabases(String backupDir) {
        String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        String filename = "erp_backup_" + timestamp + ".sql";
        String filepath = backupDir + File.separator + filename;

        try (FileWriter fw = new FileWriter(filepath);
             BufferedWriter writer = new BufferedWriter(fw)) {

            writer.write("-- University ERP Database Backup\n");
            writer.write("-- Generated: " + new Date() + "\n");
            writer.write("-- Includes: auth_db and erp_db\n\n");

            
            writer.write("\n-- ====================================\n");
            writer.write("-- AUTH DATABASE BACKUP\n");
            writer.write("-- ====================================\n\n");
            backupDatabase("auth_db", writer);

            
            writer.write("\n-- ====================================\n");
            writer.write("-- ERP DATABASE BACKUP\n");
            writer.write("-- ====================================\n\n");
            backupDatabase("erp_db", writer);

            writer.write("\n-- Backup completed successfully.\n");
            System.out.println("Backup created: " + filepath);
            return filepath;

        } catch (IOException e) {
            System.err.println("Failed to create backup file: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    
    private static void backupDatabase(String dbName, BufferedWriter writer) {
        try (Connection conn = (dbName.equals("auth_db") ? DBConfig.auth() : DBConfig.erp())) {
            DatabaseMetaData meta = conn.getMetaData();
            ResultSet tables = meta.getTables(null, null, "%", new String[]{"TABLE"});

            while (tables.next()) {
                String tableName = tables.getString("TABLE_NAME");
                System.out.println("Backing up table: " + tableName);

                
                try (Statement stmt = conn.createStatement();
                     ResultSet createTableRs = stmt.executeQuery("SHOW CREATE TABLE " + tableName)) {
                    if (createTableRs.next()) {
                        String createTableSQL = createTableRs.getString(2);
                        writer.write("-- Drop and recreate table: " + tableName + "\n");
                        writer.write("DROP TABLE IF EXISTS " + tableName + ";\n");
                        writer.write(createTableSQL + ";\n\n");
                    }
                }

                
                try (Statement stmt = conn.createStatement();
                     ResultSet dataRs = stmt.executeQuery("SELECT * FROM " + tableName)) {
                    
                    if (dataRs.next()) {
                        writer.write("-- Data for table: " + tableName + "\n");
                        ResultSetMetaData rsMeta = dataRs.getMetaData();
                        int colCount = rsMeta.getColumnCount();

                        
                        dataRs.beforeFirst();

                        while (dataRs.next()) {
                            StringBuilder insertSQL = new StringBuilder("INSERT INTO " + tableName + " VALUES (");
                            for (int i = 1; i <= colCount; i++) {
                                Object value = dataRs.getObject(i);
                                if (value == null) {
                                    insertSQL.append("NULL");
                                } else if (value instanceof String) {
                                    insertSQL.append("'").append(escapeSQL((String) value)).append("'");
                                } else if (value instanceof java.sql.Timestamp) {
                                    insertSQL.append("'").append(value).append("'");
                                } else {
                                    insertSQL.append(value);
                                }
                                if (i < colCount) insertSQL.append(", ");
                            }
                            insertSQL.append(");\n");
                            writer.write(insertSQL.toString());
                        }
                        writer.write("\n");
                    }
                }
            }
        } catch (SQLException | IOException e) {
            System.err.println("Failed to backup database " + dbName + ": " + e.getMessage());
            e.printStackTrace();
        }
    }

    
    private static String escapeSQL(String input) {
        return input.replace("\\", "\\\\").replace("'", "\\'");
    }

    
    public static boolean restoreDatabases(String backupFilePath) {
        try {
            String sql = new String(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get(backupFilePath)), 
                                   "UTF-8");

            
            String[] statements = sql.split(";");

            try (Connection authConn = DBConfig.auth();
                 Connection erpConn = DBConfig.erp()) {

                authConn.setAutoCommit(false);
                erpConn.setAutoCommit(false);

                int count = 0;
                for (String stmt : statements) {
                    String trimmed = stmt.trim();
                    
                    
                    if (trimmed.isEmpty() || trimmed.startsWith("--")) {
                        continue;
                    }

                    try (Statement statement = erpConn.createStatement()) {
                        System.out.println("Executing: " + trimmed.substring(0, Math.min(80, trimmed.length())) + "...");
                        statement.execute(trimmed);
                        count++;
                    } catch (SQLException e) {
                        
                        try (Statement statement = authConn.createStatement()) {
                            System.out.println("Retrying on auth_db: " + trimmed.substring(0, Math.min(80, trimmed.length())) + "...");
                            statement.execute(trimmed);
                            count++;
                        }
                    }
                }

                authConn.commit();
                erpConn.commit();

                System.out.println("Restore completed. Executed " + count + " statements.");
                return true;

            } catch (SQLException e) {
                System.err.println("Failed to restore: " + e.getMessage());
                e.printStackTrace();
                return false;
            }

        } catch (IOException e) {
            System.err.println("Failed to read backup file: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
}


