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
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingWorker;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;

// Portal de consulta para asesores con perfil profesional y asignaciones empresa-área.
public class AsesorDashboardFrame extends JFrame {

    // Define los formatos de fecha para UI/API y la sesión del asesor autenticado.
    private static final DateTimeFormatter FMT_UI = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    private static final DateTimeFormatter FMT_API = DateTimeFormatter.ISO_LOCAL_DATE;

    private final SesionUsuario sesion;

    // Mantiene las etiquetas de la ficha del asesor y el modelo/tabla de asignaciones.
    private final JLabel lblCodigo = new JLabel("-");
    private final JLabel lblNombre = new JLabel("-");
    private final JLabel lblTitulacion = new JLabel("-");
    private final JLabel lblDireccion = new JLabel("-");

    private final DefaultTableModel modelAsignaciones;
    private final JTable tablaAsignaciones;

    // Construye la cabecera, la ficha de perfil, la grilla de asignaciones y dispara la carga.
    public AsesorDashboardFrame(SesionUsuario sesion) {
        this.sesion = sesion;
        setTitle("Holding Empresarial - Portal Asesor");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(860, 540);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout());
        add(crearBarraSuperior(), BorderLayout.NORTH);

        JPanel contenido = new JPanel(new BorderLayout(10, 12));
        contenido.setBorder(new EmptyBorder(15, 15, 15, 15));

        JPanel ficha = new JPanel(new GridLayout(2, 4, 10, 8));
        ficha.setBorder(new TitledBorder("Perfil Profesional del Asesor"));

        ficha.add(new JLabel("Código Asesor:"));
        ficha.add(lblCodigo);

        ficha.add(new JLabel("Nombre Completo:"));
        ficha.add(lblNombre);

        ficha.add(new JLabel("Titulación / Especialidad:"));
        ficha.add(lblTitulacion);

        ficha.add(new JLabel("Dirección:"));
        ficha.add(lblDireccion);

        JPanel tablaPanel = new JPanel(new BorderLayout(5, 5));
        tablaPanel.setBorder(new TitledBorder("Empresas y Áreas de Mercado Asesoradas"));

        modelAsignaciones = new DefaultTableModel(
                new String[]{"ID Asignación", "Empresa Asesorada", "Área de Mercado", "Fecha de Inicio"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablaAsignaciones = new JTable(modelAsignaciones);
        tablaAsignaciones.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JButton btnRefrescar = new JButton("Actualizar Asignaciones");
        btnRefrescar.addActionListener(e -> cargarDatosAsesor());
        JPanel topBtn = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        topBtn.add(btnRefrescar);

        tablaPanel.add(topBtn, BorderLayout.NORTH);
        tablaPanel.add(new JScrollPane(tablaAsignaciones), BorderLayout.CENTER);

        contenido.add(ficha, BorderLayout.NORTH);
        contenido.add(tablaPanel, BorderLayout.CENTER);

        add(contenido, BorderLayout.CENTER);

        cargarDatosAsesor();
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

    // Crea la barra superior con los datos de sesión y el botón para volver al login.
    private JPanel crearBarraSuperior() {
        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(new Color(95, 55, 120));
        top.setBorder(new EmptyBorder(10, 15, 10, 15));

        JLabel lblInfo = new JLabel("Asesor: " + sesion.getNombre() + " (" + sesion.getUsername() + ")");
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

    // Carga en segundo plano el perfil y las asignaciones del asesor para refrescar ficha y tabla.
    private void cargarDatosAsesor() {
        Long id = sesion.getIdUsuario();
        new SwingWorker<Void, Void>() {
            private JsonObject perfilJson;
            private JsonArray asignacionesJson;

            @Override
            protected Void doInBackground() throws Exception {
                perfilJson = ApiClient.getGson().fromJson(ApiClient.get("/asesores/" + id), JsonObject.class);
                asignacionesJson = ApiClient.getGson().fromJson(ApiClient.get("/asesores/" + id + "/asignaciones"), JsonArray.class);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    if (perfilJson != null) {
                        String cod = perfilJson.has("codigoAsesor") && !perfilJson.get("codigoAsesor").isJsonNull()
                                ? perfilJson.get("codigoAsesor").getAsString()
                                : String.valueOf(perfilJson.has("idAsesor") ? perfilJson.get("idAsesor").getAsLong()
                                : perfilJson.get("idUsuario").getAsLong());
                        lblCodigo.setText(cod);
                        lblNombre.setText(perfilJson.get("nombre").getAsString());
                        lblTitulacion.setText(perfilJson.has("titulacion") && !perfilJson.get("titulacion").isJsonNull()
                                ? perfilJson.get("titulacion").getAsString() : "No especificada");
                        lblDireccion.setText(perfilJson.has("direccion") && !perfilJson.get("direccion").isJsonNull()
                                ? perfilJson.get("direccion").getAsString() : "No especificada");
                    }

                    modelAsignaciones.setRowCount(0);
                    if (asignacionesJson != null) {
                        for (JsonElement el : asignacionesJson) {
                            JsonObject asig = el.getAsJsonObject();
                            long idAsig = asig.has("id") ? asig.get("id").getAsLong()
                                    : (asig.has("idAsignacion") ? asig.get("idAsignacion").getAsLong() : 0L);

                            String empNombre = asig.has("empresa") && asig.get("empresa").isJsonObject()
                                    ? asig.getAsJsonObject("empresa").get("nombre").getAsString() : "";
                            String areaNombre = asig.has("areaMercado") && asig.get("areaMercado").isJsonObject()
                                    ? asig.getAsJsonObject("areaMercado").get("nombre").getAsString()
                                    : (asig.has("area") && asig.get("area").isJsonObject()
                                    ? asig.getAsJsonObject("area").get("nombre").getAsString() : "");
                            String fecha = asig.has("fechaInicio") && !asig.get("fechaInicio").isJsonNull()
                                    ? apiFechaAUI(asig.get("fechaInicio").getAsString()) : "";

                            modelAsignaciones.addRow(new Object[]{idAsig, empNombre, areaNombre, fecha});
                        }
                    }
                } catch (Exception ex) {
                    Throwable causa = ex.getCause() != null ? ex.getCause() : ex;
                    JOptionPane.showMessageDialog(AsesorDashboardFrame.this,
                            "Error al cargar datos del asesor: " + causa.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }
}