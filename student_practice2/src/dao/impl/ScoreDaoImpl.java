package dao.impl;

import dao.ScoreDao;
import entity.Score;
import utils.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * ScoreDao实现类
 */
public class ScoreDaoImpl implements ScoreDao {

    @Override
    public int add(Score score) {
        String sql = "INSERT INTO score (student_id, teacher_id, score, comment, create_time) VALUES (?, ?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS);
            pstmt.setInt(1, score.getStudentId());
            pstmt.setInt(2, score.getTeacherId());
            pstmt.setDouble(3, score.getScore());
            pstmt.setString(4, score.getComment());
            pstmt.setTimestamp(5, new Timestamp(score.getCreateTime().getTime()));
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
        String sql = "DELETE FROM score WHERE id = ?";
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
    public int update(Score score) {
        String sql = "UPDATE score SET score = ?, comment = ? WHERE id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setDouble(1, score.getScore());
            pstmt.setString(2, score.getComment());
            pstmt.setInt(3, score.getId());
            return pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, null);
        }
        return 0;
    }

    @Override
    public Score findById(int id) {
        String sql = "SELECT s.*, st.name as student_name FROM score s " +
                    "LEFT JOIN student st ON s.student_id = st.id " +
                    "WHERE s.id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, id);
            rs = pstmt.executeQuery();
            if (rs.next()) {
                return createScore(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return null;
    }

    @Override
    public List<Score> findByStudentId(int studentId) {
        String sql = "SELECT s.*, st.name as student_name FROM score s " +
                    "LEFT JOIN student st ON s.student_id = st.id " +
                    "WHERE s.student_id = ? " +
                    "ORDER BY s.create_time DESC";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Score> scores = new ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, studentId);
            rs = pstmt.executeQuery();
            while (rs.next()) {
                scores.add(createScore(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return scores;
    }

    @Override
    public List<Score> findByTeacherId(int teacherId) {
        String sql = "SELECT s.*, st.name as student_name FROM score s " +
                    "LEFT JOIN student st ON s.student_id = st.id " +
                    "WHERE s.teacher_id = ? " +
                    "ORDER BY s.create_time DESC";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Score> scores = new ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, teacherId);
            rs = pstmt.executeQuery();
            while (rs.next()) {
                scores.add(createScore(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return scores;
    }

    @Override
    public List<Score> findAll() {
        String sql = "SELECT s.*, st.name as student_name FROM score s " +
                    "LEFT JOIN student st ON s.student_id = st.id " +
                    "ORDER BY s.create_time DESC";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Score> scores = new ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            while (rs.next()) {
                scores.add(createScore(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return scores;
    }
    
    /**
     * 从ResultSet创建Score对象
     */
    private Score createScore(ResultSet rs) throws SQLException {
        Score score = new Score();
        score.setId(rs.getInt("id"));
        score.setStudentId(rs.getInt("student_id"));
        score.setTeacherId(rs.getInt("teacher_id"));
        score.setScore(rs.getDouble("score"));
        score.setComment(rs.getString("comment"));
        score.setCreateTime(rs.getTimestamp("create_time"));
        score.setStudentName(rs.getString("student_name"));
        return score;
    }
} 