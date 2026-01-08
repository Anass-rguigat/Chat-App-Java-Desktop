package com.messagerie.client.controller;

import com.messagerie.client.network.SocketClient;
import com.messagerie.client.view.LoginView;

import javax.swing.SwingUtilities;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class AuthController {
    
    private LoginView loginView;
    private SocketClient socketClient;
    private ChatController chatController;
    
    public AuthController() {
        this.loginView = new LoginView();
        this.socketClient = new SocketClient();
        setupListeners();
    }
    
    private void setupListeners() {
        loginView.setLoginButtonListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleLogin();
            }
        });
    }
    
    private void handleLogin() {
        String username = loginView.getUsername();
        String password = loginView.getPassword();
        
        loginView.clearStatus();
        
        if (username.isEmpty() && password.isEmpty()) {
            loginView.setStatus("Please enter username and password");
            return;
        }
        
        if (username.isEmpty()) {
            loginView.setStatus("Please enter username");
            return;
        }
        
        if (password.isEmpty()) {
            loginView.setStatus("Please enter password");
            return;
        }
        
        if (socketClient.isConnected()) {
            socketClient.disconnect();
        }
        
        if (!socketClient.connect()) {
            loginView.setStatus("Error: Unable to connect to server");
            return;
        }
        
        socketClient.setMessageListener(new SocketClient.MessageListener() {
            @Override
            public void onMessageReceived(String message) {
                SwingUtilities.invokeLater(() -> handleServerResponse(message));
            }
            
            @Override
            public void onConnectionLost() {
                SwingUtilities.invokeLater(() -> {
                    if (loginView.isVisible()) {
                        loginView.setStatus("Connection lost. Please try again.");
                        socketClient.disconnect();
                    }
                });
            }
        });
        
        String loginMessage = "LOGIN:" + username + ":" + password;
        socketClient.sendMessage(loginMessage);
    }
    
    private void handleServerResponse(String message) {
        if (!loginView.isVisible()) {
            return;
        }
        
        System.out.println("AuthController: Received message from server: " + message);
        
        if (message.startsWith("LOGIN_SUCCESS:")) {
            String[] parts = message.split(":");
            if (parts.length >= 3) {
                String username = parts[1];
                int permissionValue = Integer.parseInt(parts[2]);
                com.messagerie.client.model.UserModel.Permission permission = 
                    com.messagerie.client.model.UserModel.Permission.fromValue(permissionValue);
                
                socketClient.setMessageListener(null);
                
                loginView.setVisible(false);
                loginView.dispose();
                
                chatController = new ChatController(socketClient, username, permission);
                chatController.show();
            }
        } else if (message.startsWith("LOGIN_FAILED:")) {
            String errorMsg = message.substring("LOGIN_FAILED:".length());
            
            String displayMsg;
            if (errorMsg.contains("banned")) {
                displayMsg = "You are banned from this server. Contact an administrator.";
            } else if (errorMsg.contains("incorrect") || errorMsg.contains("Invalid") || errorMsg.contains("not found")) {
                displayMsg = "Invalid login credentials";
            } else if (errorMsg.contains("already connected")) {
                displayMsg = "This user is already connected";
            } else if (errorMsg.contains("Please enter")) {
                displayMsg = errorMsg;
            } else {
                displayMsg = errorMsg;
            }
            
            loginView.setStatus(displayMsg);
            loginView.getLoginButton().setEnabled(true);
            loginView.clearPasswordField();
            socketClient.disconnect();
            socketClient = new SocketClient();
        }
    }
    
    public void show() {
        loginView.setVisible(true);
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            AuthController controller = new AuthController();
            controller.show();
        });
    }
}

