package com.hospital.backend.service;

import com.google.gson.JsonObject;
import com.hospital.backend.dao.UsuarioDAO;
import java.sql.SQLException;

public class AuthService {
    private UsuarioDAO usuarioDAO;

    public AuthService() {
        this.usuarioDAO = new UsuarioDAO();
    }

    public JsonObject login(String id, String clave) throws SQLException {
        return usuarioDAO.login(id, clave);
    }

    public boolean cambiarClave(String id, String claveActual, String claveNueva) throws SQLException {
        return usuarioDAO.cambiarClave(id, claveActual, claveNueva);
    }

    public boolean verificarPermiso(String id, String funcionalidad) throws SQLException {
        return usuarioDAO.verificarPermiso(id, funcionalidad);
    }
}
