package com.messagerie.client.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class MessageModel {
    
    private String username;
    private LocalDateTime timestamp;
    private String content;
    
    public MessageModel(String username, LocalDateTime timestamp, String content) {
        this.username = username;
        this.timestamp = timestamp;
        this.content = content;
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
    
    public String getFormattedMessage() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");
        return username + " · " + timestamp.format(formatter) + "\n" + content;
    }
    
    @Override
    public String toString() {
        return getFormattedMessage();
    }
}

