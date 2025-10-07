import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.List;

public class UserManagePanel extends BaseTablePanel {
    private UserService userService;
    private JComboBox<User.UserType> userTypeFilter;
    private JComboBox<User.UserType> newUserTypeCombo;
    private JDialog userDialog;
    private User selectedUser;
    private boolean isAddingUser = false;
    
    // 表单字段
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JTextField nicknameField;
    private JTextField phoneField;
    private JComboBox<User.UserType> userTypeCombo;
    
    public UserManagePanel() {
        userService = new UserService();
        loadData();
    }
    
    @Override
    protected String[] getColumnNames() {
        return new String[]{"ID", "用户名", "昵称", "手机号", "用户类型", "创建时间", "更新时间"};
    }
    
    @Override
    protected void setColumnWidths() {
        table.getColumnModel().getColumn(0).setPreferredWidth(50);
        table.getColumnModel().getColumn(1).setPreferredWidth(100);
        table.getColumnModel().getColumn(2).setPreferredWidth(100);
        table.getColumnModel().getColumn(3).setPreferredWidth(120);
        table.getColumnModel().getColumn(4).setPreferredWidth(80);
        table.getColumnModel().getColumn(5).setPreferredWidth(150);
        table.getColumnModel().getColumn(6).setPreferredWidth(150);
    }
    
    @Override
    protected JPanel createSearchPanel() {
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchField = new JTextField(15);
        userTypeFilter = new JComboBox<>(User.UserType.values());
        userTypeFilter.insertItemAt(null, 0);
        userTypeFilter.setSelectedIndex(0);
        
        JButton searchButton = new JButton("搜索");
        
        searchPanel.add(new JLabel("用户名/昵称:"));
        searchPanel.add(searchField);
        searchPanel.add(new JLabel("用户类型:"));
        searchPanel.add(userTypeFilter);
        searchPanel.add(searchButton);
        
        searchButton.addActionListener(e -> searchUsers());
        return searchPanel;
    }
    
    @Override
    protected JPanel createButtonPanel() {
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton addButton = new JButton("添加用户");
        JButton editButton = new JButton("编辑用户");
        JButton deleteButton = new JButton("删除用户");
        JButton setVipButton = new JButton("设为VIP");
        JButton removeVipButton = new JButton("取消VIP");
        JButton refreshButton = new JButton("刷新");
        
        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(setVipButton);
        buttonPanel.add(removeVipButton);
        buttonPanel.add(refreshButton);
        
        addButton.addActionListener(e -> showUserDialog(null));
        editButton.addActionListener(e -> editSelectedUser());
        deleteButton.addActionListener(e -> deleteSelectedUser());
        setVipButton.addActionListener(e -> setUserType(User.UserType.VIP));
        removeVipButton.addActionListener(e -> setUserType(User.UserType.NORMAL));
        refreshButton.addActionListener(e -> loadData());
        
        return buttonPanel;
    }
    
    @Override
    protected JPanel createBottomPanel() {
        return null; // 不需要底部面板
    }
    
    @Override
    protected void loadData() {
        try {
            List<User> users = userService.getAllUsers();
            updateTableData(users);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "加载用户数据失败：" + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void searchUsers() {
        String keyword = searchField.getText().trim();
        User.UserType selectedType = (User.UserType) userTypeFilter.getSelectedItem();
        
        try {
            List<User> users = userService.searchUsers(keyword, selectedType);
            updateTableData(users);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "搜索用户失败：" + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void updateTableData(List<User> users) {
        tableModel.setRowCount(0);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        
        for (User user : users) {
            Object[] rowData = {
                user.getId(),
                user.getUsername(),
                user.getNickname(),
                user.getPhone(),
                user.getUserType().getDescription(),
                user.getCreateTime() != null ? sdf.format(user.getCreateTime()) : "",
                user.getUpdateTime() != null ? sdf.format(user.getUpdateTime()) : ""
            };
            tableModel.addRow(rowData);
        }
    }
    
    private void editSelectedUser() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请先选择一个用户", "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        int userId = (int) table.getValueAt(selectedRow, 0);
        try {
            User user = userService.getUserById(userId);
            if (user != null) {
                showUserDialog(user);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "获取用户信息失败：" + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void deleteSelectedUser() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请先选择一个用户", "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        int userId = (int) table.getValueAt(selectedRow, 0);
        String username = (String) table.getValueAt(selectedRow, 1);
        
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "确定要删除用户 " + username + " 吗？",
            "确认删除",
            JOptionPane.YES_NO_OPTION
        );
        
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                boolean success = userService.deleteUser(userId);
                if (success) {
                    JOptionPane.showMessageDialog(this, "用户删除成功", "成功", JOptionPane.INFORMATION_MESSAGE);
                    loadData();
                } else {
                    JOptionPane.showMessageDialog(this, "用户删除失败", "错误", JOptionPane.ERROR_MESSAGE);
                }
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "删除用户失败：" + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void setUserType(User.UserType userType) {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请先选择一个用户", "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        int userId = (int) table.getValueAt(selectedRow, 0);
        String username = (String) table.getValueAt(selectedRow, 1);
        
        String actionText = userType == User.UserType.VIP ? "设为VIP会员" : "取消VIP会员";
        
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "确定要将用户 " + username + " " + actionText + " 吗？",
            "确认操作",
            JOptionPane.YES_NO_OPTION
        );
        
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                boolean success = userService.updateUserType(userId, userType);
                if (success) {
                    JOptionPane.showMessageDialog(this, actionText + "成功", "成功", JOptionPane.INFORMATION_MESSAGE);
                    loadData();
                } else {
                    JOptionPane.showMessageDialog(this, actionText + "失败", "错误", JOptionPane.ERROR_MESSAGE);
                }
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, actionText + "失败：" + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void showUserDialog(User user) {
        isAddingUser = (user == null);
        selectedUser = user;
        
        if (userDialog == null) {
            userDialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "用户信息", true);
            userDialog.setSize(400, 300);
            userDialog.setLocationRelativeTo(this);
            userDialog.setResizable(false);
        }
        
        userDialog.getContentPane().removeAll();
        
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // 创建表单面板
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);
        
        // 用户名
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(new JLabel("用户名:"), gbc);
        
        gbc.gridx = 1;
        usernameField = new JTextField(20);
        if (user != null) {
            usernameField.setText(user.getUsername());
            usernameField.setEditable(false);
        }
        formPanel.add(usernameField, gbc);
        
        // 密码
        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(new JLabel("密码:"), gbc);
        
        gbc.gridx = 1;
        passwordField = new JPasswordField(20);
        formPanel.add(passwordField, gbc);
        
        // 昵称
        gbc.gridx = 0;
        gbc.gridy = 2;
        formPanel.add(new JLabel("昵称:"), gbc);
        
        gbc.gridx = 1;
        nicknameField = new JTextField(20);
        if (user != null) {
            nicknameField.setText(user.getNickname());
        }
        formPanel.add(nicknameField, gbc);
        
        // 手机号
        gbc.gridx = 0;
        gbc.gridy = 3;
        formPanel.add(new JLabel("手机号:"), gbc);
        
        gbc.gridx = 1;
        phoneField = new JTextField(20);
        if (user != null) {
            phoneField.setText(user.getPhone());
        }
        formPanel.add(phoneField, gbc);
        
        // 用户类型
        gbc.gridx = 0;
        gbc.gridy = 4;
        formPanel.add(new JLabel("用户类型:"), gbc);
        
        gbc.gridx = 1;
        userTypeCombo = new JComboBox<>(User.UserType.values());
        if (user != null) {
            userTypeCombo.setSelectedItem(user.getUserType());
        }
        formPanel.add(userTypeCombo, gbc);
        
        panel.add(formPanel, BorderLayout.CENTER);
        
        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton saveButton = new JButton(isAddingUser ? "添加" : "保存");
        JButton cancelButton = new JButton("取消");
        
        saveButton.addActionListener(e -> saveUser());
        cancelButton.addActionListener(e -> userDialog.setVisible(false));
        
        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        userDialog.getContentPane().add(panel);
        userDialog.revalidate();
        userDialog.repaint();
        userDialog.setVisible(true);
    }
    
    private void saveUser() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        String nickname = nicknameField.getText().trim();
        String phone = phoneField.getText().trim();
        User.UserType userType = (User.UserType) userTypeCombo.getSelectedItem();
        
        if (username.isEmpty() || (isAddingUser && password.isEmpty()) || nickname.isEmpty() || phone.isEmpty()) {
            JOptionPane.showMessageDialog(userDialog, "请填写所有必填字段", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        try {
            boolean success;
            
            if (isAddingUser) {
                User newUser = new User();
                newUser.setUsername(username);
                newUser.setPassword(password);
                newUser.setNickname(nickname);
                newUser.setPhone(phone);
                newUser.setUserType(userType);
                
                success = userService.register(newUser);
            } else {
                selectedUser.setNickname(nickname);
                selectedUser.setPhone(phone);
                selectedUser.setUserType(userType);
                
                if (!password.isEmpty()) {
                    // 如果填写了密码，则更新密码
                    selectedUser.setPassword(password);
                }
                
                success = userService.updateUserInfo(selectedUser);
            }
            
            if (success) {
                JOptionPane.showMessageDialog(userDialog, isAddingUser ? "用户添加成功" : "用户更新成功", "成功", JOptionPane.INFORMATION_MESSAGE);
                userDialog.setVisible(false);
                loadData();
            } else {
                JOptionPane.showMessageDialog(userDialog, isAddingUser ? "用户添加失败" : "用户更新失败", "错误", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(userDialog, (isAddingUser ? "添加" : "更新") + "用户失败：" + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
} 