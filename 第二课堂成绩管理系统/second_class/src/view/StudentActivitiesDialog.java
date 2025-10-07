package view;

import util.DatabaseUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Vector;

public class StudentActivitiesDialog extends JDialog {
    private JTable activityTable;
    private DefaultTableModel tableModel;
    private final String userId;
    private final String studentName;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm");

    public StudentActivitiesDialog(JFrame parent, String userId, String studentName) {
        super(parent, studentName + " - 活动记录", true);
        this.userId = userId;
        this.studentName = studentName;
        
        initializeUI();
        loadActivities();
    }

    private void initializeUI() {
        setSize(800, 400);
        setLocationRelativeTo(getParent());
        setLayout(new BorderLayout());

        // 创建表格模型
        String[] columnNames = {"活动ID", "活动名称", "开始时间", "结束时间", "地点", "学分", "状态"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        activityTable = new JTable(tableModel);
        activityTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // 创建工具栏
        JPanel toolBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton viewDetailsButton = new JButton("查看详情");
        JButton refreshButton = new JButton("刷新");

        toolBar.add(viewDetailsButton);
        toolBar.add(refreshButton);

        // 添加按钮事件
        viewDetailsButton.addActionListener(e -> {
            int selectedRow = activityTable.getSelectedRow();
            if (selectedRow != -1) {
                showActivityDetails(selectedRow);
            } else {
                JOptionPane.showMessageDialog(this, "请先选择一个活动！");
            }
        });
        refreshButton.addActionListener(e -> loadActivities());

        // 添加组件到对话框
        add(toolBar, BorderLayout.NORTH);
        add(new JScrollPane(activityTable), BorderLayout.CENTER);

        // 添加关闭按钮
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton closeButton = new JButton("关闭");
        closeButton.addActionListener(e -> dispose());
        buttonPanel.add(closeButton);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void loadActivities() {
        tableModel.setRowCount(0);
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                     "SELECT a.*, ar.status as registration_status " +
                     "FROM activities a " +
                     "JOIN activity_registrations ar ON a.activity_id = ar.activity_id " +
                     "WHERE ar.user_id = ? " +
                     "ORDER BY a.start_time DESC")) {
            
            stmt.setString(1, userId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getInt("activity_id"));
                row.add(rs.getString("title"));
                row.add(dateFormat.format(rs.getTimestamp("start_time")));
                row.add(dateFormat.format(rs.getTimestamp("end_time")));
                row.add(rs.getString("location"));
                row.add(rs.getDouble("credit"));
                row.add(rs.getString("registration_status"));
                tableModel.addRow(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载活动记录失败：" + e.getMessage());
        }
    }

    private void showActivityDetails(int row) {
        int activityId = (int) tableModel.getValueAt(row, 0);
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                     "SELECT * FROM activities WHERE activity_id = ?")) {
            
            stmt.setInt(1, activityId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                StringBuilder details = new StringBuilder();
                details.append("活动名称：").append(rs.getString("title")).append("\n\n");
                details.append("活动描述：").append(rs.getString("description")).append("\n\n");
                details.append("开始时间：").append(dateFormat.format(rs.getTimestamp("start_time"))).append("\n");
                details.append("结束时间：").append(dateFormat.format(rs.getTimestamp("end_time"))).append("\n");
                details.append("地点：").append(rs.getString("location")).append("\n");
                details.append("学分：").append(rs.getDouble("credit")).append("\n");
                details.append("状态：").append(rs.getString("status"));

                JTextArea textArea = new JTextArea(details.toString());
                textArea.setEditable(false);
                textArea.setLineWrap(true);
                textArea.setWrapStyleWord(true);
                
                JScrollPane scrollPane = new JScrollPane(textArea);
                scrollPane.setPreferredSize(new Dimension(400, 300));

                JOptionPane.showMessageDialog(this, scrollPane, "活动详情",
                    JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载活动详情失败：" + e.getMessage());
        }
    }
} 