package com.hospital.backend.dao;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.sql.*;

public class MedicoDAO {

    public JsonArray buscar(String criterio) throws SQLException {
        Connection conn = DatabaseConnection.getInstance().getConnection();
        JsonArray resultado = new JsonArray();

        String sql = "SELECT m.id, u.nombre, u.clave, m.especialidad " +
                "FROM medicos m " +
                "INNER JOIN usuarios u ON m.id = u.id " +
                "WHERE m.id LIKE ? OR u.nombre LIKE ? OR m.especialidad LIKE ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            String patron = "%" + criterio + "%";
            stmt.setString(1, patron);
            stmt.setString(2, patron);
            stmt.setString(3, patron);

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                JsonObject medico = new JsonObject();
                medico.addProperty("id", rs.getString("id"));
                medico.addProperty("nombre", rs.getString("nombre"));
                medico.addProperty("clave", rs.getString("clave"));
                medico.addProperty("especialidad", rs.getString("especialidad"));
                resultado.add(medico);
            }
        }
        return resultado;
    }

    public boolean crear(JsonObject medico) throws SQLException {
        Connection conn = DatabaseConnection.getInstance().getConnection();

        try {
            conn.setAutoCommit(false);

            String sqlUsuario = "INSERT INTO usuarios (id, clave, nombre, tipo) VALUES (?, ?, ?, 'MEDICO')";
            try (PreparedStatement stmt = conn.prepareStatement(sqlUsuario)) {
                stmt.setString(1, medico.get("id").getAsString());
                stmt.setString(2, medico.get("clave").getAsString());
                stmt.setString(3, medico.get("nombre").getAsString());
                stmt.executeUpdate();
            }

            String sqlMedico = "INSERT INTO medicos (id, especialidad) VALUES (?, ?)";
            try (PreparedStatement stmt = conn.prepareStatement(sqlMedico)) {
                stmt.setString(1, medico.get("id").getAsString());
                stmt.setString(2, medico.get("especialidad").getAsString());
                stmt.executeUpdate();
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
        }
    }

    public boolean actualizar(JsonObject medico) throws SQLException {
        Connection conn = DatabaseConnection.getInstance().getConnection();

        try {
            conn.setAutoCommit(false);

            String sqlUsuario = "UPDATE usuarios SET nombre = ?, clave = ? WHERE id = ?";
            try (PreparedStatement stmt = conn.prepareStatement(sqlUsuario)) {
                stmt.setString(1, medico.get("nombre").getAsString());
                stmt.setString(2, medico.get("clave").getAsString());
                stmt.setString(3, medico.get("id").getAsString());
                stmt.executeUpdate();
            }

            String sqlMedico = "UPDATE medicos SET especialidad = ? WHERE id = ?";
            try (PreparedStatement stmt = conn.prepareStatement(sqlMedico)) {
                stmt.setString(1, medico.get("especialidad").getAsString());
                stmt.setString(2, medico.get("id").getAsString());
                stmt.executeUpdate();
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
        }
    }

    public boolean eliminar(String id) throws SQLException {
        Connection conn = DatabaseConnection.getInstance().getConnection();

        try {
            conn.setAutoCommit(false);

            String sqlMedico = "DELETE FROM medicos WHERE id = ?";
            try (PreparedStatement stmt = conn.prepareStatement(sqlMedico)) {
                stmt.setString(1, id);
                stmt.executeUpdate();
            }

            String sqlUsuario = "DELETE FROM usuarios WHERE id = ?";
            try (PreparedStatement stmt = conn.prepareStatement(sqlUsuario)) {
                stmt.setString(1, id);
                stmt.executeUpdate();
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
        }
    }
}
