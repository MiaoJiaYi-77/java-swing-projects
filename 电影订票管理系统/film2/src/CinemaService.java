import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class CinemaService extends BaseService<Cinema> {
    
    @Override
    protected String getTableName() {
        return "cinema";
    }
    
    @Override
    protected Cinema mapResultSetToEntity(ResultSet rs) throws SQLException {
        Cinema cinema = new Cinema();
        cinema.setId(rs.getInt("id"));
        cinema.setName(rs.getString("name"));
        cinema.setAddress(rs.getString("address"));
        cinema.setPhone(rs.getString("phone"));
        cinema.setCreateTime(rs.getTimestamp("create_time"));
        cinema.setUpdateTime(rs.getTimestamp("update_time"));
        return cinema;
    }
    
    public List<Cinema> getAllCinemas() throws SQLException {
        String sql = "SELECT * FROM cinema ORDER BY id";
        return executeQuery(sql);
    }
    
    public List<Cinema> searchCinemas(String keyword) throws SQLException {
        if (keyword == null || keyword.isEmpty()) {
            return getAllCinemas();
        }
        
        String sql = "SELECT * FROM cinema WHERE name LIKE ? OR address LIKE ? ORDER BY id";
        String likePattern = "%" + keyword + "%";
        return executeQuery(sql, likePattern, likePattern);
    }
    
    public Cinema getCinemaById(int cinemaId) throws SQLException {
        String sql = "SELECT * FROM cinema WHERE id = ?";
        List<Cinema> cinemas = executeQuery(sql, cinemaId);
        return cinemas.isEmpty() ? null : cinemas.get(0);
    }
    
    public boolean addCinema(Cinema cinema) throws SQLException {
        String sql = "INSERT INTO cinema (name, address, phone) VALUES (?, ?, ?)";
        try {
            int id = executeInsert(sql, cinema.getName(), cinema.getAddress(), cinema.getPhone());
            cinema.setId(id);
            return true;
        } catch (SQLException e) {
            return false;
        }
    }
    
    public boolean updateCinema(Cinema cinema) throws SQLException {
        String sql = "UPDATE cinema SET name = ?, address = ?, phone = ? WHERE id = ?";
        try {
            return executeUpdate(sql, cinema.getName(), cinema.getAddress(), cinema.getPhone(), cinema.getId()) > 0;
        } catch (SQLException e) {
            return false;
        }
    }
    
    public boolean deleteCinema(int cinemaId) throws SQLException {
        String sql = "DELETE FROM cinema WHERE id = ?";
        try {
            return executeUpdate(sql, cinemaId) > 0;
        } catch (SQLException e) {
            return false;
        }
    }
} 