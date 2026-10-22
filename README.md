
# Online Chat Application

## 1. Overview

The Online Chat Application is a console-based messaging
program developed in Java. It uses socket programming to
allow multiple clients to connect to a central server,
exchange messages, and receive messages from other users.

## 2. Requirements

- Java Development Kit (JDK) 17 or later
- A terminal or command prompt
- All project files in the same directory

## 3. Project Files

- ChatServer.java: Accepts connections, assigns user IDs,
  maintains connected clients, and broadcasts messages.
- ChatClient.java: Connects to the server, sends messages,
  and displays incoming messages.
- README.md: Provides project documentation and instructions.

## 4. Implementation Details

The application uses ServerSocket to listen for incoming
connections and Socket to communicate with each client.

Each connected client is handled by a separate thread.
An AtomicInteger assigns a unique ID to each new connection.
A thread-safe set stores the active client handlers.

The server broadcasts messages to all connected users.
The client uses a separate receiving thread so that messages
from other users can appear while the user is typing.

The application supports UTF-8 text and uses /quit to leave
the chat.

## 5. How to Compile

Open a terminal in the project directory and run:

javac ChatServer.java ChatClient.java

## 6. How to Run

Step 1: Start the server in the first terminal:

java ChatServer

Step 2: Open a second terminal and start the first client:

java ChatClient

Step 3: Open a third terminal and start another client:

java ChatClient

Step 4: Type messages in either client terminal.
Messages should appear in all connected client terminals.

Step 5: Type /quit to leave the chat.

## 7. Network Configuration

By default, the client connects to localhost on port 5000.
This configuration is suitable for testing on one computer.
To connect from another computer, configure the server's
network address and allow port 5000 through the firewall.

## 8. Conclusion

This project demonstrates TCP socket communication,
multithreading, client management, message broadcasting,
exception handling, and a simple text-based user interface.
