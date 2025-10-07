package com.edu.moral.ui;

import com.edu.moral.dao.UserDao;
import com.edu.moral.dao.impl.UserDaoImpl;
import com.edu.moral.model.User;
import com.edu.moral.ui.admin.AdminMainFrame;
import com.edu.moral.ui.student.StudentMainFrame;
import com.edu.moral.ui.teacher.TeacherMainFrame;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class LoginFrame extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private UserDao userDao;

    public LoginFrame() {
        userDao = new UserDaoImpl();
        initComponents();
    }

    private void initComponents() {
        setTitle("德育学分管理系统 - 登录");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(400, 300);
        setLocationRelativeTo(null);
        setResizable(false);

        // 创建主面板
        JPanel mainPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);

        // 标题标签
        JLabel titleLabel = new JLabel("德育学分管理系统");
        titleLabel.setFont(new Font("宋体", Font.BOLD, 24));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(20, 5, 30, 5);
        mainPanel.add(titleLabel, gbc);

        // 用户名标签和文本框
        gbc.gridwidth = 1;
        gbc.gridy = 1;
        gbc.anchor = GridBagConstraints.EAST;
        gbc.insets = new Insets(5, 5, 5, 5);
        mainPanel.add(new JLabel("用户名："), gbc);

        usernameField = new JTextField(15);
        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.WEST;
        mainPanel.add(usernameField, gbc);

        // 密码标签和文本框
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.anchor = GridBagConstraints.EAST;
        mainPanel.add(new JLabel("密码："), gbc);

        passwordField = new JPasswordField(15);
        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.WEST;
        mainPanel.add(passwordField, gbc);

        // 登录按钮
        JButton loginButton = new JButton("登录");
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(20, 5, 5, 5);
        mainPanel.add(loginButton, gbc);

        // 添加登录按钮事件监听器
        loginButton.addActionListener(e -> handleLogin());

        // 设置回车键触发登录
        getRootPane().setDefaultButton(loginButton);

        // 添加主面板到窗口
        add(mainPanel);
    }

    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "用户名和密码不能为空！", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            User user = userDao.findByUsername(username);
            if (user != null && user.getPassword().equals(password)) {
                // 登录成功，打开相应的主界面
                openMainFrame(user);
                dispose(); // 关闭登录窗口
            } else {
                JOptionPane.showMessageDialog(this, "用户名或密码错误！", "错误", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "数据库连接错误：" + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }

    private void openMainFrame(User user) {
        SwingUtilities.invokeLater(() -> {
            JFrame mainFrame = null;
            switch (user.getRole()) {
                case "ADMIN":
                    mainFrame = new AdminMainFrame(user);
                    break;
                case "TEACHER":
                    mainFrame = new TeacherMainFrame(user);
                    break;
                case "STUDENT":
                    mainFrame = new StudentMainFrame(user);
                    break;
            }
            if (mainFrame != null) {
                mainFrame.setVisible(true);
            }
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