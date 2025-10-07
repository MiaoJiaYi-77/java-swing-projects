package view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.FileWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Vector;
import utils.DatabaseConnection;

public class StatisticsPanel extends JPanel {
    private JTable statisticsTable;
    private DefaultTableModel tableModel;
    private JComboBox<String> statusFilter;
    private JComboBox<String> gradeFilter;
    private Map<String, String> filterConditions;

    public StatisticsPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(Color.WHITE);

        // 创建标题
        JLabel titleLabel = new JLabel("学分统计", SwingConstants.LEFT);
        titleLabel.setFont(new Font("微软雅黑", Font.PLAIN, 24));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        add(titleLabel, BorderLayout.NORTH);

        // 创建主面板
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(0, 20, 20, 20));

        // 创建过滤器面板
        createFilterPanel(mainPanel);

        // 创建表格面板
        createTablePanel(mainPanel);

        add(mainPanel, BorderLayout.CENTER);

        // 初始化过滤条件
        filterConditions = new HashMap<>();
        
        // 加载数据
        loadStatisticsData();
    }

    private void createFilterPanel(JPanel mainPanel) {
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 5));
        filterPanel.setBackground(Color.WHITE);

        // 状态过滤器
        JLabel statusLabel = new JLabel("审核状态:");
        statusFilter = new JComboBox<>(new String[]{"全部", "待审核", "已通过", "已驳回"});
        statusFilter.addActionListener(e -> applyFilters());

        // 成绩等级过滤器
        JLabel gradeLabel = new JLabel("成绩等级:");
        gradeFilter = new JComboBox<>(new String[]{"全部", "优秀", "良好", "合格", "不合格"});
        gradeFilter.addActionListener(e -> applyFilters());

        // 导出按钮
        JButton exportButton = new JButton("导出统计");
        exportButton.setBackground(new Color(51, 122, 183));
        exportButton.setForeground(Color.WHITE);
        exportButton.setFocusPainted(false);
        exportButton.addActionListener(this::exportStatistics);

        filterPanel.add(statusLabel);
        filterPanel.add(statusFilter);
        filterPanel.add(gradeLabel);
        filterPanel.add(gradeFilter);
        filterPanel.add(exportButton);

        mainPanel.add(filterPanel, BorderLayout.NORTH);
    }

    private void createTablePanel(JPanel mainPanel) {
        // 创建表格模型
        String[] columnNames = {
            "学生ID", "学生姓名", "学号", "所属院系", "指导教师", 
            "申请项目", "申请学分", "获得学分", "审核状态", "成绩等级", 
            "申请时间", "审核时间"
        };
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        statisticsTable = new JTable(tableModel);
        statisticsTable.getTableHeader().setFont(new Font("微软雅黑", Font.BOLD, 12));
        statisticsTable.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        statisticsTable.setRowHeight(25);
        statisticsTable.setAutoCreateRowSorter(true);

        // 设置表格的滚动面板
        JScrollPane scrollPane = new JScrollPane(statisticsTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        mainPanel.add(scrollPane, BorderLayout.CENTER);
    }

    private void loadStatisticsData() {
        tableModel.setRowCount(0);
        StringBuilder sql = new StringBuilder(
            "SELECT ca.*, u1.name as student_name, u1.student_id, u1.department, " +
            "u2.name as teacher_name, cs.item_name " +
            "FROM credit_applications ca " +
            "JOIN users u1 ON ca.student_id = u1.id " +
            "JOIN users u2 ON ca.teacher_id = u2.id " +
            "JOIN credit_standards cs ON ca.standard_id = cs.id " +
            "WHERE 1=1"
        );

        // 添加过滤条件
        if (filterConditions.containsKey("status")) {
            sql.append(" AND ca.status = ?");
        }
        if (filterConditions.containsKey("grade")) {
            sql.append(" AND ca.grade = ?");
        }

        sql.append(" ORDER BY ca.applied_at DESC");

        try (Connection conn = DatabaseConnection.getConnection()) {
            PreparedStatement pstmt = conn.prepareStatement(sql.toString());
            
            // 设置过滤参数
            int paramIndex = 1;
            if (filterConditions.containsKey("status")) {
                pstmt.setString(paramIndex++, filterConditions.get("status"));
            }
            if (filterConditions.containsKey("grade")) {
                pstmt.setString(paramIndex, filterConditions.get("grade"));
            }

            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Object[] row = {
                    rs.getInt("student_id"),
                    rs.getString("student_name"),
                    rs.getString("student_id"),
                    rs.getString("department"),
                    rs.getString("teacher_name"),
                    rs.getString("item_name"),
                    rs.getDouble("applied_credits"),
                    rs.getDouble("approved_credits"),
                    getStatusDisplay(rs.getString("status")),
                    rs.getString("grade"),
                    rs.getTimestamp("applied_at"),
                    rs.getTimestamp("approved_at")
                };
                tableModel.addRow(row);
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                "加载统计数据失败：" + e.getMessage(),
                "错误",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private String getStatusDisplay(String status) {
        switch (status) {
            case "pending": return "待审核";
            case "approved": return "已通过";
            case "rejected": return "已驳回";
            default: return status;
        }
    }

    private void applyFilters() {
        filterConditions.clear();

        String status = statusFilter.getSelectedItem().toString();
        if (!"全部".equals(status)) {
            String dbStatus = "";
            switch (status) {
                case "待审核": dbStatus = "pending"; break;
                case "已通过": dbStatus = "approved"; break;
                case "已驳回": dbStatus = "rejected"; break;
            }
            filterConditions.put("status", dbStatus);
        }

        String grade = gradeFilter.getSelectedItem().toString();
        if (!"全部".equals(grade)) {
            filterConditions.put("grade", grade);
        }

        loadStatisticsData();
    }

    private void exportStatistics(ActionEvent e) {
        try {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("选择保存位置");
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd_HHmmss");
            String defaultFileName = "学分统计_" + dateFormat.format(new Date()) + ".csv";
            fileChooser.setSelectedFile(new java.io.File(defaultFileName));

            if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                String filePath = fileChooser.getSelectedFile().getAbsolutePath();
                if (!filePath.toLowerCase().endsWith(".csv")) {
                    filePath += ".csv";
                }

                try (FileWriter writer = new FileWriter(filePath)) {
                    // 写入 UTF-8 BOM
                    writer.write('\ufeff');

                    // 写入表头
                    for (int i = 0; i < tableModel.getColumnCount(); i++) {
                        writer.write("\"" + tableModel.getColumnName(i) + "\"");
                        if (i < tableModel.getColumnCount() - 1) {
                            writer.write(",");
                        }
                    }
                    writer.write("\n");

                    // 写入数据
                    for (int row = 0; row < tableModel.getRowCount(); row++) {
                        for (int col = 0; col < tableModel.getColumnCount(); col++) {
                            String value = tableModel.getValueAt(row, col) != null ? 
                                         tableModel.getValueAt(row, col).toString() : "";
                            writer.write("\"" + value.replace("\"", "\"\"") + "\"");
                            if (col < tableModel.getColumnCount() - 1) {
                                writer.write(",");
                            }
                        }
                        writer.write("\n");
                    }

                    JOptionPane.showMessageDialog(this,
                        "导出成功！\n文件保存在：" + filePath,
                        "提示",
                        JOptionPane.INFORMATION_MESSAGE);
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this,
                "导出失败：" + ex.getMessage(),
                "错误",
                JOptionPane.ERROR_MESSAGE);
        }
    }
} 