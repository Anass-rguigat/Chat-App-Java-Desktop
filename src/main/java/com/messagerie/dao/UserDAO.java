package com.messagerie.dao;

import com.messagerie.model.User;
import java.util.List;

/**
 * DAO interface for User entity
 */
public interface UserDAO {
    
    /**
     * Find user by username
     */
    User findByUsername(String username);
    
    /**
     * Find user by ID
     */
    User findById(int id);
    
    /**
     * Get all users
     */
    List<User> findAll();
    
    /**
     * Create a new user
     */
    boolean create(User user);
    
    /**
     * Update user
     */
    boolean update(User user);
    
    /**
     * Update user status
     */
    boolean updateStatus(int userId, User.Status status);
    
    /**
     * Update user permission
     */
    boolean updatePermission(int userId, User.Permission permission);
    
    /**
     * Ban or unban a user
     */
    boolean setBanned(int userId, boolean banned);
    
    /**
     * Update last connection time
     */
    boolean updateLastConnectionTime(int userId);
}

