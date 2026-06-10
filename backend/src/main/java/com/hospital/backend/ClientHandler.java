package com.hospital.backend;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonArray;
import com.hospital.backend.service.*;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ClientHandler implements Runnable {
    private Socket socket;
    private Server server;
    private BufferedReader in;
    private PrintWriter out;
    private Gson gson;
    private boolean authenticated;
    private String userId;
    private String userName;

    private AuthService authService;
    private MedicoService medicoService;
    private FarmaceuticoService farmaceuticoService;
    private PacienteService pacienteService;
    private MedicamentoService medicamentoService;
    private RecetaService recetaService;
    private DespachoService despachoService;
    private DashboardService dashboardService;
    private MensajeService mensajeService;

    public ClientHandler(Socket socket, Server server) {
        this.socket = socket;
        this.server = server;
        this.gson = new Gson();
        this.authenticated = false;

        this.authService = new AuthService();
        this.medicoService = new MedicoService();
        this.farmaceuticoService = new FarmaceuticoService();
        this.pacienteService = new PacienteService();
        this.medicamentoService = new MedicamentoService();
        this.recetaService = new RecetaService();
        this.despachoService = new DespachoService();
        this.dashboardService = new DashboardService();
        this.mensajeService = new MensajeService();
    }

    @Override
    public void run() {
        try {
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);

            String requestLine;
            while ((requestLine = in.readLine()) != null) {
                try {
                    JsonObject request = gson.fromJson(requestLine, JsonObject.class);
                    String action = request.get("action").getAsString();
                    JsonObject data = request.has("data") ? request.getAsJsonObject("data") : new JsonObject();

                    JsonObject response = processRequest(action, data);
                    out.println(gson.toJson(response));
                } catch (Exception e) {
                    JsonObject error = new JsonObject();
                    error.addProperty("success", false);
                    error.addProperty("message", "Error procesando solicitud: " + e.getMessage());
                    out.println(gson.toJson(error));
                    e.printStackTrace();
                }
            }
        } catch (IOException e) {
            System.err.println("Error en comunicación con cliente: " + e.getMessage());
        } finally {
            close();
        }
    }

    private JsonObject processRequest(String action, JsonObject data) {
        JsonObject response = new JsonObject();

        try {
            switch (action) {
                case "LOGIN":
                    return handleLogin(data);
                case "LOGOUT":
                    return handleLogout(data);
                case "CAMBIAR_CLAVE":
                    return handleCambiarClave(data);
                case "BUSCAR_MEDICOS":
                    return handleBuscarMedicos(data);
                case "CREAR_MEDICO":
                    return handleCrearMedico(data);
                case "ACTUALIZAR_MEDICO":
                    return handleActualizarMedico(data);
                case "ELIMINAR_MEDICO":
                    return handleEliminarMedico(data);
                case "BUSCAR_FARMACEUTICOS":
                    return handleBuscarFarmaceuticos(data);
                case "CREAR_FARMACEUTICO":
                    return handleCrearFarmaceutico(data);
                case "ACTUALIZAR_FARMACEUTICO":
                    return handleActualizarFarmaceutico(data);
                case "ELIMINAR_FARMACEUTICO":
                    return handleEliminarFarmaceutico(data);
                case "BUSCAR_PACIENTES":
                    return handleBuscarPacientes(data);
                case "CREAR_PACIENTE":
                    return handleCrearPaciente(data);
                case "ACTUALIZAR_PACIENTE":
                    return handleActualizarPaciente(data);
                case "ELIMINAR_PACIENTE":
                    return handleEliminarPaciente(data);
                case "BUSCAR_MEDICAMENTOS":
                    return handleBuscarMedicamentos(data);
                case "CREAR_MEDICAMENTO":
                    return handleCrearMedicamento(data);
                case "ACTUALIZAR_MEDICAMENTO":
                    return handleActualizarMedicamento(data);
                case "ELIMINAR_MEDICAMENTO":
                    return handleEliminarMedicamento(data);
                case "CREAR_RECETA":
                    return handleCrearReceta(data);
                case "BUSCAR_RECETAS":
                    return handleBuscarRecetas(data);
                case "OBTENER_RECETAS_POR_ESTADO":
                    return handleObtenerRecetasPorEstado(data);
                case "CAMBIAR_ESTADO_RECETA":
                    return handleCambiarEstadoReceta(data);
                case "OBTENER_DASHBOARD":
                    return handleObtenerDashboard(data);
                case "GET_USUARIOS_ACTIVOS":
                    return handleGetUsuariosActivos();
                case "ENVIAR_MENSAJE":
                    return handleEnviarMensaje(data);
                case "OBTENER_MENSAJES":
                    return handleObtenerMensajes(data);
                default:
                    response.addProperty("success", false);
                    response.addProperty("message", "Acción no reconocida: " + action);
            }
        } catch (Exception e) {
            response.addProperty("success", false);
            response.addProperty("message", "Error: " + e.getMessage());
            e.printStackTrace();
        }

        return response;
    }

    private JsonObject handleLogin(JsonObject data) {
        JsonObject response = new JsonObject();
        try {
            String id = data.get("id").getAsString();
            String clave = data.get("clave").getAsString();

            JsonObject usuario = authService.login(id, clave);
            if (usuario != null) {
                authenticated = true;
                userId = id;
                userName = usuario.get("nombre").getAsString();

                response.addProperty("success", true);
                response.add("usuario", usuario);

                JsonObject notification = new JsonObject();
                notification.addProperty("type", "USER_LOGIN");
                notification.addProperty("userId", userId);
                notification.addProperty("userName", userName);
                server.broadcast(gson.toJson(notification), this);
            } else {
                response.addProperty("success", false);
                response.addProperty("message", "Credenciales incorrectas");
            }
        } catch (Exception e) {
            response.addProperty("success", false);
            response.addProperty("message", e.getMessage());
        }
        return response;
    }

    private JsonObject handleLogout(JsonObject data) {
        JsonObject response = new JsonObject();
        try {
            if (authenticated) {
                JsonObject notification = new JsonObject();
                notification.addProperty("type", "USER_LOGOUT");
                notification.addProperty("userId", userId);
                notification.addProperty("userName", userName);
                server.broadcast(gson.toJson(notification), this);

                authenticated = false;
                userId = null;
                userName = null;
            }
            response.addProperty("success", true);
        } catch (Exception e) {
            response.addProperty("success", false);
            response.addProperty("message", e.getMessage());
        }
        return response;
    }

    private JsonObject handleCambiarClave(JsonObject data) {
        JsonObject response = new JsonObject();
        try {
            String id = data.get("id").getAsString();
            String claveActual = data.get("claveActual").getAsString();
            String claveNueva = data.get("claveNueva").getAsString();

            boolean success = authService.cambiarClave(id, claveActual, claveNueva);
            response.addProperty("success", success);
            if (!success) {
                response.addProperty("message", "No se pudo cambiar la clave");
            }
        } catch (Exception e) {
            response.addProperty("success", false);
            response.addProperty("message", e.getMessage());
        }
        return response;
    }

    private JsonObject handleBuscarMedicos(JsonObject data) {
        JsonObject response = new JsonObject();
        try {
            String criterio = data.has("criterio") ? data.get("criterio").getAsString() : "";
            response.addProperty("success", true);
            response.add("data", medicoService.buscar(criterio));
        } catch (Exception e) {
            response.addProperty("success", false);
            response.addProperty("message", e.getMessage());
        }
        return response;
    }

    private JsonObject handleCrearMedico(JsonObject data) {
        JsonObject response = new JsonObject();
        try {
            boolean success = medicoService.crear(data);
            response.addProperty("success", success);
        } catch (Exception e) {
            response.addProperty("success", false);
            response.addProperty("message", e.getMessage());
        }
        return response;
    }

    private JsonObject handleActualizarMedico(JsonObject data) {
        JsonObject response = new JsonObject();
        try {
            boolean success = medicoService.actualizar(data);
            response.addProperty("success", success);
        } catch (Exception e) {
            response.addProperty("success", false);
            response.addProperty("message", e.getMessage());
        }
        return response;
    }

    private JsonObject handleEliminarMedico(JsonObject data) {
        JsonObject response = new JsonObject();
        try {
            String id = data.get("id").getAsString();
            boolean success = medicoService.eliminar(id);
            response.addProperty("success", success);
        } catch (Exception e) {
            response.addProperty("success", false);
            response.addProperty("message", e.getMessage());
        }
        return response;
    }

    private JsonObject handleBuscarFarmaceuticos(JsonObject data) {
        JsonObject response = new JsonObject();
        try {
            String criterio = data.has("criterio") ? data.get("criterio").getAsString() : "";
            response.addProperty("success", true);
            response.add("data", farmaceuticoService.buscar(criterio));
        } catch (Exception e) {
            response.addProperty("success", false);
            response.addProperty("message", e.getMessage());
        }
        return response;
    }

    private JsonObject handleCrearFarmaceutico(JsonObject data) {
        JsonObject response = new JsonObject();
        try {
            boolean success = farmaceuticoService.crear(data);
            response.addProperty("success", success);
        } catch (Exception e) {
            response.addProperty("success", false);
            response.addProperty("message", e.getMessage());
        }
        return response;
    }

    private JsonObject handleActualizarFarmaceutico(JsonObject data) {
        JsonObject response = new JsonObject();
        try {
            boolean success = farmaceuticoService.actualizar(data);
            response.addProperty("success", success);
        } catch (Exception e) {
            response.addProperty("success", false);
            response.addProperty("message", e.getMessage());
        }
        return response;
    }

    private JsonObject handleEliminarFarmaceutico(JsonObject data) {
        JsonObject response = new JsonObject();
        try {
            String id = data.get("id").getAsString();
            boolean success = farmaceuticoService.eliminar(id);
            response.addProperty("success", success);
        } catch (Exception e) {
            response.addProperty("success", false);
            response.addProperty("message", e.getMessage());
        }
        return response;
    }

    private JsonObject handleBuscarPacientes(JsonObject data) {
        JsonObject response = new JsonObject();
        try {
            String criterio = data.has("criterio") ? data.get("criterio").getAsString() : "";
            response.addProperty("success", true);
            response.add("data", pacienteService.buscar(criterio));
        } catch (Exception e) {
            response.addProperty("success", false);
            response.addProperty("message", e.getMessage());
        }
        return response;
    }

    private JsonObject handleCrearPaciente(JsonObject data) {
        JsonObject response = new JsonObject();
        try {
            boolean success = pacienteService.crear(data);
            response.addProperty("success", success);
        } catch (Exception e) {
            response.addProperty("success", false);
            response.addProperty("message", e.getMessage());
        }
        return response;
    }

    private JsonObject handleActualizarPaciente(JsonObject data) {
        JsonObject response = new JsonObject();
        try {
            boolean success = pacienteService.actualizar(data);
            response.addProperty("success", success);
        } catch (Exception e) {
            response.addProperty("success", false);
            response.addProperty("message", e.getMessage());
        }
        return response;
    }

    private JsonObject handleEliminarPaciente(JsonObject data) {
        JsonObject response = new JsonObject();
        try {
            String id = data.get("id").getAsString();
            boolean success = pacienteService.eliminar(id);
            response.addProperty("success", success);
        } catch (Exception e) {
            response.addProperty("success", false);
            response.addProperty("message", e.getMessage());
        }
        return response;
    }

    private JsonObject handleBuscarMedicamentos(JsonObject data) {
        JsonObject response = new JsonObject();
        try {
            String criterio = data.has("criterio") ? data.get("criterio").getAsString() : "";
            response.addProperty("success", true);
            response.add("data", medicamentoService.buscar(criterio));
        } catch (Exception e) {
            response.addProperty("success", false);
            response.addProperty("message", e.getMessage());
        }
        return response;
    }

    private JsonObject handleCrearMedicamento(JsonObject data) {
        JsonObject response = new JsonObject();
        try {
            boolean success = medicamentoService.crear(data);
            response.addProperty("success", success);
        } catch (Exception e) {
            response.addProperty("success", false);
            response.addProperty("message", e.getMessage());
        }
        return response;
    }

    private JsonObject handleActualizarMedicamento(JsonObject data) {
        JsonObject response = new JsonObject();
        try {
            boolean success = medicamentoService.actualizar(data);
            response.addProperty("success", success);
        } catch (Exception e) {
            response.addProperty("success", false);
            response.addProperty("message", e.getMessage());
        }
        return response;
    }

    private JsonObject handleEliminarMedicamento(JsonObject data) {
        JsonObject response = new JsonObject();
        try {
            String codigo = data.get("codigo").getAsString();
            boolean success = medicamentoService.eliminar(codigo);
            response.addProperty("success", success);
        } catch (Exception e) {
            response.addProperty("success", false);
            response.addProperty("message", e.getMessage());
        }
        return response;
    }

    private JsonObject handleCrearReceta(JsonObject data) {
        JsonObject response = new JsonObject();
        try {
            String recetaId = recetaService.crear(data);
            response.addProperty("success", true);
            response.addProperty("recetaId", recetaId);
        } catch (Exception e) {
            response.addProperty("success", false);
            response.addProperty("message", e.getMessage());
        }
        return response;
    }

    private JsonObject handleBuscarRecetas(JsonObject data) {
        JsonObject response = new JsonObject();
        try {
            String criterio = data.has("criterio") ? data.get("criterio").getAsString() : "";
            response.addProperty("success", true);
            response.add("data", recetaService.buscar(criterio));
        } catch (Exception e) {
            response.addProperty("success", false);
            response.addProperty("message", e.getMessage());
        }
        return response;
    }

    private JsonObject handleObtenerRecetasPorEstado(JsonObject data) {
        JsonObject response = new JsonObject();
        try {
            String estado = data.get("estado").getAsString();
            response.addProperty("success", true);
            response.add("data", recetaService.obtenerPorEstado(estado));
        } catch (Exception e) {
            response.addProperty("success", false);
            response.addProperty("message", e.getMessage());
        }
        return response;
    }

    private JsonObject handleCambiarEstadoReceta(JsonObject data) {
        JsonObject response = new JsonObject();
        try {
            String recetaId = data.get("recetaId").getAsString();
            String nuevoEstado = data.get("nuevoEstado").getAsString();
            boolean success = despachoService.cambiarEstado(recetaId, nuevoEstado);
            response.addProperty("success", success);
        } catch (Exception e) {
            response.addProperty("success", false);
            response.addProperty("message", e.getMessage());
        }
        return response;
    }

    private JsonObject handleObtenerDashboard(JsonObject data) {
        JsonObject response = new JsonObject();
        try {
            String medicamentoId = data.has("medicamentoId") ? data.get("medicamentoId").getAsString() : null;
            String fechaInicio = data.has("fechaInicio") ? data.get("fechaInicio").getAsString() : null;
            String fechaFin = data.has("fechaFin") ? data.get("fechaFin").getAsString() : null;

            response.addProperty("success", true);
            response.add("data", dashboardService.obtenerDatos(medicamentoId, fechaInicio, fechaFin));
        } catch (Exception e) {
            response.addProperty("success", false);
            response.addProperty("message", e.getMessage());
        }
        return response;
    }

    private JsonObject handleGetUsuariosActivos() {
        JsonObject response = new JsonObject();
        try {
            response.addProperty("success", true);
            response.add("usuarios", gson.toJsonTree(server.getActiveUsers()));
        } catch (Exception e) {
            response.addProperty("success", false);
            response.addProperty("message", e.getMessage());
        }
        return response;
    }

    private JsonObject handleEnviarMensaje(JsonObject data) {
        JsonObject response = new JsonObject();
        try {
            String destinatario = data.get("destinatario").getAsString();
            String mensaje = data.get("mensaje").getAsString();

            boolean success = mensajeService.enviarMensaje(userId, destinatario, mensaje);
            response.addProperty("success", success);

            if (success) {
                // Notificar al destinatario
                JsonObject notification = new JsonObject();
                notification.addProperty("type", "NUEVO_MENSAJE");
                notification.addProperty("remitente", userId);
                notification.addProperty("remitenteNombre", userName);
                server.sendToUser(destinatario, gson.toJson(notification));
            }
        } catch (Exception e) {
            response.addProperty("success", false);
            response.addProperty("message", e.getMessage());
        }
        return response;
    }

    private JsonObject handleObtenerMensajes(JsonObject data) {
        JsonObject response = new JsonObject();
        try {
            String remitente = data.get("remitente").getAsString();
            response.addProperty("success", true);
            response.add("mensajes", mensajeService.obtenerMensajes(userId, remitente));
        } catch (Exception e) {
            response.addProperty("success", false);
            response.addProperty("message", e.getMessage());
        }
        return response;
    }

    public void sendNotification(String notification) {
        if (out != null) {
            out.println(notification);
        }
    }

    public boolean isAuthenticated() {
        return authenticated;
    }

    public String getUserId() {
        return userId;
    }

    public String getUserName() {
        return userName;
    }

    public void close() {
        try {
            if (authenticated) {
                handleLogout(new JsonObject());
            }
            if (in != null) in.close();
            if (out != null) out.close();
            if (socket != null) socket.close();
            server.removeClient(this);
        } catch (IOException e) {
            System.err.println("Error cerrando cliente: " + e.getMessage());
        }
    }
}
