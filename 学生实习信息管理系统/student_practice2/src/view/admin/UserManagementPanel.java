package view.admin;

import dao.UserDao;
import dao.impl.UserDaoImpl;
import entity.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

/**
 * 管理员用户管理面板
 */
public class UserManagementPanel extends JPanel {
    private UserDao userDao = new UserDaoImpl();
    private JTable userTable;
    private DefaultTableModel tableModel;
    private JComboBox<String> roleFilterComboBox;
    
    public UserManagementPanel() {
        setLayout(new BorderLayout());
        
        // 创建标题面板
        JPanel titlePanel = new JPanel();
        JLabel titleLabel = new JLabel("用户管理");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 24));
        titlePanel.add(titleLabel);
        add(titlePanel, BorderLayout.NORTH);
        
        // 创建过滤面板
        JPanel filterPanel = new JPanel();
        filterPanel.add(new JLabel("角色筛选:"));
        
        String[] roleOptions = {"全部", "学生", "教师", "企业", "管理员"};
        roleFilterComboBox = new JComboBox<>(roleOptions);
        roleFilterComboBox.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadUserData();
            }
        });
        filterPanel.add(roleFilterComboBox);
        
        JButton searchButton = new JButton("搜索");
        searchButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String keyword = JOptionPane.showInputDialog(UserManagementPanel.this, 
                    "请输入用户名关键字:", "搜索用户", JOptionPane.QUESTION_MESSAGE);
                if (keyword != null && !keyword.trim().isEmpty()) {
                    searchUsers(keyword.trim());
                }
            }
        });
        filterPanel.add(searchButton);
        
        add(filterPanel, BorderLayout.NORTH);
        
        // 创建表格面板
        JPanel tablePanel = new JPanel(new BorderLayout());
        
        // 创建表格模型
        String[] columnNames = {"ID", "用户名", "角色", "创建时间"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // 表格不可编辑
            }
        };
        
        // 创建表格并设置属性
        userTable = new JTable(tableModel);
        userTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        userTable.getTableHeader().setReorderingAllowed(false);
        
        // 添加表格到滚动面板
        JScrollPane scrollPane = new JScrollPane(userTable);
        tablePanel.add(scrollPane, BorderLayout.CENTER);
        
        add(tablePanel, BorderLayout.CENTER);
        
        // 创建按钮面板
        JPanel buttonPanel = new JPanel();
        
        // 添加用户按钮
        JButton addButton = new JButton("添加用户");
        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showUserDialog(null);
            }
        });
        buttonPanel.add(addButton);
        
        // 编辑用户按钮
        JButton editButton = new JButton("编辑用户");
        editButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int selectedRow = userTable.getSelectedRow();
                if (selectedRow != -1) {
                    int userId = (int) tableModel.getValueAt(selectedRow, 0);
                    User user = userDao.findById(userId);
                    if (user != null) {
                        showUserDialog(user);
                    }
                } else {
                    JOptionPane.showMessageDialog(UserManagementPanel.this, 
                        "请选择要编辑的用户", "提示", JOptionPane.INFORMATION_MESSAGE);
                }
            }
        });
        buttonPanel.add(editButton);
        
        // 删除用户按钮
        JButton deleteButton = new JButton("删除用户");
        deleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int selectedRow = userTable.getSelectedRow();
                if (selectedRow != -1) {
                    int userId = (int) tableModel.getValueAt(selectedRow, 0);
                    int option = JOptionPane.showConfirmDialog(UserManagementPanel.this, 
                        "确定要删除该用户吗？", "确认删除", JOptionPane.YES_NO_OPTION);
                    if (option == JOptionPane.YES_OPTION) {
                        int result = userDao.deleteById(userId);
                        if (result > 0) {
                            JOptionPane.showMessageDialog(UserManagementPanel.this, 
                                "删除成功", "提示", JOptionPane.INFORMATION_MESSAGE);
                            loadUserData();
                        } else {
                            JOptionPane.showMessageDialog(UserManagementPanel.this, 
                                "删除失败", "错误", JOptionPane.ERROR_MESSAGE);
                        }
                    }
                } else {
                    JOptionPane.showMessageDialog(UserManagementPanel.this, 
                        "请选择要删除的用户", "提示", JOptionPane.INFORMATION_MESSAGE);
                }
            }
        });
        buttonPanel.add(deleteButton);
        
        // 刷新按钮
        JButton refreshButton = new JButton("刷新");
        refreshButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadUserData();
            }
        });
        buttonPanel.add(refreshButton);
        
        add(buttonPanel, BorderLayout.SOUTH);
        
        // 加载用户数据
        loadUserData();
    }
    
    /**
     * 加载用户数据
     */
    private void loadUserData() {
        // 清空表格
        tableModel.setRowCount(0);
        
        // 获取选择的角色
        int selectedIndex = roleFilterComboBox.getSelectedIndex();
        
        // 获取用户列表
        List<User> users;
        if (selectedIndex == 0) { // 全部
            users = userDao.findAll();
        } else {
            users = userDao.findByRole(selectedIndex);
        }
        
        // 添加数据到表格
        for (User user : users) {
            Object[] rowData = {
                user.getId(),
                user.getUsername(),
                getRoleText(user.getRole()),
                "系统创建" // 这里可以添加创建时间，但需要修改User类
            };
            tableModel.addRow(rowData);
        }
    }
    
    /**
     * 搜索用户
     */
    private void searchUsers(String keyword) {
        // 清空表格
        tableModel.setRowCount(0);
        
        // 获取选择的角色
        int selectedIndex = roleFilterComboBox.getSelectedIndex();
        
        // 获取用户列表
        List<User> users;
        if (selectedIndex == 0) { // 全部
            users = userDao.findAll();
        } else {
            users = userDao.findByRole(selectedIndex);
        }
        
        // 过滤并添加数据到表格
        for (User user : users) {
            if (user.getUsername().toLowerCase().contains(keyword.toLowerCase())) {
                Object[] rowData = {
                    user.getId(),
                    user.getUsername(),
                    getRoleText(user.getRole()),
                    "系统创建" // 这里可以添加创建时间，但需要修改User类
                };
                tableModel.addRow(rowData);
            }
        }
    }
    
    /**
     * 获取角色文本
     */
    private String getRoleText(int role) {
        switch (role) {
            case 1: return "学生";
            case 2: return "教师";
            case 3: return "企业";
            case 4: return "管理员";
            default: return "未知";
        }
    }
    
    /**
     * 显示用户对话框
     */
    private void showUserDialog(User user) {
        // 创建对话框
        JDialog dialog = new JDialog();
        dialog.setTitle(user == null ? "添加用户" : "编辑用户");
        dialog.setModal(true);
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);
        
        // 创建表单面板
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // 用户名
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(new JLabel("用户名:"), gbc);
        
        gbc.gridx = 1;
        gbc.weightx = 1;
        JTextField usernameField = new JTextField(user != null ? user.getUsername() : "", 20);
        formPanel.add(usernameField, gbc);
        
        // 密码
        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(new JLabel("密码:"), gbc);
        
        gbc.gridx = 1;
        JPasswordField passwordField = new JPasswordField(user != null ? user.getPassword() : "", 20);
        formPanel.add(passwordField, gbc);
        
        // 角色
        gbc.gridx = 0;
        gbc.gridy = 2;
        formPanel.add(new JLabel("角色:"), gbc);
        
        gbc.gridx = 1;
        String[] roles = {"学生", "教师", "企业", "管理员"};
        JComboBox<String> roleComboBox = new JComboBox<>(roles);
        if (user != null) {
            roleComboBox.setSelectedIndex(user.getRole() - 1);
        }
        formPanel.add(roleComboBox, gbc);
        
        // 按钮面板
        JPanel buttonPanel = new JPanel();
        JButton saveButton = new JButton("保存");
        saveButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // 验证表单
                String username = usernameField.getText().trim();
                String password = new String(passwordField.getPassword());
                
                if (username.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "请输入用户名", "错误", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                if (password.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "请输入密码", "错误", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                // 检查用户名是否已存在（仅在添加新用户时检查）
                if (user == null && userDao.findByUsername(username) != null) {
                    JOptionPane.showMessageDialog(dialog, "用户名已存在", "错误", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                // 创建或更新用户对象
                User userToSave = user != null ? user : new User();
                userToSave.setUsername(username);
                userToSave.setPassword(password);
                userToSave.setRole(roleComboBox.getSelectedIndex() + 1);
                
                // 保存用户
                int result;
                if (user == null) {
                    result = userDao.add(userToSave);
                } else {
                    result = userDao.update(userToSave);
                }
                
                if (result > 0) {
                    JOptionPane.showMessageDialog(dialog, "保存成功", "提示", JOptionPane.INFORMATION_MESSAGE);
                    dialog.dispose();
                    loadUserData();
                } else {
                    JOptionPane.showMessageDialog(dialog, "保存失败", "错误", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        buttonPanel.add(saveButton);
        
        JButton cancelButton = new JButton("取消");
        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dialog.dispose();
            }
        });
        buttonPanel.add(cancelButton);
        
        // 添加面板到对话框
        dialog.setLayout(new BorderLayout());
        dialog.add(formPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        
        // 显示对话框
        dialog.setVisible(true);
    }
} 