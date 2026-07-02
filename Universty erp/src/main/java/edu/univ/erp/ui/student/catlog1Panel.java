package edu.univ.erp.ui.student;

import edu.univ.erp.auth.Session;
import edu.univ.erp.service.AccessControl;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class catlog1Panel extends JPanel {
    private JTable courseTable;
    private DefaultTableModel tableModel;

    public catlog1Panel() {
        setLayout(new BorderLayout());

        String[] columnNames = {"Section ID", "Course Code", "Course Title", "Instructor", "Seats Available", "Schedule"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; 
            }
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 0 || columnIndex == 4) return Integer.class; 
                return String.class;
            }
        };
        courseTable = new JTable(tableModel);
        courseTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollPane = new JScrollPane(courseTable);
        add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton registerButton = new JButton("Register for Selected Section");
        JButton refreshButton = new JButton("Refresh catlog1");

        registerButton.addActionListener(e -> registerForSelectedSection());
        refreshButton.addActionListener(e -> loadAvailableSections());

        buttonPanel.add(refreshButton);
        buttonPanel.add(registerButton);
        add(buttonPanel, BorderLayout.SOUTH);

        loadAvailableSections();

        
        courseTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2 && courseTable.getSelectedRow() != -1) {
                    registerForSelectedSection();
                }
            }
        });
    }

    private void loadAvailableSections() {
        tableModel.setRowCount(0);
        try (Connection conn = edu.univ.erp.data.DBConfig.erp();
             PreparedStatement ps = conn.prepareStatement(
                 "SELECT s.id, c.code, c.title, i.department as instructor, " +
                 "(s.capacity - COALESCE(enr.count, 0)) as seats_available, " +
                 "CONCAT(s.day_time, ' ', s.room) as schedule " +
                 "FROM sections s " +
                 "JOIN courses c ON s.course_id = c.id " +
                 "LEFT JOIN instructors i ON s.instructor_id = i.user_id " +
                 "LEFT JOIN (SELECT section_id, COUNT(*) as count " +
                 "          FROM enrollments WHERE status = 'ENROLLED' GROUP BY section_id) enr " +
                 "ON s.id = enr.section_id")) {

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Object[] row = {
                    rs.getInt("id"),
                    rs.getString("code"),
                    rs.getString("title"),
                    rs.getString("instructor"),
                    rs.getInt("seats_available"),
                    rs.getString("schedule")
                };
                tableModel.addRow(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading course catlog1", "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    
    public void refresh() {
        loadAvailableSections();
    }

    private void registerForSelectedSection() {
        if (!AccessControl.canModify()) {
            JOptionPane.showMessageDialog(this, "Registration is not allowed during maintenance mode.", 
                                       "Maintenance Mode", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int selectedRow = courseTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a section from the catlog1.", 
                                       "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Object raw = tableModel.getValueAt(selectedRow, 0);
        int sectionId;
        if (raw instanceof Integer) {
            sectionId = (Integer) raw;
        } else {
            try {
                sectionId = Integer.parseInt(String.valueOf(raw));
            } catch (NumberFormatException nfe) {
                JOptionPane.showMessageDialog(this, "Selected section id is invalid.", "Selection Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }
        int studentId = Session.getInstance().getUserId();

        
        try {
            
            if (edu.univ.erp.service.StudentService.is_studentEnrolled(studentId, sectionId)) {
                JOptionPane.showMessageDialog(this, "You are already enrolled in this section.",
                                              "Duplicate Enrollment", JOptionPane.WARNING_MESSAGE);
                return;
            }

            
            int seats = edu.univ.erp.service.StudentService.getAvailableSeats(sectionId);
            if (seats <= 0) {
                JOptionPane.showMessageDialog(this, "Section full.", "Registration Failed", JOptionPane.WARNING_MESSAGE);
                return;
            }

            boolean ok = edu.univ.erp.service.StudentService.registerForSection(studentId, sectionId);
            if (ok) {
                JOptionPane.showMessageDialog(this, "Successfully registered for the selected section.");
                loadAvailableSections(); 
                
                java.awt.Container top = javax.swing.SwingUtilities.getWindowAncestor(this);
                if (top != null) {
                    javax.swing.JTabbedPane tabs = findTabbedPane(top);
                    if (tabs != null) {
                        for (int i = 0; i < tabs.getTabCount(); i++) {
                            java.awt.Component comp = tabs.getComponentAt(i);
                            if (comp instanceof MyRegistrationsPanel) {
                                ((MyRegistrationsPanel) comp).refresh();
                            } else if (comp instanceof TimetablePanel) {
                                ((TimetablePanel) comp).refresh();
                            }
                        }
                    }
                }
            } else {
                JOptionPane.showMessageDialog(this, "Registration failed. Please try again or contact admin.",
                                              "Registration Failed", JOptionPane.ERROR_MESSAGE);
            }

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error during registration: " + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private javax.swing.JTabbedPane findTabbedPane(java.awt.Container c) {
        
        java.awt.Container p = this.getParent();
        while (p != null) {
            if (p instanceof javax.swing.JTabbedPane) return (javax.swing.JTabbedPane) p;
            p = p.getParent();
        }

        
        if (c == null) return null;
        for (java.awt.Component comp : c.getComponents()) {
            if (comp instanceof javax.swing.JTabbedPane) return (javax.swing.JTabbedPane) comp;
            if (comp instanceof java.awt.Container) {
                javax.swing.JTabbedPane t = findTabbedPane((java.awt.Container) comp);
                if (t != null) return t;
            }
        }
        return null;
    }
}   

