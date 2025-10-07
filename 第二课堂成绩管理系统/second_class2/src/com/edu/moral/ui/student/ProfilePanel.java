package com.edu.moral.ui.student;

import com.edu.moral.model.User;
import com.edu.moral.service.UserService;
import com.edu.moral.service.impl.UserServiceImpl;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class ProfilePanel extends JPanel {
    private User currentUser;
    private UserService userService;
    
    private JTextField nameField;
    private JTextField emailField;
    private JTextField phoneField;
    private JTextField departmentField;
    private JTextField classNameField;
    private JTextField studentIdField;
    
    public ProfilePanel(User user) {
        this.currentUser = user;
        this.userService = new UserServiceImpl();
        initComponents();
        loadUserData();
    }
    
    private void initComponents() {
        setLayout(new BorderLayout());
        
        // 创建标题
        JLabel titleLabel = new JLabel("个人信息管理", SwingConstants.CENTER);
        titleLabel.setFont(new Font("宋体", Font.BOLD, 18));
        add(titleLabel, BorderLayout.NORTH);
        
        // 创建表单面板
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 10, 5, 10);
        
        // 学号
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(new JLabel("学号:"), gbc);
        
        gbc.gridx = 1;
        studentIdField = new JTextField(20);
        studentIdField.setEditable(false);
        formPanel.add(studentIdField, gbc);
        
        // 姓名
        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(new JLabel("姓名:"), gbc);
        
        gbc.gridx = 1;
        nameField = new JTextField(20);
        formPanel.add(nameField, gbc);
        
        // 邮箱
        gbc.gridx = 0;
        gbc.gridy = 2;
        formPanel.add(new JLabel("邮箱:"), gbc);
        
        gbc.gridx = 1;
        emailField = new JTextField(20);
        formPanel.add(emailField, gbc);
        
        // 电话
        gbc.gridx = 0;
        gbc.gridy = 3;
        formPanel.add(new JLabel("电话:"), gbc);
        
        gbc.gridx = 1;
        phoneField = new JTextField(20);
        formPanel.add(phoneField, gbc);
        
        // 院系
        gbc.gridx = 0;
        gbc.gridy = 4;
        formPanel.add(new JLabel("院系:"), gbc);
        
        gbc.gridx = 1;
        departmentField = new JTextField(20);
        departmentField.setEditable(false);
        formPanel.add(departmentField, gbc);
        
        // 班级
        gbc.gridx = 0;
        gbc.gridy = 5;
        formPanel.add(new JLabel("班级:"), gbc);
        
        gbc.gridx = 1;
        classNameField = new JTextField(20);
        classNameField.setEditable(false);
        formPanel.add(classNameField, gbc);
        
        // 创建按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton saveButton = new JButton("保存修改");
        saveButton.addActionListener(e -> saveProfile());
        
        JButton resetButton = new JButton("重置");
        resetButton.addActionListener(e -> loadUserData());
        
        buttonPanel.add(saveButton);
        buttonPanel.add(resetButton);
        
        // 将面板添加到主面板
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.add(formPanel, BorderLayout.NORTH);
        centerPanel.add(Box.createVerticalGlue(), BorderLayout.CENTER);
        
        add(centerPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }
    
    private void loadUserData() {
        try {
            // 重新从数据库加载最新的用户数据
            User user = userService.getUserById(currentUser.getId());
            if (user != null) {
                currentUser = user;
                
                studentIdField.setText(user.getStudentId());
                nameField.setText(user.getName());
                emailField.setText(user.getEmail());
                phoneField.setText(user.getPhone());
                departmentField.setText(user.getDepartment());
                classNameField.setText(user.getClassName());
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "加载用户数据失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
    
    private void saveProfile() {
        try {
            if (!validateInput()) {
                return;
            }
            
            // 更新用户数据
            currentUser.setName(nameField.getText().trim());
            currentUser.setEmail(emailField.getText().trim());
            currentUser.setPhone(phoneField.getText().trim());
            
            // 保存到数据库
            boolean success = userService.updateUser(currentUser);
            if (success) {
                JOptionPane.showMessageDialog(this, "个人信息已更新！", "成功", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "更新失败，请稍后再试！", "错误", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "保存失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
    
    private boolean validateInput() {
        // 验证姓名
        if (nameField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "姓名不能为空！", "验证错误", JOptionPane.ERROR_MESSAGE);
            nameField.requestFocus();
            return false;
        }
        
        // 验证邮箱
        String email = emailField.getText().trim();
        if (!email.isEmpty() && !email.matches("^[\\w.-]+@([\\w\\-]+\\.)+[A-Za-z]{2,4}$")) {
            JOptionPane.showMessageDialog(this, "请输入有效的邮箱地址！", "验证错误", JOptionPane.ERROR_MESSAGE);
            emailField.requestFocus();
            return false;
        }
        
        // 验证电话
        String phone = phoneField.getText().trim();
        if (!phone.isEmpty() && !phone.matches("^\\d{11}$")) {
            JOptionPane.showMessageDialog(this, "请输入有效的11位手机号码！", "验证错误", JOptionPane.ERROR_MESSAGE);
            phoneField.requestFocus();
            return false;
        }
        
        return true;
    }
} 