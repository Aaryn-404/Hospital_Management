package com.hospital.backend.service;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.hospital.backend.dao.FarmaceuticoDAO;
import java.sql.SQLException;

public class FarmaceuticoService {
    private FarmaceuticoDAO farmaceuticoDAO;

    public FarmaceuticoService() {
        this.farmaceuticoDAO = new FarmaceuticoDAO();
    }

    public JsonArray buscar(String criterio) throws SQLException {
        return farmaceuticoDAO.buscar(criterio);
    }

    public boolean crear(JsonObject farmaceutico) throws SQLException {
        validarFarmaceutico(farmaceutico);
        return farmaceuticoDAO.crear(farmaceutico);
    }

    public boolean actualizar(JsonObject farmaceutico) throws SQLException {
        validarFarmaceutico(farmaceutico);
        return farmaceuticoDAO.actualizar(farmaceutico);
    }

    public boolean eliminar(String id) throws SQLException {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("El ID no puede estar vacío");
        }
        return farmaceuticoDAO.eliminar(id);
    }

    private void validarFarmaceutico(JsonObject farmaceutico) {
        if (!farmaceutico.has("id") || farmaceutico.get("id").getAsString().trim().isEmpty()) {
            throw new IllegalArgumentException("El ID es obligatorio");
        }
        if (!farmaceutico.has("nombre") || farmaceutico.get("nombre").getAsString().trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre es obligatorio");
        }
        if (!farmaceutico.has("clave") || farmaceutico.get("clave").getAsString().trim().isEmpty()) {
            throw new IllegalArgumentException("La clave es obligatoria");
        }
    }
}
