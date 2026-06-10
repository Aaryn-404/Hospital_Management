package com.hospital.backend.service;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.sql.*;
import java.time.LocalDate;
import java.time.YearMonth;
import com.hospital.backend.dao.DatabaseConnection;

public class DashboardService {

    public JsonObject obtenerDatos(String medicamentoId, String fechaInicio, String fechaFin) throws SQLException {
        JsonObject resultado = new JsonObject();

        resultado.add("medicamentosPorMes", obtenerMedicamentosPorMes(medicamentoId, fechaInicio, fechaFin));

        resultado.add("recetasPorEstado", obtenerRecetasPorEstado(medicamentoId, fechaInicio, fechaFin));

        resultado.addProperty("totalRecetas", obtenerTotalRecetas(medicamentoId, fechaInicio, fechaFin));
        resultado.addProperty("totalMedicamentos", obtenerTotalMedicamentos(medicamentoId, fechaInicio, fechaFin));

        return resultado;
    }

    private JsonArray obtenerMedicamentosPorMes(String medicamentoId, String fechaInicio, String fechaFin) throws SQLException {
        Connection conn = DatabaseConnection.getInstance().getConnection();
        JsonArray resultado = new JsonArray();

        StringBuilder sql = new StringBuilder();
        sql.append("SELECT DATE_FORMAT(r.fecha_confeccion, '%Y-%m') as mes, SUM(i.cantidad) as total ");
        sql.append("FROM recetas r ");
        sql.append("INNER JOIN items_receta i ON r.id = i.receta_id ");
        sql.append("WHERE 1=1 ");

        if (medicamentoId != null && !medicamentoId.isEmpty()) {
            sql.append("AND i.medicamento_codigo = ? ");
        }
        if (fechaInicio != null && !fechaInicio.isEmpty()) {
            sql.append("AND r.fecha_confeccion >= ? ");
        }
        if (fechaFin != null && !fechaFin.isEmpty()) {
            sql.append("AND r.fecha_confeccion <= ? ");
        }

        sql.append("GROUP BY DATE_FORMAT(r.fecha_confeccion, '%Y-%m') ");
        sql.append("ORDER BY mes");

        try (PreparedStatement stmt = conn.prepareStatement(sql.toString())) {
            int paramIndex = 1;

            if (medicamentoId != null && !medicamentoId.isEmpty()) {
                stmt.setString(paramIndex++, medicamentoId);
            }
            if (fechaInicio != null && !fechaInicio.isEmpty()) {
                stmt.setDate(paramIndex++, Date.valueOf(fechaInicio));
            }
            if (fechaFin != null && !fechaFin.isEmpty()) {
                stmt.setDate(paramIndex++, Date.valueOf(fechaFin));
            }

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                JsonObject dato = new JsonObject();
                dato.addProperty("mes", rs.getString("mes"));
                dato.addProperty("total", rs.getInt("total"));
                resultado.add(dato);
            }
        }

        return resultado;
    }

    private JsonObject obtenerRecetasPorEstado(String medicamentoId, String fechaInicio, String fechaFin) throws SQLException {
        Connection conn = DatabaseConnection.getInstance().getConnection();
        JsonObject resultado = new JsonObject();

        StringBuilder sql = new StringBuilder();
        sql.append("SELECT r.estado, COUNT(DISTINCT r.id) as total ");
        sql.append("FROM recetas r ");

        if (medicamentoId != null && !medicamentoId.isEmpty()) {
            sql.append("INNER JOIN items_receta i ON r.id = i.receta_id ");
        }

        sql.append("WHERE 1=1 ");

        if (medicamentoId != null && !medicamentoId.isEmpty()) {
            sql.append("AND i.medicamento_codigo = ? ");
        }
        if (fechaInicio != null && !fechaInicio.isEmpty()) {
            sql.append("AND r.fecha_confeccion >= ? ");
        }
        if (fechaFin != null && !fechaFin.isEmpty()) {
            sql.append("AND r.fecha_confeccion <= ? ");
        }

        sql.append("GROUP BY r.estado");

        try (PreparedStatement stmt = conn.prepareStatement(sql.toString())) {
            int paramIndex = 1;

            if (medicamentoId != null && !medicamentoId.isEmpty()) {
                stmt.setString(paramIndex++, medicamentoId);
            }
            if (fechaInicio != null && !fechaInicio.isEmpty()) {
                stmt.setDate(paramIndex++, Date.valueOf(fechaInicio));
            }
            if (fechaFin != null && !fechaFin.isEmpty()) {
                stmt.setDate(paramIndex++, Date.valueOf(fechaFin));
            }

            resultado.addProperty("CONFECCIONADA", 0);
            resultado.addProperty("PROCESO", 0);
            resultado.addProperty("LISTA", 0);
            resultado.addProperty("ENTREGADA", 0);

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                resultado.addProperty(rs.getString("estado"), rs.getInt("total"));
            }
        }

        return resultado;
    }

    private int obtenerTotalRecetas(String medicamentoId, String fechaInicio, String fechaFin) throws SQLException {
        Connection conn = DatabaseConnection.getInstance().getConnection();

        StringBuilder sql = new StringBuilder();
        sql.append("SELECT COUNT(DISTINCT r.id) as total ");
        sql.append("FROM recetas r ");

        if (medicamentoId != null && !medicamentoId.isEmpty()) {
            sql.append("INNER JOIN items_receta i ON r.id = i.receta_id ");
        }

        sql.append("WHERE 1=1 ");

        if (medicamentoId != null && !medicamentoId.isEmpty()) {
            sql.append("AND i.medicamento_codigo = ? ");
        }
        if (fechaInicio != null && !fechaInicio.isEmpty()) {
            sql.append("AND r.fecha_confeccion >= ? ");
        }
        if (fechaFin != null && !fechaFin.isEmpty()) {
            sql.append("AND r.fecha_confeccion <= ? ");
        }

        try (PreparedStatement stmt = conn.prepareStatement(sql.toString())) {
            int paramIndex = 1;

            if (medicamentoId != null && !medicamentoId.isEmpty()) {
                stmt.setString(paramIndex++, medicamentoId);
            }
            if (fechaInicio != null && !fechaInicio.isEmpty()) {
                stmt.setDate(paramIndex++, Date.valueOf(fechaInicio));
            }
            if (fechaFin != null && !fechaFin.isEmpty()) {
                stmt.setDate(paramIndex++, Date.valueOf(fechaFin));
            }

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("total");
            }
        }

        return 0;
    }

    private int obtenerTotalMedicamentos(String medicamentoId, String fechaInicio, String fechaFin) throws SQLException {
        Connection conn = DatabaseConnection.getInstance().getConnection();

        StringBuilder sql = new StringBuilder();
        sql.append("SELECT SUM(i.cantidad) as total ");
        sql.append("FROM items_receta i ");
        sql.append("INNER JOIN recetas r ON i.receta_id = r.id ");
        sql.append("WHERE 1=1 ");

        if (medicamentoId != null && !medicamentoId.isEmpty()) {
            sql.append("AND i.medicamento_codigo = ? ");
        }
        if (fechaInicio != null && !fechaInicio.isEmpty()) {
            sql.append("AND r.fecha_confeccion >= ? ");
        }
        if (fechaFin != null && !fechaFin.isEmpty()) {
            sql.append("AND r.fecha_confeccion <= ? ");
        }

        try (PreparedStatement stmt = conn.prepareStatement(sql.toString())) {
            int paramIndex = 1;

            if (medicamentoId != null && !medicamentoId.isEmpty()) {
                stmt.setString(paramIndex++, medicamentoId);
            }
            if (fechaInicio != null && !fechaInicio.isEmpty()) {
                stmt.setDate(paramIndex++, Date.valueOf(fechaInicio));
            }
            if (fechaFin != null && !fechaFin.isEmpty()) {
                stmt.setDate(paramIndex++, Date.valueOf(fechaFin));
            }

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("total");
            }
        }

        return 0;
    }
}
