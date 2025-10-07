package view.panels;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.awt.event.*;
import java.io.*;
import java.util.Calendar;
import utils.DatabaseConnection;

public class CreditRecordPanel extends JPanel {
    private int userId;
    private JTable creditTable;
    private DefaultTableModel tableModel;
    private JComboBox<String> academicYearCombo;
    private JComboBox<String> semesterCombo;
    private JLabel totalScoreLabel;
    
    public CreditRecordPanel(int userId) {
        this.userId = userId;
        setLayout(new BorderLayout());
        initComponents();
        loadCreditData();
    }
    
    private void initComponents() {
        // 创建顶部过滤面板
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        
        // 学年选择
        filterPanel.add(new JLabel("学年："));
        String currentYear = String.valueOf(Calendar.getInstance().get(Calendar.YEAR));
        String[] years = {"全部", (currentYear + "-" + (Integer.parseInt(currentYear) + 1))};
        academicYearCombo = new JComboBox<>(years);
        filterPanel.add(academicYearCombo);
        
        // 学期选择
        filterPanel.add(new JLabel("学期："));
        String[] semesters = {"全部", "1", "2"};
        semesterCombo = new JComboBox<>(semesters);
        filterPanel.add(semesterCombo);
        
        // 搜索按钮
        JButton searchButton = new JButton("查询");
        filterPanel.add(searchButton);
        
        // 总分显示
        totalScoreLabel = new JLabel("总分：0分");
        totalScoreLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));
        filterPanel.add(Box.createHorizontalStrut(50));
        filterPanel.add(totalScoreLabel);
        
        // 创建表格
        String[] columnNames = {"ID", "学年", "学期", "评分项目", "类别", "分数类型", "得分", "状态", "审核意见", "证明材料", "提交时间"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
            
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 6) {
                    return Double.class;
                }
                return String.class;
            }
        };
        
        creditTable = new JTable(tableModel);
        creditTable.setAutoCreateRowSorter(true);
        
        // 设置表格列宽
        creditTable.getColumnModel().getColumn(0).setPreferredWidth(50);  // ID
        creditTable.getColumnModel().getColumn(1).setPreferredWidth(100); // 学年
        creditTable.getColumnModel().getColumn(2).setPreferredWidth(50);  // 学期
        creditTable.getColumnModel().getColumn(3).setPreferredWidth(150); // 评分项目
        creditTable.getColumnModel().getColumn(4).setPreferredWidth(80);  // 类别
        creditTable.getColumnModel().getColumn(5).setPreferredWidth(80);  // 分数类型
        creditTable.getColumnModel().getColumn(6).setPreferredWidth(60);  // 得分
        creditTable.getColumnModel().getColumn(7).setPreferredWidth(80);  // 状态
        creditTable.getColumnModel().getColumn(8).setPreferredWidth(150); // 审核意见
        creditTable.getColumnModel().getColumn(9).setPreferredWidth(100); // 证明材料
        creditTable.getColumnModel().getColumn(10).setPreferredWidth(150); // 提交时间
        
        // 添加查看证明材料的功能
        creditTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int row = creditTable.getSelectedRow();
                    if (row != -1) {
                        row = creditTable.convertRowIndexToModel(row);
                        String evidenceFile = (String) tableModel.getValueAt(row, 9);
                        if (evidenceFile != null && !evidenceFile.isEmpty()) {
                            openEvidenceFile(evidenceFile);
                        }
                    }
                }
            }
        });
        
        // 创建滚动面板
        JScrollPane scrollPane = new JScrollPane(creditTable);
        
        // 添加事件监听器
        searchButton.addActionListener(e -> loadCreditData());
        academicYearCombo.addActionListener(e -> loadCreditData());
        semesterCombo.addActionListener(e -> loadCreditData());
        
        // 添加到主面板
        add(filterPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
    }
    
    private void loadCreditData() {
        tableModel.setRowCount(0);
        String selectedYear = (String) academicYearCombo.getSelectedItem();
        String selectedSemester = (String) semesterCombo.getSelectedItem();
        
        try (Connection conn = DatabaseConnection.getConnection()) {
            StringBuilder sqlBuilder = new StringBuilder();
            sqlBuilder.append("SELECT cr.id, cr.academic_year, cr.semester, cs.item_name, cs.category, ");
            sqlBuilder.append("cs.score_type, cr.score, cr.status, cr.review_comment, cr.evidence_file, ");
            sqlBuilder.append("cr.created_at ");
            sqlBuilder.append("FROM credit_records cr ");
            sqlBuilder.append("JOIN credit_standards cs ON cr.standard_id = cs.id ");
            sqlBuilder.append("JOIN students s ON cr.student_id = s.id ");
            sqlBuilder.append("WHERE s.user_id = ? ");
            
            if (!"全部".equals(selectedYear)) {
                sqlBuilder.append("AND cr.academic_year = ? ");
            }
            if (!"全部".equals(selectedSemester)) {
                sqlBuilder.append("AND cr.semester = ? ");
            }
            
            sqlBuilder.append("ORDER BY cr.created_at DESC");
            
            PreparedStatement pstmt = conn.prepareStatement(sqlBuilder.toString());
            int paramIndex = 1;
            pstmt.setInt(paramIndex++, userId);
            
            if (!"全部".equals(selectedYear)) {
                pstmt.setString(paramIndex++, selectedYear);
            }
            if (!"全部".equals(selectedSemester)) {
                pstmt.setInt(paramIndex, Integer.parseInt(selectedSemester));
            }
            
            ResultSet rs = pstmt.executeQuery();
            double totalScore = 0;
            
            while (rs.next()) {
                Object[] row = {
                    rs.getInt("id"),
                    rs.getString("academic_year"),
                    rs.getString("semester"),
                    rs.getString("item_name"),
                    rs.getString("category"),
                    getScoreTypeText(rs.getString("score_type")),
                    rs.getDouble("score"),
                    getStatusText(rs.getString("status")),
                    rs.getString("review_comment"),
                    rs.getString("evidence_file"),
                    rs.getTimestamp("created_at")
                };
                tableModel.addRow(row);
                
                // 只计算已通过的学分
                if ("approved".equals(rs.getString("status"))) {
                    totalScore += rs.getDouble("score");
                }
            }
            
            // 更新总分显示
            totalScoreLabel.setText(String.format("总分：%.2f分", totalScore));
            
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "加载学分记录失败：" + e.getMessage());
        }
    }
    
    private String getScoreTypeText(String scoreType) {
        switch (scoreType) {
            case "base": return "基础分";
            case "bonus": return "加分";
            case "deduction": return "扣分";
            default: return scoreType;
        }
    }
    
    private String getStatusText(String status) {
        switch (status) {
            case "pending": return "待审核";
            case "approved": return "已通过";
            case "rejected": return "已驳回";
            default: return status;
        }
    }
    
    private void openEvidenceFile(String fileName) {
        File file = new File("evidence", fileName);
        if (file.exists()) {
            try {
                Desktop.getDesktop().open(file);
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, "打开文件失败：" + e.getMessage());
            }
        } else {
            JOptionPane.showMessageDialog(this, "找不到证明材料文件");
        }
    }
} 