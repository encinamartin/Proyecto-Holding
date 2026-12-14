package com.holding.frontend;

import com.holding.frontend.ui.LoginFrame;

import javax.swing.*;

/**
 * Punto de entrada de la aplicación de escritorio Java Swing (Cliente PC 3).
 */
public class MainSwingApp {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        SwingUtilities.invokeLater(() -> {
            LoginFrame loginFrame = new LoginFrame();
            loginFrame.setVisible(true);
        });
    }
}