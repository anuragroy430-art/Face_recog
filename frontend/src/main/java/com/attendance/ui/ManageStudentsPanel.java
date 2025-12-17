package com.attendance.ui;

import com.attendance.services.ApiService;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.io.IOException;

public class ManageStudentsPanel extends JPanel {
    private ApiService apiService;
    private JTable table;
    private DefaultTableModel tableModel;

    public ManageStudentsPanel(ApiService apiService) {
        this.apiService = apiService;
        setLayout(new BorderLayout());
        initUI();
    }

    private void initUI() {
        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JLabel titleLabel = new JLabel("Manage Students");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        headerPanel.add(titleLabel, BorderLayout.WEST);
        
        JButton refreshButton = new JButton("Refresh List");
        refreshButton.addActionListener(e -> loadStudents());
        headerPanel.add(refreshButton, BorderLayout.EAST);
        
        add(headerPanel, BorderLayout.NORTH);

        // Table
        String[] columns = {"ID", "Name", "Roll No", "Class", "Action"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 4; // Only Action button is editable
            }
        };
        
        table = new JTable(tableModel);
        table.setRowHeight(35);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        
        // Add Delete Button to Table
        table.getColumn("Action").setCellRenderer(new ButtonRenderer());
        table.getColumn("Action").setCellEditor(new ButtonEditor(new JCheckBox()));
        
        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);
    }

    public void loadStudents() {
        new Thread(() -> {
            try {
                var response = apiService.getStudents();
                SwingUtilities.invokeLater(() -> {
                    if (response.isSuccess()) {
                        tableModel.setRowCount(0);
                        JsonArray data = response.getData().getAsJsonArray();
                        for (JsonElement element : data) {
                            JsonObject student = element.getAsJsonObject();
                            tableModel.addRow(new Object[]{
                                student.get("id").getAsInt(),
                                student.get("name").getAsString(),
                                student.get("roll_no").getAsString(),
                                student.get("class").getAsString(),
                                "Delete"
                            });
                        }
                    }
                });
            } catch (IOException e) {
                e.printStackTrace();
            }
        }).start();
    }

    private void deleteStudent(int id) {
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Are you sure you want to delete this student? This cannot be undone.", 
            "Confirm Delete", JOptionPane.YES_NO_OPTION);
            
        if (confirm == JOptionPane.YES_OPTION) {
            new Thread(() -> {
                try {
                    var response = apiService.deleteStudent(id);
                    SwingUtilities.invokeLater(() -> {
                        if (response.isSuccess()) {
                            JOptionPane.showMessageDialog(this, "Student deleted successfully");
                            loadStudents();
                        } else {
                            JOptionPane.showMessageDialog(this, "Failed to delete: " + response.getMessage());
                        }
                    });
                } catch (IOException e) {
                    SwingUtilities.invokeLater(() -> 
                        JOptionPane.showMessageDialog(this, "Error: " + e.getMessage()));
                }
            }).start();
        }
    }

    // Button Renderer
    class ButtonRenderer extends JButton implements TableCellRenderer {
        public ButtonRenderer() {
            setOpaque(true);
            setText("Delete");
            setForeground(Color.WHITE);
            setBackground(new Color(220, 53, 69)); // Red color
        }

        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            return this;
        }
    }

    // Button Editor
    class ButtonEditor extends DefaultCellEditor {
        protected JButton button;
        private String label;
        private boolean isPushed;
        private int selectedId;

        public ButtonEditor(JCheckBox checkBox) {
            super(checkBox);
            button = new JButton();
            button.setOpaque(true);
            button.addActionListener(e -> fireEditingStopped());
        }

        public Component getTableCellEditorComponent(JTable table, Object value,
                boolean isSelected, int row, int column) {
            label = (value == null) ? "Delete" : value.toString();
            button.setText(label);
            button.setBackground(new Color(220, 53, 69));
            button.setForeground(Color.WHITE);
            isPushed = true;
            selectedId = (int) table.getValueAt(row, 0);
            return button;
        }

        public Object getCellEditorValue() {
            if (isPushed) {
                deleteStudent(selectedId);
            }
            isPushed = false;
            return label;
        }

        public boolean stopCellEditing() {
            isPushed = false;
            return super.stopCellEditing();
        }
    }
}
