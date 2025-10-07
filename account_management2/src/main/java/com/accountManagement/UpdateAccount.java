package com.accountManagement;

import com.center.DatabaseConnection;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class UpdateAccount extends JFrame {
    private JTextField idField, nameField, typeField, balanceField;

    public UpdateAccount() {
        setTitle("修改账户");
        setSize(400, 300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(null);  // 使用绝对布局

        JLabel idLabel = new JLabel("账户ID:");
        idLabel.setBounds(50, 30, 100, 25);
        idField = new JTextField(20);
        idField.setBounds(150, 30, 200, 25);

        JLabel nameLabel = new JLabel("账户名:");
        nameLabel.setBounds(50, 70, 100, 25);
        nameField = new JTextField(20);
        nameField.setBounds(150, 70, 200, 25);

        JLabel typeLabel = new JLabel("账户类型:");
        typeLabel.setBounds(50, 110, 100, 25);
        typeField = new JTextField(20);
        typeField.setBounds(150, 110, 200, 25);

        JLabel balanceLabel = new JLabel("账户余额:");
        balanceLabel.setBounds(50, 150, 100, 25);
        balanceField = new JTextField(20);
        balanceField.setBounds(150, 150, 200, 25);

        JButton updateButton = new JButton("修改");
        updateButton.setBounds(100, 200, 80, 30);
        updateButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int id = Integer.parseInt(idField.getText());
                String name = nameField.getText();
                String type = typeField.getText();
                double balance = Double.parseDouble(balanceField.getText());

                Connection connection = null;
                try {
                    connection = DatabaseConnection.getConnection();
                    String sql = "UPDATE account SET name=?, type=?, balance=? WHERE id=?";
                    PreparedStatement statement = connection.prepareStatement(sql);
                    statement.setString(1, name);
                    statement.setString(2, type);
                    statement.setDouble(3, balance);
                    statement.setInt(4, id);
                    statement.executeUpdate();

                    JOptionPane.showMessageDialog(UpdateAccount.this, "账户信息更新成功！");
                    dispose();

                } catch (SQLException ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(UpdateAccount.this, "更新账户信息失败：" + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        JButton cancelButton = new JButton("取消");
        cancelButton.setBounds(200, 200, 80, 30);
        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });

        add(idLabel);
        add(idField);
        add(nameLabel);
        add(nameField);
        add(typeLabel);
        add(typeField);
        add(balanceLabel);
        add(balanceField);
        add(updateButton);
        add(cancelButton);
    }

}
