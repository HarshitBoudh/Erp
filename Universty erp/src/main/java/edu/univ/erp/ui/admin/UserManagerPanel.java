package edu.univ.erp.ui.admin;

import edu.univ.erp.auth.Session;
import edu.univ.erp.domain.Student;
import edu.univ.erp.domain.Instructor;
import edu.univ.erp.service.AdminService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.awt.*;
import java.util.List;

public class UserManagerPanel extends JPanel {
    private JTabbedPane tabbedPane;
    private DefaultTableModel studentTableModel;
    private DefaultTableModel instructorTableModel;
    private JTable studentTable;
    private JTable instructorTable;

    public UserManagerPanel() {
        setLayout(new BorderLayout());

        tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Students", createStudentManagementPanel());
        tabbedPane.addTab("Instructors", createInstructorManagementPanel());
        tabbedPane.addTab("Add User", createAddUserPanel());

        add(tabbedPane, BorderLayout.CENTER);

        
        loadAllStudents();
        loadAllInstructors();
    }

    private JPanel createStudentManagementPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        
        String[] studentColumns = {"User ID", "Roll No", "Program", "Year", "Username"};
        studentTableModel = new DefaultTableModel(studentColumns, 0);
        studentTable = new JTable(studentTableModel);
        studentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane studentScrollPane = new JScrollPane(studentTable);
        panel.add(studentScrollPane, BorderLayout.CENTER);

        
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton refreshButton = new JButton("Refresh");
        JButton deleteButton = new JButton("Delete Selected");

        refreshButton.addActionListener(e -> loadAllStudents());
        deleteButton.addActionListener(e -> deleteSelectedStudent());

        buttonPanel.add(refreshButton);
        buttonPanel.add(deleteButton);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createInstructorManagementPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        
        String[] instructorColumns = {"User ID", "Department", "Username"};
        instructorTableModel = new DefaultTableModel(instructorColumns, 0);
        instructorTable = new JTable(instructorTableModel);
        instructorTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane instructorScrollPane = new JScrollPane(instructorTable);
        panel.add(instructorScrollPane, BorderLayout.CENTER);

        
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton refreshButton = new JButton("Refresh");
        JButton deleteButton = new JButton("Delete Selected");

        refreshButton.addActionListener(e -> loadAllInstructors());
        deleteButton.addActionListener(e -> deleteSelectedInstructor());

        buttonPanel.add(refreshButton);
        buttonPanel.add(deleteButton);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createAddUserPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1;
        JTextField usernameField = new JTextField(15);
        formPanel.add(usernameField, gbc);

        
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1;
        JPasswordField passwordField = new JPasswordField(15);
        formPanel.add(passwordField, gbc);

        
        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("Role:"), gbc);
        gbc.gridx = 1;
        String[] roles = {"STUDENT", "INSTRUCTOR"};
        JComboBox<String> roleComboBox = new JComboBox<>(roles);
        formPanel.add(roleComboBox, gbc);

        
        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(new JLabel("Roll No (Student only):"), gbc);
        gbc.gridx = 1;
        JTextField rollNoField = new JTextField(15);
        formPanel.add(rollNoField, gbc);

        gbc.gridx = 0; gbc.gridy = 4;
        formPanel.add(new JLabel("Program (Student only):"), gbc);
        gbc.gridx = 1;
        JTextField programField = new JTextField(15);
        formPanel.add(programField, gbc);

        gbc.gridx = 0; gbc.gridy = 5;
        formPanel.add(new JLabel("Year (Student only):"), gbc);
        gbc.gridx = 1;
        JTextField yearField = new JTextField(5);
        formPanel.add(yearField, gbc);

        
        gbc.gridx = 0; gbc.gridy = 6;
        formPanel.add(new JLabel("Department (Instructor only):"), gbc);
        gbc.gridx = 1;
        JTextField departmentField = new JTextField(15);
        formPanel.add(departmentField, gbc);

        
        roleComboBox.addActionListener(e -> {
            String selectedRole = (String) roleComboBox.getSelectedItem();
            boolean is_student = "STUDENT".equals(selectedRole);
            rollNoField.setVisible(is_student);
            programField.setVisible(is_student);
            yearField.setVisible(is_student);
            departmentField.setVisible(!is_student);
        });

        
        gbc.gridx = 0; gbc.gridy = 7; gbc.gridwidth = 2;
        JButton addButton = new JButton("Add User");
        formPanel.add(addButton, gbc);

        addButton.addActionListener(e -> {
            if (!Session.getInstance().is_admin()) {
                JOptionPane.showMessageDialog(panel, "Admin access required.", "Access Denied", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword());
            String role = (String) roleComboBox.getSelectedItem();

            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(panel, "Username and password are required.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            boolean success = false;
            if ("STUDENT".equals(role)) {
                String rollNo = rollNoField.getText().trim();
                String program = programField.getText().trim();
                int year = 0;
                try {
                    year = Integer.parseInt(yearField.getText().trim());
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(panel, "Year must be a valid number.", "Input Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                if (rollNo.isEmpty() || program.isEmpty()) {
                    JOptionPane.showMessageDialog(panel, "Roll No and Program are required for students.", "Input Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                success = AdminService.createUser(username, role, password, rollNo, program, year, "");
            } else if ("INSTRUCTOR".equals(role)) {
                String department = departmentField.getText().trim();
                if (department.isEmpty()) {
                    JOptionPane.showMessageDialog(panel, "Department is required for instructors.", "Input Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                success = AdminService.createUser(username, role, password, "", "", 0, department);
            }

            if (success) {
                JOptionPane.showMessageDialog(panel, "User created successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
                clearFields(usernameField, passwordField, rollNoField, programField, yearField, departmentField);
                loadAllStudents();
                loadAllInstructors();
            } else {
                JOptionPane.showMessageDialog(panel, "Failed to create user. Username may already exist.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        panel.add(formPanel, BorderLayout.CENTER);
        return panel;
    }

    private void clearFields(JTextField... fields) {
        for (JTextField field : fields) {
            field.setText("");
        }
    }

    private void loadAllStudents() {
        studentTableModel.setRowCount(0);
        List<Student> students = AdminService.getAllStudents();

        for (Student student : students) {
            
            String username = user_name(student.getUserId());
            Object[] row = {
                student.getUserId(),
                student.getRollNumber(),
                student.getProgram(),
                student.getYear(),
                username
            };
            studentTableModel.addRow(row);
        }
    }

    private void loadAllInstructors() {
        instructorTableModel.setRowCount(0);
        List<Instructor> instructors = AdminService.getAllInstructors();

        for (Instructor instructor : instructors) {
            String username = user_name(instructor.getUserId());
            Object[] row = {
                instructor.getUserId(),
                instructor.getDepartment(),
                username
            };
            instructorTableModel.addRow(row);
        }
    }

    private String user_name(int userId) {
        try (java.sql.Connection conn = edu.univ.erp.data.DBConfig.auth();
             PreparedStatement ps = conn.prepareStatement("SELECT username FROM users WHERE user_id = ?")) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getString("username");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "Unknown";
    }

    private void deleteSelectedStudent() {
        int selectedRow = studentTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a student to delete.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int userId = (Integer) studentTableModel.getValueAt(selectedRow, 0);
        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to delete this student? This action cannot be undone.",
            "Confirm Delete", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            boolean success = AdminService.deleteUser(userId);
            if (success) {
                JOptionPane.showMessageDialog(this, "Student deleted successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
                loadAllStudents();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete student.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void deleteSelectedInstructor() {
        int selectedRow = instructorTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select an instructor to delete.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int userId = (Integer) instructorTableModel.getValueAt(selectedRow, 0);
        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to delete this instructor? This action cannot be undone.",
            "Confirm Delete", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            boolean success = AdminService.deleteUser(userId);
            if (success) {
                JOptionPane.showMessageDialog(this, "Instructor deleted successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
                loadAllInstructors();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete instructor.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}

