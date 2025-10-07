package view;

import model.User;
import util.DatabaseUtil;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class LoginFrame extends JFrame {
    private JTextField userIdField;
    private JPasswordField passwordField;

    public LoginFrame() {
        setTitle("第二课堂成绩管理系统 - 登录");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        // 创建主面板
        JPanel mainPanel = new JPanel(null);  // 使用绝对布局

        // 添加标题
        JLabel titleLabel = new JLabel("第二课堂成绩管理系统", SwingConstants.CENTER);
        titleLabel.setFont(new Font("宋体", Font.BOLD, 24));
        titleLabel.setBounds(0, 20, 400, 35);
        mainPanel.add(titleLabel);

        // 用户名输入
        JLabel userIdLabel = new JLabel("用户名：", SwingConstants.RIGHT);
        userIdLabel.setBounds(50, 80, 60, 25);
        mainPanel.add(userIdLabel);

        userIdField = new JTextField();
        userIdField.setBounds(120, 80, 165, 25);
        mainPanel.add(userIdField);

        // 密码输入
        JLabel passwordLabel = new JLabel("密码：", SwingConstants.RIGHT);
        passwordLabel.setBounds(50, 120, 60, 25);
        mainPanel.add(passwordLabel);

        passwordField = new JPasswordField();
        passwordField.setBounds(120, 120, 165, 25);
        mainPanel.add(passwordField);

        // 登录按钮
        JButton loginButton = new JButton("登录");
        loginButton.setBounds(120, 170, 80, 25);
        mainPanel.add(loginButton);

        // 注册按钮
        JButton registerButton = new JButton("注册");
        registerButton.setBounds(205, 170, 80, 25);
        mainPanel.add(registerButton);

        // 添加登录按钮事件
        loginButton.addActionListener(e -> login());

        // 添加注册按钮事件
        registerButton.addActionListener(e -> {
            dispose();
            new RegisterFrame().setVisible(true);
        });

        setContentPane(mainPanel);
    }

    private void login() {
        String userId = userIdField.getText();
        String password = new String(passwordField.getPassword());

        if (userId.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "用户名和密码不能为空！", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                     "SELECT * FROM users WHERE user_id = ? AND password = ?")) {
            
            stmt.setString(1, userId);
            stmt.setString(2, password);
            
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                User user = new User();
                user.setUserId(rs.getString("user_id"));
                user.setName(rs.getString("name"));
                user.setRole(rs.getString("role"));
                user.setCollege(rs.getString("college"));
                user.setMajor(rs.getString("major"));
                user.setClassName(rs.getString("class_name"));

                JOptionPane.showMessageDialog(this, "登录成功！", "提示", JOptionPane.INFORMATION_MESSAGE);
                MainFrame mainFrame = new MainFrame(user);
                mainFrame.setVisible(true);
                this.dispose();
            } else {
                JOptionPane.showMessageDialog(this, "用户名或密码错误！", "错误", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "登录失败：" + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }
            new LoginFrame().setVisible(true);
        });
    }
} 