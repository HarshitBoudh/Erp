package edu.univ.erp.ui.instructor;

import edu.univ.erp.util.UIHelper;
import edu.univ.erp.service.InstructorService;
import edu.univ.erp.auth.Session;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class EnrolledStudentsPanel extends JPanel {
    private JTable studentsTable;
    private JLabel sectionInfoLabel;
    private int currentSectionId;

    public EnrolledStudentsPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        sectionInfoLabel = new JLabel("Select a section to view enrolled students");
        sectionInfoLabel.setFont(new Font("Arial", Font.BOLD, 12));
        headerPanel.add(sectionInfoLabel);
        add(headerPanel, BorderLayout.NORTH);

        studentsTable = new JTable();
        studentsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(studentsTable);
        add(scrollPane, BorderLayout.CENTER);

        currentSectionId = -1;
    }

    public void loadEnrolledStudents(int sectionId) {
        currentSectionId = sectionId;
        try {
            int instructorId = Session.getInstance().getUserId();
            
            try (Connection conn = edu.univ.erp.data.DBConfig.erp();
                 PreparedStatement ps = conn.prepareStatement(
                         "SELECT s.user_id, s.name, s.roll_no, s.email, e.status, e.enrollment_date " +
                         "FROM enrollments e " +
                         "JOIN students s ON e.student_id = s.user_id " +
                         "JOIN sections sec ON e.section_id = sec.id " +
                         "WHERE e.section_id = ? AND sec.instructor_id = ? " +
                         "ORDER BY s.roll_no")) {
                
                ps.setInt(1, sectionId);
                ps.setInt(2, instructorId);
                
                ResultSet rs = ps.executeQuery();
                
                DefaultTableModel model = new DefaultTableModel();
                model.addColumn("Student ID");
                model.addColumn("Name");
                model.addColumn("Roll No");
                model.addColumn("Email");
                model.addColumn("Status");
                model.addColumn("Enrollment Date");
                model.setColumnIdentifiers(new String[]{"Student ID", "Name", "Roll No", "Email", "Status", "Enrollment Date"});
                
                int count = 0;
                while (rs.next()) {
                    model.addRow(new Object[]{
                        rs.getInt("user_id"),
                        rs.getString("name"),
                        rs.getString("roll_no"),
                        rs.getString("email"),
                        rs.getString("status"),
                        rs.getDate("enrollment_date")
                    });
                    count++;
                }
                
                studentsTable.setModel(model);
                studentsTable.setEnabled(false);
                
                sectionInfoLabel.setText("Section ID: " + sectionId + " | Total Enrolled Students: " + count);
            }
        } catch (Exception e) {
            UIHelper.showError((JFrame) SwingUtilities.getWindowAncestor(this),
                "Error", "Failed to load enrolled students: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void clear() {
        DefaultTableModel model = new DefaultTableModel();
        model.addColumn("Student ID");
        model.addColumn("Name");
        model.addColumn("Roll No");
        model.addColumn("Email");
        model.addColumn("Status");
        model.addColumn("Enrollment Date");
        studentsTable.setModel(model);
        sectionInfoLabel.setText("Select a section to view enrolled students");
        currentSectionId = -1;
    }
}
