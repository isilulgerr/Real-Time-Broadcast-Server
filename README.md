# 📡 Real-Time Broadcast Server (CLI)

A high-performance, multi-threaded CLI application built with Java Socket programming. This project implements a real-time messaging server that handles multiple concurrent clients, featuring private messaging, content filtering, and session history.

## 🚀 Key Features

- **Multi-Client Architecture:** Supports multiple simultaneous connections using Java Threads.
- **Real-Time Broadcasting:** Instantly relays messages from one client to all connected peers.
- **Private Messaging:** Direct communication between users using the `@username message` syntax.
- **User Authentication:** Secure entry with a nickname and password verification system.
- **Message History:** Automatically stores the last 10 messages in memory to catch up new joiners.
- **Content Filtering:** Built-in "Bad Word Filter" to sanitize chat content in real-time.
- **Graceful Shutdown:** Implements a shutdown hook to notify clients before the server closes.

## 🛠️ Technical Stack

- **Language:** Java 17+
- **API:** Java Networking (java.net.*), Java IO (java.io.*)
- **Concurrency:** Java Multithreading (Threads & Runnable)
- **Data Structures:**
  - `HashMap<String, PrintWriter>`: Used as a thread-safe user registry (`clientMap`) for mapping nicknames to output streams, enabling fast lookups for private messaging and broadcasting.
  - `Collections.synchronizedList<String>`: Manages the `messageHistory` to store the last 10 messages, ensuring thread-safe access when multiple clients join or message simultaneously.
  - `ArrayList<String>`: Used for managing the banned words list and dynamic user lists.

## 📋 Commands

The application acts as a CLI tool with the following commands:

| Command | Action |
| :--- | :--- |
| `java App start` | Initializes the server on port 5000. |
| `java App connect` | Launches a new client instance to connect to the server. |
| `/list` | (Client-side) Displays all currently online users. |
| `@name <msg>` | (Client-side) Sends a private message to a specific user. |

## ⚙️ How It Works

1. **The Server** opens a `ServerSocket` and waits for connections.
2. Upon connection, the server spawns a unique `ClientHandler` thread for that user.
3. Users authenticate with a password. Once verified, their `PrintWriter` is mapped to their nickname in a `HashMap`.
4. The server monitors incoming strings; it either routes them to a specific user (Private), the whole group (Broadcast), or processes them as a command.

## 📦 Installation & Usage

1. **Compile the project:**
   ```bash
   javac App.java Server.java Client.java
   ```

2. **Start the Server:**
   ```bash
   java App start
   ```

3. **Connect as a Client (Open a new terminal):**
   ```bash
   java App connect
   ```