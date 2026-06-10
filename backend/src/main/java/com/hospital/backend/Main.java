package com.hospital.backend;

public class Main {
    public static void main(String[] args) {
        try {
            int port = args.length > 0 ? Integer.parseInt(args[0]) : 5000;
            Server server = new Server(port);
            server.start();

            System.out.println("Backend iniciado en puerto " + port);
            System.out.println("Presione ENTER para detener el servidor...");
            System.in.read();

            server.stop();
        } catch (Exception e) {
            System.err.println("Error iniciando servidor: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
