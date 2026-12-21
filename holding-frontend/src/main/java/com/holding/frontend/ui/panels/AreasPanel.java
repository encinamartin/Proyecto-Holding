package com.holding.frontend.ui.panels;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.holding.frontend.client.ApiClient;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.SwingWorker;

// Panel CRUD en Swing para consultar, crear, editar y eliminar áreas de mercado.
public class AreasPanel extends JPanel {

    // Mantiene el modelo tabular, la grilla, los campos del formulario y el ID en edición.
    private final DefaultTableModel tableModel;
    private final JTable tabla;
    private final JTextField txtNombre;
    private final JTextField txtDescripcion;
    private Long idSeleccionado = null;

    // Construye el layout, los controles, los listeners de eventos y dispara la carga inicial.
    public AreasPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel formPanel = new JPanel(new GridLayout(1, 4, 10, 8));
        formPanel.setBorder(new TitledBorder("Datos del Área de Mercado"));

        formPanel.add(new JLabel("Nombre del Área:"));
        txtNombre = new JTextField();
        formPanel.add(txtNombre);

        formPanel.add(new JLabel("Descripción:"));
        txtDescripcion = new JTextField();
        formPanel.add(txtDescripcion);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        JButton btnGuardar = new JButton("Guardar / Actualizar");
        JButton btnEliminar = new JButton("Eliminar Seleccionada");
        JButton btnLimpiar = new JButton("Limpiar Formulario");
        JButton btnRefrescar = new JButton("Refrescar Lista");

        btnPanel.add(btnGuardar);
        btnPanel.add(btnEliminar);
        btnPanel.add(btnLimpiar);
        btnPanel.add(btnRefrescar);

        JPanel topContainer = new JPanel(new BorderLayout(5, 5));
        topContainer.add(formPanel, BorderLayout.CENTER);
        topContainer.add(btnPanel, BorderLayout.SOUTH);
        add(topContainer, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new String[]{"ID", "Nombre", "Descripción"}, 0) {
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
                int row = tabla.getSelectedRow();
                idSeleccionado = Long.valueOf(tableModel.getValueAt(row, 0).toString());
                txtNombre.setText(tableModel.getValueAt(row, 1).toString());
                txtDescripcion.setText(tableModel.getValueAt(row, 2).toString());
            }
        });

        btnGuardar.addActionListener(e -> guardarArea());
        btnEliminar.addActionListener(e -> eliminarArea());
        btnLimpiar.addActionListener(e -> limpiarFormulario());
        btnRefrescar.addActionListener(e -> cargarDatos());

        cargarDatos();
    }

    // Restablece los campos del formulario y quita la selección activa de la tabla.
    private void limpiarFormulario() {
        idSeleccionado = null;
        txtNombre.setText("");
        txtDescripcion.setText("");
        tabla.clearSelection();
    }

    // Carga de forma asíncrona el listado de áreas desde /api/areas y refresca la tabla.
    public void cargarDatos() {
        new SwingWorker<JsonArray, Void>() {
            @Override
            protected JsonArray doInBackground() throws Exception {
                String json = ApiClient.get("/areas");
                return ApiClient.getGson().fromJson(json, JsonArray.class);
            }

            @Override
            protected void done() {
                try {
                    JsonArray array = get();
                    tableModel.setRowCount(0);
                    for (JsonElement el : array) {
                        JsonObject obj = el.getAsJsonObject();
                        tableModel.addRow(new Object[]{
                                obj.get("idArea").getAsLong(),
                                obj.get("nombre").getAsString(),
                                obj.has("descripcion") && !obj.get("descripcion").isJsonNull() ? obj.get("descripcion").getAsString() : ""
                        });
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(AreasPanel.this,
                            "Error al cargar áreas: " + ex.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    // Valida el nombre y envía POST (alta) o PUT (edición) a /api/areas en segundo plano.
    private void guardarArea() {
        String nombre = txtNombre.getText().trim();
        String descripcion = txtDescripcion.getText().trim();
        if (nombre.isEmpty()) {
            JOptionPane.showMessageDialog(this, "El nombre del área es obligatorio.");
            return;
        }

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("nombre", nombre);
        payload.put("descripcion", descripcion);

        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                if (idSeleccionado == null) {
                    ApiClient.post("/areas", payload);
                } else {
                    ApiClient.put("/areas/" + idSeleccionado, payload);
                }
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    limpiarFormulario();
                    cargarDatos();
                    JOptionPane.showMessageDialog(AreasPanel.this, "Área guardada correctamente.");
                } catch (Exception ex) {
                    Throwable causa = ex.getCause() != null ? ex.getCause() : ex;
                    JOptionPane.showMessageDialog(AreasPanel.this,
                            "No se pudo guardar: " + causa.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    // Solicita confirmación y elimina el área seleccionada mediante DELETE /api/areas/{id}.
    private void eliminarArea() {
        if (idSeleccionado == null) {
            JOptionPane.showMessageDialog(this, "Seleccione un área de la tabla para eliminar.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "¿Está seguro de eliminar el área seleccionada?",
                "Confirmar Eliminación", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                ApiClient.delete("/areas/" + idSeleccionado);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    limpiarFormulario();
                    cargarDatos();
                    JOptionPane.showMessageDialog(AreasPanel.this, "Área eliminada.");
                } catch (Exception ex) {
                    Throwable causa = ex.getCause() != null ? ex.getCause() : ex;
                    JOptionPane.showMessageDialog(AreasPanel.this,
                            "Error al eliminar: " + causa.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }
}
