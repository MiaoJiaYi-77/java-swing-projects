package dao.impl;

import dao.JournalDao;
import entity.Journal;
import utils.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * JournalDao实现类
 */
public class JournalDaoImpl implements JournalDao {

    @Override
    public int add(Journal journal) {
        String sql = "INSERT INTO journal (student_id, title, content, create_time) VALUES (?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS);
            pstmt.setInt(1, journal.getStudentId());
            pstmt.setString(2, journal.getTitle());
            pstmt.setString(3, journal.getContent());
            pstmt.setTimestamp(4, new Timestamp(journal.getCreateTime().getTime()));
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
        String sql = "DELETE FROM journal WHERE id = ?";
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
    public int update(Journal journal) {
        String sql = "UPDATE journal SET title = ?, content = ? WHERE id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, journal.getTitle());
            pstmt.setString(2, journal.getContent());
            pstmt.setInt(3, journal.getId());
            return pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, null);
        }
        return 0;
    }

    @Override
    public Journal findById(int id) {
        String sql = "SELECT j.*, s.name as student_name FROM journal j " +
                    "LEFT JOIN student s ON j.student_id = s.id " +
                    "WHERE j.id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, id);
            rs = pstmt.executeQuery();
            if (rs.next()) {
                return createJournal(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return null;
    }

    @Override
    public List<Journal> findByStudentId(int studentId) {
        String sql = "SELECT j.*, s.name as student_name FROM journal j " +
                    "LEFT JOIN student s ON j.student_id = s.id " +
                    "WHERE j.student_id = ? " +
                    "ORDER BY j.create_time DESC";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Journal> journals = new ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, studentId);
            rs = pstmt.executeQuery();
            while (rs.next()) {
                journals.add(createJournal(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return journals;
    }

    @Override
    public List<Journal> findAll() {
        String sql = "SELECT j.*, s.name as student_name FROM journal j " +
                    "LEFT JOIN student s ON j.student_id = s.id " +
                    "ORDER BY j.create_time DESC";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Journal> journals = new ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            while (rs.next()) {
                journals.add(createJournal(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return journals;
    }

    /**
     * 从ResultSet创建Journal对象
     */
    private Journal createJournal(ResultSet rs) throws SQLException {
        Journal journal = new Journal();
        journal.setId(rs.getInt("id"));
        journal.setStudentId(rs.getInt("student_id"));
        journal.setTitle(rs.getString("title"));
        journal.setContent(rs.getString("content"));
        journal.setCreateTime(rs.getTimestamp("create_time"));
        journal.setStudentName(rs.getString("student_name"));
        return journal;
    }
} 