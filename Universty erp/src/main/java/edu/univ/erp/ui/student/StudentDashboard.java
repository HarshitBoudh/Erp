package edu.univ.erp.ui.student;

import edu.univ.erp.service.AccessControl;
import edu.univ.erp.ui.common.MaintenanceBanner;
import javax.swing.*;
import java.awt.*;

public class StudentDashboard extends JPanel {
    public StudentDashboard() {
        setLayout(new BorderLayout());

        
        if (AccessControl.isMaintenanceMode()) {
            add(new MaintenanceBanner(), BorderLayout.NORTH);
        }

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Course catlog1", new catlog1Panel());
        tabbedPane.addTab("My Schedule", new TimetablePanel());
        tabbedPane.addTab("My Registrations", new MyRegistrationsPanel());
        tabbedPane.addTab("Grades", new GradesPanel());
        JButton transcriptBtn = new JButton("View/Download Transcript");
        transcriptBtn.addActionListener(e -> {
            TranscriptDialog dlg = new TranscriptDialog(SwingUtilities.getWindowAncestor(this) instanceof java.awt.Frame ? (java.awt.Frame) SwingUtilities.getWindowAncestor(this) : null);
            dlg.setVisible(true);
        });
        tabbedPane.addTab("Transcript", transcriptBtn);

        add(tabbedPane, BorderLayout.CENTER);
    }
}

