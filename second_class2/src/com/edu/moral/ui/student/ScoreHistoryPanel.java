package com.edu.moral.ui.student;

import com.edu.moral.model.MoralScore;
import com.edu.moral.model.User;
import com.edu.moral.service.MoralScoreService;
import com.edu.moral.service.impl.MoralScoreServiceImpl;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;

public class ScoreHistoryPanel extends JPanel {
    private User currentUser;
    private MoralScoreService moralScoreService;
    private JTable scoreTable;
    private DefaultTableModel tableModel;
    private JComboBox<Integer> yearComboBox;
    private JLabel totalScoreLabel;
    
    public ScoreHistoryPanel(User user) {
        this.currentUser = user;
        this.moralScoreService = new MoralScoreServiceImpl();
        initComponents();
        loadScoreData();
    }
    
    private void initComponents() {
        setLayout(new BorderLayout());
        
        // 创建标题
        JLabel titleLabel = new JLabel("德育学分历史记录", SwingConstants.CENTER);
        titleLabel.setFont(new Font("宋体", Font.BOLD, 18));
        add(titleLabel, BorderLayout.NORTH);
        
        // 创建年份选择面板
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filterPanel.add(new JLabel("学年:"));
        
        // 添加年份选择下拉框
        int currentYear = Calendar.getInstance().get(Calendar.YEAR);
        Integer[] years = new Integer[5];
        for (int i = 0; i < 5; i++) {
            years[i] = currentYear - i;
        }
        yearComboBox = new JComboBox<>(years);
        yearComboBox.addActionListener(e -> loadScoreData());
        filterPanel.add(yearComboBox);
        
        // 添加刷新按钮
        JButton refreshButton = new JButton("刷新");
        refreshButton.addActionListener(e -> loadScoreData());
        filterPanel.add(refreshButton);
        
        // 添加总分显示
        totalScoreLabel = new JLabel("总分: 0.0");
        totalScoreLabel.setFont(new Font("宋体", Font.BOLD, 14));
        filterPanel.add(Box.createHorizontalStrut(50));
        filterPanel.add(totalScoreLabel);
        
        add(filterPanel, BorderLayout.SOUTH);
        
        // 创建表格
        String[] columnNames = {"ID", "提交日期", "基础分", "考察分", "加分项", "扣分项", "总分", "状态", "审核人", "审核意见"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        scoreTable = new JTable(tableModel);
        scoreTable.getColumnModel().getColumn(0).setPreferredWidth(30);
        scoreTable.getColumnModel().getColumn(1).setPreferredWidth(100);
        scoreTable.getColumnModel().getColumn(7).setPreferredWidth(80);
        scoreTable.getColumnModel().getColumn(8).setPreferredWidth(80);
        scoreTable.getColumnModel().getColumn(9).setPreferredWidth(150);
        
        JScrollPane scrollPane = new JScrollPane(scoreTable);
        add(scrollPane, BorderLayout.CENTER);
    }
    
    private void loadScoreData() {
        // 清空表格
        tableModel.setRowCount(0);
        
        try {
            int selectedYear = (Integer) yearComboBox.getSelectedItem();
            List<MoralScore> scores = moralScoreService.getStudentScores(currentUser.getStudentId(), selectedYear);
            
            double totalScore = 0;
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
            
            for (MoralScore score : scores) {
                String createDate = score.getCreateTime() != null ? dateFormat.format(score.getCreateTime()) : "-";
                
                tableModel.addRow(new Object[]{
                    score.getId(),
                    createDate,
                    score.getBaseScore(),
                    score.getExamScore(),
                    score.getBonusScore(),
                    score.getDeductScore(),
                    score.getTotalScore(),
                    translateStatus(score.getStatus()),
                    score.getApprover() != null ? score.getApprover() : "-",
                    score.getComments() != null ? score.getComments() : "-"
                });
                
                // 只计算已审核通过的分数
                if ("APPROVED".equals(score.getStatus())) {
                    totalScore = score.getTotalScore();
                }
            }
            
            totalScoreLabel.setText("总分: " + totalScore);
            
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "加载数据失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
    
    private String translateStatus(String status) {
        if (status == null) return "-";
        
        switch (status) {
            case "DRAFT": return "草稿";
            case "SUBMITTED": return "已提交";
            case "APPROVED": return "已通过";
            case "REJECTED": return "已驳回";
            default: return status;
        }
    }
} 