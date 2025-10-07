package com.trainticket.service;

import com.trainticket.model.Passenger;
import com.trainticket.util.DatabaseUtil;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PassengerService {
    
    public Passenger addPassenger(Passenger passenger) throws SQLException {
        String sql = "INSERT INTO passengers (user_id, name, id_card_number, id_card_photo) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setLong(1, passenger.getUserId());
            stmt.setString(2, passenger.getName());
            stmt.setString(3, passenger.getIdCardNumber());
            stmt.setString(4, passenger.getIdCardPhoto());
            
            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Creating passenger failed, no rows affected.");
            }

            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    passenger.setPassengerId(generatedKeys.getLong(1));
                } else {
                    throw new SQLException("Creating passenger failed, no ID obtained.");
                }
            }
            return passenger;
        }
    }
    
    public boolean deletePassenger(Long passengerId) throws SQLException {
        // 检查是否有关联的订单
        if (hasRelatedOrders(passengerId)) {
            throw new SQLException("该乘客有关联的订单，无法删除");
        }

        String sql = "DELETE FROM passengers WHERE passenger_id = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, passengerId);
            
            return stmt.executeUpdate() > 0;
        }
    }
    
    public List<Passenger> getPassengersByUserId(Long userId) throws SQLException {
        String sql = "SELECT p.*, u.username FROM passengers p " +
                    "JOIN users u ON p.user_id = u.user_id " +
                    "WHERE p.user_id = ?";
        List<Passenger> passengers = new ArrayList<>();
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, userId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    passengers.add(mapResultSetToPassenger(rs));
                }
            }
        }
        return passengers;
    }

    public List<Passenger> getAllPassengers() throws SQLException {
        String sql = "SELECT p.*, u.username FROM passengers p " +
                    "JOIN users u ON p.user_id = u.user_id";
        List<Passenger> passengers = new ArrayList<>();
        
        try (Connection conn = DatabaseUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                passengers.add(mapResultSetToPassenger(rs));
            }
        }
        return passengers;
    }
    
    public Passenger getPassengerById(Long passengerId) throws SQLException {
        String sql = "SELECT p.*, u.username FROM passengers p " +
                    "JOIN users u ON p.user_id = u.user_id " +
                    "WHERE p.passenger_id = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, passengerId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToPassenger(rs);
                }
            }
        }
        return null;
    }
    
    private boolean isIdCardNumberExists(String idCardNumber) throws SQLException {
        String sql = "SELECT COUNT(*) FROM passengers WHERE id_card_number = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, idCardNumber);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    private boolean hasRelatedOrders(Long passengerId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM orders WHERE passenger_id = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, passengerId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }
    
    private Passenger mapResultSetToPassenger(ResultSet rs) throws SQLException {
        Passenger passenger = new Passenger();
        passenger.setPassengerId(rs.getLong("passenger_id"));
        passenger.setUserId(rs.getLong("user_id"));
        passenger.setName(rs.getString("name"));
        passenger.setIdCardNumber(rs.getString("id_card_number"));
        passenger.setIdCardPhoto(rs.getString("id_card_photo"));
        passenger.setCreatedAt(rs.getTimestamp("created_at"));
        passenger.setUpdatedAt(rs.getTimestamp("updated_at"));
        passenger.setUsername(rs.getString("username"));
        return passenger;
    }

    public boolean updatePassenger(Passenger passenger) throws SQLException {
        // 检查身份证号是否已被其他乘客使用
        String checkSql = "SELECT COUNT(*) FROM passengers WHERE id_card_number = ? AND passenger_id != ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
            
            checkStmt.setString(1, passenger.getIdCardNumber());
            checkStmt.setLong(2, passenger.getPassengerId());
            
            try (ResultSet rs = checkStmt.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) {
                    throw new SQLException("该身份证号已被其他乘客使用");
                }
            }
        }

        String sql = "UPDATE passengers SET name = ?, id_card_number = ?, id_card_photo = ? WHERE passenger_id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, passenger.getName());
            stmt.setString(2, passenger.getIdCardNumber());
            stmt.setString(3, passenger.getIdCardPhoto());
            stmt.setLong(4, passenger.getPassengerId());
            
            return stmt.executeUpdate() > 0;
        }
    }
} 