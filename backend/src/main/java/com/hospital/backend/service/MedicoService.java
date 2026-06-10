package com.hospital.backend.service;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.hospital.backend.dao.MedicoDAO;
import java.sql.SQLException;

public class MedicoService {
    private MedicoDAO medicoDAO;

    public MedicoService() {
        this.medicoDAO = new MedicoDAO();
    }

    public JsonArray buscar(String criterio) throws SQLException {
        return medicoDAO.buscar(criterio);
    }

    public boolean crear(JsonObject medico) throws SQLException {
        validarMedico(medico);
        return medicoDAO.crear(medico);
    }

    public boolean actualizar(JsonObject medico) throws SQLException {
        validarMedico(medico);
        return medicoDAO.actualizar(medico);
    }

    public boolean eliminar(String id) throws SQLException {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("El ID no puede estar vacío");
        }
        return medicoDAO.eliminar(id);
    }

    private void validarMedico(JsonObject medico) {
        if (!medico.has("id") || medico.get("id").getAsString().trim().isEmpty()) {
            throw new IllegalArgumentException("El ID es obligatorio");
        }
        if (!medico.has("nombre") || medico.get("nombre").getAsString().trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre es obligatorio");
        }
        if (!medico.has("clave") || medico.get("clave").getAsString().trim().isEmpty()) {
            throw new IllegalArgumentException("La clave es obligatoria");
        }
        if (!medico.has("especialidad") || medico.get("especialidad").getAsString().trim().isEmpty()) {
            throw new IllegalArgumentException("La especialidad es obligatoria");
        }
    }
}
