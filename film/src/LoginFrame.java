import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class LoginFrame extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;

    public LoginFrame() {
        // 设置窗口
        setTitle("电影订票系统 - 登录");
        setSize(400, 260);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(Color.WHITE);

        // 创建主面板
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(24, 36, 24, 36));
        mainPanel.setBackground(Color.WHITE);

        // 创建标题
        JLabel titleLabel = new JLabel("电影订票系统", SwingConstants.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 22));
        titleLabel.setForeground(Color.BLACK);
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        // 创建表单面板（标签+输入框一行）
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 0, 8, 0);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridy = 0;
        JLabel userLabel = new JLabel("用户名：");
        userLabel.setFont(new Font("微软雅黑", Font.PLAIN, 15));
        formPanel.add(userLabel, gbc);
        gbc.gridx = 1;
        usernameField = new JTextField();
        usernameField.setFont(new Font("微软雅黑", Font.PLAIN, 15));
        usernameField.setColumns(14);
        formPanel.add(usernameField, gbc);
        gbc.gridx = 0;
        gbc.gridy = 1;
        JLabel passLabel = new JLabel("密码：");
        passLabel.setFont(new Font("微软雅黑", Font.PLAIN, 15));
        formPanel.add(passLabel, gbc);
        gbc.gridx = 1;
        passwordField = new JPasswordField();
        passwordField.setFont(new Font("微软雅黑", Font.PLAIN, 15));
        passwordField.setColumns(14);
        formPanel.add(passwordField, gbc);
        mainPanel.add(formPanel, BorderLayout.CENTER);

        // 创建按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 24, 0));
        buttonPanel.setOpaque(false);
        JButton loginButton = new JButton("登录");
        JButton registerButton = new JButton("注册");
        
        // 设置按钮样式
        styleButton(loginButton, new Color(51, 122, 183));  // 蓝色主题
        styleButton(registerButton, new Color(92, 184, 92));  // 绿色主题
        
        loginButton.setEnabled(true);
        registerButton.setEnabled(true);
        buttonPanel.add(loginButton);
        buttonPanel.add(registerButton);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        // 添加到窗口
        add(mainPanel);

        // 登录按钮事件
        loginButton.addActionListener(e -> login());
        // 注册按钮事件
        registerButton.addActionListener(e -> {
            new RegisterFrame().setVisible(true);
            dispose();
        });
    }

    // 按钮样式方法
    private void styleButton(JButton btn, Color mainColor) {
        btn.setFont(new Font("微软雅黑", Font.BOLD, 14));
        btn.setForeground(Color.WHITE);
        btn.setBackground(mainColor);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setPreferredSize(new Dimension(100, 35));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // 添加鼠标悬停效果
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(mainColor.darker());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(mainColor);
            }
        });
    }

    private void styleBlueButton(JButton btn) {
        styleButton(btn, new Color(51, 122, 183));
    }

    private void login() {
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "用户名和密码不能为空！");
            return;
        }

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                     "SELECT * FROM user WHERE username = ? AND password = ?")) {
            
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                User user = new User(
                    rs.getInt("id"),
                    rs.getString("username"),
                    rs.getString("password"),
                    rs.getString("role"),
                    rs.getBoolean("is_vip")
                );
                
                // 设置用户的其他信息
                user.setNickname(rs.getString("nickname"));
                user.setPhone(rs.getString("phone"));
                user.setEmail(rs.getString("email"));

                // 根据角色打开相应界面
                switch (user.getRole()) {
                    case "user":
                    case "vip":
                        new UserMainFrame(user).setVisible(true);
                        break;
                    case "admin":
                        new AdminMainFrame(user).setVisible(true);
                        break;
                   /* case "cinema_admin":
                        new CinemaAdminFrame(user).setVisible(true);
                        break;*/
                }
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "用户名或密码错误！");
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "登录失败：" + ex.getMessage());
            ex.printStackTrace();
        }
    }
} 