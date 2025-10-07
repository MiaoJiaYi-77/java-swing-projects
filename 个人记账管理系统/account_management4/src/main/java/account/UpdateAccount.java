package account;

import main.DatabaseConnection;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UpdateAccount extends JFrame {
    private int accountId;
    private JTextField nameField;
    private JComboBox<String> typeBox;
    private JTextField balanceField;
    private AccountJPanel parent;

    public UpdateAccount(AccountJPanel parent, int accountId) {
        this.parent = parent;
        this.accountId = accountId;

        setTitle("修改账户");
        setSize(400, 300);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(4, 2));

        add(new JLabel("账户名称:"));
        nameField = new JTextField();
        add(nameField);

        add(new JLabel("账户类型:"));
        String[] types = {"现金", "储蓄卡", "信用卡", "虚拟账户", "投资账户"};
        typeBox = new JComboBox<>(types);
        add(typeBox);

        add(new JLabel("余额:"));
        balanceField = new JTextField();
        add(balanceField);

        loadAccountDetails();

        JButton saveButton = new JButton("保存");
        saveButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                updateAccount();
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
    }

    private void loadAccountDetails() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT * FROM account WHERE id = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, accountId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                nameField.setText(rs.getString("name"));
                typeBox.setSelectedItem(rs.getString("type"));
                balanceField.setText(rs.getBigDecimal("balance").toString());
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    private void updateAccount() {
        String name = nameField.getText();
        String type = (String) typeBox.getSelectedItem();
        String balance = balanceField.getText();

        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "UPDATE account SET name = ?, type = ?, balance = ? WHERE id = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, name);
            stmt.setString(2, type);
            stmt.setBigDecimal(3, new BigDecimal(balance));
            stmt.setInt(4, accountId);
            stmt.executeUpdate();
            JOptionPane.showMessageDialog(this, "账户修改成功！");
            parent.queryLedger(); // 调用父窗口的方法刷新数据
            dispose();
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "修改账户失败: " + ex.getMessage());
        }
    }
}
