import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Date;

public class BillService extends BaseService<Bill> {
    
    @Override
    protected String getTableName() {
        return "orders";
    }
    
    @Override
    protected Bill mapResultSetToEntity(ResultSet rs) throws SQLException {
        Bill bill = new Bill();
        bill.setOrderId(rs.getInt("order_id"));
        bill.setUserId(rs.getInt("user_id"));
        bill.setScreeningId(rs.getInt("screening_id"));
        bill.setMovieId(rs.getInt("movie_id"));
        bill.setAmount(rs.getDouble("amount"));
        bill.setCreateTime(rs.getTimestamp("create_time"));
        bill.setUsername(rs.getString("username"));
        bill.setMovieTitle(rs.getString("movie_title"));
        bill.setSeatNumber(rs.getString("seat_number"));
        bill.setScreeningTime(rs.getTimestamp("screening_time"));
        return bill;
    }
    
    public List<Bill> getAllBills() throws SQLException {
        String sql = "SELECT o.id as order_id, o.user_id, o.screening_id, o.seat_number, o.amount, o.create_time, " +
                    "u.username, m.id as movie_id, m.title as movie_title, s.start_time as screening_time " +
                    "FROM orders o " +
                    "JOIN user u ON o.user_id = u.id " +
                    "JOIN screening s ON o.screening_id = s.id " +
                    "JOIN movie m ON s.movie_id = m.id " +
                    "WHERE o.status = 'PAID' " +
                    "ORDER BY o.create_time DESC";
        
        return executeQuery(sql);
    }
    
    public List<Bill> getBillsByDateRange(Date startDate, Date endDate) throws SQLException {
        String sql = "SELECT o.id as order_id, o.user_id, o.screening_id, o.seat_number, o.amount, o.create_time, " +
                    "u.username, m.id as movie_id, m.title as movie_title, s.start_time as screening_time " +
                    "FROM orders o " +
                    "JOIN user u ON o.user_id = u.id " +
                    "JOIN screening s ON o.screening_id = s.id " +
                    "JOIN movie m ON s.movie_id = m.id " +
                    "WHERE o.status = 'PAID' " +
                    "AND o.create_time BETWEEN ? AND ? " +
                    "ORDER BY o.create_time DESC";
        
        return executeQuery(sql, new Timestamp(startDate.getTime()), new Timestamp(endDate.getTime()));
    }
    
    public List<Bill> getBillsByUser(int userId) throws SQLException {
        String sql = "SELECT o.id as order_id, o.user_id, o.screening_id, o.seat_number, o.amount, o.create_time, " +
                    "u.username, m.id as movie_id, m.title as movie_title, s.start_time as screening_time " +
                    "FROM orders o " +
                    "JOIN user u ON o.user_id = u.id " +
                    "JOIN screening s ON o.screening_id = s.id " +
                    "JOIN movie m ON s.movie_id = m.id " +
                    "WHERE o.status = 'PAID' AND o.user_id = ? " +
                    "ORDER BY o.create_time DESC";
        
        return executeQuery(sql, userId);
    }
    
    public double getTotalAmount(List<Bill> bills) {
        return bills.stream()
                   .mapToDouble(Bill::getAmount)
                   .sum();
    }
} 