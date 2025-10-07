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

public class MyActivitiesPanel extends JPanel {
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

    public MyActivitiesPanel(User user) {
        this.currentUser = user;
        setLayout(new BorderLayout());
        initializeUI();
        loadMyActivities();
    }

    private void initializeUI() {
        // 创建表格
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

        // 创建按钮
        JButton refreshButton = createStyledButton("刷新", infoColor);
        toolBar.add(refreshButton);
        refreshButton.addActionListener(e -> loadMyActivities());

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

    private void loadMyActivities() {
        tableModel.setRowCount(0);
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                     "SELECT a.*, ar.status as reg_status FROM activities a " +
                     "JOIN activity_registrations ar ON a.activity_id = ar.activity_id " +
                     "WHERE ar.user_id = ? ORDER BY a.start_time DESC")) {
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
                String status = rs.getString("reg_status");
                row.add(STATUS_MAP.getOrDefault(status, status));
                tableModel.addRow(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载我的活动失败：" + e.getMessage());
        }
    }
} 