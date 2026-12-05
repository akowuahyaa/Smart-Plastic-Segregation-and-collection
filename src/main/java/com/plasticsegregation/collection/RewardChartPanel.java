package com.plasticsegregation.collection;

import javax.swing.*;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;

public class RewardChartPanel extends JPanel {

    private final Map<String, Integer> rewardData =
            new LinkedHashMap<>();

    public RewardChartPanel() {
        setOpaque(false);
        setPreferredSize(new Dimension(400, 220));
    }

    public void setData(Map<String, Integer> data) {
        rewardData.clear();
        rewardData.putAll(data);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setColor(new Color(27, 94, 32));
        g2.setFont(new Font("Arial", Font.BOLD, 16));
        g2.drawString("Reward Distribution", 10, 20);

        if (rewardData.isEmpty()) {
            g2.setFont(new Font("Arial", Font.PLAIN, 13));
            g2.drawString("No data yet", 10, 50);
            g2.dispose();
            return;
        }

        int max = rewardData.values().stream()
                .mapToInt(Integer::intValue)
                .max()
                .orElse(1);

        int y = 45;
        int maxBarWidth = 180;

        g2.setFont(new Font("Arial", Font.PLAIN, 12));

        for (Map.Entry<String, Integer> entry :
                rewardData.entrySet()) {

            g2.setColor(Color.DARK_GRAY);
            g2.drawString(entry.getKey(), 10, y + 12);

            int barWidth = max == 0 ? 0 :
                    (int) ((double) entry.getValue()
                            / max * maxBarWidth);

            g2.setColor(new Color(46, 125, 50));
            g2.fillRoundRect(
                    200, y, barWidth, 18, 6, 6);

            g2.setColor(Color.DARK_GRAY);
            g2.drawString(
                    String.valueOf(entry.getValue()),
                    205 + barWidth, y + 14);

            y += 30;
        }

        g2.dispose();
    }
}