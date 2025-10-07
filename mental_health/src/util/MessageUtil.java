package util;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MessageUtil {
    
    // 发送离线消息
    public static void sendOfflineMessage(String senderType, int senderId, 
                                        String receiverType, int receiverId, 
                                        String content) throws SQLException {
        try (Connection conn = DatabaseUtil.getConnection()) {
            String sql = "INSERT INTO messages (sender_type, sender_id, receiver_type, receiver_id, " +
                        "message_content, message_type) VALUES (?, ?, ?, ?, ?, 'text')";
            
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, senderType);
                pstmt.setInt(2, senderId);
                pstmt.setString(3, receiverType);
                pstmt.setInt(4, receiverId);
                pstmt.setString(5, content);
                pstmt.executeUpdate();
            }
        }
    }

    // 获取用户的离线消息
    public static List<Message> getOfflineMessages(String receiverType, int receiverId) throws SQLException {
        List<Message> messages = new ArrayList<>();
        try (Connection conn = DatabaseUtil.getConnection()) {
            String sql = "SELECT m.*, " +
                        "CASE WHEN m.sender_type = 'user' THEN u.real_name " +
                        "     WHEN m.sender_type = 'admin' THEN a.real_name END as sender_name " +
                        "FROM messages m " +
                        "LEFT JOIN users u ON m.sender_type = 'user' AND m.sender_id = u.user_id " +
                        "LEFT JOIN administrators a ON m.sender_type = 'admin' AND m.sender_id = a.admin_id " +
                        "WHERE m.receiver_type = ? AND m.receiver_id = ? " +
                        "ORDER BY m.created_at DESC";
            
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, receiverType);
                pstmt.setInt(2, receiverId);
                ResultSet rs = pstmt.executeQuery();
                
                while (rs.next()) {
                    messages.add(new Message(
                        rs.getInt("message_id"),
                        rs.getString("sender_type"),
                        rs.getInt("sender_id"),
                        rs.getString("sender_name"),
                        rs.getString("receiver_type"),
                        rs.getInt("receiver_id"),
                        rs.getString("message_content"),
                        rs.getTimestamp("created_at"),
                        rs.getBoolean("is_read")
                    ));
                }
            }
        }
        return messages;
    }

    // 标记消息为已读
    public static void markMessageAsRead(int messageId) throws SQLException {
        try (Connection conn = DatabaseUtil.getConnection()) {
            String sql = "UPDATE messages SET is_read = true WHERE message_id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, messageId);
                pstmt.executeUpdate();
            }
        }
    }

    // 创建聊天会话
    public static int createChatSession(int userId, int adminId) throws SQLException {
        try (Connection conn = DatabaseUtil.getConnection()) {
            String sql = "INSERT INTO chat_sessions (user_id, admin_id, status, started_at) " +
                        "VALUES (?, ?, 'active', CURRENT_TIMESTAMP)";
            
            try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                pstmt.setInt(1, userId);
                pstmt.setInt(2, adminId);
                pstmt.executeUpdate();
                
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    return rs.getInt(1);
                }
                throw new SQLException("创建聊天会话失败，未获取到会话ID");
            }
        }
    }

    // 发送聊天消息
    public static void sendChatMessage(int sessionId, String senderType, 
                                     int senderId, String content) throws SQLException {
        try (Connection conn = DatabaseUtil.getConnection()) {
            String sql = "INSERT INTO chat_messages (session_id, sender_type, sender_id, " +
                        "message_content, message_type) VALUES (?, ?, ?, ?, 'text')";
            
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, sessionId);
                pstmt.setString(2, senderType);
                pstmt.setInt(3, senderId);
                pstmt.setString(4, content);
                pstmt.executeUpdate();
            }
        }
    }

    // 获取聊天会话的所有消息
    public static List<ChatMessage> getChatMessages(int sessionId) throws SQLException {
        List<ChatMessage> messages = new ArrayList<>();
        try (Connection conn = DatabaseUtil.getConnection()) {
            String sql = "SELECT cm.*, " +
                        "CASE WHEN cm.sender_type = 'user' THEN u.real_name " +
                        "     WHEN cm.sender_type = 'admin' THEN a.real_name END as sender_name " +
                        "FROM chat_messages cm " +
                        "LEFT JOIN users u ON cm.sender_type = 'user' AND cm.sender_id = u.user_id " +
                        "LEFT JOIN administrators a ON cm.sender_type = 'admin' AND cm.sender_id = a.admin_id " +
                        "WHERE cm.session_id = ? " +
                        "ORDER BY cm.created_at ASC";
            
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, sessionId);
                ResultSet rs = pstmt.executeQuery();
                
                while (rs.next()) {
                    messages.add(new ChatMessage(
                        rs.getInt("message_id"),
                        rs.getInt("session_id"),
                        rs.getString("sender_type"),
                        rs.getInt("sender_id"),
                        rs.getString("sender_name"),
                        rs.getString("message_content"),
                        rs.getTimestamp("created_at"),
                        rs.getBoolean("is_read")
                    ));
                }
            }
        }
        return messages;
    }

    // 获取用户的活跃聊天会话
    public static Integer getActiveSessionId(int userId) throws SQLException {
        try (Connection conn = DatabaseUtil.getConnection()) {
            String sql = "SELECT session_id FROM chat_sessions " +
                        "WHERE user_id = ? AND status = 'active' " +
                        "ORDER BY created_at DESC LIMIT 1";
            
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, userId);
                ResultSet rs = pstmt.executeQuery();
                
                if (rs.next()) {
                    return rs.getInt("session_id");
                }
                return null;
            }
        }
    }

    // 获取管理员的所有活跃聊天会话
    public static List<ChatSession> getAdminActiveSessions(int adminId) throws SQLException {
        List<ChatSession> sessions = new ArrayList<>();
        try (Connection conn = DatabaseUtil.getConnection()) {
            String sql = "SELECT cs.*, u.real_name as user_name " +
                        "FROM chat_sessions cs " +
                        "JOIN users u ON cs.user_id = u.user_id " +
                        "WHERE cs.admin_id = ? AND cs.status = 'active' " +
                        "ORDER BY cs.created_at DESC";
            
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, adminId);
                ResultSet rs = pstmt.executeQuery();
                
                while (rs.next()) {
                    sessions.add(new ChatSession(
                        rs.getInt("session_id"),
                        rs.getInt("user_id"),
                        rs.getString("user_name"),
                        rs.getInt("admin_id"),
                        rs.getString("status"),
                        rs.getTimestamp("created_at"),
                        rs.getTimestamp("started_at"),
                        rs.getTimestamp("closed_at")
                    ));
                }
            }
        }
        return sessions;
    }

    // 关闭聊天会话
    public static void closeChatSession(int sessionId) throws SQLException {
        try (Connection conn = DatabaseUtil.getConnection()) {
            String sql = "UPDATE chat_sessions SET status = 'closed', closed_at = CURRENT_TIMESTAMP " +
                        "WHERE session_id = ?";
            
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, sessionId);
                pstmt.executeUpdate();
            }
        }
    }

    // 消息实体类
    public static class Message {
        private int messageId;
        private String senderType;
        private int senderId;
        private String senderName;
        private String receiverType;
        private int receiverId;
        private String content;
        private Timestamp createdAt;
        private boolean isRead;

        public Message(int messageId, String senderType, int senderId, String senderName,
                      String receiverType, int receiverId, String content, 
                      Timestamp createdAt, boolean isRead) {
            this.messageId = messageId;
            this.senderType = senderType;
            this.senderId = senderId;
            this.senderName = senderName;
            this.receiverType = receiverType;
            this.receiverId = receiverId;
            this.content = content;
            this.createdAt = createdAt;
            this.isRead = isRead;
        }

        // Getters
        public int getMessageId() { return messageId; }
        public String getSenderType() { return senderType; }
        public int getSenderId() { return senderId; }
        public String getSenderName() { return senderName; }
        public String getReceiverType() { return receiverType; }
        public int getReceiverId() { return receiverId; }
        public String getContent() { return content; }
        public Timestamp getCreatedAt() { return createdAt; }
        public boolean isRead() { return isRead; }
    }

    // 聊天消息实体类
    public static class ChatMessage {
        private int messageId;
        private int sessionId;
        private String senderType;
        private int senderId;
        private String senderName;
        private String content;
        private Timestamp createdAt;
        private boolean isRead;

        public ChatMessage(int messageId, int sessionId, String senderType, int senderId,
                         String senderName, String content, Timestamp createdAt, boolean isRead) {
            this.messageId = messageId;
            this.sessionId = sessionId;
            this.senderType = senderType;
            this.senderId = senderId;
            this.senderName = senderName;
            this.content = content;
            this.createdAt = createdAt;
            this.isRead = isRead;
        }

        // Getters
        public int getMessageId() { return messageId; }
        public int getSessionId() { return sessionId; }
        public String getSenderType() { return senderType; }
        public int getSenderId() { return senderId; }
        public String getSenderName() { return senderName; }
        public String getContent() { return content; }
        public Timestamp getCreatedAt() { return createdAt; }
        public boolean isRead() { return isRead; }
    }

    // 聊天会话实体类
    public static class ChatSession {
        private int sessionId;
        private int userId;
        private String userName;
        private int adminId;
        private String status;
        private Timestamp createdAt;
        private Timestamp startedAt;
        private Timestamp closedAt;

        public ChatSession(int sessionId, int userId, String userName, int adminId,
                         String status, Timestamp createdAt, Timestamp startedAt, 
                         Timestamp closedAt) {
            this.sessionId = sessionId;
            this.userId = userId;
            this.userName = userName;
            this.adminId = adminId;
            this.status = status;
            this.createdAt = createdAt;
            this.startedAt = startedAt;
            this.closedAt = closedAt;
        }

        // Getters
        public int getSessionId() { return sessionId; }
        public int getUserId() { return userId; }
        public String getUserName() { return userName; }
        public int getAdminId() { return adminId; }
        public String getStatus() { return status; }
        public Timestamp getCreatedAt() { return createdAt; }
        public Timestamp getStartedAt() { return startedAt; }
        public Timestamp getClosedAt() { return closedAt; }
    }
} 