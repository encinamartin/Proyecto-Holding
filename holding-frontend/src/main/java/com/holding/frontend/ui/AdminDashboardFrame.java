package com.holding.frontend.ui;

import com.holding.frontend.model.SesionUsuario;
import com.holding.frontend.ui.panels.AreasPanel;
import com.holding.frontend.ui.panels.AsesoresPanel;
import com.holding.frontend.ui.panels.EmpresasPanel;
import com.holding.frontend.ui.panels.PaisesPanel;
import com.holding.frontend.ui.panels.VendedoresPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.border.EmptyBorder;

// Ventana principal del administrador con pestañas CRUD y recarga automática al cambiar de vista.
public class AdminDashboardFrame extends JFrame {

    // Almacena la sesión activa del administrador autenticado.
    private final SesionUsuario sesion;

    // Configura la ventana, la cabecera, las pestañas del holding y la sincronización al navegar.
    public AdminDashboardFrame(SesionUsuario sesion) {
        this.sesion = sesion;
        setTitle("Holding Empresarial - Panel Administrador");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1080, 700);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout());
        add(crearBarraSuperior(), BorderLayout.NORTH);

        PaisesPanel paisesPanel = new PaisesPanel();
        AreasPanel areasPanel = new AreasPanel();
        EmpresasPanel empresasPanel = new EmpresasPanel();
        VendedoresPanel vendedoresPanel = new VendedoresPanel();
        AsesoresPanel asesoresPanel = new AsesoresPanel();

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Países", paisesPanel);
        tabs.addTab("Áreas de Mercado", areasPanel);
        tabs.addTab("Empresas del Holding", empresasPanel);
        tabs.addTab("Vendedores", vendedoresPanel);
        tabs.addTab("Asesores y Asignaciones", asesoresPanel);

        tabs.addChangeListener(e -> {
            switch (tabs.getSelectedIndex()) {
                case 0 -> paisesPanel.cargarDatos();
                case 1 -> areasPanel.cargarDatos();
                case 2 -> empresasPanel.cargarCatalogosYDatos();
                case 3 -> vendedoresPanel.cargarCatalogosYDatos();
                case 4 -> asesoresPanel.cargarCatalogosYDatos();
            }
        });

        add(tabs, BorderLayout.CENTER);
    }

    // Construye la barra superior con la identidad del usuario y el botón de cierre de sesión.
    private JPanel crearBarraSuperior() {
        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(new Color(25, 55, 109));
        top.setBorder(new EmptyBorder(10, 15, 10, 15));

        JLabel lblInfo = new JLabel("Administrador: " + sesion.getNombre() + " (" + sesion.getUsername() + ")");
        lblInfo.setForeground(Color.WHITE);
        lblInfo.setFont(new Font("SansSerif", Font.BOLD, 14));

        JButton btnSalir = new JButton("Cerrar Sesión");
        btnSalir.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });

        top.add(lblInfo, BorderLayout.WEST);
        top.add(btnSalir, BorderLayout.EAST);
        return top;
    }
}