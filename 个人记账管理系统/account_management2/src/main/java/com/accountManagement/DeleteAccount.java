package com.accountManagement;

import com.center.DatabaseConnection;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class DeleteAccount extends JFrame {
    private JTextField idField;

    public DeleteAccount() {
        setTitle("删除账户");
        setSize(300, 150);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(null);  // 使用绝对布局

        JLabel idLabel = new JLabel("账户ID:");
        idLabel.setBounds(30, 30, 60, 25);  // 设置位置和大小
        add(idLabel);

        idField = new JTextField(10);
        idField.setBounds(100, 30, 150, 25);  // 设置位置和大小
        add(idField);

        JButton deleteButton = new JButton("删除");
        deleteButton.setBounds(100, 70, 80, 25);  // 设置位置和大小
        deleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int id = Integer.parseInt(idField.getText());

                Connection connection = null;
                try {
                    connection = DatabaseConnection.getConnection();
                    String sql = "DELETE FROM account WHERE id=?";
                    PreparedStatement statement = connection.prepareStatement(sql);
                    statement.setInt(1, id);
                    statement.executeUpdate();

                    JOptionPane.showMessageDialog(DeleteAccount.this, "账户删除成功！");
                    dispose();

                } catch (SQLException ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(DeleteAccount.this, "删除账户失败：" + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        add(deleteButton);
    }


}
