 package com.plasticsegregation.collection;

import com.plasticsegregation.database.CollectionDAO;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;

public class CollectionHistoryScreen extends JFrame {

    private final CollectionDAO collectionDAO = new CollectionDAO();
    private final RewardChartPanel rewardChart =
            new RewardChartPanel();

    private final DefaultTableModel tableModel =
            new DefaultTableModel(
                    new String[]{
                            "Participant",
                            "Weight (kg)",
                            "Reward",
                            "Collection Date",
                            "ID"
                    }, 0) {

                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

    private final JTable table = new JTable(tableModel);
    private final JTextField searchField = new JTextField(20);

    private final JLabel totalRecordsLabel =
            new JLabel("Total Participants: 0");

    private final JLabel totalWeightLabel =
            new JLabel("Total Plastic Collected: 0 kg");
    private final JLabel exerciseBookLabel =
            new JLabel("Exercise Books: 0");

    private final JLabel penSetLabel =
            new JLabel("Pen Sets: 0");

    private final JLabel shoppingBagLabel =
            new JLabel("Shopping Bags: 0");

    private final JLabel waterBottleLabel =
            new JLabel("Water Bottles: 0");

    private final JLabel specialGiftLabel =
            new JLabel("Special Gifts: 0");

    private final JLabel noRewardLabel =
            new JLabel("No Reward Yet: 0");

    public CollectionHistoryScreen() {

        setTitle("Plastic Collection History");
        setSize(1200, 750);
        setMinimumSize(new Dimension(1100, 700));
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(20, 20, 20, 20));
        mainPanel.setBackground(new Color(232, 245, 233));

        JLabel title = new JLabel(
                "PLASTIC COLLECTION HISTORY",
                JLabel.CENTER);

        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setForeground(new Color(27, 94, 32));

        table.setRowHeight(30);
        table.setFont(new Font("Arial", Font.PLAIN, 14));
        table.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 14));
        table.getColumnModel().getColumn(4).setMinWidth(0);
        table.getColumnModel().getColumn(4).setMaxWidth(0);
        table.getColumnModel().getColumn(4).setWidth(0);

        JScrollPane scrollPane = new JScrollPane(table);

        // Search panel
        JPanel searchPanel = new JPanel(
                new FlowLayout(FlowLayout.LEFT));
        searchPanel.setOpaque(false);

        JLabel searchLabel = new JLabel("Search Participant:");
        searchField.setPreferredSize(new Dimension(250, 35));

        searchPanel.add(searchLabel);
        searchPanel.add(searchField);

        searchField.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyReleased(java.awt.event.KeyEvent e) {
                searchCollections();
            }
        });

        // Statistics panel
        JPanel statsPanel = new JPanel(new GridLayout(0, 3, 15, 10));
        statsPanel.setOpaque(false);

        totalRecordsLabel.setFont(
                new Font("Arial", Font.BOLD, 16));

        totalWeightLabel.setFont(
                new Font("Arial", Font.BOLD, 16));

        statsPanel.add(totalRecordsLabel);
        statsPanel.add(totalWeightLabel);
        statsPanel.add(exerciseBookLabel);
        statsPanel.add(penSetLabel);
        statsPanel.add(shoppingBagLabel);
        statsPanel.add(waterBottleLabel);
        statsPanel.add(specialGiftLabel);
        statsPanel.add(noRewardLabel);
        // Buttons
        JButton refreshButton = new JButton("REFRESH");
        JButton backButton = new JButton("BACK");
        JButton exportPDFButton = new JButton("EXPORT PDF");
        JButton deleteButton = new JButton("DELETE SELECTED");
        JButton exportCSVButton = new JButton("EXPORT CSV");

        refreshButton.addActionListener(e -> loadCollections());
        backButton.addActionListener(e -> dispose());
        exportPDFButton.addActionListener(e -> exportCollectionPDF());
        deleteButton.addActionListener(e -> deleteSelectedCollection());
        exportCSVButton.addActionListener(e -> exportCollectionCSV());
        JPanel buttonPanel = new JPanel();
        buttonPanel.setOpaque(false);

        buttonPanel.add(refreshButton);
        buttonPanel.add(backButton);
        buttonPanel.add(exportPDFButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(exportCSVButton);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setOpaque(false);

        bottomPanel.add(statsPanel, BorderLayout.NORTH);
        bottomPanel.add(rewardChart, BorderLayout.CENTER);
        bottomPanel.add(buttonPanel, BorderLayout.SOUTH);
        // Top panel
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);

        topPanel.add(title, BorderLayout.NORTH);
        topPanel.add(searchPanel, BorderLayout.SOUTH);

        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(mainPanel);

        loadCollections();
    }

    // Load all collection records
    private void loadCollections() {

        tableModel.setRowCount(0);

        List<String[]> collections =
                collectionDAO.findAllCollections();
        updateRewardCounts(collections);

        double totalWeight = 0;

        for (String[] record : collections) {

            tableModel.addRow(record);

            totalWeight += Double.parseDouble(record[1]);
        }

        totalRecordsLabel.setText(
                "Total Participants: " + collections.size());

        totalWeightLabel.setText(
                "Total Plastic Collected: "
                        + String.format("%.2f", totalWeight) + " kg");
    }

    // Search collection records
    private void searchCollections() {

        String searchText =
                searchField.getText().trim().toLowerCase();

        tableModel.setRowCount(0);

        List<String[]> collections =
                collectionDAO.findAllCollections();

        updateRewardCounts(collections);

        double totalWeight = 0;
        int count = 0;

        for (String[] record : collections) {

            if (record[0].toLowerCase().contains(searchText)) {

                tableModel.addRow(record);

                totalWeight += Double.parseDouble(record[1]);
                count++;
            }
        }

        totalRecordsLabel.setText(
                "Total Participants: " + count);

        totalWeightLabel.setText(
                "Total Plastic Collected: "
                        + String.format("%.2f", totalWeight) + " kg");
    }


    // Count reward categories
    private void updateRewardCounts(List<String[]> collections) {

        int exerciseBooks = 0;
        int penSets = 0;
        int shoppingBags = 0;
        int waterBottles = 0;
        int specialGifts = 0;
        int noRewards = 0;

        for (String[] record : collections) {

            String reward = record[2];

            switch (reward) {

                case "Exercise book":
                    exerciseBooks++;
                    break;

                case "Pen set":
                    penSets++;
                    break;

                case "Reusable shopping bag":
                    shoppingBags++;
                    break;

                case "Water bottle":
                    waterBottles++;
                    break;

                case "Special gift":
                    specialGifts++;
                    break;

                case "No reward yet":
                    noRewards++;
                    break;
            }
        }

        exerciseBookLabel.setText("Exercise Books: " + exerciseBooks);
        penSetLabel.setText("Pen Sets: " + penSets);
        shoppingBagLabel.setText("Shopping Bags: " + shoppingBags);
        waterBottleLabel.setText("Water Bottles: " + waterBottles);
        specialGiftLabel.setText("Special Gifts: " + specialGifts);
        noRewardLabel.setText("No Reward Yet: " + noRewards);
        java.util.Map<String, Integer> chartData =
                new java.util.LinkedHashMap<>();

        chartData.put("Exercise Books", exerciseBooks);
        chartData.put("Pen Sets", penSets);
        chartData.put("Shopping Bags", shoppingBags);
        chartData.put("Water Bottles", waterBottles);
        chartData.put("Special Gifts", specialGifts);
        chartData.put("No Reward Yet", noRewards);

        rewardChart.setData(chartData);
    }
    private void exportCollectionPDF() {

        if (tableModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this,
                    "There are no collection records to export.");
            return;
        }

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Save Collection History PDF");
        fileChooser.setSelectedFile(
                new java.io.File("Collection_History.pdf"));

        int choice = fileChooser.showSaveDialog(this);

        if (choice != JFileChooser.APPROVE_OPTION) {
            return;
        }

        java.io.File file = fileChooser.getSelectedFile();

        if (!file.getName().toLowerCase().endsWith(".pdf")) {
            file = new java.io.File(file.getAbsolutePath() + ".pdf");
        }

        try (org.apache.pdfbox.pdmodel.PDDocument document =
                     new org.apache.pdfbox.pdmodel.PDDocument()) {

            org.apache.pdfbox.pdmodel.PDPage page =
                    new org.apache.pdfbox.pdmodel.PDPage();

            document.addPage(page);

            try (org.apache.pdfbox.pdmodel.PDPageContentStream content =
                         new org.apache.pdfbox.pdmodel.PDPageContentStream(
                                 document, page)) {

                content.beginText();

                        content.setFont(
                                new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD),
                                18);
                content.newLineAtOffset(50, 750);
                content.showText("PLASTIC COLLECTION HISTORY");
                content.endText();

                float y = 710;

                String[] headers = {
                        "Participant", "Weight (kg)", "Reward", "Collection Date"
                };


                        content.setFont(
                                new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD),
                                10);

                for (String header : headers) {
                    content.beginText();
                    content.newLineAtOffset(50, y);
                    content.showText(header);
                    content.endText();
                    y -= 20;
                }


                        content.setFont(
                                new PDType1Font(Standard14Fonts.FontName.HELVETICA),
                                9);

                for (int row = 0; row < tableModel.getRowCount(); row++) {

                    String line = tableModel.getValueAt(row, 0) + " | "
                            + tableModel.getValueAt(row, 1) + " | "
                            + tableModel.getValueAt(row, 2) + " | "
                            + tableModel.getValueAt(row, 3);

                    if (line.length() > 110) {
                        line = line.substring(0, 110);
                    }

                    content.beginText();
                    content.newLineAtOffset(50, y);
                    content.showText(line);
                    content.endText();

                    y -= 18;

                    if (y < 50) {
                        break;
                    }
                }

                content.beginText();
                content.newLineAtOffset(50, 30);
                content.showText("Total records: " + tableModel.getRowCount());
                content.endText();
            }

            document.save(file);

            JOptionPane.showMessageDialog(this,
                    "Collection history PDF exported successfully!");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Could not export PDF: " + e.getMessage(),
                    "PDF Export Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
    private void deleteSelectedCollection() {

        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Please select a collection record to delete.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this collection record?",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            int id = Integer.parseInt(
                    tableModel.getValueAt(selectedRow, 4).toString());

            collectionDAO.deleteCollection(id);

            JOptionPane.showMessageDialog(this,
                    "Collection record deleted successfully!");

            loadCollections();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Could not delete collection: " + e.getMessage(),
                    "Deletion Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
    private void exportCollectionCSV() {

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Save Collection History CSV");

        fileChooser.setSelectedFile(
                new java.io.File("Collection_History.csv"));

        int choice = fileChooser.showSaveDialog(this);

        if (choice != JFileChooser.APPROVE_OPTION) {
            return;
        }

        java.io.File file = fileChooser.getSelectedFile();

        if (!file.getName().toLowerCase().endsWith(".csv")) {
            file = new java.io.File(file.getAbsolutePath() + ".csv");
        }

        try (java.io.PrintWriter writer =
                     new java.io.PrintWriter(file)) {

            writer.println(
                    "Participant,Weight (kg),Reward,Collection Date");

            for (int row = 0; row < tableModel.getRowCount(); row++) {

                StringBuilder line = new StringBuilder();

                for (int column = 0; column < 4; column++) {

                    String value = tableModel
                            .getValueAt(row, column).toString();

                    value = "\"" + value.replace("\"", "\"\"") + "\"";

                    line.append(value);

                    if (column < 3) {
                        line.append(",");
                    }
                }

                writer.println(line);
            }

            JOptionPane.showMessageDialog(this,
                    "Collection history CSV exported successfully!");

        } catch (Exception e) {

            JOptionPane.showMessageDialog(this,
                    "Could not export CSV: " + e.getMessage(),
                    "CSV Export Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

}
