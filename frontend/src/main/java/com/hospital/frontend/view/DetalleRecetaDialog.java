package com.hospital.frontend.view;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class DetalleRecetaDialog extends JDialog {
    public DetalleRecetaDialog(Frame parent, JsonObject receta) {
        super(parent, "Detalles de Receta: " + receta.get("id").getAsString(), true);
        inicializarComponentes(receta);
    }

    private void inicializarComponentes(JsonObject receta) {
        setSize(800, 500);
        setLocationRelativeTo(getParent());
        setLayout(new BorderLayout(10, 10));

        JPanel panelInfo = new JPanel(new GridLayout(6, 2, 5, 5));
        panelInfo.setBorder(BorderFactory.createTitledBorder("Información General"));

        JsonObject medico = receta.getAsJsonObject("medico");
        JsonObject paciente = receta.getAsJsonObject("paciente");

        panelInfo.add(new JLabel("ID Receta:"));
        panelInfo.add(new JLabel(receta.get("id").getAsString()));

        panelInfo.add(new JLabel("Fecha Confección:"));
        panelInfo.add(new JLabel(receta.get("fechaConfeccion").getAsString()));

        panelInfo.add(new JLabel("Fecha Retiro:"));
        panelInfo.add(new JLabel(receta.get("fechaRetiro").getAsString()));

        panelInfo.add(new JLabel("Paciente:"));
        panelInfo.add(new JLabel(paciente.get("nombre").getAsString() +
                " (" + paciente.get("id").getAsString() + ")"));

        panelInfo.add(new JLabel("Médico:"));
        panelInfo.add(new JLabel(medico.get("nombre").getAsString()));

        panelInfo.add(new JLabel("Estado:"));
        panelInfo.add(new JLabel(receta.get("estado").getAsString()));

        DefaultTableModel modeloItems = new DefaultTableModel();
        modeloItems.addColumn("Medicamento");
        modeloItems.addColumn("Presentación");
        modeloItems.addColumn("Cantidad");
        modeloItems.addColumn("Duración (días)");
        modeloItems.addColumn("Indicaciones");

        JsonArray items = receta.getAsJsonArray("items");
        for (JsonElement element : items) {
            JsonObject item = element.getAsJsonObject();
            JsonObject medicamento = item.getAsJsonObject("medicamento");

            modeloItems.addRow(new Object[]{
                    medicamento.get("nombre").getAsString(),
                    medicamento.get("presentacion").getAsString(),
                    item.get("cantidad").getAsInt(),
                    item.get("duracionTratamiento").getAsInt(),
                    item.get("indicaciones").getAsString()
            });
        }

        JTable tablaItems = new JTable(modeloItems);
        tablaItems.setEnabled(false);
        JScrollPane scrollItems = new JScrollPane(tablaItems);
        scrollItems.setBorder(BorderFactory.createTitledBorder(
                "Medicamentos Prescritos (" + items.size() + " items)"));

        JButton btnCerrar = new JButton("Cerrar");
        btnCerrar.addActionListener(e -> dispose());
        JPanel panelBotones = new JPanel();
        panelBotones.add(btnCerrar);

        add(panelInfo, BorderLayout.NORTH);
        add(scrollItems, BorderLayout.CENTER);
        add(panelBotones, BorderLayout.SOUTH);
    }
}
