package com.hospital.frontend.view;

import com.hospital.frontend.controller.LoginController;
import javax.swing.*;
import java.awt.*;

public class ConfiguracionView extends JFrame {
    private LoginController controller;
    private JTextField txtHost;
    private JTextField txtPort;
    private JButton btnConectar;

    public ConfiguracionView(LoginController controller) {
        this.controller = controller;
        inicializarComponentes();
    }

    private void inicializarComponentes() {
        setTitle("Configuración de Conexión");
        setSize(400, 200);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel(new GridLayout(3, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        panel.add(new JLabel("Host del Servidor:"));
        txtHost = new JTextField("localhost");
        panel.add(txtHost);

        panel.add(new JLabel("Puerto:"));
        txtPort = new JTextField("5000");
        panel.add(txtPort);

        btnConectar = new JButton("Conectar");
        btnConectar.addActionListener(e -> conectar());
        panel.add(new JLabel());
        panel.add(btnConectar);

        add(panel);
    }

    private void conectar() {
        try {
            String host = txtHost.getText().trim();
            int port = Integer.parseInt(txtPort.getText().trim());

            if (controller.conectarServidor(host, port)) {
                JOptionPane.showMessageDialog(this, "Conexión establecida correctamente");
                dispose();
                controller.mostrarVentana();
            } else {
                JOptionPane.showMessageDialog(this,
                        "No se pudo conectar al servidor",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "Puerto inválido. Debe ser un número",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    public void mostrar() {
        setVisible(true);
    }
}
