package com.财志报表管理;

import com.example.Database;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;

public class EditLedgerFrame extends JFrame {
    private JTextField accountIdField;
    private JTextField amountField;
    private JComboBox<String> typeComboBox;
    private JTextField dateField;
    private JTextField remarksField;
    private int id;
    private String type;
    private LedgerFrame parent;

    public EditLedgerFrame(LedgerFrame parent, int id, String type) {
        this.parent = parent;
        this.id = id;
        this.type = type;

        setTitle("编辑账目记录");
        setSize(400, 300);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(6, 2));

        add(new JLabel("账户ID:"));
        accountIdField = new JTextField();
        add(accountIdField);

        add(new JLabel("金额:"));
        amountField = new JTextField();
        add(amountField);

        add(new JLabel("类型:"));
        typeComboBox = new JComboBox<>(new String[]{"收入", "支出"});
        typeComboBox.setSelectedItem(type);
        typeComboBox.setEnabled(false);
        add(typeComboBox);

        add(new JLabel("日期:"));
        dateField = new JTextField();
        add(dateField);

        add(new JLabel("备注:"));
        remarksField = new JTextField();
        add(remarksField);

        JButton saveButton = new JButton("保存");
        saveButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                saveLedger();
            }
        });
        add(saveButton);

        JButton cancelButton = new JButton("取消");
        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
        add(cancelButton);

        loadLedger();
    }

    private void loadLedger() {
        try (Connection conn = Database.getConnection()) {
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
                dateField.setText(rs.getDate("date").toString());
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

        try (Connection conn = Database.getConnection()) {
            String sql;
            if ("收入".equals(type)) {
                sql = "UPDATE income SET account_id = ?, amount = ?, income_date = ?, note = ? WHERE id = ?";
            } else {
                sql = "UPDATE expense SET account_id = ?, amount = ?, expense_date = ?, note = ? WHERE id = ?";
            }
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, accountId);
            stmt.setDouble(2, amount);
            stmt.setDate(3, Date.valueOf(date));
            stmt.setString(4, remarks);
            stmt.setInt(5, id);
            stmt.executeUpdate();
            parent.queryLedger();
            JOptionPane.showMessageDialog(this, "记录更新成功");
            dispose();
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "更新失败: " + ex.getMessage());
        }
    }
}
