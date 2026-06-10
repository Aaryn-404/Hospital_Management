package com.hospital.frontend.view;

import com.hospital.frontend.controller.LoginController;
import javax.swing.*;
import java.awt.*;

public class CambioClaveView extends JFrame {
    private LoginController controller;
    private JTextField txtId;
    private JPasswordField txtClaveActual, txtClaveNueva, txtConfirmarClave;
    private JButton btnCambiar, btnCancelar;

    public CambioClaveView(LoginController controller) {
        this.controller = controller;
        inicializarComponentes();
    }

    private void inicializarComponentes() {
        setTitle("Cambio de Clave");
        setSize(400, 250);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel(new GridLayout(5, 2, 5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        panel.add(new JLabel("ID de Usuario:"));
        txtId = new JTextField();
        panel.add(txtId);

        panel.add(new JLabel("Clave Actual:"));
        txtClaveActual = new JPasswordField();
        panel.add(txtClaveActual);

        panel.add(new JLabel("Clave Nueva:"));
        txtClaveNueva = new JPasswordField();
        panel.add(txtClaveNueva);

        panel.add(new JLabel("Confirmar Clave:"));
        txtConfirmarClave = new JPasswordField();
        panel.add(txtConfirmarClave);

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        btnCambiar = new JButton("Cambiar Clave");
        btnCancelar = new JButton("Cancelar");

        btnCambiar.addActionListener(e -> cambiarClave());
        btnCancelar.addActionListener(e -> dispose());

        panelBotones.add(btnCambiar);
        panelBotones.add(btnCancelar);

        add(panel, BorderLayout.CENTER);
        add(panelBotones, BorderLayout.SOUTH);
    }

    private void cambiarClave() {
        String id = txtId.getText().trim();
        String claveActual = new String(txtClaveActual.getPassword()).trim();
        String claveNueva = new String(txtClaveNueva.getPassword()).trim();
        String confirmarClave = new String(txtConfirmarClave.getPassword()).trim();

        if (id.isEmpty() || claveActual.isEmpty() || claveNueva.isEmpty() || confirmarClave.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Todos los campos son obligatorios");
            return;
        }

        if (claveNueva.equals(claveActual)) {
            JOptionPane.showMessageDialog(this, "La clave nueva no puede ser igual a la actual");
            return;
        }

        if (!claveNueva.equals(confirmarClave)) {
            JOptionPane.showMessageDialog(this, "Las claves nuevas no coinciden");
            return;
        }

        if (claveNueva.length() < 4) {
            JOptionPane.showMessageDialog(this, "La clave nueva debe tener al menos 4 caracteres");
            return;
        }

        if (controller.cambiarClave(id, claveActual, claveNueva)) {
            JOptionPane.showMessageDialog(this, "Clave cambiada exitosamente");
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Error al cambiar la clave");
        }
    }

    public void mostrar() {
        setVisible(true);
    }
}