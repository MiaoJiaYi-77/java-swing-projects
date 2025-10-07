package view;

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

public class StudentTranscriptDialog extends JDialog {
    private JTable transcriptTable;
    private DefaultTableModel tableModel;
    private final String userId;
    private final String studentName;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm");
    private JLabel totalCreditLabel;
    private Color primaryColor = new Color(65, 105, 225);
    private Color successColor = new Color(46, 139, 87);
    private Color warningColor = new Color(255, 140, 0);
    private Color infoColor = new Color(100, 149, 237);

    private static final Map<String, String> STATUS_MAP = new HashMap<>();
    
    static {
        STATUS_MAP.put("registered", "已报名");
        STATUS_MAP.put("attended", "已签到");
        STATUS_MAP.put("completed", "已完成");
        STATUS_MAP.put("approved", "已通过");
    }

    public StudentTranscriptDialog(JFrame parent, String userId, String studentName) {
        super(parent, studentName + " - 成绩单", true);
        this.userId = userId;
        this.studentName = studentName;
        
        initializeUI();
        loadTranscript();
    }

    private void initializeUI() {
        setSize(800, 500);
        setLocationRelativeTo(getParent());

        // 创建内容面板
        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(Color.WHITE);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 创建表格模型
        String[] columnNames = {"类型", "名称", "学分", "状态", "获得时间"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        transcriptTable = new JTable(tableModel);
        transcriptTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // 设置表格样式
        transcriptTable.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        transcriptTable.setRowHeight(30);
        transcriptTable.setIntercellSpacing(new Dimension(10, 5));
        transcriptTable.setShowGrid(true);
        transcriptTable.setGridColor(new Color(230, 230, 230));
        
        // 设置表头样式
        JTableHeader header = transcriptTable.getTableHeader();
        header.setFont(new Font("微软雅黑", Font.BOLD, 12));
        header.setBackground(new Color(240, 240, 240));
        header.setForeground(Color.BLACK);
        header.setPreferredSize(new Dimension(header.getWidth(), 35));
        
        // 设置单元格居中对齐
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < transcriptTable.getColumnCount(); i++) {
            transcriptTable.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        // 创建工具栏
        JPanel toolBar = new JPanel();
        toolBar.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 10));
        toolBar.setBackground(new Color(245, 245, 245));
        toolBar.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        // 创建总学分标签
        totalCreditLabel = new JLabel("总学分：0.0");
        totalCreditLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));
        toolBar.add(totalCreditLabel);
        toolBar.add(Box.createHorizontalStrut(20));

        // 创建按钮
        JButton exportButton = createStyledButton("导出成绩单", primaryColor);
        JButton refreshButton = createStyledButton("刷新", infoColor);
        toolBar.add(exportButton);
        toolBar.add(refreshButton);

        // 添加按钮事件
        exportButton.addActionListener(e -> exportTranscript());
        refreshButton.addActionListener(e -> loadTranscript());

        // 创建底部按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(Color.WHITE);
        JButton closeButton = createStyledButton("关闭", warningColor);
        closeButton.addActionListener(e -> dispose());
        buttonPanel.add(closeButton);

        // 添加组件到内容面板
        contentPanel.add(toolBar, BorderLayout.NORTH);
        JScrollPane scrollPane = new JScrollPane(transcriptTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        contentPanel.add(scrollPane, BorderLayout.CENTER);
        contentPanel.add(buttonPanel, BorderLayout.SOUTH);

        // 设置内容面板
        setContentPane(contentPanel);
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

    private void loadTranscript() {
        tableModel.setRowCount(0);
        double totalCredit = 0.0;

        try (Connection conn = DatabaseUtil.getConnection()) {
            // 加载活动记录
            try (PreparedStatement stmt = conn.prepareStatement(
                    "SELECT a.title, a.credit, ar.status, ar.register_time " +
                    "FROM activities a " +
                    "JOIN activity_registrations ar ON a.activity_id = ar.activity_id " +
                    "WHERE ar.user_id = ? AND ar.status = 'completed'")) {
                
                stmt.setString(1, userId);
                ResultSet rs = stmt.executeQuery();
                
                while (rs.next()) {
                    Vector<Object> row = new Vector<>();
                    row.add("活动");
                    row.add(rs.getString("title"));
                    double credit = rs.getDouble("credit");
                    row.add(credit);
                    String status = rs.getString("status");
                    row.add(STATUS_MAP.getOrDefault(status, status));
                    row.add(dateFormat.format(rs.getTimestamp("register_time")));
                    tableModel.addRow(row);
                    totalCredit += credit;
                }
            }

            // 加载证书记录
            try (PreparedStatement stmt = conn.prepareStatement(
                    "SELECT * FROM certificates WHERE user_id = ? AND status = 'approved'")) {
                
                stmt.setString(1, userId);
                ResultSet rs = stmt.executeQuery();
                
                while (rs.next()) {
                    Vector<Object> row = new Vector<>();
                    row.add("证书");
                    row.add(rs.getString("title"));
                    double credit = rs.getDouble("credit");
                    row.add(credit);
                    String status = rs.getString("status");
                    row.add(STATUS_MAP.getOrDefault(status, status));
                    row.add(dateFormat.format(rs.getTimestamp("create_time")));
                    tableModel.addRow(row);
                    totalCredit += credit;
                }
            }

            totalCreditLabel.setText(String.format("总学分：%.1f", totalCredit));
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载成绩单失败：" + e.getMessage());
        }
    }

    private void exportTranscript() {
        try {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("导出成绩单");
            fileChooser.setSelectedFile(new java.io.File(studentName + "_成绩单.txt"));
            
            if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                java.io.File file = fileChooser.getSelectedFile();
                try (java.io.PrintWriter writer = new java.io.PrintWriter(file, "UTF-8")) {
                    writer.println("学生成绩单");
                    writer.println("学号：" + userId);
                    writer.println("姓名：" + studentName);
                    writer.println("总学分：" + totalCreditLabel.getText().substring(4));
                    writer.println("\n类型\t名称\t学分\t状态\t获得时间");
                    
                    for (int i = 0; i < tableModel.getRowCount(); i++) {
                        for (int j = 0; j < tableModel.getColumnCount(); j++) {
                            writer.print(tableModel.getValueAt(i, j));
                            writer.print("\t");
                        }
                        writer.println();
                    }
                }
                
                JOptionPane.showMessageDialog(this, "成绩单导出成功！");
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "导出成绩单失败：" + e.getMessage());
        }
    }
} 