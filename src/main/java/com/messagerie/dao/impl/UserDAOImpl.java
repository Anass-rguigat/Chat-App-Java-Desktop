package com.messagerie.dao.impl;

import com.messagerie.dao.UserDAO;
import com.messagerie.model.User;
import com.messagerie.util.DatabaseConnection;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC implementation of UserDAO
 */
public class UserDAOImpl implements UserDAO {
    
    private DatabaseConnection dbConnection;
    
    public UserDAOImpl() {
        this.dbConnection = DatabaseConnection.getInstance();
    }
    
    @Override
    public User findByUsername(String username) {
        String sql = "SELECT * FROM USER WHERE USERNAME = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToUser(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    @Override
    public User findById(int id) {
        String sql = "SELECT * FROM USER WHERE ID = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToUser(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    @Override
    public List<User> findAll() {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM USER ORDER BY USERNAME";
        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                users.add(mapResultSetToUser(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return users;
    }
    
    @Override
    public boolean create(User user) {
        String sql = "INSERT INTO USER (USERNAME, FIRST_NAME, LAST_NAME, EMAIL, PASSWORD, PERMISSION, STATUS, BANNED) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, user.getUsername());
            // Handle null values for optional fields
            String firstName = user.getFirstName();
            stmt.setString(2, (firstName != null && !firstName.isEmpty()) ? firstName : null);
            String lastName = user.getLastName();
            stmt.setString(3, (lastName != null && !lastName.isEmpty()) ? lastName : null);
            String email = user.getEmail();
            stmt.setString(4, (email != null && !email.isEmpty()) ? email : null);
            stmt.setString(5, user.getPassword());
            stmt.setInt(6, user.getPermission().getValue());
            stmt.setString(7, user.getStatus().getValue());
            stmt.setBoolean(8, user.isBanned());
            
            int affectedRows = stmt.executeUpdate();
            if (affectedRows > 0) {
                ResultSet rs = stmt.getGeneratedKeys();
                if (rs.next()) {
                    user.setId(rs.getInt(1));
                }
                System.out.println("User created successfully: " + user.getUsername() + " (ID: " + user.getId() + ")");
                return true;
            }
        } catch (SQLException e) {
            System.err.println("SQL Error creating user: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("Error creating user: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }
    
    @Override
    public boolean update(User user) {
        String sql = "UPDATE USER SET USERNAME = ?, FIRST_NAME = ?, LAST_NAME = ?, EMAIL = ?, PASSWORD = ?, PERMISSION = ?, STATUS = ?, BANNED = ?, LAST_CONNECTION_TIME = ? WHERE ID = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, user.getUsername());
            stmt.setString(2, user.getFirstName());
            stmt.setString(3, user.getLastName());
            stmt.setString(4, user.getEmail());
            stmt.setString(5, user.getPassword());
            stmt.setInt(6, user.getPermission().getValue());
            stmt.setString(7, user.getStatus().getValue());
            stmt.setBoolean(8, user.isBanned());
            if (user.getLastConnectionTime() != null) {
                stmt.setTimestamp(9, Timestamp.valueOf(user.getLastConnectionTime()));
            } else {
                stmt.setNull(9, Types.TIMESTAMP);
            }
            stmt.setInt(10, user.getId());
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    @Override
    public boolean updateStatus(int userId, User.Status status) {
        String sql = "UPDATE USER SET STATUS = ? WHERE ID = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, status.getValue());
            stmt.setInt(2, userId);
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    @Override
    public boolean updatePermission(int userId, User.Permission permission) {
        String sql = "UPDATE USER SET PERMISSION = ? WHERE ID = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, permission.getValue());
            stmt.setInt(2, userId);
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    @Override
    public boolean setBanned(int userId, boolean banned) {
        String sql = "UPDATE USER SET BANNED = ?, STATUS = ? WHERE ID = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setBoolean(1, banned);
            stmt.setString(2, banned ? User.Status.BANNED.getValue() : User.Status.OFFLINE.getValue());
            stmt.setInt(3, userId);
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    @Override
    public boolean updateLastConnectionTime(int userId) {
        String sql = "UPDATE USER SET LAST_CONNECTION_TIME = ? WHERE ID = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setTimestamp(1, Timestamp.valueOf(LocalDateTime.now()));
            stmt.setInt(2, userId);
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    /**
     * Map ResultSet to User object
     */
    private User mapResultSetToUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getInt("ID"));
        user.setUsername(rs.getString("USERNAME"));
        user.setFirstName(rs.getString("FIRST_NAME"));
        user.setLastName(rs.getString("LAST_NAME"));
        user.setEmail(rs.getString("EMAIL"));
        user.setPassword(rs.getString("PASSWORD"));
        user.setPermission(User.Permission.fromValue(rs.getInt("PERMISSION")));
        user.setBanned(rs.getBoolean("BANNED"));
        user.setStatus(User.Status.fromValue(rs.getString("STATUS")));
        
        Timestamp timestamp = rs.getTimestamp("LAST_CONNECTION_TIME");
        if (timestamp != null) {
            user.setLastConnectionTime(timestamp.toLocalDateTime());
        }
        
        return user;
    }
}

