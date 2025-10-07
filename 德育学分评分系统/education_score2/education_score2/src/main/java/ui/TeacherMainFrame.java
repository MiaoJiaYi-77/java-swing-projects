package main.java.ui;

import main.java.db.DButil;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TeacherMainFrame extends JFrame {
    private final String username;
    private final String role;
    private static final Color PRIMARY_COLOR = new Color(51, 122, 183);
    private static final Color SUCCESS_COLOR = new Color(92, 184, 92);
    private static final Color BACKGROUND_COLOR = Color.WHITE;
    private static final Font MAIN_FONT = new Font("微软雅黑", Font.PLAIN, 14);
    private static final Font TITLE_FONT = new Font("微软雅黑", Font.BOLD, 20);

    public TeacherMainFrame(String username, String role) {
        this.username = username;
        this.role = role;
        setTitle("软件学院德育评分系统 - " + (role.equals("teacher") ? "班主任" : "辅导员") + "界面");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // 创建主面板
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // 创建左侧导航面板
        JPanel navPanel = new JPanel();
        navPanel.setLayout(new BoxLayout(navPanel, BoxLayout.Y_AXIS));
        navPanel.setBackground(new Color(51, 51, 51));
        navPanel.setPreferredSize(new Dimension(200, 0));
        navPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));

        JLabel welcomeLabel = new JLabel("欢迎, " + username);
        welcomeLabel.setForeground(Color.WHITE);
        welcomeLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));
        welcomeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        welcomeLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        navPanel.add(welcomeLabel);

        // 主内容面板
        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(Color.WHITE);

        String[] navItems = {"审核学生评分", "统计查询"};
        JPanel[] panels = {
            createAuditPanel(),
            createStatisticsPanel()
        };
        final int[] currentPanel = {0};
        for (int i = 0; i < navItems.length; i++) {
            int idx = i;
            JButton navButton = new JButton(navItems[i]);
            navButton.setFont(new Font("微软雅黑", Font.PLAIN, 14));
            navButton.setForeground(Color.WHITE);
            navButton.setBackground(new Color(51, 51, 51));
            navButton.setBorderPainted(false);
            navButton.setFocusPainted(false);
            navButton.setAlignmentX(Component.CENTER_ALIGNMENT);
            navButton.setMaximumSize(new Dimension(180, 40));
            navButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
            navButton.addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseEntered(java.awt.event.MouseEvent evt) {
                    navButton.setBackground(new Color(70, 70, 70));
                }
                public void mouseExited(java.awt.event.MouseEvent evt) {
                    navButton.setBackground(new Color(51, 51, 51));
                }
            });
            navButton.addActionListener(e -> {
                contentPanel.removeAll();
                contentPanel.add(panels[idx], BorderLayout.CENTER);
                contentPanel.revalidate();
                contentPanel.repaint();
                currentPanel[0] = idx;
            });
            navPanel.add(navButton);
            navPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        }

        JButton logoutButton = new JButton("退出登录");
        logoutButton.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        logoutButton.setForeground(Color.WHITE);
        logoutButton.setBackground(new Color(51, 51, 51));
        logoutButton.setBorderPainted(false);
        logoutButton.setFocusPainted(false);
        logoutButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        logoutButton.setMaximumSize(new Dimension(180, 40));
        logoutButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        logoutButton.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(
                this,
                "确定要退出登录吗？",
                "确认",
                JOptionPane.YES_NO_OPTION
            );
            if (confirm == JOptionPane.YES_OPTION) {
                this.dispose();
                new LoginFrame().setVisible(true);
            }
        });
        logoutButton.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                logoutButton.setBackground(new Color(70, 70, 70));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                logoutButton.setBackground(new Color(51, 51, 51));
            }
        });
        navPanel.add(Box.createVerticalGlue());
        navPanel.add(logoutButton);

        contentPanel.add(panels[0], BorderLayout.CENTER);

        mainPanel.add(navPanel, BorderLayout.WEST);
        mainPanel.add(contentPanel, BorderLayout.CENTER);
        add(mainPanel);
    }

    private JPanel createAuditPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(BACKGROUND_COLOR);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // 创建标题
        JLabel titleLabel = new JLabel("学生评分审核", SwingConstants.CENTER);
        titleLabel.setFont(TITLE_FONT);
        titleLabel.setForeground(new Color(51, 51, 51));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        
        // 创建表格模型
        DefaultTableModel model = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 7;
            }
        };
        
        // 设置表格列
        String[] columns = {"学号", "姓名", "班级", "基础分", "考察分", "加分", "总分", "审核状态"};
        for (String column : columns) {
            model.addColumn(column);
        }

        // 创建表格并设置样式
        JTable table = new JTable(model);
        table.setFont(MAIN_FONT);
        table.setRowHeight(30);
        table.setShowGrid(true);
        table.setGridColor(new Color(230, 230, 230));
        
        // 设置表头样式
        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("微软雅黑", Font.BOLD, 14));
        header.setBackground(new Color(240, 240, 240));
        header.setForeground(new Color(51, 51, 51));
        
        // 设置单元格渲染器
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        // 加载数据
        loadAuditData(model);

        // 创建按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonPanel.setBackground(BACKGROUND_COLOR);
        
        // 创建审核按钮
        JButton auditButton = createStyledButton("审核", PRIMARY_COLOR);
        auditButton.addActionListener(e -> {
            int selectedRow = table.getSelectedRow();
            if (selectedRow >= 0) {
                String studentId = (String) table.getValueAt(selectedRow, 0);
                showAuditDialog(studentId);
                loadAuditData(model);
            } else {
                showWarningMessage("请选择要审核的学生！");
            }
        });

        buttonPanel.add(auditButton);

        // 添加到主面板
        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    private void loadAuditData(DefaultTableModel model) {
        model.setRowCount(0); // 清空现有数据
        
        try (Connection conn = DButil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                 "SELECT u.student_id, u.real_name, c.class_name, " +
                 "sr.base_score, sr.exam_score, sr.bonus_score, sr.total_score, sr.status " +
                 "FROM score_records sr " +
                 "JOIN users u ON sr.student_id = u.user_id " +
                 "JOIN classes c ON u.class_id = c.class_id " +
                 "WHERE sr.status IN ('draft', 'submitted', 'approved')")) {
            
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getString("student_id"),
                    rs.getString("real_name"),
                    rs.getString("class_name"),
                    rs.getDouble("base_score"),
                    rs.getDouble("exam_score"),
                    rs.getDouble("bonus_score"),
                    rs.getDouble("total_score"),
                    getStatusText(rs.getString("status"))
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载审核数据失败：" + e.getMessage());
        }
    }

    private void showAuditDialog(String studentId) {
        JDialog dialog = new JDialog(this, "审核学生评分", true);
        dialog.setSize(700, 600);
        dialog.setLocationRelativeTo(this);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(BACKGROUND_COLOR);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(BACKGROUND_COLOR);

        // 基本信息面板
        JPanel basicInfoPanel = createPanelWithBorder("基本信息");
        basicInfoPanel.setLayout(new GridLayout(0, 2, 10, 5));
        String realName = "", className = "";
        double baseScore = 0, examScore = 0, bonusScore = 0, deductionScore = 0, totalScore = 0;
        int recordId = 0;
        try (Connection conn = DButil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                "SELECT u.real_name, c.class_name, sr.base_score, sr.exam_score, sr.bonus_score, sr.deduction_score, sr.total_score, sr.record_id " +
                "FROM score_records sr " +
                "JOIN users u ON sr.student_id = u.user_id " +
                "JOIN classes c ON u.class_id = c.class_id " +
                "WHERE u.student_id = ? AND (sr.status='submitted' OR sr.status='monitor_submitted' OR sr.status='teacher_submitted' OR sr.status='counselor_submitted') LIMIT 1")) {
            stmt.setString(1, studentId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                realName = rs.getString("real_name");
                className = rs.getString("class_name");
                baseScore = rs.getDouble("base_score");
                examScore = rs.getDouble("exam_score");
                bonusScore = rs.getDouble("bonus_score");
                deductionScore = rs.getDouble("deduction_score");
                totalScore = rs.getDouble("total_score");
                recordId = rs.getInt("record_id");
            }
        } catch (SQLException e) { e.printStackTrace(); }
        final int finalRecordId = recordId;
        basicInfoPanel.add(new JLabel("姓名:")); basicInfoPanel.add(new JLabel(realName));
        basicInfoPanel.add(new JLabel("班级:")); basicInfoPanel.add(new JLabel(className));
        basicInfoPanel.add(new JLabel("基础分:")); basicInfoPanel.add(new JLabel(String.valueOf(baseScore)));
        basicInfoPanel.add(new JLabel("考察分:")); basicInfoPanel.add(new JLabel(String.valueOf(examScore)));

        // 加分项审核面板
        JPanel bonusPanel = createPanelWithBorder("加分项审核");
        bonusPanel.setLayout(new BoxLayout(bonusPanel, BoxLayout.Y_AXIS));
        List<BonusAuditRow> bonusRows = new ArrayList<>();
        try (Connection conn = DButil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                "SELECT sba.application_id, bi.item_name, sba.score, sba.status FROM student_bonus_applications sba " +
                "JOIN bonus_items bi ON sba.bonus_id = bi.bonus_id " +
                "JOIN users u ON sba.student_id = u.user_id WHERE u.student_id = ?")) {
            stmt.setString(1, studentId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                int appId = rs.getInt("application_id");
                String itemName = rs.getString("item_name");
                double score = rs.getDouble("score");
                String status = rs.getString("status");
                JPanel rowPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
                rowPanel.setBackground(Color.WHITE);
                JLabel nameLabel = new JLabel(itemName);
                JTextField scoreField = new JTextField(String.valueOf(score), 5);
                JComboBox<String> statusCombo = new JComboBox<>(new String[]{"通过", "驳回"});
                statusCombo.setSelectedItem(status.equals("approved") ? "通过" : "驳回");
                rowPanel.add(nameLabel);
                rowPanel.add(new JLabel("分值:"));
                rowPanel.add(scoreField);
                rowPanel.add(new JLabel("审核:"));
                rowPanel.add(statusCombo);
                bonusPanel.add(rowPanel);
                bonusRows.add(new BonusAuditRow(appId, scoreField, statusCombo));
            }
        } catch (SQLException e) { /* 可忽略 */ }

        // 扣分项审核面板
        JPanel deductionPanel = createPanelWithBorder("扣分项审核");
        deductionPanel.setLayout(new BoxLayout(deductionPanel, BoxLayout.Y_AXIS));
        List<DeductionAuditRow> deductionRows = new ArrayList<>();
        try (Connection conn = DButil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                "SELECT sda.application_id, di.item_name, sda.score, sda.status FROM student_deduction_applications sda " +
                "JOIN deduction_items di ON sda.deduction_id = di.deduction_id " +
                "JOIN users u ON sda.student_id = u.user_id WHERE u.student_id = ?")) {
            stmt.setString(1, studentId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                int appId = rs.getInt("application_id");
                String itemName = rs.getString("item_name");
                double score = rs.getDouble("score");
                String status = rs.getString("status");
                JPanel rowPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
                rowPanel.setBackground(Color.WHITE);
                JLabel nameLabel = new JLabel(itemName);
                JTextField scoreField = new JTextField(String.valueOf(score), 5);
                JComboBox<String> statusCombo = new JComboBox<>(new String[]{"通过", "驳回"});
                statusCombo.setSelectedItem(status.equals("approved") ? "通过" : "驳回");
                rowPanel.add(nameLabel);
                rowPanel.add(new JLabel("分值:"));
                rowPanel.add(scoreField);
                rowPanel.add(new JLabel("审核:"));
                rowPanel.add(statusCombo);
                deductionPanel.add(rowPanel);
                deductionRows.add(new DeductionAuditRow(appId, scoreField, statusCombo));
            }
        } catch (SQLException e) { /* 可忽略 */ }

        // 审核意见面板
        JPanel commentPanel = createPanelWithBorder("审核意见");
        JTextArea commentsArea = new JTextArea(3, 20);
        commentsArea.setFont(MAIN_FONT);
        commentsArea.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(204, 204, 204)),
            BorderFactory.createEmptyBorder(5, 8, 5, 8)
        ));
        commentPanel.add(new JScrollPane(commentsArea));

        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonPanel.setBackground(BACKGROUND_COLOR);
        JButton approveButton = createStyledButton("通过", SUCCESS_COLOR);
        JButton rejectButton = createStyledButton("驳回", new Color(217, 83, 79));
        JButton cancelButton = createStyledButton("取消", new Color(108, 117, 125));
        buttonPanel.add(approveButton);
        buttonPanel.add(rejectButton);
        buttonPanel.add(cancelButton);

        // 组装面板
        contentPanel.add(basicInfoPanel);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        contentPanel.add(bonusPanel);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        contentPanel.add(deductionPanel);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        contentPanel.add(commentPanel);

        mainPanel.add(contentPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        // 审核按钮事件
        approveButton.addActionListener(e -> {
            handleAudit(studentId, finalRecordId, bonusRows, deductionRows, commentsArea.getText(), true);
            dialog.dispose();
            loadAuditData((DefaultTableModel) ((JTable) ((JScrollPane) ((JPanel) contentPanel).getComponent(1)).getViewport().getView()).getModel());
            JOptionPane.showMessageDialog(this, "审核通过！");
        });
        rejectButton.addActionListener(e -> {
            handleAudit(studentId, finalRecordId, bonusRows, deductionRows, commentsArea.getText(), false);
            dialog.dispose();
            loadAuditData((DefaultTableModel) ((JTable) ((JScrollPane) ((JPanel) contentPanel).getComponent(1)).getViewport().getView()).getModel());
            JOptionPane.showMessageDialog(this, "已驳回该自评！");
        });
        cancelButton.addActionListener(e -> dialog.dispose());

        dialog.add(mainPanel);
        dialog.setVisible(true);
    }

    // 审核行结构
    private static class BonusAuditRow {
        int appId;
        JTextField scoreField;
        JComboBox<String> statusCombo;
        BonusAuditRow(int appId, JTextField scoreField, JComboBox<String> statusCombo) {
            this.appId = appId;
            this.scoreField = scoreField;
            this.statusCombo = statusCombo;
        }
    }
    private static class DeductionAuditRow {
        int appId;
        JTextField scoreField;
        JComboBox<String> statusCombo;
        DeductionAuditRow(int appId, JTextField scoreField, JComboBox<String> statusCombo) {
            this.appId = appId;
            this.scoreField = scoreField;
            this.statusCombo = statusCombo;
        }
    }

    // 审核处理
    private void handleAudit(String studentId, int recordId, List<BonusAuditRow> bonusRows, List<DeductionAuditRow> deductionRows, String comment, boolean isApprove) {
        Connection conn = null;
        try {
            conn = DButil.getConnection();
            conn.setAutoCommit(false);
            double bonusSum = 0;
            double deductionSum = 0;
            // 1. 更新加分项审核结果
            for (BonusAuditRow row : bonusRows) {
                double score = 0;
                try { score = Double.parseDouble(row.scoreField.getText().trim()); } catch (Exception ignore) {}
                String status = row.statusCombo.getSelectedItem().equals("通过") ? "approved" : "rejected";
                PreparedStatement stmt = conn.prepareStatement("UPDATE student_bonus_applications SET status=?, score=? WHERE application_id=?");
                stmt.setString(1, status);
                stmt.setDouble(2, status.equals("approved") ? score : 0);
                stmt.setInt(3, row.appId);
                stmt.executeUpdate();
                stmt.close();
                if (status.equals("approved")) bonusSum += score;
            }
            // 2. 更新扣分项审核结果
            for (DeductionAuditRow row : deductionRows) {
                double score = 0;
                try { score = Double.parseDouble(row.scoreField.getText().trim()); } catch (Exception ignore) {}
                String status = row.statusCombo.getSelectedItem().equals("通过") ? "approved" : "rejected";
                PreparedStatement stmt = conn.prepareStatement("UPDATE student_deduction_applications SET status=?, score=? WHERE application_id=?");
                stmt.setString(1, status);
                stmt.setDouble(2, status.equals("approved") ? score : 0);
                stmt.setInt(3, row.appId);
                stmt.executeUpdate();
                stmt.close();
                if (status.equals("approved")) deductionSum += score;
            }
            // 3. 更新score_records的加分、扣分、总分
            // 先查基础分、考察分
            double baseScore = 0, examScore = 0;
            PreparedStatement getBase = conn.prepareStatement("SELECT base_score, exam_score FROM score_records WHERE record_id=?");
            getBase.setInt(1, recordId);
            ResultSet rs = getBase.executeQuery();
            if (rs.next()) {
                baseScore = rs.getDouble("base_score");
                examScore = rs.getDouble("exam_score");
            }
            rs.close();
            getBase.close();
            double totalScore = baseScore + examScore + bonusSum - deductionSum;
            // 4. 审核流程推进
            String nextStatus = getNextStatusForRole(isApprove);
            PreparedStatement updateScore = conn.prepareStatement("UPDATE score_records SET bonus_score=?, deduction_score=?, total_score=?, status=? WHERE record_id=?");
            updateScore.setDouble(1, bonusSum);
            updateScore.setDouble(2, deductionSum);
            updateScore.setDouble(3, totalScore);
            updateScore.setString(4, isApprove ? nextStatus : "rejected");
            updateScore.setInt(5, recordId);
            updateScore.executeUpdate();
            updateScore.close();
            // 5. 写入审核记录
            int auditorId = 0;
            PreparedStatement getAuditor = conn.prepareStatement("SELECT user_id FROM users WHERE username=?");
            getAuditor.setString(1, username);
            ResultSet auditorRs = getAuditor.executeQuery();
            if (auditorRs.next()) auditorId = auditorRs.getInt("user_id");
            auditorRs.close();
            getAuditor.close();
            String auditType = getAuditTypeForRole();
            PreparedStatement insAudit = conn.prepareStatement("INSERT INTO audit_records (record_id, auditor_id, audit_type, status, comments) VALUES (?, ?, ?, ?, ?)");
            insAudit.setInt(1, recordId);
            insAudit.setInt(2, auditorId);
            insAudit.setString(3, auditType);
            insAudit.setString(4, isApprove ? "approved" : "rejected");
            insAudit.setString(5, comment);
            insAudit.executeUpdate();
            insAudit.close();
            conn.commit();
        } catch (Exception ex) {
            ex.printStackTrace();
            if (conn != null) try { conn.rollback(); } catch (SQLException ignore) {}
            JOptionPane.showMessageDialog(this, "审核失败：" + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        } finally {
            if (conn != null) try { conn.setAutoCommit(true); conn.close(); } catch (SQLException ignore) {}
        }
    }

    // 根据当前角色推进审核流程
    private String getNextStatusForRole(boolean isApprove) {
        if (!isApprove) return "draft";  // 驳回时设置为草稿状态
        // 辅导员和教师都可以最终审核通过
        if (role.equals("counselor") || role.equals("teacher")) return "approved";
        // 其他角色保持submitted状态
        return "submitted";
    }
    // 获取审核类型
    private String getAuditTypeForRole() {
        if (role.equals("monitor")) return "monitor";
        if (role.equals("teacher")) return "teacher";
        if (role.equals("counselor")) return "counselor";
        return "teacher";
    }

    private JPanel createStatisticsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(BACKGROUND_COLOR);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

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

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        return panel;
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
        
        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("微软雅黑", Font.BOLD, 14));
        header.setBackground(new Color(240, 240, 240));
        header.setForeground(new Color(51, 51, 51));
        
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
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

    private void handleExport(JTable table) {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("选择导出位置");
            if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                exportToFile(table, fileChooser.getSelectedFile().getPath());
            }
    }

    private void loadClassesAndGrades(JComboBox<String> classCombo, JComboBox<String> gradeCombo) {
        try (Connection conn = DButil.getConnection();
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
        
        try (Connection conn = DButil.getConnection()) {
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

    // 状态转中文
    private String getStatusText(String status) {
        switch (status) {
            case "draft": return "草稿";
            case "submitted": return "已提交";
            case "approved": return "已通过";
            default: return status;
        }
    }
} 