package com.attendance.ui;

import com.attendance.services.ApiService;
import com.google.gson.JsonObject;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;

public class SettingsPanel extends JPanel {
    private JSpinner startHourSpinner;
    private JSpinner endHourSpinner;
    private JButton saveButton;
    private ApiService apiService;

    public SettingsPanel(ApiService apiService) {
        this.apiService = apiService;
        setLayout(new BorderLayout());
        initUI();
        loadSettings();
    }

    private void initUI() {
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel titleLabel = new JLabel("System Configuration");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        add(titleLabel, gbc);

        // Start Hour
        gbc.gridwidth = 1; gbc.gridy++;
        JLabel startLabel = new JLabel("Start Hour (0-23):");
        startLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        add(startLabel, gbc);
        
        startHourSpinner = new JSpinner(new SpinnerNumberModel(9, 0, 23, 1));
        startHourSpinner.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        gbc.gridx = 1;
        add(startHourSpinner, gbc);

        // End Hour
        gbc.gridx = 0; gbc.gridy++;
        JLabel endLabel = new JLabel("End Hour (0-23):");
        endLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        add(endLabel, gbc);
        
        endHourSpinner = new JSpinner(new SpinnerNumberModel(18, 0, 23, 1));
        endHourSpinner.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        gbc.gridx = 1;
        add(endHourSpinner, gbc);

        // Save Button
        gbc.gridx = 0; gbc.gridy++; gbc.gridwidth = 2;
        gbc.insets = new Insets(20, 10, 10, 10);
        saveButton = new JButton("Save Settings");
        saveButton.setFont(new Font("Segoe UI", Font.BOLD, 16));
        saveButton.putClientProperty("JButton.buttonType", "roundRect");
        add(saveButton, gbc);

        saveButton.addActionListener(e -> saveSettings());
    }

    private void loadSettings() {
        new Thread(() -> {
            try {
                var response = apiService.getSettings();
                if (response.isSuccess()) {
                    JsonObject data = response.getData().getAsJsonObject();
                    int start = data.get("start_hour").getAsInt();
                    int end = data.get("end_hour").getAsInt();
                    
                    SwingUtilities.invokeLater(() -> {
                        startHourSpinner.setValue(start);
                        endHourSpinner.setValue(end);
                    });
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    private void saveSettings() {
        int start = (int) startHourSpinner.getValue();
        int end = (int) endHourSpinner.getValue();

        if (start >= end) {
            JOptionPane.showMessageDialog(this, "Start time must be before End time.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        new Thread(() -> {
            try {
                var response = apiService.updateSettings(start, end);
                SwingUtilities.invokeLater(() -> {
                    if (response.isSuccess()) {
                        JOptionPane.showMessageDialog(this, "Settings updated successfully!");
                    } else {
                        JOptionPane.showMessageDialog(this, "Failed to update settings.", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                });
            } catch (IOException e) {
                SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE));
            }
        }).start();
    }
}
