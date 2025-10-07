package view;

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

public class ActivityListPanel extends JPanel {
    private User currentUser;
    private JTable activityTable;
    private DefaultTableModel tableModel;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm");
    private Color primaryColor = new Color(65, 105, 225);
    private Color successColor = new Color(46, 139, 87);
    private Color warningColor = new Color(255, 140, 0);
    private Color infoColor = new Color(100, 149, 237);

    private static final Map<String, String> STATUS_MAP = new HashMap<>();
    
    static {
        STATUS_MAP.put("registered", "已报名");
        STATUS_MAP.put("attended", "已签到");
        STATUS_MAP.put("completed", "已完成");
    }

    public ActivityListPanel(User user) {
        this.currentUser = user;
        setLayout(new BorderLayout());
        initializeUI();
        loadActivities();
    }

    private void initializeUI() {
        // 创建表格
        String[] columnNames = {"ID", "标题", "开始时间", "结束时间", "地点", "学分", "状态", "操作"};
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

        // 创建按钮
        JButton refreshButton = createStyledButton("刷新", infoColor);
        JButton applyButton = createStyledButton("申请发布活动", primaryColor);

        toolBar.add(refreshButton);
        toolBar.add(applyButton);

        // 添加按钮事件
        refreshButton.addActionListener(e -> loadActivities());
        applyButton.addActionListener(e -> showApplyActivityDialog());

        // 鼠标点击操作列弹出报名/签到
        activityTable.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int row = activityTable.rowAtPoint(evt.getPoint());
                int col = activityTable.columnAtPoint(evt.getPoint());
                if (col == 7) {
                    handleAction(row);
                }
            }
        });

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

    private void loadActivities() {
        tableModel.setRowCount(0);
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                     "SELECT a.*, ar.status as reg_status FROM activities a " +
                     "LEFT JOIN activity_registrations ar ON a.activity_id = ar.activity_id AND ar.user_id = ? " +
                     "ORDER BY a.start_time DESC")) {
            stmt.setString(1, currentUser.getUserId());
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getInt("activity_id"));
                row.add(rs.getString("title"));
                row.add(dateFormat.format(rs.getTimestamp("start_time")));
                row.add(dateFormat.format(rs.getTimestamp("end_time")));
                row.add(rs.getString("location"));
                row.add(rs.getDouble("credit"));
                String regStatus = rs.getString("reg_status");
                row.add(regStatus == null ? "未报名" : STATUS_MAP.getOrDefault(regStatus, regStatus));
                if (regStatus == null) {
                    row.add("报名");
                } else if ("registered".equals(regStatus)) {
                    row.add("签到");
                } else if ("attended".equals(regStatus) || "completed".equals(regStatus)) {
                    row.add("已完成");
                } else {
                    row.add("-");
                }
                tableModel.addRow(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载活动失败：" + e.getMessage());
        }
    }

    private void handleAction(int row) {
        int activityId = (int) tableModel.getValueAt(row, 0);
        String status = (String) tableModel.getValueAt(row, 6);
        String action = (String) tableModel.getValueAt(row, 7);
        if ("报名".equals(action)) {
            registerActivity(activityId);
        } else if ("签到".equals(action)) {
            attendActivity(activityId);
        }
    }

    private void registerActivity(int activityId) {
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                     "INSERT INTO activity_registrations (activity_id, user_id, status) VALUES (?, ?, 'registered')")) {
            stmt.setInt(1, activityId);
            stmt.setString(2, currentUser.getUserId());
            stmt.executeUpdate();
            JOptionPane.showMessageDialog(this, "报名成功！");
            loadActivities();
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "报名失败：" + e.getMessage());
        }
    }

    private void attendActivity(int activityId) {
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                     "UPDATE activity_registrations SET status = 'attended' WHERE activity_id = ? AND user_id = ?")) {
            stmt.setInt(1, activityId);
            stmt.setString(2, currentUser.getUserId());
            int updated = stmt.executeUpdate();
            if (updated > 0) {
                JOptionPane.showMessageDialog(this, "签到成功！");
            }
            loadActivities();
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "签到失败：" + e.getMessage());
        }
    }

    private void showApplyActivityDialog() {
        ActivityDialog dialog = new ActivityDialog((JFrame) SwingUtilities.getWindowAncestor(this), currentUser, null, "pending");
        dialog.setVisible(true);
        loadActivities();
    }
} 