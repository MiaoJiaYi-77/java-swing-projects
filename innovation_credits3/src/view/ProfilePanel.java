package view;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import utils.DatabaseConnection;

public class ProfilePanel extends JPanel {
    private int userId;
    private JTextField usernameField;
    private JTextField nameField;
    private JTextField studentIdField;
    private JTextField departmentField;
    private JPasswordField currentPasswordField;
    private JPasswordField newPasswordField;
    private JPasswordField confirmPasswordField;

    public ProfilePanel(int userId) {
        this.userId = userId;
        
        setLayout(new BorderLayout(10, 10));
        setBackground(Color.WHITE);

        // 创建标题
        JLabel titleLabel = new JLabel("个人信息", SwingConstants.LEFT);
        titleLabel.setFont(new Font("微软雅黑", Font.PLAIN, 24));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        add(titleLabel, BorderLayout.NORTH);

        // 创建主面板
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(0, 20, 20, 20));

        // 创建表单面板
        createFormPanel(mainPanel);

        add(mainPanel, BorderLayout.CENTER);

        // 加载用户数据
        loadUserData();
    }

    private void createFormPanel(JPanel mainPanel) {
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);

        // 创建基本信息面板
        JPanel basicInfoPanel = new JPanel(new GridBagLayout());
        basicInfoPanel.setBackground(Color.WHITE);
        basicInfoPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            "基本信息"
        ));

        // 创建表单组件
        usernameField = createStyledTextField();
        usernameField.setEditable(false);
        nameField = createStyledTextField();
        studentIdField = createStyledTextField();
        studentIdField.setEditable(false);
        departmentField = createStyledTextField();

        // 添加基本信息字段
        int row = 0;
        addFormField(basicInfoPanel, "用户名:", usernameField, gbc, row++);
        addFormField(basicInfoPanel, "姓名:", nameField, gbc, row++);
        addFormField(basicInfoPanel, "学号:", studentIdField, gbc, row++);
        addFormField(basicInfoPanel, "所属院系:", departmentField, gbc, row++);

        // 创建修改密码面板
        JPanel passwordPanel = new JPanel(new GridBagLayout());
        passwordPanel.setBackground(Color.WHITE);
        passwordPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            "修改密码"
        ));

        // 创建密码字段
        currentPasswordField = createStyledPasswordField();
        newPasswordField = createStyledPasswordField();
        confirmPasswordField = createStyledPasswordField();

        // 添加密码字段
        row = 0;
        addFormField(passwordPanel, "当前密码:", currentPasswordField, gbc, row++);
        addFormField(passwordPanel, "新密码:", newPasswordField, gbc, row++);
        addFormField(passwordPanel, "确认新密码:", confirmPasswordField, gbc, row++);

        // 创建按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(Color.WHITE);

        JButton updateInfoButton = new JButton("更新基本信息");
        updateInfoButton.setBackground(new Color(51, 122, 183));
        updateInfoButton.setForeground(Color.BLACK);
        updateInfoButton.setFocusPainted(false);
        updateInfoButton.addActionListener(e -> updateBasicInfo());

        JButton updatePasswordButton = new JButton("修改密码");
        updatePasswordButton.setBackground(new Color(51, 122, 183));
        updatePasswordButton.setForeground(Color.BLACK);
        updatePasswordButton.setFocusPainted(false);
        updatePasswordButton.addActionListener(e -> updatePassword());

        buttonPanel.add(updateInfoButton);
        buttonPanel.add(updatePasswordButton);

        // 将所有面板添加到主面板
        JPanel contentPanel = new JPanel(new GridBagLayout());
        contentPanel.setBackground(Color.WHITE);
        
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        contentPanel.add(basicInfoPanel, gbc);

        gbc.gridy = 1;
        gbc.insets = new Insets(20, 5, 5, 5);
        contentPanel.add(passwordPanel, gbc);

        gbc.gridy = 2;
        gbc.insets = new Insets(20, 5, 5, 5);
        contentPanel.add(buttonPanel, gbc);

        mainPanel.add(new JScrollPane(contentPanel), BorderLayout.CENTER);
    }

    private JTextField createStyledTextField() {
        JTextField field = new JTextField(20);
        field.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        return field;
    }

    private JPasswordField createStyledPasswordField() {
        JPasswordField field = new JPasswordField(20);
        field.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        return field;
    }

    private void addFormField(JPanel panel, String labelText, JComponent field, GridBagConstraints gbc, int row) {
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        
        gbc.gridy = row;
        gbc.gridx = 0;
        gbc.gridwidth = 1;
        gbc.weightx = 0.1;
        panel.add(label, gbc);
        
        gbc.gridx = 1;
        gbc.weightx = 0.9;
        panel.add(field, gbc);
    }

    private void loadUserData() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT username, name, student_id, department FROM users WHERE id = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                usernameField.setText(rs.getString("username"));
                nameField.setText(rs.getString("name"));
                studentIdField.setText(rs.getString("student_id"));
                departmentField.setText(rs.getString("department"));
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                "加载用户数据失败：" + e.getMessage(),
                "错误",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateBasicInfo() {
        String name = nameField.getText().trim();
        String department = departmentField.getText().trim();

        if (name.isEmpty() || department.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "姓名和院系不能为空！",
                "提示",
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "UPDATE users SET name = ?, department = ? WHERE id = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, name);
            pstmt.setString(2, department);
            pstmt.setInt(3, userId);

            int result = pstmt.executeUpdate();
            if (result > 0) {
                JOptionPane.showMessageDialog(this,
                    "基本信息更新成功！",
                    "提示",
                    JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                "更新基本信息失败：" + e.getMessage(),
                "错误",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updatePassword() {
        String currentPassword = new String(currentPasswordField.getPassword());
        String newPassword = new String(newPasswordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());

        // 验证输入
        if (currentPassword.isEmpty() || newPassword.isEmpty() || confirmPassword.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "请填写所有密码字段！",
                "提示",
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!newPassword.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(this,
                "两次输入的新密码不一致！",
                "提示",
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        try (Connection conn = DatabaseConnection.getConnection()) {
            // 验证当前密码
            String checkSql = "SELECT COUNT(*) FROM users WHERE id = ? AND password = ?";
            PreparedStatement checkStmt = conn.prepareStatement(checkSql);
            checkStmt.setInt(1, userId);
            checkStmt.setString(2, currentPassword);
            ResultSet rs = checkStmt.executeQuery();
            rs.next();
            if (rs.getInt(1) == 0) {
                JOptionPane.showMessageDialog(this,
                    "当前密码错误！",
                    "错误",
                    JOptionPane.ERROR_MESSAGE);
                return;
            }

            // 更新密码
            String updateSql = "UPDATE users SET password = ? WHERE id = ?";
            PreparedStatement updateStmt = conn.prepareStatement(updateSql);
            updateStmt.setString(1, newPassword);
            updateStmt.setInt(2, userId);

            int result = updateStmt.executeUpdate();
            if (result > 0) {
                JOptionPane.showMessageDialog(this,
                    "密码修改成功！",
                    "提示",
                    JOptionPane.INFORMATION_MESSAGE);
                clearPasswordFields();
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                "修改密码失败：" + e.getMessage(),
                "错误",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearPasswordFields() {
        currentPasswordField.setText("");
        newPasswordField.setText("");
        confirmPasswordField.setText("");
    }
} 