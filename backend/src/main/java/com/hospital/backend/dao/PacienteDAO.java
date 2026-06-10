package com.hospital.backend.dao;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.sql.*;

public class PacienteDAO {

    public JsonArray buscar(String criterio) throws SQLException {
        Connection conn = DatabaseConnection.getInstance().getConnection();
        JsonArray resultado = new JsonArray();

        String sql = "SELECT id, nombre, fecha_nacimiento, telefono " +
                "FROM pacientes " +
                "WHERE id LIKE ? OR nombre LIKE ? OR telefono LIKE ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            String patron = "%" + criterio + "%";
            stmt.setString(1, patron);
            stmt.setString(2, patron);
            stmt.setString(3, patron);

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                JsonObject paciente = new JsonObject();
                paciente.addProperty("id", rs.getString("id"));
                paciente.addProperty("nombre", rs.getString("nombre"));
                paciente.addProperty("fechaNacimiento", rs.getDate("fecha_nacimiento").toString());
                paciente.addProperty("telefono", rs.getString("telefono"));
                resultado.add(paciente);
            }
        }
        return resultado;
    }

    public boolean crear(JsonObject paciente) throws SQLException {
        Connection conn = DatabaseConnection.getInstance().getConnection();

        String sql = "INSERT INTO pacientes (id, nombre, fecha_nacimiento, telefono) VALUES (?, ?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, paciente.get("id").getAsString());
            stmt.setString(2, paciente.get("nombre").getAsString());
            stmt.setDate(3, Date.valueOf(paciente.get("fechaNacimiento").getAsString()));
            stmt.setString(4, paciente.get("telefono").getAsString());
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean actualizar(JsonObject paciente) throws SQLException {
        Connection conn = DatabaseConnection.getInstance().getConnection();

        String sql = "UPDATE pacientes SET nombre = ?, fecha_nacimiento = ?, telefono = ? WHERE id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, paciente.get("nombre").getAsString());
            stmt.setDate(2, Date.valueOf(paciente.get("fechaNacimiento").getAsString()));
            stmt.setString(3, paciente.get("telefono").getAsString());
            stmt.setString(4, paciente.get("id").getAsString());
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean eliminar(String id) throws SQLException {
        Connection conn = DatabaseConnection.getInstance().getConnection();

        String sql = "DELETE FROM pacientes WHERE id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, id);
            return stmt.executeUpdate() > 0;
        }
    }

    public JsonObject obtenerPorId(String id) throws SQLException {
        Connection conn = DatabaseConnection.getInstance().getConnection();

        String sql = "SELECT id, nombre, fecha_nacimiento, telefono FROM pacientes WHERE id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                JsonObject paciente = new JsonObject();
                paciente.addProperty("id", rs.getString("id"));
                paciente.addProperty("nombre", rs.getString("nombre"));
                paciente.addProperty("fechaNacimiento", rs.getDate("fecha_nacimiento").toString());
                paciente.addProperty("telefono", rs.getString("telefono"));
                return paciente;
            }
        }
        return null;
    }
}
