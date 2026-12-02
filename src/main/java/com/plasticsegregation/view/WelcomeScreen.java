package com.plasticsegregation.view;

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

        JLabel title = new JLabel("SMART PLASTIC SEGREGATION SYSTEM", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 27));
        title.setForeground(new Color(27, 94, 32));

        JLabel subtitle = new JLabel("Making Our Environment Cleaner and Greener", SwingConstants.CENTER);
        subtitle.setFont(new Font("Arial", Font.PLAIN, 18));

        JButton startButton = new JButton("GET STARTED");
        startButton.setFont(new Font("Arial", Font.BOLD, 16));
        startButton.setBackground(new Color(46, 125, 50));
        startButton.setForeground(Color.WHITE);

        // Step 4 below: this replaces the old popup
        startButton.addActionListener(e -> {
            new SegregationScreen().setVisible(true);
            dispose(); // closes the welcome window
        });

        JPanel centerPanel = new JPanel(new GridLayout(3, 1, 15, 15));
        centerPanel.setOpaque(false);
        centerPanel.add(title);
        centerPanel.add(subtitle);
        centerPanel.add(startButton);

        panel.add(centerPanel, BorderLayout.CENTER);
        add(panel);
    }
}