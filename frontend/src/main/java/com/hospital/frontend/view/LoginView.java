package com.hospital.frontend.view;

import com.hospital.frontend.controller.LoginController;
import com.hospital.frontend.controller.MainController;
import javax.swing.*;
import java.awt.*;

public class LoginView extends JFrame {
    private LoginController controller;
    private JTextField txtId;
    private JPasswordField txtClave;
    private JButton btnLogin, btnCambiarClave;

    public LoginView(LoginController controller) {
        this.controller = controller;
        inicializarComponentes();
    }

    private void inicializarComponentes() {
        setTitle("Sistema Hospital - Login");
        setSize(350, 250);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel(new GridLayout(4, 2, 5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        panel.add(new JLabel("ID:"));
        txtId = new JTextField();
        panel.add(txtId);

        panel.add(new JLabel("Clave:"));
        txtClave = new JPasswordField();
        panel.add(txtClave);

        btnLogin = new JButton("Ingresar");
        btnLogin.addActionListener(e -> realizarLogin());
        panel.add(btnLogin);

        btnCambiarClave = new JButton("Cambiar Clave");
        btnCambiarClave.addActionListener(e -> mostrarCambioClave());
        panel.add(btnCambiarClave);

        add(panel);

        txtClave.addActionListener(e -> realizarLogin());
    }

    private void realizarLogin() {
        String id = txtId.getText().trim();
        String clave = new String(txtClave.getPassword()).trim();

        if (id.isEmpty() || clave.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Por favor complete todos los campos");
            return;
        }

        if (controller.autenticar(id, clave)) {
            JOptionPane.showMessageDialog(this, "Login exitoso");
            dispose();
            MainController mainController = new MainController(
                    controller.getProxy(),
                    controller.getUsuarioActual()
            );
            mainController.mostrarVentanaPrincipal();
        }
    }

    private void mostrarCambioClave() {
        CambioClaveView cambioClaveView = new CambioClaveView(controller);
        cambioClaveView.mostrar();
    }

    public void mostrar() {
        setVisible(true);
    }
}
