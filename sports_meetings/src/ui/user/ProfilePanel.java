package ui.user;

import entity.User;
import utils.DBUtil;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ProfilePanel extends JPanel {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JPasswordField confirmPasswordField;
    private JTextField realNameField;
    private JTextField studentIdField;
    private JTextField departmentField;
    private JButton saveButton;
    private JButton resetButton;
    private final User currentUser;

    public ProfilePanel(User user) {
        this.currentUser = user;
        initComponents();
        setupLayout();
        loadUserData();
    }

    private void initComponents() {
        // 初始化文本框
        usernameField = new JTextField(20);
        usernameField.setEditable(false); // 用户名不可编辑
        
        passwordField = new JPasswordField(20);
        confirmPasswordField = new JPasswordField(20);
        
        realNameField = new JTextField(20);
        studentIdField = new JTextField(20);
        departmentField = new JTextField(20);
        
        if (currentUser.getRole() == 0) {
            // 普通用户不能修改学号和院系
            studentIdField.setEditable(false);
            departmentField.setEditable(false);
        }

        // 初始化按钮
        saveButton = new JButton("保存修改");
        resetButton = new JButton("重置");

        // 添加按钮事件
        saveButton.addActionListener(e -> saveUserData());
        resetButton.addActionListener(e -> loadUserData());
    }

    private void setupLayout() {
        setLayout(new BorderLayout());

        // 创建表单面板
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        // 用户名
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(new JLabel("用户名:"), gbc);

        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(usernameField, gbc);

        // 密码
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.fill = GridBagConstraints.NONE;
        formPanel.add(new JLabel("密码:"), gbc);

        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(passwordField, gbc);

        // 确认密码
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.fill = GridBagConstraints.NONE;
        formPanel.add(new JLabel("确认密码:"), gbc);

        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(confirmPasswordField, gbc);

        // 姓名
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.fill = GridBagConstraints.NONE;
        formPanel.add(new JLabel("姓名:"), gbc);

        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(realNameField, gbc);

        // 学号
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.fill = GridBagConstraints.NONE;
        formPanel.add(new JLabel("学号:"), gbc);

        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(studentIdField, gbc);

        // 院系
        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.fill = GridBagConstraints.NONE;
        formPanel.add(new JLabel("院系:"), gbc);

        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(departmentField, gbc);

        // 创建按钮面板
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(saveButton);
        buttonPanel.add(resetButton);

        // 将表单和按钮添加到主面板
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        mainPanel.add(formPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        // 将主面板添加到中央
        add(mainPanel, BorderLayout.CENTER);
    }

    private void loadUserData() {
        try (Connection conn = DBUtil.getConnection()) {
            String sql = "SELECT * FROM users WHERE id = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, currentUser.getId());
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                usernameField.setText(rs.getString("username"));
                passwordField.setText(rs.getString("password"));
                confirmPasswordField.setText(rs.getString("password"));
                realNameField.setText(rs.getString("real_name"));
                studentIdField.setText(rs.getString("student_id"));
                departmentField.setText(rs.getString("department"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载用户数据失败：" + e.getMessage());
        }
    }

    private void saveUserData() {
        // 验证密码
        String password = new String(passwordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());

        if (!password.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(this, "两次输入的密码不一致");
            return;
        }

        // 验证其他字段
        if (realNameField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "姓名不能为空");
            return;
        }

        try (Connection conn = DBUtil.getConnection()) {
            String sql;
            PreparedStatement pstmt;

            if (currentUser.getRole() == 1) {
                // 管理员可以修改所有信息
                sql = """
                    UPDATE users
                    SET password = ?, real_name = ?, student_id = ?, department = ?
                    WHERE id = ?
                """;
                pstmt = conn.prepareStatement(sql);
                pstmt.setString(1, password);
                pstmt.setString(2, realNameField.getText().trim());
                pstmt.setString(3, studentIdField.getText().trim());
                pstmt.setString(4, departmentField.getText().trim());
                pstmt.setInt(5, currentUser.getId());
            } else {
                // 普通用户只能修改密码和姓名
                sql = """
                    UPDATE users
                    SET password = ?, real_name = ?
                    WHERE id = ?
                """;
                pstmt = conn.prepareStatement(sql);
                pstmt.setString(1, password);
                pstmt.setString(2, realNameField.getText().trim());
                pstmt.setInt(3, currentUser.getId());
            }

            int result = pstmt.executeUpdate();
            if (result > 0) {
                // 更新当前用户对象
                currentUser.setPassword(password);
                currentUser.setRealName(realNameField.getText().trim());
                if (currentUser.getRole() == 1) {
                    currentUser.setStudentId(studentIdField.getText().trim());
                    currentUser.setDepartment(departmentField.getText().trim());
                }
                
                JOptionPane.showMessageDialog(this, "个人信息更新成功");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "保存用户数据失败：" + e.getMessage());
        }
    }
} 