package edu.univ.erp.ui.student;

import edu.univ.erp.auth.Session;
import edu.univ.erp.service.StudentService;
import edu.univ.erp.util.UIHelper;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class MyRegistrationsPanel extends JPanel {
    private JTable regsTable;
    private DefaultTableModel tableModel;

    public MyRegistrationsPanel() {
        setLayout(new BorderLayout());

        String[] cols = {"Section ID", "Course Code", "Course Title", "Instructor", "Schedule"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 0) return Integer.class;
                return String.class;
            }
        };

        regsTable = new JTable(tableModel);
        regsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane sp = new JScrollPane(regsTable);
        add(sp, BorderLayout.CENTER);

        
        regsTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2 && regsTable.getSelectedRow() != -1) {
                    dropSelected();
                }
            }
        });

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton refresh = new JButton("Refresh");
        JButton drop = new JButton("Drop Selected Section");
        refresh.addActionListener(e -> loadRegistrations());
        drop.addActionListener(e -> dropSelected());
        bottom.add(refresh);
        bottom.add(drop);
        add(bottom, BorderLayout.SOUTH);

        loadRegistrations();
    }

    private void loadRegistrations() {
        tableModel.setRowCount(0);
        int studentId = Session.getInstance().getUserId();

        try (Connection conn = edu.univ.erp.data.DBConfig.erp();
             PreparedStatement ps = conn.prepareStatement(
                 "SELECT e.section_id, c.code, c.title, i.department as instructor, CONCAT(s.day_time, ' ', s.room) as schedule " +
                 "FROM enrollments e JOIN sections s ON e.section_id = s.id JOIN courses c ON s.course_id = c.id " +
                 "LEFT JOIN instructors i ON s.instructor_id = i.user_id " +
                 "WHERE e.student_id = ? AND e.status = 'ENROLLED' ORDER BY s.year, s.semester")) {

            ps.setInt(1, studentId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Object[] row = {
                    rs.getInt("section_id"),
                    rs.getString("code"),
                    rs.getString("title"),
                    rs.getString("instructor"),
                    rs.getString("schedule")
                };
                tableModel.addRow(row);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            UIHelper.showError(getParentFrame(), "Error", "Failed to load registrations: " + e.getMessage());
        }
    }

    
    public void refresh() {
        loadRegistrations();
    }

    private void dropSelected() {
        int r = regsTable.getSelectedRow();
        if (r == -1) {
            UIHelper.showWarning(getParentFrame(), "No Selection", "Please select a registration to drop.");
            return;
        }
        int sectionId = (Integer) tableModel.getValueAt(r, 0);
        int studentId = Session.getInstance().getUserId();

        if (!UIHelper.showConfirm(getParentFrame(), "Confirm Drop", "Are you sure you want to drop this section?")) return;

        boolean ok = StudentService.dropFromSection(studentId, sectionId);
        if (ok) {
            UIHelper.showSuccess(getParentFrame(), "Dropped", "Section dropped successfully.");
            loadRegistrations();
            
            refreshSiblingPanels();
        } else {
            UIHelper.showError(getParentFrame(), "Drop Failed", "Unable to drop section. It may be past the deadline or an error occurred.");
        }
    }

    private JFrame getParentFrame() {
        java.awt.Container w = javax.swing.SwingUtilities.getWindowAncestor(this);
        if (w instanceof JFrame) return (JFrame) w;
        return null;
    }

    private void refreshSiblingPanels() {
        
        javax.swing.JTabbedPane tabPane = findTabbedPane(this.getParent());
        if (tabPane != null) {
            for (int i = 0; i < tabPane.getTabCount(); i++) {
                java.awt.Component comp = tabPane.getComponentAt(i);
                if (comp instanceof TimetablePanel) {
                    ((TimetablePanel) comp).refresh();
                } else if (comp instanceof catlog1Panel) {
                    ((catlog1Panel) comp).refresh();
                }
            }
        }
    }

    private javax.swing.JTabbedPane findTabbedPane(java.awt.Container c) {
        if (c == null) return null;
        java.awt.Container p = c;
        while (p != null) {
            if (p instanceof javax.swing.JTabbedPane) return (javax.swing.JTabbedPane) p;
            p = p.getParent();
        }
        if (c instanceof java.awt.Container) {
            for (java.awt.Component comp : c.getComponents()) {
                if (comp instanceof javax.swing.JTabbedPane) return (javax.swing.JTabbedPane) comp;
                if (comp instanceof java.awt.Container) {
                    javax.swing.JTabbedPane t = findTabbedPane((java.awt.Container) comp);
                    if (t != null) return t;
                }
            }
        }
        return null;
    }
}


