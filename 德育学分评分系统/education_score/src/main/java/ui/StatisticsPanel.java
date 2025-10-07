package main.java.ui;

import main.java.utils.DatabaseUtil;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class StatisticsPanel extends JPanel {
    private static final Color PRIMARY_COLOR = new Color(51, 122, 183);
    private static final Color BACKGROUND_COLOR = Color.WHITE;
    private static final Font MAIN_FONT = new Font("微软雅黑", Font.PLAIN, 14);
    private static final Font TITLE_FONT = new Font("微软雅黑", Font.BOLD, 20);

    public StatisticsPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(BACKGROUND_COLOR);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // 创建标题
        JLabel titleLabel = new JLabel("成绩统计查询", SwingConstants.CENTER);
        titleLabel.setFont(TITLE_FONT);
        titleLabel.setForeground(new Color(51, 51, 51));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        
        // 创建筛选面板
        JPanel filterPanel = createPanelWithBorder("查询条件");
        filterPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 20, 10));

        // 添加下拉框和按钮
        JComboBox<String> classCombo = createStyledComboBox();
        JComboBox<String> gradeCombo = createStyledComboBox();
        JButton searchButton = createStyledButton("查询", PRIMARY_COLOR);
        JButton exportButton = createStyledButton("导出", new Color(108, 117, 125));

        // 加载班级和年级数据
        loadClassesAndGrades(classCombo, gradeCombo);

        filterPanel.add(createLabeledComponent("班级:", classCombo));
        filterPanel.add(createLabeledComponent("年级:", gradeCombo));
        filterPanel.add(searchButton);
        filterPanel.add(exportButton);

        // 创建表格
        DefaultTableModel model = new DefaultTableModel();
        String[] columns = {"学号", "姓名", "班级", "总分", "班级排名", "年级排名"};
        for (String column : columns) {
            model.addColumn(column);
        }

        JTable table = new JTable(model);
        styleTable(table);

        // 添加事件监听
        searchButton.addActionListener(e -> loadStatisticsData(model, classCombo.getSelectedItem().toString(), gradeCombo.getSelectedItem().toString()));
        exportButton.addActionListener(e -> handleExport(table));

        // 组装面板
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(BACKGROUND_COLOR);
        topPanel.add(titleLabel, BorderLayout.NORTH);
        topPanel.add(filterPanel, BorderLayout.CENTER);

        add(topPanel, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    private JPanel createPanelWithBorder(String title) {
        JPanel panel = new JPanel();
        panel.setBackground(BACKGROUND_COLOR);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(230, 230, 230)),
                title,
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("微软雅黑", Font.BOLD, 14),
                PRIMARY_COLOR
            ),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        return panel;
    }

    private JButton createStyledButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(MAIN_FONT);
        button.setForeground(Color.WHITE);
        button.setBackground(color);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setPreferredSize(new Dimension(100, 35));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(color.darker());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(color);
            }
        });

        return button;
    }

    private JComboBox<String> createStyledComboBox() {
        JComboBox<String> comboBox = new JComboBox<>();
        comboBox.setFont(MAIN_FONT);
        comboBox.setPreferredSize(new Dimension(150, 35));
        return comboBox;
    }

    private JPanel createLabeledComponent(String labelText, JComponent component) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        panel.setBackground(BACKGROUND_COLOR);
        JLabel label = new JLabel(labelText);
        label.setFont(MAIN_FONT);
        panel.add(label);
        panel.add(component);
        return panel;
    }

    private void styleTable(JTable table) {
        table.setFont(MAIN_FONT);
        table.setRowHeight(30);
        table.setShowGrid(true);
        table.setGridColor(new Color(230, 230, 230));
        
        table.getTableHeader().setFont(new Font("微软雅黑", Font.BOLD, 14));
        table.getTableHeader().setBackground(new Color(240, 240, 240));
        table.getTableHeader().setForeground(new Color(51, 51, 51));
        
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }
    }

    private void loadClassesAndGrades(JComboBox<String> classCombo, JComboBox<String> gradeCombo) {
        try (Connection conn = DatabaseUtil.getConnection();
             Statement stmt = conn.createStatement()) {
            
            // 加载班级
            ResultSet rs = stmt.executeQuery("SELECT DISTINCT class_name FROM classes");
            classCombo.addItem("全部");
            while (rs.next()) {
                classCombo.addItem(rs.getString("class_name"));
            }

            // 加载年级
            rs = stmt.executeQuery("SELECT DISTINCT grade_year FROM classes");
            gradeCombo.addItem("全部");
            while (rs.next()) {
                gradeCombo.addItem(rs.getString("grade_year"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载班级和年级数据失败：" + e.getMessage());
        }
    }

    private void loadStatisticsData(DefaultTableModel model, String selectedClass, String selectedGrade) {
        model.setRowCount(0);
        
        try (Connection conn = DatabaseUtil.getConnection()) {
            StringBuilder sql = new StringBuilder(
                "WITH RankedScores AS (" +
                "  SELECT " +
                "    u.student_id, " +
                "    u.real_name, " +
                "    c.class_name, " +
                "    c.grade_year, " +
                "    IFNULL(sr.total_score, 0) as total_score, " +
                "    RANK() OVER (PARTITION BY c.class_name ORDER BY IFNULL(sr.total_score, 0) DESC) as class_rank, " +
                "    RANK() OVER (PARTITION BY c.grade_year ORDER BY IFNULL(sr.total_score, 0) DESC) as grade_rank " +
                "  FROM users u " +
                "  JOIN classes c ON u.class_id = c.class_id " +
                "  LEFT JOIN score_records sr ON u.user_id = sr.student_id " +
                "    AND sr.status = 'approved' " +  // 只显示已通过的成绩
                "    AND sr.academic_year = (SELECT MAX(academic_year) FROM score_records WHERE status = 'approved') " +  // 获取最新的已通过学年
                "  JOIN user_roles ur ON u.user_id = ur.user_id " +
                "  JOIN roles r ON ur.role_id = r.role_id " +
                "  WHERE r.role_name = 'student'"
            );

            if (!selectedClass.equals("全部")) {
                sql.append(" AND c.class_name = ?");
            }
            if (!selectedGrade.equals("全部")) {
                sql.append(" AND c.grade_year = ?");
            }
            sql.append(") SELECT * FROM RankedScores ORDER BY " +
                      "CASE WHEN total_score = 0 THEN 1 ELSE 0 END, " +
                      "total_score DESC");

            PreparedStatement stmt = conn.prepareStatement(sql.toString());
            
            int paramIndex = 1;
            if (!selectedClass.equals("全部")) {
                stmt.setString(paramIndex++, selectedClass);
            }
            if (!selectedGrade.equals("全部")) {
                stmt.setString(paramIndex, selectedGrade);
            }

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                String studentId = rs.getString("student_id");
                String realName = rs.getString("real_name");
                String className = rs.getString("class_name");
                Double totalScore = rs.getDouble("total_score");
                int classRank = rs.getInt("class_rank");
                int gradeRank = rs.getInt("grade_rank");

                // 如果分数为0（表示无成绩或未通过），显示为"-"
                String formattedScore = totalScore == 0 ? "-" : String.format("%.2f", totalScore);

                model.addRow(new Object[]{
                    studentId,
                    realName,
                    className,
                    formattedScore,
                    totalScore == 0 ? "-" : String.valueOf(classRank),
                    totalScore == 0 ? "-" : String.valueOf(gradeRank)
                });
            }

            // 如果没有数据，显示提示信息
            if (model.getRowCount() == 0) {
                showWarningMessage("未找到符合条件的成绩数据！");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载统计数据失败：" + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleExport(JTable table) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("选择导出位置");
        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            exportToFile(table, fileChooser.getSelectedFile().getPath());
        }
    }

    private void exportToFile(JTable table, String filePath) {
        try {
            StringBuilder content = new StringBuilder();
            
            // 添加表头
            for (int i = 0; i < table.getColumnCount(); i++) {
                content.append(table.getColumnName(i)).append("\t");
            }
            content.append("\n");

            // 添加数据
            for (int i = 0; i < table.getRowCount(); i++) {
                for (int j = 0; j < table.getColumnCount(); j++) {
                    content.append(table.getValueAt(i, j)).append("\t");
                }
                content.append("\n");
            }

            // 写入文件
            java.nio.file.Files.write(
                java.nio.file.Paths.get(filePath),
                content.toString().getBytes()
            );

            JOptionPane.showMessageDialog(this, "导出成功！");
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "导出失败：" + e.getMessage());
        }
    }

    private void showWarningMessage(String message) {
        JOptionPane.showMessageDialog(
            this,
            message,
            "警告",
            JOptionPane.WARNING_MESSAGE
        );
    }
} 