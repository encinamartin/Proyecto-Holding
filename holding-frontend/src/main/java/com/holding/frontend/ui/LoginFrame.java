package com.holding.frontend.ui;

import com.holding.frontend.client.ApiClient;
import com.holding.frontend.model.SesionUsuario;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.Map;

/**
 * Ventana de inicio de sesión distribuido para el sistema Holding Empresarial.
 */
public class LoginFrame extends JFrame {

    private final JTextField txtServerUrl;
    private final JTextField txtUsername;
    private final JPasswordField txtPassword;
    private final JButton btnIngresar;
    private final JLabel lblEstado;

    public LoginFrame() {
        setTitle("Holding Empresarial - Acceso al Sistema");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(430, 340);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 15));
        mainPanel.setBorder(new EmptyBorder(20, 25, 20, 25));

        // Encabezado
        JLabel lblTitulo = new JLabel("HOLDING EMPRESARIAL", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 18));
        lblTitulo.setForeground(new Color(25, 55, 109));
        mainPanel.add(lblTitulo, BorderLayout.NORTH);

        // Formulario central
        JPanel formPanel = new JPanel(new GridLayout(6, 1, 5, 5));

        formPanel.add(new JLabel("Servidor API (PC 2):"));
        txtServerUrl = new JTextField(ApiClient.getBaseUrl());
        formPanel.add(txtServerUrl);

        formPanel.add(new JLabel("Usuario:"));
        txtUsername = new JTextField();
        formPanel.add(txtUsername);

        formPanel.add(new JLabel("Contraseña:"));
        txtPassword = new JPasswordField();
        formPanel.add(txtPassword);

        mainPanel.add(formPanel, BorderLayout.CENTER);

        // Pie con botón y estado
        JPanel southPanel = new JPanel(new BorderLayout(5, 8));
        btnIngresar = new JButton("Iniciar Sesión");
        btnIngresar.setOpaque(true); 
        btnIngresar.setContentAreaFilled(true); 
        btnIngresar.setBorderPainted(false);
        btnIngresar.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnIngresar.setBackground(new Color(25, 55, 109));
        btnIngresar.setForeground(Color.WHITE);
        btnIngresar.setFocusPainted(false);

        lblEstado = new JLabel(" ", SwingConstants.CENTER);
        lblEstado.setForeground(new Color(180, 30, 30));

        southPanel.add(btnIngresar, BorderLayout.NORTH);
        southPanel.add(lblEstado, BorderLayout.SOUTH);
        mainPanel.add(southPanel, BorderLayout.SOUTH);

        setContentPane(mainPanel);

        // Eventos
        btnIngresar.addActionListener(e -> autenticar());
        getRootPane().setDefaultButton(btnIngresar);
    }

    private void autenticar() {
        String url = txtServerUrl.getText().trim();
        String user = txtUsername.getText().trim();
        String pass = new String(txtPassword.getPassword());

        if (url.isEmpty() || user.isEmpty() || pass.isEmpty()) {
            lblEstado.setText("Complete todos los campos.");
            return;
        }

        ApiClient.setBaseUrl(url);
        btnIngresar.setEnabled(false);
        lblEstado.setForeground(new Color(40, 90, 140));
        lblEstado.setText("Conectando con el servidor...");

        // Ejecutar petición HTTP en segundo plano para no congelar la interfaz Swing
        SwingWorker<SesionUsuario, Void> worker = new SwingWorker<>() {
            @Override
            protected SesionUsuario doInBackground() throws Exception {
                Map<String, String> credenciales = Map.of(
                        "username", user,
                        "password", pass
                );
                String json = ApiClient.post("/auth/login", credenciales);
                return ApiClient.getGson().fromJson(json, SesionUsuario.class);
            }

            @Override
            protected void done() {
                btnIngresar.setEnabled(true);
                try {
                    SesionUsuario sesion = get();
                    abrirDashboardPorRol(sesion);
                } catch (Exception ex) {
                    Throwable causa = ex.getCause() != null ? ex.getCause() : ex;
                    lblEstado.setForeground(new Color(180, 30, 30));
                    lblEstado.setText(causa.getMessage());
                }
            }
        };
        worker.execute();
    }

    private void abrirDashboardPorRol(SesionUsuario sesion) {
        dispose();
        switch (sesion.getRol()) {
            case "ADMIN","ADMINISTRADOR" -> new AdminDashboardFrame(sesion).setVisible(true);
            case "VENDEDOR" -> new VendedorDashboardFrame(sesion).setVisible(true);
            case "ASESOR" -> new AsesorDashboardFrame(sesion).setVisible(true);
            default -> {
                JOptionPane.showMessageDialog(null,
                        "Rol no reconocido: " + sesion.getRol(),
                        "Error de Sesión",
                        JOptionPane.ERROR_MESSAGE);
                new LoginFrame().setVisible(true);
            }
        }
    }
}