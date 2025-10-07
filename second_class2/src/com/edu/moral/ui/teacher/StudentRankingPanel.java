package com.edu.moral.ui.teacher;

import com.edu.moral.model.User;
import com.edu.moral.model.StudentRanking;
import com.edu.moral.service.StatisticsService;
import com.edu.moral.service.impl.StatisticsServiceImpl;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.util.List;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class StudentRankingPanel extends JPanel {
    private User currentUser;
    private StatisticsService statisticsService;
    private JComboBox<String> classComboBox;
    private JComboBox<String> gradeComboBox;
    private JComboBox<String> yearComboBox;
    private JComboBox<String> rankTypeComboBox;
    private JTable rankingTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    
    public StudentRankingPanel(User user) {
        this.currentUser = user;
        this.statisticsService = new StatisticsServiceImpl();
        initComponents();
    }
    
    private void initComponents() {
        setLayout(new BorderLayout());
        
        // 创建顶部过滤面板
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        
        yearComboBox = new JComboBox<>();
        // 添加最近5年
        int currentYear = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR);
        for (int i = 0; i < 5; i++) {
            yearComboBox.addItem(String.valueOf(currentYear - i));
        }
        
        gradeComboBox = new JComboBox<>();
        // 获取年级列表
        List<String> gradeList = statisticsService.getGradeList();
        for (String grade : gradeList) {
            gradeComboBox.addItem(grade);
        }
        
        classComboBox = new JComboBox<>();
        classComboBox.addItem("全部");
        // 初始加载第一个年级的班级
        if (!gradeList.isEmpty()) {
            List<String> classList = statisticsService.getClassListByGrade(gradeList.get(0));
            for (String className : classList) {
                classComboBox.addItem(className);
            }
        }
        
        rankTypeComboBox = new JComboBox<>(new String[]{"总分排名", "基础分排名", "考试分排名", "加分排名"});
        
        searchField = new JTextField(15);
        JButton searchButton = new JButton("搜索");
        JButton viewButton = new JButton("查看排名");
        JButton exportButton = new JButton("导出排名");
        
        topPanel.add(new JLabel("学年："));
        topPanel.add(yearComboBox);
        topPanel.add(new JLabel("年级："));
        topPanel.add(gradeComboBox);
        topPanel.add(new JLabel("班级："));
        topPanel.add(classComboBox);
        topPanel.add(new JLabel("排名类型："));
        topPanel.add(rankTypeComboBox);
        topPanel.add(new JLabel("搜索："));
        topPanel.add(searchField);
        topPanel.add(searchButton);
        topPanel.add(viewButton);
        topPanel.add(exportButton);
        
        add(topPanel, BorderLayout.NORTH);
        
        // 创建表格
        String[] columnNames = {"排名", "学号", "姓名", "班级", "总分", "基础分", "考试分", "加分", "减分"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        rankingTable = new JTable(tableModel);
        rankingTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(rankingTable);
        add(scrollPane, BorderLayout.CENTER);
        
        // 添加事件监听器
        gradeComboBox.addActionListener(e -> {
            String selectedGrade = (String) gradeComboBox.getSelectedItem();
            updateClassComboBox(selectedGrade);
        });
        
        viewButton.addActionListener(e -> {
            String selectedYear = (String) yearComboBox.getSelectedItem();
            String selectedGrade = (String) gradeComboBox.getSelectedItem();
            String selectedClass = (String) classComboBox.getSelectedItem();
            String rankType = (String) rankTypeComboBox.getSelectedItem();
            
            loadRankingData(selectedYear, selectedGrade, selectedClass, rankType);
        });
        
        searchButton.addActionListener(e -> {
            String keyword = searchField.getText().trim();
            if (keyword.isEmpty()) {
                JOptionPane.showMessageDialog(this, "请输入搜索关键词", "提示", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            
            String selectedYear = (String) yearComboBox.getSelectedItem();
            searchStudent(selectedYear, keyword);
        });
        
        exportButton.addActionListener(e -> {
            String selectedYear = (String) yearComboBox.getSelectedItem();
            String selectedGrade = (String) gradeComboBox.getSelectedItem();
            String selectedClass = (String) classComboBox.getSelectedItem();
            String rankType = (String) rankTypeComboBox.getSelectedItem();
            
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("导出排名数据");
            
            String fileName = selectedYear + "_";
            if (!"全部".equals(selectedClass)) {
                fileName += selectedClass;
            } else {
                fileName += selectedGrade + "级";
            }
            fileName += "_" + rankType + ".xlsx";
            
            fileChooser.setSelectedFile(new File(fileName));
            
            int userSelection = fileChooser.showSaveDialog(this);
            if (userSelection == JFileChooser.APPROVE_OPTION) {
                File fileToSave = fileChooser.getSelectedFile();
                try {
                    boolean success = statisticsService.exportStudentRanking(
                        selectedYear, selectedGrade, selectedClass, rankType, 
                        fileToSave.getAbsolutePath());
                    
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
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, 
                        "导出数据错误: " + ex.getMessage(), 
                        "错误", 
                        JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        
        // 双击查看学生详情
        rankingTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int selectedRow = rankingTable.getSelectedRow();
                    if (selectedRow != -1) {
                        String studentId = (String) tableModel.getValueAt(selectedRow, 1);
                        showStudentDetail(studentId);
                    }
                }
            }
        });
        
        // 初始加载数据
        String selectedYear = (String) yearComboBox.getSelectedItem();
        String selectedGrade = (String) gradeComboBox.getSelectedItem();
        String selectedClass = (String) classComboBox.getSelectedItem();
        String rankType = (String) rankTypeComboBox.getSelectedItem();
        
        if (selectedGrade != null && selectedClass != null) {
            loadRankingData(selectedYear, selectedGrade, selectedClass, rankType);
        }
    }
    
    private void updateClassComboBox(String grade) {
        classComboBox.removeAllItems();
        classComboBox.addItem("全部");
        
        List<String> classList = statisticsService.getClassListByGrade(grade);
        for (String className : classList) {
            classComboBox.addItem(className);
        }
    }
    
    private void loadRankingData(String year, String grade, String className, String rankType) {
        tableModel.setRowCount(0);
        
        List<StudentRanking> rankings;
        if ("全部".equals(className)) {
            rankings = statisticsService.getGradeStudentRanking(year, grade, rankType);
        } else {
            rankings = statisticsService.getClassStudentRanking(year, className, rankType);
        }
        
        for (StudentRanking ranking : rankings) {
            Object[] rowData = {
                ranking.getRank(),
                ranking.getStudentId(),
                ranking.getName(),
                ranking.getClassName(),
                ranking.getTotalScore(),
                ranking.getBaseScore(),
                ranking.getExamScore(),
                ranking.getBonusScore(),
                ranking.getDeductScore()
            };
            tableModel.addRow(rowData);
        }
    }
    
    private void searchStudent(String year, String keyword) {
        tableModel.setRowCount(0);
        
        List<StudentRanking> searchResults = statisticsService.searchStudentRanking(year, keyword);
        
        if (searchResults.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "未找到匹配的学生", 
                "搜索结果", 
                JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        for (StudentRanking ranking : searchResults) {
            Object[] rowData = {
                ranking.getRank(),
                ranking.getStudentId(),
                ranking.getName(),
                ranking.getClassName(),
                ranking.getTotalScore(),
                ranking.getBaseScore(),
                ranking.getExamScore(),
                ranking.getBonusScore(),
                ranking.getDeductScore()
            };
            tableModel.addRow(rowData);
        }
    }
    
    private void showStudentDetail(String studentId) {
        // 获取学生详情
        StudentRanking student = statisticsService.getStudentDetail(studentId);
        
        if (student != null) {
            // 创建学生详情对话框
            JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), 
                "学生德育分详情", true);
            dialog.setSize(600, 400);
            dialog.setLocationRelativeTo(this);
            
            JPanel panel = new JPanel(new BorderLayout());
            
            // 学生基本信息
            JPanel infoPanel = new JPanel(new GridLayout(3, 2, 10, 5));
            infoPanel.setBorder(BorderFactory.createTitledBorder("学生信息"));
            
            infoPanel.add(new JLabel("学号：" + student.getStudentId()));
            infoPanel.add(new JLabel("姓名：" + student.getName()));
            infoPanel.add(new JLabel("班级：" + student.getClassName()));
            infoPanel.add(new JLabel("年级：" + student.getGrade()));
            infoPanel.add(new JLabel("总分：" + student.getTotalScore()));
            infoPanel.add(new JLabel("排名：" + student.getRank()));
            
            panel.add(infoPanel, BorderLayout.NORTH);
            
            // 分数明细
            JPanel scorePanel = new JPanel(new BorderLayout());
            scorePanel.setBorder(BorderFactory.createTitledBorder("分数明细"));
            
            String[] columnNames = {"评分类型", "分数", "评审人", "评审时间", "状态"};
            DefaultTableModel detailModel = new DefaultTableModel(columnNames, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };
            
            JTable detailTable = new JTable(detailModel);
            JScrollPane scrollPane = new JScrollPane(detailTable);
            scorePanel.add(scrollPane, BorderLayout.CENTER);
            
            // 加载学生分数明细
            List<StudentRanking.ScoreDetail> details = statisticsService.getStudentScoreDetails(studentId);
            for (StudentRanking.ScoreDetail detail : details) {
                Object[] rowData = {
                    detail.getScoreType(),
                    detail.getScore(),
                    detail.getReviewer(),
                    detail.getReviewTime(),
                    detail.getStatus()
                };
                detailModel.addRow(rowData);
            }
            
            panel.add(scorePanel, BorderLayout.CENTER);
            
            // 底部按钮
            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            JButton closeButton = new JButton("关闭");
            closeButton.addActionListener(e -> dialog.dispose());
            buttonPanel.add(closeButton);
            
            panel.add(buttonPanel, BorderLayout.SOUTH);
            
            dialog.add(panel);
            dialog.setVisible(true);
        }
    }
} 