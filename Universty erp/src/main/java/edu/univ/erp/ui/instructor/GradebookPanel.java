package edu.univ.erp.ui.instructor;

import edu.univ.erp.auth.Session;
import edu.univ.erp.service.InstructorService;
import edu.univ.erp.service.AccessControl;
import edu.univ.erp.data.DBConfig;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class GradebookPanel extends JPanel {
    private JComboBox<Integer> sectionComboBox;
    private JTable gradebookTable;
    private DefaultTableModel tableModel;
    private JButton computeGradesButton;
    private JButton exportGradesButton;
    private JButton saveChangesButton;
    private Integer initialSectionId;

    public GradebookPanel() {
        this(null);
    }

    public GradebookPanel(Integer sectionId) {
        this.initialSectionId = sectionId;
        setLayout(new BorderLayout());

        
        JPanel weightPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        weightPanel.add(new JLabel("Assessment 1:"));
        JTextField comp1Label = new JTextField("Quiz", 8);
        weightPanel.add(comp1Label);
        weightPanel.add(new JLabel("Weight (%):"));
        JTextField comp1Weight = new JTextField("20", 3);
        weightPanel.add(comp1Weight);

        weightPanel.add(new JLabel(" "));

        weightPanel.add(new JLabel("Assessment 2:"));
        JTextField comp2Label = new JTextField("Midterm", 8);
        weightPanel.add(comp2Label);
        weightPanel.add(new JLabel("Weight (%):"));
        JTextField comp2Weight = new JTextField("30", 3);
        weightPanel.add(comp2Weight);

        weightPanel.add(new JLabel(" "));

        weightPanel.add(new JLabel("Assessment 3:"));
        JTextField comp3Label = new JTextField("EndSem", 8);
        weightPanel.add(comp3Label);
        weightPanel.add(new JLabel("Weight (%):"));
        JTextField comp3Weight = new JTextField("50", 3);
        weightPanel.add(comp3Weight);

        add(weightPanel, BorderLayout.BEFORE_FIRST_LINE);

        
        JPanel selectionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        selectionPanel.add(new JLabel("Select Section:"));
        
        sectionComboBox = new JComboBox<>();
        selectionPanel.add(sectionComboBox);

        computeGradesButton = new JButton("Compute Final Grades");
        exportGradesButton = new JButton("Export Grades to CSV");
        saveChangesButton = new JButton("Save Changes");
        
        selectionPanel.add(computeGradesButton);
        selectionPanel.add(saveChangesButton);
        selectionPanel.add(exportGradesButton);

        add(selectionPanel, BorderLayout.NORTH);

        
        String[] columnNames = {"Student Roll No", "Student Program", "Quiz Average", "Midterm", "End Semester", "Final Grade"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public Class<?> getColumnClass(int column) {
                return column < 2 ? String.class : Double.class;
            }
        };
        gradebookTable = new JTable(tableModel);
        
        
        gradebookTable.getColumnModel().getColumn(2).setCellEditor(new DefaultCellEditor(new JTextField()));
        gradebookTable.getColumnModel().getColumn(3).setCellEditor(new DefaultCellEditor(new JTextField()));
        gradebookTable.getColumnModel().getColumn(4).setCellEditor(new DefaultCellEditor(new JTextField()));

        JScrollPane scrollPane = new JScrollPane(gradebookTable);
        add(scrollPane, BorderLayout.CENTER);

        
        sectionComboBox.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Integer selectedSectionId = (Integer) sectionComboBox.getSelectedItem();
                if (selectedSectionId != null) {
                    loadGradebookForSection(selectedSectionId);
                }
            }
        });

        computeGradesButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Integer selectedSectionId = (Integer) sectionComboBox.getSelectedItem();
                if (selectedSectionId != null) {
                    if (!AccessControl.canModify()) {
                        JOptionPane.showMessageDialog(GradebookPanel.this, 
                            "Cannot compute final grades during maintenance mode.", 
                            "Maintenance Mode", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                    
                    
                    try {
                        String label1 = comp1Label.getText().trim();
                        String label2 = comp2Label.getText().trim();
                        String label3 = comp3Label.getText().trim();
                        double w1 = Double.parseDouble(comp1Weight.getText().trim()) / 100.0;
                        double w2 = Double.parseDouble(comp2Weight.getText().trim()) / 100.0;
                        double w3 = Double.parseDouble(comp3Weight.getText().trim()) / 100.0;
                        double sum = w1 + w2 + w3;
                        if (Math.abs(sum - 1.0) > 0.001) {
                            JOptionPane.showMessageDialog(GradebookPanel.this,
                                    "Weights must sum to 100% (e.g. 20,30,50). Current sum: " + (sum*100) + "%",
                                    "Invalid Weights", JOptionPane.ERROR_MESSAGE);
                            return;
                        }

                        int result = JOptionPane.showConfirmDialog(GradebookPanel.this,
                                "This will compute final grades for all students in the selected section " +
                                        "using the weights: " + (int)(w1*100) + "% " + label1 + ", " + (int)(w2*100) + "% " + label2 + ", " + (int)(w3*100) + "% " + label3 + ".\nThis action cannot be undone. Continue?",
                                "Confirm Final Grade Computation", JOptionPane.YES_NO_OPTION);

                        if (result == JOptionPane.YES_OPTION) {
                            
                            String compKey1 = label1.toLowerCase().replaceAll("\\s+", "");
                            String compKey2 = label2.toLowerCase().replaceAll("\\s+", "");
                            String compKey3 = label3.toLowerCase().replaceAll("\\s+", "");

                            Map<Integer, Double> finalGrades = InstructorService.computeFinalGradesWithWeights(selectedSectionId, w1, compKey1, w2, compKey2, w3, compKey3);
                            if (!finalGrades.isEmpty()) {
                                JOptionPane.showMessageDialog(GradebookPanel.this,
                                        "Final grades have been successfully computed for " + finalGrades.size() + " students.");
                                loadGradebookForSection(selectedSectionId); 
                                showSectionStats(selectedSectionId, compKey1, compKey2, compKey3);
                            } else {
                                JOptionPane.showMessageDialog(GradebookPanel.this,
                                        "No final grades were computed. Ensure that sufficient component scores have been entered.",
                                        "No Grades Computed", JOptionPane.WARNING_MESSAGE);
                            }
                        }

                    } catch (NumberFormatException nfe) {
                        JOptionPane.showMessageDialog(GradebookPanel.this, "Invalid weight values. Use numeric percentages.", "Input Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }
        });

        saveChangesButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (!AccessControl.canModify()) {
                    JOptionPane.showMessageDialog(GradebookPanel.this, 
                        "Cannot save changes during maintenance mode.", 
                        "Maintenance Mode", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                
                Integer selectedSectionId = (Integer) sectionComboBox.getSelectedItem();
                if (selectedSectionId != null) {
                    int updatedRows = saveGradebookChanges(selectedSectionId);
                    if (updatedRows > 0) {
                        JOptionPane.showMessageDialog(GradebookPanel.this, 
                            updatedRows + " grade entries have been updated.", 
                            "Save Successful", JOptionPane.INFORMATION_MESSAGE);
                        loadGradebookForSection(selectedSectionId); 
                    } else {
                        JOptionPane.showMessageDialog(GradebookPanel.this, 
                            "No changes were saved.", "No Changes", JOptionPane.INFORMATION_MESSAGE);
                    }
                }
            }
        });

        exportGradesButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Integer selectedSectionId = (Integer) sectionComboBox.getSelectedItem();
                if (selectedSectionId != null) {
                    JFileChooser fileChooser = new JFileChooser();
                    fileChooser.setDialogTitle("Save Grades as CSV");
                    if (fileChooser.showSaveDialog(GradebookPanel.this) == JFileChooser.APPROVE_OPTION) {
                        String filePath = fileChooser.getSelectedFile().getAbsolutePath();
                        if (!filePath.endsWith(".csv")) {
                            filePath += ".csv";
                        }

                        boolean success = InstructorService.exportGradesToCSV(selectedSectionId, filePath);
                        if (success) {
                            JOptionPane.showMessageDialog(GradebookPanel.this, 
                                "Grades have been successfully exported to " + filePath, 
                                "Export Successful", JOptionPane.INFORMATION_MESSAGE);
                        } else {
                            JOptionPane.showMessageDialog(GradebookPanel.this, 
                                "Failed to export grades.", "Export Failed", JOptionPane.ERROR_MESSAGE);
                        }
                    }
                }
            }
        });

        
        JButton importGradesButton = new JButton("Import Grades (CSV)");
        selectionPanel.add(importGradesButton);
        importGradesButton.addActionListener(evt -> {
            Integer selectedSectionId = (Integer) sectionComboBox.getSelectedItem();
            if (selectedSectionId == null) {
                JOptionPane.showMessageDialog(GradebookPanel.this, "Select a section first.", "No Section", JOptionPane.WARNING_MESSAGE);
                return;
            }
            JFileChooser chooser = new JFileChooser();
            chooser.setDialogTitle("Select grades CSV (roll_no,component,score)");
            if (chooser.showOpenDialog(GradebookPanel.this) == JFileChooser.APPROVE_OPTION) {
                java.io.File f = chooser.getSelectedFile();
                int updated = edu.univ.erp.service.InstructorService.importGradesFromCSV(selectedSectionId, f.getAbsolutePath());
                if (updated > 0) {
                    JOptionPane.showMessageDialog(GradebookPanel.this, "Import completed. Rows updated: " + updated, "Import Successful", JOptionPane.INFORMATION_MESSAGE);
                    loadGradebookForSection(selectedSectionId);
                } else {
                    JOptionPane.showMessageDialog(GradebookPanel.this, "Import failed or no rows updated.", "Import Failed", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        
        loadAvailableSections();
        
        
        if (initialSectionId != null && sectionComboBox.getItemCount() > 0) {
            for (int i = 0; i < sectionComboBox.getItemCount(); i++) {
                if (sectionComboBox.getItemAt(i).equals(initialSectionId)) {
                    sectionComboBox.setSelectedIndex(i);
                    break;
                }
            }
        }
    }

    private void loadAvailableSections() {
        sectionComboBox.removeAllItems();
        
        String sem = edu.univ.erp.data.ERPDB.get_setting("current_semester");
        Integer yr = null;
        try { String y = edu.univ.erp.data.ERPDB.get_setting("current_year"); if (y != null) yr = Integer.parseInt(y); } catch (Exception ignored) {}
        List<Integer> sections = (sem != null && yr != null) ? edu.univ.erp.service.InstructorService.getMySectionsIdsForTerm(sem, yr) : getMySectionsIds();
        
        for (Integer sectionId : sections) {
            sectionComboBox.addItem(sectionId);
        }
        
        if (!sections.isEmpty()) {
            sectionComboBox.setSelectedIndex(0);
            loadGradebookForSection(sections.get(0));
        } else {
            JLabel noSectionsLabel = new JLabel("No sections assigned to you.", SwingConstants.CENTER);
            noSectionsLabel.setFont(new Font("Arial", Font.ITALIC, 14));
            add(noSectionsLabel, BorderLayout.CENTER);
        }
    }

    private List<Integer> getMySectionsIds() {
        List<Integer> sections = new ArrayList<>();
        int instructorId = Session.getInstance().getUserId();
        
        try (Connection conn = DBConfig.erp();
             PreparedStatement ps = conn.prepareStatement(
                 "SELECT id FROM sections WHERE instructor_id = ?")) {
            ps.setInt(1, instructorId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                sections.add(rs.getInt("id"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return sections;
    }

    private void loadGradebookForSection(Integer sectionId) {
        
        int instructorId = Session.getInstance().getUserId();
        if (!AccessControl.canAccessSection(sectionId, instructorId)) {
            JOptionPane.showMessageDialog(this, "Not your section.", "Access Denied", JOptionPane.ERROR_MESSAGE);
            tableModel.setRowCount(0);
            return;
        }
        
        tableModel.setRowCount(0);
        
        try (Connection conn = DBConfig.erp();
             PreparedStatement ps = conn.prepareStatement(
                 "SELECT s.roll_no, s.program, " +
                 "COALESCE(AVG(CASE WHEN g.component = 'quiz' THEN g.score END), 0) as quiz_avg, " +
                 "COALESCE(MAX(CASE WHEN g.component = 'midterm' THEN g.score END), 0) as midterm, " +
                 "COALESCE(MAX(CASE WHEN g.component = 'endsem' THEN g.score END), 0) as endsem, " +
                 "COALESCE(MAX(CASE WHEN g.component = 'final' THEN g.final_grade END), 0) as final_grade, " +
                 "e.id as enrollment_id " +
                 "FROM enrollments e " +
                 "JOIN students s ON e.student_id = s.user_id " +
                 "LEFT JOIN grades g ON e.id = g.enrollment_id " +
                 "WHERE e.section_id = ? AND e.status = 'ENROLLED' " +
                 "GROUP BY e.id, s.roll_no, s.program " +
                 "ORDER BY s.roll_no")) {
            
            ps.setInt(1, sectionId);
            ResultSet rs = ps.executeQuery();
            
            while (rs.next()) {
                Object[] row = {
                    rs.getString("roll_no"),
                    rs.getString("program"),
                    rs.getDouble("quiz_avg"),
                    rs.getDouble("midterm"),
                    rs.getDouble("endsem"),
                    rs.getDouble("final_grade")
                };
                tableModel.addRow(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading gradebook: " + e.getMessage(), 
                                       "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showSectionStats(Integer sectionId, String comp1, String comp2, String comp3) {
        try {
            java.util.Map<String, Double> s1 = InstructorService.getSectionStatistics(sectionId, comp1);
            java.util.Map<String, Double> s2 = InstructorService.getSectionStatistics(sectionId, comp2);
            java.util.Map<String, Double> s3 = InstructorService.getSectionStatistics(sectionId, comp3);

            double avg1 = s1.getOrDefault("average", 0.0);
            double avg2 = s2.getOrDefault("average", 0.0);
            double avg3 = s3.getOrDefault("average", 0.0);

            
            double avgFinal = 0.0;
            try (Connection conn = DBConfig.erp();
                 PreparedStatement ps = conn.prepareStatement(
                         "SELECT AVG(final_grade) as avg_final FROM grades g JOIN enrollments e ON g.enrollment_id = e.id WHERE e.section_id = ? AND g.component = 'final'")) {
                ps.setInt(1, sectionId);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    avgFinal = rs.getDouble("avg_final");
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
            }

            String msg = String.format("Section %d Statistics:\n%s avg: %.2f\n%s avg: %.2f\n%s avg: %.2f\nFinal avg: %.2f",
                    sectionId, comp1, avg1, comp2, avg2, comp3, avg3, avgFinal);
            JOptionPane.showMessageDialog(this, msg, "Section Statistics", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error computing statistics: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private int saveGradebookChanges(Integer sectionId) {
        
        int instructorId = Session.getInstance().getUserId();
        if (!AccessControl.canAccessSection(sectionId, instructorId)) {
            JOptionPane.showMessageDialog(this, "Not your section.", "Access Denied", JOptionPane.ERROR_MESSAGE);
            return 0;
        }
        
        int updatedCount = 0;
        
        try (Connection conn = DBConfig.erp()) {
            conn.setAutoCommit(false);
            
            for (int row = 0; row < tableModel.getRowCount(); row++) {
                String rollNo = (String) tableModel.getValueAt(row, 0);
                
                
                PreparedStatement getEnrollmentPs = conn.prepareStatement(
                    "SELECT e.id FROM enrollments e JOIN students s ON e.student_id = s.user_id " +
                    "WHERE e.section_id = ? AND s.roll_no = ? AND e.status = 'ENROLLED'");
                getEnrollmentPs.setInt(1, sectionId);
                getEnrollmentPs.setString(2, rollNo);
                ResultSet enrollmentRs = getEnrollmentPs.executeQuery();
                
                if (enrollmentRs.next()) {
                    int enrollmentId = enrollmentRs.getInt("id");
                    
                    
                    double quizAvg = (Double) tableModel.getValueAt(row, 2);
                    if (quizAvg > 0) {
                        
                        updateComponentScore(conn, enrollmentId, "quiz", quizAvg, instructorId);
                        updatedCount++;
                    }
                    
                    
                    double midterm = (Double) tableModel.getValueAt(row, 3);
                    if (midterm > 0) {
                        updateComponentScore(conn, enrollmentId, "midterm", midterm, instructorId);
                        updatedCount++;
                    }
                    
                    
                    double endsem = (Double) tableModel.getValueAt(row, 4);
                    if (endsem > 0) {
                        updateComponentScore(conn, enrollmentId, "endsem", endsem, instructorId);
                        updatedCount++;
                    }
                }
            }
            
            conn.commit();
        } catch (SQLException e) {
            try {
                DBConfig.erp().rollback();
            } catch (Exception rollbackEx) {
                rollbackEx.printStackTrace();
            }
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error saving changes: " + e.getMessage(), 
                                       "Save Error", JOptionPane.ERROR_MESSAGE);
            return 0;
        }
        
        return updatedCount;
    }

    private void updateComponentScore(Connection conn, int enrollmentId, String component, double score, int instructorId) 
            throws SQLException {
        
        PreparedStatement checkPs = conn.prepareStatement(
            "SELECT s.instructor_id FROM enrollments e JOIN sections s ON e.section_id = s.id WHERE e.id = ?");
        checkPs.setInt(1, enrollmentId);
        ResultSet checkRs = checkPs.executeQuery();
        if (checkRs.next() && checkRs.getInt("instructor_id") != instructorId) {
            return; 
        }
        
        
        PreparedStatement updatePs = conn.prepareStatement(
            "INSERT INTO grades (enrollment_id, component, score) VALUES (?, ?, ?) " +
            "ON DUPLICATE KEY UPDATE score = ?");
        updatePs.setInt(1, enrollmentId);
        updatePs.setString(2, component);
        updatePs.setDouble(3, score);
        updatePs.setDouble(4, score);
        updatePs.executeUpdate();
    }
}

