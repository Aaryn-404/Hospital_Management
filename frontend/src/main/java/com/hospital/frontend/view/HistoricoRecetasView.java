package com.hospital.frontend.view;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.hospital.frontend.proxy.ServiceProxy;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class HistoricoRecetasView extends JFrame {
    private ServiceProxy proxy;
    private JTable tablaRecetas;
    private JTextField txtBuscar;
    private JComboBox<String> cmbEstado;
    private DefaultTableModel modeloTabla;

    public HistoricoRecetasView(ServiceProxy proxy) {
        this.proxy = proxy;
        inicializarComponentes();
    }

    private void inicializarComponentes() {
        setTitle("Histórico de Recetas - Sistema Hospital");
        setSize(1000, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panelBusqueda = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelBusqueda.add(new JLabel("Buscar:"));
        txtBuscar = new JTextField(20);
        panelBusqueda.add(txtBuscar);

        JButton btnBuscar = new JButton("Buscar");
        btnBuscar.addActionListener(e -> buscarRecetas());
        panelBusqueda.add(btnBuscar);

        panelBusqueda.add(new JLabel("Filtrar por estado:"));
        cmbEstado = new JComboBox<>(new String[]{"TODAS", "CONFECCIONADA", "PROCESO", "LISTA", "ENTREGADA"});
        cmbEstado.addActionListener(e -> filtrarPorEstado());
        panelBusqueda.add(cmbEstado);

        JButton btnRefrescar = new JButton("Refrescar");
        btnRefrescar.addActionListener(e -> cargarTodasRecetas());
        panelBusqueda.add(btnRefrescar);

        modeloTabla = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        modeloTabla.addColumn("ID");
        modeloTabla.addColumn("Fecha Confección");
        modeloTabla.addColumn("Fecha Retiro");
        modeloTabla.addColumn("Paciente");
        modeloTabla.addColumn("Médico");
        modeloTabla.addColumn("Estado");
        modeloTabla.addColumn("Total Items");

        tablaRecetas = new JTable(modeloTabla);
        tablaRecetas.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                mostrarDetallesReceta();
            }
        });

        JScrollPane scrollPane = new JScrollPane(tablaRecetas);

        setLayout(new BorderLayout());
        add(panelBusqueda, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        cargarTodasRecetas();
    }

    private void cargarTodasRecetas() {
        try {
            JsonObject response = proxy.buscarRecetas("");
            if (response.get("success").getAsBoolean()) {
                mostrarRecetas(response.getAsJsonArray("data"));
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error cargando recetas: " + e.getMessage());
        }
    }

    private void buscarRecetas() {
        try {
            String criterio = txtBuscar.getText().trim();
            JsonObject response = proxy.buscarRecetas(criterio);

            if (response.get("success").getAsBoolean()) {
                mostrarRecetas(response.getAsJsonArray("data"));
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error buscando recetas: " + e.getMessage());
        }
    }

    private void filtrarPorEstado() {
        try {
            String estado = (String) cmbEstado.getSelectedItem();

            if ("TODAS".equals(estado)) {
                cargarTodasRecetas();
            } else {
                JsonObject response = proxy.obtenerRecetasPorEstado(estado);
                if (response.get("success").getAsBoolean()) {
                    mostrarRecetas(response.getAsJsonArray("data"));
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error filtrando recetas: " + e.getMessage());
        }
    }

    private void mostrarRecetas(JsonArray recetas) {
        modeloTabla.setRowCount(0);

        for (JsonElement element : recetas) {
            JsonObject receta = element.getAsJsonObject();
            JsonObject medico = receta.getAsJsonObject("medico");
            JsonObject paciente = receta.getAsJsonObject("paciente");
            JsonArray items = receta.getAsJsonArray("items");

            modeloTabla.addRow(new Object[]{
                    receta.get("id").getAsString(),
                    receta.get("fechaConfeccion").getAsString(),
                    receta.get("fechaRetiro").getAsString(),
                    paciente.get("nombre").getAsString(),
                    medico.get("nombre").getAsString(),
                    receta.get("estado").getAsString(),
                    items.size()
            });
        }
    }

    private void mostrarDetallesReceta() {
        int fila = tablaRecetas.getSelectedRow();
        if (fila == -1) {
            return;
        }

        String recetaId = (String) modeloTabla.getValueAt(fila, 0);

        try {
            JsonObject response = proxy.buscarRecetas(recetaId);

            if (response.get("success").getAsBoolean()) {
                JsonArray recetas = response.getAsJsonArray("data");
                if (recetas.size() > 0) {
                    JsonObject receta = recetas.get(0).getAsJsonObject();
                    DetalleRecetaDialog dialog = new DetalleRecetaDialog(this, receta);
                    dialog.setVisible(true);
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    public void mostrar() {
        setVisible(true);
    }
}
