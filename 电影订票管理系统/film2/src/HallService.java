import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class HallService extends BaseService<Hall> {
    
    @Override
    protected String getTableName() {
        return "hall";
    }
    
    @Override
    protected Hall mapResultSetToEntity(ResultSet rs) throws SQLException {
        Hall hall = new Hall();
        hall.setId(rs.getInt("id"));
        hall.setName(rs.getString("name"));
        hall.setCapacity(rs.getInt("capacity"));
        hall.setCreateTime(rs.getTimestamp("create_time"));
        hall.setUpdateTime(rs.getTimestamp("update_time"));
        return hall;
    }
    
    public List<Hall> getAllHalls() throws SQLException {
        String sql = "SELECT * FROM hall ORDER BY id";
        return executeQuery(sql);
    }
    
    public Hall getHallById(int id) throws SQLException {
        String sql = "SELECT * FROM hall WHERE id = ?";
        List<Hall> halls = executeQuery(sql, id);
        return halls.isEmpty() ? null : halls.get(0);
    }
    
    public boolean addHall(Hall hall) throws SQLException {
        String sql = "INSERT INTO hall (name, capacity) VALUES (?, ?)";
        return executeInsert(sql, hall.getName(), hall.getCapacity()) > 0;
    }
    
    public boolean updateHall(Hall hall) throws SQLException {
        String sql = "UPDATE hall SET name = ?, capacity = ? WHERE id = ?";
        return executeUpdate(sql, hall.getName(), hall.getCapacity(), hall.getId()) > 0;
    }
    
    public boolean deleteHall(int id) throws SQLException {
        String sql = "DELETE FROM hall WHERE id = ?";
        return executeUpdate(sql, id) > 0;
    }
    
    public List<Hall> searchHalls(String keyword) throws SQLException {
        String sql = "SELECT * FROM hall WHERE name LIKE ? ORDER BY id";
        return executeQuery(sql, "%" + keyword + "%");
    }
} 