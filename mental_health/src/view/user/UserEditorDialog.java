package view.user;

import util.DatabaseUtil;
import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.io.File;

public class UserEditorDialog extends JDialog {
    private UserManagementFrame parent;
    private int userId;
    private JTextField usernameField;
    private JTextField realNameField;
    private JTextField idCardField;
    private JTextField phoneField;
    private JTextField emailField;
    private JTextField ageField;
    private JComboBox<String> genderComboBox;
    private JPasswordField passwordField;
    private JComboBox<String> statusComboBox;
    private JTextField idCardPhotoPathField;
    private JButton uploadButton;
    private String selectedPhotoPath = "";

    public UserEditorDialog(UserManagementFrame parent, int userId) {
        super(parent, userId == -1 ? "添加用户" : "编辑用户", true);
        this.parent = parent;
        this.userId = userId;
        
        setSize(400, 600);
        setLocationRelativeTo(parent);
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        // 创建主面板
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 创建表单面板
        JPanel formPanel = createFormPanel();
        mainPanel.add(new JScrollPane(formPanel), BorderLayout.CENTER);

        // 创建按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton saveButton = new JButton("保存");
        JButton cancelButton = new JButton("取消");

        saveButton.addActionListener(e -> saveUser());
        cancelButton.addActionListener(e -> dispose());

        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);

        if (userId != -1) {
            loadUser();
        }
    }

    private JPanel createFormPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // 用户名
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("用户名："), gbc);
        gbc.gridx = 1; gbc.gridy = 0;
        usernameField = new JTextField(20);
        panel.add(usernameField, gbc);

        // 真实姓名
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("真实姓名："), gbc);
        gbc.gridx = 1; gbc.gridy = 1;
        realNameField = new JTextField(20);
        panel.add(realNameField, gbc);

        // 身份证号
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("身份证号："), gbc);
        gbc.gridx = 1; gbc.gridy = 2;
        idCardField = new JTextField(20);
        panel.add(idCardField, gbc);

        // 年龄
        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(new JLabel("年龄："), gbc);
        gbc.gridx = 1; gbc.gridy = 3;
        ageField = new JTextField(20);
        panel.add(ageField, gbc);

        // 性别
        gbc.gridx = 0; gbc.gridy = 4;
        panel.add(new JLabel("性别："), gbc);
        gbc.gridx = 1; gbc.gridy = 4;
        genderComboBox = new JComboBox<>(new String[]{"男", "女"});
        panel.add(genderComboBox, gbc);

        // 手机号码
        gbc.gridx = 0; gbc.gridy = 5;
        panel.add(new JLabel("手机号码："), gbc);
        gbc.gridx = 1; gbc.gridy = 5;
        phoneField = new JTextField(20);
        panel.add(phoneField, gbc);

        // 电子邮箱
        gbc.gridx = 0; gbc.gridy = 6;
        panel.add(new JLabel("电子邮箱："), gbc);
        gbc.gridx = 1; gbc.gridy = 6;
        emailField = new JTextField(20);
        panel.add(emailField, gbc);

        // 密码
        gbc.gridx = 0; gbc.gridy = 7;
        panel.add(new JLabel("密码："), gbc);
        gbc.gridx = 1; gbc.gridy = 7;
        passwordField = new JPasswordField(20);
        panel.add(passwordField, gbc);

        // 身份证照片
        gbc.gridx = 0; gbc.gridy = 8;
        panel.add(new JLabel("身份证照片："), gbc);
        gbc.gridx = 1; gbc.gridy = 8;
        JPanel photoPanel = new JPanel(new BorderLayout(5, 0));
        idCardPhotoPathField = new JTextField(15);
        idCardPhotoPathField.setEditable(false);
        uploadButton = new JButton("上传");
        uploadButton.addActionListener(e -> uploadPhoto());
        photoPanel.add(idCardPhotoPathField, BorderLayout.CENTER);
        photoPanel.add(uploadButton, BorderLayout.EAST);
        panel.add(photoPanel, gbc);

        // 状态
        gbc.gridx = 0; gbc.gridy = 9;
        panel.add(new JLabel("状态："), gbc);
        gbc.gridx = 1; gbc.gridy = 9;
        statusComboBox = new JComboBox<>(new String[]{"正常", "禁用", "封禁"});
        panel.add(statusComboBox, gbc);

        if (userId != -1) {
            // 编辑模式下用户名不可修改
            usernameField.setEnabled(false);
            // 编辑模式下密码为可选
            passwordField.setToolTipText("如果不修改密码请留空");
        } else {
            // 新建模式下密码必填
            passwordField.setToolTipText("请输入密码");
        }

        return panel;
    }

    private void uploadPhoto() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
        fileChooser.setFileFilter(new javax.swing.filechooser.FileFilter() {
            public boolean accept(java.io.File f) {
                return f.isDirectory() || f.getName().toLowerCase().endsWith(".jpg") 
                    || f.getName().toLowerCase().endsWith(".jpeg")
                    || f.getName().toLowerCase().endsWith(".png");
            }
            public String getDescription() {
                return "图片文件 (*.jpg, *.jpeg, *.png)";
            }
        });

        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            java.io.File selectedFile = fileChooser.getSelectedFile();
            selectedPhotoPath = selectedFile.getAbsolutePath();
            idCardPhotoPathField.setText(selectedFile.getName());
        }
    }

    private void loadUser() {
        try (Connection conn = DatabaseUtil.getConnection()) {
            String sql = "SELECT * FROM users WHERE user_id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, userId);
                ResultSet rs = pstmt.executeQuery();
                
                if (rs.next()) {
                    usernameField.setText(rs.getString("username"));
                    realNameField.setText(rs.getString("real_name"));
                    idCardField.setText(rs.getString("id_card"));
                    ageField.setText(String.valueOf(rs.getInt("age")));
                    genderComboBox.setSelectedItem(rs.getString("gender"));
                    phoneField.setText(rs.getString("phone"));
                    emailField.setText(rs.getString("email"));
                    String status = rs.getString("status");
                    statusComboBox.setSelectedItem(
                        "active".equals(status) ? "正常" :
                        "inactive".equals(status) ? "禁用" : "封禁"
                    );
                    selectedPhotoPath = rs.getString("id_card_photo");
                    idCardPhotoPathField.setText(selectedPhotoPath.substring(selectedPhotoPath.lastIndexOf(File.separator) + 1));
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "加载用户信息失败：" + e.getMessage());
            e.printStackTrace();
        }
    }

    private void saveUser() {
        String username = usernameField.getText().trim();
        String realName = realNameField.getText().trim();
        String idCard = idCardField.getText().trim();
        String phone = phoneField.getText().trim();
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();
        String statusDisplay = (String) statusComboBox.getSelectedItem();
        String status = 
            "正常".equals(statusDisplay) ? "active" :
            "禁用".equals(statusDisplay) ? "inactive" : "blocked";
        String gender = (String) genderComboBox.getSelectedItem();
        
        // Validate age
        int age;
        try {
            age = Integer.parseInt(ageField.getText().trim());
            if (age <= 0 || age > 150) {
                JOptionPane.showMessageDialog(this, "请输入有效的年龄");
                return;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "年龄必须是数字");
            return;
        }

        if (username.isEmpty() || realName.isEmpty() || idCard.isEmpty() || phone.isEmpty() || email.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请填写所有必填字段");
            return;
        }

        if (userId == -1 && password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请输入密码");
            return;
        }

        if (userId == -1 && selectedPhotoPath.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请上传身份证照片");
            return;
        }

        try (Connection conn = DatabaseUtil.getConnection()) {
            if (userId == -1) {
                // 检查用户名是否已存在
                String checkSql = "SELECT COUNT(*) FROM users WHERE username = ?";
                try (PreparedStatement pstmt = conn.prepareStatement(checkSql)) {
                    pstmt.setString(1, username);
                    ResultSet rs = pstmt.executeQuery();
                    if (rs.next() && rs.getInt(1) > 0) {
                        JOptionPane.showMessageDialog(this, "用户名已存在");
                        return;
                    }
                }

                // 新建用户
                String sql = "INSERT INTO users (username, password, real_name, id_card, age, gender, " +
                            "phone, email, status, id_card_photo) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
                
                try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                    pstmt.setString(1, username);
                    pstmt.setString(2, password);
                    pstmt.setString(3, realName);
                    pstmt.setString(4, idCard);
                    pstmt.setInt(5, age);
                    pstmt.setString(6, gender);
                    pstmt.setString(7, phone);
                    pstmt.setString(8, email);
                    pstmt.setString(9, status);
                    pstmt.setString(10, selectedPhotoPath);
                    pstmt.executeUpdate();
                }
            } else {
                // 更新用户
                StringBuilder sql = new StringBuilder(
                    "UPDATE users SET real_name = ?, id_card = ?, age = ?, gender = ?, " +
                    "phone = ?, email = ?, status = ?"
                );
                
                if (!selectedPhotoPath.isEmpty()) {
                    sql.append(", id_card_photo = ?");
                }
                if (!password.isEmpty()) {
                    sql.append(", password = ?");
                }
                sql.append(" WHERE user_id = ?");
                
                try (PreparedStatement pstmt = conn.prepareStatement(sql.toString())) {
                    int paramIndex = 1;
                    pstmt.setString(paramIndex++, realName);
                    pstmt.setString(paramIndex++, idCard);
                    pstmt.setInt(paramIndex++, age);
                    pstmt.setString(paramIndex++, gender);
                    pstmt.setString(paramIndex++, phone);
                    pstmt.setString(paramIndex++, email);
                    pstmt.setString(paramIndex++, status);
                    if (!selectedPhotoPath.isEmpty()) {
                        pstmt.setString(paramIndex++, selectedPhotoPath);
                    }
                    if (!password.isEmpty()) {
                        pstmt.setString(paramIndex++, password);
                    }
                    pstmt.setInt(paramIndex, userId);
                    pstmt.executeUpdate();
                }
            }

            parent.refreshUserList();
            JOptionPane.showMessageDialog(this, "保存成功");
            dispose();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "保存失败：" + e.getMessage());
            e.printStackTrace();
        }
    }
} 