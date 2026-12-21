package com.holding.frontend;

import com.holding.frontend.ui.LoginFrame;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

// Punto de entrada de la aplicación de escritorio Java Swing para el cliente distribuido.
public class MainSwingApp {

    // Configura el aspecto visual del sistema y lanza la ventana de login en el EDT.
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