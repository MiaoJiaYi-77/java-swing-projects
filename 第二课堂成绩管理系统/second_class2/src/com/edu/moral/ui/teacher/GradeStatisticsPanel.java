package com.edu.moral.ui.teacher;

import com.edu.moral.model.User;
import com.edu.moral.model.GradeStatistics;
import com.edu.moral.service.StatisticsService;
import com.edu.moral.service.impl.StatisticsServiceImpl;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.util.List;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.category.DefaultCategoryDataset;

public class GradeStatisticsPanel extends JPanel {
    private User currentUser;
    private StatisticsService statisticsService;
    private JComboBox<String> gradeComboBox;
    private JComboBox<String> yearComboBox;
    private JTable statsTable;
    private DefaultTableModel tableModel;
    private JPanel chartPanel;
    
    public GradeStatisticsPanel(User user) {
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
        // 获取年级列表（通常是入学年份）
        List<String> gradeList = statisticsService.getGradeList();
        for (String grade : gradeList) {
            gradeComboBox.addItem(grade);
        }
        
        JButton viewButton = new JButton("查看统计");
        JButton exportButton = new JButton("导出数据");
        
        topPanel.add(new JLabel("学年："));
        topPanel.add(yearComboBox);
        topPanel.add(new JLabel("年级："));
        topPanel.add(gradeComboBox);
        topPanel.add(viewButton);
        topPanel.add(exportButton);
        
        add(topPanel, BorderLayout.NORTH);
        
        // 创建中间内容面板（分为左右两部分）
        JPanel contentPanel = new JPanel(new GridLayout(1, 2));
        
        // 左侧表格
        String[] columnNames = {"班级", "人数", "平均分", "最高分", "最低分", "及格率", "优秀率", "排名"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        statsTable = new JTable(tableModel);
        JScrollPane tableScrollPane = new JScrollPane(statsTable);
        
        // 右侧图表面板
        chartPanel = new JPanel(new BorderLayout());
        chartPanel.setBorder(BorderFactory.createTitledBorder("年级统计图表"));
        
        contentPanel.add(tableScrollPane);
        contentPanel.add(chartPanel);
        
        add(contentPanel, BorderLayout.CENTER);
        
        // 底部统计信息面板
        JPanel bottomPanel = new JPanel(new GridLayout(1, 5));
        bottomPanel.setBorder(BorderFactory.createTitledBorder("年级统计信息"));
        
        JPanel totalPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        totalPanel.add(new JLabel("总人数："));
        JLabel totalStudentsLabel = new JLabel("0");
        totalPanel.add(totalStudentsLabel);
        
        JPanel avgPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        avgPanel.add(new JLabel("平均分："));
        JLabel avgScoreLabel = new JLabel("0.0");
        avgPanel.add(avgScoreLabel);
        
        JPanel maxPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        maxPanel.add(new JLabel("最高分："));
        JLabel maxScoreLabel = new JLabel("0.0");
        maxPanel.add(maxScoreLabel);
        
        JPanel passPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        passPanel.add(new JLabel("及格率："));
        JLabel passRateLabel = new JLabel("0%");
        passPanel.add(passRateLabel);
        
        JPanel excellentPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        excellentPanel.add(new JLabel("优秀率："));
        JLabel excellentRateLabel = new JLabel("0%");
        excellentPanel.add(excellentRateLabel);
        
        bottomPanel.add(totalPanel);
        bottomPanel.add(avgPanel);
        bottomPanel.add(maxPanel);
        bottomPanel.add(passPanel);
        bottomPanel.add(excellentPanel);
        
        add(bottomPanel, BorderLayout.SOUTH);
        
        // 添加事件监听器
        viewButton.addActionListener(e -> {
            String selectedYear = (String) yearComboBox.getSelectedItem();
            String selectedGrade = (String) gradeComboBox.getSelectedItem();
            loadGradeStatistics(selectedYear, selectedGrade);
            
            // 更新统计信息
            GradeStatistics stats = statisticsService.getGradeSummary(selectedYear, selectedGrade);
            totalStudentsLabel.setText(String.valueOf(stats.getTotalStudents()));
            avgScoreLabel.setText(String.format("%.1f", stats.getAverageScore()));
            maxScoreLabel.setText(String.format("%.1f", stats.getMaxScore()));
            passRateLabel.setText(String.format("%.1f%%", stats.getPassRate() * 100));
            excellentRateLabel.setText(String.format("%.1f%%", stats.getExcellentRate() * 100));
            
            // 更新图表
            updateCharts(selectedYear, selectedGrade);
        });
        
        exportButton.addActionListener(e -> {
            String selectedYear = (String) yearComboBox.getSelectedItem();
            String selectedGrade = (String) gradeComboBox.getSelectedItem();
            
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("导出年级统计数据");
            fileChooser.setSelectedFile(new File(selectedGrade + "级_" + selectedYear + "_德育分统计.xlsx"));
            
            int userSelection = fileChooser.showSaveDialog(this);
            if (userSelection == JFileChooser.APPROVE_OPTION) {
                File fileToSave = fileChooser.getSelectedFile();
                try {
                    boolean success = statisticsService.exportGradeStatistics(
                        selectedYear, selectedGrade, fileToSave.getAbsolutePath());
                    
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
        
        // 初始加载第一个年级的数据
        if (gradeComboBox.getItemCount() > 0) {
            String selectedYear = (String) yearComboBox.getSelectedItem();
            String selectedGrade = (String) gradeComboBox.getSelectedItem();
            loadGradeStatistics(selectedYear, selectedGrade);
            updateCharts(selectedYear, selectedGrade);
            
            // 更新统计信息
            GradeStatistics stats = statisticsService.getGradeSummary(selectedYear, selectedGrade);
            totalStudentsLabel.setText(String.valueOf(stats.getTotalStudents()));
            avgScoreLabel.setText(String.format("%.1f", stats.getAverageScore()));
            maxScoreLabel.setText(String.format("%.1f", stats.getMaxScore()));
            passRateLabel.setText(String.format("%.1f%%", stats.getPassRate() * 100));
            excellentRateLabel.setText(String.format("%.1f%%", stats.getExcellentRate() * 100));
        }
    }
    
    private void loadGradeStatistics(String year, String grade) {
        tableModel.setRowCount(0);
        List<GradeStatistics.ClassScore> classScores = 
            statisticsService.getGradeClassScores(year, grade);
        
        for (GradeStatistics.ClassScore score : classScores) {
            Object[] rowData = {
                score.getClassName(),
                score.getStudentCount(),
                score.getAverageScore(),
                score.getMaxScore(),
                score.getMinScore(),
                String.format("%.1f%%", score.getPassRate() * 100),
                String.format("%.1f%%", score.getExcellentRate() * 100),
                score.getRank()
            };
            tableModel.addRow(rowData);
        }
    }
    
    private void updateCharts(String year, String grade) {
        chartPanel.removeAll();
        
        // 创建选项卡面板
        JTabbedPane tabbedPane = new JTabbedPane();
        
        // 班级平均分对比图
        JPanel avgScoreChartPanel = createClassAvgScoreChart(year, grade);
        tabbedPane.addTab("班级平均分", avgScoreChartPanel);
        
        // 班级及格率对比图
        JPanel passRateChartPanel = createClassPassRateChart(year, grade);
        tabbedPane.addTab("班级及格率", passRateChartPanel);
        
        // 班级优秀率对比图
        JPanel excellentRateChartPanel = createClassExcellentRateChart(year, grade);
        tabbedPane.addTab("班级优秀率", excellentRateChartPanel);
        
        chartPanel.add(tabbedPane, BorderLayout.CENTER);
        chartPanel.revalidate();
        chartPanel.repaint();
    }
    
    private JPanel createClassAvgScoreChart(String year, String grade) {
        // 获取班级平均分数据
        List<GradeStatistics.ClassScore> classScores = 
            statisticsService.getGradeClassScores(year, grade);
        
        // 创建数据集
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        for (GradeStatistics.ClassScore score : classScores) {
            dataset.addValue(score.getAverageScore(), "平均分", score.getClassName());
        }
        
        // 创建柱状图
        JFreeChart chart = ChartFactory.createBarChart(
            "班级平均分对比", // 图表标题
            "班级", // x轴标签
            "平均分", // y轴标签
            dataset, // 数据集
            PlotOrientation.VERTICAL, // 图表方向
            true, // 是否显示图例
            true, // 是否生成工具提示
            false // 是否生成URL链接
        );
        
        ChartPanel panel = new ChartPanel(chart);
        panel.setPreferredSize(new Dimension(400, 300));
        
        return panel;
    }
    
    private JPanel createClassPassRateChart(String year, String grade) {
        // 获取班级及格率数据
        List<GradeStatistics.ClassScore> classScores = 
            statisticsService.getGradeClassScores(year, grade);
        
        // 创建数据集
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        for (GradeStatistics.ClassScore score : classScores) {
            dataset.addValue(score.getPassRate() * 100, "及格率(%)", score.getClassName());
        }
        
        // 创建柱状图
        JFreeChart chart = ChartFactory.createBarChart(
            "班级及格率对比", // 图表标题
            "班级", // x轴标签
            "及格率(%)", // y轴标签
            dataset, // 数据集
            PlotOrientation.VERTICAL, // 图表方向
            true, // 是否显示图例
            true, // 是否生成工具提示
            false // 是否生成URL链接
        );
        
        ChartPanel panel = new ChartPanel(chart);
        panel.setPreferredSize(new Dimension(400, 300));
        
        return panel;
    }
    
    private JPanel createClassExcellentRateChart(String year, String grade) {
        // 获取班级优秀率数据
        List<GradeStatistics.ClassScore> classScores = 
            statisticsService.getGradeClassScores(year, grade);
        
        // 创建数据集
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        for (GradeStatistics.ClassScore score : classScores) {
            dataset.addValue(score.getExcellentRate() * 100, "优秀率(%)", score.getClassName());
        }
        
        // 创建柱状图
        JFreeChart chart = ChartFactory.createBarChart(
            "班级优秀率对比", // 图表标题
            "班级", // x轴标签
            "优秀率(%)", // y轴标签
            dataset, // 数据集
            PlotOrientation.VERTICAL, // 图表方向
            true, // 是否显示图例
            true, // 是否生成工具提示
            false // 是否生成URL链接
        );
        
        ChartPanel panel = new ChartPanel(chart);
        panel.setPreferredSize(new Dimension(400, 300));
        
        return panel;
    }
} 