package com.plasticsegregation.view;

import javax.swing.*;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;

public class BarChartPanel extends JPanel {

    private Map<String, Double> data = new LinkedHashMap<>();

    public BarChartPanel() {
        setOpaque(false);
        setPreferredSize(new Dimension(340, 0));
    }

    public void setData(Map<String, Double> data) {
        this.data = data;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        g2.setColor(new Color(27, 94, 32));
        g2.setFont(new Font("Arial", Font.BOLD, 15));
        g2.drawString("Weight per bin (kg)", 10, 20);

        if (data.isEmpty()) {
            g2.setFont(new Font("Arial", Font.PLAIN, 14));
            g2.drawString("No data yet", 10, 50);
            g2.dispose();
            return;
        }

        double max = data.values().stream().mapToDouble(Double::doubleValue).max().orElse(1);
        int maxBarWidth = getWidth() - 20 - 70; // leave room for the value text
        int y = 45;

        for (Map.Entry<String, Double> entry : data.entrySet()) {
            g2.setColor(Color.DARK_GRAY);
            g2.setFont(new Font("Arial", Font.PLAIN, 12));
            g2.drawString(entry.getKey(), 10, y);

            int barWidth = (int) (entry.getValue() / max * maxBarWidth);
            g2.setColor(new Color(46, 125, 50));
            g2.fillRoundRect(10, y + 6, Math.max(barWidth, 2), 20, 6, 6);

            g2.setColor(Color.DARK_GRAY);
            g2.drawString(String.format("%.2f", entry.getValue()), 10 + barWidth + 8, y + 21);

            y += 55;
        }
        g2.dispose();
    }
}