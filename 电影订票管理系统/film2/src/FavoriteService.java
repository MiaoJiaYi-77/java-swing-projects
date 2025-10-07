import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.ArrayList;

public class FavoriteService extends BaseService<Favorite> {
    
    @Override
    protected String getTableName() {
        return "favorite";
    }
    
    @Override
    protected Favorite mapResultSetToEntity(ResultSet rs) throws SQLException {
        Favorite favorite = new Favorite();
        favorite.setId(rs.getInt("id"));
        favorite.setUserId(rs.getInt("user_id"));
        favorite.setMovieId(rs.getInt("movie_id"));
        favorite.setCreateTime(rs.getTimestamp("create_time"));
        return favorite;
    }
    
    public boolean addFavorite(int userId, int movieId) throws SQLException {
        // 先检查是否已收藏
        if (isFavorite(userId, movieId)) {
            return true;
        }
        
        String sql = "INSERT INTO favorite (user_id, movie_id) VALUES (?, ?)";
        try {
            executeInsert(sql, userId, movieId);
            // 更新电影收藏数
            updateMovieFavoriteCount(movieId);
            return true;
        } catch (SQLException e) {
            return false;
        }
    }
    
    public boolean removeFavorite(int userId, int movieId) throws SQLException {
        String sql = "DELETE FROM favorite WHERE user_id = ? AND movie_id = ?";
        try {
            int result = executeUpdate(sql, userId, movieId);
            // 更新电影收藏数
            updateMovieFavoriteCount(movieId);
            return result > 0;
        } catch (SQLException e) {
            return false;
        }
    }
    
    // 更新电影收藏数
    private void updateMovieFavoriteCount(int movieId) throws SQLException {
        String countSql = "SELECT COUNT(*) FROM favorite WHERE movie_id = ?";
        String updateSql = "UPDATE movie SET favorite_count = ? WHERE id = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement countStmt = conn.prepareStatement(countSql)) {
            
            countStmt.setInt(1, movieId);
            int count = 0;
            
            try (ResultSet rs = countStmt.executeQuery()) {
                if (rs.next()) {
                    count = rs.getInt(1);
                }
            }
            
            try (PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
                updateStmt.setInt(1, count);
                updateStmt.setInt(2, movieId);
                updateStmt.executeUpdate();
            }
        }
    }
    
    public boolean isFavorite(int userId, int movieId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM favorite WHERE user_id = ? AND movie_id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, userId);
            stmt.setInt(2, movieId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }
    
    public List<Movie> getUserFavorites(int userId) throws SQLException {
        String sql = "SELECT m.* FROM movie m " +
                    "JOIN favorite f ON m.id = f.movie_id " +
                    "WHERE f.user_id = ? " +
                    "ORDER BY f.create_time DESC";
        
        List<Movie> movies = new ArrayList<>();
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, userId);
            
            try (ResultSet rs = stmt.executeQuery()) {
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
                    movie.setFavoriteCount(rs.getInt("favorite_count"));
                    movie.setFavorited(true); // 这是用户的收藏，所以设置为已收藏
                    movies.add(movie);
                }
            }
        }
        return movies;
    }
} 