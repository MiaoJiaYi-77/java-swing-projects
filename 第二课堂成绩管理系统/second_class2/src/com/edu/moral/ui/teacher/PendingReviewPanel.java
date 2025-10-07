package com.edu.moral.ui.teacher;

import com.edu.moral.model.User;
import com.edu.moral.model.MoralScore;
import com.edu.moral.service.MoralScoreService;
import com.edu.moral.service.impl.MoralScoreServiceImpl;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class PendingReviewPanel extends JPanel {
    private User currentUser;
    private JTable scoreTable;
    private DefaultTableModel tableModel;
    private MoralScoreService scoreService;
    private JTextField searchField;
    private JComboBox<String> filterComboBox;
    
    public PendingReviewPanel(User user) {
        this.currentUser = user;
        this.scoreService = new MoralScoreServiceImpl();
        initComponents();
        loadPendingScores();
    }
    
    private void initComponents() {
        setLayout(new BorderLayout());
        
        // 创建顶部搜索和过滤面板
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        
        searchField = new JTextField(20);
        JButton searchButton = new JButton("搜索");
        filterComboBox = new JComboBox<>(new String[]{"全部", "基础分", "考试分", "加分项", "减分项"});
        JButton refreshButton = new JButton("刷新");
        
        topPanel.add(new JLabel("搜索："));
        topPanel.add(searchField);
        topPanel.add(searchButton);
        topPanel.add(new JLabel("类型："));
        topPanel.add(filterComboBox);
        topPanel.add(refreshButton);
        
        add(topPanel, BorderLayout.NORTH);
        
        // 创建表格
        String[] columnNames = {"学号", "姓名", "班级", "评分类型", "分数", "提交时间", "状态"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        scoreTable = new JTable(tableModel);
        scoreTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(scoreTable);
        add(scrollPane, BorderLayout.CENTER);
        
        // 添加底部按钮面板
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton approveButton = new JButton("通过");
        JButton rejectButton = new JButton("驳回");
        
        bottomPanel.add(approveButton);
        bottomPanel.add(rejectButton);
        add(bottomPanel, BorderLayout.SOUTH);
        
        // 添加事件监听器
        searchButton.addActionListener(e -> handleSearch());
        refreshButton.addActionListener(e -> loadPendingScores());
        filterComboBox.addActionListener(e -> handleFilter());
        approveButton.addActionListener(e -> handleApprove());
        rejectButton.addActionListener(e -> handleReject());
        
        // 双击查看详情
        scoreTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    showScoreDetail();
                }
            }
        });
    }
    
    private void loadPendingScores() {
        tableModel.setRowCount(0);
        List<MoralScore> pendingScores = scoreService.getPendingScores();
        for (MoralScore score : pendingScores) {
            Object[] rowData = {
                score.getStudent().getStudentId(),
                score.getStudent().getName(),
                score.getStudent().getClassName(),
                score.getScoreType(),
                score.getScore(),
                score.getSubmitTime(),
                "待审核"
            };
            tableModel.addRow(rowData);
        }
    }
    
    private void handleSearch() {
        String keyword = searchField.getText().trim();
        if (keyword.isEmpty()) {
            loadPendingScores();
            return;
        }
        
        tableModel.setRowCount(0);
        List<MoralScore> searchResults = scoreService.searchPendingScores(keyword);
        for (MoralScore score : searchResults) {
            Object[] rowData = {
                score.getStudent().getStudentId(),
                score.getStudent().getName(),
                score.getStudent().getClassName(),
                score.getScoreType(),
                score.getScore(),
                score.getSubmitTime(),
                "待审核"
            };
            tableModel.addRow(rowData);
        }
    }
    
    private void handleFilter() {
        String selectedType = (String) filterComboBox.getSelectedItem();
        if ("全部".equals(selectedType)) {
            loadPendingScores();
            return;
        }
        
        tableModel.setRowCount(0);
        List<MoralScore> filteredScores = scoreService.filterPendingScores(selectedType);
        for (MoralScore score : filteredScores) {
            Object[] rowData = {
                score.getStudent().getStudentId(),
                score.getStudent().getName(),
                score.getStudent().getClassName(),
                score.getScoreType(),
                score.getScore(),
                score.getSubmitTime(),
                "待审核"
            };
            tableModel.addRow(rowData);
        }
    }
    
    private void handleApprove() {
        int selectedRow = scoreTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请先选择一条记录", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String studentId = (String) tableModel.getValueAt(selectedRow, 0);
        String scoreType = (String) tableModel.getValueAt(selectedRow, 3);
        
        int choice = JOptionPane.showConfirmDialog(
            this,
            "确定要通过这条德育分申请吗？",
            "确认通过",
            JOptionPane.YES_NO_OPTION
        );
        
        if (choice == JOptionPane.YES_OPTION) {
            boolean success = scoreService.approveScore(studentId, scoreType, currentUser);
            if (success) {
                JOptionPane.showMessageDialog(this, "审核通过成功！");
                loadPendingScores();
            } else {
                JOptionPane.showMessageDialog(this, "操作失败，请重试", "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void handleReject() {
        int selectedRow = scoreTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请先选择一条记录", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String studentId = (String) tableModel.getValueAt(selectedRow, 0);
        String scoreType = (String) tableModel.getValueAt(selectedRow, 3);
        
        String reason = JOptionPane.showInputDialog(this, "请输入驳回原因：");
        if (reason != null && !reason.trim().isEmpty()) {
            boolean success = scoreService.rejectScore(studentId, scoreType, reason, currentUser);
            if (success) {
                JOptionPane.showMessageDialog(this, "驳回成功！");
                loadPendingScores();
            } else {
                JOptionPane.showMessageDialog(this, "操作失败，请重试", "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void showScoreDetail() {
        int selectedRow = scoreTable.getSelectedRow();
        if (selectedRow == -1) {
            return;
        }
        
        String studentId = (String) tableModel.getValueAt(selectedRow, 0);
        String scoreType = (String) tableModel.getValueAt(selectedRow, 3);
        
        MoralScore score = scoreService.getScoreDetail(studentId, scoreType);
        if (score != null) {
            ScoreDetailDialog dialog = new ScoreDetailDialog(
                (Frame) SwingUtilities.getWindowAncestor(this),
                score
            );
            dialog.setVisible(true);
        }
    }
} 