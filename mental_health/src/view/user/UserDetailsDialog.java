package view.user;

import util.DatabaseUtil;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.Vector;

public class UserDetailsDialog extends JDialog {
    private int userId;
    private JTabbedPane tabbedPane;
    private JTable evaluationTable;
    private JTable messageTable;

    public UserDetailsDialog(UserManagementFrame parent, int userId) {
        super(parent, "用户详情", true);
        this.userId = userId;
        
        setSize(800, 600);
        setLocationRelativeTo(parent);
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        // 创建主面板
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 创建用户基本信息面板
        JPanel userInfoPanel = createUserInfoPanel();
        mainPanel.add(userInfoPanel, BorderLayout.NORTH);

        // 创建选项卡面板
        tabbedPane = new JTabbedPane();
        
        // 添加测评记录选项卡
        JPanel evaluationPanel = createEvaluationPanel();
        tabbedPane.addTab("测评记录", evaluationPanel);
        
        // 添加留言记录选项卡
        JPanel messagePanel = createMessagePanel();
        tabbedPane.addTab("留言记录", messagePanel);

        mainPanel.add(tabbedPane, BorderLayout.CENTER);

        // 创建底部按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton closeButton = new JButton("关闭");
        closeButton.addActionListener(e -> dispose());
        buttonPanel.add(closeButton);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);
        loadUserData();
    }

    private JPanel createUserInfoPanel() {
        JPanel panel = new JPanel(new GridLayout(3, 4, 10, 5));
        panel.setBorder(BorderFactory.createTitledBorder("基本信息"));

        panel.add(new JLabel("用户名："));
        panel.add(new JLabel());
        panel.add(new JLabel("真实姓名："));
        panel.add(new JLabel());
        panel.add(new JLabel("身份证号："));
        panel.add(new JLabel());
        panel.add(new JLabel("年龄："));
        panel.add(new JLabel());
        panel.add(new JLabel("性别："));
        panel.add(new JLabel());
        panel.add(new JLabel("状态："));
        panel.add(new JLabel());

        return panel;
    }

    private JPanel createEvaluationPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));

        // 创建表格列
        Vector<String> columnNames = new Vector<>();
        columnNames.add("问卷标题");
        columnNames.add("得分");
        columnNames.add("评估结果");
        columnNames.add("完成时间");

        evaluationTable = new JTable(new DefaultTableModel(columnNames, 0));
        evaluationTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        evaluationTable.setRowHeight(30);
        evaluationTable.getTableHeader().setReorderingAllowed(false);

        panel.add(new JScrollPane(evaluationTable), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createMessagePanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));

        // 创建表格列
        Vector<String> columnNames = new Vector<>();
        columnNames.add("消息内容");
        columnNames.add("发送时间");
        columnNames.add("接收者");
        columnNames.add("状态");

        messageTable = new JTable(new DefaultTableModel(columnNames, 0));
        messageTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        messageTable.setRowHeight(30);
        messageTable.getTableHeader().setReorderingAllowed(false);

        panel.add(new JScrollPane(messageTable), BorderLayout.CENTER);
        return panel;
    }

    private void loadUserData() {
        try (Connection conn = DatabaseUtil.getConnection()) {
            // 加载用户基本信息
            String userSql = "SELECT * FROM users WHERE user_id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(userSql)) {
                pstmt.setInt(1, userId);
                ResultSet rs = pstmt.executeQuery();
                
                if (rs.next()) {
                    JPanel infoPanel = (JPanel) ((JPanel) getContentPane().getComponent(0)).getComponent(0);
                    ((JLabel) infoPanel.getComponent(1)).setText(rs.getString("username"));
                    ((JLabel) infoPanel.getComponent(3)).setText(rs.getString("real_name"));
                    ((JLabel) infoPanel.getComponent(5)).setText(rs.getString("id_card"));
                    ((JLabel) infoPanel.getComponent(7)).setText(String.valueOf(rs.getInt("age")));
                    ((JLabel) infoPanel.getComponent(9)).setText(rs.getString("gender"));
                    ((JLabel) infoPanel.getComponent(11)).setText(rs.getString("status"));
                }
            }

            // 加载测评记录
            String evaluationSql = 
                "SELECT q.title, e.total_score, e.evaluation_result, e.completed_at " +
                "FROM evaluations e " +
                "JOIN questionnaires q ON e.questionnaire_id = q.questionnaire_id " +
                "WHERE e.user_id = ? " +
                "ORDER BY e.completed_at DESC";
            
            try (PreparedStatement pstmt = conn.prepareStatement(evaluationSql)) {
                pstmt.setInt(1, userId);
                ResultSet rs = pstmt.executeQuery();
                
                DefaultTableModel model = (DefaultTableModel) evaluationTable.getModel();
                model.setRowCount(0);

                while (rs.next()) {
                    Vector<String> row = new Vector<>();
                    row.add(rs.getString("title"));
                    row.add(String.valueOf(rs.getInt("total_score")));
                    row.add(rs.getString("evaluation_result"));
                    Timestamp completedAt = rs.getTimestamp("completed_at");
                    row.add(completedAt != null ? completedAt.toString() : "未完成");
                    model.addRow(row);
                }
            }

            // 加载留言记录
            String messageSql = 
                "SELECT m.*, " +
                "CASE WHEN m.receiver_type = 'admin' THEN a.real_name ELSE u.real_name END as receiver_name " +
                "FROM messages m " +
                "LEFT JOIN administrators a ON m.receiver_type = 'admin' AND m.receiver_id = a.admin_id " +
                "LEFT JOIN users u ON m.receiver_type = 'user' AND m.receiver_id = u.user_id " +
                "WHERE m.sender_type = 'user' AND m.sender_id = ? " +
                "ORDER BY m.created_at DESC";
            
            try (PreparedStatement pstmt = conn.prepareStatement(messageSql)) {
                pstmt.setInt(1, userId);
                ResultSet rs = pstmt.executeQuery();
                
                DefaultTableModel model = (DefaultTableModel) messageTable.getModel();
                model.setRowCount(0);

                while (rs.next()) {
                    Vector<String> row = new Vector<>();
                    row.add(rs.getString("message_content"));
                    Timestamp createdAt = rs.getTimestamp("created_at");
                    row.add(createdAt != null ? createdAt.toString() : "未知时间");
                    row.add(rs.getString("receiver_name") + 
                           " (" + (rs.getString("receiver_type").equals("admin") ? "管理员" : "用户") + ")");
                    row.add(rs.getBoolean("is_read") ? "已读" : "未读");
                    model.addRow(row);
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "加载用户数据失败：" + e.getMessage());
            e.printStackTrace();
        }
    }
} 