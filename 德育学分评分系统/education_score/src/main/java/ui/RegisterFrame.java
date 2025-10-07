package main.java.ui;

import main.java.utils.DatabaseUtil;

import javax.swing.*;
import java.awt.*;
import java.sql.*;


public class RegisterFrame extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JPasswordField confirmPasswordField;
    private JTextField realNameField;
    private JTextField studentIdField;
    private JTextField emailField;
    private JTextField phoneField;
    private JComboBox<String> classComboBox;

    public RegisterFrame() {
        setTitle("软件学院德育评分系统 - 注册");
        setSize(500, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // 创建主面板
        JPanel mainPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // 标题
        JLabel titleLabel = new JLabel("新用户注册");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 24));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        mainPanel.add(titleLabel, gbc);

        // 用户名
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        mainPanel.add(new JLabel("用户名:"), gbc);
        
        usernameField = new JTextField(20);
        gbc.gridx = 1;
        mainPanel.add(usernameField, gbc);

        // 密码
        gbc.gridx = 0;
        gbc.gridy = 2;
        mainPanel.add(new JLabel("密码:"), gbc);
        
        passwordField = new JPasswordField(20);
        gbc.gridx = 1;
        mainPanel.add(passwordField, gbc);

        // 确认密码
        gbc.gridx = 0;
        gbc.gridy = 3;
        mainPanel.add(new JLabel("确认密码:"), gbc);
        
        confirmPasswordField = new JPasswordField(20);
        gbc.gridx = 1;
        mainPanel.add(confirmPasswordField, gbc);

        // 真实姓名
        gbc.gridx = 0;
        gbc.gridy = 4;
        mainPanel.add(new JLabel("真实姓名:"), gbc);
        
        realNameField = new JTextField(20);
        gbc.gridx = 1;
        mainPanel.add(realNameField, gbc);

        // 学号
        gbc.gridx = 0;
        gbc.gridy = 5;
        mainPanel.add(new JLabel("学号:"), gbc);
        
        studentIdField = new JTextField(20);
        gbc.gridx = 1;
        mainPanel.add(studentIdField, gbc);

        // 班级
        gbc.gridx = 0;
        gbc.gridy = 6;
        mainPanel.add(new JLabel("班级:"), gbc);
        
        classComboBox = new JComboBox<>();
        loadClasses();
        gbc.gridx = 1;
        mainPanel.add(classComboBox, gbc);

        // 邮箱
        gbc.gridx = 0;
        gbc.gridy = 7;
        mainPanel.add(new JLabel("邮箱:"), gbc);
        
        emailField = new JTextField(20);
        gbc.gridx = 1;
        mainPanel.add(emailField, gbc);

        // 电话
        gbc.gridx = 0;
        gbc.gridy = 8;
        mainPanel.add(new JLabel("电话:"), gbc);
        
        phoneField = new JTextField(20);
        gbc.gridx = 1;
        mainPanel.add(phoneField, gbc);

        // 按钮面板
        JPanel buttonPanel = new JPanel();
        JButton registerButton = new JButton("注册");
        JButton backButton = new JButton("返回登录");

        buttonPanel.add(registerButton);
        buttonPanel.add(backButton);

        gbc.gridx = 0;
        gbc.gridy = 9;
        gbc.gridwidth = 2;
        mainPanel.add(buttonPanel, gbc);

        // 注册按钮事件
        registerButton.addActionListener(e -> {
            if (validateFields()) {
                try {
                    registerUser();
                    JOptionPane.showMessageDialog(this, "注册成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
                    new LoginFrame().setVisible(true);
                    dispose();
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(this, "注册失败：" + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        // 返回按钮事件
        backButton.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            dispose();
        });

        add(mainPanel);
    }

    private void loadClasses() {
        try (Connection conn = DatabaseUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT class_name FROM classes")) {
            
            while (rs.next()) {
                classComboBox.addItem(rs.getString("class_name"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载班级信息失败：" + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private boolean validateFields() {
        if (usernameField.getText().isEmpty() || 
            new String(passwordField.getPassword()).isEmpty() ||
            new String(confirmPasswordField.getPassword()).isEmpty() ||
            realNameField.getText().isEmpty() ||
            studentIdField.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "请填写所有必填字段！", "错误", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        if (!new String(passwordField.getPassword()).equals(new String(confirmPasswordField.getPassword()))) {
            JOptionPane.showMessageDialog(this, "两次输入的密码不一致！", "错误", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        return true;
    }

    private void registerUser() throws SQLException {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseUtil.getConnection();
            conn.setAutoCommit(false);

            // 获取班级ID
            String selectedClass = (String) classComboBox.getSelectedItem();
            int classId = 0;
            
            String classQuery = "SELECT class_id FROM classes WHERE class_name = ?";
            stmt = conn.prepareStatement(classQuery);
            stmt.setString(1, selectedClass);
            rs = stmt.executeQuery();
            if (rs.next()) {
                classId = rs.getInt("class_id");
            }

            // 插入用户信息
            String insertUser = "INSERT INTO users (username, password, real_name, student_id, class_id, email, phone) VALUES (?, ?, ?, ?, ?, ?, ?)";
            stmt = conn.prepareStatement(insertUser, Statement.RETURN_GENERATED_KEYS);
            stmt.setString(1, usernameField.getText());
            stmt.setString(2, new String(passwordField.getPassword()));
            stmt.setString(3, realNameField.getText());
            stmt.setString(4, studentIdField.getText());
            stmt.setInt(5, classId);
            stmt.setString(6, emailField.getText());
            stmt.setString(7, phoneField.getText());
            stmt.executeUpdate();

            // 获取新插入用户的ID
            rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                int userId = rs.getInt(1);
                
                // 为新用户分配学生角色
                String insertRole = "INSERT INTO user_roles (user_id, role_id) SELECT ?, role_id FROM roles WHERE role_name = 'student'";
                stmt = conn.prepareStatement(insertRole);
                stmt.setInt(1, userId);
                stmt.executeUpdate();
            }

            conn.commit();
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            throw e;
        } finally {
            DatabaseUtil.closeResources(conn, stmt, rs);
        }
    }
} 