
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class ChatServer {

    private static final int PORT = 5002;

    private static final AtomicInteger NEXT_USER_ID =
            new AtomicInteger(1);

    private static final Set<ClientHandler> clients =
            ConcurrentHashMap.newKeySet();

    public static void main(String[] args) {
        System.out.println("Starting chat server...");

        try (ServerSocket serverSocket =
                     new ServerSocket(PORT)) {

            System.out.println(
                    "Chat server is running on port " + PORT);
            System.out.println("Waiting for clients...");

            while (true) {
                Socket socket = serverSocket.accept();

                int userId = NEXT_USER_ID.getAndIncrement();

                ClientHandler client =
                        new ClientHandler(socket, userId);

                Thread thread = new Thread(client);
                thread.start();
            }

        } catch (IOException e) {
            System.err.println(
                    "Server error: " + e.getMessage());
        }
    }

    // Broadcast a message to every connected client.
    private static void broadcast(String message) {
        System.out.println(message);

        for (ClientHandler client : clients) {
            client.sendMessage(message);
        }
    }

    // Handles communication with one client.
    private static class ClientHandler implements Runnable {

        private final Socket socket;
        private final int userId;
        private PrintWriter output;

        public ClientHandler(Socket socket, int userId) {
            this.socket = socket;
            this.userId = userId;
        }

        @Override
        public void run() {
            String username = "User-" + userId;

            try (
                Socket clientSocket = socket;
                BufferedReader input = new BufferedReader(
                    new InputStreamReader(
                        clientSocket.getInputStream(),
                        StandardCharsets.UTF_8));

                PrintWriter writer = new PrintWriter(
                    clientSocket.getOutputStream(),
                    true)
            ) {
                output = writer;
                clients.add(this);

                sendMessage(
                        "Welcome! You are " + username);

                broadcast(
                        username + " has joined the chat.");

                String message;

                while ((message = input.readLine()) != null) {

                    if (message.equalsIgnoreCase("/quit")) {
                        break;
                    }

                    if (!message.isBlank()) {
                        broadcast(username + ": " + message);
                    }
                }

            } catch (IOException e) {
                System.out.println(
                        username + " disconnected.");
            } finally {
                clients.remove(this);

                broadcast(
                        username + " has left the chat.");
            }
        }

        // Send a message to this client.
        public void sendMessage(String message) {
            PrintWriter writer = output;

            if (writer != null) {
                writer.println(message);
            }
        }
    }
}
