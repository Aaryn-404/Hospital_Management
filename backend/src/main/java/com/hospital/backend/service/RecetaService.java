package com.hospital.backend.service;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.hospital.backend.dao.RecetaDAO;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class RecetaService {
    private RecetaDAO recetaDAO;

    public RecetaService() {
        this.recetaDAO = new RecetaDAO();
    }

    public String crear(JsonObject receta) throws SQLException {
        validarReceta(receta);
        return recetaDAO.crear(receta);
    }

    public JsonArray buscar(String criterio) throws SQLException {
        return recetaDAO.buscar(criterio);
    }

    public JsonArray obtenerPorEstado(String estado) throws SQLException {
        if (estado == null || estado.trim().isEmpty()) {
            throw new IllegalArgumentException("El estado no puede estar vacío");
        }
        return recetaDAO.obtenerPorEstado(estado);
    }

    private void validarReceta(JsonObject receta) {
        if (!receta.has("medicoId") || receta.get("medicoId").getAsString().trim().isEmpty()) {
            throw new IllegalArgumentException("El ID del médico es obligatorio");
        }
        if (!receta.has("pacienteId") || receta.get("pacienteId").getAsString().trim().isEmpty()) {
            throw new IllegalArgumentException("El ID del paciente es obligatorio");
        }
        if (!receta.has("fechaRetiro")) {
            throw new IllegalArgumentException("La fecha de retiro es obligatoria");
        }

        try {
            LocalDate.parse(receta.get("fechaRetiro").getAsString());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Formato de fecha inválido. Use YYYY-MM-DD");
        }

        if (!receta.has("items") || receta.getAsJsonArray("items").size() == 0) {
            throw new IllegalArgumentException("La receta debe tener al menos un medicamento");
        }

        JsonArray items = receta.getAsJsonArray("items");
        for (int i = 0; i < items.size(); i++) {
            JsonObject item = items.get(i).getAsJsonObject();

            if (!item.has("medicamentoCodigo") || item.get("medicamentoCodigo").getAsString().trim().isEmpty()) {
                throw new IllegalArgumentException("El código del medicamento es obligatorio en el item " + (i + 1));
            }
            if (!item.has("cantidad") || item.get("cantidad").getAsInt() <= 0) {
                throw new IllegalArgumentException("La cantidad debe ser mayor a 0 en el item " + (i + 1));
            }
            if (!item.has("duracionTratamiento") || item.get("duracionTratamiento").getAsInt() <= 0) {
                throw new IllegalArgumentException("La duración del tratamiento debe ser mayor a 0 en el item " + (i + 1));
            }
            if (!item.has("indicaciones") || item.get("indicaciones").getAsString().trim().isEmpty()) {
                throw new IllegalArgumentException("Las indicaciones son obligatorias en el item " + (i + 1));
            }
        }
    }
}
