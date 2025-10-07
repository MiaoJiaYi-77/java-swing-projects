package com.edu.moral.ui.student;

import com.edu.moral.model.User;
import com.edu.moral.service.UserService;
import com.edu.moral.service.impl.UserServiceImpl;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class PasswordPanel extends JPanel {
    private User currentUser;
    private UserService userService;
    
    private JPasswordField currentPasswordField;
    private JPasswordField newPasswordField;
    private JPasswordField confirmPasswordField;
    
    public PasswordPanel(User user) {
        this.currentUser = user;
        this.userService = new UserServiceImpl();
        initComponents();
    }
    
    private void initComponents() {
        setLayout(new BorderLayout());
        
        // 创建标题
        JLabel titleLabel = new JLabel("修改密码", SwingConstants.CENTER);
        titleLabel.setFont(new Font("宋体", Font.BOLD, 18));
        add(titleLabel, BorderLayout.NORTH);
        
        // 创建表单面板
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 10, 5, 10);
        
        // 当前密码
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(new JLabel("当前密码:"), gbc);
        
        gbc.gridx = 1;
        currentPasswordField = new JPasswordField(20);
        formPanel.add(currentPasswordField, gbc);
        
        // 新密码
        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(new JLabel("新密码:"), gbc);
        
        gbc.gridx = 1;
        newPasswordField = new JPasswordField(20);
        formPanel.add(newPasswordField, gbc);
        
        // 确认新密码
        gbc.gridx = 0;
        gbc.gridy = 2;
        formPanel.add(new JLabel("确认新密码:"), gbc);
        
        gbc.gridx = 1;
        confirmPasswordField = new JPasswordField(20);
        formPanel.add(confirmPasswordField, gbc);
        
        // 密码要求提示
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        JLabel hintLabel = new JLabel("密码必须包含至少8个字符，包括字母和数字");
        hintLabel.setFont(new Font("宋体", Font.ITALIC, 12));
        formPanel.add(hintLabel, gbc);
        
        // 创建按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton changeButton = new JButton("修改密码");
        changeButton.addActionListener(e -> changePassword());
        
        JButton resetButton = new JButton("重置");
        resetButton.addActionListener(e -> resetFields());
        
        buttonPanel.add(changeButton);
        buttonPanel.add(resetButton);
        
        // 将面板添加到主面板
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.add(formPanel, BorderLayout.NORTH);
        centerPanel.add(Box.createVerticalGlue(), BorderLayout.CENTER);
        
        add(centerPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }
    
    private void changePassword() {
        try {
            if (!validateInput()) {
                return;
            }
            
            String currentPassword = new String(currentPasswordField.getPassword());
            String newPassword = new String(newPasswordField.getPassword());
            
            // 验证当前密码
            if (!userService.verifyPassword(currentUser.getUsername(), currentPassword)) {
                JOptionPane.showMessageDialog(this, "当前密码不正确！", "错误", JOptionPane.ERROR_MESSAGE);
                currentPasswordField.requestFocus();
                return;
            }
            
            // 更新密码
            boolean success = userService.changePassword(currentUser.getId(), newPassword);
            if (success) {
                JOptionPane.showMessageDialog(this, "密码修改成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
                resetFields();
            } else {
                JOptionPane.showMessageDialog(this, "密码修改失败，请稍后再试！", "错误", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "系统错误: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
    
    private boolean validateInput() {
        // 检查是否所有字段都已填写
        if (currentPasswordField.getPassword().length == 0 || 
            newPasswordField.getPassword().length == 0 || 
            confirmPasswordField.getPassword().length == 0) {
            JOptionPane.showMessageDialog(this, "请填写所有密码字段！", "验证错误", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        
        String newPassword = new String(newPasswordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());
        
        // 检查新密码是否满足要求
        if (newPassword.length() < 8 || !newPassword.matches(".*[a-zA-Z].*") || !newPassword.matches(".*\\d.*")) {
            JOptionPane.showMessageDialog(this, "新密码必须至少包含8个字符，包括字母和数字！", "验证错误", JOptionPane.ERROR_MESSAGE);
            newPasswordField.requestFocus();
            return false;
        }
        
        // 检查新密码与确认密码是否一致
        if (!newPassword.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(this, "新密码与确认密码不一致！", "验证错误", JOptionPane.ERROR_MESSAGE);
            confirmPasswordField.requestFocus();
            return false;
        }
        
        return true;
    }
    
    private void resetFields() {
        currentPasswordField.setText("");
        newPasswordField.setText("");
        confirmPasswordField.setText("");
    }
} 