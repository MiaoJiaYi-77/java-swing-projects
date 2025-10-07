package view.chat;

import util.MessageUtil;
import util.DatabaseUtil;
import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

public class ChatFrame extends JFrame {
    private int userId;
    private Integer sessionId;
    private String userType;
    private int userRoleId;
    private JTextArea messageArea;
    private JPanel chatPanel;
    private JComboBox<AdminInfo> adminComboBox;
    private Timer refreshTimer;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("HH:mm:ss");

    public ChatFrame(String userType, int userRoleId) {
        this.userType = userType;
        this.userRoleId = userRoleId;
        
        if (userType.equals("user")) {
            this.userId = userRoleId;
            setTitle("在线咨询");
        } else {
            setTitle("咨询管理");
        }
        
        setSize(800, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // 创建主面板
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 创建顶部面板
        JPanel topPanel = new JPanel(new BorderLayout(5, 5));
        JLabel titleLabel = new JLabel(getTitle(), SwingConstants.CENTER);
        titleLabel.setFont(new Font("宋体", Font.BOLD, 20));
        topPanel.add(titleLabel, BorderLayout.NORTH);

        // 如果是用户，添加管理员选择下拉框
        if (userType.equals("user")) {
            JPanel selectPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            selectPanel.add(new JLabel("选择咨询师："));
            adminComboBox = new JComboBox<>();
            loadAdminList();
            selectPanel.add(adminComboBox);
            
            JButton startChatButton = new JButton("开始咨询");
            startChatButton.addActionListener(e -> startNewChat());
            selectPanel.add(startChatButton);
            
            topPanel.add(selectPanel, BorderLayout.CENTER);
        }

        mainPanel.add(topPanel, BorderLayout.NORTH);

        // 创建聊天消息显示区域
        chatPanel = new JPanel();
        chatPanel.setLayout(new BoxLayout(chatPanel, BoxLayout.Y_AXIS));
        JScrollPane chatScrollPane = new JScrollPane(chatPanel);
        chatScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        mainPanel.add(chatScrollPane, BorderLayout.CENTER);

        // 创建底部发送面板
        JPanel bottomPanel = new JPanel(new BorderLayout(5, 5));
        messageArea = new JTextArea(3, 40);
        messageArea.setLineWrap(true);
        messageArea.setWrapStyleWord(true);
        JScrollPane textScrollPane = new JScrollPane(messageArea);
        bottomPanel.add(textScrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton sendButton = new JButton("发送");
        JButton closeSessionButton = new JButton("结束会话");
        JButton closeButton = new JButton("关闭窗口");

        sendButton.addActionListener(e -> sendMessage());
        closeSessionButton.addActionListener(e -> closeCurrentSession());
        closeButton.addActionListener(e -> dispose());

        buttonPanel.add(sendButton);
        buttonPanel.add(closeSessionButton);
        buttonPanel.add(closeButton);
        bottomPanel.add(buttonPanel, BorderLayout.SOUTH);

        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(mainPanel);

        // 启动定时刷新
        startRefreshTimer();

        // 如果是管理员，加载活跃会话
        if (userType.equals("admin")) {
            loadActiveSessions();
        } else {
            // 如果是用户，检查是否有活跃会话
            checkActiveSession();
        }
    }

    private void loadAdminList() {
        try (Connection conn = DatabaseUtil.getConnection()) {
            String sql = "SELECT admin_id, real_name, role FROM administrators WHERE status = 'active'";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                ResultSet rs = pstmt.executeQuery();
                while (rs.next()) {
                    adminComboBox.addItem(new AdminInfo(
                        rs.getInt("admin_id"),
                        rs.getString("real_name"),
                        rs.getString("role")
                    ));
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "加载管理员列表失败：" + e.getMessage());
            e.printStackTrace();
        }
    }

    private void startNewChat() {
        if (sessionId != null) {
            JOptionPane.showMessageDialog(this, "您已经有一个活跃的会话，请先结束当前会话");
            return;
        }

        AdminInfo selectedAdmin = (AdminInfo) adminComboBox.getSelectedItem();
        if (selectedAdmin == null) {
            JOptionPane.showMessageDialog(this, "请选择咨询师");
            return;
        }

        try {
            sessionId = MessageUtil.createChatSession(userId, selectedAdmin.getId());
            adminComboBox.setEnabled(false);
            refreshChat();
            JOptionPane.showMessageDialog(this, "会话已开始");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "创建会话失败：" + e.getMessage());
            e.printStackTrace();
        }
    }

    private void checkActiveSession() {
        try {
            sessionId = MessageUtil.getActiveSessionId(userId);
            if (sessionId != null) {
                adminComboBox.setEnabled(false);
                refreshChat();
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "检查会话状态失败：" + e.getMessage());
            e.printStackTrace();
        }
    }

    private void loadActiveSessions() {
        try {
            List<MessageUtil.ChatSession> sessions = MessageUtil.getAdminActiveSessions(userRoleId);
            if (!sessions.isEmpty()) {
                // 显示会话选择对话框
                MessageUtil.ChatSession selectedSession = (MessageUtil.ChatSession) JOptionPane.showInputDialog(
                    this,
                    "选择要继续的会话：",
                    "选择会话",
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    sessions.toArray(),
                    sessions.get(0)
                );

                if (selectedSession != null) {
                    sessionId = selectedSession.getSessionId();
                    userId = selectedSession.getUserId();
                    refreshChat();
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "加载活跃会话失败：" + e.getMessage());
            e.printStackTrace();
        }
    }

    private void startRefreshTimer() {
        refreshTimer = new Timer();
        refreshTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                if (sessionId != null) {
                    SwingUtilities.invokeLater(() -> refreshChat());
                }
            }
        }, 0, 3000); // 每3秒刷新一次
    }

    private void refreshChat() {
        if (sessionId == null) return;

        chatPanel.removeAll();
        try {
            List<MessageUtil.ChatMessage> messages = MessageUtil.getChatMessages(sessionId);
            for (MessageUtil.ChatMessage message : messages) {
                JPanel messagePanel = createMessagePanel(message);
                chatPanel.add(messagePanel);
                chatPanel.add(Box.createVerticalStrut(10));
            }
            chatPanel.revalidate();
            chatPanel.repaint();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private JPanel createMessagePanel(MessageUtil.ChatMessage message) {
        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.LIGHT_GRAY),
            BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));

        // 设置消息气泡的背景色
        boolean isOwnMessage = message.getSenderType().equals(userType);
        panel.setBackground(isOwnMessage ? new Color(220, 248, 198) : Color.WHITE);

        // 创建消息头部（发送者信息和时间）
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(panel.getBackground());
        
        JLabel senderLabel = new JLabel(message.getSenderName() + 
            " (" + (message.getSenderType().equals("admin") ? "咨询师" : "用户") + ")");
        JLabel timeLabel = new JLabel(dateFormat.format(message.getCreatedAt()));
        
        if (isOwnMessage) {
            headerPanel.add(senderLabel, BorderLayout.EAST);
            headerPanel.add(timeLabel, BorderLayout.WEST);
        } else {
            headerPanel.add(senderLabel, BorderLayout.WEST);
            headerPanel.add(timeLabel, BorderLayout.EAST);
        }

        // 创建消息内容
        JTextArea contentArea = new JTextArea(message.getContent());
        contentArea.setEditable(false);
        contentArea.setLineWrap(true);
        contentArea.setWrapStyleWord(true);
        contentArea.setBackground(panel.getBackground());

        panel.add(headerPanel, BorderLayout.NORTH);
        panel.add(contentArea, BorderLayout.CENTER);

        return panel;
    }

    private void sendMessage() {
        if (sessionId == null) {
            JOptionPane.showMessageDialog(this, "请先开始会话");
            return;
        }

        String content = messageArea.getText().trim();
        if (content.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请输入消息内容");
            return;
        }

        try {
            MessageUtil.sendChatMessage(sessionId, userType, userRoleId, content);
            messageArea.setText("");
            refreshChat();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "发送失败：" + e.getMessage());
            e.printStackTrace();
        }
    }

    private void closeCurrentSession() {
        if (sessionId == null) {
            JOptionPane.showMessageDialog(this, "没有活跃的会话");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
            "确定要结束当前会话吗？",
            "确认结束会话",
            JOptionPane.YES_NO_OPTION);
            
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                MessageUtil.closeChatSession(sessionId);
                sessionId = null;
                if (userType.equals("user")) {
                    adminComboBox.setEnabled(true);
                }
                chatPanel.removeAll();
                chatPanel.revalidate();
                chatPanel.repaint();
                JOptionPane.showMessageDialog(this, "会话已结束");
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "结束会话失败：" + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    @Override
    public void dispose() {
        if (refreshTimer != null) {
            refreshTimer.cancel();
        }
        super.dispose();
    }

    private static class AdminInfo {
        private int id;
        private String name;
        private String role;

        public AdminInfo(int id, String name, String role) {
            this.id = id;
            this.name = name;
            this.role = role;
        }

        public int getId() { return id; }

        @Override
        public String toString() {
            return name + " (" + role + ")";
        }
    }
} 