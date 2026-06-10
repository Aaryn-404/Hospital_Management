package com.hospital.backend.dao;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.sql.*;

public class MensajeDAO {

    public boolean enviarMensaje(String remitente, String destinatario, String mensaje) throws SQLException {
        Connection conn = DatabaseConnection.getInstance().getConnection();

        String sql = "INSERT INTO mensajes (remitente_id, destinatario_id, mensaje, fecha_envio, leido) " +
                "VALUES (?, ?, ?, NOW(), FALSE)";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, remitente);
            stmt.setString(2, destinatario);
            stmt.setString(3, mensaje);
            return stmt.executeUpdate() > 0;
        }
    }

    public JsonArray obtenerMensajes(String usuario, String remitente) throws SQLException {
        Connection conn = DatabaseConnection.getInstance().getConnection();
        JsonArray mensajes = new JsonArray();

        String sql = "SELECT m.id, m.remitente_id, m.destinatario_id, m.mensaje, m.fecha_envio, m.leido, " +
                "u_rem.nombre as remitente_nombre " +
                "FROM mensajes m " +
                "INNER JOIN usuarios u_rem ON m.remitente_id = u_rem.id " +
                "WHERE (m.remitente_id = ? AND m.destinatario_id = ?) " +
                "   OR (m.remitente_id = ? AND m.destinatario_id = ?) " +
                "ORDER BY m.fecha_envio DESC";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, remitente);
            stmt.setString(2, usuario);
            stmt.setString(3, usuario);
            stmt.setString(4, remitente);

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                JsonObject mensaje = new JsonObject();
                mensaje.addProperty("id", rs.getInt("id"));
                mensaje.addProperty("remitenteId", rs.getString("remitente_id"));
                mensaje.addProperty("destinatarioId", rs.getString("destinatario_id"));
                mensaje.addProperty("mensaje", rs.getString("mensaje"));
                mensaje.addProperty("fechaEnvio", rs.getTimestamp("fecha_envio").toString());
                mensaje.addProperty("leido", rs.getBoolean("leido"));
                mensaje.addProperty("remitenteNombre", rs.getString("remitente_nombre"));
                mensajes.add(mensaje);
            }
        }

        marcarComoLeido(usuario, remitente);

        return mensajes;
    }

    private void marcarComoLeido(String destinatario, String remitente) throws SQLException {
        Connection conn = DatabaseConnection.getInstance().getConnection();

        String sql = "UPDATE mensajes SET leido = TRUE " +
                "WHERE destinatario_id = ? AND remitente_id = ? AND leido = FALSE";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, destinatario);
            stmt.setString(2, remitente);
            stmt.executeUpdate();
        }
    }

    public int contarMensajesNoLeidos(String usuario) throws SQLException {
        Connection conn = DatabaseConnection.getInstance().getConnection();

        String sql = "SELECT COUNT(*) as total FROM mensajes WHERE destinatario_id = ? AND leido = FALSE";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, usuario);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt("total");
            }
        }
        return 0;
    }
}
