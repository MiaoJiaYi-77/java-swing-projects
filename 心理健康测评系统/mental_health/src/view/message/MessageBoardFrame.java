package view.message;

import util.MessageUtil;
import util.DatabaseUtil;
import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import java.util.List;

public class MessageBoardFrame extends JFrame {
    private int userId;
    private JTextArea messageArea;
    private JPanel messagesPanel;
    private JComboBox<AdminInfo> adminComboBox;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    public MessageBoardFrame(int userId) {
        this.userId = userId;
        setTitle("留言板");
        setSize(800, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // 创建主面板
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 创建顶部面板
        JPanel topPanel = new JPanel(new BorderLayout(5, 5));
        JLabel titleLabel = new JLabel("留言板", SwingConstants.CENTER);
        titleLabel.setFont(new Font("宋体", Font.BOLD, 20));
        topPanel.add(titleLabel, BorderLayout.NORTH);

        // 创建管理员选择下拉框
        JPanel selectPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        selectPanel.add(new JLabel("选择接收者："));
        adminComboBox = new JComboBox<>();
        loadAdminList();
        selectPanel.add(adminComboBox);
        topPanel.add(selectPanel, BorderLayout.CENTER);

        mainPanel.add(topPanel, BorderLayout.NORTH);

        // 创建消息显示区域
        messagesPanel = new JPanel();
        messagesPanel.setLayout(new BoxLayout(messagesPanel, BoxLayout.Y_AXIS));
        JScrollPane messageScrollPane = new JScrollPane(messagesPanel);
        messageScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        mainPanel.add(messageScrollPane, BorderLayout.CENTER);

        // 创建底部发送面板
        JPanel bottomPanel = new JPanel(new BorderLayout(5, 5));
        messageArea = new JTextArea(3, 40);
        messageArea.setLineWrap(true);
        messageArea.setWrapStyleWord(true);
        JScrollPane textScrollPane = new JScrollPane(messageArea);
        bottomPanel.add(textScrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton sendButton = new JButton("发送");
        JButton refreshButton = new JButton("刷新");
        JButton closeButton = new JButton("关闭");

        sendButton.addActionListener(e -> sendMessage());
        refreshButton.addActionListener(e -> refreshMessages());
        closeButton.addActionListener(e -> dispose());

        buttonPanel.add(refreshButton);
        buttonPanel.add(sendButton);
        buttonPanel.add(closeButton);
        bottomPanel.add(buttonPanel, BorderLayout.SOUTH);

        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(mainPanel);
        refreshMessages();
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

    private void sendMessage() {
        String content = messageArea.getText().trim();
        if (content.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请输入消息内容");
            return;
        }

        AdminInfo selectedAdmin = (AdminInfo) adminComboBox.getSelectedItem();
        if (selectedAdmin == null) {
            JOptionPane.showMessageDialog(this, "请选择接收者");
            return;
        }

        try {
            MessageUtil.sendOfflineMessage("user", userId, "admin", selectedAdmin.getId(), content);
            messageArea.setText("");
            refreshMessages();
            JOptionPane.showMessageDialog(this, "发送成功");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "发送失败：" + e.getMessage());
            e.printStackTrace();
        }
    }

    private void refreshMessages() {
        messagesPanel.removeAll();
        try {
            List<MessageUtil.Message> messages = MessageUtil.getOfflineMessages("user", userId);
            for (MessageUtil.Message message : messages) {
                JPanel messagePanel = createMessagePanel(message);
                messagesPanel.add(messagePanel);
                messagesPanel.add(Box.createVerticalStrut(10));
            }
            messagesPanel.revalidate();
            messagesPanel.repaint();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "加载消息失败：" + e.getMessage());
            e.printStackTrace();
        }
    }

    private JPanel createMessagePanel(MessageUtil.Message message) {
        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.LIGHT_GRAY),
            BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));

        // 创建消息头部（发送者信息和时间）
        JPanel headerPanel = new JPanel(new BorderLayout());
        JLabel senderLabel = new JLabel(message.getSenderName() + 
            " (" + (message.getSenderType().equals("admin") ? "管理员" : "用户") + ")");
        JLabel timeLabel = new JLabel(dateFormat.format(message.getCreatedAt()));
        headerPanel.add(senderLabel, BorderLayout.WEST);
        headerPanel.add(timeLabel, BorderLayout.EAST);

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