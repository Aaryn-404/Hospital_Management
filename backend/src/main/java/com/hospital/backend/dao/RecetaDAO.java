package com.hospital.backend.dao;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.sql.*;

public class RecetaDAO {

    public String crear(JsonObject receta) throws SQLException {
        Connection conn = DatabaseConnection.getInstance().getConnection();
        String recetaId = "REC" + System.currentTimeMillis();

        try {
            conn.setAutoCommit(false);

            String sqlReceta = "INSERT INTO recetas (id, fecha_confeccion, fecha_retiro, medico_id, paciente_id, estado) " +
                    "VALUES (?, CURDATE(), ?, ?, ?, 'CONFECCIONADA')";
            try (PreparedStatement stmt = conn.prepareStatement(sqlReceta)) {
                stmt.setString(1, recetaId);
                stmt.setDate(2, Date.valueOf(receta.get("fechaRetiro").getAsString()));
                stmt.setString(3, receta.get("medicoId").getAsString());
                stmt.setString(4, receta.get("pacienteId").getAsString());
                stmt.executeUpdate();
            }

            JsonArray items = receta.getAsJsonArray("items");
            String sqlItem = "INSERT INTO items_receta (receta_id, medicamento_codigo, cantidad, indicaciones, duracion_tratamiento) " +
                    "VALUES (?, ?, ?, ?, ?)";
            try (PreparedStatement stmt = conn.prepareStatement(sqlItem)) {
                for (int i = 0; i < items.size(); i++) {
                    JsonObject item = items.get(i).getAsJsonObject();
                    stmt.setString(1, recetaId);
                    stmt.setString(2, item.get("medicamentoCodigo").getAsString());
                    stmt.setInt(3, item.get("cantidad").getAsInt());
                    stmt.setString(4, item.get("indicaciones").getAsString());
                    stmt.setInt(5, item.get("duracionTratamiento").getAsInt());
                    stmt.addBatch();
                }
                stmt.executeBatch();
            }

            conn.commit();
            return recetaId;
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
        }
    }

    public JsonArray buscar(String criterio) throws SQLException {
        Connection conn = DatabaseConnection.getInstance().getConnection();
        JsonArray resultado = new JsonArray();

        String sql = "SELECT r.id, r.fecha_confeccion, r.fecha_retiro, r.estado, " +
                "u_medico.nombre as medico_nombre, m.especialidad, " +
                "p.nombre as paciente_nombre, p.id as paciente_id " +
                "FROM recetas r " +
                "INNER JOIN usuarios u_medico ON r.medico_id = u_medico.id " +
                "INNER JOIN medicos m ON r.medico_id = m.id " +
                "INNER JOIN pacientes p ON r.paciente_id = p.id " +
                "WHERE r.id LIKE ? OR u_medico.nombre LIKE ? OR p.nombre LIKE ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            String patron = "%" + criterio + "%";
            stmt.setString(1, patron);
            stmt.setString(2, patron);
            stmt.setString(3, patron);

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                JsonObject receta = new JsonObject();
                receta.addProperty("id", rs.getString("id"));
                receta.addProperty("fechaConfeccion", rs.getDate("fecha_confeccion").toString());
                receta.addProperty("fechaRetiro", rs.getDate("fecha_retiro").toString());
                receta.addProperty("estado", rs.getString("estado"));

                JsonObject medico = new JsonObject();
                medico.addProperty("nombre", rs.getString("medico_nombre"));
                medico.addProperty("especialidad", rs.getString("especialidad"));
                receta.add("medico", medico);

                JsonObject paciente = new JsonObject();
                paciente.addProperty("id", rs.getString("paciente_id"));
                paciente.addProperty("nombre", rs.getString("paciente_nombre"));
                receta.add("paciente", paciente);

                receta.add("items", obtenerItemsReceta(rs.getString("id")));

                resultado.add(receta);
            }
        }
        return resultado;
    }

    public JsonArray obtenerPorEstado(String estado) throws SQLException {
        Connection conn = DatabaseConnection.getInstance().getConnection();
        JsonArray resultado = new JsonArray();

        String sql = "SELECT r.id, r.fecha_confeccion, r.fecha_retiro, r.estado, " +
                "u_medico.nombre as medico_nombre, m.especialidad, " +
                "p.nombre as paciente_nombre, p.id as paciente_id " +
                "FROM recetas r " +
                "INNER JOIN usuarios u_medico ON r.medico_id = u_medico.id " +
                "INNER JOIN medicos m ON r.medico_id = m.id " +
                "INNER JOIN pacientes p ON r.paciente_id = p.id " +
                "WHERE r.estado = ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, estado);

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                JsonObject receta = new JsonObject();
                receta.addProperty("id", rs.getString("id"));
                receta.addProperty("fechaConfeccion", rs.getDate("fecha_confeccion").toString());
                receta.addProperty("fechaRetiro", rs.getDate("fecha_retiro").toString());
                receta.addProperty("estado", rs.getString("estado"));

                JsonObject medico = new JsonObject();
                medico.addProperty("nombre", rs.getString("medico_nombre"));
                medico.addProperty("especialidad", rs.getString("especialidad"));
                receta.add("medico", medico);

                JsonObject paciente = new JsonObject();
                paciente.addProperty("id", rs.getString("paciente_id"));
                paciente.addProperty("nombre", rs.getString("paciente_nombre"));
                receta.add("paciente", paciente);

                receta.add("items", obtenerItemsReceta(rs.getString("id")));

                resultado.add(receta);
            }
        }
        return resultado;
    }

    private JsonArray obtenerItemsReceta(String recetaId) throws SQLException {
        Connection conn = DatabaseConnection.getInstance().getConnection();
        JsonArray items = new JsonArray();

        String sql = "SELECT i.medicamento_codigo, i.cantidad, i.indicaciones, i.duracion_tratamiento, " +
                "m.nombre as medicamento_nombre, m.presentacion " +
                "FROM items_receta i " +
                "INNER JOIN medicamentos m ON i.medicamento_codigo = m.codigo " +
                "WHERE i.receta_id = ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, recetaId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                JsonObject item = new JsonObject();

                JsonObject medicamento = new JsonObject();
                medicamento.addProperty("codigo", rs.getString("medicamento_codigo"));
                medicamento.addProperty("nombre", rs.getString("medicamento_nombre"));
                medicamento.addProperty("presentacion", rs.getString("presentacion"));

                item.add("medicamento", medicamento);
                item.addProperty("cantidad", rs.getInt("cantidad"));
                item.addProperty("indicaciones", rs.getString("indicaciones"));
                item.addProperty("duracionTratamiento", rs.getInt("duracion_tratamiento"));

                items.add(item);
            }
        }
        return items;
    }

    public boolean cambiarEstado(String recetaId, String nuevoEstado) throws SQLException {
        Connection conn = DatabaseConnection.getInstance().getConnection();

        String sql = "UPDATE recetas SET estado = ? WHERE id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, nuevoEstado);
            stmt.setString(2, recetaId);
            return stmt.executeUpdate() > 0;
        }
    }
}
