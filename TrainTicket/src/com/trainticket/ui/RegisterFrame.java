package com.trainticket.ui;

import com.trainticket.model.User;
import com.trainticket.service.UserService;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class RegisterFrame extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JPasswordField confirmPasswordField;
    private UserService userService;

    public RegisterFrame() {
        userService = new UserService();
        initComponents();
    }

    private void initComponents() {
        setTitle("火车票订票系统 - 注册");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(400, 350);
        setLocationRelativeTo(null);
        setResizable(false);

        // 创建主面板
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // 创建标题标签
        JLabel titleLabel = new JLabel("用户注册", SwingConstants.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 24));
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        // 创建输入面板
        JPanel inputPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        
        // 用户名
        JLabel usernameLabel = new JLabel("用户名：");
        usernameField = new JTextField();
        inputPanel.add(usernameLabel);
        inputPanel.add(usernameField);

        // 密码
        JLabel passwordLabel = new JLabel("密码：");
        passwordField = new JPasswordField();
        inputPanel.add(passwordLabel);
        inputPanel.add(passwordField);

        // 确认密码
        JLabel confirmPasswordLabel = new JLabel("确认密码：");
        confirmPasswordField = new JPasswordField();
        inputPanel.add(confirmPasswordLabel);
        inputPanel.add(confirmPasswordField);

        // 添加提示信息
        JPanel tipsPanel = new JPanel();
        tipsPanel.setLayout(new BoxLayout(tipsPanel, BoxLayout.Y_AXIS));
        JLabel tipLabel1 = new JLabel("* 用户名长度为4-20个字符");
        JLabel tipLabel2 = new JLabel("* 密码长度至少6位，包含字母和数字");
        tipLabel1.setForeground(Color.GRAY);
        tipLabel2.setForeground(Color.GRAY);
        tipsPanel.add(tipLabel1);
        tipsPanel.add(Box.createVerticalStrut(5));
        tipsPanel.add(tipLabel2);

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.add(inputPanel, BorderLayout.CENTER);
        centerPanel.add(tipsPanel, BorderLayout.SOUTH);
        mainPanel.add(centerPanel, BorderLayout.CENTER);

        // 创建按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        
        JButton registerButton = createStyledButton("注册", new Color(65, 105, 225));
        JButton backButton = createStyledButton("返回登录", new Color(108, 117, 125));

        registerButton.addActionListener(e -> {
            try {
                handleRegister();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this,
                    "注册失败：" + ex.getMessage(),
                    "错误",
                    JOptionPane.ERROR_MESSAGE);
            }
        });

        backButton.addActionListener(e -> openLoginFrame());

        buttonPanel.add(registerButton);
        buttonPanel.add(backButton);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        // 设置主面板
        setContentPane(mainPanel);
    }

    private JButton createStyledButton(String text, Color backgroundColor) {
        JButton button = new JButton(text);
        button.setPreferredSize(new Dimension(100, 35));
        button.setBackground(backgroundColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(5, 15, 5, 15));
        button.setFont(new Font("微软雅黑", Font.PLAIN, 14));

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(backgroundColor.brighter());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(backgroundColor);
            }
        });

        return button;
    }

    private void handleRegister() throws SQLException {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());

        // 验证输入
        if (username.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            JOptionPane.showMessageDialog(this, "所有字段都必须填写！", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 验证用户名长度
        if (username.length() < 4 || username.length() > 20) {
            JOptionPane.showMessageDialog(this, "用户名长度必须在4-20个字符之间！", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 验证密码
        if (!password.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(this, "两次输入的密码不一致！", "错误", JOptionPane.ERROR_MESSAGE);
            passwordField.setText("");
            confirmPasswordField.setText("");
            return;
        }

        if (password.length() < 6 || !password.matches(".*[a-zA-Z].*") || !password.matches(".*\\d.*")) {
            JOptionPane.showMessageDialog(this, "密码必须至少6位，且包含字母和数字！", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 创建用户对象
        User user = new User(username, password);

        // 尝试注册
        if (userService.register(user)) {
            JOptionPane.showMessageDialog(this, "注册成功！请返回登录。", "成功", JOptionPane.INFORMATION_MESSAGE);
            openLoginFrame();
        } else {
            JOptionPane.showMessageDialog(this, "注册失败！用户名可能已存在。", "错误", JOptionPane.ERROR_MESSAGE);
            usernameField.setText("");
            passwordField.setText("");
            confirmPasswordField.setText("");
        }
    }

    private void openLoginFrame() {
        LoginFrame loginFrame = new LoginFrame();
        loginFrame.setVisible(true);
        this.dispose();
    }
} 