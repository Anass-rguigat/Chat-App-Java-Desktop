package com.messagerie.model;

import java.time.LocalDateTime;

/**
 * User model class
 * Represents a user in the messaging system
 */
public class User {
    
    public enum Permission {
        ADMIN(1),
        MODERATOR(2),
        NORMAL_USER(3);
        
        private final int value;
        
        Permission(int value) {
            this.value = value;
        }
        
        public int getValue() {
            return value;
        }
        
        public static Permission fromValue(int value) {
            for (Permission p : Permission.values()) {
                if (p.value == value) {
                    return p;
                }
            }
            return NORMAL_USER;
        }
    }
    
    public enum Status {
        ONLINE("online"),
        OFFLINE("offline"),
        AWAY("away"),
        BANNED("banned");
        
        private final String value;
        
        Status(String value) {
            this.value = value;
        }
        
        public String getValue() {
            return value;
        }
        
        public static Status fromValue(String value) {
            for (Status s : Status.values()) {
                if (s.value.equalsIgnoreCase(value)) {
                    return s;
                }
            }
            return OFFLINE;
        }
    }
    
    private int id;
    private String username;
    private String firstName;
    private String lastName;
    private String email;
    private String password;
    private Permission permission;
    private LocalDateTime lastConnectionTime;
    private Status status;
    private boolean banned;
    
    public User() {
        this.status = Status.OFFLINE;
        this.banned = false;
        this.permission = Permission.NORMAL_USER;
    }
    
    public User(String username, String password, Permission permission) {
        this();
        this.username = username;
        this.password = password;
        this.permission = permission;
    }
    
    // Getters and Setters
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    
    public String getFirstName() {
        return firstName;
    }
    
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }
    
    public String getLastName() {
        return lastName;
    }
    
    public void setLastName(String lastName) {
        this.lastName = lastName;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public String getPassword() {
        return password;
    }
    
    public void setPassword(String password) {
        this.password = password;
    }
    
    public Permission getPermission() {
        return permission;
    }
    
    public void setPermission(Permission permission) {
        this.permission = permission;
    }
    
    public LocalDateTime getLastConnectionTime() {
        return lastConnectionTime;
    }
    
    public void setLastConnectionTime(LocalDateTime lastConnectionTime) {
        this.lastConnectionTime = lastConnectionTime;
    }
    
    public Status getStatus() {
        return status;
    }
    
    public void setStatus(Status status) {
        this.status = status;
    }
    
    public boolean isBanned() {
        return banned;
    }
    
    public void setBanned(boolean banned) {
        this.banned = banned;
    }
    
    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", username='" + username + '\'' +
                ", permission=" + permission +
                ", status=" + status +
                ", banned=" + banned +
                '}';
    }
}

