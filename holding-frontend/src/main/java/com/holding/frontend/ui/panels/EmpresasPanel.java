package com.holding.frontend.ui.panels;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.holding.frontend.client.ApiClient;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Panel CRUD para la gestión de Empresas del Holding (/api/empresas).
 */
public class EmpresasPanel extends JPanel {

    private static final DateTimeFormatter FMT_UI = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    private static final DateTimeFormatter FMT_API = DateTimeFormatter.ISO_LOCAL_DATE;

    // Clase auxiliar interna para mostrar nombres en ComboBox y JList conservando el ID
    private static class ItemCatalogo {
        final Long id;
        final String nombre;

        ItemCatalogo(Long id, String nombre) {
            this.id = id;
            this.nombre = nombre;
        }

        @Override
        public String toString() {
            return nombre + " (ID: " + id + ")";
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof ItemCatalogo that)) return false;
            return Objects.equals(id, that.id);
        }

        @Override
        public int hashCode() {
            return Objects.hash(id);
        }
    }

    private final DefaultTableModel tableModel;
    private final JTable tabla;

    private final JTextField txtNombre;
    private final JTextField txtFechaEntrada;
    private final JTextField txtFacturacionAnual;
    private final JTextField txtNumVendedores;
    private final JTextField txtCiudadSede;
    private final JComboBox<ItemCatalogo> cmbPaisSede;

    private final DefaultListModel<ItemCatalogo> modelPaisesOperacion;
    private final JList<ItemCatalogo> listPaisesOperacion;

    private final DefaultListModel<ItemCatalogo> modelAreasMercado;
    private final JList<ItemCatalogo> listAreasMercado;

    private Long idSeleccionado = null;
    private final List<JsonObject> cacheEmpresas = new ArrayList<>();

    public EmpresasPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(12, 12, 12, 12));

        // Panel superior: Datos básicos + Relaciones múltiples
        JPanel topContainer = new JPanel(new BorderLayout(8, 8));

        JPanel formBasico = new JPanel(new GridLayout(3, 4, 10, 8));
        formBasico.setBorder(new TitledBorder("Datos Generales de la Empresa"));

        formBasico.add(new JLabel("Nombre Empresa:"));
        txtNombre = new JTextField();
        formBasico.add(txtNombre);

        formBasico.add(new JLabel("Fecha Entrada (DD-MM-AAAA):"));
        txtFechaEntrada = new JTextField("15-01-2026");
        formBasico.add(txtFechaEntrada);

        formBasico.add(new JLabel("Facturación Anual (USD):"));
        txtFacturacionAnual = new JTextField();
        formBasico.add(txtFacturacionAnual);

        formBasico.add(new JLabel("N° Vendedores:"));
        txtNumVendedores = new JTextField("0");
        formBasico.add(txtNumVendedores);

        formBasico.add(new JLabel("Ciudad Sede:"));
        txtCiudadSede = new JTextField();
        formBasico.add(txtCiudadSede);

        formBasico.add(new JLabel("País Sede:"));
        cmbPaisSede = new JComboBox<>();
        formBasico.add(cmbPaisSede);

        // Panel de listas múltiples (Países donde opera y Áreas que abarca)
        JPanel listasPanel = new JPanel(new GridLayout(1, 2, 10, 5));

        modelPaisesOperacion = new DefaultListModel<>();
        listPaisesOperacion = new JList<>(modelPaisesOperacion);
        listPaisesOperacion.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        listPaisesOperacion.setVisibleRowCount(4);
        JScrollPane scrollPaises = new JScrollPane(listPaisesOperacion);
        scrollPaises.setBorder(new TitledBorder("Países donde Opera (Ctrl + Clic para varios)"));

        modelAreasMercado = new DefaultListModel<>();
        listAreasMercado = new JList<>(modelAreasMercado);
        listAreasMercado.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        listAreasMercado.setVisibleRowCount(4);
        JScrollPane scrollAreas = new JScrollPane(listAreasMercado);
        scrollAreas.setBorder(new TitledBorder("Áreas de Mercado (Ctrl + Clic para varias)"));

        listasPanel.add(scrollPaises);
        listasPanel.add(scrollAreas);

        // Barra de botones
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        JButton btnGuardar = new JButton("Guardar / Actualizar");
        JButton btnEliminar = new JButton("Eliminar Seleccionada");
        JButton btnLimpiar = new JButton("Limpiar Formulario");
        JButton btnRefrescar = new JButton("Refrescar Todo");

        btnPanel.add(btnGuardar);
        btnPanel.add(btnEliminar);
        btnPanel.add(btnLimpiar);
        btnPanel.add(btnRefrescar);

        topContainer.add(formBasico, BorderLayout.NORTH);
        topContainer.add(listasPanel, BorderLayout.CENTER);
        topContainer.add(btnPanel, BorderLayout.SOUTH);

        add(topContainer, BorderLayout.NORTH);

        // Tabla central
        tableModel = new DefaultTableModel(
                new String[]{"ID", "Nombre", "Ingreso", "Facturación", "Vendedores", "Sede", "Países Operación", "Áreas"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabla = new JTable(tableModel);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(tabla), BorderLayout.CENTER);

        // Eventos
        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tabla.getSelectedRow() != -1) {
                cargarFilaEnFormulario(tabla.getSelectedRow());
            }
        });

        btnGuardar.addActionListener(e -> guardarEmpresa());
        btnEliminar.addActionListener(e -> eliminarEmpresa());
        btnLimpiar.addActionListener(e -> limpiarFormulario());
        btnRefrescar.addActionListener(e -> cargarCatalogosYDatos());

        cargarCatalogosYDatos();
    }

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

    public void cargarCatalogosYDatos() {
        new SwingWorker<Void, Void>() {
            private JsonArray paisesJson;
            private JsonArray areasJson;
            private JsonArray empresasJson;

            @Override
            protected Void doInBackground() throws Exception {
                paisesJson = ApiClient.getGson().fromJson(ApiClient.get("/paises"), JsonArray.class);
                areasJson = ApiClient.getGson().fromJson(ApiClient.get("/areas"), JsonArray.class);
                empresasJson = ApiClient.getGson().fromJson(ApiClient.get("/empresas"), JsonArray.class);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    // Poblar catálogos de países
                    cmbPaisSede.removeAllItems();
                    modelPaisesOperacion.clear();
                    for (JsonElement el : paisesJson) {
                        JsonObject p = el.getAsJsonObject();
                        ItemCatalogo item = new ItemCatalogo(
                                p.get("idPais").getAsLong(),
                                p.get("nombre").getAsString()
                        );
                        cmbPaisSede.addItem(item);
                        modelPaisesOperacion.addElement(item);
                    }

                    // Poblar catálogo de áreas
                    modelAreasMercado.clear();
                    for (JsonElement el : areasJson) {
                        JsonObject a = el.getAsJsonObject();
                        modelAreasMercado.addElement(new ItemCatalogo(
                                a.get("idArea").getAsLong(),
                                a.get("nombre").getAsString()
                        ));
                    }

                    // Poblar tabla de empresas
                    cacheEmpresas.clear();
                    tableModel.setRowCount(0);
                    for (JsonElement el : empresasJson) {
                        JsonObject emp = el.getAsJsonObject();
                        cacheEmpresas.add(emp);

                        String sedeTexto = emp.has("ciudadSede") && !emp.get("ciudadSede").isJsonNull()
                                ? emp.get("ciudadSede").getAsString() : "";
                        if (emp.has("paisSede") && emp.get("paisSede").isJsonObject()) {
                            sedeTexto += " (" + emp.getAsJsonObject("paisSede").get("nombre").getAsString() + ")";
                        }

                        String paisesOpTexto = extraerNombresLista(emp, "paisesOperacion");
                        String areasTexto = extraerNombresLista(emp, "areasMercado");

                        String fechaIngresoUi = emp.has("fechaEntradaHolding") && !emp.get("fechaEntradaHolding").isJsonNull()
                                ? apiFechaAUI(emp.get("fechaEntradaHolding").getAsString()) : "";

                        tableModel.addRow(new Object[]{
                                emp.get("idEmpresa").getAsLong(),
                                emp.get("nombre").getAsString(),
                                fechaIngresoUi,
                                emp.has("facturacionAnual") && !emp.get("facturacionAnual").isJsonNull()
                                        ? emp.get("facturacionAnual").getAsDouble() : 0.0,
                                emp.has("numeroVendedores") && !emp.get("numeroVendedores").isJsonNull()
                                        ? emp.get("numeroVendedores").getAsInt() : 0,
                                sedeTexto,
                                paisesOpTexto,
                                areasTexto
                        });
                    }
                } catch (Exception ex) {
                    Throwable causa = ex.getCause() != null ? ex.getCause() : ex;
                    JOptionPane.showMessageDialog(EmpresasPanel.this,
                            "Error al cargar empresas y catálogos: " + causa.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private String extraerNombresLista(JsonObject obj, String campo) {
        if (!obj.has(campo) || !obj.get(campo).isJsonArray()) return "";
        List<String> nombres = new ArrayList<>();
        for (JsonElement el : obj.getAsJsonArray(campo)) {
            if (el.isJsonObject() && el.getAsJsonObject().has("nombre")) {
                nombres.add(el.getAsJsonObject().get("nombre").getAsString());
            }
        }
        return String.join(", ", nombres);
    }

    private void cargarFilaEnFormulario(int row) {
        if (row < 0 || row >= cacheEmpresas.size()) return;
        JsonObject emp = cacheEmpresas.get(row);

        idSeleccionado = emp.get("idEmpresa").getAsLong();
        txtNombre.setText(emp.get("nombre").getAsString());
        txtFechaEntrada.setText(emp.has("fechaEntradaHolding") && !emp.get("fechaEntradaHolding").isJsonNull()
                ? apiFechaAUI(emp.get("fechaEntradaHolding").getAsString()) : "");
        txtFacturacionAnual.setText(emp.has("facturacionAnual") && !emp.get("facturacionAnual").isJsonNull()
                ? String.valueOf(emp.get("facturacionAnual").getAsDouble()) : "0");
        txtNumVendedores.setText(emp.has("numeroVendedores") && !emp.get("numeroVendedores").isJsonNull()
                ? String.valueOf(emp.get("numeroVendedores").getAsInt()) : "0");
        txtCiudadSede.setText(emp.has("ciudadSede") && !emp.get("ciudadSede").isJsonNull()
                ? emp.get("ciudadSede").getAsString() : "");

        // Seleccionar País Sede en ComboBox
        if (emp.has("paisSede") && emp.get("paisSede").isJsonObject()) {
            long idPaisSede = emp.getAsJsonObject("paisSede").get("idPais").getAsLong();
            for (int i = 0; i < cmbPaisSede.getItemCount(); i++) {
                if (cmbPaisSede.getItemAt(i).id == idPaisSede) {
                    cmbPaisSede.setSelectedIndex(i);
                    break;
                }
            }
        }

        // Seleccionar Países de Operación en JList
        seleccionarItemsEnLista(emp, "paisesOperacion", "idPais", modelPaisesOperacion, listPaisesOperacion);

        // Seleccionar Áreas de Mercado en JList
        seleccionarItemsEnLista(emp, "areasMercado", "idArea", modelAreasMercado, listAreasMercado);
    }

    private void seleccionarItemsEnLista(JsonObject emp, String campoArray, String campoId,
                                         DefaultListModel<ItemCatalogo> model, JList<ItemCatalogo> list) {
        list.clearSelection();
        if (!emp.has(campoArray) || !emp.get(campoArray).isJsonArray()) return;

        Set<Long> ids = new HashSet<>();
        for (JsonElement el : emp.getAsJsonArray(campoArray)) {
            if (el.isJsonObject() && el.getAsJsonObject().has(campoId)) {
                ids.add(el.getAsJsonObject().get(campoId).getAsLong());
            }
        }

        List<Integer> indices = new ArrayList<>();
        for (int i = 0; i < model.size(); i++) {
            if (ids.contains(model.get(i).id)) {
                indices.add(i);
            }
        }
        int[] idxArray = indices.stream().mapToInt(Integer::intValue).toArray();
        list.setSelectedIndices(idxArray);
    }

    private void limpiarFormulario() {
        idSeleccionado = null;
        txtNombre.setText("");
        txtFechaEntrada.setText("15-01-2026");
        txtFacturacionAnual.setText("");
        txtNumVendedores.setText("0");
        txtCiudadSede.setText("");
        if (cmbPaisSede.getItemCount() > 0) cmbPaisSede.setSelectedIndex(0);
        listPaisesOperacion.clearSelection();
        listAreasMercado.clearSelection();
        tabla.clearSelection();
    }

    private void guardarEmpresa() {
        String nombre = txtNombre.getText().trim();
        String fechaUi = txtFechaEntrada.getText().trim();
        String ciudadSede = txtCiudadSede.getText().trim();
        ItemCatalogo paisSede = (ItemCatalogo) cmbPaisSede.getSelectedItem();

        if (nombre.isEmpty() || fechaUi.isEmpty() || ciudadSede.isEmpty() || paisSede == null) {
            JOptionPane.showMessageDialog(this, "Complete nombre, fecha de entrada, ciudad sede y país sede.");
            return;
        }

        String fechaApi;
        try {
            fechaApi = uiFechaAApi(fechaUi);
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "La fecha debe tener formato DD-MM-AAAA (ej. 15-01-2026).");
            return;
        }

        double facturacion;
        int numVendedores;
        try {
            facturacion = txtFacturacionAnual.getText().trim().isEmpty() ? 0.0 : Double.parseDouble(txtFacturacionAnual.getText().trim());
            numVendedores = txtNumVendedores.getText().trim().isEmpty() ? 0 : Integer.parseInt(txtNumVendedores.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Facturación y N° Vendedores deben ser numéricos.");
            return;
        }

        List<Long> idsPaisesOperacion = listPaisesOperacion.getSelectedValuesList().stream()
                .map(item -> item.id)
                .collect(Collectors.toList());

        List<Long> idsAreasMercado = listAreasMercado.getSelectedValuesList().stream()
                .map(item -> item.id)
                .collect(Collectors.toList());

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("nombre", nombre);
        payload.put("fechaEntradaHolding", fechaApi);
        payload.put("facturacionAnual", facturacion);
        payload.put("numeroVendedores", numVendedores);
        payload.put("ciudadSede", ciudadSede);
        payload.put("idPaisSede", paisSede.id);
        payload.put("paisSede", Map.of("idPais", paisSede.id));
        payload.put("idsPaisesOperacion", idsPaisesOperacion);
        payload.put("paisesOperacion", idsPaisesOperacion.stream().map(id -> Map.of("idPais", id)).toList());
        payload.put("idsAreasMercado", idsAreasMercado);
        payload.put("areasMercado", idsAreasMercado.stream().map(id -> Map.of("idArea", id)).toList());

        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                if (idSeleccionado == null) {
                    ApiClient.post("/empresas", payload);
                } else {
                    ApiClient.put("/empresas/" + idSeleccionado, payload);
                }
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    limpiarFormulario();
                    cargarCatalogosYDatos();
                    JOptionPane.showMessageDialog(EmpresasPanel.this, "Empresa guardada correctamente.");
                } catch (Exception ex) {
                    Throwable causa = ex.getCause() != null ? ex.getCause() : ex;
                    JOptionPane.showMessageDialog(EmpresasPanel.this,
                            "No se pudo guardar la empresa: " + causa.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private void eliminarEmpresa() {
        if (idSeleccionado == null) {
            JOptionPane.showMessageDialog(this, "Seleccione una empresa de la tabla para eliminar.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "¿Está seguro de eliminar la empresa seleccionada?",
                "Confirmar Eliminación", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                ApiClient.delete("/empresas/" + idSeleccionado);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    limpiarFormulario();
                    cargarCatalogosYDatos();
                    JOptionPane.showMessageDialog(EmpresasPanel.this, "Empresa eliminada.");
                } catch (Exception ex) {
                    Throwable causa = ex.getCause() != null ? ex.getCause() : ex;
                    JOptionPane.showMessageDialog(EmpresasPanel.this,
                            "Error al eliminar: " + causa.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }
}