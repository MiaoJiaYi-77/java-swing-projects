package com.trainticket.ui;

import com.trainticket.model.User;
import com.trainticket.service.UserService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class UserManagePanel extends JPanel {
    private User currentUser;
    private UserService userService;
    private JTable userTable;
    private DefaultTableModel tableModel;
    private SimpleDateFormat dateFormat;
    private JTextField searchField;
    private JLabel refreshStatusLabel;

    public UserManagePanel(User user) {
        this.currentUser = user;
        this.userService = new UserService();
        this.dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        initComponents();
        loadUsers();
    }

    private void initComponents() {
        // 创建顶部面板
        JPanel topPanel = new JPanel(new BorderLayout());
        
        // 标题
        JLabel titleLabel = new JLabel("用户管理");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 24));
        topPanel.add(titleLabel, BorderLayout.WEST);
        
        // 搜索面板
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        searchField = new JTextField(20);
        JButton searchButton = new JButton("搜索");
        JButton refreshButton = new JButton("刷新");
        JButton addButton = new JButton("添加用户");
        
        searchPanel.add(new JLabel("搜索："));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(refreshButton);
        searchPanel.add(addButton);
        
        topPanel.add(searchPanel, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);

        // 创建表格
        String[] columnNames = {"用户名", "余额", "积分", "角色", "注册时间", "操作"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 5; // 只允许编辑操作列
            }
        };
        
        userTable = new JTable(tableModel);
        userTable.setFillsViewportHeight(true);
        userTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        userTable.setRowHeight(30);
        
        // 设置表格列宽
        userTable.getColumnModel().getColumn(0).setPreferredWidth(100);
        userTable.getColumnModel().getColumn(1).setPreferredWidth(100);
        userTable.getColumnModel().getColumn(2).setPreferredWidth(80);
        userTable.getColumnModel().getColumn(3).setPreferredWidth(80);
        userTable.getColumnModel().getColumn(4).setPreferredWidth(150);
        userTable.getColumnModel().getColumn(5).setPreferredWidth(100);
        
        JScrollPane scrollPane = new JScrollPane(userTable);
        add(scrollPane, BorderLayout.CENTER);

        // 操作列添加详情按钮
        userTable.getColumnModel().getColumn(5).setCellRenderer(new ButtonRenderer());
        userTable.getColumnModel().getColumn(5).setCellEditor(new ButtonEditor(new JCheckBox()));

        // 添加事件监听器
        searchButton.addActionListener(e -> searchUsers());
        refreshButton.addActionListener(e -> {
            loadUsers();
            refreshStatusLabel.setText("最后刷新时间: " + dateFormat.format(new Date()));
        });
        addButton.addActionListener(e -> showAddUserDialog());

        // 添加刷新状态标签
        refreshStatusLabel = new JLabel("");
        refreshStatusLabel.setForeground(Color.GRAY);
        add(refreshStatusLabel, BorderLayout.SOUTH);
    }

    private void searchUsers() {
        String searchText = searchField.getText().trim();
        if (searchText.isEmpty()) {
            loadUsers();
            return;
        }

        try {
            List<User> users = userService.searchUsers(searchText);
            updateTableModel(users);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                "搜索用户失败：" + ex.getMessage(),
                "错误",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    public void loadUsers() {
        try {
            List<User> users = userService.getAllUsers();
            updateTableModel(users);
            
            // 更新刷新状态
            if (refreshStatusLabel != null) {
                refreshStatusLabel.setText("最后刷新时间: " + dateFormat.format(new Date()));
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                "加载用户数据失败：" + ex.getMessage(),
                "错误",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateTableModel(List<User> users) {
        tableModel.setRowCount(0);
        for (User user : users) {
            Object[] row = {
                user.getUsername(),
                String.format("%.2f", user.getBalance()),
                user.getPoints(),
                user.isAdmin() ? "管理员" : "普通用户",
                dateFormat.format(user.getCreatedAt()),
                "查看详情"
            };
            tableModel.addRow(row);
        }
    }

    // 按钮渲染器
    class ButtonRenderer extends JButton implements TableCellRenderer {
        public ButtonRenderer() {
            setOpaque(true);
        }
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            setText((value == null) ? "" : value.toString());
            return this;
        }
    }

    // 按钮编辑器
    class ButtonEditor extends DefaultCellEditor {
        protected JButton button;
        private String label;
        private boolean isPushed;
        public ButtonEditor(JCheckBox checkBox) {
            super(checkBox);
            button = new JButton();
            button.setOpaque(true);
            button.addActionListener(e -> fireEditingStopped());
        }
        @Override
        public Component getTableCellEditorComponent(JTable table, Object value,
                boolean isSelected, int row, int column) {
            label = (value == null) ? "" : value.toString();
            button.setText("详情");
            isPushed = true;
            return button;
        }
        @Override
        public Object getCellEditorValue() {
            if (isPushed) {
                int row = userTable.getSelectedRow();
                if (row != -1) {
                    showUserDetails(row);
                }
            }
            isPushed = false;
            return label;
        }
        @Override
        public boolean stopCellEditing() {
            isPushed = false;
            return super.stopCellEditing();
        }
    }

    // 用户详情弹窗
    private void showUserDetails(int row) {
        String username = (String) tableModel.getValueAt(row, 0);
        String balanceStr = (String) tableModel.getValueAt(row, 1);
        String pointsStr = tableModel.getValueAt(row, 2).toString();
        String role = (String) tableModel.getValueAt(row, 3);
        String regTime = (String) tableModel.getValueAt(row, 4);

        JDialog dialog = new JDialog((Frame)SwingUtilities.getWindowAncestor(this), "用户详情", true);
        dialog.setLayout(new BorderLayout());
        dialog.setSize(400, 350);
        dialog.setLocationRelativeTo(this);

        JPanel infoPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        JTextField usernameField = new JTextField(username, 20);
        JTextField balanceField = new JTextField(balanceStr, 20);
        JTextField pointsField = new JTextField(pointsStr, 20);
        JComboBox<String> roleBox = new JComboBox<>(new String[]{"普通用户", "管理员"});
        roleBox.setSelectedItem(role);

        gbc.gridy = 0; gbc.gridx = 0; infoPanel.add(new JLabel("用户名："), gbc);
        gbc.gridx = 1; infoPanel.add(usernameField, gbc);
        gbc.gridy = 1; gbc.gridx = 0; infoPanel.add(new JLabel("余额："), gbc);
        gbc.gridx = 1; infoPanel.add(balanceField, gbc);
        gbc.gridy = 2; gbc.gridx = 0; infoPanel.add(new JLabel("积分："), gbc);
        gbc.gridx = 1; infoPanel.add(pointsField, gbc);
        gbc.gridy = 3; gbc.gridx = 0; infoPanel.add(new JLabel("角色："), gbc);
        gbc.gridx = 1; infoPanel.add(roleBox, gbc);
        gbc.gridy = 4; gbc.gridx = 0; infoPanel.add(new JLabel("注册时间："), gbc);
        gbc.gridx = 1; infoPanel.add(new JLabel(regTime), gbc);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton saveButton = new JButton("保存");
        JButton deleteButton = new JButton("删除");
        JButton closeButton = new JButton("关闭");
        buttonPanel.add(saveButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(closeButton);

        saveButton.addActionListener(e -> {
            try {
                UserService userService = new UserService();
                User user = userService.getUserByUsername(username);
                user.setUsername(usernameField.getText().trim());
                user.setBalance(new java.math.BigDecimal(balanceField.getText().trim()));
                user.setPoints(Integer.parseInt(pointsField.getText().trim()));
                user.setAdmin("管理员".equals(roleBox.getSelectedItem()));
                if (userService.updateUser(user)) {
                    loadUsers();
                    dialog.dispose();
                    JOptionPane.showMessageDialog(this, "用户信息更新成功！", "提示", JOptionPane.INFORMATION_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "更新失败：" + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            }
        });
        deleteButton.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(dialog, "确定要删除该用户吗？", "确认删除", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                try {
                    UserService userService = new UserService();
                    User user = userService.getUserByUsername(username);
                    if (userService.deleteUser(user.getUserId())) {
                        loadUsers();
                        dialog.dispose();
                        JOptionPane.showMessageDialog(this, "用户删除成功！", "提示", JOptionPane.INFORMATION_MESSAGE);
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(dialog, "删除失败：" + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        closeButton.addActionListener(e -> dialog.dispose());
        dialog.add(infoPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void showAddUserDialog() {
        JDialog dialog = new JDialog((Frame)SwingUtilities.getWindowAncestor(this), "添加用户", true);
        dialog.setLayout(new BorderLayout());
        dialog.setSize(400, 350);
        dialog.setLocationRelativeTo(this);

        JPanel inputPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        JTextField usernameField = new JTextField(20);
        JPasswordField passwordField = new JPasswordField(20);
        JTextField balanceField = new JTextField("0.00", 20);
        JTextField pointsField = new JTextField("0", 20);
        JComboBox<String> roleBox = new JComboBox<>(new String[]{"普通用户", "管理员"});

        gbc.gridy = 0; gbc.gridx = 0; inputPanel.add(new JLabel("用户名："), gbc);
        gbc.gridx = 1; inputPanel.add(usernameField, gbc);
        gbc.gridy = 1; gbc.gridx = 0; inputPanel.add(new JLabel("密码："), gbc);
        gbc.gridx = 1; inputPanel.add(passwordField, gbc);
        gbc.gridy = 2; gbc.gridx = 0; inputPanel.add(new JLabel("余额："), gbc);
        gbc.gridx = 1; inputPanel.add(balanceField, gbc);
        gbc.gridy = 3; gbc.gridx = 0; inputPanel.add(new JLabel("积分："), gbc);
        gbc.gridx = 1; inputPanel.add(pointsField, gbc);
        gbc.gridy = 4; gbc.gridx = 0; inputPanel.add(new JLabel("角色："), gbc);
        gbc.gridx = 1; inputPanel.add(roleBox, gbc);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton confirmButton = new JButton("确认");
        JButton cancelButton = new JButton("取消");
        buttonPanel.add(confirmButton);
        buttonPanel.add(cancelButton);

        confirmButton.addActionListener(e -> {
            try {
                // 验证输入
                String username = usernameField.getText().trim();
                String password = new String(passwordField.getPassword()).trim();
                String balanceStr = balanceField.getText().trim();
                String pointsStr = pointsField.getText().trim();

                if (username.isEmpty() || password.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog,
                        "用户名和密码不能为空！",
                        "错误",
                        JOptionPane.ERROR_MESSAGE);
                    return;
                }

                // 创建新用户
                User newUser = new User(username, password);
                newUser.setBalance(new java.math.BigDecimal(balanceStr));
                newUser.setPoints(Integer.parseInt(pointsStr));
                newUser.setAdmin("管理员".equals(roleBox.getSelectedItem()));

                // 保存用户
                if (userService.register(newUser)) {
                    loadUsers();
                    dialog.dispose();
                    JOptionPane.showMessageDialog(this,
                        "用户添加成功！",
                        "提示",
                        JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(dialog,
                        "用户名已存在！",
                        "错误",
                        JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog,
                    "请输入有效的余额和积分数值！",
                    "错误",
                    JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog,
                    "添加用户失败：" + ex.getMessage(),
                    "错误",
                    JOptionPane.ERROR_MESSAGE);
            }
        });

        cancelButton.addActionListener(e -> dialog.dispose());

        dialog.add(inputPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }
} 