package com.messagerie.dao;

import com.messagerie.model.Message;
import java.util.List;

/**
 * DAO interface for Message entity
 */
public interface MessageDAO {
    
    /**
     * Find message by ID
     */
    Message findById(int id);
    
    /**
     * Get all messages
     */
    List<Message> findAll();
    
    /**
     * Get recent messages (for chat history)
     */
    List<Message> findRecent(int limit);
    
    /**
     * Create a new message
     */
    boolean create(Message message);
}

