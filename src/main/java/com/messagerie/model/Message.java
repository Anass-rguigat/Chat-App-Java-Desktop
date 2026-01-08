package com.messagerie.model;

import java.time.LocalDateTime;

/**
 * Message model class
 * Represents a message in the messaging system
 */
public class Message {
    
    private int id;
    private int userId;
    private String username; // Added for easier display
    private LocalDateTime timestamp;
    private String content;
    
    public Message() {
        this.timestamp = LocalDateTime.now();
    }
    
    public Message(int userId, String content) {
        this();
        this.userId = userId;
        this.content = content;
    }
    
    public Message(int userId, String username, String content) {
        this(userId, content);
        this.username = username;
    }
    
    // Getters and Setters
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public int getUserId() {
        return userId;
    }
    
    public void setUserId(int userId) {
        this.userId = userId;
    }
    
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    
    public LocalDateTime getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
    
    public String getContent() {
        return content;
    }
    
    public void setContent(String content) {
        this.content = content;
    }
    
    @Override
    public String toString() {
        return "Message{" +
                "id=" + id +
                ", userId=" + userId +
                ", username='" + username + '\'' +
                ", timestamp=" + timestamp +
                ", content='" + content + '\'' +
                '}';
    }
}

