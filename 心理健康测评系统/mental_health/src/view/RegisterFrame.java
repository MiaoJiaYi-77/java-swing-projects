package view;

import util.DatabaseUtil;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;

public class RegisterFrame extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JTextField realNameField;
    private JTextField ageField;
    private JComboBox<String> genderComboBox;
    private JTextField idCardField;
    private JTextField phoneField;
    private JTextField emailField;
    private JTextField idCardPhotoField;

    public RegisterFrame() {
        setTitle("心理健康测评系统 - 用户注册");
        setSize(500, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // 创建主面板，使用GridBagLayout
        JPanel mainPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // 添加标题
        JLabel titleLabel = new JLabel("用户注册", SwingConstants.CENTER);
        titleLabel.setFont(new Font("宋体", Font.BOLD, 24));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        mainPanel.add(titleLabel, gbc);

        // 重置gridwidth
        gbc.gridwidth = 1;

        // 添加各个输入字段
        int row = 1;
        
        // 用户名
        addField(mainPanel, gbc, row++, "用户名:", usernameField = new JTextField(20));
        
        // 密码
        addField(mainPanel, gbc, row++, "密码:", passwordField = new JPasswordField(20));
        
        // 真实姓名
        addField(mainPanel, gbc, row++, "真实姓名:", realNameField = new JTextField(20));
        
        // 年龄
        addField(mainPanel, gbc, row++, "年龄:", ageField = new JTextField(20));
        
        // 性别
        gbc.gridx = 0;
        gbc.gridy = row;
        mainPanel.add(new JLabel("性别:"), gbc);
        String[] genders = {"男", "女"};
        genderComboBox = new JComboBox<>(genders);
        gbc.gridx = 1;
        mainPanel.add(genderComboBox, gbc);
        row++;
        
        // 身份证号
        addField(mainPanel, gbc, row++, "身份证号:", idCardField = new JTextField(20));
        
        // 身份证照片路径
        addField(mainPanel, gbc, row++, "身份证照片:", idCardPhotoField = new JTextField(20));
        
        // 手机号码
        addField(mainPanel, gbc, row++, "手机号码:", phoneField = new JTextField(20));
        
        // 电子邮箱
        addField(mainPanel, gbc, row++, "电子邮箱:", emailField = new JTextField(20));

        // 按钮面板
        JPanel buttonPanel = new JPanel();
        JButton registerButton = new JButton("注册");
        JButton backButton = new JButton("返回登录");

        registerButton.addActionListener(e -> handleRegister());
        backButton.addActionListener(e -> backToLogin());

        buttonPanel.add(registerButton);
        buttonPanel.add(backButton);

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        mainPanel.add(buttonPanel, gbc);

        // 添加滚动面板
        JScrollPane scrollPane = new JScrollPane(mainPanel);
        add(scrollPane);
    }

    private void addField(JPanel panel, GridBagConstraints gbc, int row, String label, JTextField field) {
        gbc.gridx = 0;
        gbc.gridy = row;
        panel.add(new JLabel(label), gbc);
        gbc.gridx = 1;
        panel.add(field, gbc);
    }

    private void handleRegister() {
        // 获取输入的值
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());
        String realName = realNameField.getText();
        String age = ageField.getText();
        String gender = (String) genderComboBox.getSelectedItem();
        String idCard = idCardField.getText();
        String idCardPhoto = idCardPhotoField.getText();
        String phone = phoneField.getText();
        String email = emailField.getText();

        // 简单的输入验证
        if (username.isEmpty() || password.isEmpty() || realName.isEmpty() || age.isEmpty() ||
            idCard.isEmpty() || idCardPhoto.isEmpty() || phone.isEmpty() || email.isEmpty()) {
            JOptionPane.showMessageDialog(this, "所有字段都必须填写！");
            return;
        }

        try {
            int ageNum = Integer.parseInt(age);
            if (ageNum <= 0 || ageNum > 120) {
                JOptionPane.showMessageDialog(this, "请输入有效的年龄！");
                return;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "年龄必须是数字！");
            return;
        }

        // 执行注册
        try (Connection conn = DatabaseUtil.getConnection()) {
            String sql = "INSERT INTO users (username, password, real_name, age, gender, id_card, id_card_photo, phone, email) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
            
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, username);
                pstmt.setString(2, password);
                pstmt.setString(3, realName);
                pstmt.setInt(4, Integer.parseInt(age));
                pstmt.setString(5, gender);
                pstmt.setString(6, idCard);
                pstmt.setString(7, idCardPhoto);
                pstmt.setString(8, phone);
                pstmt.setString(9, email);
                
                pstmt.executeUpdate();
                JOptionPane.showMessageDialog(this, "注册成功！");
                backToLogin();
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "注册失败：" + e.getMessage());
            e.printStackTrace();
        }
    }

    private void backToLogin() {
        new LoginFrame().setVisible(true);
        this.dispose();
    }
} 