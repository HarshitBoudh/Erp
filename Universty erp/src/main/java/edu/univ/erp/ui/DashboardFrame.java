package edu.univ.erp.ui;

import edu.univ.erp.auth.Session;
import edu.univ.erp.data.auth_db;
import edu.univ.erp.util.InputValidator;
import edu.univ.erp.service.AccessControl;
import edu.univ.erp.ui.admin.AdminDashboard;
import edu.univ.erp.ui.instructor.InstructorDashboard;
import edu.univ.erp.ui.student.StudentDashboard;
import edu.univ.erp.ui.common.MaintenanceBanner;
import edu.univ.erp.util.UIHelper;

import javax.swing.*;
import java.awt.*;

public class DashboardFrame extends JFrame {
    public DashboardFrame() {
        String username = Session.getInstance().user_name();
        String role = Session.getInstance().getRole();
        
        setTitle("University ERP System - " + username + " (" + role + ")");
        setSize(1100, 800);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout());
        
        
        if (AccessControl.isMaintenanceMode()) {
            mainPanel.add(new MaintenanceBanner(), BorderLayout.NORTH);
        }
        
        JTabbedPane tabbedPane = new JTabbedPane();

        
        try {
            if ("STUDENT".equalsIgnoreCase(role)) {
                tabbedPane.addTab("Student Portal", new StudentDashboard());
            } else if ("INSTRUCTOR".equalsIgnoreCase(role)) {
                tabbedPane.addTab("Instructor Portal", new InstructorDashboard());
            } else if ("ADMIN".equalsIgnoreCase(role)) {
                tabbedPane.addTab("Administration", new AdminDashboard());
                tabbedPane.addTab("System Settings", new AdminSettingsPanel());
            } else {
                UIHelper.showWarning(null, "Warning", "Unknown user role: " + role);
            }
        } catch (Exception ex) {
            UIHelper.showError(null, "Error", 
                "Failed to load dashboard: " + ex.getMessage());
            ex.printStackTrace();
        }

        mainPanel.add(tabbedPane, BorderLayout.CENTER);
        add(mainPanel);

        
        JMenuBar menuBar = new JMenuBar();
        
        JMenu fileMenu = new JMenu("File");
        JMenuItem changePasswordItem = new JMenuItem("Change Password");
        changePasswordItem.addActionListener(e -> showChangePasswordDialog());
        fileMenu.add(changePasswordItem);
        fileMenu.addSeparator();
        
        JMenuItem log_outItem = new JMenuItem("log_out");
        log_outItem.addActionListener(e -> handlelog_out());
        fileMenu.add(log_outItem);
        menuBar.add(fileMenu);
        
        JMenu helpMenu = new JMenu("Help");
        JMenuItem aboutItem = new JMenuItem("About");
        aboutItem.addActionListener(e -> 
            UIHelper.showInfo(this, "About University ERP", 
                "University ERP System v1.0\n\n" +
                "User: " + username + "\n" +
                "Role: " + role + "\n\n" +
                "A comprehensive student information system.")
        );
        helpMenu.add(aboutItem);
        menuBar.add(helpMenu);
        
        setJMenuBar(menuBar);
    }
    
    private void showChangePasswordDialog() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 5, 5, 5);
        g.anchor = GridBagConstraints.WEST;
        
        JPasswordField currentPass = new JPasswordField(15);
        JPasswordField newPass = new JPasswordField(15);
        JPasswordField confirmPass = new JPasswordField(15);
        
        g.gridx = 0; g.gridy = 0; panel.add(new JLabel("Current Password:"), g);
        g.gridx = 1; panel.add(currentPass, g);
        
        g.gridx = 0; g.gridy++; panel.add(new JLabel("New Password:"), g);
        g.gridx = 1; panel.add(newPass, g);
        
        g.gridx = 0; g.gridy++; panel.add(new JLabel("Confirm Password:"), g);
        g.gridx = 1; panel.add(confirmPass, g);
        
        int result = JOptionPane.showConfirmDialog(this, panel, "Change Password", 
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            String current = new String(currentPass.getPassword());
            String np = new String(newPass.getPassword());
            String cp = new String(confirmPass.getPassword());

            
            if (current.trim().isEmpty() || np.trim().isEmpty() || cp.trim().isEmpty()) {
                UIHelper.showError(this, "Validation Error", "All password fields are required.");
                return;
            }

            if (!np.equals(cp)) {
                UIHelper.showError(this, "Validation Error", "New password and confirmation do not match.");
                return;
            }

            if (!InputValidator.isValidPassword(np)) {
                UIHelper.showError(this, "Validation Error", "New password does not meet complexity requirements.");
                return;
            }

            
            String username = Session.getInstance().user_name();
            int authUserId = auth_db.authent_user(username, current);
            int currentUserId = Session.getInstance().getUserId();
            if (authUserId != currentUserId) {
                UIHelper.showError(this, "Authentication Failed", "Current password is incorrect.");
                return;
            }

            
            boolean ok = auth_db.updatePassword(currentUserId, np);
            if (ok) {
                UIHelper.showSuccess(this, "Password Changed", "Your password has been updated successfully.");
            } else {
                UIHelper.showError(this, "Update Failed", "Failed to update password. Please contact an administrator.");
            }

            
            currentPass.setText("");
            newPass.setText("");
            confirmPass.setText("");
        }
    }
    
    private void handlelog_out() {
        if (UIHelper.showConfirm(this, "Confirm log_out", "Are you sure you want to log_out?")) {
            Session.getInstance().log_out();
            dispose();
            new LoginFrame().setVisible(true);
        }
    }
}


class AdminSettingsPanel extends JPanel {
    public AdminSettingsPanel() {
        setLayout(new BorderLayout(10,10));

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4,4,4,4);
        c.anchor = GridBagConstraints.WEST;

        c.gridx = 0; c.gridy = 0;
        form.add(new JLabel("Current Semester:"), c);
        c.gridx = 1;
        JTextField semesterField = new JTextField(15);
        String currentSem = edu.univ.erp.data.ERPDB.get_setting("current_semester");
        if (currentSem != null) semesterField.setText(currentSem);
        form.add(semesterField, c);

        c.gridx = 0; c.gridy = 1;
        form.add(new JLabel("Current Year:"), c);
        c.gridx = 1;
        JTextField yearField = new JTextField(6);
        String currentYear = edu.univ.erp.data.ERPDB.get_setting("current_year");
        if (currentYear != null) yearField.setText(currentYear);
        form.add(yearField, c);

        c.gridx = 0; c.gridy = 2; c.gridwidth = 2;
        JButton saveBtn = new JButton("Save Term Settings");
        form.add(saveBtn, c);

        add(new JLabel("Admin Settings"), BorderLayout.NORTH);
        add(form, BorderLayout.CENTER);

        saveBtn.addActionListener(e -> {
            if (!edu.univ.erp.auth.Session.getInstance().is_admin()) {
                JOptionPane.showMessageDialog(this, "Only administrators may change system settings.", "Access Denied", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String sem = semesterField.getText().trim();
            String yr = yearField.getText().trim();
            if (sem.isEmpty() || yr.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter both semester and year.", "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }
            try {
                Integer.parseInt(yr);
            } catch (NumberFormatException nfe) {
                JOptionPane.showMessageDialog(this, "Year must be a number.", "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }

            boolean ok1 = edu.univ.erp.data.ERPDB.set_setting("current_semester", sem);
            boolean ok2 = edu.univ.erp.data.ERPDB.set_setting("current_year", yr);
            if (ok1 && ok2) {
                JOptionPane.showMessageDialog(this, "Term settings saved.", "Saved", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Failed to save settings. Check database.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}

