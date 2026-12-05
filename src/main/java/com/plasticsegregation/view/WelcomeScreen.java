
        package com.plasticsegregation.view;

import com.plasticsegregation.collection.CollectionScreen;

import javax.swing.*;
import java.awt.*;

public class WelcomeScreen extends JFrame {

    public WelcomeScreen() {
        setTitle("Smart Plastic Segregation System");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(232, 245, 233));

        JLabel title = new JLabel(
                "SMART PLASTIC SEGREGATION SYSTEM",
                SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 27));
        title.setForeground(new Color(27, 94, 32));

        JLabel subtitle = new JLabel(
                "Making Our Environment Cleaner and Greener",
                SwingConstants.CENTER);
        subtitle.setFont(new Font("Arial", Font.PLAIN, 18));

        JButton startButton = new JButton("GET STARTED");
        startButton.setFont(new Font("Arial", Font.BOLD, 16));
        startButton.setBackground(new Color(46, 125, 50));
        startButton.setForeground(Color.WHITE);

        startButton.addActionListener(e -> {
            new SegregationScreen().setVisible(true);
            dispose();
        });

        // New Plastic Collection Button
        JButton collectionButton =
                new JButton("PLASTIC COLLECTION & REWARDS");

        collectionButton.setFont(new Font("Arial", Font.BOLD, 16));
        collectionButton.setBackground(new Color(27, 94, 32));
        collectionButton.setForeground(Color.WHITE);

        collectionButton.addActionListener(e -> {
            new CollectionScreen().setVisible(true);
        });

        JPanel centerPanel = new JPanel(new GridLayout(4, 1, 15, 15));
        centerPanel.setOpaque(false);

        centerPanel.add(title);
        centerPanel.add(subtitle);
        centerPanel.add(startButton);
        centerPanel.add(collectionButton);

        panel.add(centerPanel, BorderLayout.CENTER);
        add(panel);
    }
}
