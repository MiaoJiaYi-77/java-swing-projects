import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class RegisterFrame extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JPasswordField confirmPasswordField;
    private JTextField nicknameField;
    private JTextField phoneField;
    private JTextField emailField;

    public RegisterFrame() {
        // 设置窗口
        setTitle("电影订票系统 - 注册");
        setSize(400, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(Color.WHITE);

        // 创建主面板
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(24, 36, 24, 36));
        mainPanel.setBackground(Color.WHITE);

        // 创建标题
        JLabel titleLabel = new JLabel("用户注册", SwingConstants.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 22));
        titleLabel.setForeground(Color.BLACK);
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        // 创建表单面板
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 0, 8, 0);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // 用户名
        addFormField(formPanel, "用户名：", usernameField = new JTextField(14), gbc, 0);
        
        // 密码
        addFormField(formPanel, "密码：", passwordField = new JPasswordField(14), gbc, 1);
        
        // 确认密码
        addFormField(formPanel, "确认密码：", confirmPasswordField = new JPasswordField(14), gbc, 2);
        
        // 昵称
        addFormField(formPanel, "昵称：", nicknameField = new JTextField(14), gbc, 3);
        
        // 手机号
        addFormField(formPanel, "手机号：", phoneField = new JTextField(14), gbc, 4);
        
        // 邮箱
        addFormField(formPanel, "邮箱：", emailField = new JTextField(14), gbc, 5);

        mainPanel.add(formPanel, BorderLayout.CENTER);

        // 创建按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 24, 0));
        buttonPanel.setOpaque(false);
        JButton registerButton = new JButton("注册");
        JButton backButton = new JButton("返回");
        
        // 设置按钮样式
        styleButton(registerButton, new Color(92, 184, 92));  // 绿色主题
        styleButton(backButton, new Color(51, 122, 183));     // 蓝色主题
        
        buttonPanel.add(registerButton);
        buttonPanel.add(backButton);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        // 添加到窗口
        add(mainPanel);

        // 注册按钮事件
        registerButton.addActionListener(e -> register());
        
        // 返回按钮事件
        backButton.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            dispose();
        });
    }

    private void addFormField(JPanel panel, String labelText, JTextField field, GridBagConstraints gbc, int row) {
        gbc.gridx = 0;
        gbc.gridy = row;
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("微软雅黑", Font.PLAIN, 15));
        panel.add(label, gbc);
        
        gbc.gridx = 1;
        field.setFont(new Font("微软雅黑", Font.PLAIN, 15));
        panel.add(field, gbc);
    }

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

    private void register() {
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());
        String nickname = nicknameField.getText();
        String phone = phoneField.getText();
        String email = emailField.getText();

        // 验证输入
        if (username.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            JOptionPane.showMessageDialog(this, "用户名和密码不能为空！");
            return;
        }

        if (!password.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(this, "两次输入的密码不一致！");
            return;
        }

        try (Connection conn = DBUtil.getConnection()) {
            // 检查用户名是否已存在
            PreparedStatement checkStmt = conn.prepareStatement(
                "SELECT COUNT(*) FROM user WHERE username = ?"
            );
            checkStmt.setString(1, username);
            ResultSet rs = checkStmt.executeQuery();
            rs.next();
            if (rs.getInt(1) > 0) {
                JOptionPane.showMessageDialog(this, "用户名已存在！");
                return;
            }

            // 插入新用户
            PreparedStatement pstmt = conn.prepareStatement(
                "INSERT INTO user (username, password, nickname, phone, email, role, is_vip) VALUES (?, ?, ?, ?, ?, 'user', false)"
            );
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            pstmt.setString(3, nickname);
            pstmt.setString(4, phone);
            pstmt.setString(5, email);
            
            int result = pstmt.executeUpdate();
            if (result > 0) {
                JOptionPane.showMessageDialog(this, "注册成功！");
                new LoginFrame().setVisible(true);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "注册失败！");
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "注册失败：" + ex.getMessage());
            ex.printStackTrace();
        }
    }
} 