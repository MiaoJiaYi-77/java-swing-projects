package com.financialManagement;

import com.center.DatabaseConnection;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class AddFinance extends JFrame {
    private JTextField accountIdField;
    private JTextField amountField;
    private JComboBox<String> typeComboBox;
    private JTextField dateField;
    private JTextField remarksField;
    private FinancialMainJFrame parent;

    public AddFinance(FinancialMainJFrame parent) {
        this.parent = parent;

        setTitle("添加账目记录");
        setSize(400, 300);
        setLocationRelativeTo(null);
        setLayout(null);

        JLabel labelAccountId = new JLabel("账户ID:");
        labelAccountId.setBounds(20, 20, 80, 25);
        add(labelAccountId);

        accountIdField = new JTextField();
        accountIdField.setBounds(100, 20, 260, 25);
        add(accountIdField);

        JLabel labelAmount = new JLabel("金额:");
        labelAmount.setBounds(20, 50, 80, 25);
        add(labelAmount);

        amountField = new JTextField();
        amountField.setBounds(100, 50, 260, 25);
        add(amountField);

        JLabel labelType = new JLabel("类型:");
        labelType.setBounds(20, 80, 80, 25);
        add(labelType);

        typeComboBox = new JComboBox<>(new String[]{"收入", "支出"});
        typeComboBox.setBounds(100, 80, 260, 25);
        add(typeComboBox);

        JLabel labelDate = new JLabel("日期:");
        labelDate.setBounds(20, 110, 80, 25);
        add(labelDate);

        dateField = new JTextField();
        dateField.setBounds(100, 110, 260, 25);
        add(dateField);

        JLabel labelRemarks = new JLabel("备注:");
        labelRemarks.setBounds(20, 140, 80, 25);
        add(labelRemarks);

        remarksField = new JTextField();
        remarksField.setBounds(100, 140, 260, 25);
        add(remarksField);

        JButton addButton = new JButton("添加");
        addButton.setBounds(100, 180, 80, 25);
        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                addLedger();
            }
        });
        add(addButton);

        JButton cancelButton = new JButton("取消");
        cancelButton.setBounds(200, 180, 80, 25);
        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
        add(cancelButton);

    }

    private void addLedger() {
        int accountId = Integer.parseInt(accountIdField.getText());
        double amount = Double.parseDouble(amountField.getText());
        String type = (String) typeComboBox.getSelectedItem();
        String date = dateField.getText();
        String remarks = remarksField.getText();

        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql;
            if ("收入".equals(type)) {
                sql = "INSERT INTO income (account_id, amount, source, income_date, note) VALUES (?, ?, '未知', ?, ?)";
            } else {
                sql = "INSERT INTO expense (account_id, amount, category, expense_date, note) VALUES (?, ?, '未知', ?, ?)";
            }
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, accountId);
            stmt.setDouble(2, amount);
            stmt.setDate(3, Date.valueOf(date));
            stmt.setString(4, remarks);
            stmt.executeUpdate();
            JOptionPane.showMessageDialog(this, "记录添加成功");
            dispose();
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "添加失败: " + ex.getMessage());
        }
    }
}
