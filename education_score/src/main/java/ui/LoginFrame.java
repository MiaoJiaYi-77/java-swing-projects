package main.java.ui;

import main.java.utils.DatabaseUtil;

import javax.swing.*;
import java.awt.*;
import java.sql.*;


public class LoginFrame extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;

    public LoginFrame() {
        setTitle("软件学院德育评分系统 - 登录");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // 创建主面板
        JPanel mainPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);

        // 标题标签
        JLabel titleLabel = new JLabel("软件学院德育评分系统");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 24));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        mainPanel.add(titleLabel, gbc);

        // 用户名
        gbc.gridwidth = 1;
        gbc.gridy = 1;
        mainPanel.add(new JLabel("用户名:"), gbc);

        usernameField = new JTextField(20);
        gbc.gridx = 1;
        mainPanel.add(usernameField, gbc);

        // 密码
        gbc.gridx = 0;
        gbc.gridy = 2;
        mainPanel.add(new JLabel("密码:"), gbc);

        passwordField = new JPasswordField(20);
        gbc.gridx = 1;
        mainPanel.add(passwordField, gbc);

        // 按钮面板
        JPanel buttonPanel = new JPanel();
        JButton loginButton = new JButton("登录");
        JButton registerButton = new JButton("注册");

        buttonPanel.add(loginButton);
        buttonPanel.add(registerButton);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        mainPanel.add(buttonPanel, gbc);

        // 添加登录按钮事件
        loginButton.addActionListener(e -> {
            String username = usernameField.getText();
            String password = new String(passwordField.getPassword());
            
            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this, "用户名和密码不能为空！", "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }

            try {
                if (validateLogin(username, password)) {
                    String role = getUserRole(username);
                    openMainFrame(username, role);
                    dispose(); // 关闭登录窗口
                } else {
                    JOptionPane.showMessageDialog(this, "用户名或密码错误！", "错误", JOptionPane.ERROR_MESSAGE);
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "数据库错误：" + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            }
        });

        // 添加注册按钮事件
        registerButton.addActionListener(e -> {
            new RegisterFrame().setVisible(true);
            dispose(); // 关闭登录窗口
        });

        add(mainPanel);
    }

    private boolean validateLogin(String username, String password) throws SQLException {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        try {
            conn = DatabaseUtil.getConnection();
            String sql = "SELECT * FROM users WHERE username = ? AND password = ?";
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, username);
            stmt.setString(2, password);
            rs = stmt.executeQuery();
            return rs.next();
        } finally {
            DatabaseUtil.closeResources(conn, stmt, rs);
        }
    }

    private String getUserRole(String username) throws SQLException {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        try {
            conn = DatabaseUtil.getConnection();
            String sql = "SELECT r.role_name FROM users u " +
                        "JOIN user_roles ur ON u.user_id = ur.user_id " +
                        "JOIN roles r ON ur.role_id = r.role_id " +
                        "WHERE u.username = ?";
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, username);
            rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getString("role_name");
            }
            return null;
        } finally {
            DatabaseUtil.closeResources(conn, stmt, rs);
        }
    }

    private void openMainFrame(String username, String role) {
        SwingUtilities.invokeLater(() -> {
            JFrame mainFrame;
            switch (role) {
                case "admin":
                    mainFrame = new AdminMainFrame(username);
                    break;
                case "student":
                    mainFrame = new StudentMainFrame(username);
                    break;
                case "teacher":
                case "counselor":
                    mainFrame = new TeacherMainFrame(username, role);
                    break;
                default:
                    JOptionPane.showMessageDialog(this, "未知的用户角色！", "错误", JOptionPane.ERROR_MESSAGE);
                    return;
            }
            mainFrame.setVisible(true);
        });
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        SwingUtilities.invokeLater(() -> {
            new LoginFrame().setVisible(true);
        });
    }
} 