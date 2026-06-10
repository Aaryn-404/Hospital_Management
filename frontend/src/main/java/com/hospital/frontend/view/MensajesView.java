package com.hospital.frontend.view;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import javax.swing.*;
import java.awt.*;

public class MensajesView extends JDialog {
    private JTextArea txtMensajes;

    public MensajesView(Frame parent, String nombreUsuario, JsonArray mensajes) {
        super(parent, "Mensajes de " + nombreUsuario, true);
        inicializarComponentes(mensajes);
    }

    private void inicializarComponentes(JsonArray mensajes) {
        setSize(500, 400);
        setLocationRelativeTo(getParent());
        setLayout(new BorderLayout(10, 10));

        txtMensajes = new JTextArea();
        txtMensajes.setEditable(false);
        txtMensajes.setLineWrap(true);
        txtMensajes.setWrapStyleWord(true);
        txtMensajes.setFont(new Font("Monospaced", Font.PLAIN, 12));

        StringBuilder sb = new StringBuilder();
        for (JsonElement element : mensajes) {
            JsonObject mensaje = element.getAsJsonObject();

            String remitente = mensaje.get("remitenteNombre").getAsString();
            String texto = mensaje.get("mensaje").getAsString();
            String fecha = mensaje.get("fechaEnvio").getAsString();

            sb.append(String.format("[%s] %s:\n%s\n\n", fecha, remitente, texto));
        }

        txtMensajes.setText(sb.toString());
        txtMensajes.setCaretPosition(0);

        JScrollPane scrollPane = new JScrollPane(txtMensajes);
        add(scrollPane, BorderLayout.CENTER);

        JButton btnCerrar = new JButton("Cerrar");
        btnCerrar.addActionListener(e -> dispose());

        JPanel panelBoton = new JPanel();
        panelBoton.add(btnCerrar);
        add(panelBoton, BorderLayout.SOUTH);
    }

    public void mostrar() {
        setVisible(true);
    }
}
