package view;

import model.User;
import service.UserService;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class LoginFrame extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JComboBox<String> roleComboBox;
    private UserService userService;
    
    public LoginFrame() {
        userService = new UserService();
        
        setTitle("创新学分认证系统 - 登录");
        setSize(400, 300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        
        // 创建主面板
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(Color.WHITE);
        
        // 创建标题面板
        JPanel titlePanel = new JPanel();
        titlePanel.setBackground(Color.WHITE);
        JLabel titleLabel = new JLabel("创新学分认证系统");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 24));
        titlePanel.add(titleLabel);
        
        // 创建登录表单面板
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        
        // 用户名
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("用户名："), gbc);
        gbc.gridx = 1;
        usernameField = new JTextField(20);
        formPanel.add(usernameField, gbc);
        
        // 密码
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("密码："), gbc);
        gbc.gridx = 1;
        passwordField = new JPasswordField(20);
        formPanel.add(passwordField, gbc);
        
        // 角色选择
        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("角色："), gbc);
        gbc.gridx = 1;
        roleComboBox = new JComboBox<>(new String[]{"学生", "教师", "管理员"});
        formPanel.add(roleComboBox, gbc);
        
        // 创建按钮面板
        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(Color.WHITE);
        JButton loginButton = new JButton("登录");
        JButton resetButton = new JButton("重置");
        buttonPanel.add(loginButton);
        buttonPanel.add(Box.createHorizontalStrut(20));
        buttonPanel.add(resetButton);
        
        // 添加登录按钮事件
        loginButton.addActionListener(e -> {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword());
            String selectedRole = roleComboBox.getSelectedItem().toString();
            
            // 验证输入
            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this, "用户名和密码不能为空！", "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // 转换角色为数据库中的值
            String role = "";
            switch (selectedRole) {
                case "学生":
                    role = "student";
                    break;
                case "教师":
                    role = "teacher";
                    break;
                case "管理员":
                    role = "admin";
                    break;
            }
            
            // 调用服务进行登录验证
            User user = userService.login(username, password);
            
            if (user != null && user.getRole().equals(role)) {
                // 登录成功，打开相应的主界面
                this.dispose(); // 关闭登录窗口
                
                switch (role) {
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
            } else {
                JOptionPane.showMessageDialog(this, 
                    "登录失败！请检查用户名、密码和角色是否正确。", 
                    "错误", 
                    JOptionPane.ERROR_MESSAGE);
            }
        });
        
        // 添加重置按钮事件
        resetButton.addActionListener(e -> {
            usernameField.setText("");
            passwordField.setText("");
            roleComboBox.setSelectedIndex(0);
        });
        
        // 布局
        mainPanel.add(titlePanel, BorderLayout.NORTH);
        mainPanel.add(formPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        // 设置内容面板
        setContentPane(mainPanel);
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