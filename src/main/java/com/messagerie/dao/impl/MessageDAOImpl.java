package com.messagerie.dao.impl;

import com.messagerie.dao.MessageDAO;
import com.messagerie.dao.UserDAO;
import com.messagerie.model.Message;
import com.messagerie.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC implementation of MessageDAO
 */
public class MessageDAOImpl implements MessageDAO {
    
    private DatabaseConnection dbConnection;
    private UserDAO userDAO;
    
    public MessageDAOImpl() {
        this.dbConnection = DatabaseConnection.getInstance();
        this.userDAO = new com.messagerie.dao.impl.UserDAOImpl();
    }
    
    @Override
    public Message findById(int id) {
        String sql = "SELECT * FROM MESSAGE WHERE ID = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToMessage(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    @Override
    public List<Message> findAll() {
        List<Message> messages = new ArrayList<>();
        String sql = "SELECT * FROM MESSAGE ORDER BY TIMESTAMP DESC";
        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                messages.add(mapResultSetToMessage(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return messages;
    }
    
    @Override
    public List<Message> findRecent(int limit) {
        List<Message> messages = new ArrayList<>();
        String sql = "SELECT * FROM MESSAGE ORDER BY TIMESTAMP DESC LIMIT ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, limit);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                messages.add(mapResultSetToMessage(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        // Reverse to get chronological order
        List<Message> reversed = new ArrayList<>();
        for (int i = messages.size() - 1; i >= 0; i--) {
            reversed.add(messages.get(i));
        }
        return reversed;
    }
    
    @Override
    public boolean create(Message message) {
        String sql = "INSERT INTO MESSAGE (USER_ID, TIMESTAMP, CONTENT) VALUES (?, ?, ?)";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setInt(1, message.getUserId());
            stmt.setTimestamp(2, Timestamp.valueOf(message.getTimestamp()));
            stmt.setString(3, message.getContent());
            
            int affectedRows = stmt.executeUpdate();
            if (affectedRows > 0) {
                ResultSet rs = stmt.getGeneratedKeys();
                if (rs.next()) {
                    message.setId(rs.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    /**
     * Map ResultSet to Message object
     */
    private Message mapResultSetToMessage(ResultSet rs) throws SQLException {
        Message message = new Message();
        message.setId(rs.getInt("ID"));
        message.setUserId(rs.getInt("USER_ID"));
        
        Timestamp timestamp = rs.getTimestamp("TIMESTAMP");
        if (timestamp != null) {
            message.setTimestamp(timestamp.toLocalDateTime());
        }
        
        message.setContent(rs.getString("CONTENT"));
        
        // Get username from userDAO
        var user = userDAO.findById(message.getUserId());
        if (user != null) {
            message.setUsername(user.getUsername());
        }
        
        return message;
    }
}

