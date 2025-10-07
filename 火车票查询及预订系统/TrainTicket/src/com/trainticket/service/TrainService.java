package com.trainticket.service;

import com.trainticket.model.Train;
import com.trainticket.util.DatabaseUtil;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.math.BigDecimal;

public class TrainService {
    
    public Train addTrain(Train train) throws SQLException {
        String sql = "INSERT INTO trains (train_number, departure_city_id, arrival_city_id, " +
                    "departure_time, arrival_time, price, total_seats, remaining_seats) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            // 检查车次号是否已存在
            if (isTrainNumberExists(train.getTrainNumber())) {
                return null;
            }
            
            stmt.setString(1, train.getTrainNumber());
            stmt.setLong(2, train.getDepartureCityId());
            stmt.setLong(3, train.getArrivalCityId());
            stmt.setTime(4, train.getDepartureTime());
            stmt.setTime(5, train.getArrivalTime());
            stmt.setBigDecimal(6, train.getPrice());
            stmt.setInt(7, train.getTotalSeats());
            stmt.setInt(8, train.getTotalSeats());
            
            if (stmt.executeUpdate() > 0) {
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        train.setTrainId(rs.getLong(1));
                        return train;
                    }
                }
            }
            return null;
        }
    }
    
    public boolean updateTrain(Train train) throws SQLException {
        String sql = "UPDATE trains SET train_number = ?, departure_city_id = ?, arrival_city_id = ?, " +
                    "departure_time = ?, arrival_time = ?, price = ?, total_seats = ?, remaining_seats = ? " +
                    "WHERE train_id = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            // 如果车次号被修改，检查新车次号是否已存在
            Train existingTrain = getTrainById(train.getTrainId());
            if (!existingTrain.getTrainNumber().equals(train.getTrainNumber()) && 
                isTrainNumberExists(train.getTrainNumber())) {
                return false;
            }
            
            stmt.setString(1, train.getTrainNumber());
            stmt.setLong(2, train.getDepartureCityId());
            stmt.setLong(3, train.getArrivalCityId());
            stmt.setTime(4, train.getDepartureTime());
            stmt.setTime(5, train.getArrivalTime());
            stmt.setBigDecimal(6, train.getPrice());
            stmt.setInt(7, train.getTotalSeats());
            stmt.setInt(8, train.getRemainingSeats());
            stmt.setLong(9, train.getTrainId());
            
            return stmt.executeUpdate() > 0;
        }
    }
    
    public boolean deleteTrain(Long trainId) throws SQLException {
        String sql = "DELETE FROM trains WHERE train_id = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, trainId);
            
            return stmt.executeUpdate() > 0;
        }
    }
    
    public List<Train> getAllTrains() throws SQLException {
        String sql = "SELECT t.*, c1.city_name as departure_city_name, c2.city_name as arrival_city_name " +
                    "FROM trains t " +
                    "JOIN cities c1 ON t.departure_city_id = c1.city_id " +
                    "JOIN cities c2 ON t.arrival_city_id = c2.city_id " +
                    "ORDER BY t.created_at DESC";
        
        List<Train> trains = new ArrayList<>();
        
        try (Connection conn = DatabaseUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                trains.add(mapResultSetToTrain(rs));
            }
        }
        return trains;
    }
    
    public Train getTrainById(Long trainId) throws SQLException {
        String sql = "SELECT t.*, c1.city_name as departure_city_name, c2.city_name as arrival_city_name " +
                    "FROM trains t " +
                    "JOIN cities c1 ON t.departure_city_id = c1.city_id " +
                    "JOIN cities c2 ON t.arrival_city_id = c2.city_id " +
                    "WHERE t.train_id = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, trainId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToTrain(rs);
                }
            }
        }
        return null;
    }
    
    private boolean isTrainNumberExists(String trainNumber) throws SQLException {
        String sql = "SELECT COUNT(*) FROM trains WHERE train_number = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, trainNumber);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }
    
    private Train mapResultSetToTrain(ResultSet rs) throws SQLException {
        Train train = new Train();
        train.setTrainId(rs.getLong("train_id"));
        train.setTrainNumber(rs.getString("train_number"));
        train.setDepartureCityId(rs.getLong("departure_city_id"));
        train.setArrivalCityId(rs.getLong("arrival_city_id"));
        train.setDepartureTime(rs.getTime("departure_time"));
        train.setArrivalTime(rs.getTime("arrival_time"));
        train.setPrice(rs.getBigDecimal("price"));
        train.setTotalSeats(rs.getInt("total_seats"));
        train.setRemainingSeats(rs.getInt("remaining_seats"));
        train.setCreatedAt(rs.getTimestamp("created_at"));
        train.setUpdatedAt(rs.getTimestamp("updated_at"));
        
        // 设置关联信息
        train.setDepartureCityName(rs.getString("departure_city_name"));
        train.setArrivalCityName(rs.getString("arrival_city_name"));
        
        return train;
    }
    
    public List<Train> searchTrains(String trainNumber) throws SQLException {
        String sql = "SELECT t.*, c1.city_name as departure_city_name, c2.city_name as arrival_city_name " +
                    "FROM trains t " +
                    "JOIN cities c1 ON t.departure_city_id = c1.city_id " +
                    "JOIN cities c2 ON t.arrival_city_id = c2.city_id " +
                    "WHERE t.train_number LIKE ? " +
                    "ORDER BY t.created_at DESC";
        
        List<Train> trains = new ArrayList<>();
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, "%" + trainNumber + "%");
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    trains.add(mapResultSetToTrain(rs));
                }
            }
        }
        return trains;
    }
    
    public Long getScheduleId(Long trainId, Date travelDate) throws SQLException {
        String sql = "SELECT schedule_id FROM train_schedules WHERE train_id = ? AND travel_date = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, trainId);
            stmt.setDate(2, new java.sql.Date(travelDate.getTime()));
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getLong("schedule_id");
                }
            }
        }
        return null;
    }
    
    public Long createSchedule(Long trainId, Date travelDate, int remainingSeats) throws SQLException {
        String sql = "INSERT INTO train_schedules (train_id, travel_date, remaining_seats, status) VALUES (?, ?, ?, 'NORMAL')";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setLong(1, trainId);
            stmt.setDate(2, new java.sql.Date(travelDate.getTime()));
            stmt.setInt(3, remainingSeats);
            
            if (stmt.executeUpdate() > 0) {
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        return rs.getLong(1);
                    }
                }
            }
        }
        return null;
    }
    
    public List<Train> searchTrainsByDate(String departureCity, String arrivalCity, Date travelDate) throws SQLException {
        String sql = "SELECT t.*, c1.city_name as departure_city_name, c2.city_name as arrival_city_name, " +
                    "COALESCE(ts.remaining_seats, t.remaining_seats) as actual_remaining_seats " +
                    "FROM trains t " +
                    "JOIN cities c1 ON t.departure_city_id = c1.city_id " +
                    "JOIN cities c2 ON t.arrival_city_id = c2.city_id " +
                    "LEFT JOIN train_schedules ts ON t.train_id = ts.train_id AND ts.travel_date = ? " +
                    "WHERE (? = '全部' OR c1.city_name = ?) " +
                    "AND (? = '全部' OR c2.city_name = ?) " +
                    "ORDER BY t.departure_time";
        
        List<Train> trains = new ArrayList<>();
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setDate(1, new java.sql.Date(travelDate.getTime()));
            stmt.setString(2, departureCity);
            stmt.setString(3, departureCity);
            stmt.setString(4, arrivalCity);
            stmt.setString(5, arrivalCity);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Train train = mapResultSetToTrain(rs);
                    train.setRemainingSeats(rs.getInt("actual_remaining_seats"));
                    trains.add(train);
                }
            }
        }
        return trains;
    }
    
    public boolean updateScheduleSeats(Long scheduleId, int remainingSeats) throws SQLException {
        String sql = "UPDATE train_schedules SET remaining_seats = ? WHERE schedule_id = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, remainingSeats);
            stmt.setLong(2, scheduleId);
            
            return stmt.executeUpdate() > 0;
        }
    }
} 