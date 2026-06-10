package com.hospital.frontend.proxy;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.io.*;
import java.net.Socket;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

public class ServiceProxy {
    private static ServiceProxy instance;
    private String serverHost;
    private int serverPort;
    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;
    private Gson gson;
    private NotificationListener notificationListener;
    private Thread listenerThread;
    private boolean connected;
    private BlockingQueue<JsonObject> responseQueue;

    private ServiceProxy() {
        this.gson = new Gson();
        this.connected = false;
        this.responseQueue = new LinkedBlockingQueue<>();
    }

    public static ServiceProxy getInstance() {
        if (instance == null) {
            instance = new ServiceProxy();
        }
        return instance;
    }

    public boolean connect(String host, int port) throws IOException {
        this.serverHost = host;
        this.serverPort = port;

        socket = new Socket(host, port);
        in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        out = new PrintWriter(socket.getOutputStream(), true);
        connected = true;

        startListener();

        return true;
    }

    public void disconnect() {
        connected = false;
        try {
            if (listenerThread != null) {
                listenerThread.interrupt();
            }
            if (in != null) in.close();
            if (out != null) out.close();
            if (socket != null) socket.close();
        } catch (IOException e) {
            System.err.println("Error desconectando: " + e.getMessage());
        }
    }

    private void startListener() {
        listenerThread = new Thread(() -> {
            try {
                while (connected && !Thread.currentThread().isInterrupted()) {
                    String line = in.readLine();
                    if (line != null) {
                        JsonObject message = gson.fromJson(line, JsonObject.class);

                        if (message.has("type")) {
                            if (notificationListener != null) {
                                javax.swing.SwingUtilities.invokeLater(() ->
                                        notificationListener.onNotification(message)
                                );
                            }
                        } else {
                            responseQueue.offer(message);
                        }
                    }
                }
            } catch (IOException e) {
                if (connected) {
                    System.err.println("Error en listener: " + e.getMessage());
                }
            }
        });
        listenerThread.setDaemon(true);
        listenerThread.start();
    }

    public void setNotificationListener(NotificationListener listener) {
        this.notificationListener = listener;
    }

    private JsonObject sendRequest(String action, JsonObject data) throws IOException {
        if (!connected) {
            throw new IOException("No hay conexión con el servidor");
        }

        JsonObject request = new JsonObject();
        request.addProperty("action", action);
        if (data != null) {
            request.add("data", data);
        }


        synchronized (out) {
            out.println(gson.toJson(request));
            out.flush();
        }


        try {
            JsonObject response = responseQueue.poll(10, TimeUnit.SECONDS);
            if (response == null) {
                throw new IOException("Timeout esperando respuesta del servidor");
            }
            return response;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("Interrumpido esperando respuesta");
        }
    }


    public JsonObject login(String id, String clave) throws IOException {
        JsonObject data = new JsonObject();
        data.addProperty("id", id);
        data.addProperty("clave", clave);
        return sendRequest("LOGIN", data);
    }

    public JsonObject logout() throws IOException {
        return sendRequest("LOGOUT", new JsonObject());
    }

    public JsonObject cambiarClave(String id, String claveActual, String claveNueva) throws IOException {
        JsonObject data = new JsonObject();
        data.addProperty("id", id);
        data.addProperty("claveActual", claveActual);
        data.addProperty("claveNueva", claveNueva);
        return sendRequest("CAMBIAR_CLAVE", data);
    }


    public JsonObject buscarMedicos(String criterio) throws IOException {
        JsonObject data = new JsonObject();
        data.addProperty("criterio", criterio);
        return sendRequest("BUSCAR_MEDICOS", data);
    }

    public JsonObject crearMedico(JsonObject medico) throws IOException {
        return sendRequest("CREAR_MEDICO", medico);
    }

    public JsonObject actualizarMedico(JsonObject medico) throws IOException {
        return sendRequest("ACTUALIZAR_MEDICO", medico);
    }

    public JsonObject eliminarMedico(String id) throws IOException {
        JsonObject data = new JsonObject();
        data.addProperty("id", id);
        return sendRequest("ELIMINAR_MEDICO", data);
    }


    public JsonObject buscarFarmaceuticos(String criterio) throws IOException {
        JsonObject data = new JsonObject();
        data.addProperty("criterio", criterio);
        return sendRequest("BUSCAR_FARMACEUTICOS", data);
    }

    public JsonObject crearFarmaceutico(JsonObject farmaceutico) throws IOException {
        return sendRequest("CREAR_FARMACEUTICO", farmaceutico);
    }

    public JsonObject actualizarFarmaceutico(JsonObject farmaceutico) throws IOException {
        return sendRequest("ACTUALIZAR_FARMACEUTICO", farmaceutico);
    }

    public JsonObject eliminarFarmaceutico(String id) throws IOException {
        JsonObject data = new JsonObject();
        data.addProperty("id", id);
        return sendRequest("ELIMINAR_FARMACEUTICO", data);
    }


    public JsonObject buscarPacientes(String criterio) throws IOException {
        JsonObject data = new JsonObject();
        data.addProperty("criterio", criterio);
        return sendRequest("BUSCAR_PACIENTES", data);
    }

    public JsonObject crearPaciente(JsonObject paciente) throws IOException {
        return sendRequest("CREAR_PACIENTE", paciente);
    }

    public JsonObject actualizarPaciente(JsonObject paciente) throws IOException {
        return sendRequest("ACTUALIZAR_PACIENTE", paciente);
    }

    public JsonObject eliminarPaciente(String id) throws IOException {
        JsonObject data = new JsonObject();
        data.addProperty("id", id);
        return sendRequest("ELIMINAR_PACIENTE", data);
    }


    public JsonObject buscarMedicamentos(String criterio) throws IOException {
        JsonObject data = new JsonObject();
        data.addProperty("criterio", criterio);
        return sendRequest("BUSCAR_MEDICAMENTOS", data);
    }

    public JsonObject crearMedicamento(JsonObject medicamento) throws IOException {
        return sendRequest("CREAR_MEDICAMENTO", medicamento);
    }

    public JsonObject actualizarMedicamento(JsonObject medicamento) throws IOException {
        return sendRequest("ACTUALIZAR_MEDICAMENTO", medicamento);
    }

    public JsonObject eliminarMedicamento(String codigo) throws IOException {
        JsonObject data = new JsonObject();
        data.addProperty("codigo", codigo);
        return sendRequest("ELIMINAR_MEDICAMENTO", data);
    }


    public JsonObject crearReceta(JsonObject receta) throws IOException {
        return sendRequest("CREAR_RECETA", receta);
    }

    public JsonObject buscarRecetas(String criterio) throws IOException {
        JsonObject data = new JsonObject();
        data.addProperty("criterio", criterio);
        return sendRequest("BUSCAR_RECETAS", data);
    }

    public JsonObject obtenerRecetasPorEstado(String estado) throws IOException {
        JsonObject data = new JsonObject();
        data.addProperty("estado", estado);
        return sendRequest("OBTENER_RECETAS_POR_ESTADO", data);
    }

    public JsonObject cambiarEstadoReceta(String recetaId, String nuevoEstado) throws IOException {
        JsonObject data = new JsonObject();
        data.addProperty("recetaId", recetaId);
        data.addProperty("nuevoEstado", nuevoEstado);
        return sendRequest("CAMBIAR_ESTADO_RECETA", data);
    }


    public JsonObject obtenerDashboard(String medicamentoId, String fechaInicio, String fechaFin) throws IOException {
        JsonObject data = new JsonObject();
        if (medicamentoId != null && !medicamentoId.isEmpty()) {
            data.addProperty("medicamentoId", medicamentoId);
        }
        if (fechaInicio != null && !fechaInicio.isEmpty()) {
            data.addProperty("fechaInicio", fechaInicio);
        }
        if (fechaFin != null && !fechaFin.isEmpty()) {
            data.addProperty("fechaFin", fechaFin);
        }
        return sendRequest("OBTENER_DASHBOARD", data);
    }


    public JsonObject getUsuariosActivos() throws IOException {
        return sendRequest("GET_USUARIOS_ACTIVOS", null);
    }

    public JsonObject enviarMensaje(String destinatario, String mensaje) throws IOException {
        JsonObject data = new JsonObject();
        data.addProperty("destinatario", destinatario);
        data.addProperty("mensaje", mensaje);
        return sendRequest("ENVIAR_MENSAJE", data);
    }

    public JsonObject obtenerMensajes(String remitente) throws IOException {
        JsonObject data = new JsonObject();
        data.addProperty("remitente", remitente);
        return sendRequest("OBTENER_MENSAJES", data);
    }

    public boolean isConnected() {
        return connected && socket != null && socket.isConnected() && !socket.isClosed();
    }
}