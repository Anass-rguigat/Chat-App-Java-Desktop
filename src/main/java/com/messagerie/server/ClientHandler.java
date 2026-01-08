package com.messagerie.server;

import com.messagerie.dao.LogDAO;
import com.messagerie.dao.MessageDAO;
import com.messagerie.dao.UserDAO;
import com.messagerie.dao.impl.LogDAOImpl;
import com.messagerie.dao.impl.MessageDAOImpl;
import com.messagerie.dao.impl.UserDAOImpl;
import com.messagerie.model.Log;
import com.messagerie.model.Message;
import com.messagerie.model.User;
import com.messagerie.util.PasswordUtil;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.time.LocalDateTime;

/**
 * ClientHandler class - handles communication with a single client
 * Each connected client gets its own ClientHandler instance running in a separate thread
 */
public class ClientHandler implements Runnable {
    
    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;
    private Server server;
    private User currentUser;
    private boolean authenticated;
    private UserDAO userDAO;
    private MessageDAO messageDAO;
    private LogDAO logDAO;
    
    public ClientHandler(Socket socket, Server server) {
        this.socket = socket;
        this.server = server;
        this.authenticated = false;
        this.userDAO = new UserDAOImpl();
        this.messageDAO = new MessageDAOImpl();
        this.logDAO = new LogDAOImpl();
    }
    
    @Override
    public void run() {
        try {
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);
            
            System.out.println("Client handler started, waiting for messages...");
            
            String inputLine;
            while ((inputLine = in.readLine()) != null) {
                System.out.println("Received message: " + inputLine);
                processMessage(inputLine);
            }
        } catch (IOException e) {
            System.out.println("Client disconnected: " + (currentUser != null ? currentUser.getUsername() : "Unknown"));
        } catch (Exception e) {
            System.err.println("Error in client handler: " + e.getMessage());
            e.printStackTrace();
        } finally {
            disconnect();
        }
    }
    
    /**
     * Process incoming message from client
     */
    private void processMessage(String message) {
        try {
            // Handle commands without parameters (like REFRESH_USER_LIST)
            if (message.equals("REFRESH_USER_LIST")) {
                server.broadcastUserList();
                return;
            }
            
            // Handle CREATE_USER specially because password/email may contain colons
            if (message.startsWith("CREATE_USER:")) {
                handleCreateUserFromMessage(message);
                return;
            }
            
            String[] parts = message.split(":", 4);
            if (parts.length < 2) {
                System.out.println("Invalid message format: " + message);
                sendMessage("ERROR:Invalid message format");
                return;
            }
            
            String command = parts[0];
            System.out.println("Processing command: " + command);
            
            switch (command) {
                case "LOGIN":
                    handleLogin(parts);
                    break;
                case "MESSAGE":
                    handleMessage(parts);
                    break;
                case "STATUS_UPDATE":
                    handleStatusUpdate(parts);
                    break;
                case "BAN_USER":
                    handleBanUser(parts);
                    break;
            case "CHANGE_PERMISSION":
                handleChangePermission(parts);
                break;
            case "CREATE_USER":
                // This case should not be reached as CREATE_USER is handled earlier
                // But keep it for safety
                handleCreateUser(parts);
                break;
            case "UNBAN_USER":
                handleUnbanUser(parts);
                break;
            case "SEARCH_USER":
                handleSearchUser(parts);
                break;
            case "LOGOUT":
                handleLogout();
                break;
            default:
                System.out.println("Unknown command: " + command);
                sendMessage("ERROR:Unknown command");
            }
        } catch (Exception e) {
            System.err.println("Error processing message: " + e.getMessage());
            e.printStackTrace();
            sendMessage("ERROR:Server error processing message");
        }
    }
    
    /**
     * Handle login request
     */
    private void handleLogin(String[] parts) {
        try {
            if (parts.length < 3) {
                System.out.println("Login failed: Invalid credentials format");
                sendMessage("LOGIN_FAILED:Invalid credentials");
                return;
            }
            
            String username = parts[1];
            String password = parts[2];
            
            System.out.println("Login attempt for user: " + username);
            
            // Validate username is not empty
            if (username == null || username.trim().isEmpty()) {
                System.out.println("Login failed: Empty username");
                sendMessage("LOGIN_FAILED:Please enter username");
                return;
            }
            
            if (password == null || password.trim().isEmpty()) {
                System.out.println("Login failed: Empty password");
                sendMessage("LOGIN_FAILED:Please enter password");
                return;
            }
            
            User user = userDAO.findByUsername(username.trim());
            if (user == null) {
                System.out.println("Login failed: User not found: " + username);
                sendMessage("LOGIN_FAILED:Invalid login credentials");
                return;
            }
            
            if (user.isBanned()) {
                System.out.println("Login failed: User is banned: " + username);
                sendMessage("LOGIN_FAILED:You are banned from this server. Contact an administrator.");
                logDAO.create(new Log(user.getId(), Log.LogType.LOGIN));
                return;
            }
            
            if (server.getConnectedUsers().containsKey(username)) {
                System.out.println("Login failed: User already connected: " + username);
                sendMessage("LOGIN_FAILED:This user is already connected");
                return;
            }
            
            System.out.println("Verifying password for user: " + username);
            boolean passwordValid = PasswordUtil.verifyPassword(password, user.getPassword());
            if (!passwordValid) {
                System.out.println("Login failed: Invalid password for user: " + username);
                sendMessage("LOGIN_FAILED:Invalid login credentials");
                logDAO.create(new Log(user.getId(), Log.LogType.LOGIN));
                return;
            }
            
            // Login successful
            System.out.println("Password verified successfully for: " + username);
            currentUser = user;
            authenticated = true;
            
            // Update user status and connection time
            userDAO.updateStatus(user.getId(), User.Status.ONLINE);
            userDAO.updateLastConnectionTime(user.getId());
            
            // Register user
            server.registerUser(username, this);
            
            // Log login
            logDAO.create(new Log(user.getId(), Log.LogType.LOGIN));
            
            // Send success response with user info
            String successMsg = "LOGIN_SUCCESS:" + user.getUsername() + ":" + user.getPermission().getValue();
            System.out.println("Sending LOGIN_SUCCESS to client");
            sendMessage(successMsg);
            
            // Send user list
            server.broadcastUserList();
            
            // Send all messages (history)
            sendAllMessages();
            
            System.out.println("User logged in successfully: " + username);
        } catch (Exception e) {
            System.err.println("Error during login: " + e.getMessage());
            e.printStackTrace();
            sendMessage("LOGIN_FAILED:Server error: " + e.getMessage());
        }
    }
    
    /**
     * Handle message from client
     */
    private void handleMessage(String[] parts) {
        if (!authenticated) {
            sendMessage("ERROR:Not authenticated");
            return;
        }
        
        if (parts.length < 2) {
            sendMessage("ERROR:Invalid message format");
            return;
        }
        
        String content = parts[1];
        
        // Create and save message
        Message message = new Message(currentUser.getId(), currentUser.getUsername(), content);
        message.setTimestamp(LocalDateTime.now());
        messageDAO.create(message);
        
        // Log message
        logDAO.create(new Log(currentUser.getId(), Log.LogType.MESSAGE_SENT));
        
        // Broadcast to all clients
        server.broadcastMessage(currentUser.getUsername(), content, message.getTimestamp());
    }
    
    /**
     * Handle status update request
     */
    private void handleStatusUpdate(String[] parts) {
        if (!authenticated) {
            sendMessage("ERROR:Not authenticated");
            return;
        }
        
        if (parts.length < 2) {
            sendMessage("ERROR:Invalid status format");
            return;
        }
        
        String statusStr = parts[1];
        User.Status status = User.Status.fromValue(statusStr);
        
        if (status == User.Status.BANNED) {
            sendMessage("ERROR:Cannot set status to banned");
            return;
        }
        
        userDAO.updateStatus(currentUser.getId(), status);
        currentUser.setStatus(status);
        
        // Log status update
        logDAO.create(new Log(currentUser.getId(), Log.LogType.STATUS_UPDATE));
        
        // Broadcast status update
        server.broadcastStatusUpdate(currentUser.getUsername(), status);
        server.broadcastUserList();
    }
    
    /**
     * Handle ban user request (Moderator and Admin only)
     */
    private void handleBanUser(String[] parts) {
        if (!authenticated) {
            sendMessage("ERROR:Not authenticated");
            return;
        }
        
        // Check permissions (Moderator = 2, Admin = 1)
        if (currentUser.getPermission() == User.Permission.NORMAL_USER) {
            sendMessage("ERROR:Insufficient permissions");
            return;
        }
        
        if (parts.length < 2) {
            sendMessage("ERROR:Invalid ban format");
            return;
        }
        
        String targetUsername = parts[1];
        User targetUser = userDAO.findByUsername(targetUsername);
        
        if (targetUser == null) {
            sendMessage("ERROR:User not found");
            return;
        }
        
        // Cannot ban yourself
        if (targetUser.getId() == currentUser.getId()) {
            sendMessage("ERROR:Cannot ban yourself");
            return;
        }
        
        // Ban the user
        userDAO.setBanned(targetUser.getId(), true);
        userDAO.updateStatus(targetUser.getId(), User.Status.BANNED);
        
        // Log ban
        logDAO.create(new Log(currentUser.getId(), Log.LogType.BAN));
        
        // Disconnect banned user if connected
        ClientHandler targetHandler = server.getConnectedUsers().get(targetUsername);
        if (targetHandler != null) {
            targetHandler.sendMessage("BANNED:You have been banned from the server");
            // Remove from connected users before disconnecting
            server.getConnectedUsers().remove(targetUsername);
            targetHandler.disconnect();
        }
        
        System.out.println("User banned: " + targetUsername);
        // Broadcast updated user list immediately (online/offline → banned)
        server.broadcastUserList();
        
        sendMessage("BAN_SUCCESS:" + targetUsername + " has been banned");
        System.out.println("User " + targetUsername + " banned by " + currentUser.getUsername());
    }
    
    /**
     * Handle change permission request (Admin only)
     */
    private void handleChangePermission(String[] parts) {
        if (!authenticated) {
            sendMessage("ERROR:Not authenticated");
            return;
        }
        
        // Check permissions (Admin = 1 only)
        if (currentUser.getPermission() != User.Permission.ADMIN) {
            sendMessage("ERROR:Insufficient permissions - Admin only");
            return;
        }
        
        if (parts.length < 3) {
            sendMessage("ERROR:Invalid permission change format");
            return;
        }
        
        String targetUsername = parts[1];
        int permissionValue;
        try {
            permissionValue = Integer.parseInt(parts[2]);
        } catch (NumberFormatException e) {
            sendMessage("ERROR:Invalid permission value");
            return;
        }
        
        User.Permission newPermission = User.Permission.fromValue(permissionValue);
        User targetUser = userDAO.findByUsername(targetUsername);
        
        if (targetUser == null) {
            sendMessage("ERROR:User not found");
            return;
        }
        
        // Cannot change own permission
        if (targetUser.getId() == currentUser.getId()) {
            sendMessage("ERROR:Cannot change your own permission");
            return;
        }
        
        // Update permission
        userDAO.updatePermission(targetUser.getId(), newPermission);
        
        // Log permission change
        logDAO.create(new Log(currentUser.getId(), Log.LogType.PERMISSION_CHANGE));
        
        // Broadcast updated user list
        server.broadcastUserList();
        
        sendMessage("PERMISSION_CHANGE_SUCCESS:" + targetUsername + " permission changed to " + newPermission);
        System.out.println("User " + targetUsername + " permission changed to " + newPermission + " by " + currentUser.getUsername());
    }
    
    /**
     * Handle create user request from full message (Admin only)
     * This method properly handles colons in password/email
     */
    private void handleCreateUserFromMessage(String message) {
        if (!authenticated) {
            sendMessage("ERROR:Not authenticated");
            return;
        }
        
        // Check permissions (Admin = 1 only)
        if (currentUser.getPermission() != User.Permission.ADMIN) {
            sendMessage("ERROR:Insufficient permissions - Admin only");
            return;
        }
        
        // Format: CREATE_USER:username:password:firstName:lastName:permission:email
        String rest = message.substring("CREATE_USER:".length());
        
        // Find username (first part before colon)
        int firstColon = rest.indexOf(':');
        if (firstColon <= 0) {
            sendMessage("ERROR:Invalid format - username required");
            return;
        }
        String username = rest.substring(0, firstColon);
        
        // Find password (second part before colon)
        String remaining = rest.substring(firstColon + 1);
        int secondColon = remaining.indexOf(':');
        if (secondColon <= 0) {
            sendMessage("ERROR:Invalid format - password required");
            return;
        }
        String password = remaining.substring(0, secondColon);
        
        // Find firstName (third part before colon)
        remaining = remaining.substring(secondColon + 1);
        int thirdColon = remaining.indexOf(':');
        if (thirdColon < 0) {
            sendMessage("ERROR:Invalid format - firstName required");
            return;
        }
        String firstName = remaining.substring(0, thirdColon);
        
        // Find lastName (fourth part before colon)
        remaining = remaining.substring(thirdColon + 1);
        int fourthColon = remaining.indexOf(':');
        if (fourthColon < 0) {
            sendMessage("ERROR:Invalid format - lastName required");
            return;
        }
        String lastName = remaining.substring(0, fourthColon);
        
        // Find permission (fifth part before colon)
        remaining = remaining.substring(fourthColon + 1);
        int fifthColon = remaining.indexOf(':');
        if (fifthColon <= 0) {
            sendMessage("ERROR:Invalid format - permission required");
            return;
        }
        String permissionStr = remaining.substring(0, fifthColon);
        
        // Email is everything after the fifth colon (may contain colons)
        String email = remaining.substring(fifthColon + 1);
        
        int permissionValue;
        try {
            permissionValue = Integer.parseInt(permissionStr);
        } catch (NumberFormatException e) {
            sendMessage("ERROR:Invalid permission value: " + permissionStr);
            return;
        }
        
        // Continue with the rest of the creation logic
        createUserWithParams(username, password, firstName, lastName, permissionValue, email);
    }
    
    /**
     * Handle create user request (Admin only) - legacy method for split parts
     */
    private void handleCreateUser(String[] parts) {
        if (!authenticated) {
            sendMessage("ERROR:Not authenticated");
            return;
        }
        
        // Check permissions (Admin = 1 only)
        if (currentUser.getPermission() != User.Permission.ADMIN) {
            sendMessage("ERROR:Insufficient permissions - Admin only");
            return;
        }
        
        // Reconstruct the full message to parse it properly
        // The parts array was split with limit, so we need to handle it differently
        if (parts.length < 2) {
            sendMessage("ERROR:Invalid create user format. Expected: CREATE_USER:username:password:permission:email");
            return;
        }
        
        // Get the full message from the input (we need to access the original message)
        // Since we only have parts, we'll use a different approach
        // Format: CREATE_USER:username:password:permission:email
        // parts[0] = "CREATE_USER"
        // parts[1] = username
        // parts[2] = password (may be split if password contains colons)
        // parts[3] = permission (or part of password if split)
        // parts[4+] = email (or parts of password/permission if split)
        
        // Better approach: require at least 4 parts (username, password, permission, email)
        // But handle the case where password or email might contain colons
        if (parts.length < 4) {
            sendMessage("ERROR:Invalid create user format. Expected: CREATE_USER:username:password:permission:email");
            return;
        }
        
        String username = parts[1];
        String password = parts[2];
        String firstName = parts.length > 3 ? parts[3] : "";
        String lastName = parts.length > 4 ? parts[4] : "";
        String permissionStr = parts.length > 5 ? parts[5] : "3";
        // Email is everything after permission (parts[6] and beyond, if any)
        String email = parts.length > 6 ? String.join(":", java.util.Arrays.copyOfRange(parts, 6, parts.length)) : "";
        
        int permissionValue;
        try {
            permissionValue = Integer.parseInt(permissionStr);
        } catch (NumberFormatException e) {
            sendMessage("ERROR:Invalid permission value: " + permissionStr);
            return;
        }
        
        createUserWithParams(username, password, firstName, lastName, permissionValue, email);
    }
    
    /**
     * Common method to create user with validated parameters
     */
    private void createUserWithParams(String username, String password, String firstName, String lastName, int permissionValue, String email) {
        // Check if user already exists
        if (userDAO.findByUsername(username) != null) {
            sendMessage("ERROR:Username already exists");
            return;
        }
        
        User.Permission permission = User.Permission.fromValue(permissionValue);
        
        // Validate username and password
        if (username == null || username.trim().isEmpty()) {
            sendMessage("ERROR:Username cannot be empty");
            return;
        }
        
        if (password == null || password.trim().isEmpty()) {
            sendMessage("ERROR:Password cannot be empty");
            return;
        }
        
        // Create new user
        User newUser = new User();
        newUser.setUsername(username.trim());
        newUser.setPassword(PasswordUtil.hashPassword(password));
        newUser.setPermission(permission);
        newUser.setEmail(email != null ? email.trim() : "");
        newUser.setFirstName(firstName != null && !firstName.trim().isEmpty() ? firstName.trim() : null);
        newUser.setLastName(lastName != null && !lastName.trim().isEmpty() ? lastName.trim() : null);
        newUser.setStatus(User.Status.OFFLINE);
        newUser.setBanned(false);
        
        try {
            if (userDAO.create(newUser)) {
                logDAO.create(new Log(currentUser.getId(), Log.LogType.PERMISSION_CHANGE));
                server.broadcastUserList();
                sendMessage("CREATE_USER_SUCCESS:User " + username + " created successfully with permission " + permission.name());
                System.out.println("User " + username + " created by " + currentUser.getUsername() + " with permission " + permission.name());
            } else {
                sendMessage("ERROR:Failed to create user - database error");
                System.err.println("Failed to create user " + username + " - check database connection and constraints");
            }
        } catch (Exception e) {
            sendMessage("ERROR:Failed to create user: " + e.getMessage());
            System.err.println("Error creating user: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Handle unban user request (Moderator and Admin only)
     */
    private void handleUnbanUser(String[] parts) {
        if (!authenticated) {
            sendMessage("ERROR:Not authenticated");
            return;
        }
        
        // Check permissions (Moderator = 2, Admin = 1)
        if (currentUser.getPermission() == User.Permission.NORMAL_USER) {
            sendMessage("ERROR:Insufficient permissions");
            return;
        }
        
        if (parts.length < 2) {
            sendMessage("ERROR:Invalid unban format");
            return;
        }
        
        String targetUsername = parts[1];
        User targetUser = userDAO.findByUsername(targetUsername);
        
        if (targetUser == null) {
            sendMessage("ERROR:User not found");
            return;
        }
        
        if (!targetUser.isBanned()) {
            sendMessage("ERROR:User is not banned");
            return;
        }
        
        // Unban the user
        userDAO.setBanned(targetUser.getId(), false);
        
        // Check if user is currently connected - if yes, set to online, else offline
        if (server.getConnectedUsers().containsKey(targetUsername)) {
            userDAO.updateStatus(targetUser.getId(), User.Status.ONLINE);
        } else {
            userDAO.updateStatus(targetUser.getId(), User.Status.OFFLINE);
        }
        
        // Log unban
        logDAO.create(new Log(currentUser.getId(), Log.LogType.BAN));
        
        // Broadcast updated user list immediately
        server.broadcastUserList();
        
        sendMessage("UNBAN_SUCCESS:" + targetUsername + " has been unbanned");
        System.out.println("User " + targetUsername + " unbanned by " + currentUser.getUsername());
    }
    
    /**
     * Handle search user request
     */
    private void handleSearchUser(String[] parts) {
        if (!authenticated) {
            sendMessage("ERROR:Not authenticated");
            return;
        }
        
        if (parts.length < 2) {
            sendMessage("ERROR:Invalid search format");
            return;
        }
        
        String searchUsername = parts[1];
        User user = userDAO.findByUsername(searchUsername);
        
        if (user == null) {
            sendMessage("SEARCH_RESULT:" + searchUsername + ":NOT_FOUND");
            return;
        }
        
        // Check if user is online
        boolean isOnline = server.getConnectedUsers().containsKey(searchUsername);
        String status = isOnline ? "online" : (user.isBanned() ? "banned" : user.getStatus().getValue());
        
        sendMessage("SEARCH_RESULT:" + searchUsername + ":" + status + ":" + user.getPermission().getValue() + ":" + user.isBanned());
    }
    
    /**
     * Handle logout request
     */
    private void handleLogout() {
        if (authenticated && currentUser != null) {
            userDAO.updateStatus(currentUser.getId(), User.Status.OFFLINE);
            logDAO.create(new Log(currentUser.getId(), Log.LogType.LOGOUT));
            System.out.println("User logged out: " + currentUser.getUsername());
        }
        disconnect();
    }
    
    /**
     * Send message to client
     */
    public void sendMessage(String message) {
        if (out != null) {
            out.println(message);
        }
    }
    
    /**
     * Send all messages (history) to client after login
     * Messages are sent in chronological order (oldest first)
     */
    private void sendAllMessages() {
        var allMessages = messageDAO.findAll();
        // Reverse the list to get chronological order (oldest first)
        // since findAll() returns DESC order
        java.util.Collections.reverse(allMessages);
        
        System.out.println("Sending " + allMessages.size() + " messages to client");
        for (Message msg : allMessages) {
            // Format timestamp as ISO-8601 string
            String timestampStr = msg.getTimestamp().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"));
            // Use a special separator to avoid issues with colons in timestamp and content
            String messageData = "MESSAGE|" + msg.getUsername() + "|" + timestampStr + "|" + msg.getContent();
            sendMessage(messageData);
            System.out.println("Sent message: " + msg.getUsername() + " - " + msg.getContent());
        }
        System.out.println("All " + allMessages.size() + " messages sent to client");
    }
    
    /**
     * Disconnect client
     */
    public void disconnect() {
        if (authenticated && currentUser != null) {
            server.unregisterUser(currentUser.getUsername());
            userDAO.updateStatus(currentUser.getId(), User.Status.OFFLINE);
        }
        server.removeClient(this);
        
        try {
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    /**
     * Check if client is authenticated
     */
    public boolean isAuthenticated() {
        return authenticated;
    }
    
    /**
     * Get current user
     */
    public User getCurrentUser() {
        return currentUser;
    }
}

