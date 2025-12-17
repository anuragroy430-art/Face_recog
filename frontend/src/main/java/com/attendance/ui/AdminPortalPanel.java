package com.attendance.ui;

import com.attendance.services.ApiService;
import com.attendance.services.CameraService;

import javax.swing.*;
import java.awt.*;

public class AdminPortalPanel extends JPanel {
    private JPanel loginPanel;
    private JTabbedPane adminTabs;
    private JPasswordField passwordField;
    
    // Sub-panels
    private RegisterPanel registerPanel;
    private ManageStudentsPanel manageStudentsPanel;
    private SettingsPanel settingsPanel;
    
    private CameraService cameraService;
    private ApiService apiService;

    public AdminPortalPanel(CameraService cameraService, ApiService apiService) {
        this.cameraService = cameraService;
        this.apiService = apiService;
        setLayout(new BorderLayout());
        
        initLoginPanel();
        initAdminTabs();
        
        // Show login initially
        add(loginPanel, BorderLayout.CENTER);
    }

    private void initLoginPanel() {
        loginPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        
        JLabel titleLabel = new JLabel("Admin Login");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        loginPanel.add(titleLabel, gbc);
        
        gbc.gridwidth = 1; gbc.gridy++;
        loginPanel.add(new JLabel("Password:"), gbc);
        
        passwordField = new JPasswordField(20);
        gbc.gridx = 1;
        loginPanel.add(passwordField, gbc);
        
        JButton loginButton = new JButton("Login");
        loginButton.putClientProperty("JButton.buttonType", "roundRect");
        loginButton.addActionListener(e -> checkLogin());
        gbc.gridx = 0; gbc.gridy++; gbc.gridwidth = 2;
        loginPanel.add(loginButton, gbc);
    }

    private void initAdminTabs() {
        adminTabs = new JTabbedPane();
        
        registerPanel = new RegisterPanel(cameraService, apiService);
        manageStudentsPanel = new ManageStudentsPanel(apiService);
        settingsPanel = new SettingsPanel(apiService);
        
        adminTabs.addTab("Register Student", registerPanel);
        adminTabs.addTab("Manage Students", manageStudentsPanel);
        adminTabs.addTab("Settings", settingsPanel);
        
        // Tab Change Listener to manage camera
        adminTabs.addChangeListener(e -> {
            if (adminTabs.getSelectedComponent() == registerPanel) {
                registerPanel.startCameraPreview();
            } else {
                registerPanel.stopCameraPreview();
            }
            
            if (adminTabs.getSelectedComponent() == manageStudentsPanel) {
                manageStudentsPanel.loadStudents();
            }
        });
    }

    private void checkLogin() {
        String password = new String(passwordField.getPassword());
        // Simple hardcoded password for demo
        if ("admin123".equals(password)) {
            removeAll();
            add(adminTabs, BorderLayout.CENTER);
            revalidate();
            repaint();
            
            // Start camera if register tab is selected (default)
            registerPanel.startCameraPreview();
        } else {
            JOptionPane.showMessageDialog(this, "Invalid Password!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    public void onTabSelected() {
        // Called when main frame switches to this tab
        // If already logged in and on register tab, start camera
        if (isAncestorOf(adminTabs) && adminTabs.getSelectedComponent() == registerPanel) {
            registerPanel.startCameraPreview();
        }
    }
    
    public void onTabDeselected() {
        // Called when main frame switches away from this tab
        registerPanel.stopCameraPreview();
    }
}
