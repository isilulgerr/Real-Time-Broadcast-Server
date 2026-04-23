import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class Server {
    // We will keep everyone connected in this list so that when a message arrives, we can distribute it to everyone.
    // Key=Nickname, Value=PrintWriter
    private static Map<String, PrintWriter> clientMap = Collections.synchronizedMap(new HashMap<>());
    private static final List<String> BANNED_WORDS = Arrays.asList("kotu", "cirkin", "yasak");
    // List to hold the last messages - Made it synchronized
    private static List<String> messageHistory = Collections.synchronizedList(new ArrayList<>());
    // Determine the maximum number of messages to keep
    private static final int MAX_HISTORY = 10;

    public static void main(String[] args) {
        // Special section that will run when the program closes
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("\nServer is shutting down...");
            synchronized (clientMap) {
                for (PrintWriter writer : clientMap.values()) {
                    writer.println("!!! SERVER: The server is closing. Goodbye! !!!");
                    writer.close();
                }
            }
            System.out.println("All connections closed. Peace out!");
        }));
        int port = 5000; // Port number the server will listen on

        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Server started on port: " + port);
            System.out.println("Waiting for clients...");

            // Main server loop:
            while (true) {
                Socket socket = serverSocket.accept();
                System.out.println("New client connected!");

                // Start the thread
                ClientHandler handler = new ClientHandler(socket, clientMap);
                new Thread(handler).start();
            }
        } catch (IOException e) {
            System.out.println("Server error: " + e.getMessage());
        }
    }

    // This class will run as a separate thread for each connection
    static class ClientHandler implements Runnable {
        private Socket socket;
        private PrintWriter out;
        private BufferedReader in;
        private Map<String, PrintWriter> clientMap;

        public ClientHandler(Socket socket, Map<String, PrintWriter> clientMap) {
            this.socket = socket;
            this.clientMap = clientMap;
        }

        @Override
        public void run() {
            String clientName = null;
            try {
                in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
                out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);

                // Send history to the new user immediately upon connection (Synchronized)
                synchronized (messageHistory) {
                    System.out.println("Sending history to a new pending client. Current history size: " + messageHistory.size());
                    if (!messageHistory.isEmpty()) {
                        out.println("--- Recent Message History ---");
                        for (String oldMsg : messageHistory) {
                            out.println(oldMsg);
                        }
                        out.println("------------------------------");
                    }
                }

                // 1. READ THE FIRST LINE AS NICKNAME
                clientName = in.readLine();
                if (clientName == null)
                    return;

                System.out.println(clientName + " has joined the chat!");

                // 2. NOW ADD TO MAP (So we can find them by nickname)
                clientMap.put(clientName, out);

                broadcast("--- " + clientName + " joined the room ---");

                String message;
                while ((message = in.readLine()) != null) {
                    message = message.trim(); // Clear extra spaces and \r characters
                    if (message.isEmpty())
                        continue;
                    message = filterMessage(message);
                    if (message.equalsIgnoreCase("/list")) {
                        out.println("Online users: " + clientMap.keySet());
                    } else if (message.startsWith("@")) {
                        int firstSpace = message.indexOf(" ");
                        if (firstSpace != -1) {
                            String targetNick = message.substring(1, firstSpace);
                            String privateMsg = message.substring(firstSpace + 1);
                            sendPrivateMessage(targetNick, "[Private from " + clientName + "]: " + privateMsg);
                        } else {
                            out.println("Usage: @nickname message");
                        }
                    } else {
                        broadcast("[" + clientName + "]: " + message);
                    }
                }
            } catch (SocketException e) {
                System.out.println(
                        "Connection with " + (clientName != null ? clientName : "unknown") + " was lost unexpectedly.");
            } catch (IOException e) {
                System.out.println("An error occurred: " + e.getMessage());
            } finally {
                if (clientName != null) {
                    System.out.println(clientName + " has left the chat.");
                    clientMap.remove(clientName);
                    broadcast("--- " + clientName + " has left the chat ---");
                }
                try {
                    socket.close();
                } catch (IOException e) {
                }
            }
        }

        // Private message sending method
        private void sendPrivateMessage(String targetNick, String msg) {
            PrintWriter targetWriter = clientMap.get(targetNick);
            if (targetWriter != null) {
                targetWriter.println(msg);
            } else {
                out.println("User '" + targetNick + "' not found.");
            }
        }

        // Separate the broadcast process into a method for convenience
        private void broadcast(String fullMessage) {
            addToHistory(fullMessage); // Save to history
            synchronized (clientMap) {
                for (PrintWriter writer : clientMap.values()) {
                    writer.println(fullMessage);
                }
            }
        }

        private String filterMessage(String message) {
            String filtered = message;
            for (String word : BANNED_WORDS) {
                // Find the word and replace it with stars (*)
                // The (?i) part removes case sensitivity
                filtered = filtered.replaceAll("(?i)" + word, "***");
            }
            return filtered;
        }

        private static void addToHistory(String message) {
            synchronized (messageHistory) {
                if (messageHistory.size() >= MAX_HISTORY) {
                    messageHistory.remove(0); // Delete the oldest message
                }
                messageHistory.add(message);
            }
        }
    }
}