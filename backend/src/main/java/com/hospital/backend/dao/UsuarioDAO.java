package com.hospital.backend.dao;

import com.google.gson.JsonObject;
import java.sql.*;

public class UsuarioDAO {

    public JsonObject login(String id, String clave) throws SQLException {
        Connection conn = DatabaseConnection.getInstance().getConnection();
        String sql = "SELECT u.id, u.nombre, u.tipo, u.clave, " +
                "m.especialidad, f.activo as farmaceutico_activo " +
                "FROM usuarios u " +
                "LEFT JOIN medicos m ON u.id = m.id " +
                "LEFT JOIN farmaceuticos f ON u.id = f.id " +
                "WHERE u.id = ? AND u.clave = ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, id);
            stmt.setString(2, clave);

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                JsonObject usuario = new JsonObject();
                usuario.addProperty("id", rs.getString("id"));
                usuario.addProperty("nombre", rs.getString("nombre"));
                usuario.addProperty("tipo", rs.getString("tipo"));
                usuario.addProperty("clave", rs.getString("clave"));

                if (rs.getString("especialidad") != null) {
                    usuario.addProperty("especialidad", rs.getString("especialidad"));
                }

                return usuario;
            }
        }
        return null;
    }

    public boolean cambiarClave(String id, String claveActual, String claveNueva) throws SQLException {
        Connection conn = DatabaseConnection.getInstance().getConnection();

        String sqlVerificar = "SELECT id FROM usuarios WHERE id = ? AND clave = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sqlVerificar)) {
            stmt.setString(1, id);
            stmt.setString(2, claveActual);
            ResultSet rs = stmt.executeQuery();

            if (!rs.next()) {
                return false;
            }
        }

        String sqlActualizar = "UPDATE usuarios SET clave = ? WHERE id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sqlActualizar)) {
            stmt.setString(1, claveNueva);
            stmt.setString(2, id);
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean verificarPermiso(String id, String funcionalidad) throws SQLException {
        Connection conn = DatabaseConnection.getInstance().getConnection();
        String sql = "SELECT tipo FROM usuarios WHERE id = ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                String tipo = rs.getString("tipo");
                return verificarPermisoSegunTipo(tipo, funcionalidad);
            }
        }
        return false;
    }

    private boolean verificarPermisoSegunTipo(String tipo, String funcionalidad) {
        switch (funcionalidad) {
            case "GESTION_MEDICOS":
            case "GESTION_FARMACEUTICOS":
            case "GESTION_PACIENTES":
            case "GESTION_MEDICAMENTOS":
                return "ADMIN".equals(tipo);
            case "PRESCRIPCION":
                return "MEDICO".equals(tipo);
            case "DESPACHO":
                return "FARMACEUTA".equals(tipo);
            case "DASHBOARD":
            case "HISTORICO":
                return true;
            default:
                return false;
        }
    }
}
