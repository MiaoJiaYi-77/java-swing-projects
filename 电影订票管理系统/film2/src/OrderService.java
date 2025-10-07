import java.sql.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.math.BigDecimal;

public class OrderService extends BaseService<Order> {
    
    @Override
    protected String getTableName() {
        return "orders";
    }
    
    @Override
    protected Order mapResultSetToEntity(ResultSet rs) throws SQLException {
        return mapResultSetToOrder(rs);
    }
    
    public List<Order> getAllOrders() throws SQLException {
        String sql = "SELECT o.*, u.username, s.start_time, m.title as movie_title, h.name as hall_name " +
                    "FROM orders o " +
                    "JOIN user u ON o.user_id = u.id " +
                    "JOIN screening s ON o.screening_id = s.id " +
                    "JOIN movie m ON s.movie_id = m.id " +
                    "JOIN hall h ON s.hall_id = h.id " +
                    "ORDER BY o.create_time DESC";
        
        return executeQuery(sql);
    }
    
    public List<Order> getOrdersByUser(int userId) throws SQLException {
        String sql = "SELECT o.*, u.username, s.start_time, m.title as movie_title, h.name as hall_name " +
                    "FROM orders o " +
                    "JOIN user u ON o.user_id = u.id " +
                    "JOIN screening s ON o.screening_id = s.id " +
                    "JOIN movie m ON s.movie_id = m.id " +
                    "JOIN hall h ON s.hall_id = h.id " +
                    "WHERE o.user_id = ? " +
                    "ORDER BY o.create_time DESC";
        
        return executeQuery(sql, userId);
    }
    
    public List<Order> getOrdersByScreening(int screeningId) throws SQLException {
        String sql = "SELECT o.*, u.username, s.start_time, m.title as movie_title, h.name as hall_name " +
                    "FROM orders o " +
                    "JOIN user u ON o.user_id = u.id " +
                    "JOIN screening s ON o.screening_id = s.id " +
                    "JOIN movie m ON s.movie_id = m.id " +
                    "JOIN hall h ON s.hall_id = h.id " +
                    "WHERE o.screening_id = ? " +
                    "ORDER BY o.create_time DESC";
        
        return executeQuery(sql, screeningId);
    }
    
    public boolean isSeatAvailable(int screeningId, String seatNumber) throws SQLException {
        String sql = "SELECT COUNT(*) FROM orders " +
                    "WHERE screening_id = ? AND seat_number = ? AND status != ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, screeningId);
            stmt.setString(2, seatNumber);
            stmt.setString(3, Order.OrderStatus.CANCELLED.name());
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) == 0; // 如果没有有效订单占用该座位，则返回true
                }
            }
        }
        return false;
    }
    
    // 获取放映计划的价格信息
    public ScreeningPrice getScreeningPrice(int screeningId) throws SQLException {
        String sql = "SELECT price, vip_price FROM screening WHERE id = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, screeningId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    ScreeningPrice price = new ScreeningPrice();
                    price.setRegularPrice(rs.getBigDecimal("price"));
                    price.setVipPrice(rs.getBigDecimal("vip_price"));
                    return price;
                }
            }
        }
        throw new SQLException("放映计划不存在");
    }
    
    // 根据用户类型获取票价
    public BigDecimal getTicketPrice(int screeningId, User user) throws SQLException {
        ScreeningPrice price = getScreeningPrice(screeningId);
        
        if (user.getUserType() == User.UserType.VIP) {
            return price.getVipPrice();
        } else {
            return price.getRegularPrice();
        }
    }
    
    public boolean createOrder(Order order, User user) throws SQLException {
        // 首先检查座位是否可用
        if (!isSeatAvailable(order.getScreeningId(), order.getSeatNumber())) {
            throw new SQLException("所选座位已被占用");
        }
        
        // 根据用户类型设置票价
        BigDecimal ticketPrice = getTicketPrice(order.getScreeningId(), user);
        order.setAmount(ticketPrice);
        
        String sql = "INSERT INTO orders (user_id, screening_id, seat_number, amount, status) " +
                    "VALUES (?, ?, ?, ?, ?)";
        
        try {
            int id = executeInsert(sql, 
                order.getUserId(), 
                order.getScreeningId(), 
                order.getSeatNumber(), 
                order.getAmount(), 
                order.getStatus().name());
            
            order.setId(id);
            return true;
        } catch (SQLException e) {
            return false;
        }
    }
    
    public boolean updateOrderStatus(int orderId, Order.OrderStatus status) throws SQLException {
        String sql = "UPDATE orders SET status = ? WHERE id = ?";
        
        try {
            return executeUpdate(sql, status.name(), orderId) > 0;
        } catch (SQLException e) {
            return false;
        }
    }
    
    public boolean cancelOrder(int orderId) throws SQLException {
        // 检查订单状态，只有待支付和已支付的订单才能取消
        Order order = getOrderById(orderId);
        if (order == null) {
            throw new SQLException("订单不存在");
        }
        
        if (order.getStatus() == Order.OrderStatus.CANCELLED) {
            throw new SQLException("订单已经取消");
        }
        
        // 检查放映时间，如果电影已经开始放映，则不能取消
        Date now = new Date();
        if (order.getStartTime().before(now)) {
            throw new SQLException("电影已开始放映，无法取消订单");
        }
        
        return updateOrderStatus(orderId, Order.OrderStatus.CANCELLED);
    }
    
    public Order getOrderById(int orderId) throws SQLException {
        String sql = "SELECT o.*, u.username, s.start_time, m.title as movie_title, h.name as hall_name " +
                    "FROM orders o " +
                    "JOIN user u ON o.user_id = u.id " +
                    "JOIN screening s ON o.screening_id = s.id " +
                    "JOIN movie m ON s.movie_id = m.id " +
                    "JOIN hall h ON s.hall_id = h.id " +
                    "WHERE o.id = ?";
        
        List<Order> orders = executeQuery(sql, orderId);
        return orders.isEmpty() ? null : orders.get(0);
    }
    
    private Order mapResultSetToOrder(ResultSet rs) throws SQLException {
        Order order = new Order();
        order.setId(rs.getInt("id"));
        order.setUserId(rs.getInt("user_id"));
        order.setScreeningId(rs.getInt("screening_id"));
        order.setSeatNumber(rs.getString("seat_number"));
        order.setAmount(rs.getBigDecimal("amount"));
        order.setStatus(Order.OrderStatus.valueOf(rs.getString("status")));
        order.setCreateTime(rs.getTimestamp("create_time"));
        order.setUpdateTime(rs.getTimestamp("update_time"));
        order.setUsername(rs.getString("username"));
        order.setStartTime(rs.getTimestamp("start_time"));
        order.setMovieTitle(rs.getString("movie_title"));
        order.setHallName(rs.getString("hall_name"));
        return order;
    }
    
    // 内部类，用于存储放映计划的价格信息
    public static class ScreeningPrice {
        private BigDecimal regularPrice;
        private BigDecimal vipPrice;
        
        public BigDecimal getRegularPrice() {
            return regularPrice;
        }
        
        public void setRegularPrice(BigDecimal regularPrice) {
            this.regularPrice = regularPrice;
        }
        
        public BigDecimal getVipPrice() {
            return vipPrice;
        }
        
        public void setVipPrice(BigDecimal vipPrice) {
            this.vipPrice = vipPrice;
        }
    }
}