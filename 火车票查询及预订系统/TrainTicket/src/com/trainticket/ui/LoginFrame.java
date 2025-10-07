package com.trainticket.ui;


import com.trainticket.model.User;
import com.trainticket.service.UserService;
import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class LoginFrame extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private UserService userService;

    public LoginFrame() {
        userService = new UserService();
        initComponents();
    }

    private void initComponents() {
        setTitle("火车票订票系统 - 登录");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(400, 300);
        setLocationRelativeTo(null);
        setResizable(false);

        // 创建主面板
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);

        // 标题
        JLabel titleLabel = new JLabel("用户登录", SwingConstants.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 24));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        mainPanel.add(titleLabel, gbc);

        // 用户名
        gbc.gridwidth = 1;
        gbc.gridy = 1;
        mainPanel.add(new JLabel("用户名："), gbc);

        usernameField = new JTextField(20);
        gbc.gridx = 1;
        mainPanel.add(usernameField, gbc);

        // 密码
        gbc.gridx = 0;
        gbc.gridy = 2;
        mainPanel.add(new JLabel("密码："), gbc);

        passwordField = new JPasswordField(20);
        gbc.gridx = 1;
        mainPanel.add(passwordField, gbc);

        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        JButton loginButton = new JButton("登录");
        JButton registerButton = new JButton("注册");

        loginButton.addActionListener(e -> handleLogin());
        registerButton.addActionListener(e -> showRegisterFrame());

        buttonPanel.add(loginButton);
        buttonPanel.add(registerButton);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(20, 5, 5, 5);
        mainPanel.add(buttonPanel, gbc);

        add(mainPanel);
    }

    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        // 输入验证
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "用户名和密码不能为空！",
                "错误",
                JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            System.out.println("Attempting login with username: " + username); // Debug log
            User user = userService.login(username, password);
            
            if (user != null) {
                System.out.println("Login successful for user: " + user.getUsername() + ", isAdmin: " + user.isAdmin()); // Debug log
                
                // 根据用户类型打开不同的主界面
                if (user.isAdmin()) {
                    // 打开管理员主界面
                    AdminMainFrame adminFrame = new AdminMainFrame(user);
                    adminFrame.setVisible(true);
                    JOptionPane.showMessageDialog(this,
                        "欢迎管理员 " + username + " 登录系统！",
                        "登录成功",
                        JOptionPane.INFORMATION_MESSAGE);
                } else {
                    // 打开普通用户主界面
                    UserMainFrame userFrame = new UserMainFrame(user);
                    userFrame.setVisible(true);
                    JOptionPane.showMessageDialog(this,
                        "欢迎 " + username + " 登录系统！",
                        "登录成功",
                        JOptionPane.INFORMATION_MESSAGE);
                }
                
                this.dispose(); // 关闭登录窗口
            } else {
                System.out.println("Login failed: Invalid credentials"); // Debug log
                JOptionPane.showMessageDialog(this,
                    "用户名或密码错误！",
                    "登录失败",
                    JOptionPane.ERROR_MESSAGE);
                passwordField.setText("");
            }
        } catch (SQLException ex) {
            System.out.println("Login error: " + ex.getMessage()); // Debug log
            JOptionPane.showMessageDialog(this,
                "登录失败：" + ex.getMessage(),
                "错误",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showRegisterFrame() {
        RegisterFrame registerFrame = new RegisterFrame();
        registerFrame.setVisible(true);
        this.dispose();
    }

    public static void main(String[] args) {
        try {
            // 设置本地系统外观
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> {
            new LoginFrame().setVisible(true);
        });
    }
} 