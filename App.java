public class App {
    public static void main(String[] args) {
        if (args.length < 1) {
            System.out.println("Usage:");
            System.out.println("  java App start   - To start the server");
            System.out.println("  java App connect - To connect as a client");
            return;
        }

        String command = args[0].toLowerCase();

        switch (command) {
            case "start":
                System.out.println("Starting Broadcast Server...");
                Server.main(new String[0]); // Calling the main method of the Server
                break;
            case "connect":
                System.out.println("Connecting to Server...");
                Client.main(new String[0]); // Calling the main method of the Client
                break;
            default:
                System.out.println("Unknown command: " + command);
        }
    }
}