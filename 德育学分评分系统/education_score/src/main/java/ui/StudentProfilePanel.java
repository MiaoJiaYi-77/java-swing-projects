package main.java.ui;

import main.java.utils.DatabaseUtil;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class StudentProfilePanel extends JPanel {
    private final String username;

    public StudentProfilePanel(String username) {
        this.username = username;
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        try {
            Connection conn = DatabaseUtil.getConnection();
            PreparedStatement stmt = conn.prepareStatement(
                "SELECT * FROM users WHERE username = ?");
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                // 显示当前信息
                addProfileField(gbc, 0, "用户名:", rs.getString("username"));
                addProfileField(gbc, 1, "真实姓名:", rs.getString("real_name"));
                addProfileField(gbc, 2, "学号:", rs.getString("student_id"));
                addProfileField(gbc, 3, "邮箱:", rs.getString("email"));
                addProfileField(gbc, 4, "电话:", rs.getString("phone"));

                // 修改密码区域
                gbc.gridy = 5;
                gbc.gridx = 0;
                add(new JLabel("新密码:"), gbc);

                JPasswordField newPasswordField = new JPasswordField(20);
                gbc.gridx = 1;
                add(newPasswordField, gbc);

                gbc.gridy = 6;
                gbc.gridx = 0;
                add(new JLabel("确认新密码:"), gbc);

                JPasswordField confirmPasswordField = new JPasswordField(20);
                gbc.gridx = 1;
                add(confirmPasswordField, gbc);

                // 更新按钮
                JButton updateButton = new JButton("更新密码");
                gbc.gridy = 7;
                gbc.gridx = 1;
                add(updateButton, gbc);

                // 更新按钮事件
                updateButton.addActionListener(e -> {
                    String newPassword = new String(newPasswordField.getPassword());
                    String confirmPassword = new String(confirmPasswordField.getPassword());

                    if (newPassword.isEmpty()) {
                        JOptionPane.showMessageDialog(this, "请输入新密码！", "错误", JOptionPane.ERROR_MESSAGE);
                        return;
                    }

                    if (!newPassword.equals(confirmPassword)) {
                        JOptionPane.showMessageDialog(this, "两次输入的密码不一致！", "错误", JOptionPane.ERROR_MESSAGE);
                        return;
                    }

                    try {
                        updatePassword(newPassword);
                        JOptionPane.showMessageDialog(this, "密码更新成功！");
                        newPasswordField.setText("");
                        confirmPasswordField.setText("");
                    } catch (SQLException ex) {
                        JOptionPane.showMessageDialog(this, "更新失败：" + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
                    }
                });
            }

            DatabaseUtil.closeResources(conn, stmt, rs);
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载个人信息失败：" + e.getMessage());
        }
    }

    private void addProfileField(GridBagConstraints gbc, int row, String label, String value) {
        gbc.gridy = row;
        gbc.gridx = 0;
        add(new JLabel(label), gbc);

        JTextField field = new JTextField(value, 20);
        field.setEditable(false);
        gbc.gridx = 1;
        add(field, gbc);
    }

    private void updatePassword(String newPassword) throws SQLException {
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                 "UPDATE users SET password = ? WHERE username = ?")) {
            
            stmt.setString(1, newPassword);
            stmt.setString(2, username);
            stmt.executeUpdate();
        }
    }
} 