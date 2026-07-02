package edu.univ.erp.ui.admin;

import edu.univ.erp.util.DatabaseBackupRestore;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;

public class BackupRestorePanel extends JPanel {

    public BackupRestorePanel() {
        setLayout(new BorderLayout());

        JPanel infoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JLabel titleLabel = new JLabel("<html><b>Database Backup & Restore</b><br>" +
                "Create backups of auth_db and erp_db, or restore from a previous backup file.</html>");
        infoPanel.add(titleLabel);
        add(infoPanel, BorderLayout.NORTH);

        JPanel controlPanel = new JPanel(new GridLayout(3, 1, 10, 10));
        controlPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JButton backupButton = new JButton("Create Backup");
        backupButton.setFont(new Font("Arial", Font.BOLD, 14));
        backupButton.setPreferredSize(new Dimension(300, 50));
        backupButton.addActionListener(e -> performBackup());
        controlPanel.add(backupButton);

        JButton restoreButton = new JButton("Restore from Backup");
        restoreButton.setFont(new Font("Arial", Font.BOLD, 14));
        restoreButton.setPreferredSize(new Dimension(300, 50));
        restoreButton.addActionListener(e -> performRestore());
        controlPanel.add(restoreButton);

        JTextArea infoArea = new JTextArea(8, 50);
        infoArea.setEditable(false);
        infoArea.setLineWrap(true);
        infoArea.setWrapStyleWord(true);
        infoArea.setText("Backup Information:\n" +
                "Ã¢â‚¬Â¢ Backups include both auth_db and erp_db\n" +
                "Ã¢â‚¬Â¢ Backup files are saved with timestamp (erp_backup_YYYYMMDD_HHmmss.sql)\n" +
                "Ã¢â‚¬Â¢ Restore will execute all SQL statements from the backup file\n" +
                "Ã¢â‚¬Â¢ WARNING: Restore will drop and recreate tables, overwriting current data\n\n" +
                "Recommended workflow:\n" +
                "1. Create a backup before making significant changes\n" +
                "2. Store backups in a safe location\n" +
                "3. Use restore only if data needs to be recovered");
        JScrollPane scrollPane = new JScrollPane(infoArea);
        controlPanel.add(scrollPane);

        add(controlPanel, BorderLayout.CENTER);
    }

    private void performBackup() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        fileChooser.setDialogTitle("Select Backup Directory");
        fileChooser.setCurrentDirectory(new File(System.getProperty("user.home")));

        int result = fileChooser.showSaveDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedDir = fileChooser.getSelectedFile();
            if (!selectedDir.exists()) {
                selectedDir.mkdirs();
            }

            JOptionPane.showMessageDialog(this,
                    "Creating backup... Please wait.",
                    "Backup in Progress",
                    JOptionPane.INFORMATION_MESSAGE);

            String backupPath = DatabaseBackupRestore.backupDatabases(selectedDir.getAbsolutePath());

            if (backupPath != null) {
                JOptionPane.showMessageDialog(this,
                        "Backup created successfully!\n\nFile: " + backupPath,
                        "Backup Complete",
                        JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this,
                        "Failed to create backup. Check system logs for details.",
                        "Backup Failed",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void performRestore() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "WARNING: Restore will overwrite all current database data.\n\n" +
                "Are you sure you want to proceed?",
                "Confirm Restore",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
        fileChooser.setDialogTitle("Select Backup File to Restore");
        fileChooser.setFileFilter(new FileNameExtensionFilter("SQL Backup Files", "sql"));
        fileChooser.setCurrentDirectory(new File(System.getProperty("user.home")));

        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();

            JOptionPane.showMessageDialog(this,
                    "Restoring from backup... Please wait.",
                    "Restore in Progress",
                    JOptionPane.INFORMATION_MESSAGE);

            boolean success = DatabaseBackupRestore.restoreDatabases(selectedFile.getAbsolutePath());

            if (success) {
                JOptionPane.showMessageDialog(this,
                        "Database restored successfully!\n\nSystem will need to be restarted for changes to take full effect.",
                        "Restore Complete",
                        JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this,
                        "Failed to restore from backup. Check system logs for details.",
                        "Restore Failed",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}


