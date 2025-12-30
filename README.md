# Online_chart_Application
Description: A multi-user chat application allowing real-time message exchange between multiple clients and a central server using Java Sockets.
Files Included: 
•	ChatServer.java
•	ChatClient.java

How to Run: 
1.	Open your terminal/command prompt. 
2.	Compile both files:
javac ChatServer.java ChatClient.java
3.	Start the server first:
java ChatServer
4.	Open multiple new terminal windows and start clients in each:
java ChatClient
5.	Type messages in the client windows. Type 'exit' to safely disconnect.
   
Technical Specifications: * Port: 12355
•	Concurrency: Multi-threaded server (one thread per client) and dual-threaded client.
•	User Management: Automatic unique ID assignment (User-1, User-2, etc.).
•	Broadcasting: All messages (except the 'exit' command) are broadcast to all connected peers.
