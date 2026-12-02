package com.plasticsegregation;

import com.plasticsegregation.database.DatabaseManager;
import com.plasticsegregation.view.WelcomeScreen;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        DatabaseManager.init();
        SwingUtilities.invokeLater(() -> new WelcomeScreen().setVisible(true));
    }
}