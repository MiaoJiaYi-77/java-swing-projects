package com.accountManagement;

import com.center.DatabaseConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class FindAccount extends JFrame {
    private JTable accountTable;

    public FindAccount() {
        setTitle("查找账户");
        setSize(600, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(null);  // 使用绝对布局

        JButton findButton = new JButton("查找");
        findButton.setBounds(250, 20, 100, 30);  // 设置位置和大小
        findButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // 查找数据库中的账户
                Connection connection = null;
                DefaultTableModel model = new DefaultTableModel();
                model.addColumn("ID");
                model.addColumn("账户名");
                model.addColumn("账户类型");
                model.addColumn("账户余额");

                try {
                    connection = DatabaseConnection.getConnection();
                    String sql = "SELECT id, name, type, balance FROM account";
                    PreparedStatement statement = connection.prepareStatement(sql);
                    ResultSet resultSet = statement.executeQuery();

                    while (resultSet.next()) {
                        int id = resultSet.getInt("id");
                        String accountName = resultSet.getString("name");
                        String type = resultSet.getString("type");
                        double balance = resultSet.getDouble("balance");

                        model.addRow(new Object[]{id, accountName, type, balance});
                    }

                    accountTable.setModel(model);

                } catch (SQLException ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(FindAccount.this, "查找账户失败：" + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        add(findButton);

        // 用于显示账户的表格
        accountTable = new JTable();
        JScrollPane scrollPane = new JScrollPane(accountTable);
        scrollPane.setBounds(20, 60, 550, 300);  // 设置位置和大小
        add(scrollPane);
    }

}
