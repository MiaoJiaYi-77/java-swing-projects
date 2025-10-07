package view.statistics;

import util.DatabaseUtil;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class StatisticsFrame extends JFrame {
    private int adminId;
    private JTabbedPane tabbedPane;
    private JTable userStatsTable;
    private JTable questionnaireStatsTable;
    private JTable evaluationStatsTable;
    private JComboBox<String> periodComboBox;
    private JComboBox<String> questionnaireComboBox;
    private Map<String, Integer> questionnaireIdMap = new HashMap<>();

    public StatisticsFrame(int adminId) {
        this.adminId = adminId;
        setTitle("统计分析");
        setSize(1000, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // 创建主面板
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 创建顶部控制面板
        JPanel controlPanel = createControlPanel();
        mainPanel.add(controlPanel, BorderLayout.NORTH);

        // 创建选项卡面板
        tabbedPane = new JTabbedPane();
        
        // 添加用户统计选项卡
        JPanel userStatsPanel = createUserStatsPanel();
        tabbedPane.addTab("用户统计", userStatsPanel);
        
        // 添加问卷统计选项卡
        JPanel questionnaireStatsPanel = createQuestionnaireStatsPanel();
        tabbedPane.addTab("问卷统计", questionnaireStatsPanel);
        
        // 添加评估结果统计选项卡
        JPanel evaluationStatsPanel = createEvaluationStatsPanel();
        tabbedPane.addTab("评估结果统计", evaluationStatsPanel);

        mainPanel.add(tabbedPane, BorderLayout.CENTER);

        // 创建底部按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton exportButton = new JButton("导出统计报告");
        JButton closeButton = new JButton("关闭");

        exportButton.addActionListener(e -> exportStatistics());
        closeButton.addActionListener(e -> dispose());

        buttonPanel.add(exportButton);
        buttonPanel.add(closeButton);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);
        loadQuestionnaires();
        refreshStatistics();
    }

    private JPanel createControlPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        // 时间段选择
        panel.add(new JLabel("统计时间："));
        periodComboBox = new JComboBox<>(new String[]{
            "最近7天", "最近30天", "最近90天", "最近365天", "全部"
        });
        panel.add(periodComboBox);

        // 问卷选择
        panel.add(Box.createHorizontalStrut(20));
        panel.add(new JLabel("问卷选择："));
        questionnaireComboBox = new JComboBox<>();
        panel.add(questionnaireComboBox);

        // 刷新按钮
        panel.add(Box.createHorizontalStrut(20));
        JButton refreshButton = new JButton("刷新统计");
        refreshButton.addActionListener(e -> refreshStatistics());
        panel.add(refreshButton);

        return panel;
    }

    private JPanel createUserStatsPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));

        // 创建表格列
        Vector<String> columnNames = new Vector<>();
        columnNames.add("统计项");
        columnNames.add("数值");
        columnNames.add("占比");

        userStatsTable = new JTable(new DefaultTableModel(columnNames, 0));
        userStatsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        userStatsTable.setRowHeight(30);
        userStatsTable.getTableHeader().setReorderingAllowed(false);

        panel.add(new JScrollPane(userStatsTable), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createQuestionnaireStatsPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));

        // 创建表格列
        Vector<String> columnNames = new Vector<>();
        columnNames.add("问卷标题");
        columnNames.add("完成次数");
        columnNames.add("平均分数");
        columnNames.add("最高分数");
        columnNames.add("最低分数");
        columnNames.add("标准差");

        questionnaireStatsTable = new JTable(new DefaultTableModel(columnNames, 0));
        questionnaireStatsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        questionnaireStatsTable.setRowHeight(30);
        questionnaireStatsTable.getTableHeader().setReorderingAllowed(false);

        panel.add(new JScrollPane(questionnaireStatsTable), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createEvaluationStatsPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));

        // 创建表格列
        Vector<String> columnNames = new Vector<>();
        columnNames.add("评估结果");
        columnNames.add("人数");
        columnNames.add("占比");
        columnNames.add("平均分数");
        columnNames.add("标准差");

        evaluationStatsTable = new JTable(new DefaultTableModel(columnNames, 0));
        evaluationStatsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        evaluationStatsTable.setRowHeight(30);
        evaluationStatsTable.getTableHeader().setReorderingAllowed(false);

        panel.add(new JScrollPane(evaluationStatsTable), BorderLayout.CENTER);
        return panel;
    }

    private void loadQuestionnaires() {
        try (Connection conn = DatabaseUtil.getConnection()) {
            String sql = "SELECT questionnaire_id, title FROM questionnaires ORDER BY created_at DESC";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                ResultSet rs = pstmt.executeQuery();
                
                questionnaireComboBox.addItem("全部问卷");
                questionnaireIdMap.clear();
                
                while (rs.next()) {
                    String title = rs.getString("title");
                    int id = rs.getInt("questionnaire_id");
                    questionnaireComboBox.addItem(title);
                    questionnaireIdMap.put(title, id);
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "加载问卷列表失败：" + e.getMessage());
            e.printStackTrace();
        }
    }

    private void refreshStatistics() {
        refreshUserStats();
        refreshQuestionnaireStats();
        refreshEvaluationStats();
    }

    private void refreshUserStats() {
        try (Connection conn = DatabaseUtil.getConnection()) {
            LocalDate startDate = getStartDate();
            
            // 准备统计数据
            Map<String, Object[]> stats = new LinkedHashMap<>();
            stats.put("总用户数", new Object[]{0, "100%"});
            stats.put("男性用户", new Object[]{0, "0%"});
            stats.put("女性用户", new Object[]{0, "0%"});
            stats.put("活跃用户", new Object[]{0, "0%"});
            stats.put("已完成评估用户", new Object[]{0, "0%"});
            stats.put("未完成评估用户", new Object[]{0, "0%"});

            // 查询总用户数和性别分布
            String sql = "SELECT COUNT(*) as total, " +
                        "SUM(CASE WHEN gender = '男' THEN 1 ELSE 0 END) as male_count, " +
                        "SUM(CASE WHEN gender = '女' THEN 1 ELSE 0 END) as female_count, " +
                        "SUM(CASE WHEN last_login >= ? THEN 1 ELSE 0 END) as active_count " +
                        "FROM users";
            
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setDate(1, java.sql.Date.valueOf(startDate));
                ResultSet rs = pstmt.executeQuery();
                
                if (rs.next()) {
                    int total = rs.getInt("total");
                    stats.get("总用户数")[0] = total;
                    
                    int maleCount = rs.getInt("male_count");
                    stats.get("男性用户")[0] = maleCount;
                    stats.get("男性用户")[1] = String.format("%.2f%%", (double)maleCount/total*100);
                    
                    int femaleCount = rs.getInt("female_count");
                    stats.get("女性用户")[0] = femaleCount;
                    stats.get("女性用户")[1] = String.format("%.2f%%", (double)femaleCount/total*100);
                    
                    int activeCount = rs.getInt("active_count");
                    stats.get("活跃用户")[0] = activeCount;
                    stats.get("活跃用户")[1] = String.format("%.2f%%", (double)activeCount/total*100);
                }
            }

            // 查询评估完成情况
            sql = "SELECT COUNT(DISTINCT user_id) as completed_count FROM evaluations WHERE completed_at >= ?";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setDate(1, java.sql.Date.valueOf(startDate));
                ResultSet rs = pstmt.executeQuery();
                
                if (rs.next()) {
                    int total = (Integer)stats.get("总用户数")[0];
                    int completedCount = rs.getInt("completed_count");
                    stats.get("已完成评估用户")[0] = completedCount;
                    stats.get("已完成评估用户")[1] = String.format("%.2f%%", (double)completedCount/total*100);
                    
                    int uncompletedCount = total - completedCount;
                    stats.get("未完成评估用户")[0] = uncompletedCount;
                    stats.get("未完成评估用户")[1] = String.format("%.2f%%", (double)uncompletedCount/total*100);
                }
            }

            // 更新表格
            DefaultTableModel model = (DefaultTableModel) userStatsTable.getModel();
            model.setRowCount(0);
            
            for (Map.Entry<String, Object[]> entry : stats.entrySet()) {
                Vector<String> row = new Vector<>();
                row.add(entry.getKey());
                row.add(String.valueOf(entry.getValue()[0]));
                row.add((String)entry.getValue()[1]);
                model.addRow(row);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "刷新用户统计失败：" + e.getMessage());
            e.printStackTrace();
        }
    }

    private void refreshQuestionnaireStats() {
        try (Connection conn = DatabaseUtil.getConnection()) {
            LocalDate startDate = getStartDate();
            String selectedQuestionnaire = (String) questionnaireComboBox.getSelectedItem();
            
            StringBuilder sql = new StringBuilder(
                "SELECT q.questionnaire_id, q.title, " +
                "COUNT(e.evaluation_id) as completion_count, " +
                "AVG(e.total_score) as avg_score, " +
                "MAX(e.total_score) as max_score, " +
                "MIN(e.total_score) as min_score, " +
                "STDDEV(e.total_score) as std_dev " +
                "FROM questionnaires q " +
                "LEFT JOIN evaluations e ON q.questionnaire_id = e.questionnaire_id " +
                "AND e.completed_at >= ? "
            );

            if (!"全部问卷".equals(selectedQuestionnaire)) {
                sql.append("WHERE q.questionnaire_id = ? ");
            }
            
            sql.append("GROUP BY q.questionnaire_id, q.title ORDER BY completion_count DESC");

            try (PreparedStatement pstmt = conn.prepareStatement(sql.toString())) {
                pstmt.setDate(1, java.sql.Date.valueOf(startDate));
                if (!"全部问卷".equals(selectedQuestionnaire)) {
                    pstmt.setInt(2, questionnaireIdMap.get(selectedQuestionnaire));
                }
                
                ResultSet rs = pstmt.executeQuery();
                DefaultTableModel model = (DefaultTableModel) questionnaireStatsTable.getModel();
                model.setRowCount(0);

                while (rs.next()) {
                    Vector<String> row = new Vector<>();
                    row.add(rs.getString("title"));
                    row.add(String.valueOf(rs.getInt("completion_count")));
                    row.add(String.format("%.2f", rs.getDouble("avg_score")));
                    row.add(String.valueOf(rs.getInt("max_score")));
                    row.add(String.valueOf(rs.getInt("min_score")));
                    row.add(String.format("%.2f", rs.getDouble("std_dev")));
                    model.addRow(row);
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "刷新问卷统计失败：" + e.getMessage());
            e.printStackTrace();
        }
    }

    private void refreshEvaluationStats() {
        try (Connection conn = DatabaseUtil.getConnection()) {
            LocalDate startDate = getStartDate();
            String selectedQuestionnaire = (String) questionnaireComboBox.getSelectedItem();
            
            StringBuilder sql = new StringBuilder(
                "SELECT e.evaluation_result, " +
                "COUNT(*) as count, " +
                "AVG(e.total_score) as avg_score, " +
                "STDDEV(e.total_score) as std_dev " +
                "FROM evaluations e " +
                "WHERE e.completed_at >= ? "
            );

            if (!"全部问卷".equals(selectedQuestionnaire)) {
                sql.append("AND e.questionnaire_id = ? ");
            }
            
            sql.append("GROUP BY e.evaluation_result ORDER BY count DESC");

            try (PreparedStatement pstmt = conn.prepareStatement(sql.toString())) {
                pstmt.setDate(1, java.sql.Date.valueOf(startDate));
                if (!"全部问卷".equals(selectedQuestionnaire)) {
                    pstmt.setInt(2, questionnaireIdMap.get(selectedQuestionnaire));
                }
                
                ResultSet rs = pstmt.executeQuery();
                DefaultTableModel model = (DefaultTableModel) evaluationStatsTable.getModel();
                model.setRowCount(0);
                
                int totalCount = 0;
                List<Vector<String>> rows = new ArrayList<>();
                
                // 首先计算总数并收集所有行
                while (rs.next()) {
                    int count = rs.getInt("count");
                    totalCount += count;
                    
                    Vector<String> row = new Vector<>();
                    row.add(rs.getString("evaluation_result"));
                    row.add(String.valueOf(count));
                    row.add(""); // 占比稍后计算
                    row.add(String.format("%.2f", rs.getDouble("avg_score")));
                    row.add(String.format("%.2f", rs.getDouble("std_dev")));
                    rows.add(row);
                }
                
                // 计算并添加百分比
                for (Vector<String> row : rows) {
                    int count = Integer.parseInt(row.get(1));
                    row.set(2, String.format("%.2f%%", (double)count/totalCount*100));
                    model.addRow(row);
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "刷新评估结果统计失败：" + e.getMessage());
            e.printStackTrace();
        }
    }

    private LocalDate getStartDate() {
        LocalDate now = LocalDate.now();
        String period = (String) periodComboBox.getSelectedItem();
        
        switch (period) {
            case "最近7天":
                return now.minusDays(7);
            case "最近30天":
                return now.minusDays(30);
            case "最近90天":
                return now.minusDays(90);
            case "最近365天":
                return now.minusDays(365);
            default:
                return LocalDate.of(2000, 1, 1); // 远古时间表示全部
        }
    }

    private void exportStatistics() {
        try {
            // 创建统计报告文件名
            String timestamp = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
            String filename = "statistics_report_" + timestamp + ".txt";
            
            StringBuilder report = new StringBuilder();
            report.append("心理健康测评系统统计报告\n");
            report.append("生成时间：").append(LocalDate.now()).append("\n\n");

            // 添加用户统计
            report.append("=== 用户统计 ===\n");
            DefaultTableModel userModel = (DefaultTableModel) userStatsTable.getModel();
            for (int i = 0; i < userModel.getRowCount(); i++) {
                report.append(userModel.getValueAt(i, 0)).append(": ")
                      .append(userModel.getValueAt(i, 1)).append(" (")
                      .append(userModel.getValueAt(i, 2)).append(")\n");
            }
            report.append("\n");

            // 添加问卷统计
            report.append("=== 问卷统计 ===\n");
            DefaultTableModel questionnaireModel = (DefaultTableModel) questionnaireStatsTable.getModel();
            for (int i = 0; i < questionnaireModel.getRowCount(); i++) {
                report.append("问卷：").append(questionnaireModel.getValueAt(i, 0)).append("\n")
                      .append("完成次数：").append(questionnaireModel.getValueAt(i, 1)).append("\n")
                      .append("平均分数：").append(questionnaireModel.getValueAt(i, 2)).append("\n")
                      .append("最高分数：").append(questionnaireModel.getValueAt(i, 3)).append("\n")
                      .append("最低分数：").append(questionnaireModel.getValueAt(i, 4)).append("\n")
                      .append("标准差：").append(questionnaireModel.getValueAt(i, 5)).append("\n\n");
            }

            // 添加评估结果统计
            report.append("=== 评估结果统计 ===\n");
            DefaultTableModel evaluationModel = (DefaultTableModel) evaluationStatsTable.getModel();
            for (int i = 0; i < evaluationModel.getRowCount(); i++) {
                report.append("结果：").append(evaluationModel.getValueAt(i, 0)).append("\n")
                      .append("人数：").append(evaluationModel.getValueAt(i, 1))
                      .append(" (").append(evaluationModel.getValueAt(i, 2)).append(")\n")
                      .append("平均分数：").append(evaluationModel.getValueAt(i, 3)).append("\n")
                      .append("标准差：").append(evaluationModel.getValueAt(i, 4)).append("\n\n");
            }

            // 保存报告文件
            java.nio.file.Path filePath = java.nio.file.Paths.get(filename);
            java.nio.file.Files.write(filePath, report.toString().getBytes());

            JOptionPane.showMessageDialog(this, 
                "统计报告已导出到：" + filePath.toAbsolutePath().toString());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "导出统计报告失败：" + e.getMessage());
            e.printStackTrace();
        }
    }
} 