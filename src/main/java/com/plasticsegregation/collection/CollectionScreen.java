package com.plasticsegregation.collection;

import com.plasticsegregation.database.CollectionDAO;

import javax.swing.*;
import java.awt.*;

public class CollectionScreen extends JFrame {

    private final JTextField nameField = new JTextField(20);
    private final JTextField weightField = new JTextField(20);
    private final JLabel rewardLabel =
            new JLabel("Your reward will appear here.");

    // Database connection
    private final CollectionDAO collectionDAO = new CollectionDAO();

    // Calculated reward details
    private String calculatedReward;
    private String calculatedName;
    private double calculatedWeight;

    public CollectionScreen() {

        setTitle("Plastic Collection & Reward Scheme");
        setSize(550, 450);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(8, 1, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(25, 35, 25, 35));
        panel.setBackground(new Color(232, 245, 233));

        JLabel title = new JLabel(
                "PLASTIC COLLECTION SCHEME", JLabel.CENTER);

        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setForeground(new Color(27, 94, 32));

        JLabel nameLabel = new JLabel("Participant Name:");
        JLabel weightLabel = new JLabel("Plastic Weight (kg):");

        JButton calculateButton =
                new JButton("CALCULATE REWARD");

        calculateButton.setBackground(new Color(46, 125, 50));
        calculateButton.setForeground(Color.WHITE);
        calculateButton.setFont(new Font("Arial", Font.BOLD, 14));

        JButton saveButton =
                new JButton("SAVE COLLECTION");

        saveButton.setBackground(new Color(27, 94, 32));
        saveButton.setForeground(Color.WHITE);
        saveButton.setFont(new Font("Arial", Font.BOLD, 14));

        rewardLabel.setHorizontalAlignment(JLabel.CENTER);
        rewardLabel.setFont(new Font("Arial", Font.BOLD, 15));
        rewardLabel.setForeground(new Color(27, 94, 32));

        calculateButton.addActionListener(e -> calculateReward());
        saveButton.addActionListener(e -> saveCollection());

        panel.add(title);
        panel.add(nameLabel);
        panel.add(nameField);
        panel.add(weightLabel);
        panel.add(weightField);
        panel.add(calculateButton);
        panel.add(rewardLabel);
        panel.add(saveButton);

        add(panel);
    }

    private void calculateReward() {

        calculatedReward = null;

        String name = nameField.getText().trim();
        String weightText = weightField.getText().trim();

        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter the participant's name.");
            return;
        }

        try {
            double weight = Double.parseDouble(weightText);

            if (!Double.isFinite(weight) || weight <= 0) {
                JOptionPane.showMessageDialog(this,
                        "Please enter a valid positive weight.");
                return;
            }

            String reward;

            if (weight < 1) {
                reward = "No reward yet";
            } else if (weight < 3) {
                reward = "Exercise book";
            } else if (weight < 5) {
                reward = "Pen set";
            } else if (weight < 10) {
                reward = "Reusable shopping bag";
            } else if (weight < 20) {
                reward = "Water bottle";
            } else {
                reward = "Special gift";
            }

            calculatedReward = reward;
            calculatedName = name;
            calculatedWeight = weight;

            rewardLabel.setText(
                    "<html><center>Participant: " + name
                            + "<br>Weight: " + weight + " kg"
                            + "<br>Reward: " + reward
                            + "</center></html>");

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "Please enter a valid number for the weight.");
        }
    }

    private void saveCollection() {

        if (calculatedReward == null) {
            JOptionPane.showMessageDialog(this,
                    "Please calculate the reward first.");
            return;
        }

        String name = nameField.getText().trim();

        try {
            double currentWeight =
                    Double.parseDouble(weightField.getText().trim());

            if (!name.equals(calculatedName)
                    || Double.compare(currentWeight, calculatedWeight) != 0) {

                JOptionPane.showMessageDialog(this,
                        "Your details have changed. Please calculate the reward again.");

                calculatedReward = null;
                return;
            }

            collectionDAO.saveCollection(
                    calculatedName,
                    calculatedWeight,
                    calculatedReward
            );

            JOptionPane.showMessageDialog(this,
                    "Collection saved successfully!\nReward: "
                            + calculatedReward);

            nameField.setText("");
            weightField.setText("");
            rewardLabel.setText("Your reward will appear here.");

            calculatedReward = null;

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "Please enter a valid weight.");
        } catch (RuntimeException e) {
            JOptionPane.showMessageDialog(this,
                    e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}