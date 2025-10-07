import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.sql.SQLException;

public class UserInfoPanel extends JPanel {
    private User currentUser;
    private UserService userService;
    
    private JTextField nicknameField;
    private JTextField phoneField;
    private JPasswordField oldPasswordField;
    private JPasswordField newPasswordField;
    private JPasswordField confirmPasswordField;
    
    public UserInfoPanel(User user) {
        this.currentUser = user;
        this.userService = new UserService();
        initComponents();
    }
    
    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // 标题
        JLabel titleLabel = new JLabel("个人信息管理");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 18));
        add(titleLabel, BorderLayout.NORTH);
        
        // 创建表单面板
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);
        
        // 用户名（不可修改）
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(new JLabel("用户名:"), gbc);
        
        gbc.gridx = 1;
        JTextField usernameField = new JTextField(currentUser.getUsername());
        usernameField.setEditable(false);
        formPanel.add(usernameField, gbc);
        
        // 用户类型（不可修改）
        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(new JLabel("用户类型:"), gbc);
        
        gbc.gridx = 1;
        JTextField userTypeField = new JTextField(currentUser.getUserType().getDescription());
        userTypeField.setEditable(false);
        formPanel.add(userTypeField, gbc);
        
        // 昵称（可修改）
        gbc.gridx = 0;
        gbc.gridy = 2;
        formPanel.add(new JLabel("昵称:"), gbc);
        
        gbc.gridx = 1;
        nicknameField = new JTextField(currentUser.getNickname());
        formPanel.add(nicknameField, gbc);
        
        // 手机号（可修改）
        gbc.gridx = 0;
        gbc.gridy = 3;
        formPanel.add(new JLabel("手机号:"), gbc);
        
        gbc.gridx = 1;
        phoneField = new JTextField(currentUser.getPhone());
        formPanel.add(phoneField, gbc);
        
        // 添加保存基本信息按钮
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        JButton saveInfoButton = new JButton("保存基本信息");
        saveInfoButton.addActionListener(this::saveBasicInfo);
        formPanel.add(saveInfoButton, gbc);
        
        // 分隔线
        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(20, 5, 20, 5);
        formPanel.add(new JSeparator(), gbc);
        
        // 修改密码部分
        gbc.gridx = 0;
        gbc.gridy = 6;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(5, 5, 15, 5);
        JLabel passwordTitle = new JLabel("修改密码");
        passwordTitle.setFont(new Font("微软雅黑", Font.BOLD, 14));
        formPanel.add(passwordTitle, gbc);
        
        // 旧密码
        gbc.gridx = 0;
        gbc.gridy = 7;
        gbc.gridwidth = 1;
        gbc.insets = new Insets(5, 5, 5, 5);
        formPanel.add(new JLabel("旧密码:"), gbc);
        
        gbc.gridx = 1;
        oldPasswordField = new JPasswordField();
        formPanel.add(oldPasswordField, gbc);
        
        // 新密码
        gbc.gridx = 0;
        gbc.gridy = 8;
        formPanel.add(new JLabel("新密码:"), gbc);
        
        gbc.gridx = 1;
        newPasswordField = new JPasswordField();
        formPanel.add(newPasswordField, gbc);
        
        // 确认新密码
        gbc.gridx = 0;
        gbc.gridy = 9;
        formPanel.add(new JLabel("确认新密码:"), gbc);
        
        gbc.gridx = 1;
        confirmPasswordField = new JPasswordField();
        formPanel.add(confirmPasswordField, gbc);
        
        // 添加修改密码按钮
        gbc.gridx = 0;
        gbc.gridy = 10;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        JButton changePasswordButton = new JButton("修改密码");
        changePasswordButton.addActionListener(this::changePassword);
        formPanel.add(changePasswordButton, gbc);
        
        // 将表单面板添加到中央
        JPanel centerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        centerPanel.add(formPanel);
        add(centerPanel, BorderLayout.CENTER);
    }
    
    private void saveBasicInfo(ActionEvent e) {
        String nickname = nicknameField.getText().trim();
        String phone = phoneField.getText().trim();
        
        if (nickname.isEmpty()) {
            JOptionPane.showMessageDialog(this, "昵称不能为空", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (phone.isEmpty()) {
            JOptionPane.showMessageDialog(this, "手机号不能为空", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        try {
            currentUser.setNickname(nickname);
            currentUser.setPhone(phone);
            
            boolean success = userService.updateUser(currentUser);
            if (success) {
                JOptionPane.showMessageDialog(this, "基本信息更新成功", "成功", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "基本信息更新失败", "错误", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "更新失败: " + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void changePassword(ActionEvent e) {
        String oldPassword = new String(oldPasswordField.getPassword());
        String newPassword = new String(newPasswordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());
        
        if (oldPassword.isEmpty() || newPassword.isEmpty() || confirmPassword.isEmpty()) {
            JOptionPane.showMessageDialog(this, "密码字段不能为空", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (!newPassword.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(this, "新密码与确认密码不匹配", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        try {
            boolean success = userService.updatePassword(currentUser.getId(), oldPassword, newPassword);
            if (success) {
                JOptionPane.showMessageDialog(this, "密码修改成功", "成功", JOptionPane.INFORMATION_MESSAGE);
                oldPasswordField.setText("");
                newPasswordField.setText("");
                confirmPasswordField.setText("");
            } else {
                JOptionPane.showMessageDialog(this, "密码修改失败，请检查旧密码是否正确", "错误", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "密码修改失败: " + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
} 