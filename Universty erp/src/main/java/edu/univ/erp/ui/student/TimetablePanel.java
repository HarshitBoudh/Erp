package edu.univ.erp.ui.student;

import edu.univ.erp.auth.Session;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class TimetablePanel extends JPanel {
    private JTable timetableTable;
    private DefaultTableModel tableModel;

    public TimetablePanel() {
        setLayout(new BorderLayout());

        
        String[] columnNames = {"Day/Time", "Course Code", "Course Title", "Section ID", "Room", "Instructor"};
        tableModel = new DefaultTableModel(columnNames, 0);
        timetableTable = new JTable(tableModel);
        timetableTable.setEnabled(false); 

        JScrollPane scrollPane = new JScrollPane(timetableTable);
        add(scrollPane, BorderLayout.CENTER);

        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton refreshButton = new JButton("Refresh Timetable");
        refreshButton.addActionListener(e -> loadStudentTimetable());
        buttonPanel.add(refreshButton);
        add(buttonPanel, BorderLayout.SOUTH);

        
        loadStudentTimetable();
    }

    private void loadStudentTimetable() {
        tableModel.setRowCount(0);
        int studentId = Session.getInstance().getUserId();

        try (Connection conn = edu.univ.erp.data.DBConfig.erp()) {
            String sql = "SELECT s.day_time, c.code, c.title, e.section_id, s.room, i.department as instructor " +
                       "FROM enrollments e " +
                       "JOIN sections s ON e.section_id = s.id " +
                       "JOIN courses c ON s.course_id = c.id " +
                       "LEFT JOIN instructors i ON s.instructor_id = i.user_id " +
                       "WHERE e.student_id = ? AND e.status = 'ENROLLED' " +
                       "ORDER BY FIELD(s.day_time, 'Monday', 'Tuesday', 'Wednesday', 'Thursday', 'Friday', 'Saturday'), s.day_time";

            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, studentId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Object[] row = {
                    rs.getString("day_time"),
                    rs.getString("code"),
                    rs.getString("title"),
                    rs.getInt("section_id"),
                    rs.getString("room"),
                    rs.getString("instructor")
                };
                tableModel.addRow(row);
            }

            
            if (tableModel.getRowCount() == 0) {
                JLabel noCoursesLabel = new JLabel("No courses currently enrolled.", SwingConstants.CENTER);
                noCoursesLabel.setFont(new Font("Arial", Font.ITALIC, 14));
                JPanel messagePanel = new JPanel(new BorderLayout());
                messagePanel.add(noCoursesLabel, BorderLayout.CENTER);
                removeAll();
                add(messagePanel, BorderLayout.CENTER);
                revalidate();
                repaint();
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, 
                "Error loading timetable: " + e.getMessage(), 
                "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    
    public void refresh() {
        loadStudentTimetable();
    }
}

