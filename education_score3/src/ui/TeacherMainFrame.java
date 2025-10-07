package ui;

import entity.User;
import util.DBUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Vector;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

public class TeacherMainFrame extends JFrame {
    private User user;
    private JTabbedPane tabbedPane;
    private String className;

    public TeacherMainFrame(User user) {
        this.user = user;
        loadTeacherInfo();
        
        setTitle("德育学分评定系统 - 教师端");
        setSize(1000, 600);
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
        tabbedPane.addTab("待审核项目", createPendingReviewPanel());
        tabbedPane.addTab("班级成绩概览", createClassOverviewPanel());
        tabbedPane.addTab("个人信息", createProfilePanel());

        // 使用新的布局
        setLayout(new BorderLayout());
        add(topPanel, BorderLayout.NORTH);
        add(tabbedPane, BorderLayout.CENTER);
    }

    private void loadTeacherInfo() {
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                     "SELECT ct.class_name FROM class_teacher ct WHERE ct.teacher_id = ?")) {
            stmt.setInt(1, user.getId());
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    className = rs.getString("class_name");
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载教师信息失败：" + ex.getMessage(),
                                        "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JPanel createPendingReviewPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        // 创建表格模型
        Vector<String> columnNames = new Vector<>();
        columnNames.add("学号");
        columnNames.add("姓名");
        columnNames.add("项目名称");
        columnNames.add("类别");
        columnNames.add("分值");
        columnNames.add("提交时间");
        columnNames.add("状态");
        columnNames.add("证明材料");
        columnNames.add("操作");

        DefaultTableModel model = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // 所有单元格都不可编辑
            }
        };

        JTable table = new JTable(model);
        table.setRowHeight(35); // 增加行高以适应按钮

        // 设置表格渲染器
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                if (column == 8) { // 操作列
                    JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
                    String status = (String) table.getValueAt(row, 6);
                    if ("待审核".equals(status)) {
                        JButton approveBtn = new JButton("通过");
                        JButton rejectBtn = new JButton("拒绝");
                        buttonPanel.add(approveBtn);
                        buttonPanel.add(rejectBtn);
                        return buttonPanel;
                    } else {
                        JLabel label = new JLabel("已处理");
                        label.setHorizontalAlignment(SwingConstants.CENTER);
                        return label;
                    }
                } else if (column == 7) { // 证明材料列
                    JButton viewBtn = new JButton("查看");
                    viewBtn.setEnabled(!"无".equals(value));
                    return viewBtn;
                } else if (column == 6) { // 状态列
                    Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                    String status = value.toString();
                    switch (status) {
                        case "待审核":
                            setForeground(new Color(218, 165, 32));
                            break;
                        case "已通过":
                            setForeground(new Color(46, 139, 87));
                            break;
                        case "已拒绝":
                            setForeground(new Color(178, 34, 34));
                            break;
                    }
                    return c;
                }
                return super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            }
        });

        // 添加表格点击事件监听器
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int row = table.rowAtPoint(e.getPoint());
                int col = table.columnAtPoint(e.getPoint());
                
                if (row < 0) return;
                
                String status = (String) table.getValueAt(row, 6);
                
                if (col == 8 && "待审核".equals(status)) { // 操作列
                    // 获取点击的相对位置
                    JPanel buttonPanel = (JPanel) table.getCellRenderer(row, col)
                            .getTableCellRendererComponent(table, null, false, false, row, col);
                    
                    int buttonWidth = 65; // 按钮大约宽度
                    int gap = 5; // 按钮之间的间隔
                    int totalWidth = buttonWidth * 2 + gap;
                    int startX = (table.getColumnModel().getColumn(col).getWidth() - totalWidth) / 2;
                    
                    int clickX = e.getPoint().x - table.getCellRect(row, col, false).x;
                    
                    if (clickX >= startX && clickX <= startX + buttonWidth) {
                        // 点击了"通过"按钮
                        updateScoreStatus(row, "已通过");
                    } else if (clickX >= startX + buttonWidth + gap && clickX <= startX + totalWidth) {
                        // 点击了"拒绝"按钮
                        updateScoreStatus(row, "已拒绝");
                    }
                } else if (col == 7) { // 证明材料列
                    String proofMaterial = table.getValueAt(row, col).toString();
                    if (!"无".equals(proofMaterial)) {
                        // 显示证明材料
                        showProofMaterial(proofMaterial);
                    }
                }
            }
        });

        // 设置列宽
        table.getColumnModel().getColumn(0).setPreferredWidth(80);  // 学号
        table.getColumnModel().getColumn(1).setPreferredWidth(80);  // 姓名
        table.getColumnModel().getColumn(2).setPreferredWidth(150); // 项目名称
        table.getColumnModel().getColumn(3).setPreferredWidth(80);  // 类别
        table.getColumnModel().getColumn(4).setPreferredWidth(60);  // 分值
        table.getColumnModel().getColumn(5).setPreferredWidth(150); // 提交时间
        table.getColumnModel().getColumn(6).setPreferredWidth(80);  // 状态
        table.getColumnModel().getColumn(7).setPreferredWidth(100); // 证明材料
        table.getColumnModel().getColumn(8).setPreferredWidth(150); // 操作

        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);

        // 添加刷新按钮
        JButton refreshButton = new JButton("刷新");
        refreshButton.addActionListener(e -> loadPendingReviews(model));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(refreshButton);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        // 加载待审核数据
        loadPendingReviews(model);

        return panel;
    }

    private void loadPendingReviews(DefaultTableModel model) {
        model.setRowCount(0);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                     "SELECT s.student_id, u.name, si.name as item_name, " +
                     "si.category, si.score, sri.submit_time, sri.status, " +
                     "sri.proof_material, sri.id as record_item_id " +
                     "FROM score_record_items sri " +
                     "JOIN score_records sr ON sri.score_record_id = sr.id " +
                     "JOIN students s ON sr.student_id = s.id " +
                     "JOIN users u ON s.id = u.id " +
                     "JOIN score_items si ON sri.score_item_id = si.id " +
                     "WHERE s.class_name = ? " +
                     "ORDER BY sri.submit_time DESC")) {
            
            stmt.setString(1, className);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getString("student_id"));
                row.add(rs.getString("name"));
                row.add(rs.getString("item_name"));
                row.add(rs.getString("category"));
                row.add(rs.getDouble("score"));
                row.add(sdf.format(rs.getTimestamp("submit_time")));
                row.add(rs.getString("status"));
                
                String proofMaterial = rs.getString("proof_material");
                // 存储实际的文件路径，但显示"查看"按钮
                row.add(proofMaterial != null && !proofMaterial.trim().isEmpty() ? proofMaterial : "无");
                
                row.add(""); // 操作列
                model.addRow(row);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载待审核项目失败：" + ex.getMessage(),
                                        "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateScoreStatus(int row, String status) {
        try (Connection conn = DBUtil.getConnection()) {
            conn.setAutoCommit(false);
            try {
                // 1. 更新评分项状态
                JTable table = getReviewTable();
                String studentId = (String) table.getValueAt(row, 0);
                String itemName = (String) table.getValueAt(row, 2);
                
                try (PreparedStatement stmt = conn.prepareStatement(
                        "UPDATE score_record_items sri " +
                        "JOIN score_records sr ON sri.score_record_id = sr.id " +
                        "JOIN students s ON sr.student_id = s.id " +
                        "JOIN score_items si ON sri.score_item_id = si.id " +
                        "SET sri.status = ? " +
                        "WHERE s.student_id = ? AND si.name = ?")) {
                    stmt.setString(1, status);
                    stmt.setString(2, studentId);
                    stmt.setString(3, itemName);
                    stmt.executeUpdate();
                }

                // 2. 更新加分和扣分总计
                try (PreparedStatement stmt = conn.prepareStatement(
                        "UPDATE score_records sr " +
                        "JOIN students s ON sr.student_id = s.id " +
                        "SET sr.bonus_score = (" +
                        "    SELECT COALESCE(SUM(si.score), 0) " +
                        "    FROM score_record_items sri " +
                        "    JOIN score_items si ON sri.score_item_id = si.id " +
                        "    WHERE sri.score_record_id = sr.id " +
                        "    AND si.category = '加分项'), " +
                        "    sr.deduct_score = (" +
                        "    SELECT COALESCE(SUM(ABS(si.score)), 0) " +
                        "    FROM score_record_items sri " +
                        "    JOIN score_items si ON sri.score_item_id = si.id " +
                        "    WHERE sri.score_record_id = sr.id " +
                        "    AND si.category = '扣分项'), " +
                        "    sr.total_score = sr.base_score + sr.exam_score + " +
                        "    (SELECT COALESCE(SUM(si.score), 0) " +
                        "     FROM score_record_items sri " +
                        "     JOIN score_items si ON sri.score_item_id = si.id " +
                        "     WHERE sri.score_record_id = sr.id " +
                        "     AND si.category = '加分项') - " +
                        "    (SELECT COALESCE(SUM(ABS(si.score)), 0) " +
                        "     FROM score_record_items sri " +
                        "     JOIN score_items si ON sri.score_item_id = si.id " +
                        "     WHERE sri.score_record_id = sr.id " +
                        "     AND si.category = '扣分项') " +
                        "WHERE s.student_id = ?")) {
                    stmt.setString(1, studentId);
                    stmt.executeUpdate();
                }

                // 3. 更新排名
                updateRanks(conn, studentId);

                conn.commit();
                
                // 刷新表格显示
                DefaultTableModel model = (DefaultTableModel) table.getModel();
                loadPendingReviews(model);
                
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "更新状态失败：" + ex.getMessage(),
                                        "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateRanks(Connection conn, String studentId) throws SQLException {
        // 更新班级排名
        try (PreparedStatement stmt = conn.prepareStatement(
                "UPDATE score_records r1 " +
                "JOIN students s1 ON r1.student_id = s1.id " +
                "SET r1.class_rank = (" +
                "    SELECT rank_num FROM (" +
                "        SELECT r2.student_id, (@rank := @rank + 1) as rank_num " +
                "        FROM score_records r2 " +
                "        JOIN students s2 ON r2.student_id = s2.id " +
                "        CROSS JOIN (SELECT @rank := 0) r " +
                "        WHERE s2.class_name = (SELECT class_name FROM students WHERE student_id = ?) " +
                "        ORDER BY (r2.base_score + r2.exam_score + " +
                "                (SELECT COALESCE(SUM(si.score), 0) " +
                "                 FROM score_record_items sri " +
                "                 JOIN score_items si ON sri.score_item_id = si.id " +
                "                 WHERE sri.score_record_id = r2.id " +
                "                 AND si.category = '加分项') - " +
                "                (SELECT COALESCE(SUM(ABS(si.score)), 0) " +
                "                 FROM score_record_items sri " +
                "                 JOIN score_items si ON sri.score_item_id = si.id " +
                "                 WHERE sri.score_record_id = r2.id " +
                "                 AND si.category = '扣分项')) DESC" +
                "    ) ranks " +
                "    WHERE ranks.student_id = r1.student_id" +
                ") " +
                "WHERE s1.student_id = ?")) {
            stmt.setString(1, studentId);
            stmt.setString(2, studentId);
            stmt.executeUpdate();
        }

        // 更新年级排名
        try (PreparedStatement stmt = conn.prepareStatement(
                "UPDATE score_records r1 " +
                "JOIN students s1 ON r1.student_id = s1.id " +
                "SET r1.grade_rank = (" +
                "    SELECT rank_num FROM (" +
                "        SELECT r2.student_id, (@rank := @rank + 1) as rank_num " +
                "        FROM score_records r2 " +
                "        JOIN students s2 ON r2.student_id = s2.id " +
                "        CROSS JOIN (SELECT @rank := 0) r " +
                "        ORDER BY (r2.base_score + r2.exam_score + " +
                "                (SELECT COALESCE(SUM(si.score), 0) " +
                "                 FROM score_record_items sri " +
                "                 JOIN score_items si ON sri.score_item_id = si.id " +
                "                 WHERE sri.score_record_id = r2.id " +
                "                 AND si.category = '加分项') - " +
                "                (SELECT COALESCE(SUM(ABS(si.score)), 0) " +
                "                 FROM score_record_items sri " +
                "                 JOIN score_items si ON sri.score_item_id = si.id " +
                "                 WHERE sri.score_record_id = r2.id " +
                "                 AND si.category = '扣分项')) DESC" +
                "    ) ranks " +
                "    WHERE ranks.student_id = r1.student_id" +
                ") " +
                "WHERE s1.student_id = ?")) {
            stmt.setString(1, studentId);
            stmt.executeUpdate();
        }
    }

    private JTable getReviewTable() {
        // 获取待审核面板中的表格
        JPanel reviewPanel = (JPanel) tabbedPane.getComponentAt(0);
        JScrollPane scrollPane = (JScrollPane) reviewPanel.getComponent(0);
        return (JTable) scrollPane.getViewport().getView();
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

    private JPanel createClassOverviewPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        // 创建表格模型
        Vector<String> columnNames = new Vector<>();
        columnNames.add("学号");
        columnNames.add("姓名");
        columnNames.add("基础分");
        columnNames.add("考察分");
        columnNames.add("加分");
        columnNames.add("扣分");
        columnNames.add("总分");
        columnNames.add("班级排名");
        columnNames.add("年级排名");

        DefaultTableModel model = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(model);
        table.setRowHeight(25);

        // 设置列宽
        table.getColumnModel().getColumn(0).setPreferredWidth(100);
        table.getColumnModel().getColumn(1).setPreferredWidth(80);
        table.getColumnModel().getColumn(2).setPreferredWidth(70);
        table.getColumnModel().getColumn(3).setPreferredWidth(70);
        table.getColumnModel().getColumn(4).setPreferredWidth(70);
        table.getColumnModel().getColumn(5).setPreferredWidth(70);
        table.getColumnModel().getColumn(6).setPreferredWidth(70);
        table.getColumnModel().getColumn(7).setPreferredWidth(80);
        table.getColumnModel().getColumn(8).setPreferredWidth(80);

        // 加载班级成绩数据
        loadClassScores(model);

        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);

        // 添加工具栏
        JPanel toolBar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        
        JButton refreshButton = new JButton("刷新");
        refreshButton.addActionListener(e -> loadClassScores(model));
        
        JButton exportButton = new JButton("导出成绩单");
        exportButton.addActionListener(e -> exportClassScores());
        
        toolBar.add(refreshButton);
        toolBar.add(exportButton);
        panel.add(toolBar, BorderLayout.SOUTH);

        return panel;
    }

    private void loadClassScores(DefaultTableModel model) {
        model.setRowCount(0);

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                     "SELECT s.student_id, u.name, " +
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
                     "sr.total_score, sr.class_rank, sr.grade_rank " +
                     "FROM students s " +
                     "JOIN users u ON s.id = u.id " +
                     "LEFT JOIN score_records sr ON s.id = sr.student_id " +
                     "WHERE s.class_name = ? " +
                     "ORDER BY sr.total_score DESC")) {
            
            stmt.setString(1, className);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getString("student_id"));
                row.add(rs.getString("name"));
                row.add(String.format("%.1f", rs.getDouble("base_score")));
                row.add(String.format("%.1f", rs.getDouble("exam_score")));
                row.add(String.format("%.1f", rs.getDouble("bonus_score")));
                row.add(String.format("%.1f", rs.getDouble("deduct_score")));
                
                double totalScore = rs.getDouble("base_score") + 
                                  rs.getDouble("exam_score") + 
                                  rs.getDouble("bonus_score") - 
                                  rs.getDouble("deduct_score");
                row.add(String.format("%.1f", totalScore));
                
                row.add(rs.getInt("class_rank"));
                row.add(rs.getInt("grade_rank"));
                model.addRow(row);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载班级成绩失败：" + ex.getMessage(),
                                        "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void exportClassScores() {
        try {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setSelectedFile(new File(className + "_成绩单.txt"));
            
            if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                File file = fileChooser.getSelectedFile();
                StringBuilder report = new StringBuilder();
                
                report.append(className).append(" 德育学分评定成绩单\n");
                report.append("===============================\n\n");
                
                // 获取表格数据
                JPanel overviewPanel = (JPanel) tabbedPane.getComponentAt(1);
                JScrollPane scrollPane = (JScrollPane) overviewPanel.getComponent(0);
                JTable table = (JTable) scrollPane.getViewport().getView();
                DefaultTableModel model = (DefaultTableModel) table.getModel();
                
                // 写入表头
                for (int i = 0; i < model.getColumnCount(); i++) {
                    report.append(String.format("%-12s", model.getColumnName(i)));
                }
                report.append("\n");
                
                // 写入数据
                for (int i = 0; i < model.getRowCount(); i++) {
                    for (int j = 0; j < model.getColumnCount(); j++) {
                        report.append(String.format("%-12s", model.getValueAt(i, j)));
                    }
                    report.append("\n");
                }
                
                // 写入文件
                java.nio.file.Files.write(file.toPath(), report.toString().getBytes());
                
                JOptionPane.showMessageDialog(this, "成绩单已导出到：" + file.getPath());
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "导出失败：" + ex.getMessage(),
                                        "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JPanel createProfilePanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        
        // 显示个人信息
        int row = 0;
        
        // 工号
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.anchor = GridBagConstraints.EAST;
        panel.add(new JLabel("工号："), gbc);
        
        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.WEST;
        panel.add(new JLabel(user.getUsername()), gbc);
        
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
        panel.add(new JLabel("管理班级："), gbc);
        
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
} 