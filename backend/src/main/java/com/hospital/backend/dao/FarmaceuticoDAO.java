package com.hospital.backend.dao;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.sql.*;

public class FarmaceuticoDAO {

    public JsonArray buscar(String criterio) throws SQLException {
        Connection conn = DatabaseConnection.getInstance().getConnection();
        JsonArray resultado = new JsonArray();

        String sql = "SELECT f.id, u.nombre, u.clave " +
                "FROM farmaceuticos f " +
                "INNER JOIN usuarios u ON f.id = u.id " +
                "WHERE f.id LIKE ? OR u.nombre LIKE ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            String patron = "%" + criterio + "%";
            stmt.setString(1, patron);
            stmt.setString(2, patron);

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                JsonObject farmaceutico = new JsonObject();
                farmaceutico.addProperty("id", rs.getString("id"));
                farmaceutico.addProperty("nombre", rs.getString("nombre"));
                farmaceutico.addProperty("clave", rs.getString("clave"));
                resultado.add(farmaceutico);
            }
        }
        return resultado;
    }

    public boolean crear(JsonObject farmaceutico) throws SQLException {
        Connection conn = DatabaseConnection.getInstance().getConnection();

        try {
            conn.setAutoCommit(false);

            String sqlUsuario = "INSERT INTO usuarios (id, clave, nombre, tipo) VALUES (?, ?, ?, 'FARMACEUTA')";
            try (PreparedStatement stmt = conn.prepareStatement(sqlUsuario)) {
                stmt.setString(1, farmaceutico.get("id").getAsString());
                stmt.setString(2, farmaceutico.get("clave").getAsString());
                stmt.setString(3, farmaceutico.get("nombre").getAsString());
                stmt.executeUpdate();
            }

            String sqlFarmaceutico = "INSERT INTO farmaceuticos (id) VALUES (?)";
            try (PreparedStatement stmt = conn.prepareStatement(sqlFarmaceutico)) {
                stmt.setString(1, farmaceutico.get("id").getAsString());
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

    public boolean actualizar(JsonObject farmaceutico) throws SQLException {
        Connection conn = DatabaseConnection.getInstance().getConnection();

        String sqlUsuario = "UPDATE usuarios SET nombre = ?, clave = ? WHERE id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sqlUsuario)) {
            stmt.setString(1, farmaceutico.get("nombre").getAsString());
            stmt.setString(2, farmaceutico.get("clave").getAsString());
            stmt.setString(3, farmaceutico.get("id").getAsString());
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean eliminar(String id) throws SQLException {
        Connection conn = DatabaseConnection.getInstance().getConnection();

        try {
            conn.setAutoCommit(false);

            String sqlFarmaceutico = "DELETE FROM farmaceuticos WHERE id = ?";
            try (PreparedStatement stmt = conn.prepareStatement(sqlFarmaceutico)) {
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
