import java.io.*;
import java.net.*;
import java.util.concurrent.*;

public class ChatServer {
    // username -> writer mapping
    private static ConcurrentHashMap<String, PrintWriter> clients = new ConcurrentHashMap<>();

    public static void main(String[] args) {
        System.out.println("Chat Server started...");
        try (ServerSocket serverSocket = new ServerSocket(12345)) {
            while (true) {
                Socket clientSocket = serverSocket.accept();
                new ClientHandler(clientSocket).start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static class ClientHandler extends Thread {
        private Socket socket;
        private PrintWriter out;
        private BufferedReader in;
        private String username;

        public ClientHandler(Socket socket) {
            this.socket = socket;
        }

        public void run() {
            try {
                in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                out = new PrintWriter(socket.getOutputStream(), true);

                // Ask username
                out.println("Enter your username:");
                username = in.readLine();

                if (username == null || username.trim().isEmpty()) {
                    socket.close();
                    return;
                }

                // Add user
                clients.put(username, out);
                broadcast("[System]: " + username + " joined the chat.");

                String message;
                while ((message = in.readLine()) != null) {
                    if (message.startsWith("/msg ")) {
                        // Private message
                        String[] parts = message.split(" ", 3);
                        if (parts.length >= 3) {
                            String targetUser = parts[1];
                            String privateMsg = parts[2];
                            sendPrivateMessage(targetUser, privateMsg);
                        }
                    } else if (message.equals("/users")) {
                        out.println("[System]: Active users → " + clients.keySet());
                    } else {
                        broadcast("[" + username + "]: " + message);
                        logMessage(username + ": " + message);
                    }
                }
            } catch (IOException e) {
                System.out.println(username + " disconnected.");
            } finally {
                cleanup();
            }
        }

        private void sendPrivateMessage(String targetUser, String msg) {
            PrintWriter targetOut = clients.get(targetUser);
            if (targetOut != null) {
                targetOut.println("[DM from " + username + "]: " + msg);
                out.println("[DM to " + targetUser + "]: " + msg);
            } else {
                out.println("[System]: User " + targetUser + " not found.");
            }
        }

        private void broadcast(String msg) {
            for (PrintWriter writer : clients.values()) {
                writer.println(msg);
            }
        }

        private void logMessage(String msg) {
            try (FileWriter fw = new FileWriter("chat.log", true)) {
                fw.write(msg + "\n");
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        private void cleanup() {
            if (username != null) {
                clients.remove(username);
                broadcast("[System]: " + username + " left the chat.");
            }
            try {
                socket.close();
            } catch (IOException ignored) {}
        }
    }
}
