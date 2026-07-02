package edu.univ.erp.ui.admin;

import edu.univ.erp.service.AdminService;
import edu.univ.erp.service.AccessControl;
import edu.univ.erp.ui.common.MaintenanceBanner;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class AdminDashboard extends JPanel {
    private JTabbedPane tabbedPane;

    public AdminDashboard() {
        setLayout(new BorderLayout());
        if (AccessControl.isMaintenanceMode()) {
            add(new MaintenanceBanner(), BorderLayout.NORTH);
        }

        tabbedPane = new JTabbedPane();
        tabbedPane.addTab("User Management", new UserManagerPanel());
        tabbedPane.addTab("Courses", createCoursePanel());
        tabbedPane.addTab("Sections", createSectionPanel());
        tabbedPane.addTab("Enroll Students", new EnrollStudentsPanel());
        tabbedPane.addTab("Maintenance", createMaintenancePanel());
        tabbedPane.addTab("Backup & Restore", new BackupRestorePanel());
        tabbedPane.addTab("System Settings", createSettingsPanel());

        add(tabbedPane, BorderLayout.CENTER);
        JPanel statusPanel = new JPanel(new BorderLayout());
        JLabel statusLabel = new JLabel("Admin Dashboard - Full Access Granted", SwingConstants.LEFT);
        statusPanel.add(statusLabel, BorderLayout.WEST);
        add(statusPanel, BorderLayout.SOUTH);
    }

    private JPanel createCoursePanel() {
        JPanel panel = new JPanel(new BorderLayout());

        String[] columns = {"Course ID", "Code", "Title", "Credits"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        JTable courseTable = new JTable(model);

        List<edu.univ.erp.domain.Course> courses = AdminService.getAllCourses();
        for (edu.univ.erp.domain.Course course : courses) {
            model.addRow(new Object[]{
                course.getId(),
                course.getCode(),
                course.getTitle(),
                course.getCredits()
            });
        }

        JScrollPane scrollPane = new JScrollPane(courseTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        JPanel addForm = new JPanel(new GridLayout(4, 2, 5, 5));
        JTextField codeField = new JTextField();
        JTextField titleField = new JTextField();
        JTextField creditsField = new JTextField();

        addForm.add(new JLabel("Code:"));
        addForm.add(codeField);
        addForm.add(new JLabel("Title:"));
        addForm.add(titleField);
        addForm.add(new JLabel("Credits:"));
        addForm.add(creditsField);

        JButton addCourseBtn = new JButton("Add Course");
        addCourseBtn.addActionListener(e -> {
            try {
                String code = codeField.getText().trim();
                String title = titleField.getText().trim();
                int credits = Integer.parseInt(creditsField.getText().trim());

                if (AdminService.createCourse(code, title, credits)) {
                    JOptionPane.showMessageDialog(panel, "Course added successfully!");
                    model.addRow(new Object[]{0, code, title, credits}); 
                    codeField.setText(""); titleField.setText(""); creditsField.setText("");
                } else {
                    JOptionPane.showMessageDialog(panel, "Failed to add course. Code may exist.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(panel, "Invalid credits value.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        addForm.add(new JLabel(""));
        addForm.add(addCourseBtn);

        panel.add(addForm, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createSectionPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        String[] columns = {"Section ID", "Course ID", "Instructor ID", "Day/Time", "Room", "Capacity", "Enrolled"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        JTable sectionTable = new JTable(model);
        List<edu.univ.erp.domain.Section> sections = AdminService.getAllSections();
        for (edu.univ.erp.domain.Section section : sections) {
            model.addRow(new Object[]{
                section.getId(),
                section.getCourseId(),
                section.getInstructorId(),
                section.getDayTime(),
                section.getRoom(),
                section.getCapacity(),
                section.getEnrolledStudents()
            });
        }

        JScrollPane scrollPane = new JScrollPane(sectionTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        JPanel addForm = new JPanel();
        addForm.setLayout(new BoxLayout(addForm, BoxLayout.Y_AXIS));
        addForm.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JTextField courseIdField = new JTextField(15);
        JTextField instructorIdField = new JTextField(15);
        JTextField dayTimeField = new JTextField(15);
        JTextField roomField = new JTextField(15);
        JTextField capacityField = new JTextField(15);
        JTextField semesterField = new JTextField(15);
        JTextField yearField = new JTextField(15);

        java.util.function.BiFunction<String, JTextField, JPanel> createRow = (label, field) -> {
            JPanel row = new JPanel(new BorderLayout(5, 0));
            row.add(new JLabel(label), BorderLayout.WEST);
            row.add(field, BorderLayout.CENTER);
            row.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, 30));
            return row;
        };

        addForm.add(createRow.apply("Course ID:", courseIdField));
        addForm.add(Box.createVerticalStrut(5));
        addForm.add(createRow.apply("Instructor ID:", instructorIdField));
        addForm.add(Box.createVerticalStrut(5));
        addForm.add(createRow.apply("Day/Time:", dayTimeField));
        addForm.add(Box.createVerticalStrut(5));
        addForm.add(createRow.apply("Room:", roomField));
        addForm.add(Box.createVerticalStrut(5));
        addForm.add(createRow.apply("Capacity:", capacityField));
        addForm.add(Box.createVerticalStrut(5));
        addForm.add(createRow.apply("Semester:", semesterField));
        addForm.add(Box.createVerticalStrut(5));
        addForm.add(createRow.apply("Year:", yearField));
        addForm.add(Box.createVerticalStrut(10));

        JButton addSectionBtn = new JButton("Add Section");
        JButton reassignInstructorBtn = new JButton("Reassign Instructor");
        JButton refreshBtn = new JButton("Refresh Table");
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(addSectionBtn);
        buttonPanel.add(reassignInstructorBtn);
        buttonPanel.add(refreshBtn);
        addForm.add(buttonPanel);

        Runnable refreshTable = () -> {
            model.setRowCount(0);
            List<edu.univ.erp.domain.Section> updatedSections = AdminService.getAllSections();
            for (edu.univ.erp.domain.Section section : updatedSections) {
                model.addRow(new Object[]{
                    section.getId(),
                    section.getCourseId(),
                    section.getInstructorId(),
                    section.getDayTime(),
                    section.getRoom(),
                    section.getCapacity(),
                    section.getEnrolledStudents()
                });
            }
        };

        refreshBtn.addActionListener(e -> refreshTable.run());

        addSectionBtn.addActionListener(e -> {
            System.out.println("DEBUG: Add Section button clicked");
            System.out.println("DEBUG: Field values - Course: '" + courseIdField.getText() + "', Instructor: '" + 
                instructorIdField.getText() + "', Capacity: '" + capacityField.getText() + "', Year: '" + yearField.getText() + "'");
            
            try {
                // Check for empty fields
                if (courseIdField.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(panel, "Course ID is required!", "Validation Error", JOptionPane.WARNING_MESSAGE);
                    courseIdField.requestFocus();
                    return;
                }
                if (instructorIdField.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(panel, "Instructor ID is required!", "Validation Error", JOptionPane.WARNING_MESSAGE);
                    instructorIdField.requestFocus();
                    return;
                }
                if (dayTimeField.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(panel, "Day/Time is required!", "Validation Error", JOptionPane.WARNING_MESSAGE);
                    dayTimeField.requestFocus();
                    return;
                }
                if (roomField.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(panel, "Room is required!", "Validation Error", JOptionPane.WARNING_MESSAGE);
                    roomField.requestFocus();
                    return;
                }
                if (capacityField.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(panel, "Capacity is required!", "Validation Error", JOptionPane.WARNING_MESSAGE);
                    capacityField.requestFocus();
                    return;
                }
                if (semesterField.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(panel, "Semester is required!", "Validation Error", JOptionPane.WARNING_MESSAGE);
                    semesterField.requestFocus();
                    return;
                }
                if (yearField.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(panel, "Year is required!", "Validation Error", JOptionPane.WARNING_MESSAGE);
                    yearField.requestFocus();
                    return;
                }

                // Parse numeric fields
                int courseId;
                try {
                    courseId = Integer.parseInt(courseIdField.getText().trim());
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(panel, "Course ID must be a valid number (got: '" + courseIdField.getText().trim() + "')", "Error", JOptionPane.ERROR_MESSAGE);
                    courseIdField.requestFocus();
                    return;
                }

                int instructorId;
                try {
                    instructorId = Integer.parseInt(instructorIdField.getText().trim());
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(panel, "Instructor ID must be a valid number (got: '" + instructorIdField.getText().trim() + "')", "Error", JOptionPane.ERROR_MESSAGE);
                    instructorIdField.requestFocus();
                    return;
                }

                int capacity;
                try {
                    capacity = Integer.parseInt(capacityField.getText().trim());
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(panel, "Capacity must be a valid number (got: '" + capacityField.getText().trim() + "')", "Error", JOptionPane.ERROR_MESSAGE);
                    capacityField.requestFocus();
                    return;
                }

                int year;
                try {
                    year = Integer.parseInt(yearField.getText().trim());
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(panel, "Year must be a valid number (got: '" + yearField.getText().trim() + "')", "Error", JOptionPane.ERROR_MESSAGE);
                    yearField.requestFocus();
                    return;
                }

                String dayTime = dayTimeField.getText().trim();
                String room = roomField.getText().trim();
                String semester = semesterField.getText().trim();

                // Validate ranges
                if (courseId < 1) { 
                    JOptionPane.showMessageDialog(panel, "Course ID must be greater than 0", "Error", JOptionPane.ERROR_MESSAGE); 
                    courseIdField.requestFocus();
                    return; 
                }
                if (instructorId < 1) { 
                    JOptionPane.showMessageDialog(panel, "Instructor ID must be greater than 0", "Error", JOptionPane.ERROR_MESSAGE); 
                    instructorIdField.requestFocus();
                    return; 
                }
                if (capacity < 1) { 
                    JOptionPane.showMessageDialog(panel, "Capacity must be greater than 0", "Error", JOptionPane.ERROR_MESSAGE); 
                    capacityField.requestFocus();
                    return; 
                }
                if (year < 1900) { 
                    JOptionPane.showMessageDialog(panel, "Year must be 1900 or later", "Error", JOptionPane.ERROR_MESSAGE); 
                    yearField.requestFocus();
                    return; 
                }

                System.out.println("DEBUG: All validations passed. Creating section with: courseId=" + courseId + 
                    ", instructorId=" + instructorId + ", dayTime=" + dayTime + ", room=" + room + 
                    ", capacity=" + capacity + ", semester=" + semester + ", year=" + year);
                
                if (AdminService.createSection(courseId, instructorId, dayTime, room, capacity, semester, year)) {
                    System.out.println("DEBUG: Section created successfully");
                    JOptionPane.showMessageDialog(panel, "Section added successfully!");
                    courseIdField.setText(""); 
                    instructorIdField.setText(""); 
                    dayTimeField.setText("");
                    roomField.setText(""); 
                    capacityField.setText(""); 
                    semesterField.setText(""); 
                    yearField.setText("");
                    refreshTable.run();
                } else {
                    System.out.println("DEBUG: AdminService.createSection returned false");
                    JOptionPane.showMessageDialog(panel, "Failed to add section. Verify course ID and instructor ID exist.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                System.out.println("DEBUG: Exception occurred: " + ex.getMessage());
                ex.printStackTrace();
                JOptionPane.showMessageDialog(panel, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        reassignInstructorBtn.addActionListener(e -> {
            int row = sectionTable.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(panel, "Please select a section first.", "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            int sectionId = (int) model.getValueAt(row, 0);
            String newInstructorIdStr = JOptionPane.showInputDialog(panel, "Enter new Instructor ID:", "Reassign Instructor", JOptionPane.QUESTION_MESSAGE);
            
            if (newInstructorIdStr != null && !newInstructorIdStr.trim().isEmpty()) {
                try {
                    int newInstructorId = Integer.parseInt(newInstructorIdStr.trim());
                    if (AdminService.reassignInstructor(sectionId, newInstructorId)) {
                        model.setValueAt(newInstructorId, row, 2);
                        JOptionPane.showMessageDialog(panel, "Instructor reassigned successfully!");
                    } else {
                        JOptionPane.showMessageDialog(panel, "Failed to reassign instructor.", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(panel, "Invalid instructor ID.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        formPanel.setPreferredSize(new java.awt.Dimension(400, 320));
        formPanel.add(addForm);
        
        JScrollPane formScroll = new JScrollPane(formPanel);
        formScroll.setPreferredSize(new java.awt.Dimension(400, 320));
        panel.add(formScroll, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createMaintenancePanel() {
        JPanel panel = new JPanel(new BorderLayout());

        JToggleButton toggleBtn = new JToggleButton("Maintenance Mode: OFF");
        toggleBtn.addActionListener(e -> {
            boolean enable = toggleBtn.isSelected();
            if (AdminService.toggleMaintenanceMode(enable)) {
                toggleBtn.setText(enable ? "Maintenance Mode: ON" : "Maintenance Mode: OFF");
                JOptionPane.showMessageDialog(panel, 
                    "Maintenance mode " + (enable ? "enabled" : "disabled") + " successfully.");
            } else {
                toggleBtn.setSelected(!enable);
                JOptionPane.showMessageDialog(panel, "Failed to toggle maintenance mode.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        JLabel infoLabel = new JLabel(
            "<html><b>Maintenance Mode:</b> When enabled, students and instructors can view data but cannot make changes.<br>" +
            "Administrators retain full access.</html>", 
            SwingConstants.LEFT);

        panel.add(infoLabel, BorderLayout.NORTH);
        panel.add(toggleBtn, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createSettingsPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        JLabel settingsLabel = new JLabel(
            "<html><h2>System Settings</h2>" +
            "<p>Registration Deadline: " + AdminService.getRegistrationDeadline() + "</p>" +
            "<p>Total Active Students: " + AdminService.getTotalStudents() + "</p>" +
            "<p>Total Active Sections: " + AdminService.getTotalSections() + "</p>" +
            "<p>Maintenance Mode: " + (AccessControl.isMaintenanceMode() ? "ON" : "OFF") + "</p></html>");

        panel.add(settingsLabel, BorderLayout.CENTER);

        return panel;
    }
}

