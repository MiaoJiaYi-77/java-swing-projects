package view;

import dao.UserDao;
import dao.impl.UserDaoImpl;
import entity.User;
import view.company.CompanyMainFrame;
import view.company.CompanyRegisterPanel;
import view.student.StudentMainFrame;
import view.teacher.TeacherMainFrame;
import entity.Company;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;

/**
 * 注册界面
 */
public class RegisterFrame extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JPasswordField confirmPasswordField;
    private JComboBox<String> roleComboBox;
    private JButton registerButton;
    private JButton backButton;
    private UserDao userDao = new UserDaoImpl();
    private JPanel mainPanel;
    private CardLayout cardLayout;
    
    // 面板名称常量
    private static final String REGISTER_PANEL = "REGISTER_PANEL";
    private static final String COMPANY_PANEL = "COMPANY_PANEL";

    public RegisterFrame() {
        // 设置窗口标题
        setTitle("学生实习信息管理系统 - 注册");
        // 设置窗口大小
        setSize(500, 400);
        // 设置窗口居中显示
        setLocationRelativeTo(null);
        // 设置关闭窗口时退出程序
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        // 设置窗口不可调整大小
        setResizable(false);

        // 创建主面板，使用CardLayout
        mainPanel = new JPanel();
        cardLayout = new CardLayout();
        mainPanel.setLayout(cardLayout);
        add(mainPanel);
        
        // 创建注册面板
        JPanel registerPanel = createRegisterPanel();
        mainPanel.add(registerPanel, REGISTER_PANEL);
        
        // 显示注册面板
        cardLayout.show(mainPanel, REGISTER_PANEL);
    }

    /**
     * 创建注册面板
     */
    private JPanel createRegisterPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(null);

        // 创建标题标签
        JLabel titleLabel = new JLabel("用户注册");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 20));
        titleLabel.setBounds(200, 20, 100, 30);
        panel.add(titleLabel);

        // 创建用户名标签和输入框
        JLabel usernameLabel = new JLabel("用户名:");
        usernameLabel.setBounds(100, 70, 80, 25);
        panel.add(usernameLabel);

        usernameField = new JTextField(20);
        usernameField.setBounds(190, 70, 200, 25);
        panel.add(usernameField);

        // 创建密码标签和输入框
        JLabel passwordLabel = new JLabel("密码:");
        passwordLabel.setBounds(100, 110, 80, 25);
        panel.add(passwordLabel);

        passwordField = new JPasswordField(20);
        passwordField.setBounds(190, 110, 200, 25);
        panel.add(passwordField);

        // 创建确认密码标签和输入框
        JLabel confirmPasswordLabel = new JLabel("确认密码:");
        confirmPasswordLabel.setBounds(100, 150, 80, 25);
        panel.add(confirmPasswordLabel);

        confirmPasswordField = new JPasswordField(20);
        confirmPasswordField.setBounds(190, 150, 200, 25);
        panel.add(confirmPasswordField);

        // 创建角色选择标签和下拉框
        JLabel roleLabel = new JLabel("角色:");
        roleLabel.setBounds(100, 190, 80, 25);
        panel.add(roleLabel);

        String[] roles = {"学生", "教师", "企业"};
        roleComboBox = new JComboBox<>(roles);
        roleComboBox.setBounds(190, 190, 200, 25);
        panel.add(roleComboBox);

        // 创建注册按钮
        registerButton = new JButton("注册");
        registerButton.setBounds(190, 240, 80, 25);
        panel.add(registerButton);

        // 创建返回按钮
        backButton = new JButton("返回");
        backButton.setBounds(290, 240, 80, 25);
        panel.add(backButton);

        // 添加注册按钮事件
        registerButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                register();
            }
        });

        // 添加返回按钮事件
        backButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                backToLogin();
            }
        });
        
        return panel;
    }

    /**
     * 注册方法
     */
    private void register() {
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());

        // 验证输入
        if (username.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            JOptionPane.showMessageDialog(this, "所有字段都必须填写", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!password.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(this, "两次输入的密码不一致", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 检查用户名是否已存在
        if (userDao.findByUsername(username) != null) {
            JOptionPane.showMessageDialog(this, "用户名已存在", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 获取选择的角色
        int roleIndex = roleComboBox.getSelectedIndex();
        int role = roleIndex + 1; // 1-学生 2-教师 3-企业

        // 创建用户对象
        User user = new User();
        user.setUsername(username);
        user.setPassword(password);
        user.setRole(role);

        // 保存用户
        int userId = userDao.add(user);
        if (userId > 0) {
            user.setId(userId);
            
            // 根据角色处理后续操作
            switch (role) {
                case 1: // 学生
                    JOptionPane.showMessageDialog(this, "注册成功", "提示", JOptionPane.INFORMATION_MESSAGE);
                    // 打开学生主界面
                    new StudentMainFrame(user).setVisible(true);
                    dispose();
                    break;
                case 2: // 教师
                    JOptionPane.showMessageDialog(this, "注册成功", "提示", JOptionPane.INFORMATION_MESSAGE);
                    // 打开教师主界面
                    new TeacherMainFrame(user).setVisible(true);
                    dispose();
                    break;
                case 3: // 企业
                    // 显示企业信息注册面板
                    showCompanyRegisterPanel(userId);
                    break;
                default:
                    JOptionPane.showMessageDialog(this, "未知的用户角色", "错误", JOptionPane.ERROR_MESSAGE);
            }
        } else {
            JOptionPane.showMessageDialog(this, "注册失败", "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    /**
     * 显示企业信息注册面板
     */
    private void showCompanyRegisterPanel(int userId) {
        // 创建企业注册面板
        CompanyRegisterPanel companyPanel = new CompanyRegisterPanel(userId, new CompanyRegisterPanel.CompanyRegisterCallback() {
            @Override
            public void onRegisterSuccess(Company company) {
                // 创建用户对象
                User user = userDao.findById(userId);
                if (user != null) {
                    // 打开企业主界面
                    new CompanyMainFrame(user).setVisible(true);
                    dispose();
                } else {
                    JOptionPane.showMessageDialog(RegisterFrame.this, "无法获取用户信息", "错误", JOptionPane.ERROR_MESSAGE);
                    backToLogin();
                }
            }

            @Override
            public void onRegisterCancel() {
                // 删除已创建的用户
                userDao.deleteById(userId);
                // 返回注册面板
                cardLayout.show(mainPanel, REGISTER_PANEL);
            }
        });
        
        // 添加企业注册面板到主面板
        mainPanel.add(companyPanel, COMPANY_PANEL);
        
        // 显示企业注册面板
        cardLayout.show(mainPanel, COMPANY_PANEL);
    }

    /**
     * 返回登录界面
     */
    private void backToLogin() {
        new LoginFrame().setVisible(true);
        dispose();
    }
} 