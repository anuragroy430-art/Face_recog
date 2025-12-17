package com.attendance.ui;

import com.attendance.models.ApiResponse;
import com.attendance.models.AttendanceRecord;
import com.attendance.services.ApiService;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.List;

public class ViewPanel extends JPanel {
    private JTable table;
    private DefaultTableModel tableModel;
    private JButton refreshButton;
    private JTextField rollNoSearchField;
    private JButton searchButton;
    
    private ApiService apiService;
    private Gson gson;

    public ViewPanel(ApiService apiService) {
        this.apiService = apiService;
        this.gson = new Gson();
        setLayout(new BorderLayout());
        
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout(20, 20));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Header
        JLabel titleLabel = new JLabel("Attendance Records");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        add(titleLabel, BorderLayout.NORTH);

        // Content Panel
        JPanel contentPanel = new JPanel(new BorderLayout(10, 10));

        // Toolbar
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        toolbar.setBorder(BorderFactory.createTitledBorder("Actions"));
        
        refreshButton = new JButton("Refresh Today's List");
        refreshButton.putClientProperty("JButton.buttonType", "roundRect");
        toolbar.add(refreshButton);
        
        toolbar.add(new JSeparator(SwingConstants.VERTICAL));
        
        toolbar.add(new JLabel("Search Student (Roll No): "));
        rollNoSearchField = new JTextField(15);
        toolbar.add(rollNoSearchField);
        
        searchButton = new JButton("Search History");
        searchButton.putClientProperty("JButton.buttonType", "roundRect");
        toolbar.add(searchButton);
        
        contentPanel.add(toolbar, BorderLayout.NORTH);
        
        // Table
        String[] columns = {"Name", "Roll No", "Date", "Time", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setRowHeight(25);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setShowGrid(true);
        table.setGridColor(Color.LIGHT_GRAY);
        
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        contentPanel.add(scrollPane, BorderLayout.CENTER);
        
        add(contentPanel, BorderLayout.CENTER);
        
        // Actions
        refreshButton.addActionListener(e -> loadTodayAttendance());
        searchButton.addActionListener(e -> loadHistory());
    }

    private void loadTodayAttendance() {
        new Thread(() -> {
            try {
                ApiResponse response = apiService.getTodayAttendance();
                SwingUtilities.invokeLater(() -> {
                    if (response.isSuccess()) {
                        updateTable(response.getData().toString());
                    } else {
                        JOptionPane.showMessageDialog(this, "Error: " + response.getMessage());
                    }
                });
            } catch (IOException ex) {
                SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(this, "Network Error"));
            }
        }).start();
    }
    
    private void loadHistory() {
        String rollNo = rollNoSearchField.getText().trim();
        if (rollNo.isEmpty()) return;
        
        new Thread(() -> {
            try {
                ApiResponse response = apiService.getStudentHistory(rollNo);
                SwingUtilities.invokeLater(() -> {
                    if (response.isSuccess()) {
                        updateTable(response.getData().toString());
                    } else {
                        JOptionPane.showMessageDialog(this, "Error: " + response.getMessage());
                    }
                });
            } catch (IOException ex) {
                SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(this, "Network Error"));
            }
        }).start();
    }

    private void updateTable(String jsonData) {
        tableModel.setRowCount(0);
        Type listType = new TypeToken<List<AttendanceRecord>>(){}.getType();
        List<AttendanceRecord> records = gson.fromJson(jsonData, listType);
        
        if (records != null) {
            for (AttendanceRecord r : records) {
                tableModel.addRow(new Object[]{
                    r.getName() != null ? r.getName() : "-",
                    r.getRollNo() != null ? r.getRollNo() : "-",
                    r.getDate(),
                    r.getTime(),
                    r.getStatus()
                });
            }
        }
    }
}
