package com.holding.frontend.ui;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.holding.frontend.client.ApiClient;
import com.holding.frontend.model.SesionUsuario;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingWorker;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;

// Portal de consulta para vendedores con ficha comercial y red de captados.
public class VendedorDashboardFrame extends JFrame {

    // Define los formatos de fecha para UI/API y la sesión del vendedor autenticado.
    private static final DateTimeFormatter FMT_UI = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    private static final DateTimeFormatter FMT_API = DateTimeFormatter.ISO_LOCAL_DATE;

    private final SesionUsuario sesion;

    // Mantiene las etiquetas de la ficha del vendedor y el modelo/tabla de subordinados.
    private final JLabel lblCodigo = new JLabel("-");
    private final JLabel lblNombre = new JLabel("-");
    private final JLabel lblDireccion = new JLabel("-");
    private final JLabel lblEmpresa = new JLabel("-");
    private final JLabel lblCaptador = new JLabel("-");
    private final JLabel lblFechaCaptacion = new JLabel("-");

    private final DefaultTableModel modelCaptados;
    private final JTable tablaCaptados;

    // Construye la cabecera, las pestañas de perfil y red de captados, y dispara la carga inicial.
    public VendedorDashboardFrame(SesionUsuario sesion) {
        this.sesion = sesion;
        setTitle("Holding Empresarial - Portal Vendedor");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(860, 540);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout());
        add(crearBarraSuperior(), BorderLayout.NORTH);

        JPanel perfilPanel = new JPanel(new BorderLayout(10, 10));
        perfilPanel.setBorder(new EmptyBorder(15, 15, 15, 15));

        JPanel ficha = new JPanel(new GridLayout(6, 2, 10, 12));
        ficha.setBorder(new TitledBorder("Ficha del Vendedor"));

        ficha.add(new JLabel("Código de Vendedor:"));
        ficha.add(lblCodigo);

        ficha.add(new JLabel("Nombre Completo:"));
        ficha.add(lblNombre);

        ficha.add(new JLabel("Dirección:"));
        ficha.add(lblDireccion);

        ficha.add(new JLabel("Empresa Asignada:"));
        ficha.add(lblEmpresa);

        ficha.add(new JLabel("Captado Por:"));
        ficha.add(lblCaptador);

        ficha.add(new JLabel("Fecha de Captación:"));
        ficha.add(lblFechaCaptacion);

        JButton btnRefrescarPerfil = new JButton("Actualizar Datos");
        btnRefrescarPerfil.addActionListener(e -> cargarDatosVendedor());

        JPanel southPerfil = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        southPerfil.add(btnRefrescarPerfil);

        perfilPanel.add(ficha, BorderLayout.NORTH);
        perfilPanel.add(southPerfil, BorderLayout.SOUTH);

        JPanel captadosPanel = new JPanel(new BorderLayout(10, 10));
        captadosPanel.setBorder(new EmptyBorder(15, 15, 15, 15));

        modelCaptados = new DefaultTableModel(
                new String[]{"ID", "Código", "Nombre Vendedor", "Usuario", "Dirección", "Empresa", "Fecha Captación"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablaCaptados = new JTable(modelCaptados);
        tablaCaptados.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JButton btnRefrescarCaptados = new JButton("Refrescar Red de Captados");
        btnRefrescarCaptados.addActionListener(e -> cargarDatosVendedor());
        JPanel topCaptados = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        topCaptados.add(btnRefrescarCaptados);

        captadosPanel.add(topCaptados, BorderLayout.NORTH);
        captadosPanel.add(new JScrollPane(tablaCaptados), BorderLayout.CENTER);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Mi Perfil Comercial", perfilPanel);
        tabs.addTab("Vendedores Captados", captadosPanel);

        add(tabs, BorderLayout.CENTER);

        cargarDatosVendedor();
    }

    // Convierte fechas ISO de la API al formato visual DD-MM-AAAA.
    private String apiFechaAUI(String fechaApi) {
        if (fechaApi == null || fechaApi.isBlank()) return "";
        try {
            return LocalDate.parse(fechaApi, FMT_API).format(FMT_UI);
        } catch (DateTimeParseException e) {
            return fechaApi;
        }
    }

    // Crea la barra superior con la identidad del vendedor y el botón de cierre de sesión.
    private JPanel crearBarraSuperior() {
        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(new Color(30, 100, 75));
        top.setBorder(new EmptyBorder(10, 15, 10, 15));

        JLabel lblInfo = new JLabel("Vendedor: " + sesion.getNombre() + " (" + sesion.getUsername() + ")");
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

    // Carga en segundo plano el perfil y los vendedores captados para refrescar ficha y tabla.
    private void cargarDatosVendedor() {
        Long id = sesion.getIdUsuario();
        new SwingWorker<Void, Void>() {
            private JsonObject perfilJson;
            private JsonArray captadosJson;

            @Override
            protected Void doInBackground() throws Exception {
                perfilJson = ApiClient.getGson().fromJson(ApiClient.get("/vendedores/" + id), JsonObject.class);
                captadosJson = ApiClient.getGson().fromJson(ApiClient.get("/vendedores/" + id + "/captados"), JsonArray.class);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    if (perfilJson != null) {
                        String cod = perfilJson.has("codigoVendedor") && !perfilJson.get("codigoVendedor").isJsonNull()
                                ? perfilJson.get("codigoVendedor").getAsString()
                                : String.valueOf(perfilJson.has("idVendedor") ? perfilJson.get("idVendedor").getAsLong()
                                : perfilJson.get("idUsuario").getAsLong());
                        lblCodigo.setText(cod);
                        lblNombre.setText(perfilJson.get("nombre").getAsString());
                        lblDireccion.setText(perfilJson.has("direccion") && !perfilJson.get("direccion").isJsonNull()
                                ? perfilJson.get("direccion").getAsString() : "No especificada");

                        String empNombre = perfilJson.has("empresa") && perfilJson.get("empresa").isJsonObject()
                                ? perfilJson.getAsJsonObject("empresa").get("nombre").getAsString() : "Sin asignar";
                        lblEmpresa.setText(empNombre);

                        JsonObject capObj = perfilJson.has("reclutador") && perfilJson.get("reclutador").isJsonObject()
                                ? perfilJson.getAsJsonObject("reclutador")
                                : (perfilJson.has("vendedorCaptador") && perfilJson.get("vendedorCaptador").isJsonObject()
                                ? perfilJson.getAsJsonObject("vendedorCaptador") : null);
                        lblCaptador.setText(capObj != null ? capObj.get("nombre").getAsString() : "Ninguno (Vendedor Raíz)");

                        String fechaCap = perfilJson.has("fechaCaptacion") && !perfilJson.get("fechaCaptacion").isJsonNull()
                                ? apiFechaAUI(perfilJson.get("fechaCaptacion").getAsString()) : "N/A";
                        lblFechaCaptacion.setText(fechaCap);
                    }

                    modelCaptados.setRowCount(0);
                    if (captadosJson != null) {
                        for (JsonElement el : captadosJson) {
                            JsonObject v = el.getAsJsonObject();
                            long idCap = v.has("idVendedor") ? v.get("idVendedor").getAsLong()
                                    : v.get("idUsuario").getAsLong();
                            String codCap = v.has("codigoVendedor") && !v.get("codigoVendedor").isJsonNull()
                                    ? v.get("codigoVendedor").getAsString() : "";
                            String emp = v.has("empresa") && v.get("empresa").isJsonObject()
                                    ? v.getAsJsonObject("empresa").get("nombre").getAsString() : "";
                            String fecha = v.has("fechaCaptacion") && !v.get("fechaCaptacion").isJsonNull()
                                    ? apiFechaAUI(v.get("fechaCaptacion").getAsString()) : "";

                            modelCaptados.addRow(new Object[]{
                                    idCap,
                                    codCap,
                                    v.get("nombre").getAsString(),
                                    v.has("username") && !v.get("username").isJsonNull() ? v.get("username").getAsString() : "",
                                    v.has("direccion") && !v.get("direccion").isJsonNull() ? v.get("direccion").getAsString() : "",
                                    emp,
                                    fecha
                            });
                        }
                    }
                } catch (Exception ex) {
                    Throwable causa = ex.getCause() != null ? ex.getCause() : ex;
                    JOptionPane.showMessageDialog(VendedorDashboardFrame.this,
                            "Error al cargar datos del vendedor: " + causa.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }
}