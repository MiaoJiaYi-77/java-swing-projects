package dao.impl;

import dao.DiscussionDao;
import entity.Discussion;
import utils.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DiscussionDao实现类
 */
public class DiscussionDaoImpl implements DiscussionDao {

    @Override
    public int add(Discussion discussion) {
        String sql = "INSERT INTO discussion (parent_id, publisher_id, title, content, create_time, reply_count) " +
                    "VALUES (?, ?, ?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS);
            pstmt.setObject(1, discussion.getParentId());
            pstmt.setInt(2, discussion.getPublisherId());
            pstmt.setString(3, discussion.getTitle());
            pstmt.setString(4, discussion.getContent());
            pstmt.setTimestamp(5, new Timestamp(discussion.getCreateTime().getTime()));
            pstmt.setInt(6, discussion.getReplyCount());
            pstmt.executeUpdate();
            rs = pstmt.getGeneratedKeys();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return 0;
    }

    @Override
    public int deleteById(int id) {
        String sql = "DELETE FROM discussion WHERE id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, id);
            return pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, null);
        }
        return 0;
    }

    @Override
    public int update(Discussion discussion) {
        String sql = "UPDATE discussion SET title = ?, content = ?, reply_count = ? WHERE id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, discussion.getTitle());
            pstmt.setString(2, discussion.getContent());
            pstmt.setInt(3, discussion.getReplyCount());
            pstmt.setInt(4, discussion.getId());
            return pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, null);
        }
        return 0;
    }

    @Override
    public Discussion findById(int id) {
        String sql = "SELECT d.*, u.username as publisher_name FROM discussion d " +
                    "LEFT JOIN user u ON d.publisher_id = u.id " +
                    "WHERE d.id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, id);
            rs = pstmt.executeQuery();
            if (rs.next()) {
                return createDiscussion(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return null;
    }

    @Override
    public List<Discussion> findByParentId(int parentId) {
        String sql = "SELECT d.*, u.username as publisher_name FROM discussion d " +
                    "LEFT JOIN user u ON d.publisher_id = u.id " +
                    "WHERE d.parent_id = ? " +
                    "ORDER BY d.create_time ASC";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Discussion> discussions = new ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, parentId);
            rs = pstmt.executeQuery();
            while (rs.next()) {
                discussions.add(createDiscussion(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return discussions;
    }

    @Override
    public List<Discussion> findByPublisherId(int publisherId) {
        String sql = "SELECT d.*, u.username as publisher_name FROM discussion d " +
                    "LEFT JOIN user u ON d.publisher_id = u.id " +
                    "WHERE d.publisher_id = ? " +
                    "ORDER BY d.create_time DESC";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Discussion> discussions = new ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, publisherId);
            rs = pstmt.executeQuery();
            while (rs.next()) {
                discussions.add(createDiscussion(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return discussions;
    }

    @Override
    public List<Discussion> findAll() {
        String sql = "SELECT d.*, u.username as publisher_name FROM discussion d " +
                    "LEFT JOIN user u ON d.publisher_id = u.id " +
                    "WHERE d.parent_id IS NULL " +
                    "ORDER BY d.create_time DESC";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Discussion> discussions = new ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            while (rs.next()) {
                discussions.add(createDiscussion(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return discussions;
    }

    /**
     * 从ResultSet创建Discussion对象
     */
    private Discussion createDiscussion(ResultSet rs) throws SQLException {
        Discussion discussion = new Discussion();
        discussion.setId(rs.getInt("id"));
        discussion.setParentId(rs.getObject("parent_id") != null ? rs.getInt("parent_id") : null);
        discussion.setPublisherId(rs.getInt("publisher_id"));
        discussion.setTitle(rs.getString("title"));
        discussion.setContent(rs.getString("content"));
        discussion.setCreateTime(rs.getTimestamp("create_time"));
        discussion.setReplyCount(rs.getInt("reply_count"));
        discussion.setPublisherName(rs.getString("publisher_name"));
        return discussion;
    }
} 