package finance;

import log.Database;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class Edit extends JFrame {
    private JTextField accountIdField;
    private JTextField amountField;
    private JComboBox<String> typeComboBox;
    private JTextField dateField;
    private JTextField remarksField;
    private int ledgerId;
    private String originalType;
    private Finance parent;

    public Edit(Finance parent, int ledgerId, String type) {
        this.parent = parent;
        this.ledgerId = ledgerId;
        this.originalType = type;

        setTitle("修改账目记录");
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
        add(typeComboBox);

        add(new JLabel("日期:"));
        dateField = new JTextField();
        add(dateField);

        add(new JLabel("备注:"));
        remarksField = new JTextField();
        add(remarksField);

        JButton updateButton = new JButton("修改");
        updateButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                updateLedger();
            }
        });
        add(updateButton);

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
        String table = "收入".equals(originalType) ? "income" : "expense";
        try (Connection conn = Database.getConnection()) {
            String sql = "SELECT account_id, amount, " + (table.equals("income") ? "income_date" : "expense_date") + " AS date, note " +
                    "FROM " + table + " WHERE id = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, ledgerId);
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

    private void updateLedger() {
        int accountId = Integer.parseInt(accountIdField.getText());
        double amount = Double.parseDouble(amountField.getText());
        String type = (String) typeComboBox.getSelectedItem();
        String date = dateField.getText();
        String remarks = remarksField.getText();

        try (Connection conn = Database.getConnection()) {
            String deleteSql = null;
            String insertSql = null;

            if (!originalType.equals(type)) {
                if ("收入".equals(originalType)) {
                    deleteSql = "DELETE FROM income WHERE id = ?";
                } else {
                    deleteSql = "DELETE FROM expense WHERE id = ?";
                }
                try (PreparedStatement deleteStmt = conn.prepareStatement(deleteSql)) {
                    deleteStmt.setInt(1, ledgerId);
                    deleteStmt.executeUpdate();
                }

                if ("收入".equals(type)) {
                    insertSql = "INSERT INTO income (account_id, amount, source, income_date, note) VALUES (?, ?, '未知', ?, ?)";
                } else {
                    insertSql = "INSERT INTO expense (account_id, amount, category, expense_date, note) VALUES (?, ?, '未知', ?, ?)";
                }
                try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                    insertStmt.setInt(1, accountId);
                    insertStmt.setDouble(2, amount);
                    insertStmt.setDate(3, Date.valueOf(date));
                    insertStmt.setString(4, remarks);
                    insertStmt.executeUpdate();
                }
            } else {
                String updateSql;
                if ("收入".equals(type)) {
                    updateSql = "UPDATE income SET account_id = ?, amount = ?, income_date = ?, note = ? WHERE id = ?";
                } else {
                    updateSql = "UPDATE expense SET account_id = ?, amount = ?, expense_date = ?, note = ? WHERE id = ?";
                }
                try (PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
                    updateStmt.setInt(1, accountId);
                    updateStmt.setDouble(2, amount);
                    updateStmt.setDate(3, Date.valueOf(date));
                    updateStmt.setString(4, remarks);
                    updateStmt.setInt(5, ledgerId);
                    updateStmt.executeUpdate();
                }
            }
            parent.queryLedger();
            JOptionPane.showMessageDialog(this, "记录修改成功");
            dispose();
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "修改失败: " + ex.getMessage());
        }
    }
}
