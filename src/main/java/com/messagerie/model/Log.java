package com.messagerie.model;

import java.time.LocalDateTime;

/**
 * Log model class
 * Represents a log entry in the system
 */
public class Log {
    
    public enum LogType {
        LOGIN,
        LOGOUT,
        MESSAGE_SENT,
        BAN,
        STATUS_UPDATE,
        PERMISSION_CHANGE
    }
    
    private int id;
    private Integer userId; // Can be null for system logs
    private LocalDateTime timestamp;
    private LogType type;
    
    public Log() {
        this.timestamp = LocalDateTime.now();
    }
    
    public Log(Integer userId, LogType type) {
        this();
        this.userId = userId;
        this.type = type;
    }
    
    // Getters and Setters
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public Integer getUserId() {
        return userId;
    }
    
    public void setUserId(Integer userId) {
        this.userId = userId;
    }
    
    public LocalDateTime getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
    
    public LogType getType() {
        return type;
    }
    
    public void setType(LogType type) {
        this.type = type;
    }
    
    @Override
    public String toString() {
        return "Log{" +
                "id=" + id +
                ", userId=" + userId +
                ", timestamp=" + timestamp +
                ", type=" + type +
                '}';
    }
}

