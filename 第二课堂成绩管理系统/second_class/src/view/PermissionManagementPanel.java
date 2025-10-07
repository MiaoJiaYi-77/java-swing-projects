package view;

import model.User;
import util.DatabaseUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.sql.*;
import java.util.Vector;

public class PermissionManagementPanel extends JPanel {
    private JTable userTable;
    private DefaultTableModel tableModel;
    private User currentUser;
    private JCheckBox activityAuditBox;
    private JCheckBox certAuditBox;
    private JCheckBox orgManageBox;
    private JCheckBox studentManageBox;
    private JCheckBox showOrgMembersOnlyBox;
    private boolean showOrgMembersOnly = false;

    public PermissionManagementPanel(User user) {
        this.currentUser = user;
        setLayout(new BorderLayout());
        initializeUI();
        loadUsers();
    }

    private void initializeUI() {
        // 创建表格模型
        String[] columnNames = {"用户ID", "姓名", "角色", "组织成员", "活动审核", "证书审核", "组织管理", "学生管理"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int column) {
                if (column == 3) return Boolean.class; // 组织成员
                return column >= 4 ? Boolean.class : String.class;
            }
        };
        userTable = new JTable(tableModel);
        userTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // 设置表格样式
        userTable.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        userTable.setRowHeight(30);
        userTable.setIntercellSpacing(new Dimension(10, 5));
        userTable.setShowGrid(true);
        userTable.setGridColor(new Color(230, 230, 230));
        
        // 设置表头样式
        JTableHeader header = userTable.getTableHeader();
        header.setFont(new Font("微软雅黑", Font.BOLD, 12));
        header.setBackground(new Color(240, 240, 240));
        header.setForeground(Color.BLACK);
        header.setPreferredSize(new Dimension(header.getWidth(), 35));
        
        // 设置单元格居中对齐
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < userTable.getColumnCount(); i++) {
            if (i < 3) { // 只对非布尔值列应用居中对齐
                userTable.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
            }
        }

        // 创建工具栏
        JPanel toolBar = new JPanel();
        toolBar.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 10));
        toolBar.setBackground(new Color(245, 245, 245));
        toolBar.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        JButton editButton = createStyledButton("编辑权限", new Color(65, 105, 225));
        JButton refreshButton = createStyledButton("刷新", new Color(100, 149, 237));
        showOrgMembersOnlyBox = createStyledCheckBox("只显示学生组织成员");
        
        toolBar.add(editButton);
        toolBar.add(refreshButton);
        toolBar.add(showOrgMembersOnlyBox);

        // 创建权限编辑面板
        JPanel permissionPanel = new JPanel(new GridLayout(0, 1, 5, 5));
        permissionPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)), "权限设置"),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        permissionPanel.setBackground(Color.WHITE);

        activityAuditBox = createStyledCheckBox("活动审核权限");
        certAuditBox = createStyledCheckBox("证书审核权限");
        orgManageBox = createStyledCheckBox("组织管理权限");
        studentManageBox = createStyledCheckBox("学生管理权限");

        permissionPanel.add(activityAuditBox);
        permissionPanel.add(certAuditBox);
        permissionPanel.add(orgManageBox);
        permissionPanel.add(studentManageBox);

        // 添加按钮事件
        editButton.addActionListener(e -> {
            int selectedRow = userTable.getSelectedRow();
            if (selectedRow != -1) {
                showPermissionDialog(selectedRow);
            } else {
                showWarningMessage("请先选择一个用户！");
            }
        });

        refreshButton.addActionListener(e -> loadUsers());

        showOrgMembersOnlyBox.addActionListener(e -> {
            showOrgMembersOnly = showOrgMembersOnlyBox.isSelected();
            loadUsers();
        });

        // 添加表格选择事件
        userTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int selectedRow = userTable.getSelectedRow();
                if (selectedRow != -1) {
                    updatePermissionCheckboxes(selectedRow);
                }
            }
        });

        // 创建右侧面板
        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setBackground(Color.WHITE);
        rightPanel.add(permissionPanel, BorderLayout.NORTH);

        // 添加组件到面板
        add(toolBar, BorderLayout.NORTH);
        JScrollPane scrollPane = new JScrollPane(userTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        add(scrollPane, BorderLayout.CENTER);
        add(rightPanel, BorderLayout.EAST);

        // 设置面板样式
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
    }

    private JButton createStyledButton(String text, Color backgroundColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        button.setForeground(Color.WHITE);
        button.setBackground(backgroundColor);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setPreferredSize(new Dimension(100, 30));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    private JCheckBox createStyledCheckBox(String text) {
        JCheckBox checkBox = new JCheckBox(text);
        checkBox.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        checkBox.setBackground(Color.WHITE);
        return checkBox;
    }

    private void showWarningMessage(String message) {
        JOptionPane.showMessageDialog(this, message, "警告",
                JOptionPane.WARNING_MESSAGE);
    }

    private void loadUsers() {
        tableModel.setRowCount(0);
        String sql = "SELECT u.*, " +
                "EXISTS (SELECT 1 FROM org_members m WHERE m.user_id = u.user_id) as is_org_member, " +
                "MAX(CASE WHEN p.permission_type = 'activity_audit' THEN 1 ELSE 0 END) as activity_audit, " +
                "MAX(CASE WHEN p.permission_type = 'cert_audit' THEN 1 ELSE 0 END) as cert_audit, " +
                "MAX(CASE WHEN p.permission_type = 'org_manage' THEN 1 ELSE 0 END) as org_manage, " +
                "MAX(CASE WHEN p.permission_type = 'student_manage' THEN 1 ELSE 0 END) as student_manage " +
                "FROM users u " +
                "LEFT JOIN permissions p ON u.user_id = p.user_id " +
                "WHERE u.role = 'student' ";
        if (showOrgMembersOnly) {
            sql += "AND EXISTS (SELECT 1 FROM org_members m WHERE m.user_id = u.user_id) ";
        }
        sql += "GROUP BY u.user_id ORDER BY u.user_id";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getString("user_id"));
                row.add(rs.getString("name"));
                row.add(rs.getString("role"));
                row.add(rs.getBoolean("is_org_member"));
                row.add(rs.getBoolean("activity_audit"));
                row.add(rs.getBoolean("cert_audit"));
                row.add(rs.getBoolean("org_manage"));
                row.add(rs.getBoolean("student_manage"));
                tableModel.addRow(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载用户列表失败：" + e.getMessage());
        }
    }

    private void updatePermissionCheckboxes(int row) {
        activityAuditBox.setSelected((Boolean) tableModel.getValueAt(row, 4));
        certAuditBox.setSelected((Boolean) tableModel.getValueAt(row, 5));
        orgManageBox.setSelected((Boolean) tableModel.getValueAt(row, 6));
        studentManageBox.setSelected((Boolean) tableModel.getValueAt(row, 7));
    }

    private void showPermissionDialog(int row) {
        String userId = (String) tableModel.getValueAt(row, 0);
        String userName = (String) tableModel.getValueAt(row, 1);
        boolean isOrgMember = (Boolean) tableModel.getValueAt(row, 3);

        // 创建对话框
        JDialog dialog = new JDialog((JFrame) SwingUtilities.getWindowAncestor(this),
                "编辑权限 - " + userName, true);
        dialog.setLayout(new BorderLayout());

        // 创建权限选择面板
        JPanel permPanel = new JPanel(new GridLayout(0, 1, 5, 5));
        permPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        permPanel.setBackground(Color.WHITE);

        JCheckBox activityBox = createStyledCheckBox("活动审核权限");
        JCheckBox certBox = createStyledCheckBox("证书审核权限");
        JCheckBox orgBox = createStyledCheckBox("组织管理权限");
        JCheckBox studentBox = createStyledCheckBox("学生管理权限");

        activityBox.setSelected((Boolean) tableModel.getValueAt(row, 4));
        certBox.setSelected((Boolean) tableModel.getValueAt(row, 5));
        orgBox.setSelected((Boolean) tableModel.getValueAt(row, 6));
        studentBox.setSelected((Boolean) tableModel.getValueAt(row, 7));

        permPanel.add(activityBox);
        permPanel.add(certBox);
        permPanel.add(orgBox);
        permPanel.add(studentBox);

        if (!isOrgMember) {
            certBox.setEnabled(false);
            certBox.setToolTipText("只有学生组织成员才能分配证书审核权限");
        }

        // 创建按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(Color.WHITE);
        JButton saveButton = createStyledButton("保存", new Color(46, 139, 87));
        JButton cancelButton = createStyledButton("取消", new Color(220, 20, 60));

        saveButton.addActionListener(e -> {
            try {
                updatePermissions(userId,
                    activityBox.isSelected(),
                    certBox.isSelected(),
                    orgBox.isSelected(),
                    studentBox.isSelected()
                );
                dialog.dispose();
                loadUsers();
            } catch (Exception ex) {
                showWarningMessage("保存权限失败：" + ex.getMessage());
            }
        });

        cancelButton.addActionListener(e -> dialog.dispose());

        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);

        // 添加组件到对话框
        dialog.add(permPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);

        // 设置对话框属性
        dialog.setSize(300, 250);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void updatePermissions(String userId, boolean activityAudit, boolean certAudit,
                                 boolean orgManage, boolean studentManage) throws SQLException {
        try (Connection conn = DatabaseUtil.getConnection()) {
            // 开始事务
            conn.setAutoCommit(false);
            try {
                // 删除现有权限
                try (PreparedStatement stmt = conn.prepareStatement(
                        "DELETE FROM permissions WHERE user_id = ?")) {
                    stmt.setString(1, userId);
                    stmt.executeUpdate();
                }

                // 插入新权限
                try (PreparedStatement stmt = conn.prepareStatement(
                        "INSERT INTO permissions (user_id, permission_type) VALUES (?, ?)")) {
                    if (activityAudit) {
                        stmt.setString(1, userId);
                        stmt.setString(2, "activity_audit");
                        stmt.executeUpdate();
                    }
                    if (certAudit) {
                        stmt.setString(1, userId);
                        stmt.setString(2, "cert_audit");
                        stmt.executeUpdate();
                    }
                    if (orgManage) {
                        stmt.setString(1, userId);
                        stmt.setString(2, "org_manage");
                        stmt.executeUpdate();
                    }
                    if (studentManage) {
                        stmt.setString(1, userId);
                        stmt.setString(2, "student_manage");
                        stmt.executeUpdate();
                    }
                }

                // 提交事务
                conn.commit();
                JOptionPane.showMessageDialog(this, "权限更新成功！");
            } catch (SQLException e) {
                // 回滚事务
                conn.rollback();
                throw e;
            } finally {
                // 恢复自动提交
                conn.setAutoCommit(true);
            }
        }
    }
} 