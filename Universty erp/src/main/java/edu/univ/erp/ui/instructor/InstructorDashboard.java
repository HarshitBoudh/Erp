package edu.univ.erp.ui.instructor;

import edu.univ.erp.auth.Session;
import edu.univ.erp.service.InstructorService;
import edu.univ.erp.util.UIHelper;
import edu.univ.erp.domain.Section;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;


public class InstructorDashboard extends JPanel {
    private JTable sectionsTable;
    private JButton gradeButton;
    private JButton viewAttendanceButton;
    private JButton importGradesButton;
    private JButton exportGradesButton;
    private JCheckBox filterCurrentTermCheckbox;
    private JButton seeMySectionsButton;
    private JLabel currentTermLabel;
    private EnrolledStudentsPanel enrolledStudentsPanel;
    private JTabbedPane tabbedPane;
    
    public InstructorDashboard() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        int instructorId = Session.getInstance().getUserId();
        
        
        JPanel headerPanel = new JPanel();
        JLabel headerLabel = new JLabel("Instructor Dashboard - " + Session.getInstance().user_name());
        headerLabel.setFont(new Font("Arial", Font.BOLD, 14));
        headerPanel.add(headerLabel);
        add(headerPanel, BorderLayout.NORTH);
        
        
        tabbedPane = new JTabbedPane();
        
        JPanel sectionsPanel = new JPanel(new BorderLayout(10, 10));
        sectionsTable = new JTable();
        JScrollPane scrollPane = new JScrollPane(sectionsTable);
        sectionsPanel.add(scrollPane, BorderLayout.CENTER);
        tabbedPane.addTab("My Sections", sectionsPanel);
        
        enrolledStudentsPanel = new EnrolledStudentsPanel();
        tabbedPane.addTab("Enrolled Students", enrolledStudentsPanel);
        
        add(tabbedPane, BorderLayout.CENTER);
        
        sectionsTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && sectionsTable.getSelectedRow() >= 0) {
                int sectionId = (int) sectionsTable.getValueAt(sectionsTable.getSelectedRow(), 0);
                enrolledStudentsPanel.loadEnrolledStudents(sectionId);
                tabbedPane.setSelectedIndex(1);
            }
        });
        
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonPanel.setPreferredSize(new Dimension(0, 60)); 
        gradeButton = new JButton("Enter Grades");
        viewAttendanceButton = new JButton("View Attendance");
        importGradesButton = new JButton("Import Grades (CSV)");
        exportGradesButton = new JButton("Export Grades (CSV)");

        gradeButton.addActionListener(e -> openGradeBook());
        viewAttendanceButton.addActionListener(e -> showAttendance());
        importGradesButton.addActionListener(e -> importGradesForSelectedSection());
        exportGradesButton.addActionListener(e -> exportGradesForSelectedSection());

        
        filterCurrentTermCheckbox = new JCheckBox("Filter Current Term");
        String curSem = edu.univ.erp.data.ERPDB.get_setting("current_semester");
        String curYear = edu.univ.erp.data.ERPDB.get_setting("current_year");
        currentTermLabel = new JLabel();
        if (curSem != null && curYear != null) {
            filterCurrentTermCheckbox.setToolTipText("Current term: " + curSem + " " + curYear);
            filterCurrentTermCheckbox.setSelected(true);
            currentTermLabel.setText("Current Term: " + curSem + " " + curYear);
        } else {
            filterCurrentTermCheckbox.setToolTipText("No current term set in system settings");
            filterCurrentTermCheckbox.setSelected(false);
            currentTermLabel.setText("Current Term: (not set)");
        }
        filterCurrentTermCheckbox.addActionListener(e -> {
            
            loadSections(instructorId);
            
            String s = edu.univ.erp.data.ERPDB.get_setting("current_semester");
            String y = edu.univ.erp.data.ERPDB.get_setting("current_year");
            if (s != null && y != null) currentTermLabel.setText("Current Term: " + s + " " + y); else currentTermLabel.setText("Current Term: (not set)");
        });

        seeMySectionsButton = new JButton("See My Sections (Current Term)");
        seeMySectionsButton.addActionListener(e -> {
            String sem = edu.univ.erp.data.ERPDB.get_setting("current_semester");
            String yr = edu.univ.erp.data.ERPDB.get_setting("current_year");
            if (sem == null || yr == null) {
                UIHelper.showWarning((JFrame) SwingUtilities.getWindowAncestor(this), "No Term Set", "Current semester/year not configured. Ask an admin to set system term settings.");
                return;
            }
            filterCurrentTermCheckbox.setSelected(true);
            loadSections(instructorId);
        });

        buttonPanel.add(gradeButton);
        buttonPanel.add(viewAttendanceButton);
        buttonPanel.add(importGradesButton);
        buttonPanel.add(exportGradesButton);
        buttonPanel.add(seeMySectionsButton);
        buttonPanel.add(filterCurrentTermCheckbox);
        buttonPanel.add(currentTermLabel);
        add(buttonPanel, BorderLayout.SOUTH);
        
        
        loadSections(instructorId);
    }
    
    private void loadSections(int instructorId) {
        try {
            List<Section> sections;
            if (filterCurrentTermCheckbox != null && filterCurrentTermCheckbox.isSelected()) {
                String sem = edu.univ.erp.data.ERPDB.get_setting("current_semester");
                Integer yr = null;
                try { String y = edu.univ.erp.data.ERPDB.get_setting("current_year"); if (y != null) yr = Integer.parseInt(y); } catch (Exception ignored) {}
                if (sem != null && yr != null) {
                    
                    java.util.List<Integer> ids = InstructorService.getMySectionsIdsForTerm(sem, yr);
                    sections = new java.util.ArrayList<>();
                    try (java.sql.Connection conn = edu.univ.erp.data.DBConfig.erp()) {
                        try (java.sql.PreparedStatement ps = conn.prepareStatement(
                                "SELECT id, course_id, instructor_id, day_time, room, capacity, semester, year FROM sections WHERE id = ?")) {
                            for (Integer id : ids) {
                                ps.setInt(1, id);
                                try (java.sql.ResultSet rs = ps.executeQuery()) {
                                    if (rs.next()) {
                                        Section s = new Section(
                                                rs.getInt("id"), rs.getInt("course_id"), rs.getInt("instructor_id"),
                                                rs.getString("day_time"), rs.getString("room"), rs.getInt("capacity"),
                                                rs.getString("semester"), rs.getInt("year")
                                        );
                                        sections.add(s);
                                    }
                                }
                            }
                        }
                    }
                } else {
                    
                    sections = InstructorService.getInstructorSections(instructorId);
                }
            } else {
                sections = InstructorService.getInstructorSections(instructorId);
            }
            
            DefaultTableModel model = new DefaultTableModel();
            model.addColumn("Section ID");
            model.addColumn("Course ID");
            model.addColumn("Day/Time");
            model.addColumn("Room");
            model.addColumn("Capacity");
            
            for (Section section : sections) {
                model.addRow(new Object[]{
                    section.getId(),
                    section.getCourseId(),
                    section.getDayTime(),
                    section.getRoom(),
                    section.getCapacity()
                });
            }
            
            sectionsTable.setModel(model);
            sectionsTable.setEnabled(false);
        } catch (Exception e) {
            UIHelper.showError((JFrame) SwingUtilities.getWindowAncestor(this), 
                "Error", "Failed to load sections: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void openGradeBook() {
        int row = sectionsTable.getSelectedRow();
        if (row < 0) {
            UIHelper.showWarning((JFrame) SwingUtilities.getWindowAncestor(this), 
                "Warning", "Please select a section first.");
            return;
        }
        
        int sectionId = (int) sectionsTable.getValueAt(row, 0);
        JFrame gradebookFrame = new JFrame("Gradebook - Section " + sectionId);
        gradebookFrame.setSize(1000, 600);
        gradebookFrame.setLocationRelativeTo((JFrame) SwingUtilities.getWindowAncestor(this));
        gradebookFrame.add(new GradebookPanel(sectionId));
        gradebookFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        gradebookFrame.setVisible(true);
    }
    
    private void showAttendance() {
        int row = sectionsTable.getSelectedRow();
        if (row < 0) {
            UIHelper.showWarning((JFrame) SwingUtilities.getWindowAncestor(this), 
                "Warning", "Please select a section first.");
            return;
        }
        
        UIHelper.showInfo((JFrame) SwingUtilities.getWindowAncestor(this), 
            "Attendance", "Attendance management feature coming soon.");
    }

    
    private void exportGradesForSelectedSection() {
        int row = sectionsTable.getSelectedRow();
        if (row < 0) {
            UIHelper.showWarning((JFrame) SwingUtilities.getWindowAncestor(this), "Warning", "Please select a section first.");
            return;
        }
        int sectionId = (int) sectionsTable.getValueAt(row, 0);
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Save Grades as CSV");
        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            String filePath = fileChooser.getSelectedFile().getAbsolutePath();
            if (!filePath.endsWith(".csv")) filePath += ".csv";
            boolean ok = edu.univ.erp.service.InstructorService.exportGradesToCSV(sectionId, filePath);
            if (ok) {
                UIHelper.showInfo((JFrame) SwingUtilities.getWindowAncestor(this), "Export Successful", "Grades exported to: " + filePath);
            } else {
                UIHelper.showError((JFrame) SwingUtilities.getWindowAncestor(this), "Export Failed", "Failed to export grades. Check database and permissions.");
            }
        }
    }

    
    private void importGradesForSelectedSection() {
        int row = sectionsTable.getSelectedRow();
        if (row < 0) {
            UIHelper.showWarning((JFrame) SwingUtilities.getWindowAncestor(this), "Warning", "Please select a section first.");
            return;
        }
        int sectionId = (int) sectionsTable.getValueAt(row, 0);
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Select grades CSV (roll_no,component,score)");
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            java.io.File f = chooser.getSelectedFile();
            int updated = edu.univ.erp.service.InstructorService.importGradesFromCSV(sectionId, f.getAbsolutePath());
            if (updated > 0) {
                UIHelper.showInfo((JFrame) SwingUtilities.getWindowAncestor(this), "Import Successful", "Rows updated: " + updated);
            } else {
                UIHelper.showError((JFrame) SwingUtilities.getWindowAncestor(this), "Import Failed", "No rows updated or import failed.");
            }
        }
    }
}


