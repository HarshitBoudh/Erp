package edu.univ.erp.ui.student;

import edu.univ.erp.auth.Session;
import edu.univ.erp.util.PDFExporter;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;

public class TranscriptDialog extends JDialog {
    private JTable transcriptTable;
    private DefaultTableModel tableModel;

    public TranscriptDialog(Frame parent) {
        super(parent, "Academic Transcript", true);
        
        setSize(800, 480);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton csvButton = new JButton("Download Transcript as CSV");
        JButton pdfButton = new JButton("Download Transcript as PDF");
        JButton closeButton = new JButton("Close");

        csvButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                
                int userId = Session.getInstance().getUserId();
                javax.swing.JFileChooser chooser = new javax.swing.JFileChooser();
                chooser.setSelectedFile(new java.io.File("transcript_" + userId + ".csv"));
                int rc = chooser.showSaveDialog(TranscriptDialog.this);
                if (rc == javax.swing.JFileChooser.APPROVE_OPTION) {
                    java.io.File out = chooser.getSelectedFile();
                    try {
                        java.util.List<String> lines = new java.util.ArrayList<>();
                        lines.add("Course Code,Course Title,Credits,Grade,Grade Points,Semester");

                        try (java.sql.Connection conn = edu.univ.erp.data.DBConfig.erp();
                             java.sql.PreparedStatement ps = conn.prepareStatement(
                                 "SELECT c.code, c.title, c.credits, g.final_grade, (g.final_grade * c.credits) as grade_points, s.semester " +
                                 "FROM enrollments e JOIN sections s ON e.section_id = s.id JOIN courses c ON s.course_id = c.id " +
                                 "JOIN grades g ON e.id = g.enrollment_id " +
                                 "WHERE e.student_id = ? AND g.component = 'final' AND e.status = 'ENROLLED' ORDER BY s.year, s.semester")) {

                            ps.setInt(1, userId);
                            java.sql.ResultSet rs = ps.executeQuery();
                            while (rs.next()) {
                                String courseCode = rs.getString("code");
                                String courseTitle = rs.getString("title");
                                int credits = rs.getInt("credits");
                                double finalGrade = rs.getDouble("final_grade");
                                double gradePoints = rs.getDouble("grade_points");
                                String semester = rs.getString("semester");

                                String line = String.format("%s,%s,%d,%.2f,%.2f,%s",
                                        escapeCsv(courseCode), escapeCsv(courseTitle), credits, finalGrade, gradePoints, escapeCsv(semester));
                                lines.add(line);
                            }
                        }

                        edu.univ.erp.util.CSVExporter.exportLines(out.toPath(), lines);
                        JOptionPane.showMessageDialog(TranscriptDialog.this, "Transcript exported to " + out.getAbsolutePath(), "Export Successful", JOptionPane.INFORMATION_MESSAGE);
                    } catch (Exception ex) {
                        ex.printStackTrace();
                        JOptionPane.showMessageDialog(TranscriptDialog.this, "Failed to export CSV: " + ex.getMessage(), "Export Failed", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }
        });

        pdfButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                PDFExporter.exportTranscript(Session.getInstance().getUserId());
                JOptionPane.showMessageDialog(TranscriptDialog.this,
                    "Transcript has been exported as transcript.pdf",
                    "Export Successful", JOptionPane.INFORMATION_MESSAGE);
            }
        });


        closeButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });

        
        buttonPanel.add(csvButton);
        buttonPanel.add(pdfButton);
        buttonPanel.add(closeButton);

        String[] columnNames = {"Course Code", "Course Title", "Credits", "Grade", "Grade Points", "Semester"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        transcriptTable = new JTable(tableModel);

        JScrollPane scrollPane = new JScrollPane(transcriptTable);
        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        loadTranscript();
    }

    private void loadTranscript() {
        tableModel.setRowCount(0);
        int studentId = Session.getInstance().getUserId();

        try (Connection conn = edu.univ.erp.data.DBConfig.erp()) {
            String sql = "SELECT c.code, c.title, c.credits, g.final_grade, " +
                        "(g.final_grade * c.credits) as grade_points, s.semester " +
                        "FROM enrollments e " +
                        "JOIN sections s ON e.section_id = s.id " +
                        "JOIN courses c ON s.course_id = c.id " +
                        "JOIN grades g ON e.id = g.enrollment_id " +
                        "WHERE e.student_id = ? AND g.component = 'final' AND e.status = 'ENROLLED' " +
                        "ORDER BY s.year, s.semester";

            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, studentId);
            ResultSet rs = ps.executeQuery();

            double totalGradePoints = 0.0;
            int totalCredits = 0;

            while (rs.next()) {
                String courseCode = rs.getString("code");
                String courseTitle = rs.getString("title");
                int credits = rs.getInt("credits");
                Double finalGrade = rs.getDouble("final_grade");
                double gradePoints = rs.getDouble("grade_points");
                String semester = rs.getString("semester");

                
                Object[] row = {
                    courseCode,
                    courseTitle,
                    credits,
                    finalGrade != 0 ? String.format("%.2f", finalGrade) : "IP",
                    String.format("%.2f", gradePoints),
                    semester
                };
                tableModel.addRow(row);

                if (finalGrade != 0) {
                    totalGradePoints += gradePoints;
                    totalCredits += credits;
                }
            }

            
            if (totalCredits > 0) {
                double gpa = totalGradePoints / totalCredits;
                String gpaMessage = String.format("Cumulative GPA: %.2f (Total Credits: %d)", gpa, totalCredits);
                JLabel gpaLabel = new JLabel(gpaMessage);
                gpaLabel.setFont(new Font("Arial", Font.BOLD, 14));
                JPanel statsPanel = new JPanel(new BorderLayout());
                statsPanel.add(gpaLabel, BorderLayout.CENTER);
                add(statsPanel, BorderLayout.NORTH);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading transcript: " + e.getMessage(),
                                       "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static String escapeCsv(String s) {
        if (s == null) return "";
        String out = s.replace("\"", "\"\"");
        if (out.contains(",") || out.contains("\n") || out.contains("\"")) {
            return "\"" + out + "\"";
        }
        return out;
    }
}

