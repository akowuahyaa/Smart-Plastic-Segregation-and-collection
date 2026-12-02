package com.plasticsegregation.view;

import com.plasticsegregation.controller.SegregationController;
import com.plasticsegregation.model.PlasticItem;
import com.plasticsegregation.model.PlasticType;

import javax.swing.*;
import java.awt.*;

public class SegregationScreen extends JFrame {

    private final SegregationController controller = new SegregationController();

    private final JTextField nameField = new JTextField();
    private final JComboBox<PlasticType> typeBox = new JComboBox<>(PlasticType.values());
    private final JTextField weightField = new JTextField();
    private final JLabel resultLabel = new JLabel("Bin: -", SwingConstants.CENTER);

    public SegregationScreen() {
        setTitle("Segregate Plastic");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(30, 150, 30, 150));
        panel.setBackground(new Color(232, 245, 233));

        JPanel form = new JPanel(new GridLayout(3, 2, 15, 15));
        form.setOpaque(false);
        form.add(new JLabel("Item name:"));
        form.add(nameField);
        form.add(new JLabel("Plastic type:"));
        form.add(typeBox);
        form.add(new JLabel("Weight (kg):"));
        form.add(weightField);

        resultLabel.setFont(new Font("Arial", Font.BOLD, 20));
        resultLabel.setForeground(new Color(27, 94, 32));

        JButton segregateButton = styledButton("SEGREGATE");
        segregateButton.addActionListener(e -> segregate());

        JButton historyButton = styledButton("VIEW HISTORY & STATS");
        historyButton.addActionListener(e -> {
            new HistoryScreen(controller).setVisible(true);
            dispose();
        });

        JPanel buttons = new JPanel(new GridLayout(2, 1, 10, 10));
        buttons.setOpaque(false);
        buttons.add(segregateButton);
        buttons.add(historyButton);

        panel.add(form, BorderLayout.NORTH);
        panel.add(resultLabel, BorderLayout.CENTER);
        panel.add(buttons, BorderLayout.SOUTH);

        add(panel);
    }

    private JButton styledButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 16));
        button.setBackground(new Color(46, 125, 50));
        button.setForeground(Color.WHITE);
        return button;
    }

    private void segregate() {
        try {
            PlasticType type = (PlasticType) typeBox.getSelectedItem();
            PlasticItem item = controller.segregate(
                    nameField.getText(), type, weightField.getText());

            resultLabel.setText("<html><center>" + item.getName()
                    + "<br>goes to: " + item.getBin() + "</center></html>");

            nameField.setText("");
            weightField.setText("");
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Database error", JOptionPane.ERROR_MESSAGE);
        }
    }
}