package com.financialManagement;

import com.center.DatabaseConnection;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;

public class UpdateFinance extends JFrame {
    private JTextField accountIdField;
    private JTextField amountField;
    private JComboBox<String> typeComboBox;
    private JTextField dateField;
    private JTextField remarksField;
    private int id;
    private String type;
    private FinancialMainJFrame parent;

    public UpdateFinance() {
        setTitle("编辑账目记录");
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

        JButton saveButton = new JButton("保存");
        saveButton.setBounds(100, 180, 80, 25);
        saveButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                saveLedger();
            }
        });
        add(saveButton);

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

    // 设置账目记录的属性
    public void setRecordProperties(int id, String type) {
        this.id = id;
        this.type = type;
        loadLedger(); //加载账目信息
        typeComboBox.setSelectedItem(type); //设置类型下拉框
        typeComboBox.setEnabled(false); //禁用类型下拉框
    }

    private void loadLedger() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql;
            if ("收入".equals(type)) {
                sql = "SELECT account_id, amount, income_date AS date, note FROM income WHERE id = ?";
            } else {
                sql = "SELECT account_id, amount, expense_date AS date, note FROM expense WHERE id = ?";
            }
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                accountIdField.setText(String.valueOf(rs.getInt("account_id")));
                amountField.setText(String.valueOf(rs.getDouble("amount")));
                Date ledgerDate = rs.getDate("date");
                if (ledgerDate != null) {
                    dateField.setText(ledgerDate.toString());
                }
                remarksField.setText(rs.getString("note"));
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    private void saveLedger() {
        int accountId = Integer.parseInt(accountIdField.getText());
        double amount = Double.parseDouble(amountField.getText());
        String date = dateField.getText();
        String remarks = remarksField.getText();

        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql;
            if ("收入".equals(type)) {
                sql = "UPDATE income SET account_id = ?, amount = ?, income_date = ?, note = ? WHERE id = ?";
            } else {
                sql = "UPDATE expense SET account_id = ?, amount = ?, expense_date = ?, note = ? WHERE id = ?";
            }
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, accountId);
            stmt.setDouble(2, amount);
            try {
                Date ledgerDate = Date.valueOf(date);
                stmt.setDate(3, ledgerDate);
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, "日期格式错误，请输入正确的日期格式（yyyy-MM-dd）");
                return;
            }
            stmt.setString(4, remarks);
            stmt.setInt(5, id);
            stmt.executeUpdate();
            JOptionPane.showMessageDialog(this, "记录更新成功");
            dispose();
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "更新失败: " + ex.getMessage());
        }
    }
}
