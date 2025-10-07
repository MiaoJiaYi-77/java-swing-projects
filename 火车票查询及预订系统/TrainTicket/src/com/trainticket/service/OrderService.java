package com.trainticket.service;

import com.trainticket.model.Order;
import com.trainticket.model.User;
import com.trainticket.util.DatabaseUtil;
import java.sql.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Date;
import java.util.Calendar;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class OrderService {
    // 使用ConcurrentHashMap来存储每个车次的锁
    private static final Map<Long, Lock> trainLocks = new ConcurrentHashMap<>();
    
    // 订单状态常量
    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_PAID = "PAID";
    public static final String STATUS_CANCELLED = "CANCELLED";
    public static final String STATUS_CONFIRMED = "CONFIRMED";
    public static final String STATUS_COMPLETED = "COMPLETED";
    
    private Lock getTrainLock(Long trainId) {
        return trainLocks.computeIfAbsent(trainId, k -> new ReentrantLock());
    }
    
    public Order createOrder(Long userId, Long trainId, Long scheduleId, Long passengerId, BigDecimal price) throws SQLException {
        Lock trainLock = getTrainLock(trainId);
        trainLock.lock();
        
        Connection conn = null;
        PreparedStatement orderStmt = null;
        PreparedStatement balanceStmt = null;
        PreparedStatement scheduleStmt = null;
        PreparedStatement trainStmt = null;
        
        try {
            conn = DatabaseUtil.getConnection();
            conn.setAutoCommit(false);
            
            // 1. 检查用户余额并锁定用户记录
            String checkBalanceSql = "SELECT balance FROM users WHERE user_id = ? FOR UPDATE";
            PreparedStatement balanceCheckStmt = conn.prepareStatement(checkBalanceSql);
            balanceCheckStmt.setLong(1, userId);
            ResultSet balanceRs = balanceCheckStmt.executeQuery();
            
            if (!balanceRs.next() || balanceRs.getBigDecimal("balance").compareTo(price) < 0) {
                throw new SQLException("余额不足，当前余额：" + 
                    (balanceRs.next() ? balanceRs.getBigDecimal("balance") : "0") + 
                    "，需要：" + price);
            }
            
            // 2. 检查座位是否还有剩余，并锁定车次日程记录
            String checkSeatsSql = "SELECT ts.remaining_seats, t.remaining_seats as train_seats " +
                                 "FROM train_schedules ts " +
                                 "JOIN trains t ON ts.train_id = t.train_id " +
                                 "WHERE ts.schedule_id = ? AND ts.train_id = ? " +
                                 "FOR UPDATE";
            scheduleStmt = conn.prepareStatement(checkSeatsSql);
            scheduleStmt.setLong(1, scheduleId);
            scheduleStmt.setLong(2, trainId);
            ResultSet seatsRs = scheduleStmt.executeQuery();
            
            if (!seatsRs.next() || seatsRs.getInt("remaining_seats") <= 0) {
                throw new SQLException("该车次已无剩余座位");
            }
            
            int scheduleSeats = seatsRs.getInt("remaining_seats");
            int trainSeats = seatsRs.getInt("train_seats");
            
            // 3. 创建订单
            String createOrderSql = "INSERT INTO orders (user_id, train_id, schedule_id, passenger_id, " +
                                  "order_number, status, amount, created_at, updated_at) " +
                                  "VALUES (?, ?, ?, ?, ?, ?, ?, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)";
            
            orderStmt = conn.prepareStatement(createOrderSql, Statement.RETURN_GENERATED_KEYS);
            orderStmt.setLong(1, userId);
            orderStmt.setLong(2, trainId);
            orderStmt.setLong(3, scheduleId);
            orderStmt.setLong(4, passengerId);
            orderStmt.setString(5, generateOrderNumber());
            orderStmt.setString(6, STATUS_PENDING);
            orderStmt.setBigDecimal(7, price);
            
            if (orderStmt.executeUpdate() <= 0) {
                throw new SQLException("创建订单失败");
            }
            
            // 4. 更新座位数
            String updateScheduleSql = "UPDATE train_schedules SET remaining_seats = remaining_seats - 1 WHERE schedule_id = ?";
            String updateTrainSql = "UPDATE trains SET remaining_seats = remaining_seats - 1 WHERE train_id = ?";
            
            scheduleStmt = conn.prepareStatement(updateScheduleSql);
            scheduleStmt.setLong(1, scheduleId);
            scheduleStmt.executeUpdate();
            
            trainStmt = conn.prepareStatement(updateTrainSql);
            trainStmt.setLong(1, trainId);
            trainStmt.executeUpdate();
            
            // 5. 扣除用户余额
            String updateBalanceSql = "UPDATE users SET balance = balance - ? WHERE user_id = ?";
            balanceStmt = conn.prepareStatement(updateBalanceSql);
            balanceStmt.setBigDecimal(1, price);
            balanceStmt.setLong(2, userId);
            
            if (balanceStmt.executeUpdate() <= 0) {
                throw new SQLException("扣除用户余额失败");
            }
            
            // 6. 获取新创建的订单信息
            ResultSet generatedKeys = orderStmt.getGeneratedKeys();
            if (generatedKeys.next()) {
                Order order = new Order();
                order.setOrderId(generatedKeys.getLong(1));
                order.setUserId(userId);
                order.setTrainId(trainId);
                order.setScheduleId(scheduleId);
                order.setPassengerId(passengerId);
                order.setOrderNumber(generateOrderNumber());
                order.setStatus(STATUS_PENDING);
                order.setAmount(price);
                order.setCreatedAt(new Date());
                order.setUpdatedAt(new Date());
                
                conn.commit();
                return order;
            }
            
            conn.rollback();
            return null;
            
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            throw e;
        } finally {
            if (orderStmt != null) orderStmt.close();
            if (balanceStmt != null) balanceStmt.close();
            if (scheduleStmt != null) scheduleStmt.close();
            if (trainStmt != null) trainStmt.close();
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
            trainLock.unlock();
        }
    }
    
    public List<Order> getOrdersByUserId(Long userId) throws SQLException {
        String sql = "SELECT o.*, p.name as passenger_name, t.train_number, " +
                    "c1.city_name as departure_city, c2.city_name as arrival_city, " +
                    "TIMESTAMP(ts.travel_date, t.departure_time) as departure_time, " +
                    "TIMESTAMP(ts.travel_date, t.arrival_time) as arrival_time " +
                    "FROM orders o " +
                    "JOIN passengers p ON o.passenger_id = p.passenger_id " +
                    "JOIN trains t ON o.train_id = t.train_id " +
                    "JOIN train_schedules ts ON o.schedule_id = ts.schedule_id " +
                    "JOIN cities c1 ON t.departure_city_id = c1.city_id " +
                    "JOIN cities c2 ON t.arrival_city_id = c2.city_id " +
                    "WHERE o.user_id = ? " +
                    "ORDER BY o.created_at DESC";
        
        List<Order> orders = new ArrayList<>();
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, userId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    orders.add(mapResultSetToOrder(rs));
                }
            }
        }
        return orders;
    }
    
    public boolean cancelOrder(Long orderId, Long userId) throws SQLException {
        Connection conn = null;
        PreparedStatement orderStmt = null;
        PreparedStatement balanceStmt = null;
        PreparedStatement scheduleStmt = null;
        
        try {
            conn = DatabaseUtil.getConnection();
            conn.setAutoCommit(false);
            
            // 获取订单信息
            String getOrderSql = "SELECT o.*, TIMESTAMP(ts.travel_date, t.departure_time) as departure_time " +
                               "FROM orders o " +
                               "JOIN trains t ON o.train_id = t.train_id " +
                               "JOIN train_schedules ts ON o.schedule_id = ts.schedule_id " +
                               "WHERE o.order_id = ? AND o.user_id = ? AND o.status = 'PENDING' " +
                               "FOR UPDATE";
            
            orderStmt = conn.prepareStatement(getOrderSql);
            orderStmt.setLong(1, orderId);
            orderStmt.setLong(2, userId);
            
            ResultSet rs = orderStmt.executeQuery();
            if (rs.next()) {
                Timestamp departureTime = rs.getTimestamp("departure_time");
                BigDecimal price = rs.getBigDecimal("amount");
                Long scheduleId = rs.getLong("schedule_id");
                
                // 检查是否在发车前半小时内
                Calendar cal = Calendar.getInstance();
                cal.add(Calendar.MINUTE, 30);
                if (departureTime.before(cal.getTime())) {
                    throw new SQLException("发车前半小时内不能退票");
                }
                
                // 更新订单状态
                String updateOrderSql = "UPDATE orders SET status = 'CANCELLED' WHERE order_id = ?";
                PreparedStatement updateOrderStmt = conn.prepareStatement(updateOrderSql);
                updateOrderStmt.setLong(1, orderId);
                updateOrderStmt.executeUpdate();
                
                // 退还用户余额
                String updateBalanceSql = "UPDATE users SET balance = balance + ? WHERE user_id = ?";
                balanceStmt = conn.prepareStatement(updateBalanceSql);
                balanceStmt.setBigDecimal(1, price);
                balanceStmt.setLong(2, userId);
                balanceStmt.executeUpdate();
                
                // 恢复座位数
                String updateSeatsSql = "UPDATE train_schedules SET remaining_seats = remaining_seats + 1 WHERE schedule_id = ?";
                scheduleStmt = conn.prepareStatement(updateSeatsSql);
                scheduleStmt.setLong(1, scheduleId);
                scheduleStmt.executeUpdate();
                
                conn.commit();
                return true;
            }
            
            conn.rollback();
            return false;
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            throw e;
        } finally {
            if (orderStmt != null) orderStmt.close();
            if (balanceStmt != null) balanceStmt.close();
            if (scheduleStmt != null) scheduleStmt.close();
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }
    
    private Order mapResultSetToOrder(ResultSet rs) throws SQLException {
        Order order = new Order();
        order.setOrderId(rs.getLong("order_id"));
        order.setUserId(rs.getLong("user_id"));
        order.setTrainId(rs.getLong("train_id"));
        order.setScheduleId(rs.getLong("schedule_id"));
        order.setPassengerId(rs.getLong("passenger_id"));
        order.setOrderNumber(rs.getString("order_number"));
        order.setStatus(rs.getString("status"));
        order.setAmount(rs.getBigDecimal("amount"));
        order.setCreatedAt(rs.getTimestamp("created_at"));
        order.setUpdatedAt(rs.getTimestamp("updated_at"));
        
        // 设置关联信息
        order.setTrainNumber(rs.getString("train_number"));
        order.setPassengerName(rs.getString("passenger_name"));
        order.setDepartureCity(rs.getString("departure_city"));
        order.setArrivalCity(rs.getString("arrival_city"));
        order.setDepartureTime(rs.getTimestamp("departure_time"));
        order.setArrivalTime(rs.getTimestamp("arrival_time"));
        
        return order;
    }
    
    private String generateOrderNumber() {
        // 生成订单号：年月日时分秒+4位随机数
        Calendar cal = Calendar.getInstance();
        return String.format("%tY%<tm%<td%<tH%<tM%<tS%04d",
                cal, (int)(Math.random() * 10000));
    }
    
    public List<Order> getAllOrders() throws SQLException {
        String sql = "SELECT o.*, p.name as passenger_name, t.train_number, " +
                    "c1.city_name as departure_city, c2.city_name as arrival_city, " +
                    "TIMESTAMP(ts.travel_date, t.departure_time) as departure_time, " +
                    "TIMESTAMP(ts.travel_date, t.arrival_time) as arrival_time " +
                    "FROM orders o " +
                    "JOIN passengers p ON o.passenger_id = p.passenger_id " +
                    "JOIN trains t ON o.train_id = t.train_id " +
                    "JOIN train_schedules ts ON o.schedule_id = ts.schedule_id " +
                    "JOIN cities c1 ON t.departure_city_id = c1.city_id " +
                    "JOIN cities c2 ON t.arrival_city_id = c2.city_id " +
                    "ORDER BY o.created_at DESC";
        
        List<Order> orders = new ArrayList<>();
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    orders.add(mapResultSetToOrder(rs));
                }
            }
        }
        return orders;
    }
    
    public List<Order> getOrdersByStatus(String status) throws SQLException {
        String sql = "SELECT o.*, p.name as passenger_name, t.train_number, " +
                    "c1.city_name as departure_city, c2.city_name as arrival_city, " +
                    "TIMESTAMP(ts.travel_date, t.departure_time) as departure_time, " +
                    "TIMESTAMP(ts.travel_date, t.arrival_time) as arrival_time " +
                    "FROM orders o " +
                    "JOIN passengers p ON o.passenger_id = p.passenger_id " +
                    "JOIN trains t ON o.train_id = t.train_id " +
                    "JOIN train_schedules ts ON o.schedule_id = ts.schedule_id " +
                    "JOIN cities c1 ON t.departure_city_id = c1.city_id " +
                    "JOIN cities c2 ON t.arrival_city_id = c2.city_id " +
                    "WHERE o.status = ? " +
                    "ORDER BY o.created_at DESC";
        
        List<Order> orders = new ArrayList<>();
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, status);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    orders.add(mapResultSetToOrder(rs));
                }
            }
        }
        return orders;
    }
    
    public boolean updateOrderStatus(Long orderId, String newStatus, String adminRemark) throws SQLException {
        String sql = "UPDATE orders SET status = ?, updated_at = CURRENT_TIMESTAMP WHERE order_id = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, newStatus);
            stmt.setLong(2, orderId);
            
            return stmt.executeUpdate() > 0;
        }
    }
    
    public boolean deleteOrder(Long orderId) throws SQLException {
        String sql = "DELETE FROM orders WHERE order_id = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, orderId);
            
            return stmt.executeUpdate() > 0;
        }
    }

    public List<Order> searchOrders(String keyword, String status) throws SQLException {
        String sql = "SELECT o.*, p.name as passenger_name, t.train_number, " +
                    "c1.city_name as departure_city, c2.city_name as arrival_city, " +
                    "TIMESTAMP(ts.travel_date, t.departure_time) as departure_time, " +
                    "TIMESTAMP(ts.travel_date, t.arrival_time) as arrival_time " +
                    "FROM orders o " +
                    "JOIN passengers p ON o.passenger_id = p.passenger_id " +
                    "JOIN trains t ON o.train_id = t.train_id " +
                    "JOIN train_schedules ts ON o.schedule_id = ts.schedule_id " +
                    "JOIN cities c1 ON t.departure_city_id = c1.city_id " +
                    "JOIN cities c2 ON t.arrival_city_id = c2.city_id " +
                    "WHERE (o.order_number LIKE ? OR p.name LIKE ? OR t.train_number LIKE ?) " +
                    (status != null && !status.equals("全部") ? "AND o.status = ? " : "") +
                    "ORDER BY o.created_at DESC";
        
        List<Order> orders = new ArrayList<>();
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            String searchPattern = "%" + keyword + "%";
            stmt.setString(1, searchPattern);
            stmt.setString(2, searchPattern);
            stmt.setString(3, searchPattern);
            
            if (status != null && !status.equals("全部")) {
                stmt.setString(4, status);
            }
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    orders.add(mapResultSetToOrder(rs));
                }
            }
        }
        return orders;
    }

    public Long getOrderIdByOrderNumber(String orderNumber) throws SQLException {
        String sql = "SELECT order_id FROM orders WHERE order_number = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, orderNumber);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getLong("order_id");
                }
            }
        }
        return null;
    }
} 