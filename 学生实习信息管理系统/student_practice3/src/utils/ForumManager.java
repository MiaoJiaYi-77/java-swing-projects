package utils;

import entity.ForumPost;
import entity.ForumReply;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ForumManager {
    
    // 添加帖子
    public static boolean addPost(ForumPost post) {
        String sql = "INSERT INTO forum_posts (user_id, title, content) VALUES (?, ?, ?)";
        
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, post.getUserId());
            pstmt.setString(2, post.getTitle());
            pstmt.setString(3, post.getContent());
            
            int rows = pstmt.executeUpdate();
            return rows > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // 更新帖子
    public static boolean updatePost(ForumPost post) {
        String sql = "UPDATE forum_posts SET title = ?, content = ? WHERE id = ? AND user_id = ?";
        
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, post.getTitle());
            pstmt.setString(2, post.getContent());
            pstmt.setInt(3, post.getId());
            pstmt.setInt(4, post.getUserId());
            
            int rows = pstmt.executeUpdate();
            return rows > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // 删除帖子
    public static boolean deletePost(int postId, int userId) {
        // 首先检查是否是帖子的作者
        String checkSql = "SELECT user_id FROM forum_posts WHERE id = ?";
        
        try (Connection conn = DBUtil.getConnection()) {
            // 开始事务
            conn.setAutoCommit(false);
            
            try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
                checkStmt.setInt(1, postId);
                ResultSet rs = checkStmt.executeQuery();
                
                if (rs.next()) {
                    int authorId = rs.getInt("user_id");
                    
                    // 如果不是作者，则不允许删除
                    if (authorId != userId) {
                        return false;
                    }
                    
                    // 删除帖子的所有回复
                    String deleteRepliesSql = "DELETE FROM forum_replies WHERE post_id = ?";
                    try (PreparedStatement deleteRepliesStmt = conn.prepareStatement(deleteRepliesSql)) {
                        deleteRepliesStmt.setInt(1, postId);
                        deleteRepliesStmt.executeUpdate();
                    }
                    
                    // 删除帖子
                    String deletePostSql = "DELETE FROM forum_posts WHERE id = ?";
                    try (PreparedStatement deletePostStmt = conn.prepareStatement(deletePostSql)) {
                        deletePostStmt.setInt(1, postId);
                        int rows = deletePostStmt.executeUpdate();
                        
                        // 提交事务
                        conn.commit();
                        
                        return rows > 0;
                    }
                }
                
                return false;
            } catch (SQLException e) {
                // 回滚事务
                conn.rollback();
                throw e;
            } finally {
                // 恢复自动提交
                conn.setAutoCommit(true);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // 获取所有帖子
    public static List<ForumPost> getAllPosts() {
        List<ForumPost> posts = new ArrayList<>();
        String sql = "SELECT p.*, u.username, u.role, " +
                    "(SELECT COUNT(*) FROM forum_replies r WHERE r.post_id = p.id) as reply_count " +
                    "FROM forum_posts p " +
                    "JOIN users u ON p.user_id = u.id " +
                    "ORDER BY p.created_at DESC";
        
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            while (rs.next()) {
                ForumPost post = new ForumPost();
                post.setId(rs.getInt("id"));
                post.setUserId(rs.getInt("user_id"));
                post.setTitle(rs.getString("title"));
                post.setContent(rs.getString("content"));
                post.setCreatedAt(rs.getTimestamp("created_at"));
                post.setUpdatedAt(rs.getTimestamp("updated_at"));
                post.setUsername(rs.getString("username"));
                post.setUserRole(getRoleName(rs.getInt("role")));
                post.setReplyCount(rs.getInt("reply_count"));
                
                posts.add(post);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return posts;
    }
    
    // 获取用户的所有帖子
    public static List<ForumPost> getUserPosts(int userId) {
        List<ForumPost> posts = new ArrayList<>();
        String sql = "SELECT p.*, u.username, u.role, " +
                    "(SELECT COUNT(*) FROM forum_replies r WHERE r.post_id = p.id) as reply_count " +
                    "FROM forum_posts p " +
                    "JOIN users u ON p.user_id = u.id " +
                    "WHERE p.user_id = ? " +
                    "ORDER BY p.created_at DESC";
        
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                ForumPost post = new ForumPost();
                post.setId(rs.getInt("id"));
                post.setUserId(rs.getInt("user_id"));
                post.setTitle(rs.getString("title"));
                post.setContent(rs.getString("content"));
                post.setCreatedAt(rs.getTimestamp("created_at"));
                post.setUpdatedAt(rs.getTimestamp("updated_at"));
                post.setUsername(rs.getString("username"));
                post.setUserRole(getRoleName(rs.getInt("role")));
                post.setReplyCount(rs.getInt("reply_count"));
                
                posts.add(post);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return posts;
    }
    
    // 获取单个帖子详情
    public static ForumPost getPostById(int postId) {
        String sql = "SELECT p.*, u.username, u.role, " +
                    "(SELECT COUNT(*) FROM forum_replies r WHERE r.post_id = p.id) as reply_count " +
                    "FROM forum_posts p " +
                    "JOIN users u ON p.user_id = u.id " +
                    "WHERE p.id = ?";
        
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, postId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                ForumPost post = new ForumPost();
                post.setId(rs.getInt("id"));
                post.setUserId(rs.getInt("user_id"));
                post.setTitle(rs.getString("title"));
                post.setContent(rs.getString("content"));
                post.setCreatedAt(rs.getTimestamp("created_at"));
                post.setUpdatedAt(rs.getTimestamp("updated_at"));
                post.setUsername(rs.getString("username"));
                post.setUserRole(getRoleName(rs.getInt("role")));
                post.setReplyCount(rs.getInt("reply_count"));
                
                return post;
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return null;
    }
    
    // 添加回复
    public static boolean addReply(ForumReply reply) {
        String sql = "INSERT INTO forum_replies (post_id, user_id, content) VALUES (?, ?, ?)";
        
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, reply.getPostId());
            pstmt.setInt(2, reply.getUserId());
            pstmt.setString(3, reply.getContent());
            
            int rows = pstmt.executeUpdate();
            return rows > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // 更新回复
    public static boolean updateReply(ForumReply reply) {
        String sql = "UPDATE forum_replies SET content = ? WHERE id = ? AND user_id = ?";
        
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, reply.getContent());
            pstmt.setInt(2, reply.getId());
            pstmt.setInt(3, reply.getUserId());
            
            int rows = pstmt.executeUpdate();
            return rows > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // 删除回复
    public static boolean deleteReply(int replyId, int userId) {
        String sql = "DELETE FROM forum_replies WHERE id = ? AND user_id = ?";
        
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, replyId);
            pstmt.setInt(2, userId);
            
            int rows = pstmt.executeUpdate();
            return rows > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // 获取帖子的所有回复
    public static List<ForumReply> getPostReplies(int postId) {
        List<ForumReply> replies = new ArrayList<>();
        String sql = "SELECT r.*, u.username, u.role " +
                    "FROM forum_replies r " +
                    "JOIN users u ON r.user_id = u.id " +
                    "WHERE r.post_id = ? " +
                    "ORDER BY r.created_at ASC";
        
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, postId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                ForumReply reply = new ForumReply();
                reply.setId(rs.getInt("id"));
                reply.setPostId(rs.getInt("post_id"));
                reply.setUserId(rs.getInt("user_id"));
                reply.setContent(rs.getString("content"));
                reply.setCreatedAt(rs.getTimestamp("created_at"));
                reply.setUpdatedAt(rs.getTimestamp("updated_at"));
                reply.setUsername(rs.getString("username"));
                reply.setUserRole(getRoleName(rs.getInt("role")));
                
                replies.add(reply);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return replies;
    }
    
    // 获取单个回复详情
    public static ForumReply getReplyById(int replyId) {
        String sql = "SELECT r.*, u.username, u.role " +
                    "FROM forum_replies r " +
                    "JOIN users u ON r.user_id = u.id " +
                    "WHERE r.id = ?";
        
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, replyId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                ForumReply reply = new ForumReply();
                reply.setId(rs.getInt("id"));
                reply.setPostId(rs.getInt("post_id"));
                reply.setUserId(rs.getInt("user_id"));
                reply.setContent(rs.getString("content"));
                reply.setCreatedAt(rs.getTimestamp("created_at"));
                reply.setUpdatedAt(rs.getTimestamp("updated_at"));
                reply.setUsername(rs.getString("username"));
                reply.setUserRole(getRoleName(rs.getInt("role")));
                
                return reply;
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return null;
    }
    
    // 将角色ID转换为角色名称
    private static String getRoleName(int roleId) {
        switch (roleId) {
            case 1:
                return "学生";
            case 2:
                return "教师";
            case 3:
                return "企业";
            case 4:
                return "管理员";
            default:
                return "未知";
        }
    }
} 