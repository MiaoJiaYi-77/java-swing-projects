package view;

import util.DatabaseUtil;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;

public class LoginFrame extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JComboBox<String> roleComboBox;

    public LoginFrame() {
        setTitle("心理健康测评系统 - 登录");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // 创建主面板
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);

        // 添加标题
        JLabel titleLabel = new JLabel("欢迎登录");
        titleLabel.setFont(new Font("宋体", Font.BOLD, 24));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        mainPanel.add(titleLabel, gbc);

        // 用户名输入
        gbc.gridwidth = 1;
        gbc.gridy = 1;
        mainPanel.add(new JLabel("用户名:"), gbc);
        usernameField = new JTextField(20);
        gbc.gridx = 1;
        mainPanel.add(usernameField, gbc);

        // 密码输入
        gbc.gridx = 0;
        gbc.gridy = 2;
        mainPanel.add(new JLabel("密码:"), gbc);
        passwordField = new JPasswordField(20);
        gbc.gridx = 1;
        mainPanel.add(passwordField, gbc);

        // 角色选择
        gbc.gridx = 0;
        gbc.gridy = 3;
        mainPanel.add(new JLabel("角色:"), gbc);
        String[] roles = {"用户", "管理员"};
        roleComboBox = new JComboBox<>(roles);
        gbc.gridx = 1;
        mainPanel.add(roleComboBox, gbc);

        // 按钮面板
        JPanel buttonPanel = new JPanel();
        JButton loginButton = new JButton("登录");
        JButton registerButton = new JButton("注册");

        loginButton.addActionListener(e -> handleLogin());
        registerButton.addActionListener(e -> openRegisterFrame());

        buttonPanel.add(loginButton);
        buttonPanel.add(registerButton);

        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        mainPanel.add(buttonPanel, gbc);

        add(mainPanel);
    }

    private void handleLogin() {
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());
        String userType = (String) roleComboBox.getSelectedItem();

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "用户名和密码不能为空！");
            return;
        }

        try (Connection conn = DatabaseUtil.getConnection()) {
            if ("管理员".equals(userType)) {
                String sql = "SELECT admin_id, role, status FROM administrators WHERE username = ? AND password = ?";
                try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                    pstmt.setString(1, username);
                    pstmt.setString(2, password);
                    ResultSet rs = pstmt.executeQuery();

                    if (rs.next()) {
                        String status = rs.getString("status");
                        if ("inactive".equals(status)) {
                            JOptionPane.showMessageDialog(this, "该账号已被禁用");
                            return;
                        }

                        int adminId = rs.getInt("admin_id");
                        String role = rs.getString("role");
                        
                        // 更新最后登录时间
                        updateAdminLastLogin(conn, adminId);
                        
                        dispose();
                        new AdminMainFrame(adminId, role).setVisible(true);
                    } else {
                        JOptionPane.showMessageDialog(this, "用户名或密码错误");
                    }
                }
            } else {
                String sql = "SELECT user_id, status FROM users WHERE username = ? AND password = ?";
                try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                    pstmt.setString(1, username);
                    pstmt.setString(2, password);
                    ResultSet rs = pstmt.executeQuery();

                    if (rs.next()) {
                        String status = rs.getString("status");
                        if ("inactive".equals(status) || "blocked".equals(status)) {
                            JOptionPane.showMessageDialog(this, "该账号已被" + 
                                ("inactive".equals(status) ? "禁用" : "封禁"));
                            return;
                        }

                        int userId = rs.getInt("user_id");
                        
                        // 更新最后登录时间
                        updateUserLastLogin(conn, userId);
                        
                        dispose();
                        new UserMainFrame(userId).setVisible(true);
                    } else {
                        JOptionPane.showMessageDialog(this, "用户名或密码错误");
                    }
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "登录失败：" + e.getMessage());
            e.printStackTrace();
        }
    }

    private void updateUserLastLogin(Connection conn, int userId) {
        String sql = "UPDATE users SET last_login = CURRENT_TIMESTAMP WHERE user_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            pstmt.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void updateAdminLastLogin(Connection conn, int adminId) {
        String sql = "UPDATE administrators SET last_login = CURRENT_TIMESTAMP WHERE admin_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, adminId);
            pstmt.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void openRegisterFrame() {
        new RegisterFrame().setVisible(true);
        this.dispose();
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