package bill;

import main.DatabaseConnection;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.math.BigDecimal;
import java.sql.*;

public class UpdateExpense extends JFrame {
    private int expenseId;
    private JTextField amountField;
    private JTextField accountField;
    private JTextField categoryField;
    private JTextField dateField;
    private JTextArea noteArea;
    private ExpenseJPanel parent;

    public UpdateExpense(ExpenseJPanel parent, int expenseId) {
        this.parent = parent;
        this.expenseId = expenseId;
        setTitle("修改支出");
        setSize(400, 300);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(6, 2));

        add(new JLabel("金额:"));
        amountField = new JTextField();
        add(amountField);

        add(new JLabel("账户:"));
        accountField = new JTextField();
        add(accountField);

        add(new JLabel("类别:"));
        categoryField = new JTextField();
        add(categoryField);

        add(new JLabel("日期 (YYYY-MM-DD):"));
        dateField = new JTextField();
        add(dateField);

        add(new JLabel("科目:"));
        noteArea = new JTextArea();
        add(noteArea);

        JButton saveButton = new JButton("保存");
        saveButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                updateExpense();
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

        loadExpenseDetails();
    }

    private void loadExpenseDetails() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT * FROM expense WHERE id = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, expenseId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                amountField.setText(rs.getBigDecimal("amount").toString());
                accountField.setText(Integer.toString(rs.getInt("account_id")));
                categoryField.setText(rs.getString("category"));
                dateField.setText(rs.getDate("expense_date").toString());
                noteArea.setText(rs.getString("note"));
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

        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "UPDATE expense SET amount = ?, account_id = ?, category = ?, expense_date = ?, note = ? WHERE id = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setBigDecimal(1, new BigDecimal(amount));
            stmt.setInt(2, Integer.parseInt(account));
            stmt.setString(3, category);
            stmt.setDate(4, Date.valueOf(date));
            stmt.setString(5, note);
            stmt.setInt(6, expenseId);
            stmt.executeUpdate();
            JOptionPane.showMessageDialog(this, "支出记录更新成功！");
            dispose();
            parent.refreshTable(); // 刷新支出表格数据
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "更新支出记录失败: " + ex.getMessage());
        }
    }
}
