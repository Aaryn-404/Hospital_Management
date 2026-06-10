package com.hospital.backend.service;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.hospital.backend.dao.MedicamentoDAO;
import java.sql.SQLException;

public class MedicamentoService {
    private MedicamentoDAO medicamentoDAO;

    public MedicamentoService() {
        this.medicamentoDAO = new MedicamentoDAO();
    }

    public JsonArray buscar(String criterio) throws SQLException {
        return medicamentoDAO.buscar(criterio);
    }

    public boolean crear(JsonObject medicamento) throws SQLException {
        validarMedicamento(medicamento);
        return medicamentoDAO.crear(medicamento);
    }

    public boolean actualizar(JsonObject medicamento) throws SQLException {
        validarMedicamento(medicamento);
        return medicamentoDAO.actualizar(medicamento);
    }

    public boolean eliminar(String codigo) throws SQLException {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new IllegalArgumentException("El código no puede estar vacío");
        }
        return medicamentoDAO.eliminar(codigo);
    }

    private void validarMedicamento(JsonObject medicamento) {
        if (!medicamento.has("codigo") || medicamento.get("codigo").getAsString().trim().isEmpty()) {
            throw new IllegalArgumentException("El código es obligatorio");
        }
        if (!medicamento.has("nombre") || medicamento.get("nombre").getAsString().trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre es obligatorio");
        }
        if (!medicamento.has("presentacion") || medicamento.get("presentacion").getAsString().trim().isEmpty()) {
            throw new IllegalArgumentException("La presentación es obligatoria");
        }
    }
}
