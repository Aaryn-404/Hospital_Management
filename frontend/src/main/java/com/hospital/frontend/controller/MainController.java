package com.hospital.frontend.controller;

import com.google.gson.JsonObject;
import com.hospital.frontend.proxy.ServiceProxy;
import com.hospital.frontend.view.MainView;
import javax.swing.JOptionPane;

public class MainController {
    private ServiceProxy proxy;
    private MainView mainView;
    private JsonObject usuarioActual;

    public MainController(ServiceProxy proxy, JsonObject usuarioActual) {
        this.proxy = proxy;
        this.usuarioActual = usuarioActual;
        this.mainView = new MainView(this);
    }

    public void mostrarVentanaPrincipal() {
        mainView.mostrar();
    }

    public void cerrarSesion() {
        try {
            proxy.logout();
            mainView.ocultar();
            new LoginController().mostrarVentana();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null,
                    "Error cerrando sesión: " + e.getMessage());
        }
    }

    public String getNombreUsuario() {
        return usuarioActual != null ? usuarioActual.get("nombre").getAsString() : "Usuario";
    }

    public String getTipoUsuario() {
        return usuarioActual != null ? usuarioActual.get("tipo").getAsString() : "Desconocido";
    }

    public boolean tienePermiso(String funcionalidad) {
        String tipo = getTipoUsuario();

        switch (funcionalidad) {
            case "GESTION_MEDICOS":
            case "GESTION_FARMACEUTICOS":
            case "GESTION_PACIENTES":
            case "GESTION_MEDICAMENTOS":
                return "ADMIN".equals(tipo);
            case "PRESCRIPCION":
                return "MEDICO".equals(tipo);
            case "DESPACHO":
                return "FARMACEUTA".equals(tipo);
            case "DASHBOARD":
            case "HISTORICO":
                return true;
            default:
                return false;
        }
    }

    public ServiceProxy getProxy() {
        return proxy;
    }

    public JsonObject getUsuarioActual() {
        return usuarioActual;
    }
}
