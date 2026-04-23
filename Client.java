import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class Client {
    public static void main(String[] args) {
        String host = "localhost"; // Since the server is on the same computer
        int port = 5000;

        try (Socket socket = new Socket(host, port)) {
            System.out.println("Connected to the broadcast server!");

            // 1. THREAD LISTENING TO INCOMING FROM SERVER (Reading)
            new Thread(() -> {
                try (BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8))) {
                    String serverMessage;
                    while ((serverMessage = in.readLine()) != null) {
                        System.out.println("\n[Broadcast]: " + serverMessage);
                    }
                } catch (IOException e) {
                    System.out.println("Disconnected from server.");
                }
            }).start();

            // 2. PART SENDING KEYBOARD INPUTS (Writing)
            PrintWriter out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
            try (Scanner scanner = new Scanner(System.in)) {
                System.out.print("Enter your nickname: ");
                if (scanner.hasNextLine()) {
                    String nickname = scanner.nextLine();
                    out.println(nickname);
                }

                while (scanner.hasNextLine()) {
                    String userInput = scanner.nextLine();
                    if (userInput.equalsIgnoreCase("exit"))
                        break;
                    out.println(userInput);
                }
            }

        } catch (IOException e) {
            System.err.println("Could not connect to server: " + e.getMessage());
        }
    }
}