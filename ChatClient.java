import java.io.*;
import java.net.*;

public class ChatClient {
    private static final String RESET = "\u001B[0m";
    private static final String GREEN = "\u001B[32m";
    private static final String CYAN = "\u001B[36m";
    private static final String YELLOW = "\u001B[33m";
    private static final String RED = "\u001B[31m";

    public static void main(String[] args) {
        String serverAddress = "127.0.0.1"; // localhost
        int port = 12345;

        try (Socket socket = new Socket(serverAddress, port);
             BufferedReader consoleReader = new BufferedReader(new InputStreamReader(System.in));
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

            System.out.println(GREEN + "Connected to chat server." + RESET);
            System.out.println(YELLOW + "Commands: /msg <user> <text>, /users, /exit" + RESET);

            // Thread to read messages from server
            new Thread(() -> {
                String serverMessage;
                try {
                    while ((serverMessage = in.readLine()) != null) {
                        if (serverMessage.startsWith("[System]")) {
                            System.out.println(CYAN + serverMessage + RESET);
                        } else if (serverMessage.contains("DM")) {
                            System.out.println(RED + serverMessage + RESET);
                        } else {
                            System.out.println(serverMessage);
                        }
                    }
                } catch (IOException e) {
                    System.out.println(RED + "Disconnected from server." + RESET);
                }
            }).start();

            // Main thread to send user input
            String userInput;
            while ((userInput = consoleReader.readLine()) != null) {
                if (userInput.equalsIgnoreCase("/exit")) {
                    System.out.println(YELLOW + "Exiting chat..." + RESET);
                    break;
                }
                out.println(userInput);
            }
        } catch (IOException e) {
            System.out.println(RED + "Error connecting to server." + RESET);
            e.printStackTrace();
        }
    }
}
