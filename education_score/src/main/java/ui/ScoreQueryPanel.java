package main.java.ui;

import main.java.utils.DatabaseUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class ScoreQueryPanel extends JPanel {
    private final String username;
    private DefaultTableModel model;
    private JTable table;

    public ScoreQueryPanel(String username) {
        this.username = username;
        setLayout(new BorderLayout());
        
        String[] columns = {"学年", "基础分", "考察分", "加分", "扣分", "总分", "状态"};
        model = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int col) { return false; }
        };
        table = new JTable(model);
        table.setRowHeight(28);
        table.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        table.getTableHeader().setFont(new Font("微软雅黑", Font.BOLD, 15));

        // 创建定时器，每5秒刷新一次数据
        javax.swing.Timer timer = new javax.swing.Timer(5000, e -> loadScoreData());

        // 加载初始数据
        loadScoreData();

        // 启动定时器
        timer.start();

        // 当面板被移除时停止定时器
        addAncestorListener(new javax.swing.event.AncestorListener() {
            public void ancestorAdded(javax.swing.event.AncestorEvent event) {}
            public void ancestorRemoved(javax.swing.event.AncestorEvent event) {
                timer.stop();
            }
            public void ancestorMoved(javax.swing.event.AncestorEvent event) {}
        });

        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    private void loadScoreData() {
        model.setRowCount(0); // 清空现有数据
        try {
            int userId = getUserId(username);
            try (Connection conn = DatabaseUtil.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(
                     "SELECT academic_year, base_score, exam_score, bonus_score, deduction_score, total_score, status " +
                     "FROM score_records WHERE student_id = ? ORDER BY academic_year DESC")) {
                stmt.setInt(1, userId);
                ResultSet rs = stmt.executeQuery();
                while (rs.next()) {
                    String status = rs.getString("status");
                    Object[] row = {
                        rs.getString("academic_year"),
                        rs.getDouble("base_score"),
                        rs.getDouble("exam_score"),
                        rs.getDouble("bonus_score"),
                        rs.getDouble("deduction_score"),
                        rs.getDouble("total_score"),
                        status.equals("approved") ? "最终认定" : (status.equals("submitted") ? "已提交" : "草稿")
                    };
                    model.addRow(row);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "加载成绩记录失败：" + e.getMessage());
        }
    }

    private int getUserId(String username) throws SQLException {
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT user_id FROM users WHERE username = ?")) {
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("user_id");
            }
            throw new SQLException("User not found");
        }
    }
} 