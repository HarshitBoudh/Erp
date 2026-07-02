package edu.univ.erp.ui.admin;

import edu.univ.erp.service.AdminService;
import edu.univ.erp.domain.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class EditDataPanel extends JPanel {
    private JTabbedPane tabbedPane;
    private JPanel studentEditPanel;
    private JPanel courseEditPanel;
    private JPanel instructorEditPanel;
    private JPanel sectionEditPanel;

    public EditDataPanel() {
        setLayout(new BorderLayout());
        tabbedPane = new JTabbedPane();

        studentEditPanel = createStudentEditPanel();
        courseEditPanel = createCourseEditPanel();
        instructorEditPanel = createInstructorEditPanel();
        sectionEditPanel = createSectionEditPanel();

        tabbedPane.addTab("Students", studentEditPanel);
        tabbedPane.addTab("Courses", courseEditPanel);
        tabbedPane.addTab("Instructors", instructorEditPanel);
        tabbedPane.addTab("Sections", sectionEditPanel);

        add(tabbedPane, BorderLayout.CENTER);
    }

    private JPanel createStudentEditPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] columns = {"User ID", "Name", "Roll Number", "Program", "Year"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable studentTable = new JTable(model);
        studentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        try (java.sql.Connection conn = edu.univ.erp.data.DBConfig.erp();
             java.sql.PreparedStatement ps = conn.prepareStatement(
                 "SELECT u.id, u.username, s.roll_number, s.program, s.year " +
                 "FROM auth_db.users u JOIN students s ON u.id = s.user_id " +
                 "WHERE u.role = 'STUDENT'")) {
            java.sql.ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("u.id"),
                    rs.getString("u.username"),
                    rs.getString("s.roll_number"),
                    rs.getString("s.program"),
                    rs.getInt("s.year")
                });
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }

        JScrollPane scrollPane = new JScrollPane(studentTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        JPanel editForm = new JPanel(new GridLayout(4, 2, 5, 5));
        editForm.setBorder(BorderFactory.createTitledBorder("Edit Student"));
        
        JTextField rollNumberField = new JTextField();
        JTextField programField = new JTextField();
        JTextField yearField = new JTextField();
        JButton editBtn = new JButton("Update Selected Student");

        editBtn.addActionListener(e -> {
            int selectedRow = studentTable.getSelectedRow();
            if (selectedRow < 0) {
                JOptionPane.showMessageDialog(panel, "Please select a student to edit.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            try {
                int userId = (Integer) model.getValueAt(selectedRow, 0);
                String rollNumber = rollNumberField.getText().trim();
                String program = programField.getText().trim();
                int year = Integer.parseInt(yearField.getText().trim());

                if (rollNumber.isEmpty() || program.isEmpty()) {
                    JOptionPane.showMessageDialog(panel, "Roll number and program cannot be empty.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                if (AdminService.updateStudent(userId, rollNumber, program, year)) {
                    JOptionPane.showMessageDialog(panel, "Student updated successfully!");
                    model.setValueAt(rollNumber, selectedRow, 2);
                    model.setValueAt(program, selectedRow, 3);
                    model.setValueAt(year, selectedRow, 4);
                } else {
                    JOptionPane.showMessageDialog(panel, "Failed to update student.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(panel, "Invalid year value.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        studentTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && studentTable.getSelectedRow() >= 0) {
                int row = studentTable.getSelectedRow();
                rollNumberField.setText((String) model.getValueAt(row, 2));
                programField.setText((String) model.getValueAt(row, 3));
                yearField.setText(String.valueOf(model.getValueAt(row, 4)));
            }
        });

        editForm.add(new JLabel("Roll Number:"));
        editForm.add(rollNumberField);
        editForm.add(new JLabel("Program:"));
        editForm.add(programField);
        editForm.add(new JLabel("Year:"));
        editForm.add(yearField);
        editForm.add(new JLabel(""));
        editForm.add(editBtn);

        panel.add(editForm, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createCourseEditPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] columns = {"Course ID", "Code", "Title", "Credits"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable courseTable = new JTable(model);
        courseTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        List<Course> courses = AdminService.getAllCourses();
        for (Course course : courses) {
            model.addRow(new Object[]{
                course.getId(),
                course.getCode(),
                course.getTitle(),
                course.getCredits()
            });
        }

        JScrollPane scrollPane = new JScrollPane(courseTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        JPanel editForm = new JPanel(new GridLayout(3, 2, 5, 5));
        editForm.setBorder(BorderFactory.createTitledBorder("Edit Course"));
        
        JTextField codeField = new JTextField();
        JTextField titleField = new JTextField();
        JTextField creditsField = new JTextField();
        JButton editBtn = new JButton("Update Selected Course");

        editBtn.addActionListener(e -> {
            int selectedRow = courseTable.getSelectedRow();
            if (selectedRow < 0) {
                JOptionPane.showMessageDialog(panel, "Please select a course to edit.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            try {
                int courseId = (Integer) model.getValueAt(selectedRow, 0);
                String code = codeField.getText().trim();
                String title = titleField.getText().trim();
                int credits = Integer.parseInt(creditsField.getText().trim());

                if (code.isEmpty() || title.isEmpty()) {
                    JOptionPane.showMessageDialog(panel, "Code and title cannot be empty.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                if (AdminService.updateCourse(courseId, code, title, credits)) {
                    JOptionPane.showMessageDialog(panel, "Course updated successfully!");
                    
                    model.setValueAt(code, selectedRow, 1);
                    model.setValueAt(title, selectedRow, 2);
                    model.setValueAt(credits, selectedRow, 3);
                } else {
                    JOptionPane.showMessageDialog(panel, "Failed to update course.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(panel, "Invalid credits value.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        courseTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && courseTable.getSelectedRow() >= 0) {
                int row = courseTable.getSelectedRow();
                codeField.setText((String) model.getValueAt(row, 1));
                titleField.setText((String) model.getValueAt(row, 2));
                creditsField.setText(String.valueOf(model.getValueAt(row, 3)));
            }
        });

        editForm.add(new JLabel("Code:"));
        editForm.add(codeField);
        editForm.add(new JLabel("Title:"));
        editForm.add(titleField);
        editForm.add(new JLabel("Credits:"));
        editForm.add(creditsField);
        editForm.add(new JLabel(""));
        editForm.add(editBtn);

        panel.add(editForm, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createInstructorEditPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] columns = {"User ID", "Name", "Department"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable instructorTable = new JTable(model);
        instructorTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        try (java.sql.Connection conn = edu.univ.erp.data.DBConfig.erp();
             java.sql.PreparedStatement ps = conn.prepareStatement(
                 "SELECT u.id, u.username, i.department " +
                 "FROM auth_db.users u JOIN instructors i ON u.id = i.user_id " +
                 "WHERE u.role = 'INSTRUCTOR'")) {
            java.sql.ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("u.id"),
                    rs.getString("u.username"),
                    rs.getString("i.department")
                });
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }

        JScrollPane scrollPane = new JScrollPane(instructorTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        JPanel editForm = new JPanel(new GridLayout(1, 2, 5, 5));
        editForm.setBorder(BorderFactory.createTitledBorder("Edit Instructor"));
        
        JTextField departmentField = new JTextField();
        JButton editBtn = new JButton("Update Selected Instructor");

        editBtn.addActionListener(e -> {
            int selectedRow = instructorTable.getSelectedRow();
            if (selectedRow < 0) {
                JOptionPane.showMessageDialog(panel, "Please select an instructor to edit.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            try {
                int userId = (Integer) model.getValueAt(selectedRow, 0);
                String department = departmentField.getText().trim();

                if (department.isEmpty()) {
                    JOptionPane.showMessageDialog(panel, "Department cannot be empty.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                if (AdminService.updateInstructor(userId, department)) {
                    JOptionPane.showMessageDialog(panel, "Instructor updated successfully!");
                    model.setValueAt(department, selectedRow, 2);
                } else {
                    JOptionPane.showMessageDialog(panel, "Failed to update instructor.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(panel, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        instructorTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && instructorTable.getSelectedRow() >= 0) {
                int row = instructorTable.getSelectedRow();
                departmentField.setText((String) model.getValueAt(row, 2));
            }
        });

        editForm.add(new JLabel("Department:"));
        editForm.add(departmentField);
        editForm.add(editBtn);

        panel.add(editForm, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createSectionEditPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] columns = {"Section ID", "Course ID", "Instructor ID", "Day/Time", "Room", "Capacity"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable sectionTable = new JTable(model);
        sectionTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        List<Section> sections = AdminService.getAllSections();
        for (Section section : sections) {
            model.addRow(new Object[]{
                section.getId(),
                section.getCourseId(),
                section.getInstructorId(),
                section.getDayTime(),
                section.getRoom(),
                section.getCapacity()
            });
        }

        JScrollPane scrollPane = new JScrollPane(sectionTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        JPanel editForm = new JPanel(new GridLayout(5, 2, 5, 5));
        editForm.setBorder(BorderFactory.createTitledBorder("Edit Section"));
        
        JTextField courseIdField = new JTextField();
        JTextField instructorIdField = new JTextField();
        JTextField dayTimeField = new JTextField();
        JTextField roomField = new JTextField();
        JTextField capacityField = new JTextField();
        JButton editBtn = new JButton("Update Selected Section");

        editBtn.addActionListener(e -> {
            int selectedRow = sectionTable.getSelectedRow();
            if (selectedRow < 0) {
                JOptionPane.showMessageDialog(panel, "Please select a section to edit.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            try {
                // Validate all fields are filled
                if (courseIdField.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(panel, "Course ID cannot be empty.", "Error", JOptionPane.ERROR_MESSAGE);
                    courseIdField.requestFocus();
                    return;
                }
                if (instructorIdField.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(panel, "Instructor ID cannot be empty.", "Error", JOptionPane.ERROR_MESSAGE);
                    instructorIdField.requestFocus();
                    return;
                }
                if (capacityField.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(panel, "Capacity cannot be empty.", "Error", JOptionPane.ERROR_MESSAGE);
                    capacityField.requestFocus();
                    return;
                }
                if (dayTimeField.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(panel, "Day/Time cannot be empty.", "Error", JOptionPane.ERROR_MESSAGE);
                    dayTimeField.requestFocus();
                    return;
                }
                if (roomField.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(panel, "Room cannot be empty.", "Error", JOptionPane.ERROR_MESSAGE);
                    roomField.requestFocus();
                    return;
                }

                // Parse numeric fields with specific error messages
                int sectionId;
                int courseId;
                int instructorId;
                int capacity;
                
                try {
                    sectionId = (Integer) model.getValueAt(selectedRow, 0);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(panel, "Invalid section ID.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                try {
                    courseId = Integer.parseInt(courseIdField.getText().trim());
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(panel, "Course ID must be a valid number. Got: '" + courseIdField.getText().trim() + "'", "Error", JOptionPane.ERROR_MESSAGE);
                    courseIdField.requestFocus();
                    return;
                }
                
                try {
                    instructorId = Integer.parseInt(instructorIdField.getText().trim());
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(panel, "Instructor ID must be a valid number. Got: '" + instructorIdField.getText().trim() + "'", "Error", JOptionPane.ERROR_MESSAGE);
                    instructorIdField.requestFocus();
                    return;
                }
                
                try {
                    capacity = Integer.parseInt(capacityField.getText().trim());
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(panel, "Capacity must be a valid number. Got: '" + capacityField.getText().trim() + "'", "Error", JOptionPane.ERROR_MESSAGE);
                    capacityField.requestFocus();
                    return;
                }

                String dayTime = dayTimeField.getText().trim();
                String room = roomField.getText().trim();

                if (AdminService.updateSection(sectionId, courseId, instructorId, dayTime, room, capacity)) {
                    JOptionPane.showMessageDialog(panel, "Section updated successfully!");
                    model.setValueAt(courseId, selectedRow, 1);
                    model.setValueAt(instructorId, selectedRow, 2);
                    model.setValueAt(dayTime, selectedRow, 3);
                    model.setValueAt(room, selectedRow, 4);
                    model.setValueAt(capacity, selectedRow, 5);
                } else {
                    JOptionPane.showMessageDialog(panel, "Failed to update section.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(panel, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                ex.printStackTrace();
            }
        });

        sectionTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && sectionTable.getSelectedRow() >= 0) {
                int row = sectionTable.getSelectedRow();
                courseIdField.setText(String.valueOf(model.getValueAt(row, 1)));
                instructorIdField.setText(String.valueOf(model.getValueAt(row, 2)));
                dayTimeField.setText((String) model.getValueAt(row, 3));
                roomField.setText((String) model.getValueAt(row, 4));
                capacityField.setText(String.valueOf(model.getValueAt(row, 5)));
            }
        });

        editForm.add(new JLabel("Course ID:"));
        editForm.add(courseIdField);
        editForm.add(new JLabel("Instructor ID:"));
        editForm.add(instructorIdField);
        editForm.add(new JLabel("Day/Time:"));
        editForm.add(dayTimeField);
        editForm.add(new JLabel("Room:"));
        editForm.add(roomField);
        editForm.add(new JLabel("Capacity:"));
        editForm.add(capacityField);
        editForm.add(new JLabel(""));
        editForm.add(editBtn);

        panel.add(editForm, BorderLayout.SOUTH);
        return panel;
    }
}


