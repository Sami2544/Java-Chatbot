
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class ChatClient {

    private static final String SERVER_HOST = "localhost";
    private static final int SERVER_PORT = 5002;

    public static void main(String[] args) {

        System.out.println("=== Online Chat Application ===");

        try (
            Socket socket = new Socket(
                    SERVER_HOST, SERVER_PORT);

            BufferedReader serverInput = new BufferedReader(
                new InputStreamReader(
                    socket.getInputStream(),
                    StandardCharsets.UTF_8));

            PrintWriter serverOutput = new PrintWriter(
                socket.getOutputStream(),
                true);

            BufferedReader keyboard = new BufferedReader(
                new InputStreamReader(
                    System.in,
                    StandardCharsets.UTF_8))
        ) {
            System.out.println("Connected to chat server.");
            System.out.println("Type a message and press Enter.");
            System.out.println("Type /quit to leave.");
            System.out.println("------------------------------");

            // Receive messages in a separate thread.
            Thread receiver = new Thread(() -> {
                try {
                    String message;

                    while ((message = serverInput.readLine())
                            != null) {
                        System.out.println(message);
                    }

                    System.out.println(
                            "Disconnected from server.");

                } catch (IOException e) {
                    System.out.println(
                            "Connection to server closed.");
                }
            });

            receiver.setDaemon(true);
            receiver.start();

            // Read keyboard input and send messages.
            String message;

            while ((message = keyboard.readLine()) != null) {

                serverOutput.println(message);

                if (message.equalsIgnoreCase("/quit")) {
                    break;
                }
            }

        } catch (IOException e) {
            System.err.println(
                    "Unable to connect: " + e.getMessage());

            System.err.println(
                    "Start ChatServer before ChatClient.");
        }

        System.out.println("Chat client closed.");
    }
}
