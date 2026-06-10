package com.hospital.backend.service;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.hospital.backend.dao.PacienteDAO;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class PacienteService {
    private PacienteDAO pacienteDAO;

    public PacienteService() {
        this.pacienteDAO = new PacienteDAO();
    }

    public JsonArray buscar(String criterio) throws SQLException {
        return pacienteDAO.buscar(criterio);
    }

    public boolean crear(JsonObject paciente) throws SQLException {
        validarPaciente(paciente);
        return pacienteDAO.crear(paciente);
    }

    public boolean actualizar(JsonObject paciente) throws SQLException {
        validarPaciente(paciente);
        return pacienteDAO.actualizar(paciente);
    }

    public boolean eliminar(String id) throws SQLException {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("El ID no puede estar vacío");
        }
        return pacienteDAO.eliminar(id);
    }

    private void validarPaciente(JsonObject paciente) {
        if (!paciente.has("id") || paciente.get("id").getAsString().trim().isEmpty()) {
            throw new IllegalArgumentException("El ID es obligatorio");
        }
        if (!paciente.has("nombre") || paciente.get("nombre").getAsString().trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre es obligatorio");
        }
        if (!paciente.has("fechaNacimiento")) {
            throw new IllegalArgumentException("La fecha de nacimiento es obligatoria");
        }

        try {
            LocalDate.parse(paciente.get("fechaNacimiento").getAsString());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Formato de fecha inválido. Use YYYY-MM-DD");
        }

        if (!paciente.has("telefono") || paciente.get("telefono").getAsString().trim().isEmpty()) {
            throw new IllegalArgumentException("El teléfono es obligatorio");
        }
    }
}
