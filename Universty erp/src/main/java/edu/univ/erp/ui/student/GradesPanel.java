package edu.univ.erp.ui.student;

import edu.univ.erp.auth.Session;
import edu.univ.erp.util.CSVExporter;
import edu.univ.erp.util.PDFExporter;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class GradesPanel extends JPanel {
    private JTable gradesTable;
    private DefaultTableModel tableModel;

    public GradesPanel() {
        setLayout(new BorderLayout());

        JPanel top = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton csvBtn = new JButton("Export CSV");
        JButton pdfBtn = new JButton("Export PDF");
        JButton refreshBtn = new JButton("Refresh");

        csvBtn.addActionListener(e -> exportCsv());
        pdfBtn.addActionListener(e -> exportPdf());
        refreshBtn.addActionListener(e -> loadGrades());

        top.add(refreshBtn);
        top.add(csvBtn);
        top.add(pdfBtn);
        add(top, BorderLayout.NORTH);

        String[] cols = {"Course Code", "Course Title", "Credits", "Score", "GPA (4.0)", "Semester"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        gradesTable = new JTable(tableModel);
        gradesTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(gradesTable), BorderLayout.CENTER);

        loadGrades();
    }

    public void loadGrades() {
        tableModel.setRowCount(0);
        int studentId = Session.getInstance().getUserId();

        String sql = "SELECT c.code, c.title, c.credits, g.score, g.final_grade, s.semester " +
                     "FROM enrollments e " +
                     "JOIN sections s ON e.section_id = s.id " +
                     "JOIN courses c ON s.course_id = c.id " +
                     "LEFT JOIN grades g ON e.id = g.enrollment_id " +
                     "WHERE e.student_id = ? AND e.status = 'ENROLLED' " +
                     "ORDER BY s.year, s.semester";

        try (Connection conn = edu.univ.erp.data.DBConfig.erp();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Object[] row = new Object[6];
                row[0] = rs.getString("code");
                row[1] = rs.getString("title");
                row[2] = rs.getInt("credits");
                Double score = rs.getObject("score") == null ? null : rs.getDouble("score");
                Double fg = rs.getObject("final_grade") == null ? null : rs.getDouble("final_grade");
                row[3] = score == null ? "N/A" : String.format("%.2f", score);
                row[4] = fg == null ? "N/A" : String.format("%.2f", fg);
                row[5] = rs.getString("semester");
                tableModel.addRow(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Failed to load grades: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void exportCsv() {
        int userId = Session.getInstance().getUserId();
        try {
            List<String> lines = new ArrayList<>();
            lines.add("Course Code,Course Title,Credits,Score,GPA,Semester");
            for (int r = 0; r < tableModel.getRowCount(); r++) {
                String code = String.valueOf(tableModel.getValueAt(r, 0));
                String title = String.valueOf(tableModel.getValueAt(r, 1));
                String credits = String.valueOf(tableModel.getValueAt(r, 2));
                String score = String.valueOf(tableModel.getValueAt(r, 3));
                String gpa = String.valueOf(tableModel.getValueAt(r, 4));
                String sem = String.valueOf(tableModel.getValueAt(r, 5));
                String line = String.format("%s,%s,%s,%s,%s,%s",
                        escapeCsv(code), escapeCsv(title), credits, score, gpa, escapeCsv(sem));
                lines.add(line);
            }

            Path out = new java.io.File("transcript_" + userId + ".csv").toPath();
            CSVExporter.exportLines(out, lines);
            JOptionPane.showMessageDialog(this, "CSV exported to " + out.toAbsolutePath(), "Export Successful", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "CSV export failed: " + ex.getMessage(), "Export Failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void exportPdf() {
        PDFExporter.exportTranscript(Session.getInstance().getUserId());
        JOptionPane.showMessageDialog(this, "Transcript exported (text format). See project root.", "Export Successful", JOptionPane.INFORMATION_MESSAGE);
    }

    private static String escapeCsv(String s) {
        if (s == null) return "";
        String out = s.replace("\"", "\"\"");
        if (out.contains(",") || out.contains("\n") || out.contains("\"")) {
            return "\"" + out + "\"";
        }
        return out;
    }

    public void refresh() { loadGrades(); }
}


