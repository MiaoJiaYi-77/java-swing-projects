package ui;

import dao.UserDao;
import dao.impl.UserDaoImpl;
import entity.User;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;

public class LoginFrame extends JFrame {
    private static final Color PRIMARY_COLOR = new Color(51, 122, 183);
    private static final Color SECONDARY_COLOR = new Color(108, 117, 125);
    private static final Color BACKGROUND_COLOR = new Color(248, 249, 250);
    private static final Font MAIN_FONT = new Font("Microsoft YaHei", Font.PLAIN, 16);
    private static final Font TITLE_FONT = new Font("Microsoft YaHei", Font.BOLD, 24);

    private JTextField usernameField;
    private JPasswordField passwordField;
    private UserDao userDao;

    public LoginFrame() {
        userDao = new UserDaoImpl();
        setupGlobalStyle();
        initComponents();
    }

    private void setupGlobalStyle() {
        UIManager.put("Panel.background", BACKGROUND_COLOR);
        UIManager.put("OptionPane.background", BACKGROUND_COLOR);
        UIManager.put("Button.font", MAIN_FONT);
        UIManager.put("Label.font", MAIN_FONT);
        UIManager.put("TextField.font", MAIN_FONT);
        UIManager.put("PasswordField.font", MAIN_FONT);
        UIManager.put("TextField.background", Color.WHITE);
        UIManager.put("PasswordField.background", Color.WHITE);
        UIManager.put("TextField.caretForeground", Color.BLACK);
        UIManager.put("PasswordField.caretForeground", Color.BLACK);
        UIManager.put("Button.background", PRIMARY_COLOR);
        UIManager.put("Button.foreground", Color.BLACK);
        UIManager.put("Button.select", PRIMARY_COLOR.darker());
        UIManager.put("Button.focus", new Color(0, 0, 0, 0));
        UIManager.put("OptionPane.buttonFont", MAIN_FONT);
        UIManager.put("OptionPane.buttonForeground", Color.BLACK);
    }

    private void initComponents() {
        setTitle("创新学分认证系统 - 登录");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(420, 320);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BACKGROUND_COLOR);

        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(BACKGROUND_COLOR);
        mainPanel.setBorder(new EmptyBorder(20, 40, 20, 40));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;

        // 标题
        JLabel titleLabel = new JLabel("创新学分认证系统");
        titleLabel.setFont(TITLE_FONT);
        titleLabel.setForeground(PRIMARY_COLOR);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        mainPanel.add(titleLabel, gbc);

        // 用户名标签
        JLabel usernameLabel = new JLabel("用户名：");
        usernameLabel.setFont(MAIN_FONT);
        gbc.gridy = 1;
        gbc.gridx = 0;
        gbc.gridwidth = 1;
        gbc.anchor = GridBagConstraints.EAST;
        mainPanel.add(usernameLabel, gbc);

        // 用户名输入框
        usernameField = new JTextField();
        styleTextField(usernameField);
        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;
        mainPanel.add(usernameField, gbc);

        // 密码标签
        JLabel passwordLabel = new JLabel("密码：");
        passwordLabel.setFont(MAIN_FONT);
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0;
        gbc.anchor = GridBagConstraints.EAST;
        gbc.fill = GridBagConstraints.NONE;
        mainPanel.add(passwordLabel, gbc);

        // 密码输入框
        passwordField = new JPasswordField();
        styleTextField(passwordField);
        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;
        mainPanel.add(passwordField, gbc);

        // 登录按钮
        JButton loginButton = createStyledButton("登录");
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.fill = GridBagConstraints.NONE;
        gbc.insets = new Insets(20, 10, 10, 10);
        mainPanel.add(loginButton, gbc);

        // 登录按钮事件
        loginButton.addActionListener(e -> {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword());

            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(LoginFrame.this,
                        "用户名和密码不能为空！",
                        "错误",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            User user = userDao.login(username, password);
            if (user != null) {
                switch (user.getRole()) {
                    case "student":
                        new StudentMainFrame(user).setVisible(true);
                        break;
                    case "teacher":
                        new TeacherMainFrame(user).setVisible(true);
                        break;
                    case "admin":
                        new AdminMainFrame(user).setVisible(true);
                        break;
                }
                dispose(); // 关闭登录窗口
            } else {
                JOptionPane.showMessageDialog(LoginFrame.this,
                        "用户名或密码错误！",
                        "错误",
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        setContentPane(mainPanel);
    }

    private void styleTextField(JTextField field) {
        field.setFont(MAIN_FONT);
        field.setBackground(Color.WHITE);
        field.setForeground(Color.BLACK);
        field.setPreferredSize(new Dimension(200, 36));
        field.setMinimumSize(new Dimension(200, 36));
        field.setBorder(new LineBorder(new Color(200, 200, 200), 1, true));
        field.setCaretColor(Color.BLACK);
    }

    private JButton createStyledButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(PRIMARY_COLOR);
        button.setForeground(Color.BLACK);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setFont(MAIN_FONT);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
