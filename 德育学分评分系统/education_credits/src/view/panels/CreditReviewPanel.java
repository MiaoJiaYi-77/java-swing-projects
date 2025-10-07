package view.panels;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.awt.event.*;
import java.io.File;
import java.io.IOException;
import utils.DatabaseConnection;

public class CreditReviewPanel extends JPanel {
    private int teacherId;
    private JTable creditTable;
    private DefaultTableModel tableModel;
    private JComboBox<String> statusFilter;
    private JTextField studentSearchField;
    private JLabel totalScoreLabel;
    
    public CreditReviewPanel(int teacherId) {
        this.teacherId = teacherId;
        setLayout(new BorderLayout());
        initComponents();
        loadCreditRecords();
    }
    
    private void initComponents() {
        // 创建顶部过滤面板
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        
        // 状态过滤
        filterPanel.add(new JLabel("状态："));
        String[] statuses = {"全部", "待审核", "已通过", "已驳回"};
        statusFilter = new JComboBox<>(statuses);
        filterPanel.add(statusFilter);
        
        // 学生搜索
        filterPanel.add(new JLabel("学生搜索："));
        studentSearchField = new JTextField(15);
        filterPanel.add(studentSearchField);
        
        // 搜索按钮
        JButton searchButton = new JButton("查询");
        filterPanel.add(searchButton);
        
        // 总分显示
        totalScoreLabel = new JLabel("总计已通过学分：0分");
        totalScoreLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));
        filterPanel.add(Box.createHorizontalStrut(50));
        filterPanel.add(totalScoreLabel);
        
        // 创建表格
        String[] columnNames = {"ID", "学生姓名", "学号", "班级", "评分项目", "类别", "分数类型", 
                              "申请分数", "状态", "证明材料", "提交时间"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        creditTable = new JTable(tableModel);
        creditTable.setAutoCreateRowSorter(true);
        
        // 设置表格列宽
        creditTable.getColumnModel().getColumn(0).setPreferredWidth(50);   // ID
        creditTable.getColumnModel().getColumn(1).setPreferredWidth(80);   // 学生姓名
        creditTable.getColumnModel().getColumn(2).setPreferredWidth(100);  // 学号
        creditTable.getColumnModel().getColumn(3).setPreferredWidth(100);  // 班级
        creditTable.getColumnModel().getColumn(4).setPreferredWidth(150);  // 评分项目
        creditTable.getColumnModel().getColumn(5).setPreferredWidth(80);   // 类别
        creditTable.getColumnModel().getColumn(6).setPreferredWidth(80);   // 分数类型
        creditTable.getColumnModel().getColumn(7).setPreferredWidth(80);   // 申请分数
        creditTable.getColumnModel().getColumn(8).setPreferredWidth(80);   // 状态
        creditTable.getColumnModel().getColumn(9).setPreferredWidth(100);  // 证明材料
        creditTable.getColumnModel().getColumn(10).setPreferredWidth(150); // 提交时间
        
        // 添加表格点击事件
        creditTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = creditTable.getSelectedRow();
                if (row != -1) {
                    if (e.getClickCount() == 2) {
                        // 双击查看证明材料
                        row = creditTable.convertRowIndexToModel(row);
                        String evidenceFile = (String) tableModel.getValueAt(row, 9);
                        if (evidenceFile != null && !evidenceFile.isEmpty()) {
                            openEvidenceFile(evidenceFile);
                        }
                    } else if (e.getClickCount() == 1) {
                        // 单击显示审核对话框
                        showReviewDialog(row);
                    }
                }
            }
        });
        
        // 创建滚动面板
        JScrollPane scrollPane = new JScrollPane(creditTable);
        
        // 添加事件监听器
        searchButton.addActionListener(e -> loadCreditRecords());
        statusFilter.addActionListener(e -> loadCreditRecords());
        studentSearchField.addActionListener(e -> loadCreditRecords());
        
        // 添加到主面板
        add(filterPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
    }
    
    private void loadCreditRecords() {
        tableModel.setRowCount(0);
        String selectedStatus = (String) statusFilter.getSelectedItem();
        String searchText = studentSearchField.getText().trim();
        
        try (Connection conn = DatabaseConnection.getConnection()) {
            StringBuilder sqlBuilder = new StringBuilder();
            sqlBuilder.append("SELECT cr.id, u.name as student_name, s.student_number, ");
            sqlBuilder.append("c.class_name, cs.item_name, cs.category, cs.score_type, ");
            sqlBuilder.append("cr.score, cr.status, cr.evidence_file, cr.created_at ");
            sqlBuilder.append("FROM credit_records cr ");
            sqlBuilder.append("JOIN students s ON cr.student_id = s.id ");
            sqlBuilder.append("JOIN users u ON s.user_id = u.id ");
            sqlBuilder.append("JOIN classes c ON s.class_id = c.id ");
            sqlBuilder.append("JOIN credit_standards cs ON cr.standard_id = cs.id ");
            sqlBuilder.append("WHERE (c.head_teacher_id = ? OR c.counselor_id = ?) ");
            
            if (!"全部".equals(selectedStatus)) {
                sqlBuilder.append("AND cr.status = ? ");
            }
            
            if (!searchText.isEmpty()) {
                sqlBuilder.append("AND (u.name LIKE ? OR s.student_number LIKE ?) ");
            }
            
            sqlBuilder.append("ORDER BY cr.created_at DESC");
            
            PreparedStatement pstmt = conn.prepareStatement(sqlBuilder.toString());
            int paramIndex = 1;
            pstmt.setInt(paramIndex++, teacherId);
            pstmt.setInt(paramIndex++, teacherId);
            
            if (!"全部".equals(selectedStatus)) {
                pstmt.setString(paramIndex++, getStatusValue(selectedStatus));
            }
            
            if (!searchText.isEmpty()) {
                String searchPattern = "%" + searchText + "%";
                pstmt.setString(paramIndex++, searchPattern);
                pstmt.setString(paramIndex, searchPattern);
            }
            
            ResultSet rs = pstmt.executeQuery();
            double totalScore = 0;
            
            while (rs.next()) {
                Object[] row = {
                    rs.getInt("id"),
                    rs.getString("student_name"),
                    rs.getString("student_number"),
                    rs.getString("class_name"),
                    rs.getString("item_name"),
                    rs.getString("category"),
                    getScoreTypeText(rs.getString("score_type")),
                    rs.getDouble("score"),
                    getStatusText(rs.getString("status")),
                    rs.getString("evidence_file"),
                    rs.getTimestamp("created_at")
                };
                tableModel.addRow(row);
                
                if ("approved".equals(rs.getString("status"))) {
                    totalScore += rs.getDouble("score");
                }
            }
            
            totalScoreLabel.setText(String.format("总计已通过学分：%.2f分", totalScore));
            
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "加载学分记录失败：" + e.getMessage());
        }
    }
    
    private void showReviewDialog(int row) {
        row = creditTable.convertRowIndexToModel(row);
        int recordId = (int) tableModel.getValueAt(row, 0);
        String studentName = (String) tableModel.getValueAt(row, 1);
        String itemName = (String) tableModel.getValueAt(row, 4);
        double requestedScore = (double) tableModel.getValueAt(row, 7);
        String currentStatus = getStatusValue((String) tableModel.getValueAt(row, 8));
        
        // 如果已经审核过，显示详情而不是审核对话框
        if (!"pending".equals(currentStatus)) {
            showReviewDetails(recordId);
            return;
        }
        
        // 创建审核对话框
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "审核学分申请", true);
        dialog.setLayout(new BorderLayout());
        
        // 创建信息面板
        JPanel infoPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        
        // 显示基本信息
        gbc.gridx = 0; gbc.gridy = 0;
        infoPanel.add(new JLabel("学生：" + studentName), gbc);
        gbc.gridy = 1;
        infoPanel.add(new JLabel("评分项目：" + itemName), gbc);
        gbc.gridy = 2;
        infoPanel.add(new JLabel("申请分数：" + requestedScore), gbc);
        
        // 审核意见输入
        gbc.gridy = 3;
        infoPanel.add(new JLabel("审核意见："), gbc);
        JTextArea commentArea = new JTextArea(3, 30);
        commentArea.setLineWrap(true);
        gbc.gridy = 4;
        gbc.fill = GridBagConstraints.BOTH;
        infoPanel.add(new JScrollPane(commentArea), gbc);
        
        // 实际得分输入
        gbc.gridy = 5;
        gbc.fill = GridBagConstraints.NONE;
        JPanel scorePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        scorePanel.add(new JLabel("实际得分："));
        JTextField scoreField = new JTextField(10);
        scoreField.setText(String.valueOf(requestedScore));
        scorePanel.add(scoreField);
        infoPanel.add(scorePanel, gbc);
        
        // 按钮面板
        JPanel buttonPanel = new JPanel();
        JButton approveButton = new JButton("通过");
        JButton rejectButton = new JButton("驳回");
        JButton cancelButton = new JButton("取消");
        
        // 添加按钮事件
        approveButton.addActionListener(e -> {
            try {
                double score = Double.parseDouble(scoreField.getText());
                updateCreditRecord(recordId, "approved", score, commentArea.getText());
                dialog.dispose();
                loadCreditRecords();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "请输入有效的分数");
            }
        });
        
        rejectButton.addActionListener(e -> {
            updateCreditRecord(recordId, "rejected", 0, commentArea.getText());
            dialog.dispose();
            loadCreditRecords();
        });
        
        cancelButton.addActionListener(e -> dialog.dispose());
        
        buttonPanel.add(approveButton);
        buttonPanel.add(rejectButton);
        buttonPanel.add(cancelButton);
        
        // 添加组件到对话框
        dialog.add(infoPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        
        // 显示对话框
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }
    
    private void showReviewDetails(int recordId) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT cr.score, cr.status, cr.review_comment, u.name as reviewer_name " +
                        "FROM credit_records cr " +
                        "JOIN users u ON cr.reviewer_id = u.id " +
                        "WHERE cr.id = ?";
            
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, recordId);
            
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                StringBuilder message = new StringBuilder();
                message.append("审核状态：").append(getStatusText(rs.getString("status"))).append("\n");
                message.append("审核人：").append(rs.getString("reviewer_name")).append("\n");
                message.append("最终得分：").append(rs.getDouble("score")).append("\n");
                message.append("审核意见：").append(rs.getString("review_comment"));
                
                JOptionPane.showMessageDialog(this, message.toString(), "审核详情", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "获取审核详情失败：" + e.getMessage());
        }
    }
    
    private void updateCreditRecord(int recordId, String status, double score, String comment) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "UPDATE credit_records SET status = ?, score = ?, review_comment = ?, " +
                        "reviewer_id = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?";
            
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, status);
            pstmt.setDouble(2, score);
            pstmt.setString(3, comment);
            pstmt.setInt(4, teacherId);
            pstmt.setInt(5, recordId);
            
            pstmt.executeUpdate();
            JOptionPane.showMessageDialog(this, "审核完成");
            
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "更新审核状态失败：" + e.getMessage());
        }
    }
    
    private String getStatusValue(String displayText) {
        switch (displayText) {
            case "待审核": return "pending";
            case "已通过": return "approved";
            case "已驳回": return "rejected";
            default: return displayText;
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
    
    private String getScoreTypeText(String scoreType) {
        switch (scoreType) {
            case "base": return "基础分";
            case "bonus": return "加分";
            case "deduction": return "扣分";
            default: return scoreType;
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