package main.java.ui;

import main.java.db.DButil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.*;

public class LoginFrame extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private static final Color PRIMARY_COLOR = new Color(51, 51, 51);
    private static final Color ACCENT_COLOR = new Color(51, 122, 183);
    private static final Color BACKGROUND_COLOR = Color.WHITE;

    public LoginFrame() {
        setTitle("软件学院德育评分系统 - 登录");
        setSize(800, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setBackground(BACKGROUND_COLOR);

        // 创建主面板，使用BorderLayout
        JPanel mainPanel = new JPanel(new BorderLayout(0, 0));
        mainPanel.setBackground(BACKGROUND_COLOR);

        // 创建左侧装饰面板
        JPanel decorPanel = createDecorPanel();
        mainPanel.add(decorPanel, BorderLayout.WEST);

        // 创建右侧登录面板
        JPanel loginPanel = createLoginPanel();
        mainPanel.add(loginPanel, BorderLayout.CENTER);

        add(mainPanel);
    }

    private JPanel createDecorPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setPreferredSize(new Dimension(300, 0));
        panel.setBackground(PRIMARY_COLOR);
        panel.setBorder(new EmptyBorder(40, 40, 40, 40));

        // 系统名称
        JLabel titleLabel = new JLabel("<html><div style='text-align: center;'>软件学院<br>德育评分系统</div></html>");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 32));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        panel.add(titleLabel, BorderLayout.NORTH);

        // 可以在这里添加更多装饰元素，如图标、说明文字等

        return panel;
    }

    private JPanel createLoginPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(BACKGROUND_COLOR);
        panel.setBorder(new EmptyBorder(40, 60, 40, 60));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 0, 10, 0);

        // 登录标题
        JLabel loginLabel = new JLabel("用户登录");
        loginLabel.setFont(new Font("微软雅黑", Font.BOLD, 24));
        loginLabel.setForeground(PRIMARY_COLOR);
        panel.add(loginLabel, gbc);

        // 添加一些垂直空间
        gbc.insets = new Insets(30, 0, 10, 0);
        panel.add(Box.createVerticalStrut(20), gbc);

        // 用户名输入框
        usernameField = createStyledTextField("用户名");
        panel.add(createInputPanel("用户名", usernameField), gbc);

        // 密码输入框
        gbc.insets = new Insets(10, 0, 20, 0);
        passwordField = createStyledPasswordField();
        panel.add(createInputPanel("密码", passwordField), gbc);

        // 按钮面板
        JPanel buttonPanel = new JPanel(new GridLayout(1, 2, 15, 0));
        buttonPanel.setBackground(BACKGROUND_COLOR);

        JButton loginButton = createStyledButton("登录", ACCENT_COLOR);
        JButton registerButton = createStyledButton("注册", PRIMARY_COLOR);

        buttonPanel.add(loginButton);
        buttonPanel.add(registerButton);
        panel.add(buttonPanel, gbc);

        // 添加按钮事件
        loginButton.addActionListener(e -> handleLogin());
        registerButton.addActionListener(e -> handleRegister());

        return panel;
    }

    private JTextField createStyledTextField(String placeholder) {
        JTextField field = new JTextField(20);
        field.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        return field;
    }

    private JPasswordField createStyledPasswordField() {
        JPasswordField field = new JPasswordField(20);
        field.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        return field;
    }

    private JPanel createInputPanel(String labelText, JComponent inputField) {
        JPanel panel = new JPanel(new GridLayout(2, 1, 0, 5));
        panel.setBackground(BACKGROUND_COLOR);
        
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("微软雅黑", Font.BOLD, 14));
        label.setForeground(PRIMARY_COLOR);
        
        panel.add(label);
        panel.add(inputField);
        
        return panel;
    }

    private JButton createStyledButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("微软雅黑", Font.BOLD, 14));
        button.setForeground(Color.WHITE);
        button.setBackground(color);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(0, 40));

        // 添加鼠标悬停效果
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(color.darker());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(color);
            }
        });

        return button;
    }

    private void handleLogin() {
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());
        
        if (username.isEmpty() || password.isEmpty()) {
            showError("用户名和密码不能为空！");
            return;
        }

        try {
            if (validateLogin(username, password)) {
                String role = getUserRole(username);
                openMainFrame(username, role);
                dispose();
            } else {
                showError("用户名或密码错误！");
            }
        } catch (SQLException ex) {
            showError("数据库错误：" + ex.getMessage());
        }
    }

    private void handleRegister() {
        new RegisterFrame().setVisible(true);
        dispose();
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "错误", JOptionPane.ERROR_MESSAGE);
    }

    private boolean validateLogin(String username, String password) throws SQLException {
        try (Connection conn = DButil.getConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT * FROM users WHERE username = ? AND password = ?")) {
            stmt.setString(1, username);
            stmt.setString(2, password);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    private String getUserRole(String username) throws SQLException {
        try (Connection conn = DButil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                "SELECT r.role_name FROM users u " +
                "JOIN user_roles ur ON u.user_id = ur.user_id " +
                "JOIN roles r ON ur.role_id = r.role_id " +
                "WHERE u.username = ?")) {
            stmt.setString(1, username);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? rs.getString("role_name") : null;
            }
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
                    showError("未知的用户角色！");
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