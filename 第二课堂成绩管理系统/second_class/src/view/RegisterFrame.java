package view;

import util.DatabaseUtil;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class RegisterFrame extends JFrame {
    private JTextField userIdField;
    private JTextField nameField;
    private JPasswordField passwordField;
    private JPasswordField confirmPasswordField;
    private JComboBox<String> roleCombo;
    private JTextField collegeField;
    private JTextField majorField;
    private JTextField classNameField;
    private JPanel studentFieldsPanel;
    
    private Color primaryColor = new Color(65, 105, 225);  // 蓝色
    private Color successColor = new Color(46, 139, 87);   // 绿色
    private Color dangerColor = new Color(220, 20, 60);    // 红色

    public RegisterFrame() {
        setTitle("第二课堂成绩管理系统 - 注册");
        setSize(400, 500);  // 增加窗口高度
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        
        initializeUI();
    }

    private void initializeUI() {
        // 创建主面板
        JPanel mainPanel = new JPanel(new BorderLayout());
        
        // 添加标题
        JLabel titleLabel = new JLabel("第二课堂成绩管理系统", SwingConstants.CENTER);
        titleLabel.setFont(new Font("宋体", Font.BOLD, 24));
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        // 创建表单面板
        JPanel formPanel = new JPanel(null);  // 使用绝对布局
        formPanel.setPreferredSize(new Dimension(400, 450));  // 增加表单面板高度

        // 用户ID
        JLabel userIdLabel = new JLabel("用户ID：", SwingConstants.RIGHT);
        userIdLabel.setBounds(50, 30, 60, 25);
        formPanel.add(userIdLabel);
        
        userIdField = new JTextField();
        userIdField.setBounds(120, 30, 165, 25);
        formPanel.add(userIdField);

        // 姓名
        JLabel nameLabel = new JLabel("姓名：", SwingConstants.RIGHT);
        nameLabel.setBounds(50, 70, 60, 25);
        formPanel.add(nameLabel);
        
        nameField = new JTextField();
        nameField.setBounds(120, 70, 165, 25);
        formPanel.add(nameField);

        // 密码
        JLabel passwordLabel = new JLabel("密码：", SwingConstants.RIGHT);
        passwordLabel.setBounds(50, 110, 60, 25);
        formPanel.add(passwordLabel);
        
        passwordField = new JPasswordField();
        passwordField.setBounds(120, 110, 165, 25);
        formPanel.add(passwordField);

        // 确认密码
        JLabel confirmLabel = new JLabel("确认密码：", SwingConstants.RIGHT);
        confirmLabel.setBounds(50, 150, 60, 25);
        formPanel.add(confirmLabel);
        
        confirmPasswordField = new JPasswordField();
        confirmPasswordField.setBounds(120, 150, 165, 25);
        formPanel.add(confirmPasswordField);

        // 角色
        JLabel roleLabel = new JLabel("角色：", SwingConstants.RIGHT);
        roleLabel.setBounds(50, 190, 60, 25);
        formPanel.add(roleLabel);
        
        roleCombo = new JComboBox<>(new String[]{"student", "admin"});
        roleCombo.setBounds(120, 190, 165, 25);
        formPanel.add(roleCombo);

        // 创建学生特有字段面板
        studentFieldsPanel = new JPanel(null);
        studentFieldsPanel.setBounds(0, 230, 400, 120);

        // 学院
        JLabel collegeLabel = new JLabel("学院：", SwingConstants.RIGHT);
        collegeLabel.setBounds(50, 0, 60, 25);
        studentFieldsPanel.add(collegeLabel);
        
        collegeField = new JTextField();
        collegeField.setBounds(120, 0, 165, 25);
        studentFieldsPanel.add(collegeField);

        // 专业
        JLabel majorLabel = new JLabel("专业：", SwingConstants.RIGHT);
        majorLabel.setBounds(50, 40, 60, 25);
        studentFieldsPanel.add(majorLabel);
        
        majorField = new JTextField();
        majorField.setBounds(120, 40, 165, 25);
        studentFieldsPanel.add(majorField);

        // 班级
        JLabel classLabel = new JLabel("班级：", SwingConstants.RIGHT);
        classLabel.setBounds(50, 80, 60, 25);
        studentFieldsPanel.add(classLabel);
        
        classNameField = new JTextField();
        classNameField.setBounds(120, 80, 165, 25);
        studentFieldsPanel.add(classNameField);

        formPanel.add(studentFieldsPanel);

        // 添加按钮
        JButton registerButton = new JButton("注册");
        registerButton.setBounds(120, 370, 80, 25);
        formPanel.add(registerButton);

        JButton backToLoginButton = new JButton("返回登录");
        backToLoginButton.setBounds(205, 370, 80, 25);
        formPanel.add(backToLoginButton);

        mainPanel.add(formPanel, BorderLayout.CENTER);

        // 添加角色选择事件
        roleCombo.addActionListener(e -> {
            String selectedRole = (String) roleCombo.getSelectedItem();
            studentFieldsPanel.setVisible("student".equals(selectedRole));
        });

        // 添加注册按钮事件
        registerButton.addActionListener(e -> register());

        // 添加返回登录按钮事件
        backToLoginButton.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });

        // 设置内容面板
        setContentPane(mainPanel);

        // 初始化显示学生字段
        roleCombo.setSelectedItem("student");
    }

    private void register() {
        // 获取输入值
        String userId = userIdField.getText().trim();
        String name = nameField.getText().trim();
        String password = new String(passwordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());
        String role = (String) roleCombo.getSelectedItem();
        String college = collegeField.getText().trim();
        String major = majorField.getText().trim();
        String className = classNameField.getText().trim();

        // 验证输入
        if (userId.isEmpty() || name.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请填写必要信息！", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!password.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(this, "两次输入的密码不一致！", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 检查用户ID是否已存在
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement checkStmt = conn.prepareStatement("SELECT user_id FROM users WHERE user_id = ?")) {
            
            checkStmt.setString(1, userId);
            ResultSet rs = checkStmt.executeQuery();
            
            if (rs.next()) {
                JOptionPane.showMessageDialog(this, "该用户ID已被注册！", "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "检查用户ID时发生错误：" + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 执行注册
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                     "INSERT INTO users (user_id, name, password, role, college, major, class_name) VALUES (?, ?, ?, ?, ?, ?, ?)")) {
            
            stmt.setString(1, userId);
            stmt.setString(2, name);
            stmt.setString(3, password);
            stmt.setString(4, role);
            stmt.setString(5, "student".equals(role) ? college : null);
            stmt.setString(6, "student".equals(role) ? major : null);
            stmt.setString(7, "student".equals(role) ? className : null);
            
            stmt.executeUpdate();
            
            JOptionPane.showMessageDialog(this, "注册成功！", "提示", JOptionPane.INFORMATION_MESSAGE);
            dispose();
            new LoginFrame().setVisible(true);
            
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "注册失败：" + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
} 