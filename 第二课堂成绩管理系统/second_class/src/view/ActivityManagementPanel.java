package view;

import model.Activity;
import model.User;
import util.DatabaseUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Vector;
import java.util.HashMap;
import java.util.Map;

public class ActivityManagementPanel extends JPanel {
    private JTable activityTable;
    private DefaultTableModel tableModel;
    private User currentUser;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm");
    private static final Map<String, String> STATUS_MAP = new HashMap<>();
    
    static {
        STATUS_MAP.put("pending", "待审核");
        STATUS_MAP.put("approved", "已通过");
        STATUS_MAP.put("rejected", "已驳回");
        STATUS_MAP.put("published", "已发布");
    }

    public ActivityManagementPanel(User user) {
        this.currentUser = user;
        setLayout(new BorderLayout());
        initializeUI();
        loadActivities();
    }

    private void initializeUI() {
        // 创建表格模型
        String[] columnNames = {"ID", "标题", "开始时间", "结束时间", "地点", "学分", "状态"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        activityTable = new JTable(tableModel);
        activityTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // 设置表格样式
        activityTable.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        activityTable.setRowHeight(30);
        activityTable.setIntercellSpacing(new Dimension(10, 5));
        activityTable.setShowGrid(true);
        activityTable.setGridColor(new Color(230, 230, 230));
        
        // 设置表头样式
        JTableHeader header = activityTable.getTableHeader();
        header.setFont(new Font("微软雅黑", Font.BOLD, 12));
        header.setBackground(new Color(240, 240, 240));
        header.setForeground(Color.BLACK);
        header.setPreferredSize(new Dimension(header.getWidth(), 35));
        
        // 设置单元格居中对齐
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < activityTable.getColumnCount(); i++) {
            activityTable.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        // 创建工具栏
        JPanel toolBar = new JPanel();
        toolBar.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 10));
        toolBar.setBackground(new Color(245, 245, 245));
        toolBar.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        JButton addButton = createStyledButton("添加活动", new Color(65, 105, 225));
        JButton editButton = createStyledButton("编辑活动", new Color(46, 139, 87));
        JButton deleteButton = createStyledButton("删除活动", new Color(220, 20, 60));
        JButton refreshButton = createStyledButton("刷新", new Color(100, 149, 237));

        toolBar.add(addButton);
        toolBar.add(editButton);
        toolBar.add(deleteButton);
        toolBar.add(refreshButton);

        // 添加按钮事件
        addButton.addActionListener(e -> showAddActivityDialog());
        editButton.addActionListener(e -> {
            int selectedRow = activityTable.getSelectedRow();
            if (selectedRow != -1) {
                showEditActivityDialog(selectedRow);
            } else {
                showWarningMessage("请先选择一个活动！");
            }
        });
        deleteButton.addActionListener(e -> {
            int selectedRow = activityTable.getSelectedRow();
            if (selectedRow != -1) {
                deleteActivity(selectedRow);
            } else {
                showWarningMessage("请先选择一个活动！");
            }
        });
        refreshButton.addActionListener(e -> loadActivities());

        // 添加组件到面板
        add(toolBar, BorderLayout.NORTH);
        JScrollPane scrollPane = new JScrollPane(activityTable);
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

    private void loadActivities() {
        tableModel.setRowCount(0);
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                     "SELECT * FROM activities ORDER BY create_time DESC")) {
            
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getInt("activity_id"));
                row.add(rs.getString("title"));
                row.add(dateFormat.format(rs.getTimestamp("start_time")));
                row.add(dateFormat.format(rs.getTimestamp("end_time")));
                row.add(rs.getString("location"));
                row.add(rs.getDouble("credit"));
                String status = rs.getString("status");
                row.add(STATUS_MAP.getOrDefault(status, status));
                tableModel.addRow(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            showWarningMessage("加载活动列表失败：" + e.getMessage());
        }
    }

    private void showAddActivityDialog() {
        ActivityDialog dialog = new ActivityDialog((JFrame) SwingUtilities.getWindowAncestor(this), currentUser, null);
        dialog.setVisible(true);
        loadActivities(); // 刷新活动列表
    }

    private void showEditActivityDialog(int row) {
        int activityId = (int) tableModel.getValueAt(row, 0);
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

                ActivityDialog dialog = new ActivityDialog((JFrame) SwingUtilities.getWindowAncestor(this), currentUser, activity);
                dialog.setVisible(true);
                loadActivities(); // 刷新活动列表
            }
        } catch (SQLException e) {
            e.printStackTrace();
            showWarningMessage("加载活动信息失败：" + e.getMessage());
        }
    }

    private void deleteActivity(int row) {
        int activityId = (int) tableModel.getValueAt(row, 0);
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
                    tableModel.removeRow(row);
                    showWarningMessage("活动删除成功！");
                }
            } catch (SQLException e) {
                e.printStackTrace();
                showWarningMessage("删除活动失败：" + e.getMessage());
            }
        }
    }
} 