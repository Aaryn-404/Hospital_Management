package com.hospital.frontend.view;

import com.google.gson.JsonObject;
import com.hospital.frontend.proxy.ServiceProxy;
import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class FormularioDialog extends JDialog {
    private ServiceProxy proxy;
    private String entidad;
    private String entidadPlural;
    private JsonObject datosExistentes;
    private boolean guardado = false;

    private JTextField txtId, txtNombre, txtClave, txtEspecialidad;
    private JTextField txtFechaNacimiento, txtTelefono, txtPresentacion;

    public FormularioDialog(Window parent, String entidad, String entidadPlural,
                            ServiceProxy proxy, JsonObject datosExistentes) {
        super(parent, (datosExistentes == null ? "Nuevo " : "Editar ") + entidad,
                ModalityType.APPLICATION_MODAL);
        this.proxy = proxy;
        this.entidad = entidad;
        this.entidadPlural = entidadPlural;
        this.datosExistentes = datosExistentes;

        inicializarComponentes();
        if (datosExistentes != null) {
            cargarDatos();
        }
    }

    private void inicializarComponentes() {
        setSize(400, 300);
        setLocationRelativeTo(getOwner());
        setLayout(new BorderLayout(10, 10));

        JPanel panelCampos = new JPanel();
        panelCampos.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        switch (entidadPlural) {
            case "medicos":
                crearFormularioMedico(panelCampos);
                break;
            case "farmaceuticos":
                crearFormularioFarmaceutico(panelCampos);
                break;
            case "pacientes":
                crearFormularioPaciente(panelCampos);
                break;
            case "medicamentos":
                crearFormularioMedicamento(panelCampos);
                break;
        }

        add(panelCampos, BorderLayout.CENTER);

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnGuardar = new JButton("Guardar");
        JButton btnCancelar = new JButton("Cancelar");

        btnGuardar.addActionListener(e -> guardar());
        btnCancelar.addActionListener(e -> dispose());

        panelBotones.add(btnGuardar);
        panelBotones.add(btnCancelar);

        add(panelBotones, BorderLayout.SOUTH);
    }

    private void crearFormularioMedico(JPanel panel) {
        panel.setLayout(new GridLayout(4, 2, 5, 5));

        panel.add(new JLabel("ID:"));
        txtId = new JTextField();
        panel.add(txtId);

        panel.add(new JLabel("Nombre:"));
        txtNombre = new JTextField();
        panel.add(txtNombre);

        panel.add(new JLabel("Especialidad:"));
        txtEspecialidad = new JTextField();
        panel.add(txtEspecialidad);

        panel.add(new JLabel("Clave:"));
        txtClave = new JTextField();
        panel.add(txtClave);
    }

    private void crearFormularioFarmaceutico(JPanel panel) {
        panel.setLayout(new GridLayout(3, 2, 5, 5));

        panel.add(new JLabel("ID:"));
        txtId = new JTextField();
        panel.add(txtId);

        panel.add(new JLabel("Nombre:"));
        txtNombre = new JTextField();
        panel.add(txtNombre);

        panel.add(new JLabel("Clave:"));
        txtClave = new JTextField();
        panel.add(txtClave);
    }

    private void crearFormularioPaciente(JPanel panel) {
        panel.setLayout(new GridLayout(4, 2, 5, 5));

        panel.add(new JLabel("ID:"));
        txtId = new JTextField();
        panel.add(txtId);

        panel.add(new JLabel("Nombre:"));
        txtNombre = new JTextField();
        panel.add(txtNombre);

        panel.add(new JLabel("Fecha Nacimiento (YYYY-MM-DD):"));
        txtFechaNacimiento = new JTextField();
        panel.add(txtFechaNacimiento);

        panel.add(new JLabel("Teléfono:"));
        txtTelefono = new JTextField();
        panel.add(txtTelefono);
    }

    private void crearFormularioMedicamento(JPanel panel) {
        panel.setLayout(new GridLayout(3, 2, 5, 5));

        panel.add(new JLabel("Código:"));
        txtId = new JTextField();
        panel.add(txtId);

        panel.add(new JLabel("Nombre:"));
        txtNombre = new JTextField();
        panel.add(txtNombre);

        panel.add(new JLabel("Presentación:"));
        txtPresentacion = new JTextField();
        panel.add(txtPresentacion);
    }

    private void cargarDatos() {
        if (datosExistentes != null) {
            switch (entidadPlural) {
                case "medicos":
                    txtId.setText(datosExistentes.get("id").getAsString());
                    txtNombre.setText(datosExistentes.get("nombre").getAsString());
                    txtEspecialidad.setText(datosExistentes.get("especialidad").getAsString());
                    txtClave.setText(datosExistentes.get("clave").getAsString());
                    txtId.setEditable(false);
                    break;
                case "farmaceuticos":
                    txtId.setText(datosExistentes.get("id").getAsString());
                    txtNombre.setText(datosExistentes.get("nombre").getAsString());
                    txtClave.setText(datosExistentes.get("clave").getAsString());
                    txtId.setEditable(false);
                    break;
                case "pacientes":
                    txtId.setText(datosExistentes.get("id").getAsString());
                    txtNombre.setText(datosExistentes.get("nombre").getAsString());
                    txtFechaNacimiento.setText(datosExistentes.get("fechaNacimiento").getAsString());
                    txtTelefono.setText(datosExistentes.get("telefono").getAsString());
                    txtId.setEditable(false);
                    break;
                case "medicamentos":
                    txtId.setText(datosExistentes.get("codigo").getAsString());
                    txtNombre.setText(datosExistentes.get("nombre").getAsString());
                    txtPresentacion.setText(datosExistentes.get("presentacion").getAsString());
                    txtId.setEditable(false);
                    break;
            }
        }
    }

    private void guardar() {
        try {
            if (!validarCampos()) {
                return;
            }

            JsonObject datos = construirDatos();
            JsonObject response = null;

            if (datosExistentes == null) {
                switch (entidadPlural) {
                    case "medicos":
                        response = proxy.crearMedico(datos);
                        break;
                    case "farmaceuticos":
                        response = proxy.crearFarmaceutico(datos);
                        break;
                    case "pacientes":
                        response = proxy.crearPaciente(datos);
                        break;
                    case "medicamentos":
                        response = proxy.crearMedicamento(datos);
                        break;
                }
            } else {
                switch (entidadPlural) {
                    case "medicos":
                        response = proxy.actualizarMedico(datos);
                        break;
                    case "farmaceuticos":
                        response = proxy.actualizarFarmaceutico(datos);
                        break;
                    case "pacientes":
                        response = proxy.actualizarPaciente(datos);
                        break;
                    case "medicamentos":
                        response = proxy.actualizarMedicamento(datos);
                        break;
                }
            }

            if (response != null && response.get("success").getAsBoolean()) {
                guardado = true;
                JOptionPane.showMessageDialog(this, "Guardado exitosamente");
                dispose();
            } else {
                String mensaje = response != null && response.has("message") ?
                        response.get("message").getAsString() : "Error guardando";
                JOptionPane.showMessageDialog(this, mensaje);
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    private boolean validarCampos() {
        if (txtId.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "El ID/Código es obligatorio");
            return false;
        }
        if (txtNombre.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "El nombre es obligatorio");
            return false;
        }

        switch (entidadPlural) {
            case "medicos":
                if (txtEspecialidad.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "La especialidad es obligatoria");
                    return false;
                }
                if (txtClave.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "La clave es obligatoria");
                    return false;
                }
                break;
            case "farmaceuticos":
                if (txtClave.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "La clave es obligatoria");
                    return false;
                }
                break;
            case "pacientes":
                if (txtFechaNacimiento.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "La fecha de nacimiento es obligatoria");
                    return false;
                }
                try {
                    LocalDate.parse(txtFechaNacimiento.getText().trim());
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(this, "Formato de fecha inválido. Use YYYY-MM-DD");
                    return false;
                }
                if (txtTelefono.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "El teléfono es obligatorio");
                    return false;
                }
                break;
            case "medicamentos":
                if (txtPresentacion.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "La presentación es obligatoria");
                    return false;
                }
                break;
        }

        return true;
    }

    private JsonObject construirDatos() {
        JsonObject datos = new JsonObject();

        switch (entidadPlural) {
            case "medicos":
                datos.addProperty("id", txtId.getText().trim());
                datos.addProperty("nombre", txtNombre.getText().trim());
                datos.addProperty("especialidad", txtEspecialidad.getText().trim());
                datos.addProperty("clave", txtClave.getText().trim());
                break;
            case "farmaceuticos":
                datos.addProperty("id", txtId.getText().trim());
                datos.addProperty("nombre", txtNombre.getText().trim());
                datos.addProperty("clave", txtClave.getText().trim());
                break;
            case "pacientes":
                datos.addProperty("id", txtId.getText().trim());
                datos.addProperty("nombre", txtNombre.getText().trim());
                datos.addProperty("fechaNacimiento", txtFechaNacimiento.getText().trim());
                datos.addProperty("telefono", txtTelefono.getText().trim());
                break;
            case "medicamentos":
                datos.addProperty("codigo", txtId.getText().trim());
                datos.addProperty("nombre", txtNombre.getText().trim());
                datos.addProperty("presentacion", txtPresentacion.getText().trim());
                break;
        }

        return datos;
    }

    public boolean isGuardado() {
        return guardado;
    }
}
