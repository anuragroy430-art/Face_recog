package com.attendance.ui;

import com.attendance.services.ApiService;
import com.attendance.services.CameraService;
import org.opencv.core.Mat;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;

public class AttendancePanel extends JPanel {
    private JLabel cameraLabel;
    private JButton markButton;
    private JTextArea resultArea;
    
    private CameraService cameraService;
    private ApiService apiService;
    private Timer timer;

    public AttendancePanel(CameraService cameraService, ApiService apiService) {
        this.cameraService = cameraService;
        this.apiService = apiService;
        setLayout(new BorderLayout());
        
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout(20, 20));
        setBackground(new Color(240, 244, 248)); // Light Blue-Grey Background
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(79, 70, 229)); // Indigo
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        JLabel titleLabel = new JLabel("Mark Attendance");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        headerPanel.add(titleLabel, BorderLayout.CENTER);
        
        add(headerPanel, BorderLayout.NORTH);

        // Main Content
        JPanel contentPanel = new JPanel(new GridBagLayout());
        contentPanel.setOpaque(false); // Transparent to show parent background
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.BOTH;

        // Camera Section
        JPanel cameraPanel = new JPanel(new BorderLayout());
        cameraPanel.setBackground(Color.WHITE);
        cameraPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
            BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        
        cameraLabel = new JLabel("Camera Loading...", SwingConstants.CENTER);
        cameraLabel.setBackground(Color.BLACK);
        cameraLabel.setOpaque(true);
        cameraLabel.setForeground(Color.WHITE);
        cameraLabel.setPreferredSize(new Dimension(640, 480));
        cameraPanel.add(cameraLabel, BorderLayout.CENTER);
        
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 1.0; gbc.weighty = 0.8;
        contentPanel.add(cameraPanel, gbc);

        // Controls & Result Section
        JPanel bottomPanel = new JPanel(new BorderLayout(10, 10));
        bottomPanel.setOpaque(false);
        
        markButton = new JButton("Capture & Mark Attendance");
        markButton.setFont(new Font("Segoe UI", Font.BOLD, 16));
        markButton.setBackground(new Color(16, 185, 129)); // Emerald Green
        markButton.setForeground(Color.WHITE);
        markButton.setOpaque(true);
        markButton.setBorderPainted(false);
        markButton.setFocusPainted(false);
        markButton.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        markButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        markButton.putClientProperty("JButton.buttonType", "roundRect");
        markButton.setPreferredSize(new Dimension(300, 50));
        
        JPanel buttonWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonWrapper.setOpaque(false);
        buttonWrapper.add(markButton);
        bottomPanel.add(buttonWrapper, BorderLayout.NORTH);
        
        resultArea = new JTextArea(4, 40);
        resultArea.setEditable(false);
        resultArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        resultArea.setBackground(new Color(255, 255, 255));
        resultArea.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JScrollPane scrollPane = new JScrollPane(resultArea);
        scrollPane.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)), 
            "Status / Logs"
        ));
        scrollPane.setBackground(Color.WHITE);
        bottomPanel.add(scrollPane, BorderLayout.CENTER);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weighty = 0.2;
        contentPanel.add(bottomPanel, gbc);

        add(contentPanel, BorderLayout.CENTER);
        
        // Actions
        markButton.addActionListener(e -> markAttendance());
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

    private void markAttendance() {
        Mat frame = cameraService.captureFrame();
        if (frame.empty()) {
            JOptionPane.showMessageDialog(this, "Camera not ready!");
            return;
        }
        
        String base64Image = cameraService.encodeFrameToBase64(frame);
        resultArea.setText("Processing...");
        
        new Thread(() -> {
            try {
                var response = apiService.markAttendance(base64Image);
                SwingUtilities.invokeLater(() -> {
                    if (response.isSuccess()) {
                        resultArea.setText("SUCCESS: " + response.getMessage() + "\n" + response.getData().toString());
                        resultArea.setForeground(new Color(0, 100, 0));
                    } else {
                        resultArea.setText("FAILED: " + response.getMessage());
                        resultArea.setForeground(Color.RED);
                    }
                });
            } catch (IOException ex) {
                SwingUtilities.invokeLater(() -> {
                    resultArea.setText("ERROR: " + ex.getMessage());
                    resultArea.setForeground(Color.RED);
                });
            }
        }).start();
    }
}
