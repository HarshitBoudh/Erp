package edu.univ.erp.ui;

import edu.univ.erp.auth.AuthManager;
import edu.univ.erp.util.InputValidator;
import edu.univ.erp.util.UIHelper;
import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JLabel statusLabel;
    
    public LoginFrame() {
        setTitle("University ERP - Login");
        setSize(450, 350);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        
        JLabel headerLabel = new JLabel("University ERP System");
        headerLabel.setFont(new Font("Arial", Font.BOLD, 16));
        mainPanel.add(headerLabel, BorderLayout.NORTH);
        
        
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(8, 8, 8, 8);
        g.anchor = GridBagConstraints.WEST;
        
        usernameField = new JTextField(20);
        passwordField = new JPasswordField(20);
        loginButton = new JButton("Login");
        statusLabel = new JLabel("");
        statusLabel.setForeground(Color.GRAY);
        statusLabel.setFont(new Font("Arial", Font.PLAIN, 11));

        g.gridx = 0; g.gridy = 0; formPanel.add(new JLabel("Username:"), g);
        g.gridx = 1; formPanel.add(usernameField, g);
        
        g.gridx = 0; g.gridy++; formPanel.add(new JLabel("Password:"), g);
        g.gridx = 1; formPanel.add(passwordField, g);
        
        g.gridx = 0; g.gridy++; g.gridwidth = 2; 
        formPanel.add(loginButton, g);
        
        g.gridy++; g.gridx = 0;
        formPanel.add(statusLabel, g);

        mainPanel.add(formPanel, BorderLayout.CENTER);

        loginButton.addActionListener(e -> handleLogin());
        
        
        passwordField.addActionListener(e -> handleLogin());

        add(mainPanel);
    }
    
    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        
        
        if (!InputValidator.isNotEmpty(username)) {
            UIHelper.showError(this, "Login Error", "Username cannot be empty.");
            return;
        }
        
        if (!InputValidator.isNotEmpty(password)) {
            UIHelper.showError(this, "Login Error", "Password cannot be empty.");
            return;
        }
        
        statusLabel.setText("Authenticating...");
        statusLabel.setForeground(Color.BLUE);
        loginButton.setEnabled(false);
        
        try {
            if (AuthManager.login(username, password)) {
                statusLabel.setText("Login successful! Opening dashboard...");
                statusLabel.setForeground(new Color(0, 128, 0));
                
                
                Timer timer = new Timer(500, e -> {
                    dispose();
                    new DashboardFrame().setVisible(true);
                });
                timer.setRepeats(false);
                timer.start();
            } else {
                statusLabel.setText("Login failed - invalid credentials");
                statusLabel.setForeground(Color.RED);
                UIHelper.showError(this, "Login Failed", 
                    "Invalid username or password. Please try again.");
                passwordField.setText("");
                passwordField.requestFocus();
            }
        } catch (Exception ex) {
            statusLabel.setText("Error during login");
            statusLabel.setForeground(Color.RED);
            UIHelper.showError(this, "Login Error", 
                "An error occurred during login: " + ex.getMessage());
        } finally {
            loginButton.setEnabled(true);
        }
    }
}

