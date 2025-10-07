package utils;

import entity.Log;
import java.sql.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class LogManager {
    
    // 添加日志
    public static boolean addLog(Log log) {
        String sql = "INSERT INTO logs (student_id, content, log_date) VALUES (?, ?, ?)";
        
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, log.getStudentId());
            pstmt.setString(2, log.getContent());
            pstmt.setDate(3, new java.sql.Date(log.getLogDate().getTime()));
            
            int rows = pstmt.executeUpdate();
            return rows > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // 更新日志
    public static boolean updateLog(Log log) {
        String sql = "UPDATE logs SET content = ?, log_date = ? WHERE id = ? AND student_id = ?";
        
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, log.getContent());
            pstmt.setDate(2, new java.sql.Date(log.getLogDate().getTime()));
            pstmt.setInt(3, log.getId());
            pstmt.setInt(4, log.getStudentId());
            
            int rows = pstmt.executeUpdate();
            return rows > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // 删除日志
    public static boolean deleteLog(int logId) {
        String sql = "DELETE FROM logs WHERE id = ?";
        
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, logId);
            
            int rows = pstmt.executeUpdate();
            return rows > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // 获取学生的所有日志
    public static List<Log> getStudentLogs(int studentId) {
        List<Log> logs = new ArrayList<>();
        String sql = "SELECT l.*, s.name as student_name FROM logs l " +
                    "JOIN students s ON l.student_id = s.id " +
                    "WHERE l.student_id = ? " +
                    "ORDER BY l.log_date DESC";
        
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, studentId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                logs.add(createLogFromResultSet(rs));
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return logs;
    }
    
    // 获取所有日志
    public static List<Log> getAllLogs() {
        List<Log> logs = new ArrayList<>();
        String sql = "SELECT l.*, s.name as student_name FROM logs l " +
                    "JOIN students s ON l.student_id = s.id " +
                    "ORDER BY l.log_date DESC";
        
        try (Connection conn = DBUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                logs.add(createLogFromResultSet(rs));
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return logs;
    }
    
    // 按ID获取日志
    public static Log getLogById(int logId) {
        String sql = "SELECT l.*, s.name as student_name FROM logs l " +
                    "JOIN students s ON l.student_id = s.id " +
                    "WHERE l.id = ?";
        
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, logId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return createLogFromResultSet(rs);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return null;
    }
    
    // 搜索日志
    public static List<Log> searchLogs(String keyword) {
        List<Log> logs = new ArrayList<>();
        String sql = "SELECT l.*, s.name as student_name FROM logs l " +
                    "JOIN students s ON l.student_id = s.id " +
                    "WHERE l.content LIKE ? OR s.name LIKE ? " +
                    "ORDER BY l.log_date DESC";
        
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            String searchPattern = "%" + keyword + "%";
            pstmt.setString(1, searchPattern);
            pstmt.setString(2, searchPattern);
            
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                logs.add(createLogFromResultSet(rs));
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return logs;
    }
    
    // 按日期范围获取日志
    public static List<Log> getLogsByDateRange(Date startDate, Date endDate) {
        List<Log> logs = new ArrayList<>();
        String sql = "SELECT l.*, s.name as student_name FROM logs l " +
                    "JOIN students s ON l.student_id = s.id " +
                    "WHERE l.log_date BETWEEN ? AND ? " +
                    "ORDER BY l.log_date DESC";
        
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setDate(1, new java.sql.Date(startDate.getTime()));
            pstmt.setDate(2, new java.sql.Date(endDate.getTime()));
            
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                logs.add(createLogFromResultSet(rs));
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return logs;
    }
    
    // 从ResultSet创建Log对象
    private static Log createLogFromResultSet(ResultSet rs) throws SQLException {
        Log log = new Log();
        log.setId(rs.getInt("id"));
        log.setStudentId(rs.getInt("student_id"));
        log.setContent(rs.getString("content"));
        log.setLogDate(rs.getDate("log_date"));
        log.setCreatedAt(rs.getTimestamp("created_at"));
        log.setUpdatedAt(rs.getTimestamp("updated_at"));
        log.setStudentName(rs.getString("student_name"));
        return log;
    }
} 