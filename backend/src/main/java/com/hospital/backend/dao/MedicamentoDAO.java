package com.hospital.backend.dao;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.sql.*;

public class MedicamentoDAO {

    public JsonArray buscar(String criterio) throws SQLException {
        Connection conn = DatabaseConnection.getInstance().getConnection();
        JsonArray resultado = new JsonArray();

        String sql = "SELECT codigo, nombre, presentacion " +
                "FROM medicamentos " +
                "WHERE codigo LIKE ? OR nombre LIKE ? OR presentacion LIKE ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            String patron = "%" + criterio + "%";
            stmt.setString(1, patron);
            stmt.setString(2, patron);
            stmt.setString(3, patron);

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                JsonObject medicamento = new JsonObject();
                medicamento.addProperty("codigo", rs.getString("codigo"));
                medicamento.addProperty("nombre", rs.getString("nombre"));
                medicamento.addProperty("presentacion", rs.getString("presentacion"));
                resultado.add(medicamento);
            }
        }
        return resultado;
    }

    public boolean crear(JsonObject medicamento) throws SQLException {
        Connection conn = DatabaseConnection.getInstance().getConnection();

        String sql = "INSERT INTO medicamentos (codigo, nombre, presentacion) VALUES (?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, medicamento.get("codigo").getAsString());
            stmt.setString(2, medicamento.get("nombre").getAsString());
            stmt.setString(3, medicamento.get("presentacion").getAsString());
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean actualizar(JsonObject medicamento) throws SQLException {
        Connection conn = DatabaseConnection.getInstance().getConnection();

        String sql = "UPDATE medicamentos SET nombre = ?, presentacion = ? WHERE codigo = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, medicamento.get("nombre").getAsString());
            stmt.setString(2, medicamento.get("presentacion").getAsString());
            stmt.setString(3, medicamento.get("codigo").getAsString());
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean eliminar(String codigo) throws SQLException {
        Connection conn = DatabaseConnection.getInstance().getConnection();

        String sql = "DELETE FROM medicamentos WHERE codigo = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, codigo);
            return stmt.executeUpdate() > 0;
        }
    }

    public JsonObject obtenerPorCodigo(String codigo) throws SQLException {
        Connection conn = DatabaseConnection.getInstance().getConnection();

        String sql = "SELECT codigo, nombre, presentacion FROM medicamentos WHERE codigo = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, codigo);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                JsonObject medicamento = new JsonObject();
                medicamento.addProperty("codigo", rs.getString("codigo"));
                medicamento.addProperty("nombre", rs.getString("nombre"));
                medicamento.addProperty("presentacion", rs.getString("presentacion"));
                return medicamento;
            }
        }
        return null;
    }
}
