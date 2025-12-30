import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * ChatServer manages connections from multiple clients using sockets.
 */
public class ChatServer {
    private static final int PORT = 12355;
    private static Set<ClientHandler> clients = Collections.synchronizedSet(new HashSet<>());
    private static AtomicInteger userIdCounter = new AtomicInteger(1);

    public static void main(String[] args) {
        System.out.println("--- Chat Server Initialized on Port " + PORT + " ---");

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            while (true) {
                Socket socket = serverSocket.accept();
                int userId = userIdCounter.getAndIncrement();
                System.out.println("SERVER LOG: User-" + userId + " connected.");

                ClientHandler clientHandler = new ClientHandler(socket, userId);
                clients.add(clientHandler);
                new Thread(clientHandler).start();
            }
        } catch (IOException e) {
            System.err.println("Server Error: " + e.getMessage());
        }
    }

    public static void broadcast(String message, ClientHandler sender) {
        synchronized (clients) {
            for (ClientHandler client : clients) {
                if (client != sender) {
                    client.sendMessage(message);
                }
            }
        }
    }

    public static void removeClient(ClientHandler clientHandler) {
        clients.remove(clientHandler);
    }
}

class ClientHandler implements Runnable {
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    private int userId;

    public ClientHandler(Socket socket, int userId) {
        this.socket = socket;
        this.userId = userId;
    }

    @Override
    public void run() {
        try {
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);

            out.println("WELCOME: You are User-" + userId);
            ChatServer.broadcast("System: User-" + userId + " has joined the chat.", this);

            String message;
            while ((message = in.readLine()) != null) {
                // Check if user wants to exit
                if (message.equalsIgnoreCase("exit")) {
                    break; 
                }
                System.out.println("CHAT LOG [User-" + userId + "]: " + message);
                ChatServer.broadcast("User-" + userId + ": " + message, this);
            }
        } catch (IOException e) {
            // Error handling for unexpected disconnections
        } finally {
            // Standard cleanup for the server
            ChatServer.removeClient(this);
            System.out.println("SERVER LOG: User-" + userId + " disconnected.");
            ChatServer.broadcast("System: User-" + userId + " has left the chat.", this);
            try { socket.close(); } catch (IOException ignored) {}
        }
    }

    public void sendMessage(String message) {
        out.println(message);
    }
}