package com.accountManagement;

import com.center.DatabaseConnection;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class AddAccount extends JFrame {
    private JTextField nameField;
    private JComboBox<String> typeBox;
    private JTextField balanceField;

    public AddAccount() {
        setTitle("添加账户");
        setSize(400, 300);
        setLocationRelativeTo(null);
        setLayout(null);  // 使用绝对布局

        JLabel nameLabel = new JLabel("账户名称:");
        nameLabel.setBounds(50, 30, 80, 25);  // 设置位置和大小
        add(nameLabel);

        nameField = new JTextField();
        nameField.setBounds(140, 30, 200, 25);
        add(nameField);

        JLabel typeLabel = new JLabel("账户类型:");
        typeLabel.setBounds(50, 70, 80, 25);
        add(typeLabel);

        String[] types = {"现金", "虚拟账户", "银行卡", "信用卡"};
        typeBox = new JComboBox<>(types);
        typeBox.setBounds(140, 70, 200, 25);
        add(typeBox);

        JLabel balanceLabel = new JLabel("余额:");
        balanceLabel.setBounds(50, 110, 80, 25);
        add(balanceLabel);

        balanceField = new JTextField();
        balanceField.setBounds(140, 110, 200, 25);
        add(balanceField);

        JButton addButton = new JButton("添加");
        addButton.setBounds(140, 150, 80, 25);
        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                addAccount();
            }
        });
        add(addButton);

        JButton cancelButton = new JButton("取消");
        cancelButton.setBounds(260, 150, 80, 25);
        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
        add(cancelButton);
    }

    private void addAccount() {
        String name = nameField.getText();
        String type = (String) typeBox.getSelectedItem();
        String balance = balanceField.getText();

        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "INSERT INTO account (name, type, balance) VALUES (?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, name);
            stmt.setString(2, type);
            stmt.setBigDecimal(3, new BigDecimal(balance));
            stmt.executeUpdate();
            JOptionPane.showMessageDialog(this, "账户添加成功！");
            dispose();
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "添加账户失败: " + ex.getMessage());
        }
    }

}
