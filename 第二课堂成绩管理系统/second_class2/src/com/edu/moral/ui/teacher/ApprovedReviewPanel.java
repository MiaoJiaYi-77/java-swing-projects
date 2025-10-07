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

public class ApprovedReviewPanel extends JPanel {
    private User currentUser;
    private JTable scoreTable;
    private DefaultTableModel tableModel;
    private MoralScoreService scoreService;
    private JTextField searchField;
    private JComboBox<String> filterComboBox;
    private JComboBox<String> statusComboBox;
    
    public ApprovedReviewPanel(User user) {
        this.currentUser = user;
        this.scoreService = new MoralScoreServiceImpl();
        initComponents();
        loadApprovedScores();
    }
    
    private void initComponents() {
        setLayout(new BorderLayout());
        
        // 创建顶部搜索和过滤面板
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        
        searchField = new JTextField(15);
        JButton searchButton = new JButton("搜索");
        filterComboBox = new JComboBox<>(new String[]{"全部", "基础分", "考试分", "加分项", "减分项"});
        statusComboBox = new JComboBox<>(new String[]{"全部", "已通过", "已驳回"});
        JButton refreshButton = new JButton("刷新");
        JButton exportButton = new JButton("导出");
        
        topPanel.add(new JLabel("搜索："));
        topPanel.add(searchField);
        topPanel.add(searchButton);
        topPanel.add(new JLabel("类型："));
        topPanel.add(filterComboBox);
        topPanel.add(new JLabel("状态："));
        topPanel.add(statusComboBox);
        topPanel.add(refreshButton);
        topPanel.add(exportButton);
        
        add(topPanel, BorderLayout.NORTH);
        
        // 创建表格
        String[] columnNames = {"学号", "姓名", "班级", "评分类型", "分数", "提交时间", "审核时间", "审核人", "状态"};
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
        
        // 添加事件监听器
        searchButton.addActionListener(e -> handleSearch());
        refreshButton.addActionListener(e -> loadApprovedScores());
        filterComboBox.addActionListener(e -> handleFilter());
        statusComboBox.addActionListener(e -> handleFilter());
        exportButton.addActionListener(e -> handleExport());
        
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
    
    private void loadApprovedScores() {
        tableModel.setRowCount(0);
        List<MoralScore> approvedScores = scoreService.getApprovedScores();
        for (MoralScore score : approvedScores) {
            Object[] rowData = {
                score.getStudent().getStudentId(),
                score.getStudent().getName(),
                score.getStudent().getClassName(),
                score.getScoreType(),
                score.getScore(),
                score.getSubmitTime(),
                score.getReviewTime(),
                score.getReviewer().getName(),
                score.getStatus()
            };
            tableModel.addRow(rowData);
        }
    }
    
    private void handleSearch() {
        String keyword = searchField.getText().trim();
        if (keyword.isEmpty()) {
            loadApprovedScores();
            return;
        }
        
        tableModel.setRowCount(0);
        List<MoralScore> searchResults = scoreService.searchApprovedScores(keyword);
        for (MoralScore score : searchResults) {
            Object[] rowData = {
                score.getStudent().getStudentId(),
                score.getStudent().getName(),
                score.getStudent().getClassName(),
                score.getScoreType(),
                score.getScore(),
                score.getSubmitTime(),
                score.getReviewTime(),
                score.getReviewer().getName(),
                score.getStatus()
            };
            tableModel.addRow(rowData);
        }
    }
    
    private void handleFilter() {
        String selectedType = (String) filterComboBox.getSelectedItem();
        String selectedStatus = (String) statusComboBox.getSelectedItem();
        
        if ("全部".equals(selectedType) && "全部".equals(selectedStatus)) {
            loadApprovedScores();
            return;
        }
        
        tableModel.setRowCount(0);
        List<MoralScore> filteredScores = scoreService.filterApprovedScores(selectedType, selectedStatus);
        for (MoralScore score : filteredScores) {
            Object[] rowData = {
                score.getStudent().getStudentId(),
                score.getStudent().getName(),
                score.getStudent().getClassName(),
                score.getScoreType(),
                score.getScore(),
                score.getSubmitTime(),
                score.getReviewTime(),
                score.getReviewer().getName(),
                score.getStatus()
            };
            tableModel.addRow(rowData);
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
    
    private void handleExport() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("导出数据");
        fileChooser.setSelectedFile(new File("德育分审核记录.csv"));
        
        int userSelection = fileChooser.showSaveDialog(this);
        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();
            try {
                boolean success = scoreService.exportApprovedScores(fileToSave.getAbsolutePath());
                if (success) {
                    JOptionPane.showMessageDialog(this, 
                        "数据已成功导出到: " + fileToSave.getAbsolutePath(), 
                        "导出成功", 
                        JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, 
                        "导出数据失败", 
                        "错误", 
                        JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, 
                    "导出数据错误: " + e.getMessage(), 
                    "错误", 
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
} 