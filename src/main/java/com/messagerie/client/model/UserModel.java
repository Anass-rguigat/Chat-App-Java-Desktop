package com.messagerie.client.model;

public class UserModel {
    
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
    
    private String username;
    private Permission permission;
    private Status status;
    private boolean banned;
    
    public UserModel(String username, Status status, Permission permission, boolean banned) {
        this.username = username;
        this.status = status;
        this.permission = permission;
        this.banned = banned;
    }
    
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    
    public Permission getPermission() {
        return permission;
    }
    
    public void setPermission(Permission permission) {
        this.permission = permission;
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
        String statusText = banned ? " [BANNED]" : "";
        return username + 
               (permission == Permission.ADMIN ? " [Admin]" : 
                permission == Permission.MODERATOR ? " [Mod]" : "") + statusText;
    }
}

