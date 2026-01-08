package com.messagerie.dao.impl;

import com.messagerie.dao.LogDAO;
import com.messagerie.model.Log;
import com.messagerie.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC implementation of LogDAO
 */
public class LogDAOImpl implements LogDAO {
    
    private DatabaseConnection dbConnection;
    
    public LogDAOImpl() {
        this.dbConnection = DatabaseConnection.getInstance();
    }
    
    @Override
    public Log findById(int id) {
        String sql = "SELECT * FROM LOG WHERE ID = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToLog(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    @Override
    public List<Log> findAll() {
        List<Log> logs = new ArrayList<>();
        String sql = "SELECT * FROM LOG ORDER BY TIMESTAMP DESC";
        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                logs.add(mapResultSetToLog(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return logs;
    }
    
    @Override
    public List<Log> findByUserId(int userId) {
        List<Log> logs = new ArrayList<>();
        String sql = "SELECT * FROM LOG WHERE USER_ID = ? ORDER BY TIMESTAMP DESC";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                logs.add(mapResultSetToLog(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return logs;
    }
    
    @Override
    public boolean create(Log log) {
        String sql = "INSERT INTO LOG (USER_ID, TIMESTAMP, TYPE) VALUES (?, ?, ?)";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            if (log.getUserId() != null) {
                stmt.setInt(1, log.getUserId());
            } else {
                stmt.setNull(1, Types.INTEGER);
            }
            stmt.setTimestamp(2, Timestamp.valueOf(log.getTimestamp()));
            stmt.setString(3, log.getType().name());
            
            int affectedRows = stmt.executeUpdate();
            if (affectedRows > 0) {
                ResultSet rs = stmt.getGeneratedKeys();
                if (rs.next()) {
                    log.setId(rs.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    /**
     * Map ResultSet to Log object
     */
    private Log mapResultSetToLog(ResultSet rs) throws SQLException {
        Log log = new Log();
        log.setId(rs.getInt("ID"));
        
        int userId = rs.getInt("USER_ID");
        if (!rs.wasNull()) {
            log.setUserId(userId);
        }
        
        Timestamp timestamp = rs.getTimestamp("TIMESTAMP");
        if (timestamp != null) {
            log.setTimestamp(timestamp.toLocalDateTime());
        }
        
        String typeStr = rs.getString("TYPE");
        if (typeStr != null) {
            try {
                log.setType(Log.LogType.valueOf(typeStr));
            } catch (IllegalArgumentException e) {
                // Default type if invalid
                log.setType(Log.LogType.MESSAGE_SENT);
            }
        }
        
        return log;
    }
}

