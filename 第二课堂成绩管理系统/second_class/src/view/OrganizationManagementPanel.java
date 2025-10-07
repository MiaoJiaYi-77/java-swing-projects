package view;

import model.Organization;
import model.User;
import util.DatabaseUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.sql.*;
import java.util.Vector;

public class OrganizationManagementPanel extends JPanel {
    private JTable orgTable;
    private DefaultTableModel tableModel;
    private User currentUser;

    public OrganizationManagementPanel(User user) {
        this.currentUser = user;
        setLayout(new BorderLayout());
        initializeUI();
        loadOrganizations();
    }

    private void initializeUI() {
        // 创建表格模型
        String[] columnNames = {"ID", "组织名称", "描述", "负责人", "创建时间"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        orgTable = new JTable(tableModel);
        orgTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // 设置表格样式
        orgTable.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        orgTable.setRowHeight(30);
        orgTable.setIntercellSpacing(new Dimension(10, 5));
        orgTable.setShowGrid(true);
        orgTable.setGridColor(new Color(230, 230, 230));
        
        // 设置表头样式
        JTableHeader header = orgTable.getTableHeader();
        header.setFont(new Font("微软雅黑", Font.BOLD, 12));
        header.setBackground(new Color(240, 240, 240));
        header.setForeground(Color.BLACK);
        header.setPreferredSize(new Dimension(header.getWidth(), 35));
        
        // 设置单元格居中对齐
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < orgTable.getColumnCount(); i++) {
            orgTable.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        // 创建工具栏
        JPanel toolBar = new JPanel();
        toolBar.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 10));
        toolBar.setBackground(new Color(245, 245, 245));
        toolBar.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        JButton addButton = createStyledButton("添加组织", new Color(65, 105, 225));
        JButton editButton = createStyledButton("编辑组织", new Color(46, 139, 87));
        JButton deleteButton = createStyledButton("删除组织", new Color(220, 20, 60));
        JButton viewMembersButton = createStyledButton("查看成员", new Color(255, 140, 0));
        JButton manageActivitiesButton = createStyledButton("活动管理", new Color(147, 112, 219));
        JButton refreshButton = createStyledButton("刷新", new Color(100, 149, 237));

        toolBar.add(addButton);
        toolBar.add(editButton);
        toolBar.add(deleteButton);
        toolBar.add(viewMembersButton);
        toolBar.add(manageActivitiesButton);
        toolBar.add(refreshButton);

        // 添加按钮事件
        addButton.addActionListener(e -> showAddOrganizationDialog());
        editButton.addActionListener(e -> {
            int selectedRow = orgTable.getSelectedRow();
            if (selectedRow != -1) {
                showEditOrganizationDialog(selectedRow);
            } else {
                showWarningMessage("请先选择一个组织！");
            }
        });
        deleteButton.addActionListener(e -> {
            int selectedRow = orgTable.getSelectedRow();
            if (selectedRow != -1) {
                deleteOrganization(selectedRow);
            } else {
                showWarningMessage("请先选择一个组织！");
            }
        });
        viewMembersButton.addActionListener(e -> {
            int selectedRow = orgTable.getSelectedRow();
            if (selectedRow != -1) {
                showMembersDialog(selectedRow);
            } else {
                showWarningMessage("请先选择一个组织！");
            }
        });
        manageActivitiesButton.addActionListener(e -> {
            int selectedRow = orgTable.getSelectedRow();
            if (selectedRow != -1) {
                showOrganizationActivitiesDialog(selectedRow);
            } else {
                showWarningMessage("请先选择一个组织！");
            }
        });
        refreshButton.addActionListener(e -> loadOrganizations());

        // 添加组件到面板
        add(toolBar, BorderLayout.NORTH);
        JScrollPane scrollPane = new JScrollPane(orgTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        add(scrollPane, BorderLayout.CENTER);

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

    private void showWarningMessage(String message) {
        JOptionPane.showMessageDialog(this, message, "警告",
                JOptionPane.WARNING_MESSAGE);
    }

    private void loadOrganizations() {
        tableModel.setRowCount(0);
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                     "SELECT o.*, u.name as leader_name FROM organizations o " +
                     "LEFT JOIN users u ON o.leader_id = u.user_id " +
                     "ORDER BY o.create_time DESC")) {
            
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getInt("org_id"));
                row.add(rs.getString("org_name"));
                row.add(rs.getString("description"));
                row.add(rs.getString("leader_name"));
                row.add(rs.getTimestamp("create_time"));
                tableModel.addRow(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载组织列表失败：" + e.getMessage());
        }
    }

    private void showAddOrganizationDialog() {
        OrganizationDialog dialog = new OrganizationDialog((JFrame) SwingUtilities.getWindowAncestor(this), null);
        dialog.setVisible(true);
        loadOrganizations();
    }

    private void showEditOrganizationDialog(int row) {
        int orgId = (int) tableModel.getValueAt(row, 0);
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                     "SELECT * FROM organizations WHERE org_id = ?")) {
            
            stmt.setInt(1, orgId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                Organization org = new Organization();
                org.setOrgId(rs.getInt("org_id"));
                org.setOrgName(rs.getString("org_name"));
                org.setDescription(rs.getString("description"));
                org.setLeaderId(rs.getString("leader_id"));
                org.setCreateTime(rs.getTimestamp("create_time"));

                OrganizationDialog dialog = new OrganizationDialog(
                    (JFrame) SwingUtilities.getWindowAncestor(this), org);
                dialog.setVisible(true);
                loadOrganizations();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载组织信息失败：" + e.getMessage());
        }
    }

    private void deleteOrganization(int row) {
        int orgId = (int) tableModel.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this,
                "确定要删除这个组织吗？这将同时删除所有相关的成员信息！", "确认删除",
                JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = DatabaseUtil.getConnection()) {
                // 首先删除组织成员
                try (PreparedStatement stmt = conn.prepareStatement(
                        "DELETE FROM org_members WHERE org_id = ?")) {
                    stmt.setInt(1, orgId);
                    stmt.executeUpdate();
                }
                
                // 然后删除组织
                try (PreparedStatement stmt = conn.prepareStatement(
                        "DELETE FROM organizations WHERE org_id = ?")) {
                    stmt.setInt(1, orgId);
                    int result = stmt.executeUpdate();
                    
                    if (result > 0) {
                        tableModel.removeRow(row);
                        JOptionPane.showMessageDialog(this, "组织删除成功！");
                    }
                }
            } catch (SQLException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "删除组织失败：" + e.getMessage());
            }
        }
    }

    private void showMembersDialog(int row) {
        int orgId = (int) tableModel.getValueAt(row, 0);
        String orgName = (String) tableModel.getValueAt(row, 1);
        OrganizationMembersDialog dialog = new OrganizationMembersDialog(
            (JFrame) SwingUtilities.getWindowAncestor(this), orgId, orgName);
        dialog.setVisible(true);
    }

    private void showOrganizationActivitiesDialog(int row) {
        int orgId = (int) tableModel.getValueAt(row, 0);
        String orgName = (String) tableModel.getValueAt(row, 1);
        OrganizationActivitiesDialog dialog = new OrganizationActivitiesDialog(
            (JFrame) SwingUtilities.getWindowAncestor(this), orgId, orgName);
        dialog.setVisible(true);
    }
} 