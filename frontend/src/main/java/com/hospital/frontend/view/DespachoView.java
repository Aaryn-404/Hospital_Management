package com.hospital.frontend.view;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.hospital.frontend.proxy.ServiceProxy;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class DespachoView extends JFrame {
    private ServiceProxy proxy;
    private JTabbedPane tabbedPane;
    private DefaultTableModel modelConfeccionadas, modelProceso, modelListas;
    private JTable tablaConfeccionadas, tablaProceso, tablaListas;

    public DespachoView(ServiceProxy proxy) {
        this.proxy = proxy;
        inicializarComponentes();
    }

    private void inicializarComponentes() {
        setTitle("Sistema de Despacho - Farmacia");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Recetas Confeccionadas", crearPanelConfeccionadas());
        tabbedPane.addTab("Recetas en Proceso", crearPanelProceso());
        tabbedPane.addTab("Recetas Listas", crearPanelListas());

        add(tabbedPane, BorderLayout.CENTER);

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnActualizar = new JButton("Actualizar");
        btnActualizar.addActionListener(e -> actualizarDatos());
        panelBotones.add(btnActualizar);

        add(panelBotones, BorderLayout.SOUTH);

        actualizarDatos();
    }

    private JPanel crearPanelConfeccionadas() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        modelConfeccionadas = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        modelConfeccionadas.addColumn("ID Receta");
        modelConfeccionadas.addColumn("Paciente");
        modelConfeccionadas.addColumn("Médico");
        modelConfeccionadas.addColumn("Fecha Retiro");
        modelConfeccionadas.addColumn("Total Items");

        tablaConfeccionadas = new JTable(modelConfeccionadas);
        JScrollPane scrollPane = new JScrollPane(tablaConfeccionadas);

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnPonerProceso = new JButton("Poner en Proceso");
        btnPonerProceso.addActionListener(e -> cambiarEstado("CONFECCIONADA", "PROCESO", tablaConfeccionadas, modelConfeccionadas));
        panelBotones.add(btnPonerProceso);

        JButton btnVerDetalles = new JButton("Ver Detalles");
        btnVerDetalles.addActionListener(e -> mostrarDetalles(tablaConfeccionadas, modelConfeccionadas));
        panelBotones.add(btnVerDetalles);

        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(panelBotones, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel crearPanelProceso() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        modelProceso = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        modelProceso.addColumn("ID Receta");
        modelProceso.addColumn("Paciente");
        modelProceso.addColumn("Médico");
        modelProceso.addColumn("Fecha Retiro");
        modelProceso.addColumn("Total Items");

        tablaProceso = new JTable(modelProceso);
        JScrollPane scrollPane = new JScrollPane(tablaProceso);

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnPonerLista = new JButton("Poner en Lista");
        btnPonerLista.addActionListener(e -> cambiarEstado("PROCESO", "LISTA", tablaProceso, modelProceso));
        panelBotones.add(btnPonerLista);

        JButton btnVerDetalles = new JButton("Ver Detalles");
        btnVerDetalles.addActionListener(e -> mostrarDetalles(tablaProceso, modelProceso));
        panelBotones.add(btnVerDetalles);

        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(panelBotones, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel crearPanelListas() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        modelListas = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        modelListas.addColumn("ID Receta");
        modelListas.addColumn("Paciente");
        modelListas.addColumn("Médico");
        modelListas.addColumn("Fecha Retiro");
        modelListas.addColumn("Total Items");

        tablaListas = new JTable(modelListas);
        JScrollPane scrollPane = new JScrollPane(tablaListas);

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnPonerEntregada = new JButton("Marcar como Entregada");
        btnPonerEntregada.addActionListener(e -> cambiarEstado("LISTA", "ENTREGADA", tablaListas, modelListas));
        panelBotones.add(btnPonerEntregada);

        JButton btnVerDetalles = new JButton("Ver Detalles");
        btnVerDetalles.addActionListener(e -> mostrarDetalles(tablaListas, modelListas));
        panelBotones.add(btnVerDetalles);

        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(panelBotones, BorderLayout.SOUTH);

        return panel;
    }

    private void actualizarDatos() {
        cargarRecetasPorEstado("CONFECCIONADA", modelConfeccionadas);
        cargarRecetasPorEstado("PROCESO", modelProceso);
        cargarRecetasPorEstado("LISTA", modelListas);
    }

    private void cargarRecetasPorEstado(String estado, DefaultTableModel modelo) {
        try {
            JsonObject response = proxy.obtenerRecetasPorEstado(estado);

            if (response.get("success").getAsBoolean()) {
                modelo.setRowCount(0);
                JsonArray recetas = response.getAsJsonArray("data");

                for (JsonElement element : recetas) {
                    JsonObject receta = element.getAsJsonObject();
                    JsonObject medico = receta.getAsJsonObject("medico");
                    JsonObject paciente = receta.getAsJsonObject("paciente");
                    JsonArray items = receta.getAsJsonArray("items");

                    modelo.addRow(new Object[]{
                            receta.get("id").getAsString(),
                            paciente.get("nombre").getAsString(),
                            medico.get("nombre").getAsString(),
                            receta.get("fechaRetiro").getAsString(),
                            items.size()
                    });
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error cargando recetas: " + e.getMessage());
        }
    }

    private void cambiarEstado(String estadoActual, String nuevoEstado, JTable tabla, DefaultTableModel modelo) {
        int fila = tabla.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione una receta");
            return;
        }

        String recetaId = (String) modelo.getValueAt(fila, 0);

        try {
            JsonObject response = proxy.cambiarEstadoReceta(recetaId, nuevoEstado);

            if (response.get("success").getAsBoolean()) {
                JOptionPane.showMessageDialog(this, "Estado actualizado exitosamente");
                actualizarDatos();
            } else {
                JOptionPane.showMessageDialog(this, "Error actualizando estado");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    private void mostrarDetalles(JTable tabla, DefaultTableModel modelo) {
        int fila = tabla.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione una receta");
            return;
        }

        String recetaId = (String) modelo.getValueAt(fila, 0);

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
