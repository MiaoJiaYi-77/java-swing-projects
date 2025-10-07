import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.math.BigDecimal;

public class MovieService extends BaseService<Movie> {
    
    @Override
    protected String getTableName() {
        return "movie";
    }
    
    @Override
    protected Movie mapResultSetToEntity(ResultSet rs) throws SQLException {
        Movie movie = new Movie();
        movie.setId(rs.getInt("id"));
        movie.setTitle(rs.getString("title"));
        movie.setDescription(rs.getString("description"));
        movie.setDuration(rs.getInt("duration"));
        movie.setType(rs.getString("type"));
        movie.setPrice(rs.getBigDecimal("price"));
        movie.setVipPrice(rs.getBigDecimal("vip_price"));
        movie.setReleaseDate(rs.getDate("release_date"));
        movie.setIsPreview(rs.getBoolean("is_preview"));
        movie.setCreateTime(rs.getTimestamp("create_time"));
        movie.setUpdateTime(rs.getTimestamp("update_time"));
        movie.setFavoriteCount(rs.getInt("favorite_count"));
        return movie;
    }
    
    public List<Movie> getAllMovies() throws SQLException {
        String sql = "SELECT * FROM movie ORDER BY create_time DESC";
        List<Movie> movies = new ArrayList<>();
        
        try (Connection conn = DatabaseUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Movie movie = new Movie();
                movie.setId(rs.getInt("id"));
                movie.setTitle(rs.getString("title"));
                movie.setDescription(rs.getString("description"));
                movie.setDuration(rs.getInt("duration"));
                movie.setType(rs.getString("type"));
                movie.setPrice(rs.getBigDecimal("price"));
                movie.setVipPrice(rs.getBigDecimal("vip_price"));
                movie.setReleaseDate(rs.getDate("release_date"));
                movie.setIsPreview(rs.getBoolean("is_preview"));
                movie.setCreateTime(rs.getTimestamp("create_time"));
                movie.setUpdateTime(rs.getTimestamp("update_time"));
                movies.add(movie);
            }
        }
        return movies;
    }
    
    public boolean addMovie(Movie movie) throws SQLException {
        String sql = "INSERT INTO movie (title, description, duration, type, price, vip_price, release_date, is_preview) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, movie.getTitle());
            stmt.setString(2, movie.getDescription());
            stmt.setInt(3, movie.getDuration());
            stmt.setString(4, movie.getType());
            stmt.setBigDecimal(5, movie.getPrice());
            stmt.setBigDecimal(6, movie.getVipPrice());
            stmt.setDate(7, new java.sql.Date(movie.getReleaseDate().getTime()));
            stmt.setBoolean(8, movie.getIsPreview());
            
            return stmt.executeUpdate() > 0;
        }
    }
    
    public boolean updateMovie(Movie movie) throws SQLException {
        String sql = "UPDATE movie SET title = ?, description = ?, duration = ?, type = ?, " +
                    "price = ?, vip_price = ?, release_date = ?, is_preview = ? WHERE id = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, movie.getTitle());
            stmt.setString(2, movie.getDescription());
            stmt.setInt(3, movie.getDuration());
            stmt.setString(4, movie.getType());
            stmt.setBigDecimal(5, movie.getPrice());
            stmt.setBigDecimal(6, movie.getVipPrice());
            stmt.setDate(7, new java.sql.Date(movie.getReleaseDate().getTime()));
            stmt.setBoolean(8, movie.getIsPreview());
            stmt.setInt(9, movie.getId());
            
            return stmt.executeUpdate() > 0;
        }
    }
    
    public boolean deleteMovie(int movieId) throws SQLException {
        String sql = "DELETE FROM movie WHERE id = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, movieId);
            return stmt.executeUpdate() > 0;
        }
    }
    
    public Movie getMovieById(int movieId) throws SQLException {
        String sql = "SELECT * FROM movie WHERE id = ?";
        List<Movie> movies = executeQuery(sql, movieId);
        return movies.isEmpty() ? null : movies.get(0);
    }
} 