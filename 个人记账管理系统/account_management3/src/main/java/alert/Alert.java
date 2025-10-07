package alert;

import log.Database;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class Alert extends JPanel {
    private JTextField weeklyThresholdField;
    private JTextField monthlyThresholdField;
    private JTextArea alertArea;

    public Alert() {
        setLayout(new BorderLayout(10, 10));

        // 输入面板
        JPanel inputPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        inputPanel.setBorder(BorderFactory.createTitledBorder("输入最大值"));

        JLabel weeklyLabel = new JLabel("本周支出最大值:");
        weeklyThresholdField = new JTextField();
        inputPanel.add(weeklyLabel);
        inputPanel.add(weeklyThresholdField);

        JLabel monthlyLabel = new JLabel("本月支出最大值:");
        monthlyThresholdField = new JTextField();
        inputPanel.add(monthlyLabel);
        inputPanel.add(monthlyThresholdField);

        JButton checkButton = new JButton("检查");
        inputPanel.add(new JLabel());
        inputPanel.add(checkButton);

        // 警报区域
        alertArea = new JTextArea();
        alertArea.setEditable(false);
        alertArea.setForeground(Color.RED);
        alertArea.setFont(new Font("Serif", Font.BOLD, 14));
        alertArea.setBorder(BorderFactory.createTitledBorder("支出警报"));
        JScrollPane scrollPane = new JScrollPane(alertArea);

        // 添加组件
        add(inputPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        // 按钮事件
        checkButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                checkExpensesAndUpdateAlerts();
            }
        });

        // 初始化数据
        checkExpensesAndUpdateAlerts();
    }

    private void checkExpensesAndUpdateAlerts() {
        try {
            double weeklyThreshold = parseThreshold(weeklyThresholdField.getText());
            double monthlyThreshold = parseThreshold(monthlyThresholdField.getText());

            double weeklyExpense = getWeeklyExpense();
            double monthlyExpense = getMonthlyExpense();


            StringBuilder alerts = new StringBuilder();
            if (weeklyExpense > weeklyThreshold) {
                alerts.append("警告：本周支出已超过 ")
                        .append(weeklyThreshold)
                        .append(" 元。\n当前支出： ")
                        .append(weeklyExpense)
                        .append(" 元。\n");
            }
            if (monthlyExpense > monthlyThreshold) {
                alerts.append("警告：本月支出已超过 ")
                        .append(monthlyThreshold)
                        .append(" 元。\n当前支出： ")
                        .append(monthlyExpense)
                        .append(" 元。\n");
            }

            if (alerts.length() == 0) {
                alerts.append("暂无警报。");
            }

            alertArea.setText(alerts.toString());
        } catch (NumberFormatException ex) {
            alertArea.setText("请输入有效的数字作为最大值。");
            ex.printStackTrace();
        }
    }

    private double parseThreshold(String text) throws NumberFormatException {
        text = text.trim();
        if (text.isEmpty()) {
            return Double.MAX_VALUE;
        }
        return Double.parseDouble(text);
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

}
