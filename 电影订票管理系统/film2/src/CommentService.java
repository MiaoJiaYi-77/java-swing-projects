import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CommentService {
    
    public List<Comment> getAllComments() throws SQLException {
        String sql = "SELECT c.*, u.username, m.title as movie_title " +
                    "FROM comment c " +
                    "JOIN user u ON c.user_id = u.id " +
                    "JOIN movie m ON c.movie_id = m.id " +
                    "ORDER BY c.create_time DESC";
        
        List<Comment> comments = new ArrayList<>();
        
        try (Connection conn = DatabaseUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Comment comment = mapResultSetToComment(rs);
                comments.add(comment);
            }
        }
        return comments;
    }
    
    public List<Comment> getCommentsByMovie(int movieId) throws SQLException {
        String sql = "SELECT c.*, u.username, m.title as movie_title " +
                    "FROM comment c " +
                    "JOIN user u ON c.user_id = u.id " +
                    "JOIN movie m ON c.movie_id = m.id " +
                    "WHERE c.movie_id = ? " +
                    "ORDER BY c.create_time DESC";
        
        List<Comment> comments = new ArrayList<>();
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, movieId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Comment comment = mapResultSetToComment(rs);
                    comments.add(comment);
                }
            }
        }
        
        // 加载父评论内容
        loadParentContent(comments);
        
        return comments;
    }
    
    public List<Comment> getCommentsByUser(int userId) throws SQLException {
        String sql = "SELECT c.*, u.username, m.title as movie_title " +
                    "FROM comment c " +
                    "JOIN user u ON c.user_id = u.id " +
                    "JOIN movie m ON c.movie_id = m.id " +
                    "WHERE c.user_id = ? " +
                    "ORDER BY c.create_time DESC";
        
        List<Comment> comments = new ArrayList<>();
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, userId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Comment comment = mapResultSetToComment(rs);
                    comments.add(comment);
                }
            }
        }
        
        // 加载父评论内容
        loadParentContent(comments);
        
        return comments;
    }
    
    public boolean addComment(Comment comment) throws SQLException {
        String sql = "INSERT INTO comment (user_id, movie_id, content, parent_id) VALUES (?, ?, ?, ?)";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setInt(1, comment.getUserId());
            stmt.setInt(2, comment.getMovieId());
            stmt.setString(3, comment.getContent());
            
            if (comment.getParentId() != null) {
                stmt.setInt(4, comment.getParentId());
            } else {
                stmt.setNull(4, Types.INTEGER);
            }
            
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        comment.setId(generatedKeys.getInt(1));
                        return true;
                    }
                }
            }
        }
        return false;
    }
    
    public boolean deleteComment(int commentId) throws SQLException {
        // 首先删除所有回复此评论的评论
        deleteReplies(commentId);
        
        // 然后删除评论本身
        String sql = "DELETE FROM comment WHERE id = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, commentId);
            
            return stmt.executeUpdate() > 0;
        }
    }
    
    private void deleteReplies(int parentId) throws SQLException {
        String sql = "DELETE FROM comment WHERE parent_id = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, parentId);
            stmt.executeUpdate();
        }
    }
    
    private Comment mapResultSetToComment(ResultSet rs) throws SQLException {
        Comment comment = new Comment();
        comment.setId(rs.getInt("id"));
        comment.setUserId(rs.getInt("user_id"));
        comment.setMovieId(rs.getInt("movie_id"));
        comment.setContent(rs.getString("content"));
        
        // parent_id 可能为 null
        int parentId = rs.getInt("parent_id");
        if (!rs.wasNull()) {
            comment.setParentId(parentId);
        }
        
        comment.setCreateTime(rs.getTimestamp("create_time"));
        comment.setUpdateTime(rs.getTimestamp("update_time"));
        comment.setUsername(rs.getString("username"));
        comment.setMovieTitle(rs.getString("movie_title"));
        
        return comment;
    }
    
    private void loadParentContent(List<Comment> comments) throws SQLException {
        // 为所有有父评论的评论加载父评论内容
        for (Comment comment : comments) {
            if (comment.getParentId() != null) {
                String sql = "SELECT content FROM comment WHERE id = ?";
                
                try (Connection conn = DatabaseUtil.getConnection();
                     PreparedStatement stmt = conn.prepareStatement(sql)) {
                    
                    stmt.setInt(1, comment.getParentId());
                    
                    try (ResultSet rs = stmt.executeQuery()) {
                        if (rs.next()) {
                            comment.setParentContent(rs.getString("content"));
                        }
                    }
                }
            }
        }
    }
} 