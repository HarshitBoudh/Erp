package edu.univ.erp.ui.admin;

import edu.univ.erp.service.AdminService;
import edu.univ.erp.service.StudentService;
import edu.univ.erp.data.DBConfig;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class EnrollStudentsPanel extends JPanel {
    private JComboBox<String> sectionCombo;
    private DefaultTableModel enrollmentModel;
    private JTable enrollmentTable;
    private JComboBox<String> studentCombo;

    public EnrollStudentsPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Top panel for selecting section
        JPanel selectPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        selectPanel.setBorder(BorderFactory.createTitledBorder("Select Section & Student to Enroll"));
        
        selectPanel.add(new JLabel("Section:"));
        sectionCombo = new JComboBox<>();
        selectPanel.add(sectionCombo);
        
        selectPanel.add(new JLabel("Student:"));
        studentCombo = new JComboBox<>();
        selectPanel.add(studentCombo);
        
        JButton enrollBtn = new JButton("Enroll Student");
        selectPanel.add(enrollBtn);

        add(selectPanel, BorderLayout.NORTH);

        // Middle panel showing enrolled students for selected section
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBorder(BorderFactory.createTitledBorder("Students Enrolled in Selected Section"));
        
        String[] columns = {"Enrollment ID", "Student ID", "Student Name", "Roll Number", "Status", "Enrolled Date"};
        enrollmentModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        enrollmentTable = new JTable(enrollmentModel);
        enrollmentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        JScrollPane scrollPane = new JScrollPane(enrollmentTable);
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        add(tablePanel, BorderLayout.CENTER);

        // Bottom panel for dropping students
        JPanel dropPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton dropBtn = new JButton("Drop Selected Student");
        dropPanel.add(dropBtn);
        add(dropPanel, BorderLayout.SOUTH);

        // Populate sections and load initial data
        loadSections();
        loadAllStudents();

        // Section selection listener
        sectionCombo.addActionListener(e -> {
            loadEnrolledStudents();
        });

        // Enroll button action
        enrollBtn.addActionListener(e -> {
            String selectedSection = (String) sectionCombo.getSelectedItem();
            String selectedStudent = (String) studentCombo.getSelectedItem();
            
            if (selectedSection == null || selectedStudent == null) {
                JOptionPane.showMessageDialog(this, "Please select both section and student.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            try {
                int sectionId = Integer.parseInt(selectedSection.split(" - ")[0].trim());
                int studentId = Integer.parseInt(selectedStudent.split(" - ")[0].trim());
                
                if (StudentService.registerForSection(studentId, sectionId)) {
                    JOptionPane.showMessageDialog(this, "Student enrolled successfully!");
                    loadEnrolledStudents();
                    loadAllStudents();
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to enroll student. They may already be enrolled or section is full.", 
                        "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                ex.printStackTrace();
            }
        });

        // Drop button action
        dropBtn.addActionListener(e -> {
            int selectedRow = enrollmentTable.getSelectedRow();
            if (selectedRow < 0) {
                JOptionPane.showMessageDialog(this, "Please select a student to drop.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            try {
                int enrollmentId = (int) enrollmentModel.getValueAt(selectedRow, 0);
                int studentId = (int) enrollmentModel.getValueAt(selectedRow, 1);
                
                if (AdminService.dropStudentFromSection(enrollmentId)) {
                    JOptionPane.showMessageDialog(this, "Student dropped successfully!");
                    loadEnrolledStudents();
                    loadAllStudents();
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to drop student.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                ex.printStackTrace();
            }
        });
    }

    private void loadSections() {
        sectionCombo.removeAllItems();
        try (Connection conn = DBConfig.erp();
             PreparedStatement ps = conn.prepareStatement(
                "SELECT s.id, c.code, s.instructor_id, i.user_id FROM sections s " +
                "JOIN courses c ON s.course_id = c.id " +
                "JOIN instructors i ON s.instructor_id = i.user_id " +
                "ORDER BY c.code")) {
            
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                int sectionId = rs.getInt("s.id");
                String courseCode = rs.getString("c.code");
                int instructorId = rs.getInt("i.user_id");
                
                String instructorName = getInstructorName(instructorId);
                sectionCombo.addItem(sectionId + " - " + courseCode + " (Instructor: " + instructorName + ")");
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void loadAllStudents() {
        studentCombo.removeAllItems();
        try (Connection conn = DBConfig.erp();
             PreparedStatement ps = conn.prepareStatement(
                "SELECT u.id, u.username, s.roll_number FROM auth_db.users u " +
                "JOIN students s ON u.id = s.user_id " +
                "WHERE u.role = 'STUDENT' " +
                "ORDER BY u.username")) {
            
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                int studentId = rs.getInt("u.id");
                String username = rs.getString("u.username");
                String rollNumber = rs.getString("s.roll_number");
                
                studentCombo.addItem(studentId + " - " + username + " (" + rollNumber + ")");
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void loadEnrolledStudents() {
        enrollmentModel.setRowCount(0);
        
        String selectedSection = (String) sectionCombo.getSelectedItem();
        if (selectedSection == null) {
            return;
        }
        
        try {
            int sectionId = Integer.parseInt(selectedSection.split(" - ")[0].trim());
            
            try (Connection conn = DBConfig.erp();
                 PreparedStatement ps = conn.prepareStatement(
                    "SELECT e.id, e.student_id, u.username, s.roll_number, e.status, e.enrollment_date " +
                    "FROM enrollments e " +
                    "JOIN auth_db.users u ON e.student_id = u.id " +
                    "JOIN students s ON e.student_id = s.user_id " +
                    "WHERE e.section_id = ? " +
                    "ORDER BY u.username")) {
                
                ps.setInt(1, sectionId);
                ResultSet rs = ps.executeQuery();
                
                while (rs.next()) {
                    enrollmentModel.addRow(new Object[]{
                        rs.getInt("e.id"),
                        rs.getInt("e.student_id"),
                        rs.getString("u.username"),
                        rs.getString("s.roll_number"),
                        rs.getString("e.status"),
                        rs.getTimestamp("e.enrollment_date")
                    });
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private String getInstructorName(int instructorId) {
        try (Connection conn = DBConfig.erp();
             PreparedStatement ps = conn.prepareStatement(
                "SELECT u.username FROM auth_db.users u WHERE u.id = ?")) {
            
            ps.setInt(1, instructorId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getString("u.username");
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return "Unknown";
    }
}
