package com.attendance.ui;

import com.attendance.services.ApiService;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;

import javax.swing.*;
import java.awt.*;

public class DashboardPanel extends JPanel {
    private ApiService apiService;
    private JPanel chartsPanel;

    public DashboardPanel(ApiService apiService) {
        this.apiService = apiService;
        setLayout(new BorderLayout());
        setBackground(new Color(240, 244, 248)); // Light Blue-Grey

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(79, 70, 229)); // Indigo
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel titleLabel = new JLabel("Analytics Dashboard");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        headerPanel.add(titleLabel, BorderLayout.CENTER);
        
        add(headerPanel, BorderLayout.NORTH);

        // Charts Container
        chartsPanel = new JPanel(new GridLayout(1, 2, 10, 10));
        chartsPanel.setOpaque(false);
        chartsPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(chartsPanel, BorderLayout.CENTER);

        // Refresh Button
        JButton refreshButton = new JButton("Refresh Data");
        refreshButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        refreshButton.setBackground(new Color(59, 130, 246)); // Blue
        refreshButton.setForeground(Color.WHITE);
        refreshButton.setFocusPainted(false);
        refreshButton.putClientProperty("JButton.buttonType", "roundRect");
        refreshButton.addActionListener(e -> loadData());
        
        JPanel bottomPanel = new JPanel();
        bottomPanel.setOpaque(false);
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        bottomPanel.add(refreshButton);
        add(bottomPanel, BorderLayout.SOUTH);

        // Initial Load
        loadData();
    }

    private void loadData() {
        chartsPanel.removeAll();
        chartsPanel.add(new JLabel("Loading...", SwingConstants.CENTER));
        chartsPanel.revalidate();
        chartsPanel.repaint();

        new Thread(() -> {
            try {
                // Fetch Data
                var classDistResponse = apiService.getClassDistribution();
                var topStudentsResponse = apiService.getTopStudents();

                SwingUtilities.invokeLater(() -> {
                    chartsPanel.removeAll();

                    if (classDistResponse.isSuccess()) {
                        DefaultPieDataset pieDataset = new DefaultPieDataset();
                        JsonArray data = classDistResponse.getData().getAsJsonArray();
                        for (JsonElement element : data) {
                            JsonObject item = element.getAsJsonObject();
                            String className = item.get("class_name").getAsString();
                            double count = item.get("count").getAsDouble();
                            pieDataset.setValue(className, count);
                        }
                        
                        JFreeChart pieChart = ChartFactory.createPieChart(
                                "Attendance by Class",
                                pieDataset,
                                true, true, false);
                        chartsPanel.add(new ChartPanel(pieChart));
                    }

                    if (topStudentsResponse.isSuccess()) {
                        DefaultCategoryDataset barDataset = new DefaultCategoryDataset();
                        JsonArray data = topStudentsResponse.getData().getAsJsonArray();
                        for (JsonElement element : data) {
                            JsonObject item = element.getAsJsonObject();
                            String name = item.get("name").getAsString();
                            double count = item.get("count").getAsDouble();
                            barDataset.addValue(count, "Attendance", name);
                        }

                        JFreeChart barChart = ChartFactory.createBarChart(
                                "Top 5 Regular Students",
                                "Student",
                                "Days Present",
                                barDataset,
                                PlotOrientation.VERTICAL,
                                false, true, false);
                        chartsPanel.add(new ChartPanel(barChart));
                    }

                    chartsPanel.revalidate();
                    chartsPanel.repaint();
                });

            } catch (Exception e) {
                e.printStackTrace();
                SwingUtilities.invokeLater(() -> {
                    chartsPanel.removeAll();
                    chartsPanel.add(new JLabel("Error loading data: " + e.getMessage()));
                    chartsPanel.revalidate();
                    chartsPanel.repaint();
                });
            }
        }).start();
    }
}
