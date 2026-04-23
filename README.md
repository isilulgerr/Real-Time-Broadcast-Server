# Real-Time Broadcast Server

A simple Java-based multi-client broadcast server using TCP sockets.

## Features
- Multi-client support using Threads.
- Message history (last 10 messages) sent to new clients immediately upon connection.
- Profanity filter (banned words).
- Private messaging using `@nickname message`.
- Online users list using `/list`.
- Thread-safe client management and message history.

## How to Run

### 1. Compile
```bash
javac *.java
```

### 2. Start the Server
```bash
java App start
```

### 3. Connect as a Client
```bash
java App connect
```

## Commands
- `/list`: See online users.
- `@nickname message`: Send a private message to a specific user.
- `exit`: Disconnect from the server.
