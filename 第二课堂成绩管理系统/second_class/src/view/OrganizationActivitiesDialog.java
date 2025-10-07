package view;

import model.Activity;
import util.DatabaseUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Vector;

public class OrganizationActivitiesDialog extends JDialog {
    private int orgId;
    private String orgName;
    private JTable activityTable;
    private DefaultTableModel tableModel;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm");

    public OrganizationActivitiesDialog(JFrame parent, int orgId, String orgName) {
        super(parent, orgName + " - 活动管理", true);
        this.orgId = orgId;
        this.orgName = orgName;
        setSize(800, 500);
        setLocationRelativeTo(parent);
        initializeUI();
        loadActivities();
    }

    private void initializeUI() {
        setLayout(new BorderLayout());
        String[] columnNames = {"ID", "标题", "开始时间", "结束时间", "地点", "学分", "状态"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        activityTable = new JTable(tableModel);
        activityTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel toolBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addButton = new JButton("添加活动");
        JButton editButton = new JButton("编辑活动");
        JButton deleteButton = new JButton("删除活动");
        JButton refreshButton = new JButton("刷新");
        JButton closeButton = new JButton("关闭");

        toolBar.add(addButton);
        toolBar.add(editButton);
        toolBar.add(deleteButton);
        toolBar.add(refreshButton);
        toolBar.add(closeButton);

        add(toolBar, BorderLayout.NORTH);
        add(new JScrollPane(activityTable), BorderLayout.CENTER);

        addButton.addActionListener(e -> showAddActivityDialog());
        editButton.addActionListener(e -> showEditActivityDialog());
        deleteButton.addActionListener(e -> deleteActivity());
        refreshButton.addActionListener(e -> loadActivities());
        closeButton.addActionListener(e -> dispose());
    }

    private void loadActivities() {
        tableModel.setRowCount(0);
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                     "SELECT * FROM activities WHERE org_id = ? ORDER BY start_time DESC")) {
            stmt.setInt(1, orgId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getInt("activity_id"));
                row.add(rs.getString("title"));
                row.add(dateFormat.format(rs.getTimestamp("start_time")));
                row.add(dateFormat.format(rs.getTimestamp("end_time")));
                row.add(rs.getString("location"));
                row.add(rs.getDouble("credit"));
                row.add(rs.getString("status"));
                tableModel.addRow(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载活动失败：" + e.getMessage());
        }
    }

    private void showAddActivityDialog() {
        ActivityDialog dialog = new ActivityDialog((JFrame) getParent(), null, null, "approved", orgId, orgName, true);
        dialog.setVisible(true);
        loadActivities();
    }

    private void showEditActivityDialog() {
        int selectedRow = activityTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请先选择一个活动！");
            return;
        }
        int activityId = (int) tableModel.getValueAt(selectedRow, 0);
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                     "SELECT * FROM activities WHERE activity_id = ?")) {
            stmt.setInt(1, activityId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                Activity activity = new Activity();
                activity.setActivityId(rs.getInt("activity_id"));
                activity.setTitle(rs.getString("title"));
                activity.setDescription(rs.getString("description"));
                activity.setStartTime(rs.getTimestamp("start_time"));
                activity.setEndTime(rs.getTimestamp("end_time"));
                activity.setLocation(rs.getString("location"));
                activity.setCredit(rs.getDouble("credit"));
                activity.setStatus(rs.getString("status"));
                activity.setOrgId(rs.getInt("org_id"));
                activity.setCreatorId(rs.getString("creator_id"));
                activity.setCreateTime(rs.getTimestamp("create_time"));
                ActivityDialog dialog = new ActivityDialog((JFrame) getParent(), null, activity, null, orgId, orgName, true);
                dialog.setVisible(true);
                loadActivities();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载活动信息失败：" + e.getMessage());
        }
    }

    private void deleteActivity() {
        int selectedRow = activityTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请先选择一个活动！");
            return;
        }
        int activityId = (int) tableModel.getValueAt(selectedRow, 0);
        int confirm = JOptionPane.showConfirmDialog(this,
                "确定要删除这个活动吗？", "确认删除",
                JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = DatabaseUtil.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(
                         "DELETE FROM activities WHERE activity_id = ?")) {
                stmt.setInt(1, activityId);
                int result = stmt.executeUpdate();
                if (result > 0) {
                    tableModel.removeRow(selectedRow);
                    JOptionPane.showMessageDialog(this, "活动删除成功！");
                }
            } catch (SQLException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "删除活动失败：" + e.getMessage());
            }
        }
    }
} 