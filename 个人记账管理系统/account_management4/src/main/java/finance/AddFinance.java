package finance;

import main.DatabaseConnection;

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
    private FinanceJPanel parent;

    public AddFinance(FinanceJPanel parent) {
        this.parent = parent;

        setTitle("添加账目记录");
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
        add(typeComboBox);

        add(new JLabel("日期:"));
        dateField = new JTextField();
        add(dateField);

        add(new JLabel("科目:"));
        remarksField = new JTextField();
        add(remarksField);

        JButton addButton = new JButton("添加");
        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                addLedger();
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
            parent.queryLedger();
            JOptionPane.showMessageDialog(this, "记录添加成功");
            dispose();
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "添加失败: " + ex.getMessage());
        }
    }
}
