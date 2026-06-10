package com.hospital.frontend.view;

import com.hospital.frontend.controller.MainController;
import com.hospital.frontend.proxy.ServiceProxy;
import com.hospital.frontend.proxy.NotificationListener;
import com.google.gson.JsonObject;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.*;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;

public class MainView extends JFrame implements NotificationListener {
    private MainController controller;
    private ServiceProxy proxy;
    private JMenuBar menuBar;
    private JLabel lblUsuario;
    private JPanel panelContenido;
    private JPanel panelUsuariosActivos;
    private CardLayout cardLayout;
    private DefaultListModel<String> modeloUsuarios;
    private JList<String> listaUsuarios;
    private Map<String, String> usuariosActivosMap;

    public MainView(MainController controller) {
        this.controller = controller;
        this.proxy = controller.getProxy();
        this.usuariosActivosMap = new HashMap<>();

        proxy.setNotificationListener(this);

        inicializarComponentes();
        cargarUsuariosActivos();
    }

    private void inicializarComponentes() {
        setTitle("Sistema Hospital - Principal");
        setSize(1200, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel panelSuperior = new JPanel(new BorderLayout());
        panelSuperior.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panelSuperior.setBackground(new Color(240, 240, 240));

        lblUsuario = new JLabel("Usuario: " + controller.getNombreUsuario() +
                " (" + controller.getTipoUsuario() + ")");
        lblUsuario.setFont(new Font("Arial", Font.BOLD, 14));
        panelSuperior.add(lblUsuario, BorderLayout.WEST);

        JButton btnLogout = new JButton("Cerrar Sesión");
        btnLogout.addActionListener(e -> controller.cerrarSesion());
        panelSuperior.add(btnLogout, BorderLayout.EAST);

        add(panelSuperior, BorderLayout.NORTH);

        cardLayout = new CardLayout();
        panelContenido = new JPanel(cardLayout);

        panelUsuariosActivos = crearPanelUsuariosActivos();

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                panelContenido,
                panelUsuariosActivos);
        splitPane.setDividerLocation(950);
        splitPane.setResizeWeight(0.8);

        add(splitPane, BorderLayout.CENTER);

        inicializarVistas();
        crearMenuConPermisos();
        mostrarDashboard();
    }

    private JPanel crearPanelUsuariosActivos() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Usuarios Activos"));
        panel.setPreferredSize(new Dimension(250, 0));

        modeloUsuarios = new DefaultListModel<>();
        listaUsuarios = new JList<>(modeloUsuarios);
        listaUsuarios.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollUsuarios = new JScrollPane(listaUsuarios);

        JPanel panelBotones = new JPanel(new GridLayout(2, 1, 5, 5));

        JButton btnEnviarMensaje = new JButton("Enviar Mensaje");
        btnEnviarMensaje.addActionListener(e -> enviarMensaje());

        JButton btnRecibirMensajes = new JButton("Recibir Mensajes");
        btnRecibirMensajes.addActionListener(e -> recibirMensajes());

        panelBotones.add(btnEnviarMensaje);
        panelBotones.add(btnRecibirMensajes);

        panel.add(scrollUsuarios, BorderLayout.CENTER);
        panel.add(panelBotones, BorderLayout.SOUTH);

        return panel;
    }

    private void cargarUsuariosActivos() {
        try {
            JsonObject response = proxy.getUsuariosActivos();
            if (response.get("success").getAsBoolean()) {
                actualizarListaUsuarios(response.getAsJsonArray("usuarios"));
            }
        } catch (Exception e) {
            System.err.println("Error cargando usuarios activos: " + e.getMessage());
        }
    }

    private void actualizarListaUsuarios(JsonArray usuarios) {
        SwingUtilities.invokeLater(() -> {
            modeloUsuarios.clear();
            usuariosActivosMap.clear();

            for (JsonElement element : usuarios) {
                String[] partes = element.getAsString().split(":");
                if (partes.length == 2) {
                    String userId = partes[0];
                    String userName = partes[1];

                    if (!userId.equals(controller.getUsuarioActual().get("id").getAsString())) {
                        usuariosActivosMap.put(userName, userId);
                        modeloUsuarios.addElement(userName);
                    }
                }
            }
        });
    }

    @Override
    public void onNotification(JsonObject notification) {
        String type = notification.get("type").getAsString();

        SwingUtilities.invokeLater(() -> {
            switch (type) {
                case "USER_LOGIN":
                    String userIdLogin = notification.get("userId").getAsString();
                    String userNameLogin = notification.get("userName").getAsString();

                    if (!userIdLogin.equals(controller.getUsuarioActual().get("id").getAsString())) {
                        if (!usuariosActivosMap.containsValue(userIdLogin)) {
                            usuariosActivosMap.put(userNameLogin, userIdLogin);
                            modeloUsuarios.addElement(userNameLogin);
                        }
                    }
                    break;

                case "USER_LOGOUT":
                    String userIdLogout = notification.get("userId").getAsString();
                    String userNameLogout = notification.get("userName").getAsString();

                    usuariosActivosMap.remove(userNameLogout);
                    modeloUsuarios.removeElement(userNameLogout);
                    break;

                case "NUEVO_MENSAJE":
                    String remitente = notification.get("remitenteNombre").getAsString();
                    JOptionPane.showMessageDialog(this,
                            "Nuevo mensaje de: " + remitente,
                            "Notificación",
                            JOptionPane.INFORMATION_MESSAGE);
                    break;
            }
        });
    }

    private void enviarMensaje() {
        String usuarioSeleccionado = listaUsuarios.getSelectedValue();
        if (usuarioSeleccionado == null) {
            JOptionPane.showMessageDialog(this, "Seleccione un usuario de la lista");
            return;
        }

        String mensaje = JOptionPane.showInputDialog(this,
                "Ingrese el mensaje para " + usuarioSeleccionado + ":");

        if (mensaje != null && !mensaje.trim().isEmpty()) {
            try {
                String destinatarioId = usuariosActivosMap.get(usuarioSeleccionado);
                JsonObject response = proxy.enviarMensaje(destinatarioId, mensaje);

                if (response.get("success").getAsBoolean()) {
                    JOptionPane.showMessageDialog(this, "Mensaje enviado exitosamente");
                } else {
                    JOptionPane.showMessageDialog(this, "Error enviando mensaje");
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                        "Error: " + e.getMessage());
            }
        }
    }

    private void recibirMensajes() {
        String usuarioSeleccionado = listaUsuarios.getSelectedValue();
        if (usuarioSeleccionado == null) {
            JOptionPane.showMessageDialog(this, "Seleccione un usuario de la lista");
            return;
        }

        try {
            String remitenteId = usuariosActivosMap.get(usuarioSeleccionado);
            JsonObject response = proxy.obtenerMensajes(remitenteId);

            if (response.get("success").getAsBoolean()) {
                JsonArray mensajes = response.getAsJsonArray("mensajes");

                if (mensajes.size() == 0) {
                    JOptionPane.showMessageDialog(this, "No hay mensajes de " + usuarioSeleccionado);
                    return;
                }

                MensajesView mensajesView = new MensajesView(this, usuarioSeleccionado, mensajes);
                mensajesView.mostrar();
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    private void crearMenuConPermisos() {
        menuBar = new JMenuBar();

        JButton btnDashboard = new JButton("Dashboard");
        JButton btnHistorico = new JButton("Histórico");

        btnDashboard.addActionListener(e -> mostrarDashboard());
        btnHistorico.addActionListener(e -> mostrarHistorico());

        if (controller.tienePermiso("GESTION_MEDICOS")) {
            JButton btnMedicos = new JButton("Médicos");
            btnMedicos.addActionListener(e -> mostrarMedicos());
            menuBar.add(btnMedicos);
        }

        if (controller.tienePermiso("GESTION_FARMACEUTICOS")) {
            JButton btnFarmaceuticos = new JButton("Farmacéuticos");
            btnFarmaceuticos.addActionListener(e -> mostrarFarmaceuticos());
            menuBar.add(btnFarmaceuticos);
        }

        if (controller.tienePermiso("GESTION_PACIENTES")) {
            JButton btnPacientes = new JButton("Pacientes");
            btnPacientes.addActionListener(e -> mostrarPacientes());
            menuBar.add(btnPacientes);
        }

        if (controller.tienePermiso("GESTION_MEDICAMENTOS")) {
            JButton btnMedicamentos = new JButton("Medicamentos");
            btnMedicamentos.addActionListener(e -> mostrarMedicamentos());
            menuBar.add(btnMedicamentos);
        }

        if (controller.tienePermiso("PRESCRIPCION")) {
            JButton btnPrescripcion = new JButton("Prescripción");
            btnPrescripcion.addActionListener(e -> mostrarPrescripcion());
            menuBar.add(btnPrescripcion);
        }

        if (controller.tienePermiso("DESPACHO")) {
            JButton btnDespacho = new JButton("Despacho");
            btnDespacho.addActionListener(e -> mostrarDespacho());
            menuBar.add(btnDespacho);
        }

        menuBar.add(Box.createHorizontalGlue());
        menuBar.add(btnDashboard);
        menuBar.add(btnHistorico);

        setJMenuBar(menuBar);
    }

    private void inicializarVistas() {
        panelContenido.add(crearPanelDashboard(), "dashboard");
        panelContenido.add(crearPanelMedicos(), "medicos");
        panelContenido.add(crearPanelFarmaceuticos(), "farmaceuticos");
        panelContenido.add(crearPanelPacientes(), "pacientes");
        panelContenido.add(crearPanelMedicamentos(), "medicamentos");
    }

    private JPanel crearPanelDashboard() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel titulo = new JLabel("Dashboard - Estadísticas del Sistema", SwingConstants.CENTER);
        titulo.setFont(new Font("Arial", Font.BOLD, 16));
        panel.add(titulo, BorderLayout.NORTH);

        JPanel panelControles = new JPanel(new GridLayout(2, 4, 10, 10));
        panelControles.setBorder(BorderFactory.createTitledBorder("Filtros"));

        JComboBox<String> comboMedicamentos = new JComboBox<>();
        comboMedicamentos.addItem("Todos los medicamentos");
        cargarMedicamentosCombo(comboMedicamentos);

        JSpinner spinnerInicio = new JSpinner(new SpinnerDateModel());
        JSpinner.DateEditor editorInicio = new JSpinner.DateEditor(spinnerInicio, "MM/yyyy");
        spinnerInicio.setEditor(editorInicio);

        JSpinner spinnerFin = new JSpinner(new SpinnerDateModel());
        JSpinner.DateEditor editorFin = new JSpinner.DateEditor(spinnerFin, "MM/yyyy");
        spinnerFin.setEditor(editorFin);

        Calendar calendar = Calendar.getInstance();
        spinnerFin.setValue(calendar.getTime());
        calendar.add(Calendar.MONTH, -6);
        spinnerInicio.setValue(calendar.getTime());

        JButton btnActualizar = new JButton("Actualizar Gráficos");

        panelControles.add(new JLabel("Medicamento:"));
        panelControles.add(comboMedicamentos);
        panelControles.add(new JLabel("Fecha Inicio (MM/yyyy):"));
        panelControles.add(spinnerInicio);
        panelControles.add(new JLabel("Fecha Fin (MM/yyyy):"));
        panelControles.add(spinnerFin);
        panelControles.add(new JLabel(""));
        panelControles.add(btnActualizar);

        JPanel panelStats = new JPanel(new GridLayout(2, 2, 10, 10));
        panelStats.setBorder(BorderFactory.createTitledBorder("Estadísticas"));

        JLabel lblTotalRecetas = new JLabel("Total Recetas: 0");
        JLabel lblTotalMedicamentos = new JLabel("Total Medicamentos: 0");
        JLabel lblRecetasConfeccionadas = new JLabel("Recetas Confeccionadas: 0");
        JLabel lblRecetasEntregadas = new JLabel("Recetas Entregadas: 0");

        panelStats.add(lblTotalRecetas);
        panelStats.add(lblTotalMedicamentos);
        panelStats.add(lblRecetasConfeccionadas);
        panelStats.add(lblRecetasEntregadas);

        JPanel panelGraficos = new JPanel(new GridLayout(1, 2, 10, 10));

        DefaultCategoryDataset datasetLineas = new DefaultCategoryDataset();
        JFreeChart chartLineas = ChartFactory.createLineChart(
                "Medicamentos Prescritos por Mes",
                "Mes",
                "Cantidad",
                datasetLineas
        );

        DefaultPieDataset datasetPastel = new DefaultPieDataset();
        JFreeChart chartPastel = ChartFactory.createPieChart(
                "Recetas por Estado",
                datasetPastel,
                true,
                true,
                false
        );

        panelGraficos.add(new ChartPanel(chartLineas));
        panelGraficos.add(new ChartPanel(chartPastel));

        btnActualizar.addActionListener(e -> {
            try {
                String medicamentoSeleccionado = (String) comboMedicamentos.getSelectedItem();
                String medicamentoId = null;
                if (medicamentoSeleccionado != null && !medicamentoSeleccionado.equals("Todos los medicamentos")) {
                    medicamentoId = medicamentoSeleccionado.split(" - ")[0];
                }

                java.util.Date fechaInicioDate = (java.util.Date) spinnerInicio.getValue();
                java.util.Date fechaFinDate = (java.util.Date) spinnerFin.getValue();

                Calendar cal = Calendar.getInstance();
                cal.setTime(fechaInicioDate);
                String fechaInicio = String.format("%04d-%02d-01",
                        cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1);

                cal.setTime(fechaFinDate);
                cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH));
                String fechaFin = String.format("%04d-%02d-%02d",
                        cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1, cal.get(Calendar.DAY_OF_MONTH));

                JsonObject response = proxy.obtenerDashboard(medicamentoId, fechaInicio, fechaFin);

                if (response.get("success").getAsBoolean()) {
                    JsonObject data = response.getAsJsonObject("data");

                    lblTotalRecetas.setText("Total Recetas: " + data.get("totalRecetas").getAsInt());
                    lblTotalMedicamentos.setText("Total Medicamentos: " + data.get("totalMedicamentos").getAsInt());

                    JsonObject recetasPorEstado = data.getAsJsonObject("recetasPorEstado");
                    lblRecetasConfeccionadas.setText("Recetas Confeccionadas: " +
                            recetasPorEstado.get("CONFECCIONADA").getAsInt());
                    lblRecetasEntregadas.setText("Recetas Entregadas: " +
                            recetasPorEstado.get("ENTREGADA").getAsInt());

                    DefaultCategoryDataset newDatasetLineas = new DefaultCategoryDataset();
                    JsonArray medicamentosPorMes = data.getAsJsonArray("medicamentosPorMes");
                    for (JsonElement element : medicamentosPorMes) {
                        JsonObject dato = element.getAsJsonObject();
                        newDatasetLineas.addValue(
                                dato.get("total").getAsInt(),
                                "Medicamentos",
                                dato.get("mes").getAsString()
                        );
                    }

                    JFreeChart newChartLineas = ChartFactory.createLineChart(
                            "Medicamentos Prescritos por Mes" +
                                    (medicamentoId != null ? " - " + medicamentoId : ""),
                            "Mes",
                            "Cantidad",
                            newDatasetLineas
                    );

                    DefaultPieDataset newDatasetPastel = new DefaultPieDataset();
                    for (Map.Entry<String, JsonElement> entry : recetasPorEstado.entrySet()) {
                        int valor = entry.getValue().getAsInt();
                        if (valor > 0) {
                            newDatasetPastel.setValue(entry.getKey(), valor);
                        }
                    }

                    JFreeChart newChartPastel = ChartFactory.createPieChart(
                            "Recetas por Estado" +
                                    (medicamentoId != null ? " - " + medicamentoId : ""),
                            newDatasetPastel,
                            true,
                            true,
                            false
                    );

                    panelGraficos.removeAll();
                    panelGraficos.add(new ChartPanel(newChartLineas));
                    panelGraficos.add(new ChartPanel(newChartPastel));
                    panelGraficos.revalidate();
                    panelGraficos.repaint();
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(panel, "Error al actualizar gráficos: " + ex.getMessage());
                ex.printStackTrace();
            }
        });

        JPanel panelSuperior = new JPanel(new BorderLayout());
        panelSuperior.add(panelControles, BorderLayout.NORTH);
        panelSuperior.add(panelStats, BorderLayout.CENTER);

        panel.add(panelSuperior, BorderLayout.NORTH);
        panel.add(panelGraficos, BorderLayout.CENTER);

        btnActualizar.doClick();

        return panel;
    }

    private void cargarMedicamentosCombo(JComboBox<String> combo) {
        try {
            JsonObject response = proxy.buscarMedicamentos("");
            if (response.get("success").getAsBoolean()) {
                JsonArray medicamentos = response.getAsJsonArray("data");
                for (JsonElement element : medicamentos) {
                    JsonObject med = element.getAsJsonObject();
                    combo.addItem(med.get("codigo").getAsString() + " - " +
                            med.get("nombre").getAsString());
                }
            }
        } catch (Exception e) {
            System.err.println("Error cargando medicamentos: " + e.getMessage());
        }
    }

    private JPanel crearPanelMedicos() {
        return new CrudPanel("Médicos", "medicos", proxy);
    }

    private JPanel crearPanelFarmaceuticos() {
        return new CrudPanel("Farmacéuticos", "farmaceuticos", proxy);
    }

    private JPanel crearPanelPacientes() {
        return new CrudPanel("Pacientes", "pacientes", proxy);
    }

    private JPanel crearPanelMedicamentos() {
        return new CrudPanel("Medicamentos", "medicamentos", proxy);
    }

    private void mostrarDashboard() {
        cardLayout.show(panelContenido, "dashboard");
        setTitle("Sistema Hospital - Dashboard");
    }

    private void mostrarMedicos() {
        cardLayout.show(panelContenido, "medicos");
        setTitle("Sistema Hospital - Médicos");
    }

    private void mostrarFarmaceuticos() {
        cardLayout.show(panelContenido, "farmaceuticos");
        setTitle("Sistema Hospital - Farmacéuticos");
    }

    private void mostrarPacientes() {
        cardLayout.show(panelContenido, "pacientes");
        setTitle("Sistema Hospital - Pacientes");
    }

    private void mostrarMedicamentos() {
        cardLayout.show(panelContenido, "medicamentos");
        setTitle("Sistema Hospital - Medicamentos");
    }

    private void mostrarHistorico() {
        try {
            HistoricoRecetasView historicoView = new HistoricoRecetasView(proxy);
            historicoView.mostrar();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error mostrando histórico: " + e.getMessage());
        }
    }

    private void mostrarPrescripcion() {
        try {
            JsonObject usuario = controller.getUsuarioActual();
            PrescripcionView prescripcionView = new PrescripcionView(proxy, usuario);
            prescripcionView.mostrar();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error mostrando prescripción: " + e.getMessage());
        }
    }

    private void mostrarDespacho() {
        try {
            DespachoView despachoView = new DespachoView(proxy);
            despachoView.mostrar();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error mostrando despacho: " + e.getMessage());
        }
    }

    public void mostrar() {
        setVisible(true);
    }

    public void ocultar() {
        setVisible(false);
        dispose();
    }
}
