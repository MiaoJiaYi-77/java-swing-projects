package view.consultation;

import util.DatabaseUtil;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.Vector;
import java.time.format.DateTimeFormatter;

public class ConsultationManagementFrame extends JFrame {
    private int adminId;
    private JTable userTable;
    private JTable messageTable;
    private JSplitPane splitPane;
    private JTextArea messageInput;
    private int selectedUserId = -1;
    private DefaultTableModel userTableModel;
    private DefaultTableModel messageTableModel;
    private DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public ConsultationManagementFrame(int adminId) {
        this.adminId = adminId;
        setTitle("咨询管理");
        setSize(1200, 800);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // 创建主分割面板
        splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerLocation(400);

        // 创建左侧用户列表面板
        createUserListPanel();

        // 创建右侧消息面板
        createMessagePanel();

        add(splitPane);
        
        // 加载用户列表
        refreshUserList();
    }

    private void createUserListPanel() {
        JPanel leftPanel = new JPanel(new BorderLayout(5, 5));
        leftPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        // 创建用户表格
        Vector<String> columns = new Vector<>();
        columns.add("用户ID");
        columns.add("姓名");
        columns.add("最近得分");
        columns.add("评估结果");
        columns.add("状态");

        userTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        userTable = new JTable(userTableModel);
        userTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        userTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = userTable.getSelectedRow();
                if (row != -1) {
                    selectedUserId = Integer.parseInt(userTable.getValueAt(row, 0).toString());
                    refreshMessageHistory();
                }
            }
        });

        // 添加搜索面板
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JTextField searchField = new JTextField(20);
        JButton searchButton = new JButton("搜索");
        searchButton.addActionListener(e -> searchUsers(searchField.getText()));
        
        searchPanel.add(new JLabel("搜索用户："));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);

        // 添加刷新按钮
        JButton refreshButton = new JButton("刷新列表");
        refreshButton.addActionListener(e -> refreshUserList());
        searchPanel.add(refreshButton);

        leftPanel.add(searchPanel, BorderLayout.NORTH);
        leftPanel.add(new JScrollPane(userTable), BorderLayout.CENTER);

        splitPane.setLeftComponent(leftPanel);
    }

    private void createMessagePanel() {
        JPanel rightPanel = new JPanel(new BorderLayout(5, 5));
        rightPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        // 创建消息历史表格
        Vector<String> columns = new Vector<>();
        columns.add("发送者");
        columns.add("消息内容");
        columns.add("时间");

        messageTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        messageTable = new JTable(messageTableModel);
        messageTable.setRowHeight(30);

        // 创建消息输入区域
        messageInput = new JTextArea(4, 40);
        messageInput.setLineWrap(true);
        messageInput.setWrapStyleWord(true);

        JButton sendButton = new JButton("发送");
        sendButton.addActionListener(e -> sendMessage());

        // 创建快速回复按钮面板
        JPanel quickReplyPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        String[] quickReplies = {
            "您好，我是您的心理咨询师，有什么可以帮您？",
            "建议您可以尝试一些放松的方法",
            "我们可以约个时间详细聊聊",
            "这种情况是很常见的，不用太担心"
        };

        for (String reply : quickReplies) {
            JButton quickReplyButton = new JButton(reply);
            quickReplyButton.addActionListener(e -> messageInput.setText(reply));
            quickReplyPanel.add(quickReplyButton);
        }

        // 组装右侧面板
        JPanel inputPanel = new JPanel(new BorderLayout(5, 5));
        inputPanel.add(new JScrollPane(messageInput), BorderLayout.CENTER);
        inputPanel.add(sendButton, BorderLayout.EAST);

        rightPanel.add(new JScrollPane(messageTable), BorderLayout.CENTER);
        rightPanel.add(quickReplyPanel, BorderLayout.NORTH);
        rightPanel.add(inputPanel, BorderLayout.SOUTH);

        splitPane.setRightComponent(rightPanel);
    }

    private void refreshUserList() {
        try (Connection conn = DatabaseUtil.getConnection()) {
            String sql = 
                "SELECT DISTINCT u.user_id, u.real_name, " +
                "e.total_score, e.evaluation_result, " +
                "CASE WHEN cs.status = 'waiting' THEN '等待回复' " +
                "     WHEN cs.status = 'active' THEN '对话中' " +
                "     ELSE '无进行中会话' END as chat_status, " +
                "COALESCE(cs.created_at, e.created_at) as sort_date " +
                "FROM users u " +
                "LEFT JOIN evaluations e ON u.user_id = e.user_id " +
                "LEFT JOIN chat_sessions cs ON u.user_id = cs.user_id AND cs.status != 'closed' " +
                "WHERE e.evaluation_id = (" +
                "    SELECT evaluation_id FROM evaluations " +
                "    WHERE user_id = u.user_id " +
                "    ORDER BY completed_at DESC LIMIT 1" +
                ") " +
                "ORDER BY e.total_score ASC, sort_date DESC";

            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                ResultSet rs = pstmt.executeQuery();
                userTableModel.setRowCount(0);

                while (rs.next()) {
                    Vector<String> row = new Vector<>();
                    row.add(String.valueOf(rs.getInt("user_id")));
                    row.add(rs.getString("real_name"));
                    row.add(String.valueOf(rs.getInt("total_score")));
                    row.add(rs.getString("evaluation_result"));
                    row.add(rs.getString("chat_status"));
                    userTableModel.addRow(row);
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "加载用户列表失败：" + e.getMessage());
            e.printStackTrace();
        }
    }

    private void searchUsers(String keyword) {
        try (Connection conn = DatabaseUtil.getConnection()) {
            String sql = 
                "SELECT DISTINCT u.user_id, u.real_name, " +
                "e.total_score, e.evaluation_result, " +
                "CASE WHEN cs.status = 'waiting' THEN '等待回复' " +
                "     WHEN cs.status = 'active' THEN '对话中' " +
                "     ELSE '无进行中会话' END as chat_status, " +
                "COALESCE(cs.created_at, e.created_at) as sort_date " +
                "FROM users u " +
                "LEFT JOIN evaluations e ON u.user_id = e.user_id " +
                "LEFT JOIN chat_sessions cs ON u.user_id = cs.user_id AND cs.status != 'closed' " +
                "WHERE (u.real_name LIKE ? OR u.username LIKE ?) " +
                "AND e.evaluation_id = (" +
                "    SELECT evaluation_id FROM evaluations " +
                "    WHERE user_id = u.user_id " +
                "    ORDER BY completed_at DESC LIMIT 1" +
                ") " +
                "ORDER BY e.total_score ASC, sort_date DESC";

            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, "%" + keyword + "%");
                pstmt.setString(2, "%" + keyword + "%");
                ResultSet rs = pstmt.executeQuery();
                userTableModel.setRowCount(0);

                while (rs.next()) {
                    Vector<String> row = new Vector<>();
                    row.add(String.valueOf(rs.getInt("user_id")));
                    row.add(rs.getString("real_name"));
                    row.add(String.valueOf(rs.getInt("total_score")));
                    row.add(rs.getString("evaluation_result"));
                    row.add(rs.getString("chat_status"));
                    userTableModel.addRow(row);
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "搜索用户失败：" + e.getMessage());
            e.printStackTrace();
        }
    }

    private void refreshMessageHistory() {
        if (selectedUserId == -1) return;

        try (Connection conn = DatabaseUtil.getConnection()) {
            String sql = 
                "SELECT m.*, " +
                "CASE WHEN m.sender_type = 'admin' THEN a.real_name " +
                "     ELSE u.real_name END as sender_name " +
                "FROM messages m " +
                "LEFT JOIN administrators a ON m.sender_type = 'admin' AND m.sender_id = a.admin_id " +
                "LEFT JOIN users u ON m.sender_type = 'user' AND m.sender_id = u.user_id " +
                "WHERE (m.sender_type = 'user' AND m.sender_id = ?) " +
                "   OR (m.receiver_type = 'user' AND m.receiver_id = ?) " +
                "ORDER BY m.created_at ASC";

            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, selectedUserId);
                pstmt.setInt(2, selectedUserId);
                ResultSet rs = pstmt.executeQuery();
                messageTableModel.setRowCount(0);

                while (rs.next()) {
                    Vector<String> row = new Vector<>();
                    row.add(rs.getString("sender_name"));
                    row.add(rs.getString("message_content"));
                    row.add(rs.getTimestamp("created_at").toLocalDateTime().format(dateFormatter));
                    messageTableModel.addRow(row);
                }

                // 更新消息为已读
                updateMessagesAsRead();
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "加载消息历史失败：" + e.getMessage());
            e.printStackTrace();
        }
    }

    private void updateMessagesAsRead() {
        try (Connection conn = DatabaseUtil.getConnection()) {
            String sql = "UPDATE messages SET is_read = true " +
                        "WHERE sender_type = 'user' AND sender_id = ? " +
                        "AND receiver_type = 'admin' AND receiver_id = ?";
            
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, selectedUserId);
                pstmt.setInt(2, adminId);
                pstmt.executeUpdate();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void sendMessage() {
        if (selectedUserId == -1) {
            JOptionPane.showMessageDialog(this, "请先选择一个用户");
            return;
        }

        String message = messageInput.getText().trim();
        if (message.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请输入消息内容");
            return;
        }

        try (Connection conn = DatabaseUtil.getConnection()) {
            // 检查或创建会话
            int sessionId = getOrCreateChatSession();

            // 发送消息
            String sql = "INSERT INTO messages (sender_type, sender_id, receiver_type, receiver_id, " +
                        "message_content, message_type, is_read) " +
                        "VALUES ('admin', ?, 'user', ?, ?, 'text', false)";
            
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, adminId);
                pstmt.setInt(2, selectedUserId);
                pstmt.setString(3, message);
                pstmt.executeUpdate();

                // 清空输入框并刷新消息列表
                messageInput.setText("");
                refreshMessageHistory();
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "发送消息失败：" + e.getMessage());
            e.printStackTrace();
        }
    }

    private int getOrCreateChatSession() throws SQLException {
        try (Connection conn = DatabaseUtil.getConnection()) {
            // 检查是否存在活动会话
            String checkSql = "SELECT session_id FROM chat_sessions " +
                            "WHERE user_id = ? AND admin_id = ? AND status != 'closed'";
            
            try (PreparedStatement pstmt = conn.prepareStatement(checkSql)) {
                pstmt.setInt(1, selectedUserId);
                pstmt.setInt(2, adminId);
                ResultSet rs = pstmt.executeQuery();
                
                if (rs.next()) {
                    return rs.getInt("session_id");
                }
            }

            // 创建新会话
            String createSql = "INSERT INTO chat_sessions (user_id, admin_id, status, started_at) " +
                             "VALUES (?, ?, 'active', CURRENT_TIMESTAMP)";
            
            try (PreparedStatement pstmt = conn.prepareStatement(createSql, Statement.RETURN_GENERATED_KEYS)) {
                pstmt.setInt(1, selectedUserId);
                pstmt.setInt(2, adminId);
                pstmt.executeUpdate();

                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        throw new SQLException("Failed to create chat session");
    }
} 