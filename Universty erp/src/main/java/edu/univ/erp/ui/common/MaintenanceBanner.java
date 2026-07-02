package edu.univ.erp.ui.common;

import javax.swing.*;
import java.awt.*;

public class MaintenanceBanner extends JPanel {
    public MaintenanceBanner() {
        setBackground(new Color(255, 193, 7)); 
        setPreferredSize(new Dimension(0, 40));
        setLayout(new BorderLayout());

        JLabel label = new JLabel("MAINTENANCE MODE ACTIVE - All modifications are disabled", SwingConstants.CENTER);
        label.setFont(new Font("Arial", Font.BOLD, 14));
        label.setForeground(Color.BLACK);
        add(label, BorderLayout.CENTER);
    }
}

