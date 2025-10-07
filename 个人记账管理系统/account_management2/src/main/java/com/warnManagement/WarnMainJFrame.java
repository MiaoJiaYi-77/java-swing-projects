package com.warnManagement;

import com.center.DatabaseConnection;
import com.center.MainJFrame;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class WarnMainJFrame extends JFrame {
    private JTextField weeklyField;
    private JTextField monthlyField;
    private JTextArea alertArea;

    public WarnMainJFrame() {
        setTitle("预警管理");
        setSize(500, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(null); // 使用绝对布局

        JPanel inputPanel = new JPanel();
        inputPanel.setLayout(null);
        inputPanel.setBounds(10, 10, 460, 100);

        JLabel weeklyLabel = new JLabel("本周支出最大值:");
        weeklyLabel.setBounds(10, 10, 100, 30);
        weeklyField = new JTextField();
        weeklyField.setBounds(120, 10, 100, 30);
        inputPanel.add(weeklyLabel);
        inputPanel.add(weeklyField);

        JLabel monthlyLabel = new JLabel("本月支出最大值:");
        monthlyLabel.setBounds(10, 50, 100, 30);
        monthlyField = new JTextField();
        monthlyField.setBounds(120, 50, 100, 30);
        inputPanel.add(monthlyLabel);
        inputPanel.add(monthlyField);

        JButton checkButton = new JButton("检查支出");
        checkButton.setBounds(250, 10, 100, 30);
        inputPanel.add(checkButton);

        JButton returnButton = new JButton("返回主页面");
        returnButton.setBounds(250, 50, 100, 30);
        inputPanel.add(returnButton);

        add(inputPanel);

        // 设置警报区域
        alertArea = new JTextArea();
        alertArea.setEditable(false);
        alertArea.setForeground(Color.RED);
        alertArea.setFont(new Font("宋体", Font.BOLD, 14));

        JScrollPane scrollPane = new JScrollPane(alertArea);
        scrollPane.setBounds(10, 120, 460, 230);
        add(scrollPane);

        checkButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    checkAlerts();
                } catch (Exception ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(WarnMainJFrame.this,
                            "发生错误：" + ex.getMessage(),
                            "错误",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        returnButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new MainJFrame().setVisible(true);
            }
        });
    }

    private void checkAlerts() {
        try {
            double weeklyThreshold = Double.parseDouble(weeklyField.getText());
            double monthlyThreshold = Double.parseDouble(monthlyField.getText());

            double weeklyExpense = getWeeklyExpense();
            double monthlyExpense = getMonthlyExpense();

            StringBuilder alerts = new StringBuilder();
            if (weeklyExpense > weeklyThreshold) {
                alerts.append("警告：本周支出已超过最大值")
                        .append(weeklyThreshold)
                        .append("元。当前支出:")
                        .append(weeklyExpense)
                        .append("元。\n");
            }
            if (monthlyExpense > monthlyThreshold) {
                alerts.append("警告:本月支出已超过最大值")
                        .append(monthlyThreshold)
                        .append("元。当前支出:")
                        .append(monthlyExpense)
                        .append("元\n");
            }

            if (alerts.length() == 0) {
                alerts.append("目前没有超支预警");
            }

            SwingUtilities.invokeLater(() -> alertArea.setText(alerts.toString()));

        } catch (NumberFormatException ex) {
            alertArea.setText("请输入有效的数字作为最大值。");
            ex.printStackTrace();
        }
    }

    private double getWeeklyExpense() {
        String weeklySql = "SELECT SUM(amount) AS weekly_expense " +
                "FROM expense " +
                "WHERE YEARWEEK(expense_date, 1) = YEARWEEK(CURDATE(), 1)";
        return expenseQuery(weeklySql, "weekly_expense");
    }

    private double getMonthlyExpense() {
        String monthlySql = "SELECT SUM(amount) AS monthly_expense " +
                "FROM expense " +
                "WHERE YEAR(expense_date) = YEAR(CURDATE()) " +
                "AND MONTH(expense_date) = MONTH(CURDATE())";
        return expenseQuery(monthlySql, "monthly_expense");
    }

    private double  expenseQuery(String query, String columnName) {
        double expense = 0.0;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) {
                expense = rs.getDouble(columnName);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "数据库查询失败：" + e.getMessage(),
                    "错误",
                    JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
        return expense;
    }

    public static void main(String[] args) {
        new WarnMainJFrame().setVisible(true);
    }
}
