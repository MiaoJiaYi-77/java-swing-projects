package view;

import model.User;
import util.DatabaseUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.Vector;

public class OrganizationMembersDialog extends JDialog {
    private JTable memberTable;
    private DefaultTableModel tableModel;
    private final int orgId;
    private final String orgName;
    private JComboBox<String> userCombo;

    public OrganizationMembersDialog(JFrame parent, int orgId, String orgName) {
        super(parent, orgName + " - 成员管理", true);
        this.orgId = orgId;
        this.orgName = orgName;
        
        initializeUI();
        loadMembers();
    }

    private void initializeUI() {
        setSize(600, 400);
        setLocationRelativeTo(getParent());
        setLayout(new BorderLayout());

        // 创建表格模型
        String[] columnNames = {"学号/工号", "姓名", "角色", "加入时间"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        memberTable = new JTable(tableModel);
        memberTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // 创建添加成员面板
        JPanel addPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        userCombo = new JComboBox<>();
        JComboBox<String> roleCombo = new JComboBox<>(new String[]{"member", "leader"});
        JButton addButton = new JButton("添加成员");
        JButton removeButton = new JButton("移除成员");
        JButton refreshButton = new JButton("刷新");

        loadAvailableUsers();

        addPanel.add(new JLabel("选择用户："));
        addPanel.add(userCombo);
        addPanel.add(new JLabel("角色："));
        addPanel.add(roleCombo);
        addPanel.add(addButton);
        addPanel.add(removeButton);
        addPanel.add(refreshButton);

        // 添加按钮事件
        addButton.addActionListener(e -> {
            String selectedUser = (String) userCombo.getSelectedItem();
            if (selectedUser != null) {
                String userId = selectedUser.split(" - ")[0];
                String role = (String) roleCombo.getSelectedItem();
                addMember(userId, role);
            }
        });

        removeButton.addActionListener(e -> {
            int selectedRow = memberTable.getSelectedRow();
            if (selectedRow != -1) {
                removeMember(selectedRow);
            } else {
                JOptionPane.showMessageDialog(this, "请先选择一个成员！");
            }
        });

        refreshButton.addActionListener(e -> {
            loadMembers();
            loadAvailableUsers();
        });

        // 添加组件到对话框
        add(addPanel, BorderLayout.NORTH);
        add(new JScrollPane(memberTable), BorderLayout.CENTER);

        // 添加关闭按钮
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton closeButton = new JButton("关闭");
        closeButton.addActionListener(e -> dispose());
        buttonPanel.add(closeButton);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void loadAvailableUsers() {
        userCombo.removeAllItems();
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                     "SELECT u.user_id, u.name FROM users u " +
                     "WHERE u.role = 'student' " +
                     "AND u.user_id NOT IN (SELECT user_id FROM org_members WHERE org_id = ?)")) {
            
            stmt.setInt(1, orgId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                userCombo.addItem(rs.getString("user_id") + " - " + rs.getString("name"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载可用用户列表失败：" + e.getMessage());
        }
    }

    private void loadMembers() {
        tableModel.setRowCount(0);
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                     "SELECT m.*, u.name FROM org_members m " +
                     "JOIN users u ON m.user_id = u.user_id " +
                     "WHERE m.org_id = ? " +
                     "ORDER BY m.join_time DESC")) {
            
            stmt.setInt(1, orgId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getString("user_id"));
                row.add(rs.getString("name"));
                row.add(rs.getString("role"));
                row.add(rs.getTimestamp("join_time"));
                tableModel.addRow(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载成员列表失败：" + e.getMessage());
        }
    }

    private void addMember(String userId, String role) {
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                     "INSERT INTO org_members (org_id, user_id, role) VALUES (?, ?, ?)")) {
            
            stmt.setInt(1, orgId);
            stmt.setString(2, userId);
            stmt.setString(3, role);
            
            stmt.executeUpdate();
            JOptionPane.showMessageDialog(this, "成员添加成功！");
            loadMembers();
            loadAvailableUsers();
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "添加成员失败：" + e.getMessage());
        }
    }

    private void removeMember(int row) {
        String userId = (String) tableModel.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this,
                "确定要移除这个成员吗？", "确认移除",
                JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = DatabaseUtil.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(
                         "DELETE FROM org_members WHERE org_id = ? AND user_id = ?")) {
                
                stmt.setInt(1, orgId);
                stmt.setString(2, userId);
                
                int result = stmt.executeUpdate();
                if (result > 0) {
                    tableModel.removeRow(row);
                    loadAvailableUsers();
                    JOptionPane.showMessageDialog(this, "成员移除成功！");
                }
            } catch (SQLException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "移除成员失败：" + e.getMessage());
            }
        }
    }
} 