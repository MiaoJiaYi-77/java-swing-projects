package expense;

import log.Database;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.math.BigDecimal;
import java.sql.*;

public class EditExpense extends JFrame {
    private int expenseId;
    private JTextField amountField;
    private JTextField accountField;
    private JTextField categoryField;
    private JTextField dateField;
    private JTextArea noteArea;
    private Expense parent;

    public EditExpense(Expense parent, int expenseId) {
        this.parent = parent;
        this.expenseId = expenseId;
        setTitle("修改支出");
        setSize(400, 300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);

        gbc.gridx = 0;
        gbc.gridy = 0;
        add(new JLabel("金额:"), gbc);

        amountField = new JTextField();
        gbc.gridx = 1;
        add(amountField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        add(new JLabel("账户:"), gbc);

        accountField = new JTextField();
        gbc.gridx = 1;
        add(accountField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        add(new JLabel("类别:"), gbc);

        categoryField = new JTextField();
        gbc.gridx = 1;
        add(categoryField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        add(new JLabel("日期 (YYYY-MM-DD):"), gbc);

        dateField = new JTextField();
        gbc.gridx = 1;
        add(dateField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 4;
        add(new JLabel("备注:"), gbc);

        noteArea = new JTextArea();
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        add(new JScrollPane(noteArea), gbc);

        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.weightx = 0;
        gbc.weighty = 0;
        gbc.fill = GridBagConstraints.NONE;

        JButton saveButton = new JButton("保存");
        saveButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                updateExpense();
            }
        });
        gbc.gridx = 0;
        gbc.gridy = 6;
        add(saveButton, gbc);

        JButton cancelButton = new JButton("取消");
        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
        gbc.gridx = 1;
        add(cancelButton, gbc);

        loadExpenseDetails();
    }

    private void loadExpenseDetails() {
        try (Connection conn = Database.getConnection()) {
            String sql = "SELECT * FROM expense WHERE id = ?";
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, expenseId);
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        amountField.setText(rs.getBigDecimal("amount").toString());
                        accountField.setText(Integer.toString(rs.getInt("account_id")));
                        categoryField.setText(rs.getString("category"));
                        dateField.setText(rs.getDate("expense_date").toString());
                        noteArea.setText(rs.getString("note"));
                    } else {
                        JOptionPane.showMessageDialog(this, "ID不存在，无法加载支出记录！");
                        dispose();
                    }
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载支出记录失败: " + ex.getMessage());
        }
    }

    private void updateExpense() {
        String amount = amountField.getText();
        String account = accountField.getText();
        String category = categoryField.getText();
        String date = dateField.getText();
        String note = noteArea.getText();

        try (Connection conn = Database.getConnection()) {
            // 先检查ID是否存在
            String checkSql = "SELECT COUNT(*) FROM expense WHERE id = ?";
            try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
                checkStmt.setInt(1, expenseId);
                try (ResultSet rs = checkStmt.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        String updateSql = "UPDATE expense SET amount = ?, account_id = ?, category = ?, expense_date = ?, note = ? WHERE id = ?";
                        try (PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
                            updateStmt.setBigDecimal(1, new BigDecimal(amount));
                            updateStmt.setInt(2, Integer.parseInt(account));
                            updateStmt.setString(3, category);
                            updateStmt.setDate(4, Date.valueOf(date));
                            updateStmt.setString(5, note);
                            updateStmt.setInt(6, expenseId);
                            updateStmt.executeUpdate();
                            JOptionPane.showMessageDialog(this, "支出记录更新成功！");
                            dispose();
                            parent.refreshTable(); // 刷新支出表格数据
                        }
                    } else {
                        JOptionPane.showMessageDialog(this, "ID不存在，无法更新支出记录！");
                    }
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "更新支出记录失败: " + ex.getMessage());
        }
    }
}
