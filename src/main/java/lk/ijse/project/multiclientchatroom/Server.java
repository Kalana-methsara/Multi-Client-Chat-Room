package lk.ijse.project.multiclientchatroom;

import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

public class Server {

    private static final Set<ClientHandler> clientHandlers = ConcurrentHashMap.newKeySet();

    public static void main(String[] args) {
        try (ServerSocket serverSocket = new ServerSocket(5000)) {
            System.out.println("[Server Started on port 5000]");

            while (true) {
                Socket socket = serverSocket.accept();
//                System.out.println("Client connected.");

                ClientHandler clientHandler = new ClientHandler(socket);
                clientHandlers.add(clientHandler);
                new Thread(clientHandler).start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void broadcast(String message, ClientHandler sender) {
        for (ClientHandler client : clientHandlers) {
            if (client != sender) {
                client.sendMessage(message);
            }
        }
    }

    public static void removeClient(ClientHandler clientHandler) {
        clientHandlers.remove(clientHandler);
        broadcast("[Server] " + clientHandler.getUsername() + " has disconnected.", clientHandler);
    }

    private static class ClientHandler implements Runnable {
        private Socket socket;
        private DataInputStream input;
        private DataOutputStream output;
        private String username = "Unknown";

        public ClientHandler(Socket socket) {
            this.socket = socket;
            try {
                input = new DataInputStream(socket.getInputStream());
                output = new DataOutputStream(socket.getOutputStream());
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        public String getUsername() {
            return username;
        }

        @Override
        public void run() {
            try {
                String firstMessage = input.readUTF();
                if (firstMessage.startsWith("/setname ")) {
                    username = firstMessage.substring(9).trim();
                } else {
                    username = "User_" + new Random().nextInt(1000);
                }

                System.out.println(username + " connected.");
                output.writeUTF("[Server] Welcome, " + username + "!");
                broadcast("[Server] " + username + " has joined the chat.", this);

                String message;
                while ((message = input.readUTF()) != null) {
                    if (message.equalsIgnoreCase("exit")) {
                        System.out.println(username + " disconnected.");
                        sendMessage("[Server] You have disconnected.");
                        break;
                    }
                    System.out.println(username + ": " + message);
                    broadcast(username + ": " + message, this);
                }
            } catch (IOException e) {
                System.out.println(username + " connection lost.");
            } finally {
                try {
                    socket.close();
                } catch (IOException ignored) {
                }
                removeClient(this);
            }
        }

        public void sendMessage(String message) {
            try {
                output.writeUTF(message);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}
