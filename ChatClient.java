import java.io.*;
import java.net.*;
import java.util.Scanner;

/**
 * ChatClient connects to the server and handles bidirectional messaging.
 */
public class ChatClient {
    private static final String SERVER_IP = "localhost";
    private static final int SERVER_PORT = 12355;

    public static void main(String[] args) {
        try (Socket socket = new Socket(SERVER_IP, SERVER_PORT)) {
            System.out.println("Successfully connected to the Chat Server.");

            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            Scanner scanner = new Scanner(System.in);

            // Thread for receiving messages
            Thread receiveThread = new Thread(() -> {
                try {
                    String serverMessage;
                    while ((serverMessage = in.readLine()) != null) {
                        System.out.println("\n" + serverMessage);
                        System.out.print("> ");
                    }
                } catch (IOException e) {
                    System.out.println("\nConnection to server closed.");
                }
            });
            receiveThread.setDaemon(true); // Ensures thread closes when main thread closes
            receiveThread.start();

            System.out.println("Type messages (Type 'exit' to quit):");
            while (true) {
                System.out.print("> ");
                String userMessage = scanner.nextLine();
                out.println(userMessage);

                if (userMessage.equalsIgnoreCase("exit")) {
                    System.out.println("Exiting chat...");
                    break;
                }
            }
        } catch (IOException e) {
            System.err.println("Client Error: " + e.getMessage());
        }
        
        // Ensure the entire application closes
        System.exit(0);
    }
}