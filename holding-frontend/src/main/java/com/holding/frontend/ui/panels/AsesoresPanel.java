package com.holding.frontend.ui.panels;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.holding.frontend.client.ApiClient;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingWorker;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;

// Panel Swing para administrar asesores y sus asignaciones ternarias empresa-área.
public class AsesoresPanel extends JPanel {

    // Define los formatos de fecha para interfaz y API junto con el ítem tipado de combos.
    private static final DateTimeFormatter FMT_UI = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    private static final DateTimeFormatter FMT_API = DateTimeFormatter.ISO_LOCAL_DATE;

    private static class ItemOpcion {
        final Long id;
        final String etiqueta;

        ItemOpcion(Long id, String etiqueta) {
            this.id = id;
            this.etiqueta = etiqueta;
        }

        @Override
        public String toString() {
            return etiqueta + " (ID: " + id + ")";
        }
    }

    // Mantiene el estado del formulario, tabla y caché de asesores seleccionados.
    private final DefaultTableModel modelAsesores;
    private final JTable tablaAsesores;
    private final JTextField txtCodigoAsesor;
    private final JTextField txtNombre;
    private final JTextField txtDireccion;
    private final JTextField txtTitulacion;
    private final JTextField txtUsername;
    private final JPasswordField txtPassword;
    private Long idAsesorSeleccionado = null;
    private final List<JsonObject> cacheAsesores = new ArrayList<>();

    // Mantiene los controles y la tabla de asignaciones ternarias del asesor activo.
    private final DefaultTableModel modelAsignaciones;
    private final JTable tablaAsignaciones;
    private final JComboBox<ItemOpcion> cmbEmpresa;
    private final JComboBox<ItemOpcion> cmbArea;
    private final JTextField txtFechaInicio;

    // Construye el split pane superior/inferior, registra eventos y dispara la carga inicial.
    public AsesoresPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(12, 12, 12, 12));

        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        splitPane.setResizeWeight(0.55);

        JPanel panelSuperior = new JPanel(new BorderLayout(8, 8));
        panelSuperior.setBorder(new TitledBorder("1. Gestión de Asesores del Holding"));

        JPanel formAsesor = new JPanel(new GridLayout(3, 4, 10, 6));
        formAsesor.add(new JLabel("Código Asesor:"));
        txtCodigoAsesor = new JTextField();
        formAsesor.add(txtCodigoAsesor);

        formAsesor.add(new JLabel("Nombre Completo:"));
        txtNombre = new JTextField();
        formAsesor.add(txtNombre);

        formAsesor.add(new JLabel("Titulación / Especialidad:"));
        txtTitulacion = new JTextField();
        formAsesor.add(txtTitulacion);

        formAsesor.add(new JLabel("Dirección:"));
        txtDireccion = new JTextField();
        formAsesor.add(txtDireccion);

        formAsesor.add(new JLabel("Usuario (Login):"));
        txtUsername = new JTextField();
        formAsesor.add(txtUsername);

        formAsesor.add(new JLabel("Contraseña:"));
        txtPassword = new JPasswordField();
        formAsesor.add(txtPassword);

        JPanel btnAsesorPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        JButton btnGuardar = new JButton("Guardar / Actualizar Asesor");
        JButton btnEliminar = new JButton("Eliminar Asesor");
        JButton btnLimpiar = new JButton("Limpiar");
        JButton btnRefrescar = new JButton("Refrescar Todo");

        btnAsesorPanel.add(btnGuardar);
        btnAsesorPanel.add(btnEliminar);
        btnAsesorPanel.add(btnLimpiar);
        btnAsesorPanel.add(btnRefrescar);

        JPanel topFormWrapper = new JPanel(new BorderLayout());
        topFormWrapper.add(formAsesor, BorderLayout.CENTER);
        topFormWrapper.add(btnAsesorPanel, BorderLayout.SOUTH);

        modelAsesores = new DefaultTableModel(
                new String[]{"ID", "Código", "Nombre", "Titulación", "Usuario", "Dirección"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablaAsesores = new JTable(modelAsesores);
        tablaAsesores.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        panelSuperior.add(topFormWrapper, BorderLayout.NORTH);
        panelSuperior.add(new JScrollPane(tablaAsesores), BorderLayout.CENTER);

        JPanel panelInferior = new JPanel(new BorderLayout(8, 8));
        panelInferior.setBorder(new TitledBorder("2. Asignaciones del Asesor Seleccionado (Empresa + Área de Mercado)"));

        JPanel formAsignacion = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        formAsignacion.add(new JLabel("Empresa:"));
        cmbEmpresa = new JComboBox<>();
        formAsignacion.add(cmbEmpresa);

        formAsignacion.add(new JLabel("Área de Mercado:"));
        cmbArea = new JComboBox<>();
        formAsignacion.add(cmbArea);

        formAsignacion.add(new JLabel("Fecha Inicio (DD-MM-AAAA):"));
        txtFechaInicio = new JTextField("15-01-2026", 10);
        formAsignacion.add(txtFechaInicio);

        JButton btnAsignar = new JButton("Asignar Empresa y Área");
        JButton btnQuitarAsignacion = new JButton("Quitar Asignación Seleccionada");
        formAsignacion.add(btnAsignar);
        formAsignacion.add(btnQuitarAsignacion);

        modelAsignaciones = new DefaultTableModel(
                new String[]{"ID Asignación", "Empresa", "Área de Mercado", "Fecha Inicio"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablaAsignaciones = new JTable(modelAsignaciones);
        tablaAsignaciones.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        panelInferior.add(formAsignacion, BorderLayout.NORTH);
        panelInferior.add(new JScrollPane(tablaAsignaciones), BorderLayout.CENTER);

        splitPane.setTopComponent(panelSuperior);
        splitPane.setBottomComponent(panelInferior);
        add(splitPane, BorderLayout.CENTER);

        tablaAsesores.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tablaAsesores.getSelectedRow() != -1) {
                cargarAsesorEnFormulario(tablaAsesores.getSelectedRow());
            }
        });

        btnGuardar.addActionListener(e -> guardarAsesor());
        btnEliminar.addActionListener(e -> eliminarAsesor());
        btnLimpiar.addActionListener(e -> limpiarFormulario());
        btnRefrescar.addActionListener(e -> cargarCatalogosYDatos());
        btnAsignar.addActionListener(e -> asignarEmpresaArea());
        btnQuitarAsignacion.addActionListener(e -> eliminarAsignacion());

        cargarCatalogosYDatos();
    }

    // Convierte fechas entre el formato visual (DD-MM-AAAA) y el formato ISO de la API.
    private String apiFechaAUI(String fechaApi) {
        if (fechaApi == null || fechaApi.isBlank()) return "";
        try {
            return LocalDate.parse(fechaApi, FMT_API).format(FMT_UI);
        } catch (DateTimeParseException e) {
            return fechaApi;
        }
    }

    private String uiFechaAApi(String fechaUi) throws DateTimeParseException {
        return LocalDate.parse(fechaUi.trim(), FMT_UI).format(FMT_API);
    }

    // Carga en segundo plano asesores, empresas y áreas para poblar combos y tabla principal.
    public void cargarCatalogosYDatos() {
        new SwingWorker<Void, Void>() {
            private JsonArray asesoresJson;
            private JsonArray empresasJson;
            private JsonArray areasJson;

            @Override
            protected Void doInBackground() throws Exception {
                asesoresJson = ApiClient.getGson().fromJson(ApiClient.get("/asesores"), JsonArray.class);
                empresasJson = ApiClient.getGson().fromJson(ApiClient.get("/empresas"), JsonArray.class);
                areasJson = ApiClient.getGson().fromJson(ApiClient.get("/areas"), JsonArray.class);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    cmbEmpresa.removeAllItems();
                    for (JsonElement el : empresasJson) {
                        JsonObject emp = el.getAsJsonObject();
                        cmbEmpresa.addItem(new ItemOpcion(
                                emp.get("idEmpresa").getAsLong(),
                                emp.get("nombre").getAsString()
                        ));
                    }

                    cmbArea.removeAllItems();
                    for (JsonElement el : areasJson) {
                        JsonObject area = el.getAsJsonObject();
                        cmbArea.addItem(new ItemOpcion(
                                area.get("idArea").getAsLong(),
                                area.get("nombre").getAsString()
                        ));
                    }

                    cacheAsesores.clear();
                    modelAsesores.setRowCount(0);
                    for (JsonElement el : asesoresJson) {
                        JsonObject a = el.getAsJsonObject();
                        cacheAsesores.add(a);

                        long idAsesor = a.has("idAsesor") ? a.get("idAsesor").getAsLong()
                                : a.get("idUsuario").getAsLong();
                        modelAsesores.addRow(new Object[]{
                                idAsesor,
                                a.has("codigoAsesor") && !a.get("codigoAsesor").isJsonNull() ? a.get("codigoAsesor").getAsString() : "",
                                a.get("nombre").getAsString(),
                                a.has("titulacion") && !a.get("titulacion").isJsonNull() ? a.get("titulacion").getAsString() : "",
                                a.has("username") && !a.get("username").isJsonNull() ? a.get("username").getAsString() : "",
                                a.has("direccion") && !a.get("direccion").isJsonNull() ? a.get("direccion").getAsString() : ""
                        });
                    }
                } catch (Exception ex) {
                    Throwable causa = ex.getCause() != null ? ex.getCause() : ex;
                    JOptionPane.showMessageDialog(AsesoresPanel.this,
                            "Error al cargar asesores: " + causa.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    // Rellena el formulario con el asesor seleccionado y consulta sus asignaciones vigentes.
    private void cargarAsesorEnFormulario(int row) {
        if (row < 0 || row >= cacheAsesores.size()) return;
        JsonObject a = cacheAsesores.get(row);

        idAsesorSeleccionado = a.has("idAsesor") ? a.get("idAsesor").getAsLong()
                : a.get("idUsuario").getAsLong();
        txtCodigoAsesor.setText(a.has("codigoAsesor") && !a.get("codigoAsesor").isJsonNull()
                ? a.get("codigoAsesor").getAsString() : "");
        txtNombre.setText(a.get("nombre").getAsString());
        txtTitulacion.setText(a.has("titulacion") && !a.get("titulacion").isJsonNull()
                ? a.get("titulacion").getAsString() : "");
        txtDireccion.setText(a.has("direccion") && !a.get("direccion").isJsonNull()
                ? a.get("direccion").getAsString() : "");
        txtUsername.setText(a.has("username") && !a.get("username").isJsonNull()
                ? a.get("username").getAsString() : "");
        txtPassword.setText("");

        cargarAsignacionesDeAsesor(idAsesorSeleccionado);
    }

    // Consulta en segundo plano las asignaciones ternarias asociadas a un asesor.
    private void cargarAsignacionesDeAsesor(Long idAsesor) {
        new SwingWorker<JsonArray, Void>() {
            @Override
            protected JsonArray doInBackground() throws Exception {
                String json = ApiClient.get("/asesores/" + idAsesor + "/asignaciones");
                return ApiClient.getGson().fromJson(json, JsonArray.class);
            }

            @Override
            protected void done() {
                try {
                    JsonArray array = get();
                    modelAsignaciones.setRowCount(0);
                    for (JsonElement el : array) {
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
                } catch (Exception ex) {
                    modelAsignaciones.setRowCount(0);
                }
            }
        }.execute();
    }

    // Limpia ambos formularios, la selección de asesores y la tabla de asignaciones.
    private void limpiarFormulario() {
        idAsesorSeleccionado = null;
        txtCodigoAsesor.setText("");
        txtNombre.setText("");
        txtTitulacion.setText("");
        txtDireccion.setText("");
        txtUsername.setText("");
        txtPassword.setText("");
        txtFechaInicio.setText("15-01-2026");
        tablaAsesores.clearSelection();
        modelAsignaciones.setRowCount(0);
    }

    // Valida el formulario y envía POST (alta) o PUT (actualización) para el asesor.
    private void guardarAsesor() {
        String codigo = txtCodigoAsesor.getText().trim();
        String nombre = txtNombre.getText().trim();
        String titulacion = txtTitulacion.getText().trim();
        String direccion = txtDireccion.getText().trim();
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();

        if (codigo.isEmpty() || nombre.isEmpty() || titulacion.isEmpty() || username.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Complete código de asesor, nombre, titulación y usuario.");
            return;
        }
        if (idAsesorSeleccionado == null && password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ingrese una contraseña para el nuevo asesor.");
            return;
        }

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("codigoAsesor", codigo);
        payload.put("nombre", nombre);
        payload.put("titulacion", titulacion);
        payload.put("direccion", direccion);
        payload.put("username", username);
        if (!password.isEmpty()) {
            payload.put("password", password);
        }

        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                if (idAsesorSeleccionado == null) {
                    ApiClient.post("/asesores", payload);
                } else {
                    ApiClient.put("/asesores/" + idAsesorSeleccionado, payload);
                }
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    limpiarFormulario();
                    cargarCatalogosYDatos();
                    JOptionPane.showMessageDialog(AsesoresPanel.this, "Asesor guardado correctamente.");
                } catch (Exception ex) {
                    Throwable causa = ex.getCause() != null ? ex.getCause() : ex;
                    JOptionPane.showMessageDialog(AsesoresPanel.this,
                            "Error al guardar asesor: " + causa.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    // Confirma y elimina el asesor seleccionado mediante DELETE /api/asesores/{id}.
    private void eliminarAsesor() {
        if (idAsesorSeleccionado == null) {
            JOptionPane.showMessageDialog(this, "Seleccione un asesor de la tabla.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "¿Está seguro de eliminar el asesor seleccionado?",
                "Confirmar Eliminación", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                ApiClient.delete("/asesores/" + idAsesorSeleccionado);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    limpiarFormulario();
                    cargarCatalogosYDatos();
                    JOptionPane.showMessageDialog(AsesoresPanel.this, "Asesor eliminado.");
                } catch (Exception ex) {
                    Throwable causa = ex.getCause() != null ? ex.getCause() : ex;
                    JOptionPane.showMessageDialog(AsesoresPanel.this,
                            "Error al eliminar: " + causa.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    // Registra una nueva asignación ternaria para el asesor seleccionado previa validación de fecha.
    private void asignarEmpresaArea() {
        if (idAsesorSeleccionado == null) {
            JOptionPane.showMessageDialog(this, "Primero seleccione un asesor en la tabla superior.");
            return;
        }
        ItemOpcion empresa = (ItemOpcion) cmbEmpresa.getSelectedItem();
        ItemOpcion area = (ItemOpcion) cmbArea.getSelectedItem();
        String fechaUi = txtFechaInicio.getText().trim();

        if (empresa == null || area == null || fechaUi.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Seleccione empresa, área de mercado y fecha de inicio.");
            return;
        }

        String fechaApi;
        try {
            fechaApi = uiFechaAApi(fechaUi);
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "La fecha de inicio debe tener formato DD-MM-AAAA (ej. 15-01-2026).");
            return;
        }

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("idAsesor", idAsesorSeleccionado);
        payload.put("idEmpresa", empresa.id);
        payload.put("idArea", area.id);
        payload.put("fechaInicio", fechaApi);

        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                ApiClient.post("/asesores/asignaciones", payload);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    cargarAsignacionesDeAsesor(idAsesorSeleccionado);
                    JOptionPane.showMessageDialog(AsesoresPanel.this, "Asignación registrada correctamente.");
                } catch (Exception ex) {
                    Throwable causa = ex.getCause() != null ? ex.getCause() : ex;
                    JOptionPane.showMessageDialog(AsesoresPanel.this,
                            "No se pudo asignar: " + causa.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    // Elimina la asignación seleccionada en la tabla inferior y refresca el listado del asesor.
    private void eliminarAsignacion() {
        int row = tablaAsignaciones.getSelectedRow();
        if (idAsesorSeleccionado == null || row == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione una asignación de la tabla inferior.");
            return;
        }
        long idAsignacion = Long.parseLong(modelAsignaciones.getValueAt(row, 0).toString());

        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                ApiClient.delete("/asesores/asignaciones/" + idAsignacion);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    cargarAsignacionesDeAsesor(idAsesorSeleccionado);
                    JOptionPane.showMessageDialog(AsesoresPanel.this, "Asignación eliminada.");
                } catch (Exception ex) {
                    Throwable causa = ex.getCause() != null ? ex.getCause() : ex;
                    JOptionPane.showMessageDialog(AsesoresPanel.this,
                            "Error al quitar asignación: " + causa.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }
}