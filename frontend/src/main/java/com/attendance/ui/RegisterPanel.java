package com.attendance.ui;

import com.attendance.services.ApiService;
import com.attendance.services.CameraService;
import org.opencv.core.Mat;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;

import java.util.ArrayList;
import java.util.List;

public class RegisterPanel extends JPanel {
    private JTextField nameField;
    private JTextField rollNoField;
    private JTextField classField;
    private JLabel cameraLabel;
    private JButton captureButton;
    private JButton registerButton;
    private JProgressBar progressBar;
    
    private CameraService cameraService;
    private ApiService apiService;
    private Timer timer;
    private List<String> capturedImages = new ArrayList<>();
    private boolean isCapturing = false;

    public RegisterPanel(CameraService cameraService, ApiService apiService) {
        this.cameraService = cameraService;
        this.apiService = apiService;
        setLayout(new BorderLayout());
        
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout(20, 20));
        setBackground(new Color(240, 244, 248)); // Light Blue-Grey
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(79, 70, 229)); // Indigo
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        JLabel titleLabel = new JLabel("Student Registration");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        headerPanel.add(titleLabel, BorderLayout.CENTER);
        
        add(headerPanel, BorderLayout.NORTH);

        // Main Content Panel
        JPanel contentPanel = new JPanel(new GridBagLayout());
        contentPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.BOTH;

        // --- Form Section ---
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
            BorderFactory.createTitledBorder("Student Details")
        ));
        
        GridBagConstraints fgbc = new GridBagConstraints();
        fgbc.insets = new Insets(10, 10, 10, 10);
        fgbc.fill = GridBagConstraints.HORIZONTAL;
        fgbc.anchor = GridBagConstraints.WEST;
        
        // Name
        fgbc.gridx = 0; fgbc.gridy = 0; fgbc.weightx = 0;
        formPanel.add(new JLabel("Full Name:"), fgbc);
        fgbc.gridx = 1; fgbc.weightx = 1.0;
        nameField = new JTextField(20);
        formPanel.add(nameField, fgbc);
        
        // Roll No
        fgbc.gridx = 0; fgbc.gridy++; fgbc.weightx = 0;
        formPanel.add(new JLabel("Roll Number:"), fgbc);
        fgbc.gridx = 1; fgbc.weightx = 1.0;
        rollNoField = new JTextField(20);
        formPanel.add(rollNoField, fgbc);
        
        // Class
        fgbc.gridx = 0; fgbc.gridy++; fgbc.weightx = 0;
        formPanel.add(new JLabel("Class/Grade:"), fgbc);
        fgbc.gridx = 1; fgbc.weightx = 1.0;
        classField = new JTextField(20);
        formPanel.add(classField, fgbc);

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        buttonPanel.setOpaque(false);
        
        captureButton = new JButton("Start Capture (Burst)");
        captureButton.setBackground(new Color(245, 158, 11)); // Amber
        captureButton.setForeground(Color.WHITE);
        captureButton.setOpaque(true);
        captureButton.setBorderPainted(false);
        captureButton.setFocusPainted(false);
        
        registerButton = new JButton("Register");
        registerButton.setBackground(new Color(16, 185, 129)); // Emerald
        registerButton.setForeground(Color.WHITE);
        registerButton.setOpaque(true);
        registerButton.setBorderPainted(false);
        registerButton.setFocusPainted(false);
        registerButton.setEnabled(false);
        
        // Progress Bar
        progressBar = new JProgressBar(0, 10);
        progressBar.setStringPainted(true);
        progressBar.setVisible(false);
        progressBar.setForeground(new Color(79, 70, 229));
        
        // FlatLaf styling hints
        captureButton.putClientProperty("JButton.buttonType", "roundRect");
        registerButton.putClientProperty("JButton.buttonType", "roundRect");
        
        JPanel actionPanel = new JPanel(new BorderLayout(5, 5));
        actionPanel.setOpaque(false);
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.CENTER));
        btns.setOpaque(false);
        btns.add(captureButton);
        btns.add(registerButton);
        actionPanel.add(btns, BorderLayout.CENTER);
        actionPanel.add(progressBar, BorderLayout.SOUTH);

        fgbc.gridx = 0; fgbc.gridy++; fgbc.gridwidth = 2; fgbc.fill = GridBagConstraints.HORIZONTAL;
        fgbc.anchor = GridBagConstraints.CENTER;
        fgbc.insets = new Insets(20, 10, 10, 10);
        formPanel.add(actionPanel, fgbc);

        // Add Form to Content (Left Side)
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.4; gbc.weighty = 1.0;
        contentPanel.add(formPanel, gbc);

        // --- Camera Section ---
        JPanel cameraPanel = new JPanel(new BorderLayout());
        cameraPanel.setBorder(BorderFactory.createTitledBorder("Live Camera Feed"));
        
        cameraLabel = new JLabel("Camera Loading...", SwingConstants.CENTER);
        cameraLabel.setBackground(Color.BLACK);
        cameraLabel.setOpaque(true);
        cameraLabel.setPreferredSize(new Dimension(640, 480));
        cameraPanel.add(cameraLabel, BorderLayout.CENTER);

        // Add Camera to Content (Right Side)
        gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 0.6;
        contentPanel.add(cameraPanel, gbc);

        add(contentPanel, BorderLayout.CENTER);
        
        // Actions
        captureButton.addActionListener(e -> captureFace());
        registerButton.addActionListener(e -> registerStudent());
    }
    
    public void startCameraPreview() {
        if (!cameraService.isRunning()) {
            cameraService.startCamera(0);
        }
        
        if (timer != null && timer.isRunning()) timer.stop();
        
        timer = new Timer(30, e -> {
            Mat frame = cameraService.captureFrame();
            if (!frame.empty()) {
                cameraService.detectAndDrawFaces(frame); // Draw green rectangle
                BufferedImage img = cameraService.matToBufferedImage(frame);
                ImageIcon icon = new ImageIcon(img);
                cameraLabel.setIcon(icon);
                cameraLabel.setText("");
            }
        });
        timer.start();
    }
    
    public void stopCameraPreview() {
        if (timer != null) timer.stop();
        cameraService.stopCamera();
    }

    private void captureFace() {
        if (isCapturing) return;
        
        capturedImages.clear();
        isCapturing = true;
        captureButton.setEnabled(false);
        registerButton.setEnabled(false);
        progressBar.setVisible(true);
        progressBar.setValue(0);
        
        Timer captureTimer = new Timer(200, null);
        captureTimer.addActionListener(e -> {
            Mat frame = cameraService.captureFrame();
            if (!frame.empty()) {
                String base64 = cameraService.encodeFrameToBase64(frame);
                capturedImages.add(base64);
                progressBar.setValue(capturedImages.size());
                
                if (capturedImages.size() >= 10) {
                    captureTimer.stop();
                    isCapturing = false;
                    captureButton.setEnabled(true);
                    registerButton.setEnabled(true);
                    JOptionPane.showMessageDialog(this, "Captured 10 photos successfully!");
                }
            }
        });
        captureTimer.start();
    }

    private void registerStudent() {
        String name = nameField.getText();
        String rollNo = rollNoField.getText();
        String className = classField.getText();
        
        if (name.isEmpty() || rollNo.isEmpty() || className.isEmpty() || capturedImages.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields and capture faces.");
            return;
        }
        
        new Thread(() -> {
            try {
                var response = apiService.registerStudent(name, rollNo, className, capturedImages);
                SwingUtilities.invokeLater(() -> {
                    if (response.isSuccess()) {
                        JOptionPane.showMessageDialog(this, "Registration Successful: " + response.getMessage());
                        clearFields();
                    } else {
                        JOptionPane.showMessageDialog(this, "Registration Failed: " + response.getMessage());
                    }
                });
            } catch (IOException ex) {
                SwingUtilities.invokeLater(() -> 
                    JOptionPane.showMessageDialog(this, "Network Error: " + ex.getMessage())
                );
            }
        }).start();
    }
    
    private void clearFields() {
        nameField.setText("");
        rollNoField.setText("");
        classField.setText("");
        capturedImages.clear();
        progressBar.setVisible(false);
        registerButton.setEnabled(false);
    }
}
