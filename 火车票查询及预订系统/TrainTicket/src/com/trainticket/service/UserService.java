package com.trainticket.service;

import com.trainticket.model.User;
import com.trainticket.model.Passenger;
import com.trainticket.util.DatabaseUtil;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.math.BigDecimal;

public class UserService {
    
    public List<User> searchUsers(String searchText) throws SQLException {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM users WHERE username LIKE ?";
        String searchPattern = "%" + searchText + "%";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, searchPattern);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    users.add(mapResultSetToUser(rs));
                }
            }
        }
        return users;
    }

    public List<User> getAllUsers() throws SQLException {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM users";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                users.add(mapResultSetToUser(rs));
            }
        }
        return users;
    }

    public User getUserById(Long userId) throws SQLException {
        String sql = "SELECT * FROM users WHERE user_id = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, userId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToUser(rs);
                }
            }
        }
        return null;
    }

    public User getUserByUsername(String username) throws SQLException {
        String sql = "SELECT * FROM users WHERE username = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, username);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToUser(rs);
                }
            }
        }
        return null;
    }

    public User login(String username, String password) throws SQLException {
        User user = getUserByUsername(username);
        if (user != null && user.getPassword().equals(password)) {
            return user;
        }
        return null;
    }

    public boolean register(User user) throws SQLException {
        // 检查用户名是否已存在
        if (getUserByUsername(user.getUsername()) != null) {
            return false;
        }

        String sql = "INSERT INTO users (username, password, balance, points, is_admin) VALUES (?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, user.getUsername());
            stmt.setString(2, user.getPassword());
            stmt.setBigDecimal(3, user.getBalance());
            stmt.setInt(4, user.getPoints());
            stmt.setBoolean(5, user.isAdmin());
            
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean updateUser(User user) throws SQLException {
        String sql = "UPDATE users SET username = ?, balance = ?, points = ?, is_admin = ? WHERE user_id = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, user.getUsername());
            stmt.setBigDecimal(2, user.getBalance());
            stmt.setInt(3, user.getPoints());
            stmt.setBoolean(4, user.isAdmin());
            stmt.setLong(5, user.getUserId());
            
            return stmt.executeUpdate() > 0;
        }
    }

    private User mapResultSetToUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setUserId(rs.getLong("user_id"));
        user.setUsername(rs.getString("username"));
        user.setPassword(rs.getString("password"));
        user.setBalance(rs.getBigDecimal("balance"));
        user.setPoints(rs.getInt("points"));
        user.setAdmin(rs.getBoolean("is_admin"));
        user.setCreatedAt(rs.getTimestamp("created_at"));
        user.setUpdatedAt(rs.getTimestamp("updated_at"));
        return user;
    }

    public boolean deleteUser(Long userId) throws SQLException {
        String sql = "DELETE FROM users WHERE user_id = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, userId);
            
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean updateBalance(Long userId, BigDecimal newBalance) throws SQLException {
        String sql = "UPDATE users SET balance = ? WHERE user_id = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setBigDecimal(1, newBalance);
            stmt.setLong(2, userId);
            
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean updatePoints(Long userId, int newPoints) throws SQLException {
        String sql = "UPDATE users SET points = ? WHERE user_id = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, newPoints);
            stmt.setLong(2, userId);
            
            return stmt.executeUpdate() > 0;
        }
    }

    public Passenger addPassenger(Passenger passenger) throws SQLException {
        String sql = "INSERT INTO passengers (user_id, name, id_card_number, id_card_photo) VALUES (?, ?, ?, ?)";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setLong(1, passenger.getUserId());
            stmt.setString(2, passenger.getName());
            stmt.setString(3, passenger.getIdCardNumber());
            stmt.setString(4, passenger.getIdCardPhoto());
            
            if (stmt.executeUpdate() > 0) {
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        passenger.setPassengerId(rs.getLong(1));
                        return passenger;
                    }
                }
            }
            return null;
        }
    }

    public boolean deletePassenger(Long passengerId, Long userId) throws SQLException {
        String sql = "DELETE FROM passengers WHERE passenger_id = ? AND user_id = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, passengerId);
            stmt.setLong(2, userId);
            
            return stmt.executeUpdate() > 0;
        }
    }

    public java.util.List<Passenger> getPassengersByUserId(Long userId) throws SQLException {
        String sql = "SELECT * FROM passengers WHERE user_id = ?";
        java.util.List<Passenger> passengers = new java.util.ArrayList<>();
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, userId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Passenger passenger = new Passenger();
                    passenger.setPassengerId(rs.getLong("passenger_id"));
                    passenger.setUserId(rs.getLong("user_id"));
                    passenger.setName(rs.getString("name"));
                    passenger.setIdCardNumber(rs.getString("id_card_number"));
                    passenger.setIdCardPhoto(rs.getString("id_card_photo"));
                    passenger.setCreatedAt(rs.getDate("created_at"));
                    passenger.setUpdatedAt(rs.getDate("updated_at"));
                    passengers.add(passenger);
                }
            }
        }
        return passengers;
    }
} 