package bill;

import main.DatabaseConnection;

import javax.swing.*;
import java.awt.*;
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
    private ExpenseJPanel parent;

    public AddExpense(ExpenseJPanel parent) {
        this.parent = parent;
        setTitle("添加支出");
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

        JButton addButton = new JButton("添加");
        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                addExpense();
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

    private void addExpense() {
        String amount = amountField.getText();
        String account = accountField.getText();
        String category = categoryField.getText();
        String date = dateField.getText();
        String note = noteArea.getText();

        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "INSERT INTO expense (amount, account_id, category, expense_date, note) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setBigDecimal(1, new BigDecimal(amount));
            stmt.setInt(2, Integer.parseInt(account));
            stmt.setString(3, category);
            stmt.setDate(4, Date.valueOf(date));
            stmt.setString(5, note);
            stmt.executeUpdate();
            JOptionPane.showMessageDialog(this, "支出记录添加成功！");
            dispose();
            parent.refreshTable(); // 刷新表格数据
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "添加支出记录失败: " + ex.getMessage());
        }
    }
}
