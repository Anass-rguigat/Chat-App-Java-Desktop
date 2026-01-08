package com.messagerie.client.controller;

import com.messagerie.client.model.MessageModel;
import com.messagerie.client.model.UserModel;
import com.messagerie.client.network.SocketClient;
import com.messagerie.client.view.ChatView;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class ChatController {
    
    private ChatView chatView;
    private SocketClient socketClient;
    private String currentUsername;
    private UserModel.Permission currentPermission;
    private List<UserModel> userList;
    
    public ChatController(SocketClient socketClient, String username, UserModel.Permission permission) {
        this.socketClient = socketClient;
        this.currentUsername = username;
        this.currentPermission = permission;
        this.userList = new ArrayList<>();
        this.chatView = new ChatView(username, permission);
        
        setupListeners();
        setupMessageListener();
        requestUserList();
    }
    
    private void requestUserList() {
        if (socketClient != null && socketClient.isConnected()) {
            socketClient.sendMessage("REFRESH_USER_LIST");
            System.out.println("ChatController: Requested user list from server");
        }
    }
    
    private void setupListeners() {
        chatView.setSendButtonListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleSendMessage();
            }
        });
        
        chatView.setLogoutButtonListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleLogout();
            }
        });
        
        chatView.setBanButtonListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleBanUser();
            }
        });
        
        chatView.setChangePermissionButtonListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleChangePermission();
            }
        });
        
        chatView.setUnbanButtonListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleUnbanUser();
            }
        });
        
        chatView.setCreateUserButtonListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleCreateUser();
            }
        });
        
        chatView.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent windowEvent) {
                handleLogout();
            }
        });
    }
    
    private void setupMessageListener() {
        socketClient.setMessageListener(new SocketClient.MessageListener() {
            @Override
            public void onMessageReceived(String message) {
                handleServerMessage(message);
            }
            
            @Override
            public void onConnectionLost() {
                chatView.showError("Connection to server lost");
                chatView.dispose();
                System.exit(0);
            }
        });
    }
    
    private void handleServerMessage(String message) {
        if (message.startsWith("MESSAGE|") || message.startsWith("MESSAGE:")) {
            handleIncomingMessage(message);
        } else if (message.startsWith("USER_LIST:")) {
            handleUserList(message);
        } else if (message.startsWith("STATUS_UPDATE:")) {
            String[] parts = message.split(":");
            if (parts.length >= 3) {
                String username = parts[1];
                UserModel.Status status = UserModel.Status.fromValue(parts[2]);
                
                List<UserModel> updatedList = new ArrayList<>();
                for (UserModel user : userList) {
                    if (user.getUsername().equals(username)) {
                        updatedList.add(new UserModel(username, status, user.getPermission(), user.isBanned()));
                    } else {
                        updatedList.add(user);
                    }
                }
                userList = updatedList;
                chatView.updateUserList(userList);
            }
        } else if (message.startsWith("BANNED:")) {
            String reason = message.substring("BANNED:".length());
            chatView.showError("You have been banned: " + reason);
            handleLogout();
        } else if (message.startsWith("ERROR:")) {
            String error = message.substring("ERROR:".length());
            chatView.showError(error);
        } else if (message.startsWith("BAN_SUCCESS:")) {
            String info = message.substring("BAN_SUCCESS:".length());
            chatView.showInfo(info);
        } else if (message.startsWith("PERMISSION_CHANGE_SUCCESS:")) {
            String info = message.substring("PERMISSION_CHANGE_SUCCESS:".length());
            chatView.showInfo(info);
        } else if (message.startsWith("CREATE_USER_SUCCESS:")) {
            String info = message.substring("CREATE_USER_SUCCESS:".length());
            chatView.showInfo(info);
            socketClient.sendMessage("REFRESH_USER_LIST");
        } else if (message.startsWith("UNBAN_SUCCESS:")) {
            String info = message.substring("UNBAN_SUCCESS:".length());
            chatView.showInfo(info);
        }
    }
    
    private void handleIncomingMessage(String message) {
        String[] parts;
        
        if (message.startsWith("MESSAGE|")) {
            parts = message.split("\\|", 4);
            if (parts.length >= 4) {
                String username = parts[1];
                String timestampStr = parts[2];
                String content = parts[3];
                
                try {
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");
                    LocalDateTime timestamp = LocalDateTime.parse(timestampStr, formatter);
                    
                    MessageModel messageModel = new MessageModel(username, timestamp, content);
                    chatView.addMessage(messageModel);
                } catch (Exception e) {
                    System.err.println("Error parsing message timestamp: " + e.getMessage() + " - Message: " + message);
                    MessageModel messageModel = new MessageModel(username, LocalDateTime.now(), content);
                    chatView.addMessage(messageModel);
                }
            } else {
                System.err.println("Invalid message format (not enough parts): " + message + " - Parts: " + parts.length);
            }
        } else if (message.startsWith("MESSAGE:")) {
            String rest = message.substring("MESSAGE:".length());
            int firstColon = rest.indexOf(':');
            if (firstColon > 0) {
                String username = rest.substring(0, firstColon);
                String remaining = rest.substring(firstColon + 1);
                int tPos = remaining.indexOf('T');
                if (tPos > 0 && tPos + 8 < remaining.length()) {
                    String timestampStr = remaining.substring(0, tPos + 8 + 6);
                    String content = remaining.substring(tPos + 8 + 6 + 1);
                    
                    try {
                        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");
                        LocalDateTime timestamp = LocalDateTime.parse(timestampStr, formatter);
                        MessageModel messageModel = new MessageModel(username, timestamp, content);
                        chatView.addMessage(messageModel);
                    } catch (Exception e) {
                        System.err.println("Error parsing old format: " + e.getMessage());
                    }
                }
            }
        } else {
            System.err.println("Invalid message format: " + message.substring(0, Math.min(50, message.length())));
        }
    }
    
    private void handleUserList(String message) {
        String data = message.substring("USER_LIST:".length());
        
        List<UserModel> newUserList = new ArrayList<>();
        
        if (!data.isEmpty()) {
            String[] userEntries = data.split(";");
            for (String entry : userEntries) {
                if (!entry.isEmpty()) {
                    String[] parts = entry.split(",");
                    if (parts.length >= 4) {
                        String username = parts[0];
                        UserModel.Status status = UserModel.Status.fromValue(parts[1]);
                        int permissionValue = Integer.parseInt(parts[2]);
                        UserModel.Permission permission = UserModel.Permission.fromValue(permissionValue);
                        boolean banned = Boolean.parseBoolean(parts[3]);
                        
                        newUserList.add(new UserModel(username, status, permission, banned));
                    }
                }
            }
        }
        
        userList = newUserList;
        chatView.updateUserList(userList);
    }
    
    private void handleSendMessage() {
        String messageText = chatView.getMessageText().trim();
        if (!messageText.isEmpty()) {
            String message = "MESSAGE:" + messageText;
            socketClient.sendMessage(message);
            chatView.clearMessageField();
        }
    }
    
    private void handleBanUser() {
        String selectedUser = chatView.getSelectedUser();
        if (selectedUser == null || selectedUser.isEmpty()) {
            chatView.showError("Please select a user to ban");
            return;
        }
        
        if (selectedUser.equals(currentUsername)) {
            chatView.showError("Cannot ban yourself");
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(
            chatView,
            "Are you sure you want to ban " + selectedUser + "?",
            "Confirm Ban",
            JOptionPane.YES_NO_OPTION
        );
        
        if (confirm == JOptionPane.YES_OPTION) {
            String message = "BAN_USER:" + selectedUser;
            socketClient.sendMessage(message);
        }
    }
    
    private void handleChangePermission() {
        String selectedUser = chatView.getSelectedUser();
        if (selectedUser == null || selectedUser.isEmpty()) {
            chatView.showError("Please select a user");
            return;
        }
        
        if (selectedUser.equals(currentUsername)) {
            chatView.showError("Cannot change your own permission");
            return;
        }
        
        String permissionStr = chatView.showPermissionDialog();
        if (permissionStr != null) {
            String message = "CHANGE_PERMISSION:" + selectedUser + ":" + permissionStr;
            socketClient.sendMessage(message);
        }
    }
    
    private void handleUnbanUser() {
        String selectedUser = chatView.getSelectedUser();
        if (selectedUser == null || selectedUser.isEmpty()) {
            chatView.showError("Please select a user to unban");
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(
            chatView,
            "Are you sure you want to unban " + selectedUser + "?",
            "Confirm Unban",
            JOptionPane.YES_NO_OPTION
        );
        
        if (confirm == JOptionPane.YES_OPTION) {
            String message = "UNBAN_USER:" + selectedUser;
            socketClient.sendMessage(message);
        }
    }
    
    private void handleCreateUser() {
        JPanel panel = new JPanel(new GridLayout(7, 2, 5, 5));
        JTextField usernameField = new JTextField(20);
        JPasswordField passwordField = new JPasswordField(20);
        JTextField firstNameField = new JTextField(20);
        JTextField lastNameField = new JTextField(20);
        JComboBox<String> permissionCombo = new JComboBox<>(new String[]{"1 - Admin", "2 - Moderator", "3 - Normal User"});
        JTextField emailField = new JTextField(20);
        
        panel.add(new JLabel("Username:"));
        panel.add(usernameField);
        panel.add(new JLabel("Password:"));
        panel.add(passwordField);
        panel.add(new JLabel("First Name:"));
        panel.add(firstNameField);
        panel.add(new JLabel("Last Name:"));
        panel.add(lastNameField);
        panel.add(new JLabel("Permission:"));
        panel.add(permissionCombo);
        panel.add(new JLabel("Email (optional):"));
        panel.add(emailField);
        
        int result = JOptionPane.showConfirmDialog(
            chatView,
            panel,
            "Create New User",
            JOptionPane.OK_CANCEL_OPTION
        );
        
        if (result == JOptionPane.OK_OPTION) {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword());
            String firstName = firstNameField.getText().trim();
            String lastName = lastNameField.getText().trim();
            String permission = ((String) permissionCombo.getSelectedItem()).split(" - ")[0];
            String email = emailField.getText().trim();
            
            if (username.isEmpty() || password.isEmpty()) {
                chatView.showError("Username and password are required");
                return;
            }
            
            String message = "CREATE_USER:" + username + ":" + password + ":" + firstName + ":" + lastName + ":" + permission + ":" + email;
            socketClient.sendMessage(message);
        }
    }
    
    private void handleLogout() {
        socketClient.sendMessage("LOGOUT");
        socketClient.disconnect();
        chatView.dispose();
        System.exit(0);
    }
    
    public void show() {
        chatView.setVisible(true);
        requestUserList();
    }
}

