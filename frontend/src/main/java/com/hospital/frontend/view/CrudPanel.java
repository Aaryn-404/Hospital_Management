package com.hospital.frontend.view;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.hospital.frontend.proxy.ServiceProxy;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.IOException;

public class CrudPanel extends JPanel {
    private String entidad;
    private String entidadPlural;
    private ServiceProxy proxy;
    private JTable tabla;
    private DefaultTableModel modeloTabla;
    private JTextField txtBuscar;

    public CrudPanel(String entidad, String entidadPlural, ServiceProxy proxy) {
        this.entidad = entidad;
        this.entidadPlural = entidadPlural;
        this.proxy = proxy;
        inicializarComponentes();
        cargarDatos();
    }

    private void inicializarComponentes() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel panelSuperior = new JPanel(new BorderLayout());

        JLabel titulo = new JLabel("Gestión de " + entidad, SwingConstants.LEFT);
        titulo.setFont(new Font("Arial", Font.BOLD, 16));
        panelSuperior.add(titulo, BorderLayout.WEST);

        JPanel panelBusqueda = new JPanel(new FlowLayout(FlowLayout.LEFT));
        txtBuscar = new JTextField(15);
        JButton btnBuscar = new JButton("Buscar");
        btnBuscar.addActionListener(e -> buscar());
        panelBusqueda.add(new JLabel("Buscar:"));
        panelBusqueda.add(txtBuscar);
        panelBusqueda.add(btnBuscar);
        panelSuperior.add(panelBusqueda, BorderLayout.CENTER);

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnNuevo = new JButton("Nuevo");
        JButton btnEditar = new JButton("Editar");
        JButton btnEliminar = new JButton("Eliminar");
        JButton btnRefrescar = new JButton("Refrescar");

        btnNuevo.addActionListener(e -> nuevo());
        btnEditar.addActionListener(e -> editar());
        btnEliminar.addActionListener(e -> eliminar());
        btnRefrescar.addActionListener(e -> cargarDatos());

        panelBotones.add(btnNuevo);
        panelBotones.add(btnEditar);
        panelBotones.add(btnEliminar);
        panelBotones.add(btnRefrescar);
        panelSuperior.add(panelBotones, BorderLayout.EAST);

        add(panelSuperior, BorderLayout.NORTH);

        configurarTabla();
        JScrollPane scrollPane = new JScrollPane(tabla);
        add(scrollPane, BorderLayout.CENTER);
    }

    private void configurarTabla() {
        modeloTabla = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        switch (entidadPlural) {
            case "medicos":
                modeloTabla.addColumn("ID");
                modeloTabla.addColumn("Nombre");
                modeloTabla.addColumn("Especialidad");
                modeloTabla.addColumn("Clave");
                break;
            case "farmaceuticos":
                modeloTabla.addColumn("ID");
                modeloTabla.addColumn("Nombre");
                modeloTabla.addColumn("Clave");
                break;
            case "pacientes":
                modeloTabla.addColumn("ID");
                modeloTabla.addColumn("Nombre");
                modeloTabla.addColumn("Fecha Nacimiento");
                modeloTabla.addColumn("Teléfono");
                break;
            case "medicamentos":
                modeloTabla.addColumn("Código");
                modeloTabla.addColumn("Nombre");
                modeloTabla.addColumn("Presentación");
                break;
        }

        tabla = new JTable(modeloTabla);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    }

    private void cargarDatos() {
        try {
        JsonObject response = null;

        switch (entidadPlural) {
            case "medicos":
                response = proxy.buscarMedicos("");
                break;
            case "farmaceuticos":
                response = proxy.buscarFarmaceuticos("");
                break;
            case "pacientes":
                response = proxy.buscarPacientes("");
                break;
            case "medicamentos":
                response = proxy.buscarMedicamentos("");
                break;
        }

        if (response != null && response.get("success").getAsBoolean()) {
            mostrarDatos(response.getAsJsonArray("data"));
        }
    } catch (IOException e) {
        JOptionPane.showMessageDialog(this, "Error cargando datos: " + e.getMessage());
    }
}

private void mostrarDatos(JsonArray datos) {
    modeloTabla.setRowCount(0);

    for (JsonElement element : datos) {
        JsonObject obj = element.getAsJsonObject();

        switch (entidadPlural) {
            case "medicos":
                modeloTabla.addRow(new Object[]{
                        obj.get("id").getAsString(),
                        obj.get("nombre").getAsString(),
                        obj.get("especialidad").getAsString(),
                        obj.get("clave").getAsString()
                });
                break;
            case "farmaceuticos":
                modeloTabla.addRow(new Object[]{
                        obj.get("id").getAsString(),
                        obj.get("nombre").getAsString(),
                        obj.get("clave").getAsString()
                });
                break;
            case "pacientes":
                modeloTabla.addRow(new Object[]{
                        obj.get("id").getAsString(),
                        obj.get("nombre").getAsString(),
                        obj.get("fechaNacimiento").getAsString(),
                        obj.get("telefono").getAsString()
                });
                break;
            case "medicamentos":
                modeloTabla.addRow(new Object[]{
                        obj.get("codigo").getAsString(),
                        obj.get("nombre").getAsString(),
                        obj.get("presentacion").getAsString()
                });
                break;
        }
    }
}

private void buscar() {
    try {
        String criterio = txtBuscar.getText().trim();
        JsonObject response = null;

        switch (entidadPlural) {
            case "medicos":
                response = proxy.buscarMedicos(criterio);
                break;
            case "farmaceuticos":
                response = proxy.buscarFarmaceuticos(criterio);
                break;
            case "pacientes":
                response = proxy.buscarPacientes(criterio);
                break;
            case "medicamentos":
                response = proxy.buscarMedicamentos(criterio);
                break;
        }

        if (response != null && response.get("success").getAsBoolean()) {
            mostrarDatos(response.getAsJsonArray("data"));
        }
    } catch (IOException e) {
        JOptionPane.showMessageDialog(this, "Error buscando: " + e.getMessage());
    }
}

private void nuevo() {
    FormularioDialog dialog = new FormularioDialog(
            SwingUtilities.getWindowAncestor(this),
            entidad,
            entidadPlural,
            proxy,
            null
    );
    dialog.setVisible(true);
    if (dialog.isGuardado()) {
        cargarDatos();
    }
}

private void editar() {
    int fila = tabla.getSelectedRow();
    if (fila == -1) {
        JOptionPane.showMessageDialog(this, "Seleccione un registro para editar");
        return;
    }

    JsonObject datos = obtenerDatosFilaSeleccionada();
    FormularioDialog dialog = new FormularioDialog(
            SwingUtilities.getWindowAncestor(this),
            entidad,
            entidadPlural,
            proxy,
            datos
    );
    dialog.setVisible(true);
    if (dialog.isGuardado()) {
        cargarDatos();
    }
}

private void eliminar() {
    int fila = tabla.getSelectedRow();
    if (fila == -1) {
        JOptionPane.showMessageDialog(this, "Seleccione un registro para eliminar");
        return;
    }

    int confirmacion = JOptionPane.showConfirmDialog(this,
            "¿Está seguro de eliminar este registro?",
            "Confirmar",
            JOptionPane.YES_NO_OPTION);

    if (confirmacion == JOptionPane.YES_OPTION) {
        try {
            String id = (String) modeloTabla.getValueAt(fila, 0);
            JsonObject response = null;

            switch (entidadPlural) {
                case "medicos":
                    response = proxy.eliminarMedico(id);
                    break;
                case "farmaceuticos":
                    response = proxy.eliminarFarmaceutico(id);
                    break;
                case "pacientes":
                    response = proxy.eliminarPaciente(id);
                    break;
                case "medicamentos":
                    response = proxy.eliminarMedicamento(id);
                    break;
            }

            if (response != null && response.get("success").getAsBoolean()) {
                JOptionPane.showMessageDialog(this, "Registro eliminado exitosamente");
                cargarDatos();
            } else {
                JOptionPane.showMessageDialog(this, "Error eliminando registro");
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }
}

private JsonObject obtenerDatosFilaSeleccionada() {
    int fila = tabla.getSelectedRow();
    JsonObject datos = new JsonObject();

    switch (entidadPlural) {
        case "medicos":
            datos.addProperty("id", (String) modeloTabla.getValueAt(fila, 0));
            datos.addProperty("nombre", (String) modeloTabla.getValueAt(fila, 1));
            datos.addProperty("especialidad", (String) modeloTabla.getValueAt(fila, 2));
            datos.addProperty("clave", (String) modeloTabla.getValueAt(fila, 3));
            break;
        case "farmaceuticos":
            datos.addProperty("id", (String) modeloTabla.getValueAt(fila, 0));
            datos.addProperty("nombre", (String) modeloTabla.getValueAt(fila, 1));
            datos.addProperty("clave", (String) modeloTabla.getValueAt(fila, 2));
            break;
        case "pacientes":
            datos.addProperty("id", (String) modeloTabla.getValueAt(fila, 0));
            datos.addProperty("nombre", (String) modeloTabla.getValueAt(fila, 1));
            datos.addProperty("fechaNacimiento", (String) modeloTabla.getValueAt(fila, 2));
            datos.addProperty("telefono", (String) modeloTabla.getValueAt(fila, 3));
            break;
        case "medicamentos":
            datos.addProperty("codigo", (String) modeloTabla.getValueAt(fila, 0));
            datos.addProperty("nombre", (String) modeloTabla.getValueAt(fila, 1));
            datos.addProperty("presentacion", (String) modeloTabla.getValueAt(fila, 2));
            break;
    }

    return datos;
}
}