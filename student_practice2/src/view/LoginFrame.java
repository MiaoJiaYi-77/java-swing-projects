package view;

import dao.UserDao;
import dao.impl.UserDaoImpl;
import entity.User;
import view.admin.AdminMainFrame;
import view.company.CompanyMainFrame;
import view.student.StudentMainFrame;
import view.teacher.TeacherMainFrame;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * 登录界面
 */
public class LoginFrame extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JButton registerButton;
    private UserDao userDao = new UserDaoImpl();

    public LoginFrame() {
        // 设置窗口标题
        setTitle("学生实习信息管理系统 - 登录");
        // 设置窗口大小
        setSize(400, 300);
        // 设置窗口居中显示
        setLocationRelativeTo(null);
        // 设置关闭窗口时退出程序
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        // 设置窗口不可调整大小
        setResizable(false);

        // 创建面板
        JPanel panel = new JPanel();
        // 设置布局为null，手动设置组件位置
        panel.setLayout(null);
        // 添加面板到窗口
        add(panel);

        // 创建标题标签
        JLabel titleLabel = new JLabel("学生实习信息管理系统");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 20));
        titleLabel.setBounds(100, 20, 200, 30);
        panel.add(titleLabel);

        // 创建用户名标签
        JLabel usernameLabel = new JLabel("用户名:");
        usernameLabel.setBounds(50, 80, 80, 25);
        panel.add(usernameLabel);

        // 创建用户名输入框
        usernameField = new JTextField(20);
        usernameField.setBounds(140, 80, 200, 25);
        panel.add(usernameField);

        // 创建密码标签
        JLabel passwordLabel = new JLabel("密码:");
        passwordLabel.setBounds(50, 120, 80, 25);
        panel.add(passwordLabel);

        // 创建密码输入框
        passwordField = new JPasswordField(20);
        passwordField.setBounds(140, 120, 200, 25);
        panel.add(passwordField);

        // 创建登录按钮
        loginButton = new JButton("登录");
        loginButton.setBounds(140, 170, 80, 25);
        panel.add(loginButton);

        // 创建注册按钮
        registerButton = new JButton("注册");
        registerButton.setBounds(240, 170, 80, 25);
        panel.add(registerButton);

        // 添加登录按钮事件
        loginButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                login();
            }
        });

        // 添加注册按钮事件
        registerButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                openRegisterFrame();
            }
        });
    }

    /**
     * 登录方法
     */
    private void login() {
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "用户名和密码不能为空", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }

        User user = userDao.login(username, password);
        if (user == null) {
            JOptionPane.showMessageDialog(this, "用户名或密码错误", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 根据用户角色打开不同的主界面
        switch (user.getRole()) {
            case 1: // 学生
                new StudentMainFrame(user).setVisible(true);
                break;
            case 2: // 教师
                new TeacherMainFrame(user).setVisible(true);
                break;
            case 3: // 企业
                new CompanyMainFrame(user).setVisible(true);
                break;
            case 4: // 管理员
                new AdminMainFrame(user).setVisible(true);
                break;
            default:
                JOptionPane.showMessageDialog(this, "未知的用户角色", "错误", JOptionPane.ERROR_MESSAGE);
                return;
        }

        // 关闭登录窗口
        dispose();
    }

    /**
     * 打开注册窗口
     */
    private void openRegisterFrame() {
        new RegisterFrame().setVisible(true);
        dispose();
    }

    /**
     * 主方法
     */
    public static void main(String[] args) {
        // 设置Swing的外观为系统外观
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        // 创建登录窗口并显示
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new LoginFrame().setVisible(true);
            }
        });
    }
} 