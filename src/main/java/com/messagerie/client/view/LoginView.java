package com.messagerie.client.view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.CompoundBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.ActionListener;

import static com.messagerie.client.view.ModernUI.*;

public class LoginView extends JFrame {
    
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JLabel statusLabel;
    
    public LoginView() {
        initializeComponents();
        setupLayout();
        applyModernStyle();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setTitle("Instant Messaging - Login");
        setResizable(false);
        pack();
        setLocationRelativeTo(null);
    }
    
    private void initializeComponents() {
        usernameField = new JTextField(25);
        passwordField = new JPasswordField(25);
        loginButton = new JButton("Login");
        statusLabel = new JLabel(" ");
        statusLabel.setHorizontalAlignment(SwingConstants.CENTER);
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        statusLabel.setPreferredSize(new Dimension(380, 40));
    }
    
    private void setupLayout() {
        setLayout(new BorderLayout());
        getContentPane().setBackground(BACKGROUND_DARK);
        
        JPanel mainContainer = new JPanel(new GridBagLayout());
        mainContainer.setBackground(BACKGROUND_DARK);
        mainContainer.setBorder(new EmptyBorder(80, 50, 80, 50));
        
        JPanel cardPanel = new JPanel(new GridBagLayout());
        cardPanel.setBackground(CARD_BACKGROUND);
        cardPanel.setBorder(new EmptyBorder(60, 60, 60, 60));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.CENTER;
        
        JLabel titleLabel = new JLabel("Instant Messaging");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 36));
        titleLabel.setForeground(TEXT_PRIMARY);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(0, 0, 12, 0);
        cardPanel.add(titleLabel, gbc);
        
        JLabel subtitleLabel = new JLabel("Connect to your account");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        subtitleLabel.setForeground(TEXT_SECONDARY);
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 48, 0);
        cardPanel.add(subtitleLabel, gbc);
        
        gbc.gridwidth = 1;
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;
        
        JLabel usernameLabel = new JLabel("Username");
        styleLabel(usernameLabel, true, 14);
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(0, 0, 10, 0);
        cardPanel.add(usernameLabel, gbc);
        
        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 28, 0);
        usernameField.setPreferredSize(new Dimension(380, 50));
        cardPanel.add(usernameField, gbc);
        
        JLabel passwordLabel = new JLabel("Password");
        styleLabel(passwordLabel, true, 14);
        gbc.gridy = 4;
        gbc.insets = new Insets(0, 0, 10, 0);
        cardPanel.add(passwordLabel, gbc);
        
        gbc.gridy = 5;
        gbc.insets = new Insets(0, 0, 28, 0);
        passwordField.setPreferredSize(new Dimension(380, 50));
        cardPanel.add(passwordField, gbc);
        
        gbc.gridy = 6;
        gbc.insets = new Insets(8, 0, 24, 0);
        cardPanel.add(statusLabel, gbc);
        
        gbc.gridy = 7;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(12, 0, 0, 0);
        loginButton.setPreferredSize(new Dimension(380, 52));
        cardPanel.add(loginButton, gbc);
        
        mainContainer.add(cardPanel, new GridBagConstraints());
        
        JPanel infoPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        infoPanel.setBackground(BACKGROUND_DARK);
        infoPanel.setBorder(new EmptyBorder(40, 0, 0, 0));
        
        add(mainContainer, BorderLayout.CENTER);
        add(infoPanel, BorderLayout.SOUTH);
    }
    
    private void applyModernStyle() {
        styleTextField(usernameField);
        stylePasswordField(passwordField);
        styleButton(loginButton, true);
        styleLabel(statusLabel, false, 13);
    }
    
    public String getUsername() {
        return usernameField.getText().trim();
    }
    
    public String getPassword() {
        return new String(passwordField.getPassword());
    }
    
    public void setStatus(String status) {
        final String statusToDisplay = status;
        SwingUtilities.invokeLater(() -> {
            try {
                statusLabel.setText(statusToDisplay);
                
                if (statusToDisplay.contains("Error") || 
                    statusToDisplay.contains("banned") || statusToDisplay.contains("incorrect") ||
                    statusToDisplay.contains("lost")) {
                    statusLabel.setForeground(ERROR_COLOR);
                } else {
                    statusLabel.setForeground(SUCCESS_COLOR);
                }
                
                statusLabel.setVisible(true);
                statusLabel.setMinimumSize(new Dimension(380, 40));
                statusLabel.setPreferredSize(new Dimension(380, 40));
                
                statusLabel.revalidate();
                statusLabel.repaint();
                
                loginButton.setEnabled(true);
                loginButton.repaint();
                
                if (statusToDisplay.contains("Error") || 
                    statusToDisplay.contains("banned") || statusToDisplay.contains("incorrect") ||
                    statusToDisplay.contains("lost")) {
                    usernameField.requestFocus();
                    usernameField.selectAll();
                }
                
                revalidate();
                repaint();
            } catch (Exception e) {
                System.err.println("LoginView: Error setting status: " + e.getMessage());
                e.printStackTrace();
            }
        });
    }
    
    public void clearStatus() {
        SwingUtilities.invokeLater(() -> {
            statusLabel.setText(" ");
            statusLabel.setVisible(true);
        });
    }
    
    public void setLoginButtonListener(ActionListener listener) {
        loginButton.addActionListener(listener);
        usernameField.addActionListener(listener);
        passwordField.addActionListener(listener);
    }
    
    public void clearFields() {
        usernameField.setText("");
        passwordField.setText("");
    }
    
    public void clearPasswordField() {
        passwordField.setText("");
    }
    
    public void focusUsernameField() {
        usernameField.requestFocus();
    }
    
    public void focusPasswordField() {
        passwordField.requestFocus();
    }
    
    public JButton getLoginButton() {
        return loginButton;
    }
}
