package view.panels;

import javax.swing.*;
import java.awt.*;
import java.sql.*;
import utils.DatabaseConnection;
import java.awt.event.*;

public class PersonalInfoPanel extends JPanel {
    private int userId;
    private JTextField nameField;
    private JTextField usernameField;
    private JTextField studentNumberField;
    private JTextField classNameField;
    private JPasswordField oldPasswordField;
    private JPasswordField newPasswordField;
    private JPasswordField confirmPasswordField;
    
    public PersonalInfoPanel(int userId) {
        this.userId = userId;
        setLayout(new BorderLayout());
        initComponents();
        loadUserInfo();
    }
    
    private void initComponents() {
        // 创建主面板，使用GridBagLayout进行布局
        JPanel mainPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // 个人信息区域
        JPanel infoPanel = new JPanel(new GridBagLayout());
        infoPanel.setBorder(BorderFactory.createTitledBorder("个人信息"));
        
        // 添加个人信息字段
        gbc.gridx = 0; gbc.gridy = 0;
        infoPanel.add(new JLabel("姓名："), gbc);
        gbc.gridx = 1;
        nameField = new JTextField(20);
        nameField.setEditable(false);
        infoPanel.add(nameField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1;
        infoPanel.add(new JLabel("用户名："), gbc);
        gbc.gridx = 1;
        usernameField = new JTextField(20);
        usernameField.setEditable(false);
        infoPanel.add(usernameField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2;
        infoPanel.add(new JLabel("学号："), gbc);
        gbc.gridx = 1;
        studentNumberField = new JTextField(20);
        studentNumberField.setEditable(false);
        infoPanel.add(studentNumberField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 3;
        infoPanel.add(new JLabel("班级："), gbc);
        gbc.gridx = 1;
        classNameField = new JTextField(20);
        classNameField.setEditable(false);
        infoPanel.add(classNameField, gbc);
        
        // 修改密码区域
        JPanel passwordPanel = new JPanel(new GridBagLayout());
        passwordPanel.setBorder(BorderFactory.createTitledBorder("修改密码"));
        
        gbc.gridx = 0; gbc.gridy = 0;
        passwordPanel.add(new JLabel("原密码："), gbc);
        gbc.gridx = 1;
        oldPasswordField = new JPasswordField(20);
        passwordPanel.add(oldPasswordField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1;
        passwordPanel.add(new JLabel("新密码："), gbc);
        gbc.gridx = 1;
        newPasswordField = new JPasswordField(20);
        passwordPanel.add(newPasswordField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2;
        passwordPanel.add(new JLabel("确认新密码："), gbc);
        gbc.gridx = 1;
        confirmPasswordField = new JPasswordField(20);
        passwordPanel.add(confirmPasswordField, gbc);
        
        // 修改密码按钮
        JButton changePasswordButton = new JButton("修改密码");
        changePasswordButton.addActionListener(e -> changePassword());
        gbc.gridx = 1; gbc.gridy = 3;
        gbc.anchor = GridBagConstraints.EAST;
        passwordPanel.add(changePasswordButton, gbc);
        
        // 将两个面板添加到主面板
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.weightx = 1.0; gbc.weighty = 0.5;
        gbc.fill = GridBagConstraints.BOTH;
        mainPanel.add(infoPanel, gbc);
        
        gbc.gridy = 1;
        mainPanel.add(passwordPanel, gbc);
        
        // 添加主面板到PersonalInfoPanel
        add(mainPanel, BorderLayout.CENTER);
    }
    
    private void loadUserInfo() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT u.username, u.name, s.student_number, c.class_name " +
                        "FROM users u " +
                        "JOIN students s ON u.id = s.user_id " +
                        "JOIN classes c ON s.class_id = c.id " +
                        "WHERE u.id = ?";
            
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, userId);
            
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                nameField.setText(rs.getString("name"));
                usernameField.setText(rs.getString("username"));
                studentNumberField.setText(rs.getString("student_number"));
                classNameField.setText(rs.getString("class_name"));
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "加载个人信息失败：" + e.getMessage());
        }
    }
    
    private void changePassword() {
        String oldPassword = new String(oldPasswordField.getPassword());
        String newPassword = new String(newPasswordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());
        
        // 验证输入
        if (oldPassword.isEmpty() || newPassword.isEmpty() || confirmPassword.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请填写所有密码字段");
            return;
        }
        
        if (!newPassword.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(this, "新密码与确认密码不匹配");
            return;
        }
        
        try (Connection conn = DatabaseConnection.getConnection()) {
            // 验证原密码
            String checkSql = "SELECT password FROM users WHERE id = ?";
            PreparedStatement checkStmt = conn.prepareStatement(checkSql);
            checkStmt.setInt(1, userId);
            ResultSet rs = checkStmt.executeQuery();
            
            if (rs.next() && rs.getString("password").equals(oldPassword)) {
                // 更新密码
                String updateSql = "UPDATE users SET password = ? WHERE id = ?";
                PreparedStatement updateStmt = conn.prepareStatement(updateSql);
                updateStmt.setString(1, newPassword);
                updateStmt.setInt(2, userId);
                updateStmt.executeUpdate();
                
                JOptionPane.showMessageDialog(this, "密码修改成功");
                
                // 清空密码字段
                oldPasswordField.setText("");
                newPasswordField.setText("");
                confirmPasswordField.setText("");
            } else {
                JOptionPane.showMessageDialog(this, "原密码不正确");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "修改密码失败：" + e.getMessage());
        }
    }
} 