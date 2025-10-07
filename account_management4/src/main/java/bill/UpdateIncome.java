package bill;


import main.DatabaseConnection;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.math.BigDecimal;
import java.sql.*;

public class UpdateIncome extends JFrame {
    private int incomeId;
    private JTextField amountField;
    private JTextField accountField;
    private JTextField sourceField;
    private JTextField dateField;
    private JTextArea noteArea;
    private IncomeJPanel parent;

    public UpdateIncome(IncomeJPanel parent, int incomeId) {
        this.parent = parent;
        this.incomeId = incomeId;
        setTitle("修改收入");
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

        add(new JLabel("科目:"));
        noteArea = new JTextArea();
        add(noteArea);

        JButton saveButton = new JButton("保存");
        saveButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                updateIncome();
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

        loadIncomeDetails();
    }

    private void loadIncomeDetails() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT * FROM income WHERE id = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, incomeId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                amountField.setText(rs.getBigDecimal("amount").toString());
                accountField.setText(Integer.toString(rs.getInt("account_id")));
                sourceField.setText(rs.getString("source"));
                dateField.setText(rs.getDate("income_date").toString());
                noteArea.setText(rs.getString("note"));
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载收入记录失败: " + ex.getMessage());
        }
    }

    private void updateIncome() {
        String amount = amountField.getText();
        String account = accountField.getText();
        String source = sourceField.getText();
        String date = dateField.getText();
        String note = noteArea.getText();

        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "UPDATE income SET amount = ?, account_id = ?, source = ?, income_date = ?, note = ? WHERE id = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setBigDecimal(1, new BigDecimal(amount));
            stmt.setInt(2, Integer.parseInt(account));
            stmt.setString(3, source);
            stmt.setDate(4, Date.valueOf(date));
            stmt.setString(5, note);
            stmt.setInt(6, incomeId);
            stmt.executeUpdate();
            JOptionPane.showMessageDialog(this, "收入记录更新成功！");
            dispose();
            parent.refreshTable(); // 刷新收入表格数据
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "更新收入记录失败: " + ex.getMessage());
        }
    }
}
