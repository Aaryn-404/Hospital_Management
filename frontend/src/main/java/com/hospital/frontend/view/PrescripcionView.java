package com.hospital.frontend.view;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.hospital.frontend.proxy.ServiceProxy;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;

public class PrescripcionView extends JFrame {
    private ServiceProxy proxy;
    private JsonObject medicoActual;
    private JsonObject pacienteSeleccionado;
    private JTextField txtBuscarPacientes, txtBuscarMedicamentos;
    private JTable tablaPacientes, tablaMedicamentos, tablaItems;
    private DefaultTableModel modelPacientes, modelMedicamentos, modelItems;
    private JTextField txtCantidad, txtIndicaciones, txtDuracion;
    private JButton btnAgregarMedicamento, btnEliminarMedicamento, btnGuardarReceta, btnCancelar;
    private JLabel lblPacienteSeleccionado, lblMedicoInfo;
    private JSpinner spinnerFechaRetiro;
    private JsonArray itemsReceta;

    public PrescripcionView(ServiceProxy proxy, JsonObject medico) {
        this.proxy = proxy;
        this.medicoActual = medico;
        this.itemsReceta = new JsonArray();
        inicializarComponentes();
    }

    private void inicializarComponentes() {
        setTitle("Sistema de Prescripción Médica");
        setSize(1200, 800);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JPanel panelSuperior = new JPanel(new BorderLayout());
        panelSuperior.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panelSuperior.setBackground(new Color(240, 240, 240));

        lblMedicoInfo = new JLabel("Médico: " + medicoActual.get("nombre").getAsString());
        lblMedicoInfo.setFont(new Font("Arial", Font.BOLD, 14));
        panelSuperior.add(lblMedicoInfo, BorderLayout.WEST);

        JLabel lblFechaActual = new JLabel("Fecha: " +
                LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        lblFechaActual.setFont(new Font("Arial", Font.PLAIN, 12));
        panelSuperior.add(lblFechaActual, BorderLayout.EAST);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("1. Seleccionar Paciente", crearPanelPaciente());
        tabbedPane.addTab("2. Agregar Medicamentos", crearPanelMedicamentos());
        tabbedPane.addTab("3. Resumen de Receta", crearPanelResumen());

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        panelBotones.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        btnCancelar = new JButton("Cancelar");
        btnCancelar.addActionListener(e -> cancelarReceta());
        btnCancelar.setBackground(new Color(220, 80, 80));
        btnCancelar.setForeground(Color.WHITE);

        btnGuardarReceta = new JButton("Guardar Receta");
        btnGuardarReceta.addActionListener(e -> guardarReceta());
        btnGuardarReceta.setBackground(new Color(60, 140, 60));
        btnGuardarReceta.setForeground(Color.WHITE);
        btnGuardarReceta.setEnabled(false);

        panelBotones.add(btnCancelar);
        panelBotones.add(btnGuardarReceta);

        add(panelSuperior, BorderLayout.NORTH);
        add(tabbedPane, BorderLayout.CENTER);
        add(panelBotones, BorderLayout.SOUTH);
    }

    private JPanel crearPanelPaciente() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel panelBusqueda = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        panelBusqueda.add(new JLabel("Buscar paciente:"));
        txtBuscarPacientes = new JTextField(25);
        panelBusqueda.add(txtBuscarPacientes);

        JButton btnBuscar = new JButton("Buscar");
        btnBuscar.addActionListener(e -> buscarPacientes());
        panelBusqueda.add(btnBuscar);

        JButton btnMostrarTodos = new JButton("Mostrar Todos");
        btnMostrarTodos.addActionListener(e -> {
            txtBuscarPacientes.setText("");
            cargarTodosLosPacientes();
        });
        panelBusqueda.add(btnMostrarTodos);

        modelPacientes = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        modelPacientes.addColumn("ID");
        modelPacientes.addColumn("Nombre");
        modelPacientes.addColumn("Fecha Nacimiento");
        modelPacientes.addColumn("Teléfono");

        tablaPacientes = new JTable(modelPacientes);
        tablaPacientes.getSelectionModel().addListSelectionListener(e -> seleccionarPaciente());
        JScrollPane scrollPacientes = new JScrollPane(tablaPacientes);

        JPanel panelFecha = new JPanel(new GridLayout(2, 2, 10, 10));
        panelFecha.setBorder(BorderFactory.createTitledBorder("Fecha de Retiro de la Receta"));

        lblPacienteSeleccionado = new JLabel("Paciente: No seleccionado");
        lblPacienteSeleccionado.setFont(new Font("Arial", Font.BOLD, 12));

        spinnerFechaRetiro = new JSpinner(new SpinnerDateModel());
        JSpinner.DateEditor editor = new JSpinner.DateEditor(spinnerFechaRetiro, "dd/MM/yyyy");
        spinnerFechaRetiro.setEditor(editor);

        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_MONTH, 3);
        spinnerFechaRetiro.setValue(cal.getTime());

        panelFecha.add(new JLabel("Paciente seleccionado:"));
        panelFecha.add(lblPacienteSeleccionado);
        panelFecha.add(new JLabel("Fecha de retiro:"));
        panelFecha.add(spinnerFechaRetiro);

        panel.add(panelBusqueda, BorderLayout.NORTH);
        panel.add(scrollPacientes, BorderLayout.CENTER);
        panel.add(panelFecha, BorderLayout.SOUTH);

        cargarTodosLosPacientes();

        return panel;
    }

    private JPanel crearPanelMedicamentos() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel panelBusqueda = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        panelBusqueda.add(new JLabel("Buscar medicamento:"));
        txtBuscarMedicamentos = new JTextField(25);
        panelBusqueda.add(txtBuscarMedicamentos);

        JButton btnBuscar = new JButton("Buscar");
        btnBuscar.addActionListener(e -> buscarMedicamentos());
        panelBusqueda.add(btnBuscar);

        JButton btnMostrarTodos = new JButton("Mostrar Todos");
        btnMostrarTodos.addActionListener(e -> {
            txtBuscarMedicamentos.setText("");
            cargarTodosLosMedicamentos();
        });
        panelBusqueda.add(btnMostrarTodos);

        modelMedicamentos = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        modelMedicamentos.addColumn("Código");
        modelMedicamentos.addColumn("Nombre");
        modelMedicamentos.addColumn("Presentación");

        tablaMedicamentos = new JTable(modelMedicamentos);
        JScrollPane scrollMedicamentos = new JScrollPane(tablaMedicamentos);

        JPanel panelDetalles = new JPanel(new GridLayout(4, 2, 10, 10));
        panelDetalles.setBorder(BorderFactory.createTitledBorder("Detalles del Medicamento"));

        panelDetalles.add(new JLabel("Cantidad:"));
        txtCantidad = new JTextField();
        panelDetalles.add(txtCantidad);

        panelDetalles.add(new JLabel("Duración (días):"));
        txtDuracion = new JTextField();
        panelDetalles.add(txtDuracion);

        panelDetalles.add(new JLabel("Indicaciones:"));
        txtIndicaciones = new JTextField();
        panelDetalles.add(txtIndicaciones);

        btnAgregarMedicamento = new JButton("Agregar a Receta");
        btnAgregarMedicamento.addActionListener(e -> agregarMedicamento());
        panelDetalles.add(btnAgregarMedicamento);

        panel.add(panelBusqueda, BorderLayout.NORTH);
        panel.add(scrollMedicamentos, BorderLayout.CENTER);
        panel.add(panelDetalles, BorderLayout.SOUTH);

        cargarTodosLosMedicamentos();

        return panel;
    }

    private JPanel crearPanelResumen() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        modelItems = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        modelItems.addColumn("Medicamento");
        modelItems.addColumn("Presentación");
        modelItems.addColumn("Cantidad");
        modelItems.addColumn("Duración (días)");
        modelItems.addColumn("Indicaciones");

        tablaItems = new JTable(modelItems);
        JScrollPane scrollItems = new JScrollPane(tablaItems);

        btnEliminarMedicamento = new JButton("Eliminar Medicamento Seleccionado");
        btnEliminarMedicamento.addActionListener(e -> eliminarMedicamento());
        btnEliminarMedicamento.setBackground(new Color(220, 80, 80));
        btnEliminarMedicamento.setForeground(Color.WHITE);

        JPanel panelBotones = new JPanel();
        panelBotones.add(btnEliminarMedicamento);

        panel.add(new JLabel("Medicamentos prescritos:", SwingConstants.CENTER), BorderLayout.NORTH);
        panel.add(scrollItems, BorderLayout.CENTER);
        panel.add(panelBotones, BorderLayout.SOUTH);

        return panel;
    }

    private void cargarTodosLosPacientes() {
        try {
            JsonObject response = proxy.buscarPacientes("");
            if (response.get("success").getAsBoolean()) {
                modelPacientes.setRowCount(0);
                JsonArray pacientes = response.getAsJsonArray("data");

                for (JsonElement element : pacientes) {
                    JsonObject paciente = element.getAsJsonObject();
                    modelPacientes.addRow(new Object[]{
                            paciente.get("id").getAsString(),
                            paciente.get("nombre").getAsString(),
                            paciente.get("fechaNacimiento").getAsString(),
                            paciente.get("telefono").getAsString()
                    });
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error cargando pacientes: " + e.getMessage());
        }
    }

    private void cargarTodosLosMedicamentos() {
        try {
            JsonObject response = proxy.buscarMedicamentos("");
            if (response.get("success").getAsBoolean()) {
                modelMedicamentos.setRowCount(0);
                JsonArray medicamentos = response.getAsJsonArray("data");

                for (JsonElement element : medicamentos) {
                    JsonObject medicamento = element.getAsJsonObject();
                    modelMedicamentos.addRow(new Object[]{
                            medicamento.get("codigo").getAsString(),
                            medicamento.get("nombre").getAsString(),
                            medicamento.get("presentacion").getAsString()
                    });
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error cargando medicamentos: " + e.getMessage());
        }
    }

    private void buscarPacientes() {
        try {
            String criterio = txtBuscarPacientes.getText().trim();
            JsonObject response = proxy.buscarPacientes(criterio);

            if (response.get("success").getAsBoolean()) {
                modelPacientes.setRowCount(0);
                JsonArray pacientes = response.getAsJsonArray("data");

                for (JsonElement element : pacientes) {
                    JsonObject paciente = element.getAsJsonObject();
                    modelPacientes.addRow(new Object[]{
                            paciente.get("id").getAsString(),
                            paciente.get("nombre").getAsString(),
                            paciente.get("fechaNacimiento").getAsString(),
                            paciente.get("telefono").getAsString()
                    });
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error buscando pacientes: " + e.getMessage());
        }
    }

    private void buscarMedicamentos() {
        try {
            String criterio = txtBuscarMedicamentos.getText().trim();
            JsonObject response = proxy.buscarMedicamentos(criterio);

            if (response.get("success").getAsBoolean()) {
                modelMedicamentos.setRowCount(0);
                JsonArray medicamentos = response.getAsJsonArray("data");

                for (JsonElement element : medicamentos) {
                    JsonObject medicamento = element.getAsJsonObject();
                    modelMedicamentos.addRow(new Object[]{
                            medicamento.get("codigo").getAsString(),
                            medicamento.get("nombre").getAsString(),
                            medicamento.get("presentacion").getAsString()
                    });
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error buscando medicamentos: " + e.getMessage());
        }
    }

    private void seleccionarPaciente() {
        int fila = tablaPacientes.getSelectedRow();
        if (fila != -1) {
            pacienteSeleccionado = new JsonObject();
            pacienteSeleccionado.addProperty("id", (String) modelPacientes.getValueAt(fila, 0));
            pacienteSeleccionado.addProperty("nombre", (String) modelPacientes.getValueAt(fila, 1));
            pacienteSeleccionado.addProperty("fechaNacimiento", (String) modelPacientes.getValueAt(fila, 2));
            pacienteSeleccionado.addProperty("telefono", (String) modelPacientes.getValueAt(fila, 3));

            lblPacienteSeleccionado.setText("Paciente: " +
                    pacienteSeleccionado.get("nombre").getAsString() +
                    " (" + pacienteSeleccionado.get("id").getAsString() + ")");
        }
    }

    private void agregarMedicamento() {
        try {
            if (pacienteSeleccionado == null) {
                JOptionPane.showMessageDialog(this, "Debe seleccionar un paciente primero");
                return;
            }

            int fila = tablaMedicamentos.getSelectedRow();
            if (fila == -1) {
                JOptionPane.showMessageDialog(this, "Seleccione un medicamento de la lista");
                return;
            }

            String cantidad = txtCantidad.getText().trim();
            String duracion = txtDuracion.getText().trim();
            String indicaciones = txtIndicaciones.getText().trim();

            if (cantidad.isEmpty() || duracion.isEmpty() || indicaciones.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Complete todos los campos");
                return;
            }

            int cantidadNum = Integer.parseInt(cantidad);
            int duracionNum = Integer.parseInt(duracion);

            if (cantidadNum <= 0 || duracionNum <= 0) {
                JOptionPane.showMessageDialog(this, "La cantidad y duración deben ser mayores a 0");
                return;
            }

            JsonObject item = new JsonObject();
            item.addProperty("medicamentoCodigo", (String) modelMedicamentos.getValueAt(fila, 0));
            item.addProperty("medicamentoNombre", (String) modelMedicamentos.getValueAt(fila, 1));
            item.addProperty("presentacion", (String) modelMedicamentos.getValueAt(fila, 2));
            item.addProperty("cantidad", cantidadNum);
            item.addProperty("duracionTratamiento", duracionNum);
            item.addProperty("indicaciones", indicaciones);

            itemsReceta.add(item);
            actualizarListaItems();

            txtCantidad.setText("");
            txtDuracion.setText("");
            txtIndicaciones.setText("");
            btnGuardarReceta.setEnabled(true);

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Cantidad y duración deben ser números válidos");
        }
    }

    private void eliminarMedicamento() {
        int fila = tablaItems.getSelectedRow();
        if (fila != -1) {
            itemsReceta.remove(fila);
            actualizarListaItems();

            if (itemsReceta.size() == 0) {
                btnGuardarReceta.setEnabled(false);
            }
        } else {
            JOptionPane.showMessageDialog(this, "Seleccione un medicamento para eliminar");
        }
    }

    private void actualizarListaItems() {
        modelItems.setRowCount(0);

        for (JsonElement element : itemsReceta) {
            JsonObject item = element.getAsJsonObject();
            modelItems.addRow(new Object[]{
                    item.get("medicamentoNombre").getAsString(),
                    item.get("presentacion").getAsString(),
                    item.get("cantidad").getAsInt(),
                    item.get("duracionTratamiento").getAsInt(),
                    item.get("indicaciones").getAsString()
            });
        }
    }

    private void guardarReceta() {
        try {
            if (pacienteSeleccionado == null) {
                JOptionPane.showMessageDialog(this, "Debe seleccionar un paciente");
                return;
            }

            if (itemsReceta.size() == 0) {
                JOptionPane.showMessageDialog(this, "Debe agregar al menos un medicamento");
                return;
            }

            java.util.Date fechaRetiroDate = (java.util.Date) spinnerFechaRetiro.getValue();
            Calendar cal = Calendar.getInstance();
            cal.setTime(fechaRetiroDate);
            String fechaRetiro = String.format("%04d-%02d-%02d",
                    cal.get(Calendar.YEAR),
                    cal.get(Calendar.MONTH) + 1,
                    cal.get(Calendar.DAY_OF_MONTH));

            JsonObject receta = new JsonObject();
            receta.addProperty("medicoId", medicoActual.get("id").getAsString());
            receta.addProperty("pacienteId", pacienteSeleccionado.get("id").getAsString());
            receta.addProperty("fechaRetiro", fechaRetiro);
            receta.add("items", itemsReceta);

            JsonObject response = proxy.crearReceta(receta);

            if (response.get("success").getAsBoolean()) {
                String recetaId = response.get("recetaId").getAsString();
                JOptionPane.showMessageDialog(this,
                        "Receta guardada exitosamente.\nID: " + recetaId);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Error guardando receta");
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    private void cancelarReceta() {
        int confirmacion = JOptionPane.showConfirmDialog(this,
                "¿Está seguro de cancelar la receta? Se perderán todos los datos.",
                "Confirmar cancelación",
                JOptionPane.YES_NO_OPTION);

        if (confirmacion == JOptionPane.YES_OPTION) {
            dispose();
        }
    }

    public void mostrar() {
        setVisible(true);
    }
}
