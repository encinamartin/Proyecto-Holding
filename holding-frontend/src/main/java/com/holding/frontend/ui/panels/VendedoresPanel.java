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
import java.util.Objects;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingWorker;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;

// Panel CRUD en Swing para administrar vendedores, su empresa y su red de captación.
public class VendedoresPanel extends JPanel {

    // Define los formatos de fecha para UI/API y el ítem tipado de los combos.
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
            return id == null ? etiqueta : etiqueta + " (ID: " + id + ")";
        }
    }

    // Mantiene la tabla, los campos del formulario, los combos jerárquicos y la caché.
    private final DefaultTableModel tableModel;
    private final JTable tabla;

    private final JTextField txtCodigoVendedor;
    private final JTextField txtNombre;
    private final JTextField txtDireccion;
    private final JTextField txtUsername;
    private final JPasswordField txtPassword;
    private final JTextField txtFechaCaptacion;
    private final JComboBox<ItemOpcion> cmbEmpresa;
    private final JComboBox<ItemOpcion> cmbCaptador;

    private Long idSeleccionado = null;
    private final List<JsonObject> cacheVendedores = new ArrayList<>();

    // Construye el formulario, la barra de botones, la tabla y dispara la carga inicial.
    public VendedoresPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel formPanel = new JPanel(new GridLayout(4, 4, 10, 8));
        formPanel.setBorder(new TitledBorder("Datos del Vendedor y Jerarquía Comercial"));

        formPanel.add(new JLabel("Código Vendedor:"));
        txtCodigoVendedor = new JTextField();
        formPanel.add(txtCodigoVendedor);

        formPanel.add(new JLabel("Nombre Completo:"));
        txtNombre = new JTextField();
        formPanel.add(txtNombre);

        formPanel.add(new JLabel("Dirección:"));
        txtDireccion = new JTextField();
        formPanel.add(txtDireccion);

        formPanel.add(new JLabel("Usuario (Login):"));
        txtUsername = new JTextField();
        formPanel.add(txtUsername);

        formPanel.add(new JLabel("Contraseña:"));
        txtPassword = new JPasswordField();
        formPanel.add(txtPassword);

        formPanel.add(new JLabel("Empresa Asignada:"));
        cmbEmpresa = new JComboBox<>();
        formPanel.add(cmbEmpresa);

        formPanel.add(new JLabel("Vendedor Captador:"));
        cmbCaptador = new JComboBox<>();
        formPanel.add(cmbCaptador);

        formPanel.add(new JLabel("Fecha Captación (DD-MM-AAAA):"));
        txtFechaCaptacion = new JTextField("15-01-2026");
        formPanel.add(txtFechaCaptacion);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        JButton btnGuardar = new JButton("Guardar / Actualizar");
        JButton btnEliminar = new JButton("Eliminar Seleccionado");
        JButton btnLimpiar = new JButton("Limpiar Formulario");
        JButton btnRefrescar = new JButton("Refrescar Todo");

        btnPanel.add(btnGuardar);
        btnPanel.add(btnEliminar);
        btnPanel.add(btnLimpiar);
        btnPanel.add(btnRefrescar);

        JPanel topContainer = new JPanel(new BorderLayout(5, 5));
        topContainer.add(formPanel, BorderLayout.CENTER);
        topContainer.add(btnPanel, BorderLayout.SOUTH);
        add(topContainer, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(
                new String[]{"ID", "Código", "Nombre", "Usuario", "Dirección", "Empresa", "Captado Por", "Fecha Captación"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabla = new JTable(tableModel);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(tabla), BorderLayout.CENTER);

        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tabla.getSelectedRow() != -1) {
                cargarFilaEnFormulario(tabla.getSelectedRow());
            }
        });

        btnGuardar.addActionListener(e -> guardarVendedor());
        btnEliminar.addActionListener(e -> eliminarVendedor());
        btnLimpiar.addActionListener(e -> limpiarFormulario());
        btnRefrescar.addActionListener(e -> cargarCatalogosYDatos());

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

    // Carga en segundo plano empresas y vendedores para poblar combos, caché y tabla.
    public void cargarCatalogosYDatos() {
        new SwingWorker<Void, Void>() {
            private JsonArray empresasJson;
            private JsonArray vendedoresJson;

            @Override
            protected Void doInBackground() throws Exception {
                empresasJson = ApiClient.getGson().fromJson(ApiClient.get("/empresas"), JsonArray.class);
                vendedoresJson = ApiClient.getGson().fromJson(ApiClient.get("/vendedores"), JsonArray.class);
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

                    cmbCaptador.removeAllItems();
                    cmbCaptador.addItem(new ItemOpcion(null, "-- Ninguno (Vendedor Raíz) --"));

                    cacheVendedores.clear();
                    tableModel.setRowCount(0);

                    for (JsonElement el : vendedoresJson) {
                        JsonObject v = el.getAsJsonObject();
                        cacheVendedores.add(v);

                        long idVendedor = v.has("idVendedor") ? v.get("idVendedor").getAsLong()
                                : v.get("idUsuario").getAsLong();
                        String codigo = v.has("codigoVendedor") && !v.get("codigoVendedor").isJsonNull()
                                ? v.get("codigoVendedor").getAsString() : "";
                        String nombre = v.get("nombre").getAsString();
                        String username = v.has("username") && !v.get("username").isJsonNull()
                                ? v.get("username").getAsString() : "";
                        String direccion = v.has("direccion") && !v.get("direccion").isJsonNull()
                                ? v.get("direccion").getAsString() : "";

                        cmbCaptador.addItem(new ItemOpcion(idVendedor, codigo.isEmpty() ? nombre : codigo + " - " + nombre));

                        String empresaNombre = "";
                        if (v.has("empresa") && v.get("empresa").isJsonObject()) {
                            empresaNombre = v.getAsJsonObject("empresa").get("nombre").getAsString();
                        }

                        String captadorNombre = "Ninguno";
                        JsonObject capObj = v.has("reclutador") && v.get("reclutador").isJsonObject()
                                ? v.getAsJsonObject("reclutador")
                                : (v.has("vendedorCaptador") && v.get("vendedorCaptador").isJsonObject()
                                ? v.getAsJsonObject("vendedorCaptador") : null);
                        if (capObj != null) {
                            captadorNombre = capObj.get("nombre").getAsString();
                        }

                        String fechaCap = v.has("fechaCaptacion") && !v.get("fechaCaptacion").isJsonNull()
                                ? apiFechaAUI(v.get("fechaCaptacion").getAsString()) : "";

                        tableModel.addRow(new Object[]{
                                idVendedor, codigo, nombre, username, direccion, empresaNombre, captadorNombre, fechaCap
                        });
                    }
                } catch (Exception ex) {
                    Throwable causa = ex.getCause() != null ? ex.getCause() : ex;
                    JOptionPane.showMessageDialog(VendedoresPanel.this,
                            "Error al cargar vendedores: " + causa.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    // Rellena el formulario y sincroniza empresa y captador con la fila seleccionada.
    private void cargarFilaEnFormulario(int row) {
        if (row < 0 || row >= cacheVendedores.size()) return;
        JsonObject v = cacheVendedores.get(row);

        idSeleccionado = v.has("idVendedor") ? v.get("idVendedor").getAsLong()
                : v.get("idUsuario").getAsLong();
        txtCodigoVendedor.setText(v.has("codigoVendedor") && !v.get("codigoVendedor").isJsonNull()
                ? v.get("codigoVendedor").getAsString() : "");
        txtNombre.setText(v.get("nombre").getAsString());
        txtDireccion.setText(v.has("direccion") && !v.get("direccion").isJsonNull()
                ? v.get("direccion").getAsString() : "");
        txtUsername.setText(v.has("username") && !v.get("username").isJsonNull()
                ? v.get("username").getAsString() : "");
        txtPassword.setText("");
        txtFechaCaptacion.setText(v.has("fechaCaptacion") && !v.get("fechaCaptacion").isJsonNull()
                ? apiFechaAUI(v.get("fechaCaptacion").getAsString()) : "");

        if (v.has("empresa") && v.get("empresa").isJsonObject()) {
            long idEmp = v.getAsJsonObject("empresa").get("idEmpresa").getAsLong();
            for (int i = 0; i < cmbEmpresa.getItemCount(); i++) {
                if (Objects.equals(cmbEmpresa.getItemAt(i).id, idEmp)) {
                    cmbEmpresa.setSelectedIndex(i);
                    break;
                }
            }
        }

        JsonObject cap = v.has("reclutador") && v.get("reclutador").isJsonObject()
                ? v.getAsJsonObject("reclutador")
                : (v.has("vendedorCaptador") && v.get("vendedorCaptador").isJsonObject()
                ? v.getAsJsonObject("vendedorCaptador") : null);

        if (cap != null) {
            long idCap = cap.has("idVendedor") ? cap.get("idVendedor").getAsLong()
                    : cap.get("idUsuario").getAsLong();
            for (int i = 0; i < cmbCaptador.getItemCount(); i++) {
                if (Objects.equals(cmbCaptador.getItemAt(i).id, idCap)) {
                    cmbCaptador.setSelectedIndex(i);
                    break;
                }
            }
        } else {
            cmbCaptador.setSelectedIndex(0);
        }
    }

    // Restablece los campos del formulario, selecciones de combos y fila activa.
    private void limpiarFormulario() {
        idSeleccionado = null;
        txtCodigoVendedor.setText("");
        txtNombre.setText("");
        txtDireccion.setText("");
        txtUsername.setText("");
        txtPassword.setText("");
        txtFechaCaptacion.setText("15-01-2026");
        if (cmbEmpresa.getItemCount() > 0) cmbEmpresa.setSelectedIndex(0);
        if (cmbCaptador.getItemCount() > 0) cmbCaptador.setSelectedIndex(0);
        tabla.clearSelection();
    }

    // Valida campos, jerarquía y fecha, luego envía POST (alta) o PUT (edición) a /api/vendedores.
    private void guardarVendedor() {
        String codigo = txtCodigoVendedor.getText().trim();
        String nombre = txtNombre.getText().trim();
        String direccion = txtDireccion.getText().trim();
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();
        String fechaCapUi = txtFechaCaptacion.getText().trim();
        ItemOpcion empresa = (ItemOpcion) cmbEmpresa.getSelectedItem();
        ItemOpcion captador = (ItemOpcion) cmbCaptador.getSelectedItem();

        if (codigo.isEmpty() || nombre.isEmpty() || username.isEmpty() || empresa == null) {
            JOptionPane.showMessageDialog(this, "Complete código de vendedor, nombre, usuario y empresa.");
            return;
        }
        if (idSeleccionado == null && password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ingrese una contraseña para el nuevo vendedor.");
            return;
        }
        if (idSeleccionado != null && captador != null && Objects.equals(idSeleccionado, captador.id)) {
            JOptionPane.showMessageDialog(this, "Un vendedor no puede captarse a sí mismo.");
            return;
        }

        String fechaCapApi = null;
        if (captador != null && captador.id != null) {
            if (fechaCapUi.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Ingrese la fecha de captación (DD-MM-AAAA).");
                return;
            }
            try {
                fechaCapApi = uiFechaAApi(fechaCapUi);
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(this, "La fecha de captación debe tener formato DD-MM-AAAA (ej. 15-01-2026).");
                return;
            }
        }

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("codigoVendedor", codigo);
        payload.put("nombre", nombre);
        payload.put("direccion", direccion);
        payload.put("username", username);
        if (!password.isEmpty()) {
            payload.put("password", password);
        }
        payload.put("idEmpresa", empresa.id);

        if (captador != null && captador.id != null) {
            payload.put("idReclutador", captador.id);
            payload.put("fechaCaptacion", fechaCapApi);
        } else {
            payload.put("idReclutador", null);
            payload.put("fechaCaptacion", null);
        }

        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                if (idSeleccionado == null) {
                    ApiClient.post("/vendedores", payload);
                } else {
                    ApiClient.put("/vendedores/" + idSeleccionado, payload);
                }
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    limpiarFormulario();
                    cargarCatalogosYDatos();
                    JOptionPane.showMessageDialog(VendedoresPanel.this, "Vendedor guardado correctamente.");
                } catch (Exception ex) {
                    Throwable causa = ex.getCause() != null ? ex.getCause() : ex;
                    JOptionPane.showMessageDialog(VendedoresPanel.this,
                            "Error al guardar vendedor: " + causa.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    // Solicita confirmación y elimina el vendedor seleccionado mediante DELETE /api/vendedores/{id}.
    private void eliminarVendedor() {
        if (idSeleccionado == null) {
            JOptionPane.showMessageDialog(this, "Seleccione un vendedor de la tabla para eliminar.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "¿Está seguro de eliminar el vendedor seleccionado?",
                "Confirmar Eliminación", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                ApiClient.delete("/vendedores/" + idSeleccionado);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    limpiarFormulario();
                    cargarCatalogosYDatos();
                    JOptionPane.showMessageDialog(VendedoresPanel.this, "Vendedor eliminado.");
                } catch (Exception ex) {
                    Throwable causa = ex.getCause() != null ? ex.getCause() : ex;
                    JOptionPane.showMessageDialog(VendedoresPanel.this,
                            "Error al eliminar: " + causa.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }
}