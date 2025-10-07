package view.panels;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.awt.event.*;
import java.io.*;
import java.util.*;
import utils.DatabaseConnection;

public class CreditStatisticsPanel extends JPanel {
    private int teacherId;
    private JTable statisticsTable;
    private DefaultTableModel tableModel;
    private JComboBox<String> viewTypeCombo;
    private JComboBox<String> classCombo;
    private JComboBox<String> gradeCombo;
    private JLabel totalStudentsLabel;
    private JLabel averageScoreLabel;
    
    public CreditStatisticsPanel(int teacherId) {
        this.teacherId = teacherId;
        setLayout(new BorderLayout());
        initComponents();
        loadClassAndGradeData();
        loadStatistics();
    }
    
    private void initComponents() {
        // 创建顶部过滤面板
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        
        // 查看类型选择
        filterPanel.add(new JLabel("查看方式："));
        String[] viewTypes = {"按班级查看", "按年级查看", "班级排名", "年级排名"};
        viewTypeCombo = new JComboBox<>(viewTypes);
        filterPanel.add(viewTypeCombo);
        
        // 班级选择
        filterPanel.add(new JLabel("班级："));
        classCombo = new JComboBox<>();
        filterPanel.add(classCombo);
        
        // 年级选择
        filterPanel.add(new JLabel("年级："));
        gradeCombo = new JComboBox<>();
        filterPanel.add(gradeCombo);
        
        // 查询按钮
        JButton searchButton = new JButton("查询");
        filterPanel.add(searchButton);
        
        // 导出按钮
        JButton exportButton = new JButton("导出数据");
        filterPanel.add(exportButton);
        
        // 统计信息显示
        JPanel statsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        totalStudentsLabel = new JLabel("总人数：0");
        averageScoreLabel = new JLabel("平均分：0.00");
        statsPanel.add(totalStudentsLabel);
        statsPanel.add(Box.createHorizontalStrut(20));
        statsPanel.add(averageScoreLabel);
        
        // 创建表格
        String[] columnNames = {"排名", "学号", "姓名", "班级", "基础分", "加分", "扣分", "总分"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
            
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 0) {
                    return Integer.class;
                } else if (columnIndex >= 4 && columnIndex <= 7) {
                    return Double.class;
                }
                return String.class;
            }
        };
        
        statisticsTable = new JTable(tableModel);
        statisticsTable.setAutoCreateRowSorter(true);
        
        // 设置表格列宽
        statisticsTable.getColumnModel().getColumn(0).setPreferredWidth(60);  // 排名
        statisticsTable.getColumnModel().getColumn(1).setPreferredWidth(100); // 学号
        statisticsTable.getColumnModel().getColumn(2).setPreferredWidth(80);  // 姓名
        statisticsTable.getColumnModel().getColumn(3).setPreferredWidth(100); // 班级
        statisticsTable.getColumnModel().getColumn(4).setPreferredWidth(80);  // 基础分
        statisticsTable.getColumnModel().getColumn(5).setPreferredWidth(80);  // 加分
        statisticsTable.getColumnModel().getColumn(6).setPreferredWidth(80);  // 扣分
        statisticsTable.getColumnModel().getColumn(7).setPreferredWidth(80);  // 总分
        
        // 创建滚动面板
        JScrollPane scrollPane = new JScrollPane(statisticsTable);
        
        // 添加事件监听器
        searchButton.addActionListener(e -> loadStatistics());
        exportButton.addActionListener(e -> exportData());
        viewTypeCombo.addActionListener(e -> updateFilterVisibility());
        classCombo.addActionListener(e -> loadStatistics());
        gradeCombo.addActionListener(e -> loadStatistics());
        
        // 添加到主面板
        add(filterPanel, BorderLayout.NORTH);
        add(statsPanel, BorderLayout.CENTER);
        add(scrollPane, BorderLayout.SOUTH);
        
        // 初始化过滤器可见性
        updateFilterVisibility();
    }
    
    private void loadClassAndGradeData() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            // 加载班级数据
            String classSql = "SELECT DISTINCT c.id, c.class_name, c.grade " +
                            "FROM classes c " +
                            "WHERE c.head_teacher_id = ? OR c.counselor_id = ? " +
                            "ORDER BY c.grade, c.class_name";
            
            PreparedStatement classStmt = conn.prepareStatement(classSql);
            classStmt.setInt(1, teacherId);
            classStmt.setInt(2, teacherId);
            
            ResultSet classRs = classStmt.executeQuery();
            classCombo.removeAllItems();
            classCombo.addItem("全部");
            
            Set<String> grades = new TreeSet<>();
            
            while (classRs.next()) {
                String className = classRs.getString("class_name");
                String grade = classRs.getString("grade");
                classCombo.addItem(className);
                grades.add(grade);
            }
            
            // 加载年级数据
            gradeCombo.removeAllItems();
            gradeCombo.addItem("全部");
            for (String grade : grades) {
                gradeCombo.addItem(grade);
            }
            
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "加载班级和年级数据失败：" + e.getMessage());
        }
    }
    
    private void updateFilterVisibility() {
        String viewType = (String) viewTypeCombo.getSelectedItem();
        boolean showClass = viewType.equals("按班级查看") || viewType.equals("班级排名");
        boolean showGrade = viewType.equals("按年级查看") || viewType.equals("年级排名");
        
        classCombo.setVisible(showClass);
        gradeCombo.setVisible(showGrade);
        
        if (showClass) {
            classCombo.setSelectedItem("全部");
        }
        if (showGrade) {
            gradeCombo.setSelectedItem("全部");
        }
    }
    
    private void loadStatistics() {
        tableModel.setRowCount(0);
        String viewType = (String) viewTypeCombo.getSelectedItem();
        String selectedClass = (String) classCombo.getSelectedItem();
        String selectedGrade = (String) gradeCombo.getSelectedItem();
        
        try (Connection conn = DatabaseConnection.getConnection()) {
            StringBuilder sqlBuilder = new StringBuilder();
            // First CTE to calculate base scores for each student
            sqlBuilder.append("WITH student_base_scores AS ( ");
            sqlBuilder.append("    SELECT s.id, s.student_number, u.name, c.class_name, c.grade, ");
            sqlBuilder.append("           COALESCE(SUM(CASE WHEN cs.score_type = 'base' THEN cr.score ELSE 0 END), 0) as base_score, ");
            sqlBuilder.append("           COALESCE(SUM(CASE WHEN cs.score_type = 'bonus' THEN cr.score ELSE 0 END), 0) as bonus_score, ");
            sqlBuilder.append("           COALESCE(SUM(CASE WHEN cs.score_type = 'deduction' THEN cr.score ELSE 0 END), 0) as deduction_score ");
            sqlBuilder.append("    FROM students s ");
            sqlBuilder.append("    JOIN users u ON s.user_id = u.id ");
            sqlBuilder.append("    JOIN classes c ON s.class_id = c.id ");
            sqlBuilder.append("    LEFT JOIN credit_records cr ON s.id = cr.student_id AND cr.status = 'approved' ");
            sqlBuilder.append("    LEFT JOIN credit_standards cs ON cr.standard_id = cs.id ");
            sqlBuilder.append("    WHERE (c.head_teacher_id = ? OR c.counselor_id = ?) ");
            
            if (!"全部".equals(selectedClass)) {
                sqlBuilder.append("    AND c.class_name = ? ");
            }
            if (!"全部".equals(selectedGrade)) {
                sqlBuilder.append("    AND c.grade = ? ");
            }
            
            sqlBuilder.append("    GROUP BY s.id, s.student_number, u.name, c.class_name, c.grade ");
            sqlBuilder.append("), ");
            
            // Second CTE to calculate total scores and add ranking
            sqlBuilder.append("ranked_scores AS ( ");
            sqlBuilder.append("    SELECT student_number, name, class_name, ");
            sqlBuilder.append("           base_score, bonus_score, deduction_score, ");
            sqlBuilder.append("           (base_score + bonus_score - deduction_score) as total_score, ");
            
            if (viewType.equals("班级排名")) {
                sqlBuilder.append("           RANK() OVER (PARTITION BY class_name ORDER BY (base_score + bonus_score - deduction_score) DESC) as `rank` ");
            } else if (viewType.equals("年级排名")) {
                sqlBuilder.append("           RANK() OVER (ORDER BY (base_score + bonus_score - deduction_score) DESC) as `rank` ");
            } else {
                sqlBuilder.append("           0 as `rank` ");
            }
            
            sqlBuilder.append("    FROM student_base_scores ");
            sqlBuilder.append(") ");
            
            // Final select
            sqlBuilder.append("SELECT `rank`, student_number, name, class_name, ");
            sqlBuilder.append("       base_score, bonus_score, deduction_score, total_score ");
            sqlBuilder.append("FROM ranked_scores ");
            
            if (viewType.equals("班级排名") || viewType.equals("年级排名")) {
                sqlBuilder.append("ORDER BY class_name, `rank`");
            } else {
                sqlBuilder.append("ORDER BY class_name, student_number");
            }
            
            PreparedStatement pstmt = conn.prepareStatement(sqlBuilder.toString());
            int paramIndex = 1;
            pstmt.setInt(paramIndex++, teacherId);
            pstmt.setInt(paramIndex++, teacherId);
            
            if (!"全部".equals(selectedClass)) {
                pstmt.setString(paramIndex++, selectedClass);
            }
            if (!"全部".equals(selectedGrade)) {
                pstmt.setString(paramIndex, selectedGrade);
            }
            
            ResultSet rs = pstmt.executeQuery();
            int totalStudents = 0;
            double totalScore = 0;
            
            while (rs.next()) {
                Object[] row = {
                    rs.getInt("rank"),
                    rs.getString("student_number"),
                    rs.getString("name"),
                    rs.getString("class_name"),
                    rs.getDouble("base_score"),
                    rs.getDouble("bonus_score"),
                    rs.getDouble("deduction_score"),
                    rs.getDouble("total_score")
                };
                tableModel.addRow(row);
                
                totalStudents++;
                totalScore += rs.getDouble("total_score");
            }
            
            // 更新统计信息
            totalStudentsLabel.setText(String.format("总人数：%d", totalStudents));
            if (totalStudents > 0) {
                averageScoreLabel.setText(String.format("平均分：%.2f", totalScore / totalStudents));
            } else {
                averageScoreLabel.setText("平均分：0.00");
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载统计数据失败：" + e.getMessage());
        }
    }
    
    private void exportData() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("选择保存位置");
        fileChooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
        fileChooser.setSelectedFile(new File("学分统计.csv"));
        
        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            if (!file.getName().toLowerCase().endsWith(".csv")) {
                file = new File(file.getAbsolutePath() + ".csv");
            }
            
            try (PrintWriter writer = new PrintWriter(new OutputStreamWriter(
                    new FileOutputStream(file), "UTF-8"))) {
                
                // 写入表头
                writer.println("排名,学号,姓名,班级,基础分,加分,扣分,总分");
                
                // 写入数据
                for (int i = 0; i < tableModel.getRowCount(); i++) {
                    StringBuilder line = new StringBuilder();
                    for (int j = 0; j < tableModel.getColumnCount(); j++) {
                        if (j > 0) line.append(",");
                        Object value = tableModel.getValueAt(i, j);
                        if (value instanceof String) {
                            line.append("\"").append(value).append("\"");
                        } else {
                            line.append(value);
                        }
                    }
                    writer.println(line.toString());
                }
                
                JOptionPane.showMessageDialog(this, "数据导出成功！");
                
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, "导出数据失败：" + e.getMessage());
            }
        }
    }
} 