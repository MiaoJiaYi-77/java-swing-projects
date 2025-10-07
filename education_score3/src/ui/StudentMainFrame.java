package ui;

import entity.User;
import entity.Student;
import util.DBUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.sql.*;
import java.util.Vector;
import java.io.File;
import java.awt.event.ActionListener;
import java.text.SimpleDateFormat;
import javax.swing.table.TableCellRenderer;
import java.awt.geom.Rectangle2D;

public class StudentMainFrame extends JFrame {
    private User user;
    private Student student;
    private JTabbedPane tabbedPane;
    private String studentId;
    private String className;
    private double baseScore;
    private double examScore;
    private double bonusScore;
    private double deductScore;
    private double totalScore;
    private int classRank;
    private int gradeRank;

    public StudentMainFrame(User user) {
        this.user = user;
        loadStudentInfo();

        setTitle("德育学分评定系统 - 学生端");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // 创建顶部面板
        JPanel topPanel = new JPanel(new BorderLayout());
        JButton logoutButton = new JButton("返回登录");
        logoutButton.addActionListener(e -> {
            // 关闭当前窗口
            dispose();
            // 打开登录窗口
            new LoginFrame().setVisible(true);
        });
        topPanel.add(logoutButton, BorderLayout.EAST);

        // 创建选项卡面板
        tabbedPane = new JTabbedPane();
        
        // 添加各个功能面板
        tabbedPane.addTab("评分标准", createStandardPanel());
        tabbedPane.addTab("自评打分", createSelfScorePanel());
        tabbedPane.addTab("成绩查看", createScoreViewPanel());
        tabbedPane.addTab("个人信息", createProfilePanel());

        // 使用新的布局
        setLayout(new BorderLayout());
        add(topPanel, BorderLayout.NORTH);
        add(tabbedPane, BorderLayout.CENTER);
    }

    private void loadStudentInfo() {
        try (Connection conn = DBUtil.getConnection()) {
            // 1. 首先确保score_records记录存在
            try (PreparedStatement checkStmt = conn.prepareStatement(
                    "INSERT IGNORE INTO score_records (student_id, base_score, exam_score, bonus_score, deduct_score, total_score) " +
                    "VALUES (?, 0, 0, 0, 0, 0)")) {
                checkStmt.setInt(1, user.getId());
                checkStmt.executeUpdate();
            }

            // 2. 加载学生信息和成绩信息
            try (PreparedStatement stmt = conn.prepareStatement(
                    "SELECT s.student_id, s.class_name, " +
                    "sr.base_score, sr.exam_score, " +
                    "(SELECT COALESCE(SUM(si.score), 0) " +
                    " FROM score_record_items sri " +
                    " JOIN score_items si ON sri.score_item_id = si.id " +
                    " WHERE sri.score_record_id = sr.id " +
                    " AND si.category = '加分项') as bonus_score, " +
                    "(SELECT COALESCE(SUM(ABS(si.score)), 0) " +
                    " FROM score_record_items sri " +
                    " JOIN score_items si ON sri.score_item_id = si.id " +
                    " WHERE sri.score_record_id = sr.id " +
                    " AND si.category = '扣分项') as deduct_score, " +
                    "sr.class_rank, sr.grade_rank " +
                    "FROM students s " +
                    "LEFT JOIN score_records sr ON s.id = sr.student_id " +
                    "WHERE s.id = ?")) {
                stmt.setInt(1, user.getId());
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        studentId = rs.getString("student_id");
                        className = rs.getString("class_name");
                        baseScore = rs.getDouble("base_score");
                        examScore = rs.getDouble("exam_score");
                        bonusScore = rs.getDouble("bonus_score");
                        deductScore = rs.getDouble("deduct_score");
                        totalScore = baseScore + examScore + bonusScore - deductScore;
                        classRank = rs.getInt("class_rank");
                        gradeRank = rs.getInt("grade_rank");

                        // 更新总分
                        try (PreparedStatement updateStmt = conn.prepareStatement(
                                "UPDATE score_records SET total_score = ? WHERE student_id = ?")) {
                            updateStmt.setDouble(1, totalScore);
                            updateStmt.setInt(2, user.getId());
                            updateStmt.executeUpdate();
                        }
                    }
                }
            }

            // 3. 更新排名信息
            try (PreparedStatement rankStmt = conn.prepareStatement(
                    "UPDATE score_records r1, " +
                    "(SELECT student_id, " +
                    "  (SELECT COUNT(*) + 1 FROM score_records r2 " +
                    "   JOIN students s2 ON r2.student_id = s2.id " +
                    "   WHERE s2.class_name = ? AND r2.total_score > r1.total_score) as class_rank, " +
                    "  (SELECT COUNT(*) + 1 FROM score_records r3 " +
                    "   WHERE r3.total_score > r1.total_score) as grade_rank " +
                    " FROM score_records r1 " +
                    " WHERE r1.student_id = ?) as ranks " +
                    "SET r1.class_rank = ranks.class_rank, " +
                    "    r1.grade_rank = ranks.grade_rank " +
                    "WHERE r1.student_id = ?")) {
                
                rankStmt.setString(1, className);
                rankStmt.setInt(2, user.getId());
                rankStmt.setInt(3, user.getId());
                rankStmt.executeUpdate();
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载学生信息失败：" + ex.getMessage(),
                                        "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JPanel createStandardPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        // 创建表格模型
        Vector<String> columnNames = new Vector<>();
        columnNames.add("项目名称");
        columnNames.add("类别");
        columnNames.add("分值");
        columnNames.add("描述");
        columnNames.add("要求");

        Vector<Vector<Object>> data = new Vector<>();
        
        try (Connection conn = DBUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM score_items")) {
            
            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getString("name"));
                row.add(rs.getString("category"));
                row.add(rs.getDouble("score"));
                row.add(rs.getString("description"));
                row.add(rs.getString("requirements"));
                data.add(row);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }

        JTable table = new JTable(data, columnNames);
        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createSelfScorePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        // 基础分和考察分面板
        JPanel basePanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        
        // 基础分输入
        gbc.gridx = 0;
        gbc.gridy = 0;
        basePanel.add(new JLabel("基础分："), gbc);
        
        JTextField baseScoreField = new JTextField(10);
        gbc.gridx = 1;
        basePanel.add(baseScoreField, gbc);
        
        // 考察分输入
        gbc.gridx = 0;
        gbc.gridy = 1;
        basePanel.add(new JLabel("考察分："), gbc);
        
        JTextField examScoreField = new JTextField(10);
        gbc.gridx = 1;
        basePanel.add(examScoreField, gbc);
        
        panel.add(basePanel, BorderLayout.NORTH);
        
        // 加分扣分项选择面板
        JPanel itemsPanel = new JPanel(new BorderLayout());
        Vector<String> columnNames = new Vector<>();
        columnNames.add("选择");
        columnNames.add("项目名称");
        columnNames.add("类别");
        columnNames.add("分值");
        columnNames.add("证明材料");

        Vector<Vector<Object>> data = new Vector<>();
        
        try (Connection conn = DBUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM score_items")) {
            
            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(false); // 复选框
                row.add(rs.getString("name"));
                row.add(rs.getString("category"));
                row.add(rs.getDouble("score"));
                row.add(""); // 证明材料路径
                data.add(row);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }

        JTable table = new JTable(data, columnNames) {
            @Override
            public Class<?> getColumnClass(int column) {
                return column == 0 ? Boolean.class : String.class;
            }
            
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 0 || column == 4;
            }
        };
        
        JScrollPane scrollPane = new JScrollPane(table);
        itemsPanel.add(scrollPane, BorderLayout.CENTER);
        
        // 添加上传按钮列
        JButton uploadButton = new JButton("上传证明材料");
        uploadButton.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row != -1) {
                JFileChooser fileChooser = new JFileChooser();
                // 设置文件过滤器
                fileChooser.setFileFilter(new javax.swing.filechooser.FileFilter() {
                    public boolean accept(File f) {
                        if (f.isDirectory()) return true;
                        String name = f.getName().toLowerCase();
                        return name.endsWith(".pdf") || name.endsWith(".jpg") || 
                               name.endsWith(".jpeg") || name.endsWith(".png");
                    }
                    public String getDescription() {
                        return "图片和PDF文件 (*.pdf, *.jpg, *.jpeg, *.png)";
                    }
                });
                
                if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                    File selectedFile = fileChooser.getSelectedFile();
                    // 验证文件大小（最大10MB）
                    if (selectedFile.length() > 10 * 1024 * 1024) {
                        JOptionPane.showMessageDialog(this, 
                            "文件大小不能超过10MB！", 
                            "错误", 
                            JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    table.setValueAt(selectedFile.getPath(), row, 4);
                }
            } else {
                JOptionPane.showMessageDialog(this, 
                    "请先选择一个评分项！", 
                    "提示", 
                    JOptionPane.INFORMATION_MESSAGE);
            }
        });
        
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(uploadButton);
        
        // 提交按钮
        JButton submitButton = new JButton("提交自评");
        submitButton.addActionListener(e -> submitSelfScore(baseScoreField, examScoreField, table));
        buttonPanel.add(submitButton);
        
        itemsPanel.add(buttonPanel, BorderLayout.SOUTH);
        panel.add(itemsPanel, BorderLayout.CENTER);
        
        return panel;
    }

    private void submitSelfScore(JTextField baseScoreField, JTextField examScoreField, JTable table) {
        try {
            // 添加分数验证
            double baseScore = Double.parseDouble(baseScoreField.getText().trim());
            double examScore = Double.parseDouble(examScoreField.getText().trim());
            
            // 验证分数范围
            if (baseScore < 0 || baseScore > 100) {
                JOptionPane.showMessageDialog(this, "基础分必须在0-100之间！", "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (examScore < 0 || examScore > 100) {
                JOptionPane.showMessageDialog(this, "考察分必须在0-100之间！", "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // 确认对话框
            StringBuilder confirmMessage = new StringBuilder();
            confirmMessage.append("请确认以下评分信息：\n\n");
            confirmMessage.append(String.format("基础分：%.2f\n", baseScore));
            confirmMessage.append(String.format("考察分：%.2f\n\n", examScore));
            confirmMessage.append("选择的评分项：\n");
            
            int selectedCount = 0;
            for (int i = 0; i < table.getRowCount(); i++) {
                if ((Boolean) table.getValueAt(i, 0)) {
                    selectedCount++;
                    confirmMessage.append(String.format("- %s (%s)\n", 
                        table.getValueAt(i, 1),  // 项目名称
                        table.getValueAt(i, 2)   // 类别
                    ));
                }
            }
            
            if (selectedCount == 0) {
                confirmMessage.append("(无)\n");
            }
            
            int confirm = JOptionPane.showConfirmDialog(
                this,
                confirmMessage.toString(),
                "确认提交",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
            );
            
            if (confirm != JOptionPane.YES_OPTION) {
                return;
            }
            
            Connection conn = null;
            try {
                conn = DBUtil.getConnection();
                conn.setAutoCommit(false);
                
                // 更新基础分和考察分
                try (PreparedStatement stmt = conn.prepareStatement(
                        "UPDATE score_records SET base_score = ?, exam_score = ? WHERE student_id = ?")) {
                    stmt.setDouble(1, baseScore);
                    stmt.setDouble(2, examScore);
                    stmt.setInt(3, user.getId());
                    stmt.executeUpdate();
                }
                
                // 检查是否有选中的评分项
                boolean hasSelectedItems = false;
                for (int i = 0; i < table.getRowCount(); i++) {
                    if ((Boolean) table.getValueAt(i, 0)) {
                        hasSelectedItems = true;
                        break;
                    }
                }
                
                // 如果有选中的评分项，创建评分记录
                if (hasSelectedItems) {
                    // 创建评分记录项目
                    try (PreparedStatement itemStmt = conn.prepareStatement(
                            "INSERT INTO score_record_items (score_record_id, score_item_id, score, proof_material, status, submitter_id) " +
                            "SELECT r.id, si.id, si.score, ?, '待审核', ? " +
                            "FROM score_records r, score_items si " +
                            "WHERE r.student_id = ? AND si.name = ?")) {
                        
                        for (int i = 0; i < table.getRowCount(); i++) {
                            Boolean selected = (Boolean) table.getValueAt(i, 0);
                            if (selected) {
                                String itemName = (String) table.getValueAt(i, 1);
                                String proofMaterial = (String) table.getValueAt(i, 4);
                                
                                itemStmt.setString(1, proofMaterial);
                                itemStmt.setInt(2, user.getId());
                                itemStmt.setInt(3, user.getId());
                                itemStmt.setString(4, itemName);
                                itemStmt.executeUpdate();
                            }
                        }
                    }
                }
                
                // 更新加分总计和扣分总计
                try (PreparedStatement updateScoresStmt = conn.prepareStatement(
                        "UPDATE score_records SET " +
                        "bonus_score = (SELECT COALESCE(SUM(CASE WHEN si.category = '加分项' THEN si.score ELSE 0 END), 0) " +
                        "               FROM score_record_items sri " +
                        "               JOIN score_items si ON sri.score_item_id = si.id " +
                        "               WHERE sri.score_record_id = score_records.id AND sri.status = '已通过'), " +
                        "deduct_score = (SELECT COALESCE(SUM(CASE WHEN si.category = '扣分项' THEN ABS(si.score) ELSE 0 END), 0) " +
                        "                FROM score_record_items sri " +
                        "                JOIN score_items si ON sri.score_item_id = si.id " +
                        "                WHERE sri.score_record_id = score_records.id AND sri.status = '已通过') " +
                        "WHERE student_id = ?")) {
                    updateScoresStmt.setInt(1, user.getId());
                    updateScoresStmt.executeUpdate();
                }
                
                // 更新总分（基础分 + 考察分 + 加分 - 扣分）
                try (PreparedStatement updateTotalStmt = conn.prepareStatement(
                        "UPDATE score_records SET total_score = base_score + exam_score + bonus_score - deduct_score " +
                        "WHERE student_id = ?")) {
                    updateTotalStmt.setInt(1, user.getId());
                    updateTotalStmt.executeUpdate();
                }
                
                conn.commit();
                JOptionPane.showMessageDialog(this, "自评提交成功！");
                
                // 重新加载学生信息
                loadStudentInfo();
                
                // 清空输入框和选择
                baseScoreField.setText("");
                examScoreField.setText("");
                for (int i = 0; i < table.getRowCount(); i++) {
                    table.setValueAt(false, i, 0);  // 取消选择
                    table.setValueAt("", i, 4);     // 清空证明材料
                }
                
                // 刷新成绩查看面板
                tabbedPane.setComponentAt(2, createScoreViewPanel());
                
            } catch (SQLException ex) {
                if (conn != null) {
                    try {
                        conn.rollback();
                    } catch (SQLException e) {
                        e.printStackTrace();
                    }
                }
                throw ex;
            } finally {
                if (conn != null) {
                    try {
                        conn.setAutoCommit(true);
                        conn.close();
                    } catch (SQLException e) {
                        e.printStackTrace();
                    }
                }
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "请输入有效的分数！", "错误", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "提交失败：" + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JPanel createScoreViewPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        // 创建基本分数面板
        JPanel scorePanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        
        // 刷新学生信息
        loadStudentInfo();
        
        // 创建左侧分数信息面板
        JPanel leftPanel = createScoreInfoPanel(gbc);
        
        // 创建右侧成绩分布图表面板
        JPanel rightPanel = createScoreChartPanel();
        
        // 创建上部分数据显示区域
        JPanel topPanel = new JPanel(new GridLayout(1, 2, 10, 0));
        topPanel.add(leftPanel);
        topPanel.add(rightPanel);
        
        // 添加边框和边距
        topPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createEmptyBorder(10, 10, 10, 10),
            BorderFactory.createLineBorder(Color.LIGHT_GRAY)
        ));
        
        panel.add(topPanel, BorderLayout.NORTH);
        
        // 创建已通过项目面板（带有导出功能）
        JPanel approvedPanel = createApprovedItemsPanel();
        panel.add(approvedPanel, BorderLayout.CENTER);
        
        return panel;
    }

    private JPanel createScoreInfoPanel(GridBagConstraints gbc) {
        JPanel panel = new JPanel(new GridBagLayout());
        int row = 0;
        
        // 添加标题
        JLabel titleLabel = new JLabel("德育学分评定结果");
        titleLabel.setFont(new Font("宋体", Font.BOLD, 16));
        gbc.gridx = 0;
        gbc.gridy = row++;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        panel.add(titleLabel, gbc);
        
        // 添加分隔线
        addSeparator(panel, gbc, row++);
        
        // 基础评定分数
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.WEST;
        addCategoryTitle(panel, gbc, row++, "基础评定分数");
        
        gbc.gridwidth = 1;
        addScoreWithProgress(panel, gbc, row++, "基础分：", baseScore, 100);
        addScoreWithProgress(panel, gbc, row++, "考察分：", examScore, 100);
        
        // 加减分评定
        gbc.gridwidth = 2;
        addCategoryTitle(panel, gbc, row++, "加减分评定");
        
        gbc.gridwidth = 1;
        addScoreWithColor(panel, gbc, row++, "加分总计：", bonusScore, new Color(46, 139, 87));
        addScoreWithColor(panel, gbc, row++, "扣分总计：", deductScore, new Color(178, 34, 34));
        
        // 添加分隔线
        addSeparator(panel, gbc, row++);
        
        // 最终评定总分
        gbc.gridwidth = 1;
        JLabel totalLabel = new JLabel("最终评定总分：");
        totalLabel.setFont(new Font("宋体", Font.BOLD, 16));
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.anchor = GridBagConstraints.EAST;
        panel.add(totalLabel, gbc);
        
        JLabel totalScoreLabel = new JLabel(String.format("%.2f", totalScore));
        totalScoreLabel.setFont(new Font("宋体", Font.BOLD, 18));
        totalScoreLabel.setForeground(new Color(0, 100, 0));
        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.WEST;
        panel.add(totalScoreLabel, gbc);

        // 排名信息
        row++;
        addRankInfo(panel, gbc, row++, "班级排名：", classRank);
        addRankInfo(panel, gbc, row++, "年级排名：", gradeRank);
        
        return panel;
    }

    private JPanel createScoreChartPanel() {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                int width = getWidth();
                int height = getHeight();
                int padding = 40;
                
                // 绘制坐标轴
                g2.setColor(Color.BLACK);
                g2.drawLine(padding, height - padding, width - padding, height - padding); // X轴
                g2.drawLine(padding, padding, padding, height - padding); // Y轴
                
                // 计算各项分数的比例
                double maxScore = 100.0; // 固定最大值为100
                double basePercent = (baseScore / maxScore) * 100;
                double examPercent = (examScore / maxScore) * 100;
                double bonusPercent = (bonusScore / maxScore) * 100;
                double deductPercent = (deductScore / maxScore) * 100;
                
                int barWidth = 40;
                int gap = 20;
                int startX = padding + 50;
                
                // 计算显示高度
                int maxHeight = height - 2 * padding;
                double baseHeight = (basePercent / 100.0) * maxHeight;
                double examHeight = (examPercent / 100.0) * maxHeight;
                double bonusHeight = (bonusPercent / 100.0) * maxHeight;
                double deductHeight = (deductPercent / 100.0) * maxHeight;
                
                // 绘制柱状图
                drawBar(g2, startX, height - padding, barWidth, baseHeight, new Color(70, 130, 180), "基础分", String.format("%.1f", baseScore));
                drawBar(g2, startX + barWidth + gap, height - padding, barWidth, examHeight, new Color(60, 179, 113), "考察分", String.format("%.1f", examScore));
                drawBar(g2, startX + (barWidth + gap) * 2, height - padding, barWidth, bonusHeight, new Color(46, 139, 87), "加分", String.format("%.1f", bonusScore));
                drawBar(g2, startX + (barWidth + gap) * 3, height - padding, barWidth, deductHeight, new Color(178, 34, 34), "扣分", String.format("%.1f", deductScore));
                
                // 绘制Y轴刻度
                g2.setColor(Color.BLACK);
                for (int i = 0; i <= 10; i++) {
                    int y = height - padding - (i * maxHeight / 10);
                    g2.drawLine(padding - 5, y, padding, y);
                    g2.drawString(String.format("%d", i * 10), padding - 30, y + 5);
                }
            }
            
            private void drawBar(Graphics2D g2, int x, int y, int width, double height, Color color, String label, String value) {
                g2.setColor(color);
                g2.fill(new Rectangle2D.Double(x, y - height, width, height));
                g2.setColor(Color.BLACK);
                g2.drawString(label, x, y + 15);
                g2.drawString(value, x, (int)(y - height - 5));
            }
        };
        
        panel.setPreferredSize(new Dimension(400, 300));
        panel.setBorder(BorderFactory.createTitledBorder("成绩分布图"));
        
        return panel;
    }

    private JPanel createApprovedItemsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("加减分项目明细"));
        
        // 创建表格模型
        Vector<String> columnNames = new Vector<>();
        columnNames.add("项目名称");
        columnNames.add("类别");
        columnNames.add("得分");
        columnNames.add("状态");
        columnNames.add("评定时间");
        columnNames.add("证明材料");
        
        DefaultTableModel model = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        JTable table = new JTable(model);
        table.setRowHeight(25);
        
        // 设置表格渲染器
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                
                if (column == 3) { // 状态列
                    String status = value.toString();
                    switch (status) {
                        case "已通过":
                            setForeground(new Color(46, 139, 87));
                            break;
                        case "已拒绝":
                            setForeground(new Color(178, 34, 34));
                            break;
                        default:
                            setForeground(new Color(218, 165, 32));
                            break;
                    }
                } else {
                    setForeground(table.getForeground());
                }
                
                return c;
            }
        });
        
        // 加载数据
        loadApprovedItems(model);
        
        // 设置列宽
        table.getColumnModel().getColumn(0).setPreferredWidth(200);
        table.getColumnModel().getColumn(1).setPreferredWidth(100);
        table.getColumnModel().getColumn(2).setPreferredWidth(80);
        table.getColumnModel().getColumn(3).setPreferredWidth(80);
        table.getColumnModel().getColumn(4).setPreferredWidth(150);
        table.getColumnModel().getColumn(5).setPreferredWidth(100);
        
        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        // 添加工具栏
        JPanel toolBar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        
        JButton refreshButton = new JButton("刷新");
        refreshButton.addActionListener(e -> {
            loadApprovedItems(model);
        });
        
        JButton exportButton = new JButton("导出成绩单");
        exportButton.addActionListener(e -> exportScoreReport());
        
        toolBar.add(refreshButton);
        toolBar.add(exportButton);
        panel.add(toolBar, BorderLayout.SOUTH);
        
        return panel;
    }

    private void loadApprovedItems(DefaultTableModel model) {
        model.setRowCount(0);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                     "SELECT si.name, si.category, si.score, sri.status, sri.submit_time, sri.proof_material " +
                     "FROM score_record_items sri " +
                     "JOIN score_records sr ON sri.score_record_id = sr.id " +
                     "JOIN score_items si ON sri.score_item_id = si.id " +
                     "WHERE sr.student_id = ? " +
                     "ORDER BY sri.submit_time DESC")) {
            
            stmt.setInt(1, user.getId());
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getString("name"));
                row.add(rs.getString("category"));
                row.add(rs.getDouble("score"));
                row.add(rs.getString("status"));
                row.add(sdf.format(rs.getTimestamp("submit_time")));
                
                String proofMaterial = rs.getString("proof_material");
                row.add(proofMaterial != null && !proofMaterial.trim().isEmpty() ? proofMaterial : "无");
                
                model.addRow(row);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载数据失败：" + ex.getMessage(),
                                        "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void exportScoreReport() {
        try {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setSelectedFile(new File("成绩报告_" + studentId + ".txt"));
            
            if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                File file = fileChooser.getSelectedFile();
                StringBuilder report = new StringBuilder();
                
                // 添加报告内容
                report.append("德育学分评定报告\n");
                report.append("=================\n\n");
                report.append(String.format("学号：%s\n", studentId));
                report.append(String.format("姓名：%s\n", user.getName()));
                report.append(String.format("班级：%s\n\n", className));
                
                report.append("基础评定分数：\n");
                report.append(String.format("基础分：%.2f\n", baseScore));
                report.append(String.format("考察分：%.2f\n\n", examScore));
                
                report.append("加减分评定：\n");
                report.append(String.format("加分总计：%.2f\n", bonusScore));
                report.append(String.format("扣分总计：%.2f\n\n", deductScore));
                
                report.append(String.format("最终评定总分：%.2f\n", totalScore));
                report.append(String.format("班级排名：%d\n", classRank));
                report.append(String.format("年级排名：%d\n\n", gradeRank));
                
                // 写入文件
                java.nio.file.Files.write(file.toPath(), report.toString().getBytes());
                
                JOptionPane.showMessageDialog(this, "成绩报告已导出到：" + file.getPath());
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "导出失败：" + ex.getMessage(),
                                        "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void addCategoryTitle(JPanel panel, GridBagConstraints gbc, int row, String title) {
        JLabel label = new JLabel(title);
        label.setFont(new Font("宋体", Font.BOLD, 14));
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.anchor = GridBagConstraints.WEST;
        panel.add(label, gbc);
    }

    private void addSeparator(JPanel panel, GridBagConstraints gbc, int row) {
        JSeparator separator = new JSeparator();
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        panel.add(separator, gbc);
        gbc.fill = GridBagConstraints.NONE;
    }

    private void addScoreWithProgress(JPanel panel, GridBagConstraints gbc, int row, String label, double value, double max) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.anchor = GridBagConstraints.EAST;
        panel.add(new JLabel(label), gbc);
        
        JProgressBar progressBar = new JProgressBar(0, (int)max);
        progressBar.setValue((int)value);
        progressBar.setStringPainted(true);
        progressBar.setString(String.format("%.2f", value));
        progressBar.setPreferredSize(new Dimension(150, 20));
        
        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.WEST;
        panel.add(progressBar, gbc);
    }

    private void addScoreWithColor(JPanel panel, GridBagConstraints gbc, int row, String label, double value, Color color) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.anchor = GridBagConstraints.EAST;
        panel.add(new JLabel(label), gbc);
        
        JLabel scoreLabel = new JLabel(String.format("%.2f", value));
        scoreLabel.setForeground(color);
        scoreLabel.setFont(new Font("宋体", Font.BOLD, 14));
        
        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.WEST;
        panel.add(scoreLabel, gbc);
    }

    private void addRankInfo(JPanel panel, GridBagConstraints gbc, int row, String label, int value) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.anchor = GridBagConstraints.EAST;
        panel.add(new JLabel(label), gbc);
        
        JLabel rankLabel = new JLabel(String.valueOf(value));
        rankLabel.setFont(new Font("宋体", Font.BOLD, 14));
        
        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.WEST;
        panel.add(rankLabel, gbc);
    }

    private JPanel createProfilePanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        
        // 显示个人信息
        int row = 0;
        
        // 学号
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.anchor = GridBagConstraints.EAST;
        panel.add(new JLabel("学号："), gbc);
        
        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.WEST;
        panel.add(new JLabel(studentId), gbc);
        
        // 姓名
        row++;
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.anchor = GridBagConstraints.EAST;
        panel.add(new JLabel("姓名："), gbc);
        
        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.WEST;
        panel.add(new JLabel(user.getName()), gbc);
        
        // 班级
        row++;
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.anchor = GridBagConstraints.EAST;
        panel.add(new JLabel("班级："), gbc);
        
        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.WEST;
        panel.add(new JLabel(className), gbc);
        
        // 修改密码
        row++;
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        JButton changePasswordButton = new JButton("修改密码");
        changePasswordButton.addActionListener(e -> showChangePasswordDialog());
        panel.add(changePasswordButton, gbc);
        
        return panel;
    }

    private void showChangePasswordDialog() {
        JPanel panel = new JPanel(new GridLayout(3, 2));
        JPasswordField oldPassField = new JPasswordField();
        JPasswordField newPassField = new JPasswordField();
        JPasswordField confirmPassField = new JPasswordField();
        
        panel.add(new JLabel("原密码："));
        panel.add(oldPassField);
        panel.add(new JLabel("新密码："));
        panel.add(newPassField);
        panel.add(new JLabel("确认密码："));
        panel.add(confirmPassField);
        
        int result = JOptionPane.showConfirmDialog(this, panel, "修改密码",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
                
        if (result == JOptionPane.OK_OPTION) {
            String oldPass = new String(oldPassField.getPassword());
            String newPass = new String(newPassField.getPassword());
            String confirmPass = new String(confirmPassField.getPassword());
            
            if (!newPass.equals(confirmPass)) {
                JOptionPane.showMessageDialog(this, "两次输入的新密码不一致！", 
                                           "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            try (Connection conn = DBUtil.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(
                         "UPDATE users SET password = ? WHERE id = ? AND password = ?")) {
                
                stmt.setString(1, newPass);
                stmt.setInt(2, user.getId());
                stmt.setString(3, oldPass);
                
                int updated = stmt.executeUpdate();
                if (updated > 0) {
                    JOptionPane.showMessageDialog(this, "密码修改成功！");
                } else {
                    JOptionPane.showMessageDialog(this, "原密码错误！", 
                                               "错误", JOptionPane.ERROR_MESSAGE);
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "修改密码失败：" + ex.getMessage(), 
                                           "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showProofMaterial(String proofMaterial) {
        if (proofMaterial == null || proofMaterial.trim().isEmpty() || "无".equals(proofMaterial)) {
            JOptionPane.showMessageDialog(this, "没有上传证明材料！", "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        File file = new File(proofMaterial);
        if (!file.exists()) {
            JOptionPane.showMessageDialog(this, "文件不存在：" + proofMaterial, "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            // 使用系统默认程序打开文件
            Desktop.getDesktop().open(file);
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "无法打开文件：" + ex.getMessage(),
                                       "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
} 