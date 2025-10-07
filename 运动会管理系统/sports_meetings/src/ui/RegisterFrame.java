package ui;

import entity.User;
import utils.DBUtil;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;

public class RegisterFrame extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JPasswordField confirmPasswordField;
    private JTextField realNameField;
    private JTextField studentIdField;
    private JComboBox<String> departmentComboBox;
    private JButton registerButton;
    private JButton backButton;

    public RegisterFrame() {
        initComponents();
        setupLayout();
        this.setTitle("注册 - 郑州轻工业大学运动会管理系统");
        this.setSize(400, 500);
        this.setLocationRelativeTo(null);
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

    private void initComponents() {
        usernameField = new JTextField(20);
        passwordField = new JPasswordField(20);
        confirmPasswordField = new JPasswordField(20);
        realNameField = new JTextField(20);
        studentIdField = new JTextField(20);

        // 初始化院系下拉框
        String[] departments = {
            "机电工程学院", "电气信息工程学院", "计算机与通信工程学院", 
            "化工学院", "食品与生物工程学院", "材料与环境工程学院",
            "经济管理学院", "艺术设计学院", "外国语学院", "数学与信息科学学院",
            "建筑工程学院", "物理与电子工程学院", "体育教学部", "马克思主义学院"
        };
        departmentComboBox = new JComboBox<>(departments);

        registerButton = new JButton("注册");
        backButton = new JButton("返回登录");

        // 添加注册按钮事件
        registerButton.addActionListener(e -> {
            if (validateInput()) {
                if (registerUser()) {
                    JOptionPane.showMessageDialog(this, "注册成功！");
                    this.dispose();
                    new LoginFrame().setVisible(true);
                }
            }
        });

        // 添加返回按钮事件
        backButton.addActionListener(e -> {
            this.dispose();
            new LoginFrame().setVisible(true);
        });
    }

    private void setupLayout() {
        // 使用GridBagLayout布局
        this.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);

        // 添加标题
        JLabel titleLabel = new JLabel("用户注册");
        titleLabel.setFont(new Font("宋体", Font.BOLD, 18));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        this.add(titleLabel, gbc);

        // 添加用户名输入框
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        gbc.anchor = GridBagConstraints.EAST;
        this.add(new JLabel("用户名："), gbc);

        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.WEST;
        this.add(usernameField, gbc);

        // 添加密码输入框
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.anchor = GridBagConstraints.EAST;
        this.add(new JLabel("密码："), gbc);

        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.WEST;
        this.add(passwordField, gbc);

        // 添加确认密码输入框
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.anchor = GridBagConstraints.EAST;
        this.add(new JLabel("确认密码："), gbc);

        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.WEST;
        this.add(confirmPasswordField, gbc);

        // 添加真实姓名输入框
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.anchor = GridBagConstraints.EAST;
        this.add(new JLabel("真实姓名："), gbc);

        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.WEST;
        this.add(realNameField, gbc);

        // 添加学号输入框
        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.anchor = GridBagConstraints.EAST;
        this.add(new JLabel("学号："), gbc);

        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.WEST;
        this.add(studentIdField, gbc);

        // 添加院系选择框
        gbc.gridx = 0;
        gbc.gridy = 6;
        gbc.anchor = GridBagConstraints.EAST;
        this.add(new JLabel("院系："), gbc);

        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.WEST;
        this.add(departmentComboBox, gbc);

        // 添加按钮面板
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(registerButton);
        buttonPanel.add(backButton);

        gbc.gridx = 0;
        gbc.gridy = 7;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        this.add(buttonPanel, gbc);
    }

    private boolean validateInput() {
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());
        String realName = realNameField.getText();
        String studentId = studentIdField.getText();

        if (username.isEmpty() || password.isEmpty() || confirmPassword.isEmpty() ||
            realName.isEmpty() || studentId.isEmpty()) {
            JOptionPane.showMessageDialog(this, "所有字段都必须填写！");
            return false;
        }

        if (!password.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(this, "两次输入的密码不一致！");
            return false;
        }

        if (studentId.length() != 12) {
            JOptionPane.showMessageDialog(this, "学号必须是12位！");
            return false;
        }

        return true;
    }

    private boolean registerUser() {
        try (Connection conn = DBUtil.getConnection()) {
            String sql = "INSERT INTO users (username, password, real_name, student_id, department, role) VALUES (?, ?, ?, ?, ?, ?)";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, usernameField.getText());
            pstmt.setString(2, new String(passwordField.getPassword()));
            pstmt.setString(3, realNameField.getText());
            pstmt.setString(4, studentIdField.getText());
            pstmt.setString(5, (String) departmentComboBox.getSelectedItem());
            pstmt.setInt(6, 0); // 默认为普通用户

            int result = pstmt.executeUpdate();
            return result > 0;
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "注册失败：" + e.getMessage());
            return false;
        }
    }
}