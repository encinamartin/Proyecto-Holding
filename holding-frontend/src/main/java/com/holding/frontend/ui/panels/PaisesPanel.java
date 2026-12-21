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
import javax.swing.SwingWorker;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;

// Panel CRUD en Swing para consultar, crear, editar y eliminar países.
public class PaisesPanel extends JPanel {

    // Mantiene el modelo tabular, la grilla, los campos del formulario y el ID en edición.
    private final DefaultTableModel tableModel;
    private final JTable tabla;
    private final JTextField txtNombre;
    private final JTextField txtCapital;
    private final JTextField txtPib;
    private final JTextField txtHabitantes;
    private Long idSeleccionado = null;

    // Construye el layout, controles, listeners de eventos y dispara la carga inicial.
    public PaisesPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel formPanel = new JPanel(new GridLayout(2, 4, 10, 8));
        formPanel.setBorder(new TitledBorder("Datos del País"));

        formPanel.add(new JLabel("Nombre:"));
        txtNombre = new JTextField();
        formPanel.add(txtNombre);

        formPanel.add(new JLabel("Capital:"));
        txtCapital = new JTextField();
        formPanel.add(txtCapital);

        formPanel.add(new JLabel("PIB (USD):"));
        txtPib = new JTextField();
        formPanel.add(txtPib);

        formPanel.add(new JLabel("Habitantes:"));
        txtHabitantes = new JTextField();
        formPanel.add(txtHabitantes);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        JButton btnGuardar = new JButton("Guardar / Actualizar");
        JButton btnEliminar = new JButton("Eliminar Seleccionado");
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

        tableModel = new DefaultTableModel(new String[]{"ID", "Nombre", "Capital", "PIB", "Habitantes"}, 0) {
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

        btnGuardar.addActionListener(e -> guardarPais());
        btnEliminar.addActionListener(e -> eliminarPais());
        btnLimpiar.addActionListener(e -> limpiarFormulario());
        btnRefrescar.addActionListener(e -> cargarDatos());

        cargarDatos();
    }

    // Vuelca los valores de la fila seleccionada al formulario para su edición.
    private void cargarFilaEnFormulario(int row) {
        idSeleccionado = Long.valueOf(tableModel.getValueAt(row, 0).toString());
        txtNombre.setText(tableModel.getValueAt(row, 1).toString());
        txtCapital.setText(tableModel.getValueAt(row, 2).toString());
        txtPib.setText(tableModel.getValueAt(row, 3).toString());
        txtHabitantes.setText(tableModel.getValueAt(row, 4).toString());
    }

    // Restablece los campos del formulario y quita la selección activa de la tabla.
    private void limpiarFormulario() {
        idSeleccionado = null;
        txtNombre.setText("");
        txtCapital.setText("");
        txtPib.setText("");
        txtHabitantes.setText("");
        tabla.clearSelection();
    }

    // Carga de forma asíncrona el listado de países desde /api/paises y refresca la tabla.
    public void cargarDatos() {
        new SwingWorker<JsonArray, Void>() {
            @Override
            protected JsonArray doInBackground() throws Exception {
                String json = ApiClient.get("/paises");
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
                                obj.get("idPais").getAsLong(),
                                obj.get("nombre").getAsString(),
                                obj.has("capital") && !obj.get("capital").isJsonNull() ? obj.get("capital").getAsString() : "",
                                obj.has("pib") && !obj.get("pib").isJsonNull() ? obj.get("pib").getAsDouble() : 0.0,
                                obj.has("numeroHabitantes") && !obj.get("numeroHabitantes").isJsonNull() ? obj.get("numeroHabitantes").getAsLong() : 0L
                        });
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(PaisesPanel.this,
                            "Error al cargar países: " + ex.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    // Valida campos y tipos numéricos, luego envía POST (alta) o PUT (edición) a /api/paises.
    private void guardarPais() {
        String nombre = txtNombre.getText().trim();
        String capital = txtCapital.getText().trim();
        if (nombre.isEmpty() || capital.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nombre y capital son obligatorios.");
            return;
        }

        double pib;
        long habitantes;
        try {
            pib = txtPib.getText().trim().isEmpty() ? 0.0 : Double.parseDouble(txtPib.getText().trim());
            habitantes = txtHabitantes.getText().trim().isEmpty() ? 0L : Long.parseLong(txtHabitantes.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "PIB y Habitantes deben ser valores numéricos válidos.");
            return;
        }

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("nombre", nombre);
        payload.put("capital", capital);
        payload.put("pib", pib);
        payload.put("numeroHabitantes", habitantes);

        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                if (idSeleccionado == null) {
                    ApiClient.post("/paises", payload);
                } else {
                    ApiClient.put("/paises/" + idSeleccionado, payload);
                }
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    limpiarFormulario();
                    cargarDatos();
                    JOptionPane.showMessageDialog(PaisesPanel.this, "País guardado correctamente.");
                } catch (Exception ex) {
                    Throwable causa = ex.getCause() != null ? ex.getCause() : ex;
                    JOptionPane.showMessageDialog(PaisesPanel.this,
                            "No se pudo guardar: " + causa.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    // Solicita confirmación y elimina el país seleccionado mediante DELETE /api/paises/{id}.
    private void eliminarPais() {
        if (idSeleccionado == null) {
            JOptionPane.showMessageDialog(this, "Seleccione un país de la tabla para eliminar.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "¿Está seguro de eliminar el país seleccionado?",
                "Confirmar Eliminación", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                ApiClient.delete("/paises/" + idSeleccionado);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    limpiarFormulario();
                    cargarDatos();
                    JOptionPane.showMessageDialog(PaisesPanel.this, "País eliminado.");
                } catch (Exception ex) {
                    Throwable causa = ex.getCause() != null ? ex.getCause() : ex;
                    JOptionPane.showMessageDialog(PaisesPanel.this,
                            "Error al eliminar: " + causa.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }
}