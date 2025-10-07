package com.trainticket.service;

import com.trainticket.model.Announcement;
import com.trainticket.util.DatabaseUtil;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AnnouncementService {
    
    public Announcement createAnnouncement(Announcement announcement) throws SQLException {
        String sql = "INSERT INTO announcements (title, content, status, created_by) VALUES (?, ?, 'ACTIVE', ?)";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, announcement.getTitle());
            stmt.setString(2, announcement.getContent());
            stmt.setLong(3, announcement.getCreatedBy());
            
            if (stmt.executeUpdate() > 0) {
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        Long announcementId = rs.getLong(1);
                        // 获取完整的公告信息
                        return getAnnouncementById(announcementId);
                    }
                }
            }
            return null;
        }
    }
    
    public boolean deleteAnnouncement(Long announcementId) throws SQLException {
        String sql = "DELETE FROM announcements WHERE announcement_id = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, announcementId);
            
            return stmt.executeUpdate() > 0;
        }
    }
    
    public boolean updateAnnouncementStatus(Long announcementId, String status) throws SQLException {
        String sql = "UPDATE announcements SET status = ? WHERE announcement_id = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, status);
            stmt.setLong(2, announcementId);
            
            return stmt.executeUpdate() > 0;
        }
    }
    
    public List<Announcement> getAllAnnouncements() throws SQLException {
        String sql = "SELECT a.*, u.username as created_by_username " +
                    "FROM announcements a " +
                    "LEFT JOIN users u ON a.created_by = u.user_id " +
                    "ORDER BY a.created_at DESC";
        List<Announcement> announcements = new ArrayList<>();
        
        try (Connection conn = DatabaseUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                announcements.add(mapResultSetToAnnouncement(rs));
            }
        }
        return announcements;
    }
    
    public List<Announcement> getActiveAnnouncements() throws SQLException {
        String sql = "SELECT a.*, u.username as created_by_username " +
                    "FROM announcements a " +
                    "LEFT JOIN users u ON a.created_by = u.user_id " +
                    "WHERE a.status = 'ACTIVE' " +
                    "ORDER BY a.created_at DESC";
        
        List<Announcement> announcements = new ArrayList<>();
        
        try (Connection conn = DatabaseUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                announcements.add(mapResultSetToAnnouncement(rs));
            }
        }
        return announcements;
    }
    
    public Announcement getAnnouncementById(Long announcementId) throws SQLException {
        String sql = "SELECT a.*, u.username as created_by_username " +
                    "FROM announcements a " +
                    "LEFT JOIN users u ON a.created_by = u.user_id " +
                    "WHERE a.announcement_id = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, announcementId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToAnnouncement(rs);
                }
            }
        }
        return null;
    }
    
    private Announcement mapResultSetToAnnouncement(ResultSet rs) throws SQLException {
        Announcement announcement = new Announcement();
        announcement.setAnnouncementId(rs.getLong("announcement_id"));
        announcement.setTitle(rs.getString("title"));
        announcement.setContent(rs.getString("content"));
        announcement.setStatus(rs.getString("status"));
        announcement.setCreatedBy(rs.getLong("created_by"));
        announcement.setCreatedAt(rs.getTimestamp("created_at"));
        announcement.setUpdatedAt(rs.getTimestamp("updated_at"));
        
        String createdByUsername = rs.getString("created_by_username");
        announcement.setCreatedByUsername(createdByUsername != null ? createdByUsername : "未知用户");
        
        return announcement;
    }
} 