package com.messagerie.dao;

import com.messagerie.model.Log;
import java.util.List;

/**
 * DAO interface for Log entity
 */
public interface LogDAO {
    
    /**
     * Find log by ID
     */
    Log findById(int id);
    
    /**
     * Get all logs
     */
    List<Log> findAll();
    
    /**
     * Get logs by user ID
     */
    List<Log> findByUserId(int userId);
    
    /**
     * Create a new log entry
     */
    boolean create(Log log);
}

