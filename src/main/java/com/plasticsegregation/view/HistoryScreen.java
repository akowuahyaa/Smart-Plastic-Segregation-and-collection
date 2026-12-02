package com.plasticsegregation.view;

import com.plasticsegregation.controller.SegregationController;
import com.plasticsegregation.model.PlasticItem;
import com.plasticsegregation.utils.PDFReportGenerator;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Map;



public class HistoryScreen extends JFrame {

    private final SegregationController controller;
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JLabel statsLabel = new JLabel();
    private final JLabel totalItemsLabel = new JLabel("0");
    private final JLabel totalWeightLabel = new JLabel("0.00 kg");
    private final JLabel commonPlasticLabel = new JLabel("None");
    private final JLabel popularBinLabel = new JLabel("None");
    private final BarChartPanel chartPanel = new BarChartPanel();

    // Same order as the table rows, so we can find the ID of a selected row
    private List<PlasticItem> currentItems;

    private List<PlasticItem> displayedItems;

    private final JTextField searchField = new JTextField(20);

    public HistoryScreen(SegregationController controller) {
        this.controller = controller;

        setTitle("History & Statistics");
        setSize(1150, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        panel.setBackground(new Color(232, 245, 233));

        // ---- Search ----
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.setOpaque(false);

        JLabel searchLabel = new JLabel("Search records:");
        searchLabel.setFont(new Font("Arial", Font.BOLD, 14));

        searchField.setPreferredSize(new Dimension(300, 30));

        searchPanel.add(searchLabel);
        searchPanel.add(searchField);
        searchField.getDocument().addDocumentListener(
                new javax.swing.event.DocumentListener() {

                    @Override
                    public void insertUpdate(javax.swing.event.DocumentEvent e) {
                        searchRecords();
                    }

                    @Override
                    public void removeUpdate(javax.swing.event.DocumentEvent e) {
                        searchRecords();
                    }

                    @Override
                    public void changedUpdate(javax.swing.event.DocumentEvent e) {
                        searchRecords();
                    }
                }
        );


        // ---- Table ----
        String[] columns = {"Item", "Type", "Weight (kg)", "Bin"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(tableModel);
        table.setRowHeight(26);
        table.setFont(new Font("Arial", Font.PLAIN, 14));
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);


        // Adjust table column widths
        table.getColumnModel().getColumn(0).setPreferredWidth(150);
        table.getColumnModel().getColumn(1).setPreferredWidth(340);
        table.getColumnModel().getColumn(2).setPreferredWidth(120);
        table.getColumnModel().getColumn(3).setPreferredWidth(260);

        // ---- Stats ----
        statsLabel.setFont(new Font("Arial", Font.PLAIN, 15));
        statsLabel.setForeground(new Color(27, 94, 32));

        // ---- Buttons ----
        JButton deleteButton = styledButton("DELETE SELECTED");
        deleteButton.addActionListener(e -> deleteSelected());

        JButton clearButton = styledButton("CLEAR ALL");
        clearButton.addActionListener(e -> clearAll());

        JButton backButton = styledButton("BACK");
        backButton.addActionListener(e -> {
            new SegregationScreen().setVisible(true);
            dispose();
        });
        JButton exportButton = styledButton("EXPORT CSV");
        exportButton.addActionListener(e -> exportToCSV());

        JButton pdfButton = styledButton("EXPORT PDF");
        pdfButton.addActionListener(e -> exportPDF());

        JPanel buttons = new JPanel(new GridLayout(1, 5, 10, 10));
        buttons.setOpaque(false);
        buttons.add(deleteButton);
        buttons.add(clearButton);
        buttons.add(backButton);
        buttons.add(exportButton);
        buttons.add(pdfButton);
        JPanel bottom = new JPanel(new BorderLayout(10, 10));
        bottom.setOpaque(false);
        bottom.add(statsLabel, BorderLayout.CENTER);
        bottom.add(buttons, BorderLayout.SOUTH);

        JScrollPane scrollPane = new JScrollPane(table);

        scrollPane.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED
        );

        scrollPane.setVerticalScrollBarPolicy(
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED
        );
        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.setOpaque(false);

        topPanel.add(searchPanel, BorderLayout.NORTH);
        topPanel.add(createDashboardPanel(), BorderLayout.SOUTH);

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(chartPanel, BorderLayout.EAST);
        panel.add(bottom, BorderLayout.SOUTH);
        add(panel);


        refresh();
    }

    private JButton styledButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 15));
        button.setBackground(new Color(46, 125, 50));
        button.setForeground(Color.WHITE);
        return button;
    }
    private JPanel createDashboardPanel() {
        JPanel dashboard = new JPanel(new GridLayout(1, 4, 12, 12));
        dashboard.setOpaque(false);

        dashboard.add(createDashboardCard(
                "TOTAL ITEMS", totalItemsLabel,
                new Color(225, 245, 254)));

        dashboard.add(createDashboardCard(
                "TOTAL WEIGHT", totalWeightLabel,
                new Color(232, 245, 233)));

        dashboard.add(createDashboardCard(
                "COMMON PLASTIC", commonPlasticLabel,
                new Color(255, 243, 224)));

        dashboard.add(createDashboardCard(
                "MOST USED BIN", popularBinLabel,
                new Color(243, 229, 245)));

        return dashboard;
    }

    private JPanel createDashboardCard(
            String title, JLabel value, Color backgroundColor) {

        JPanel card = new JPanel(new BorderLayout(5, 10));

        card.setBackground(backgroundColor);

        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                        new Color(200, 200, 200), 1),
                BorderFactory.createEmptyBorder(18, 8, 18, 8)
        ));

        JLabel heading = new JLabel(title, JLabel.CENTER);
        heading.setFont(new Font("Arial", Font.BOLD, 13));
        heading.setForeground(new Color(55, 71, 79));

        value.setHorizontalAlignment(JLabel.CENTER);
        value.setFont(new Font("Arial", Font.BOLD, 20));
        value.setForeground(new Color(27, 94, 32));

        card.add(heading, BorderLayout.NORTH);
        card.add(value, BorderLayout.CENTER);

        return card;
    }


    /** Reloads the table, the stats text and the chart from the database. */
    private void refresh() {
        currentItems = controller.getHistory();
        // Update dashboard summary
        totalItemsLabel.setText(String.valueOf(currentItems.size()));

        double totalWeight = 0;
        Map<String, Integer> plasticCounts = new java.util.HashMap<>();
        Map<String, Integer> binCounts = new java.util.HashMap<>();

        for (PlasticItem item : currentItems) {
            totalWeight += item.getWeightKg();

            plasticCounts.put(
                    item.getType().name(),
                    plasticCounts.getOrDefault(item.getType().name(), 0) + 1
            );

            binCounts.put(
                    item.getBin(),
                    binCounts.getOrDefault(item.getBin(), 0) + 1
            );
        }

        totalWeightLabel.setText(String.format("%.2f kg", totalWeight));

        String commonPlastic = "None";
        int highestPlasticCount = 0;

        for (Map.Entry<String, Integer> entry : plasticCounts.entrySet()) {
            if (entry.getValue() > highestPlasticCount) {
                highestPlasticCount = entry.getValue();
                commonPlastic = entry.getKey();
            }
        }

        commonPlasticLabel.setText(commonPlastic);

        String popularBin = "None";
        int highestBinCount = 0;

        for (Map.Entry<String, Integer> entry : binCounts.entrySet()) {
            if (entry.getValue() > highestBinCount) {
                highestBinCount = entry.getValue();
                popularBin = entry.getKey();
            }
        }

        popularBinLabel.setText(popularBin);

        searchRecords();
        Map<String, Double> totals = controller.getTotalsPerBin();
        StringBuilder sb = new StringBuilder("<html><b>Total weight per bin</b><br>");
        double grandTotal = 0;
        if (totals.isEmpty()) {
            sb.append("No items recorded yet.");
        } else {
            for (Map.Entry<String, Double> entry : totals.entrySet()) {
                sb.append(entry.getKey()).append(": ")
                        .append(String.format("%.2f kg", entry.getValue())).append("<br>");
                grandTotal += entry.getValue();
            }
            sb.append("<b>Overall: ").append(String.format("%.2f kg", grandTotal)).append("</b>");
        }
        sb.append("</html>");
        statsLabel.setText(sb.toString());

        chartPanel.setData(totals);
    }
    private void searchRecords() {

        String query = searchField.getText().trim().toLowerCase();

        displayedItems = new java.util.ArrayList<>();

        tableModel.setRowCount(0);

        for (PlasticItem item : currentItems) {

            String name = item.getName().toLowerCase();
            String type = item.getType().name().toLowerCase();
            String fullType = item.getType().getFullName().toLowerCase();
            String bin = item.getBin().toLowerCase();

            if (name.contains(query)
                    || type.contains(query)
                    || fullType.contains(query)
                    || bin.contains(query)) {

                displayedItems.add(item);

                tableModel.addRow(new Object[]{
                        item.getName(),
                        item.getType(),
                        String.format("%.2f", item.getWeightKg()),
                        item.getBin()
                });
            }
        }
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select an item in the table first.");
            return;
        }
        PlasticItem item = displayedItems.get(row);
        int choice = JOptionPane.showConfirmDialog(this,
                "Delete \"" + item.getName() + "\"?", "Confirm delete",
                JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            try {
                controller.deleteItem(item.getId());
                refresh();
            } catch (RuntimeException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(),
                        "Database error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }


    private void clearAll() {
        if (currentItems.isEmpty()) {
            JOptionPane.showMessageDialog(this, "There is nothing to clear.");
            return;
        }

        int choice = JOptionPane.showConfirmDialog(this,
                "Delete ALL records? This cannot be undone.",
                "Confirm clear all",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (choice == JOptionPane.YES_OPTION) {
            try {
                controller.clearAll();
                refresh();
            } catch (RuntimeException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(),
                        "Database error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void exportToCSV() {
        if (currentItems == null || currentItems.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "There are no records to export.");
            return;
        }

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Save Plastic Records");
        fileChooser.setSelectedFile(
                new java.io.File("plastic_records.csv"));

        int result = fileChooser.showSaveDialog(this);

        if (result == JFileChooser.APPROVE_OPTION) {
            java.io.File file = fileChooser.getSelectedFile();

            if (!file.getName().toLowerCase().endsWith(".csv")) {
                file = new java.io.File(file.getAbsolutePath() + ".csv");
            }

            try (java.io.PrintWriter writer =
                         new java.io.PrintWriter(file)) {

                writer.println("Item Name,Plastic Type,Weight (kg),Bin");

                for (PlasticItem item : currentItems) {
                    writer.printf("\"%s\",\"%s\",%.2f,\"%s\"%n",
                            item.getName().replace("\"", "\"\""),
                            item.getType().name(),
                            item.getWeightKg(),
                            item.getBin().replace("\"", "\"\""));
                }

                JOptionPane.showMessageDialog(this,
                        "Records exported successfully!");

            } catch (java.io.IOException e) {
                JOptionPane.showMessageDialog(this,
                        "Could not export records: " + e.getMessage(),
                        "Export Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void exportPDF() {
        if (currentItems == null || currentItems.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "There are no records to export.");
            return;
        }

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Save PDF Report");

        fileChooser.setSelectedFile(
                new java.io.File("plastic_report.pdf"));

        int result = fileChooser.showSaveDialog(this);

        if (result == JFileChooser.APPROVE_OPTION) {
            java.io.File file = fileChooser.getSelectedFile();

            if (!file.getName().toLowerCase().endsWith(".pdf")) {
                file = new java.io.File(file.getAbsolutePath() + ".pdf");
            }

            try {
                PDFReportGenerator.generateReport(
                        currentItems,
                        controller.getTotalsPerBin(),
                        file
                );

                JOptionPane.showMessageDialog(this,
                        "PDF report generated successfully!");

            } catch (java.io.IOException e) {
                JOptionPane.showMessageDialog(this,
                        "PDF export failed: " + e.getMessage(),
                        "Export Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }





                    }
