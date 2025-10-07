package com.edu.moral.ui.teacher;

import com.edu.moral.model.User;
import com.edu.moral.model.ClassStatistics;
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
import org.jfree.data.general.DefaultPieDataset;

public class ClassStatisticsPanel extends JPanel {
    private User currentUser;
    private StatisticsService statisticsService;
    private JComboBox<String> classComboBox;
    private JComboBox<String> yearComboBox;
    private JTable statsTable;
    private DefaultTableModel tableModel;
    private JPanel chartPanel;
    
    public ClassStatisticsPanel(User user) {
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
        
        classComboBox = new JComboBox<>();
        // 获取班级列表
        List<String> classList = statisticsService.getClassList();
        for (String className : classList) {
            classComboBox.addItem(className);
        }
        
        JButton viewButton = new JButton("查看统计");
        JButton exportButton = new JButton("导出数据");
        
        topPanel.add(new JLabel("学年："));
        topPanel.add(yearComboBox);
        topPanel.add(new JLabel("班级："));
        topPanel.add(classComboBox);
        topPanel.add(viewButton);
        topPanel.add(exportButton);
        
        add(topPanel, BorderLayout.NORTH);
        
        // 创建中间内容面板（分为左右两部分）
        JPanel contentPanel = new JPanel(new GridLayout(1, 2));
        
        // 左侧表格
        String[] columnNames = {"学号", "姓名", "总分", "基础分", "考试分", "加分", "减分", "排名"};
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
        chartPanel.setBorder(BorderFactory.createTitledBorder("班级统计图表"));
        
        contentPanel.add(tableScrollPane);
        contentPanel.add(chartPanel);
        
        add(contentPanel, BorderLayout.CENTER);
        
        // 底部统计信息面板
        JPanel bottomPanel = new JPanel(new GridLayout(1, 4));
        bottomPanel.setBorder(BorderFactory.createTitledBorder("班级统计信息"));
        
        JPanel avgPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        avgPanel.add(new JLabel("平均分："));
        JLabel avgScoreLabel = new JLabel("0.0");
        avgPanel.add(avgScoreLabel);
        
        JPanel maxPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        maxPanel.add(new JLabel("最高分："));
        JLabel maxScoreLabel = new JLabel("0.0");
        maxPanel.add(maxScoreLabel);
        
        JPanel minPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        minPanel.add(new JLabel("最低分："));
        JLabel minScoreLabel = new JLabel("0.0");
        minPanel.add(minScoreLabel);
        
        JPanel passPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        passPanel.add(new JLabel("及格率："));
        JLabel passRateLabel = new JLabel("0%");
        passPanel.add(passRateLabel);
        
        bottomPanel.add(avgPanel);
        bottomPanel.add(maxPanel);
        bottomPanel.add(minPanel);
        bottomPanel.add(passPanel);
        
        add(bottomPanel, BorderLayout.SOUTH);
        
        // 添加事件监听器
        viewButton.addActionListener(e -> {
            String selectedYear = (String) yearComboBox.getSelectedItem();
            String selectedClass = (String) classComboBox.getSelectedItem();
            loadClassStatistics(selectedYear, selectedClass);
            
            // 更新统计信息
            ClassStatistics stats = statisticsService.getClassSummary(selectedYear, selectedClass);
            avgScoreLabel.setText(String.format("%.1f", stats.getAverageScore()));
            maxScoreLabel.setText(String.format("%.1f", stats.getMaxScore()));
            minScoreLabel.setText(String.format("%.1f", stats.getMinScore()));
            passRateLabel.setText(String.format("%.1f%%", stats.getPassRate() * 100));
            
            // 更新图表
            updateCharts(selectedYear, selectedClass);
        });
        
        exportButton.addActionListener(e -> {
            String selectedYear = (String) yearComboBox.getSelectedItem();
            String selectedClass = (String) classComboBox.getSelectedItem();
            
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("导出班级统计数据");
            fileChooser.setSelectedFile(new File(selectedClass + "_" + selectedYear + "_德育分统计.xlsx"));
            
            int userSelection = fileChooser.showSaveDialog(this);
            if (userSelection == JFileChooser.APPROVE_OPTION) {
                File fileToSave = fileChooser.getSelectedFile();
                try {
                    boolean success = statisticsService.exportClassStatistics(
                        selectedYear, selectedClass, fileToSave.getAbsolutePath());
                    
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
        
        // 初始加载第一个班级的数据
        if (classComboBox.getItemCount() > 0) {
            String selectedYear = (String) yearComboBox.getSelectedItem();
            String selectedClass = (String) classComboBox.getSelectedItem();
            loadClassStatistics(selectedYear, selectedClass);
            updateCharts(selectedYear, selectedClass);
            
            // 更新统计信息
            ClassStatistics stats = statisticsService.getClassSummary(selectedYear, selectedClass);
            avgScoreLabel.setText(String.format("%.1f", stats.getAverageScore()));
            maxScoreLabel.setText(String.format("%.1f", stats.getMaxScore()));
            minScoreLabel.setText(String.format("%.1f", stats.getMinScore()));
            passRateLabel.setText(String.format("%.1f%%", stats.getPassRate() * 100));
        }
    }
    
    private void loadClassStatistics(String year, String className) {
        tableModel.setRowCount(0);
        List<ClassStatistics.StudentScore> studentScores = 
            statisticsService.getClassStudentScores(year, className);
        
        for (ClassStatistics.StudentScore score : studentScores) {
            Object[] rowData = {
                score.getStudentId(),
                score.getName(),
                score.getTotalScore(),
                score.getBaseScore(),
                score.getExamScore(),
                score.getBonusScore(),
                score.getDeductScore(),
                score.getRank()
            };
            tableModel.addRow(rowData);
        }
    }
    
    private void updateCharts(String year, String className) {
        chartPanel.removeAll();
        
        // 创建选项卡面板
        JTabbedPane tabbedPane = new JTabbedPane();
        
        // 分数分布柱状图
        JPanel barChartPanel = createScoreDistributionBarChart(year, className);
        tabbedPane.addTab("分数分布", barChartPanel);
        
        // 分数构成饼图
        JPanel pieChartPanel = createScoreCompositionPieChart(year, className);
        tabbedPane.addTab("分数构成", pieChartPanel);
        
        chartPanel.add(tabbedPane, BorderLayout.CENTER);
        chartPanel.revalidate();
        chartPanel.repaint();
    }
    
    private JPanel createScoreDistributionBarChart(String year, String className) {
        // 获取分数分布数据
        int[] scoreDistribution = statisticsService.getScoreDistribution(year, className);
        
        // 创建数据集
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        dataset.addValue(scoreDistribution[0], "学生人数", "<60");
        dataset.addValue(scoreDistribution[1], "学生人数", "60-69");
        dataset.addValue(scoreDistribution[2], "学生人数", "70-79");
        dataset.addValue(scoreDistribution[3], "学生人数", "80-89");
        dataset.addValue(scoreDistribution[4], "学生人数", "90-100");
        
        // 创建柱状图
        JFreeChart chart = ChartFactory.createBarChart(
            "班级分数分布", // 图表标题
            "分数段", // x轴标签
            "学生人数", // y轴标签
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
    
    private JPanel createScoreCompositionPieChart(String year, String className) {
        // 获取分数构成数据
        ClassStatistics.ScoreComposition composition = 
            statisticsService.getScoreComposition(year, className);
        
        // 创建数据集
        DefaultPieDataset dataset = new DefaultPieDataset();
        dataset.setValue("基础分", composition.getBaseScorePercent());
        dataset.setValue("考试分", composition.getExamScorePercent());
        dataset.setValue("加分项", composition.getBonusScorePercent());
        dataset.setValue("减分项", composition.getDeductScorePercent());
        
        // 创建饼图
        JFreeChart chart = ChartFactory.createPieChart(
            "班级分数构成", // 图表标题
            dataset, // 数据集
            true, // 是否显示图例
            true, // 是否生成工具提示
            false // 是否生成URL链接
        );
        
        ChartPanel panel = new ChartPanel(chart);
        panel.setPreferredSize(new Dimension(400, 300));
        
        return panel;
    }
} 