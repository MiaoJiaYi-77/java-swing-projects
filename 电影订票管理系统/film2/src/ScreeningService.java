import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Date;

public class ScreeningService extends BaseService<Screening> {
    
    @Override
    protected String getTableName() {
        return "screening";
    }
    
    @Override
    protected Screening mapResultSetToEntity(ResultSet rs) throws SQLException {
        Screening screening = new Screening();
        screening.setId(rs.getInt("id"));
        screening.setMovieId(rs.getInt("movie_id"));
        screening.setHallId(rs.getInt("hall_id"));
        screening.setStartTime(rs.getTimestamp("start_time"));
        screening.setEndTime(rs.getTimestamp("end_time"));
        screening.setPrice(rs.getBigDecimal("price"));
        screening.setVipPrice(rs.getBigDecimal("vip_price"));
        screening.setCreateTime(rs.getTimestamp("create_time"));
        screening.setUpdateTime(rs.getTimestamp("update_time"));
        return screening;
    }
    
    public List<Screening> getAllScreenings() throws SQLException {
        String sql = "SELECT s.*, m.title as movie_title, h.name as hall_name " +
                    "FROM screening s " +
                    "JOIN movie m ON s.movie_id = m.id " +
                    "JOIN hall h ON s.hall_id = h.id " +
                    "ORDER BY s.start_time";
        return executeQuery(sql);
    }
    
    public Screening getScreeningById(int id) throws SQLException {
        String sql = "SELECT s.*, m.title as movie_title, h.name as hall_name " +
                    "FROM screening s " +
                    "JOIN movie m ON s.movie_id = m.id " +
                    "JOIN hall h ON s.hall_id = h.id " +
                    "WHERE s.id = ?";
        List<Screening> screenings = executeQuery(sql, id);
        return screenings.isEmpty() ? null : screenings.get(0);
    }
    
    public boolean addScreening(Screening screening) throws SQLException {
        // 检查时间冲突
        if (hasTimeConflict(screening)) {
            throw new SQLException("该时间段内影厅已被占用");
        }
        
        String sql = "INSERT INTO screening (movie_id, hall_id, start_time, end_time, price, vip_price) " +
                    "VALUES (?, ?, ?, ?, ?, ?)";
        return executeInsert(sql, 
            screening.getMovieId(),
            screening.getHallId(),
            screening.getStartTime(),
            screening.getEndTime(),
            screening.getPrice(),
            screening.getVipPrice()
        ) > 0;
    }
    
    public boolean updateScreening(Screening screening) throws SQLException {
        // 检查时间冲突（排除自身）
        if (hasTimeConflict(screening)) {
            throw new SQLException("该时间段内影厅已被占用");
        }
        
        String sql = "UPDATE screening SET movie_id = ?, hall_id = ?, start_time = ?, " +
                    "end_time = ?, price = ?, vip_price = ? WHERE id = ?";
        return executeUpdate(sql,
            screening.getMovieId(),
            screening.getHallId(),
            screening.getStartTime(),
            screening.getEndTime(),
            screening.getPrice(),
            screening.getVipPrice(),
            screening.getId()
        ) > 0;
    }
    
    public boolean deleteScreening(int id) throws SQLException {
        // 检查是否有关联的订单
        String checkSql = "SELECT COUNT(*) FROM orders WHERE screening_id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(checkSql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) {
                    throw new SQLException("该场次已有订单，无法删除");
                }
            }
        }
        
        String sql = "DELETE FROM screening WHERE id = ?";
        return executeUpdate(sql, id) > 0;
    }
    
    public List<Screening> searchScreenings(String keyword) throws SQLException {
        String sql = "SELECT s.*, m.title as movie_title, h.name as hall_name " +
                    "FROM screening s " +
                    "JOIN movie m ON s.movie_id = m.id " +
                    "JOIN hall h ON s.hall_id = h.id " +
                    "WHERE m.title LIKE ? OR h.name LIKE ? " +
                    "ORDER BY s.start_time";
        return executeQuery(sql, "%" + keyword + "%", "%" + keyword + "%");
    }
    
    public List<Screening> searchScreeningsByDate(Date date) throws SQLException {
        String sql = "SELECT s.*, m.title as movie_title, h.name as hall_name " +
                    "FROM screening s " +
                    "JOIN movie m ON s.movie_id = m.id " +
                    "JOIN hall h ON s.hall_id = h.id " +
                    "WHERE DATE(s.start_time) = DATE(?) " +
                    "ORDER BY s.start_time";
        return executeQuery(sql, new java.sql.Date(date.getTime()));
    }
    
    private boolean hasTimeConflict(Screening screening) throws SQLException {
        String sql = "SELECT COUNT(*) FROM screening " +
                    "WHERE hall_id = ? AND id != ? AND " +
                    "((start_time BETWEEN ? AND ?) OR " +
                    "(end_time BETWEEN ? AND ?) OR " +
                    "(start_time <= ? AND end_time >= ?))";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, screening.getHallId());
            stmt.setInt(2, screening.getId() == null ? -1 : screening.getId());
            stmt.setTimestamp(3, new Timestamp(screening.getStartTime().getTime()));
            stmt.setTimestamp(4, new Timestamp(screening.getEndTime().getTime()));
            stmt.setTimestamp(5, new Timestamp(screening.getStartTime().getTime()));
            stmt.setTimestamp(6, new Timestamp(screening.getEndTime().getTime()));
            stmt.setTimestamp(7, new Timestamp(screening.getStartTime().getTime()));
            stmt.setTimestamp(8, new Timestamp(screening.getEndTime().getTime()));
            
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }
} 