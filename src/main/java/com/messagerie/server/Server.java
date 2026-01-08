package com.messagerie.server;

import com.messagerie.dao.UserDAO;
import com.messagerie.dao.impl.UserDAOImpl;
import com.messagerie.model.User;
import com.messagerie.util.DatabaseConnection;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Main server class for the instant messaging application
 * Handles client connections and manages client handlers
 */
public class Server {
    
    private static final int DEFAULT_PORT = 8888;
    private int port;
    private ServerSocket serverSocket;
    private boolean running;
    private List<ClientHandler> clients;
    private ExecutorService threadPool;
    private UserDAO userDAO;
    
    // Store connected users: username -> ClientHandler
    private ConcurrentHashMap<String, ClientHandler> connectedUsers;
    
    public Server(int port) {
        this.port = port;
        this.clients = new ArrayList<>();
        this.connectedUsers = new ConcurrentHashMap<>();
        this.threadPool = Executors.newCachedThreadPool();
        this.userDAO = new UserDAOImpl();
    }
    
    /**
     * Start the server
     */
    public void start() {
        try {
            // Test database connection
            if (!DatabaseConnection.getInstance().testConnection()) {
                System.err.println("ERROR: Cannot connect to database. Please check your database configuration.");
                return;
            }
            
            serverSocket = new ServerSocket(port);
            running = true;
            System.out.println("Server started on port " + port);
            System.out.println("Waiting for clients...");
            
            // Main server loop
            while (running) {
                Socket clientSocket = serverSocket.accept();
                System.out.println("New client connected: " + clientSocket.getInetAddress());
                
                ClientHandler clientHandler = new ClientHandler(clientSocket, this);
                clients.add(clientHandler);
                threadPool.execute(clientHandler);
            }
        } catch (IOException e) {
            if (running) {
                System.err.println("Error in server: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }
    
    /**
     * Stop the server
     */
    public void stop() {
        running = false;
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
            threadPool.shutdown();
            System.out.println("Server stopped");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    /**
     * Register a connected user
     */
    public synchronized void registerUser(String username, ClientHandler handler) {
        connectedUsers.put(username, handler);
        // Update user status to online in database
        User user = userDAO.findByUsername(username);
        if (user != null && !user.isBanned()) {
            userDAO.updateStatus(user.getId(), User.Status.ONLINE);
        }
        // Broadcast updated list immediately (hors ligne → en ligne)
        broadcastUserList();
    }
    
    /**
     * Unregister a user
     */
    public synchronized void unregisterUser(String username) {
        if (connectedUsers.containsKey(username)) {
            connectedUsers.remove(username);
            // Update user status to offline in database
            User user = userDAO.findByUsername(username);
            if (user != null && !user.isBanned()) {
                userDAO.updateStatus(user.getId(), User.Status.OFFLINE);
            }
            System.out.println("User unregistered: " + username + " (Total connected: " + connectedUsers.size() + ")");
            // Broadcast updated list immediately (en ligne → hors ligne)
            broadcastUserList();
        }
    }
    
    /**
     * Get UserDAO instance
     */
    public UserDAO getUserDAO() {
        return userDAO;
    }
    
    /**
     * Get connected users map
     */
    public ConcurrentHashMap<String, ClientHandler> getConnectedUsers() {
        return connectedUsers;
    }
    
    /**
     * Broadcast message to all connected clients
     */
    public synchronized void broadcastMessage(String sender, String message, java.time.LocalDateTime timestamp) {
        // Format timestamp as ISO-8601 string (simplified format)
        String timestampStr = timestamp.format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"));
        // Use a special separator to avoid issues with colons in timestamp and content
        String messageData = "MESSAGE|" + sender + "|" + timestampStr + "|" + message;
        for (ClientHandler client : clients) {
            if (client.isAuthenticated()) {
                client.sendMessage(messageData);
            }
        }
    }
    
    /**
     * Broadcast user list to all connected clients (all users with real-time status)
     */
    public synchronized void broadcastUserList() {
        StringBuilder userListData = new StringBuilder("USER_LIST:");
        List<User> allUsers = userDAO.findAll();
        
        // Include ALL users from database with their real-time status
        for (User user : allUsers) {
            // Determine real-time status based on connection and ban status
            String realTimeStatus;
            if (user.isBanned()) {
                // User is banned - always show as banned
                realTimeStatus = User.Status.BANNED.getValue();
            } else if (connectedUsers.containsKey(user.getUsername())) {
                // User is currently authenticated/connected
                // Check their actual status (could be online or away)
                User connectedUser = userDAO.findByUsername(user.getUsername());
                if (connectedUser != null && connectedUser.getStatus() == User.Status.AWAY) {
                    realTimeStatus = User.Status.AWAY.getValue();
                } else {
                    realTimeStatus = User.Status.ONLINE.getValue();
                }
            } else {
                // User is not connected - set to offline
                realTimeStatus = User.Status.OFFLINE.getValue();
            }
            
            // Include ALL users with their real-time status
            userListData.append(user.getUsername())
                    .append(",").append(realTimeStatus)
                    .append(",").append(user.getPermission().getValue())
                    .append(",").append(user.isBanned())
                    .append(";");
        }
        
        String userListMessage = userListData.toString();
        // Broadcast to all authenticated clients
        for (ClientHandler client : clients) {
            if (client.isAuthenticated()) {
                client.sendMessage(userListMessage);
            }
        }
        
        System.out.println("Broadcasted user list to " + clients.size() + " clients (Total users: " + allUsers.size() + ")");
    }
    
    /**
     * Broadcast status update to all clients
     */
    public synchronized void broadcastStatusUpdate(String username, User.Status status) {
        // Update status in database (only if user is not banned)
        User user = userDAO.findByUsername(username);
        if (user != null && !user.isBanned()) {
            userDAO.updateStatus(user.getId(), status);
        }
        
        // Broadcast status update message
        String statusData = "STATUS_UPDATE:" + username + ":" + status.getValue();
        for (ClientHandler client : clients) {
            if (client.isAuthenticated()) {
                client.sendMessage(statusData);
            }
        }
        
        // Also broadcast updated user list to ensure all clients see the change
        broadcastUserList();
    }
    
    /**
     * Remove client handler
     */
    public synchronized void removeClient(ClientHandler client) {
        clients.remove(client);
    }
    
    /**
     * Main method to start the server
     */
    public static void main(String[] args) {
        int port = DEFAULT_PORT;
        if (args.length > 0) {
            try {
                port = Integer.parseInt(args[0]);
            } catch (NumberFormatException e) {
                System.out.println("Invalid port number, using default: " + DEFAULT_PORT);
            }
        }
        
        Server server = new Server(port);
        
        // Add shutdown hook
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("\nShutting down server...");
            server.stop();
        }));
        
        server.start();
    }
}

