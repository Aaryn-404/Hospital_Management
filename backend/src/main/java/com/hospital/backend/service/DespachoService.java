package com.hospital.backend.service;

import com.hospital.backend.dao.RecetaDAO;
import java.sql.SQLException;

public class DespachoService {
    private RecetaDAO recetaDAO;

    public DespachoService() {
        this.recetaDAO = new RecetaDAO();
    }

    public boolean cambiarEstado(String recetaId, String nuevoEstado) throws SQLException {
        if (recetaId == null || recetaId.trim().isEmpty()) {
            throw new IllegalArgumentException("El ID de la receta no puede estar vacío");
        }

        if (!validarEstado(nuevoEstado)) {
            throw new IllegalArgumentException("Estado inválido: " + nuevoEstado);
        }

        return recetaDAO.cambiarEstado(recetaId, nuevoEstado);
    }

    private boolean validarEstado(String estado) {
        return estado != null && (
                estado.equals("CONFECCIONADA") ||
                        estado.equals("PROCESO") ||
                        estado.equals("LISTA") ||
                        estado.equals("ENTREGADA")
        );
    }
}
