import javax.swing.*;
import java.awt.*;

public class RegisterFrame extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JPasswordField confirmPasswordField;
    private JTextField nicknameField;
    private JTextField phoneField;
    private UserService userService;

    public RegisterFrame() {
        userService = new UserService();
        initComponents();
    }

    private void initComponents() {
        setTitle("电影订票管理系统 - 注册");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(400, 400);
        setLocationRelativeTo(null);
        setResizable(false);

        // 创建主面板
        JPanel mainPanel = new JPanel(new BorderLayout(20, 20));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // 创建标题面板
        JPanel titlePanel = new JPanel();
        JLabel titleLabel = new JLabel("用户注册");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 24));
        titlePanel.add(titleLabel);
        mainPanel.add(titlePanel, BorderLayout.NORTH);

        // 创建注册表单面板
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // 用户名输入框
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(new JLabel("用户名："), gbc);

        gbc.gridx = 1;
        usernameField = new JTextField(20);
        formPanel.add(usernameField, gbc);

        // 密码输入框
        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(new JLabel("密码："), gbc);

        gbc.gridx = 1;
        passwordField = new JPasswordField(20);
        formPanel.add(passwordField, gbc);

        // 确认密码输入框
        gbc.gridx = 0;
        gbc.gridy = 2;
        formPanel.add(new JLabel("确认密码："), gbc);

        gbc.gridx = 1;
        confirmPasswordField = new JPasswordField(20);
        formPanel.add(confirmPasswordField, gbc);

        // 昵称输入框
        gbc.gridx = 0;
        gbc.gridy = 3;
        formPanel.add(new JLabel("昵称："), gbc);

        gbc.gridx = 1;
        nicknameField = new JTextField(20);
        formPanel.add(nicknameField, gbc);

        // 手机号输入框
        gbc.gridx = 0;
        gbc.gridy = 4;
        formPanel.add(new JLabel("手机号："), gbc);

        gbc.gridx = 1;
        phoneField = new JTextField(20);
        formPanel.add(phoneField, gbc);

        mainPanel.add(formPanel, BorderLayout.CENTER);

        // 创建按钮面板
        JPanel buttonPanel = new JPanel();
        JButton registerButton = new JButton("注册");
        JButton backButton = new JButton("返回登录");

        registerButton.addActionListener(e -> handleRegister());
        backButton.addActionListener(e -> handleBack());

        buttonPanel.add(registerButton);
        buttonPanel.add(backButton);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private void handleRegister() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());
        String nickname = nicknameField.getText().trim();
        String phone = phoneField.getText().trim();

        // 验证输入
        if (username.isEmpty() || password.isEmpty() || confirmPassword.isEmpty() || nickname.isEmpty() || phone.isEmpty()) {
            JOptionPane.showMessageDialog(this, "所有字段都必须填写！", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!password.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(this, "两次输入的密码不一致！", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 创建用户对象
        User user = new User();
        user.setUsername(username);
        user.setPassword(password);
        user.setNickname(nickname);
        user.setPhone(phone);
        user.setUserType(User.UserType.NORMAL);

        try {
            if (userService.register(user)) {
                JOptionPane.showMessageDialog(this, "注册成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
                handleBack();
            } else {
                JOptionPane.showMessageDialog(this, "注册失败！", "错误", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "注册失败：" + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleBack() {
        dispose();
        new LoginFrame().setVisible(true);
    }
} 