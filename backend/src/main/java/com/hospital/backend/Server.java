package com.hospital.backend;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Server {
    private int port;
    private ServerSocket serverSocket;
    private ExecutorService threadPool;
    private List<ClientHandler> clients;
    private boolean running;

    public Server(int port) {
        this.port = port;
        this.clients = new ArrayList<>();
        this.threadPool = Executors.newCachedThreadPool();
    }

    public void start() throws IOException {
        serverSocket = new ServerSocket(port);
        running = true;

        Thread acceptThread = new Thread(() -> {
            while (running) {
                try {
                    Socket clientSocket = serverSocket.accept();
                    System.out.println("Nueva conexión desde: " + clientSocket.getInetAddress());

                    ClientHandler handler = new ClientHandler(clientSocket, this);
                    synchronized (clients) {
                        clients.add(handler);
                    }
                    threadPool.execute(handler);
                } catch (IOException e) {
                    if (running) {
                        System.err.println("Error aceptando cliente: " + e.getMessage());
                    }
                }
            }
        });
        acceptThread.start();
    }

    public void stop() {
        running = false;
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
            synchronized (clients) {
                for (ClientHandler client : clients) {
                    client.close();
                }
                clients.clear();
            }
            threadPool.shutdown();
        } catch (IOException e) {
            System.err.println("Error cerrando servidor: " + e.getMessage());
        }
    }

    public void removeClient(ClientHandler handler) {
        synchronized (clients) {
            clients.remove(handler);
        }
    }

    public void broadcast(String message, ClientHandler sender) {
        synchronized (clients) {
            for (ClientHandler client : clients) {
                if (client != sender && client.isAuthenticated()) {
                    client.sendNotification(message);
                }
            }
        }
    }

    public void sendToUser(String userId, String message) {
        synchronized (clients) {
            for (ClientHandler client : clients) {
                if (client.isAuthenticated() && userId.equals(client.getUserId())) {
                    client.sendNotification(message);
                    break;
                }
            }
        }
    }

    public List<String> getActiveUsers() {
        List<String> users = new ArrayList<>();
        synchronized (clients) {
            for (ClientHandler client : clients) {
                if (client.isAuthenticated()) {
                    users.add(client.getUserId() + ":" + client.getUserName());
                }
            }
        }
        return users;
    }
}
