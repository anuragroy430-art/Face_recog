package com.attendance.ui;

import com.attendance.services.ApiService;
import com.attendance.services.CameraService;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {
    private JTabbedPane tabbedPane;
    private AttendancePanel attendancePanel;
    private ViewPanel viewPanel;
    private DashboardPanel dashboardPanel;
    private AdminPortalPanel adminPortalPanel;
    
    private CameraService cameraService;
    private ApiService apiService;

    public MainFrame() {
        setTitle("Face Recognition Attendance System");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        // Initialize Services
        cameraService = new CameraService();
        apiService = new ApiService();
        
        // Initialize Panels
        attendancePanel = new AttendancePanel(cameraService, apiService);
        viewPanel = new ViewPanel(apiService);
        dashboardPanel = new DashboardPanel(apiService);
        adminPortalPanel = new AdminPortalPanel(cameraService, apiService);
        
        // Tabs
        tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Mark Attendance", attendancePanel);
        tabbedPane.addTab("Dashboard", dashboardPanel);
        tabbedPane.addTab("View Records", viewPanel);
        tabbedPane.addTab("Admin Portal", adminPortalPanel);
        
        add(tabbedPane);
        
        // Tab Change Listener to manage camera
        tabbedPane.addChangeListener(e -> {
            Component selected = tabbedPane.getSelectedComponent();
            
            // Stop all cameras first
            attendancePanel.stopCameraPreview();
            adminPortalPanel.onTabDeselected();
            
            if (selected == attendancePanel) {
                attendancePanel.startCameraPreview();
            } else if (selected == adminPortalPanel) {
                adminPortalPanel.onTabSelected();
            }
        });
        
        // Start camera on first tab initially
        attendancePanel.startCameraPreview();
    }
}
