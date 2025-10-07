package view;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import utils.DatabaseConnection;
import java.sql.*;

public class LoginFrame extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JComboBox<String> roleComboBox;
    private static final String[] roleValues = {"student", "teacher", "admin"};
    private static final String[] roleLabels = {"学生", "教师", "管理员"};
    
    public LoginFrame() {
        // 设置窗口标题和基本属性
        setTitle("教育学分管理系统 - 登录");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(400, 300);
        setLocationRelativeTo(null);
        
        // 使用蓝白配色
        Color backgroundColor = new Color(240, 248, 255);
        Color buttonColor = new Color(70, 130, 180);
        
        // 创建主面板
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout());
        mainPanel.setBackground(backgroundColor);
        
        // 创建标题面板
        JPanel titlePanel = new JPanel();
        titlePanel.setBackground(backgroundColor);
        JLabel titleLabel = new JLabel("教育学分管理系统");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 24));
        titlePanel.add(titleLabel);
        
        // 创建输入面板
        JPanel inputPanel = new JPanel();
        inputPanel.setLayout(new GridBagLayout());
        inputPanel.setBackground(backgroundColor);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        
        // 用户名输入
        JLabel usernameLabel = new JLabel("用户名：");
        usernameField = new JTextField(20);
        gbc.gridx = 0; gbc.gridy = 0;
        inputPanel.add(usernameLabel, gbc);
        gbc.gridx = 1;
        inputPanel.add(usernameField, gbc);
        
        // 密码输入
        JLabel passwordLabel = new JLabel("密码：");
        passwordField = new JPasswordField(20);
        gbc.gridx = 0; gbc.gridy = 1;
        inputPanel.add(passwordLabel, gbc);
        gbc.gridx = 1;
        inputPanel.add(passwordField, gbc);
        
        // 角色选择
        JLabel roleLabel = new JLabel("角色：");
        roleComboBox = new JComboBox<>(roleLabels);
        gbc.gridx = 0; gbc.gridy = 2;
        inputPanel.add(roleLabel, gbc);
        gbc.gridx = 1;
        inputPanel.add(roleComboBox, gbc);
        
        // 创建按钮面板
        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(backgroundColor);
        
        JButton loginButton = new JButton("登录");
        loginButton.setBackground(buttonColor);
        loginButton.setForeground(Color.BLACK);
        loginButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                login();
            }
        });
        
        buttonPanel.add(loginButton);
        
        // 添加所有面板到主面板
        mainPanel.add(titlePanel, BorderLayout.NORTH);
        mainPanel.add(inputPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        // 添加主面板到窗口
        add(mainPanel);
    }
    
    private void login() {
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());
        int selectedIndex = roleComboBox.getSelectedIndex();
        String role = roleValues[selectedIndex];
        
        try {
            Connection conn = DatabaseConnection.getConnection();
            String sql = "SELECT * FROM users WHERE username = ? AND password = ? AND role = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            pstmt.setString(3, role);
            
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                JOptionPane.showMessageDialog(this, "登录成功！");
                openMainFrame(role, rs.getInt("id"));
                this.dispose();
            } else {
                JOptionPane.showMessageDialog(this, "用户名或密码错误！", "错误", JOptionPane.ERROR_MESSAGE);
            }
            
            rs.close();
            pstmt.close();
            conn.close();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "数据库连接错误：" + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void openMainFrame(String role, int userId) {
        switch (role) {
            case "student":
                new StudentMainFrame(userId).setVisible(true);
                break;
            case "teacher":
                new TeacherMainFrame(userId).setVisible(true);
                break;
            case "admin":
                new AdminMainFrame(userId).setVisible(true);
                break;
        }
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