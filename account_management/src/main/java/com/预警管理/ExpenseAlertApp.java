package com.预警管理;

import com.example.Database;
import com.example.MainFrame;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ExpenseAlertApp extends JFrame {
    private JTextField weeklyThresholdField;
    private JTextField monthlyThresholdField;
    private JTextArea alertArea;

    public ExpenseAlertApp() {
        setTitle("预警管理");
        setSize(500, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel inputPanel = new JPanel();
        inputPanel.setLayout(new GridLayout(3, 2, 10, 10));

        JLabel weeklyLabel = new JLabel("本周支出阈值:");
        weeklyThresholdField = new JTextField();
        inputPanel.add(weeklyLabel);
        inputPanel.add(weeklyThresholdField);

        JLabel monthlyLabel = new JLabel("本月支出阈值:");
        monthlyThresholdField = new JTextField();
        inputPanel.add(monthlyLabel);
        inputPanel.add(monthlyThresholdField);

        JButton checkButton = new JButton("检查支出");
        inputPanel.add(checkButton);

        JButton returnButton=new JButton("返回主页面");
        inputPanel.add(returnButton);

        alertArea = new JTextArea();
        alertArea.setEditable(false);
        alertArea.setForeground(Color.RED);
        alertArea.setFont(new Font("Serif", Font.BOLD, 14));

        JScrollPane scrollPane = new JScrollPane(alertArea);
        add(inputPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        checkButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                checkExpensesAndUpdateAlerts();
            }
        });
        returnButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new MainFrame().setVisible(true);
            }
        });
    }

    private void checkExpensesAndUpdateAlerts() {
        try {
            double weeklyThreshold = Double.parseDouble(weeklyThresholdField.getText());
            double monthlyThreshold = Double.parseDouble(monthlyThresholdField.getText());

            double weeklyExpense = getWeeklyExpense();
            double monthlyExpense = getMonthlyExpense();

            System.out.println("Weekly Threshold: " + weeklyThreshold);
            System.out.println("Monthly Threshold: " + monthlyThreshold);
            System.out.println("Weekly Expense: " + weeklyExpense);
            System.out.println("Monthly Expense: " + monthlyExpense);

            StringBuilder alerts = new StringBuilder();
            if (weeklyExpense > weeklyThreshold) {
                alerts.append("警告：本周支出已超过 ")
                        .append(weeklyThreshold)
                        .append(" 元。当前支出： ")
                        .append(weeklyExpense)
                        .append(" 元。\n");
            }
            if (monthlyExpense > monthlyThreshold) {
                alerts.append("警告：本月支出已超过 ")
                        .append(monthlyThreshold)
                        .append(" 元。当前支出： ")
                        .append(monthlyExpense)
                        .append(" 元。\n");
            }

            if (alerts.length() == 0) {
                alerts.append("目前没有超支预警。");
            }

            alertArea.setText(alerts.toString());
        } catch (NumberFormatException ex) {
            alertArea.setText("请输入有效的数字作为阈值。");
            ex.printStackTrace();
        }
    }

    private double getWeeklyExpense() {
        String weeklySql = "SELECT SUM(amount) AS weekly_expense " +
                "FROM expense " +
                "WHERE YEARWEEK(expense_date, 1) = YEARWEEK(CURDATE(), 1)";
        return executeExpenseQuery(weeklySql, "weekly_expense");
    }

    private double getMonthlyExpense() {
        String monthlySql = "SELECT SUM(amount) AS monthly_expense " +
                "FROM expense " +
                "WHERE YEAR(expense_date) = YEAR(CURDATE()) " +
                "AND MONTH(expense_date) = MONTH(CURDATE())";
        return executeExpenseQuery(monthlySql, "monthly_expense");
    }

    private double executeExpenseQuery(String query, String columnName) {
        double expense = 0.0;
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) {
                expense = rs.getDouble(columnName);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return expense;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            ExpenseAlertApp app = new ExpenseAlertApp();
            app.setVisible(true);
        });
    }
}
