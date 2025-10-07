package view.user;

import util.DatabaseUtil;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.Vector;

public class UserManagementFrame extends JFrame {
    private JTable userTable;
    private Vector<Integer> userIds = new Vector<>();
    private int adminId;
    private JTextField searchField;
    private JComboBox<String> statusFilter;

    public UserManagementFrame(int adminId) {
        this.adminId = adminId;
        setTitle("用户管理");
        setSize(1000, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // 创建主面板
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 创建顶部面板
        JPanel topPanel = new JPanel(new BorderLayout());
        JLabel titleLabel = new JLabel("用户管理", SwingConstants.CENTER);
        titleLabel.setFont(new Font("宋体", Font.BOLD, 20));
        topPanel.add(titleLabel, BorderLayout.NORTH);

        // 创建搜索和过滤面板
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchField = new JTextField(20);
        JButton searchButton = new JButton("搜索");
        statusFilter = new JComboBox<>(new String[]{"全部", "正常", "禁用", "封禁"});

        filterPanel.add(new JLabel("搜索："));
        filterPanel.add(searchField);
        filterPanel.add(searchButton);
        filterPanel.add(Box.createHorizontalStrut(20));
        filterPanel.add(new JLabel("状态："));
        filterPanel.add(statusFilter);

        searchButton.addActionListener(e -> refreshUsers());
        statusFilter.addActionListener(e -> refreshUsers());

        topPanel.add(filterPanel, BorderLayout.CENTER);

        // 创建按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addButton = new JButton("添加用户");
        JButton editButton = new JButton("编辑用户");
        JButton viewButton = new JButton("查看详情");
        JButton resetPasswordButton = new JButton("重置密码");
        JButton toggleStatusButton = new JButton("启用/禁用");
        JButton closeButton = new JButton("关闭");

        addButton.addActionListener(e -> addUser());
        editButton.addActionListener(e -> editUser());
        viewButton.addActionListener(e -> viewUserDetails());
        resetPasswordButton.addActionListener(e -> resetPassword());
        toggleStatusButton.addActionListener(e -> toggleUserStatus());
        closeButton.addActionListener(e -> dispose());

        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(viewButton);
        buttonPanel.add(resetPasswordButton);
        buttonPanel.add(toggleStatusButton);
        buttonPanel.add(closeButton);

        topPanel.add(buttonPanel, BorderLayout.SOUTH);
        mainPanel.add(topPanel, BorderLayout.NORTH);

        // 创建用户表格
        createUserTable(mainPanel);

        add(mainPanel);
        refreshUsers();
    }

    private void createUserTable(JPanel mainPanel) {
        // 创建表格列
        Vector<String> columnNames = new Vector<>();
        columnNames.add("用户名");
        columnNames.add("真实姓名");
        columnNames.add("身份证号");
        columnNames.add("年龄");
        columnNames.add("性别");
        columnNames.add("状态");
        columnNames.add("最后登录时间");

        userTable = new JTable(new DefaultTableModel(columnNames, 0));
        userTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // 设置表格样式
        userTable.setRowHeight(30);
        userTable.getTableHeader().setReorderingAllowed(false);
        
        // 添加到滚动面板
        JScrollPane scrollPane = new JScrollPane(userTable);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
    }

    private void refreshUsers() {
        try (Connection conn = DatabaseUtil.getConnection()) {
            StringBuilder sql = new StringBuilder(
                "SELECT * FROM users WHERE 1=1"
            );

            // 添加搜索条件
            String searchText = searchField.getText().trim();
            if (!searchText.isEmpty()) {
                sql.append(" AND (username LIKE ? OR real_name LIKE ? OR id_card LIKE ?)");
            }

            // 添加状态过滤
            String status = (String) statusFilter.getSelectedItem();
            if (!"全部".equals(status)) {
                sql.append(" AND status = ?");
            }

            sql.append(" ORDER BY created_at DESC");

            try (PreparedStatement pstmt = conn.prepareStatement(sql.toString())) {
                int paramIndex = 1;
                if (!searchText.isEmpty()) {
                    String searchPattern = "%" + searchText + "%";
                    pstmt.setString(paramIndex++, searchPattern);
                    pstmt.setString(paramIndex++, searchPattern);
                    pstmt.setString(paramIndex++, searchPattern);
                }
                if (!"全部".equals(status)) {
                    String dbStatus = 
                        "正常".equals(status) ? "active" :
                        "禁用".equals(status) ? "inactive" : "blocked";
                    pstmt.setString(paramIndex, dbStatus);
                }

                ResultSet rs = pstmt.executeQuery();
                DefaultTableModel model = (DefaultTableModel) userTable.getModel();
                model.setRowCount(0);
                userIds.clear();

                while (rs.next()) {
                    Vector<String> row = new Vector<>();
                    userIds.add(rs.getInt("user_id"));
                    row.add(rs.getString("username"));
                    row.add(rs.getString("real_name"));
                    row.add(rs.getString("id_card"));
                    row.add(String.valueOf(rs.getInt("age")));
                    row.add(rs.getString("gender"));
                    String dbStatus = rs.getString("status");
                    String displayStatus = 
                        "active".equals(dbStatus) ? "正常" :
                        "inactive".equals(dbStatus) ? "禁用" : "封禁";
                    row.add(displayStatus);
                    Timestamp lastLogin = rs.getTimestamp("last_login");
                    row.add(lastLogin != null ? lastLogin.toString() : "从未登录");
                    model.addRow(row);
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "加载用户列表失败：" + e.getMessage());
            e.printStackTrace();
        }
    }

    private void addUser() {
        new UserEditorDialog(this, -1).setVisible(true);
    }

    private void editUser() {
        int selectedRow = userTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请选择要编辑的用户");
            return;
        }

        int userId = userIds.get(selectedRow);
        new UserEditorDialog(this, userId).setVisible(true);
    }

    private void viewUserDetails() {
        int selectedRow = userTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请选择要查看的用户");
            return;
        }

        int userId = userIds.get(selectedRow);
        new UserDetailsDialog(this, userId).setVisible(true);
    }

    private void resetPassword() {
        int selectedRow = userTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请选择要重置密码的用户");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
            "确定要重置该用户的密码吗？重置后密码将变为：123456",
            "确认重置密码",
            JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = DatabaseUtil.getConnection()) {
                int userId = userIds.get(selectedRow);
                String sql = "UPDATE users SET password = '123456' WHERE user_id = ?";
                
                try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                    pstmt.setInt(1, userId);
                    pstmt.executeUpdate();
                    JOptionPane.showMessageDialog(this, "密码重置成功");
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "密码重置失败：" + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    private void toggleUserStatus() {
        int selectedRow = userTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请选择要操作的用户");
            return;
        }

        try (Connection conn = DatabaseUtil.getConnection()) {
            int userId = userIds.get(selectedRow);
            String currentStatus = userTable.getValueAt(selectedRow, 5).toString();
            String newStatus = "正常".equals(currentStatus) ? "inactive" : "active";
            
            String sql = "UPDATE users SET status = ? WHERE user_id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, newStatus);
                pstmt.setInt(2, userId);
                pstmt.executeUpdate();
                refreshUsers();
                JOptionPane.showMessageDialog(this, "用户状态已更新");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "更新用户状态失败：" + e.getMessage());
            e.printStackTrace();
        }
    }

    public void refreshUserList() {
        refreshUsers();
    }
} 