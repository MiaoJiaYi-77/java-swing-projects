package com.billManagement;

import com.center.DatabaseConnection;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class AddExpense extends JFrame {
    private JTextField amountField;
    private JTextField accountField;
    private JTextField categoryField;
    private JTextField dateField;
    private JTextArea noteArea;

    public AddExpense() {
        setTitle("添加支出");
        setSize(400, 400);
        setLocationRelativeTo(null);
        setLayout(null);  // 使用绝对布局

        JLabel amountLabel = new JLabel("金额:");
        amountLabel.setBounds(50, 30, 100, 25);
        amountField = new JTextField();
        amountField.setBounds(150, 30, 200, 25);

        JLabel accountLabel = new JLabel("账户:");
        accountLabel.setBounds(50, 70, 100, 25);
        accountField = new JTextField();
        accountField.setBounds(150, 70, 200, 25);

        JLabel categoryLabel = new JLabel("类别:");
        categoryLabel.setBounds(50, 110, 100, 25);
        categoryField = new JTextField();
        categoryField.setBounds(150, 110, 200, 25);

        JLabel dateLabel = new JLabel("日期 (YYYY-MM-DD):");
        dateLabel.setBounds(50, 150, 150, 25);
        dateField = new JTextField();
        dateField.setBounds(200, 150, 150, 25);

        JLabel noteLabel = new JLabel("备注:");
        noteLabel.setBounds(50, 190, 100, 25);
        noteArea = new JTextArea();
        noteArea.setBounds(150, 190, 200, 75);

        JButton addButton = new JButton("添加");
        addButton.setBounds(100, 300, 80, 30);
        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                addExpense();
            }
        });

        JButton cancelButton = new JButton("取消");
        cancelButton.setBounds(200, 300, 80, 30);
        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });

        add(amountLabel);
        add(amountField);
        add(accountLabel);
        add(accountField);
        add(categoryLabel);
        add(categoryField);
        add(dateLabel);
        add(dateField);
        add(noteLabel);
        add(noteArea);
        add(addButton);
        add(cancelButton);
    }

    private void addExpense() {
        String amount = amountField.getText();
        String account = accountField.getText();
        String category = categoryField.getText();
        String date = dateField.getText();
        String note = noteArea.getText();

        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "INSERT INTO expense (amount, account_id, type, expense_date, note) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setBigDecimal(1, new BigDecimal(amount));
            stmt.setInt(2, Integer.parseInt(account));
            stmt.setString(3, category);
            stmt.setDate(4, Date.valueOf(date));
            stmt.setString(5, note);
            stmt.executeUpdate();
            JOptionPane.showMessageDialog(this, "支出记录添加成功！");
            dispose();
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "添加支出记录失败: " + ex.getMessage());
        }
    }


}
