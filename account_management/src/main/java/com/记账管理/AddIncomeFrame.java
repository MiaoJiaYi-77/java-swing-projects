package com.记账管理;

import com.example.Database;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class AddIncomeFrame extends JFrame {
    private JTextField amountField;
    private JTextField accountField;
    private JTextField sourceField;
    private JTextField dateField;
    private JTextArea noteArea;

    public AddIncomeFrame() {
        setTitle("添加收入");
        setSize(400, 300);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(6, 2));

        add(new JLabel("金额:"));
        amountField = new JTextField();
        add(amountField);

        add(new JLabel("账户:"));
        accountField = new JTextField();
        add(accountField);

        add(new JLabel("来源:"));
        sourceField = new JTextField();
        add(sourceField);

        add(new JLabel("日期 (YYYY-MM-DD):"));
        dateField = new JTextField();
        add(dateField);

        add(new JLabel("备注:"));
        noteArea = new JTextArea();
        add(noteArea);

        JButton addButton = new JButton("添加");
        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                addIncome();
            }
        });
        add(addButton);

        JButton cancelButton = new JButton("取消");
        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
        add(cancelButton);
    }

    private void addIncome() {
        String amount = amountField.getText();
        String account = accountField.getText();
        String source = sourceField.getText();
        String date = dateField.getText();
        String note = noteArea.getText();

        try (Connection conn = Database.getConnection()) {
            String sql = "INSERT INTO income (amount, account_id, source, income_date, note) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setBigDecimal(1, new BigDecimal(amount));
            stmt.setInt(2, Integer.parseInt(account));
            stmt.setString(3, source);
            stmt.setDate(4, Date.valueOf(date));
            stmt.setString(5, note);
            stmt.executeUpdate();
            JOptionPane.showMessageDialog(this, "收入记录添加成功！");
            dispose();
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "添加收入记录失败: " + ex.getMessage());
        }
    }
}

