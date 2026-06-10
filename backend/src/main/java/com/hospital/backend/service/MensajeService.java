package com.hospital.backend.service;

import com.google.gson.JsonArray;
import com.hospital.backend.dao.MensajeDAO;
import java.sql.SQLException;

public class MensajeService {
    private MensajeDAO mensajeDAO;

    public MensajeService() {
        this.mensajeDAO = new MensajeDAO();
    }

    public boolean enviarMensaje(String remitente, String destinatario, String mensaje) throws SQLException {
        if (remitente == null || remitente.trim().isEmpty()) {
            throw new IllegalArgumentException("El remitente no puede estar vacío");
        }
        if (destinatario == null || destinatario.trim().isEmpty()) {
            throw new IllegalArgumentException("El destinatario no puede estar vacío");
        }
        if (mensaje == null || mensaje.trim().isEmpty()) {
            throw new IllegalArgumentException("El mensaje no puede estar vacío");
        }

        return mensajeDAO.enviarMensaje(remitente, destinatario, mensaje);
    }

    public JsonArray obtenerMensajes(String usuario, String remitente) throws SQLException {
        if (usuario == null || usuario.trim().isEmpty()) {
            throw new IllegalArgumentException("El usuario no puede estar vacío");
        }
        if (remitente == null || remitente.trim().isEmpty()) {
            throw new IllegalArgumentException("El remitente no puede estar vacío");
        }

        return mensajeDAO.obtenerMensajes(usuario, remitente);
    }
}
