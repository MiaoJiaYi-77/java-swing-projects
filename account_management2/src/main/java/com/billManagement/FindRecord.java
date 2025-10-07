package com.billManagement;

import com.center.DatabaseConnection;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class FindRecord extends JFrame {
    private JTextArea recordsArea;
    private JButton searchButton;

    public FindRecord() {
        setTitle("查看记录");
        setSize(600, 400);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        recordsArea = new JTextArea();
        add(new JScrollPane(recordsArea), BorderLayout.CENTER);


        searchButton = new JButton("查找");
        searchButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadRecords(); // 调用loadRecords()方法
            }
        });
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(searchButton);
        add(buttonPanel, BorderLayout.SOUTH);

        // 初始加载记录
        loadRecords();
    }

    private void loadRecords() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT '支出' AS 类型, amount AS 金额, account_id AS 账户, type AS 类别, expense_date AS 日期, note AS 备注 FROM expense " +
                    "UNION ALL " +
                    "SELECT '收入', amount, account_id, source, income_date, note FROM income");
            StringBuilder sb = new StringBuilder();
            while (rs.next()) {
                sb.append(String.format("类型: %s, 金额: %s, 账户: %d, 类别/来源: %s, 日期: %s, 备注: %s\n",
                        rs.getString("类型"), rs.getString("金额"), rs.getInt("账户"), rs.getString("类别"), rs.getDate("日期"), rs.getString("备注")));
            }
            recordsArea.setText(sb.toString());
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载记录失败: " + ex.getMessage());
        }
    }
}
