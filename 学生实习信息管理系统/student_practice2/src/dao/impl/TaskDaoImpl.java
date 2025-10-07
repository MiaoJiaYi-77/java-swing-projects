package dao.impl;

import dao.TaskDao;
import entity.Task;
import utils.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * TaskDao实现类
 */
public class TaskDaoImpl implements TaskDao {

    @Override
    public int add(Task task) {
        String sql = "INSERT INTO task (student_id, assigner_id, title, description, create_time, deadline, status) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS);
            pstmt.setInt(1, task.getStudentId());
            pstmt.setInt(2, task.getAssignerId());
            pstmt.setString(3, task.getTitle());
            pstmt.setString(4, task.getDescription());
            pstmt.setTimestamp(5, new Timestamp(task.getCreateTime().getTime()));
            pstmt.setTimestamp(6, task.getDeadline() != null ? 
                    new Timestamp(task.getDeadline().getTime()) : null);
            pstmt.setInt(7, task.getStatus());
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
        String sql = "DELETE FROM task WHERE id = ?";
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
    public int update(Task task) {
        String sql = "UPDATE task SET title = ?, description = ?, deadline = ?, status = ? WHERE id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, task.getTitle());
            pstmt.setString(2, task.getDescription());
            pstmt.setTimestamp(3, task.getDeadline() != null ? 
                    new Timestamp(task.getDeadline().getTime()) : null);
            pstmt.setInt(4, task.getStatus());
            pstmt.setInt(5, task.getId());
            return pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, null);
        }
        return 0;
    }

    @Override
    public Task findById(int id) {
        String sql = "SELECT t.*, s.name as student_name, u.username as assigner_name, u.role as assigner_role " +
                    "FROM task t " +
                    "LEFT JOIN student s ON t.student_id = s.id " +
                    "LEFT JOIN user u ON t.assigner_id = u.id " +
                    "WHERE t.id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, id);
            rs = pstmt.executeQuery();
            if (rs.next()) {
                return createTask(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return null;
    }

    @Override
    public List<Task> findByStudentId(int studentId) {
        String sql = "SELECT t.*, s.name as student_name, u.username as assigner_name, u.role as assigner_role " +
                    "FROM task t " +
                    "LEFT JOIN student s ON t.student_id = s.id " +
                    "LEFT JOIN user u ON t.assigner_id = u.id " +
                    "WHERE t.student_id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Task> tasks = new ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, studentId);
            rs = pstmt.executeQuery();
            while (rs.next()) {
                tasks.add(createTask(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return tasks;
    }

    @Override
    public List<Task> findByAssignerId(int assignerId) {
        String sql = "SELECT t.*, s.name as student_name, u.username as assigner_name, u.role as assigner_role " +
                    "FROM task t " +
                    "LEFT JOIN student s ON t.student_id = s.id " +
                    "LEFT JOIN user u ON t.assigner_id = u.id " +
                    "WHERE t.assigner_id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Task> tasks = new ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, assignerId);
            rs = pstmt.executeQuery();
            while (rs.next()) {
                tasks.add(createTask(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return tasks;
    }

    @Override
    public List<Task> findAll() {
        String sql = "SELECT t.*, s.name as student_name, u.username as assigner_name, u.role as assigner_role " +
                    "FROM task t " +
                    "LEFT JOIN student s ON t.student_id = s.id " +
                    "LEFT JOIN user u ON t.assigner_id = u.id";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Task> tasks = new ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            while (rs.next()) {
                tasks.add(createTask(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return tasks;
    }

    /**
     * 从ResultSet创建Task对象
     */
    private Task createTask(ResultSet rs) throws SQLException {
        Task task = new Task();
        task.setId(rs.getInt("id"));
        task.setStudentId(rs.getInt("student_id"));
        task.setAssignerId(rs.getInt("assigner_id"));
        task.setTitle(rs.getString("title"));
        task.setDescription(rs.getString("description"));
        task.setCreateTime(rs.getTimestamp("create_time"));
        task.setDeadline(rs.getTimestamp("deadline"));
        task.setStatus(rs.getInt("status"));
        task.setStudentName(rs.getString("student_name"));
        task.setAssignerName(rs.getString("assigner_name"));
        task.setAssignerRole(rs.getInt("assigner_role"));
        return task;
    }
} 