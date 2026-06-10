package com.hospital.frontend.controller;

import com.google.gson.JsonObject;
import com.hospital.frontend.proxy.ServiceProxy;
import com.hospital.frontend.view.LoginView;
import com.hospital.frontend.view.ConfiguracionView;
import javax.swing.JOptionPane;

public class LoginController {
    private ServiceProxy proxy;
    private LoginView loginView;
    private JsonObject usuarioActual;

    public LoginController() {
        this.proxy = ServiceProxy.getInstance();

        if (!proxy.isConnected()) {
            ConfiguracionView configView = new ConfiguracionView(this);
            configView.mostrar();
        } else {
            this.loginView = new LoginView(this);
        }
    }

    public boolean conectarServidor(String host, int port) {
        try {
            boolean connected = proxy.connect(host, port);
            if (connected) {
                this.loginView = new LoginView(this);
                return true;
            }
            return false;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null,
                    "Error conectando al servidor: " + e.getMessage(),
                    "Error de Conexión",
                    JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    public boolean autenticar(String id, String clave) {
        try {
            JsonObject response = proxy.login(id, clave);

            if (response.get("success").getAsBoolean()) {
                usuarioActual = response.getAsJsonObject("usuario");
                return true;
            } else {
                String message = response.has("message") ?
                        response.get("message").getAsString() :
                        "Credenciales incorrectas";
                JOptionPane.showMessageDialog(null, message);
                return false;
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null,
                    "Error durante autenticación: " + e.getMessage());
            return false;
        }
    }

    public boolean cambiarClave(String id, String claveActual, String claveNueva) {
        try {
            JsonObject response = proxy.cambiarClave(id, claveActual, claveNueva);
            return response.get("success").getAsBoolean();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null,
                    "Error cambiando clave: " + e.getMessage());
            return false;
        }
    }

    public void mostrarVentana() {
        if (loginView != null) {
            loginView.mostrar();
        }
    }

    public JsonObject getUsuarioActual() {
        return usuarioActual;
    }

    public ServiceProxy getProxy() {
        return proxy;
    }
}
