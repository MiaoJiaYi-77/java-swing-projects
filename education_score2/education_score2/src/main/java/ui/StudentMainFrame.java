package main.java.ui;

import main.java.db.DButil;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.*;
import java.util.List;


public class StudentMainFrame extends JFrame {
    private final String username;
    private JTabbedPane tabbedPane;
    private List<BonusSelection> bonusSelections = new ArrayList<>();
    private List<DeductionSelection> deductionSelections = new ArrayList<>();
    private JTextField baseScoreField;
    private JTextField examScoreField;

    public StudentMainFrame(String username) {
        this.username = username;
        setTitle("软件学院德育评分系统 - 学生界面");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // 创建主面板
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        mainPanel.setBackground(Color.WHITE);

        // 创建左侧导航面板
        JPanel navPanel = createNavPanel();
        mainPanel.add(navPanel, BorderLayout.WEST);

        // 创建内容面板
        tabbedPane = new JTabbedPane();
        mainPanel.add(tabbedPane, BorderLayout.CENTER);
        add(mainPanel);
    }

    private JPanel createNavPanel() {
        JPanel navPanel = new JPanel();
        navPanel.setLayout(new BoxLayout(navPanel, BoxLayout.Y_AXIS));
        navPanel.setBackground(new Color(51, 51, 51));
        navPanel.setPreferredSize(new Dimension(200, 0));
        navPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));

        // 欢迎标签
        JLabel welcomeLabel = new JLabel("欢迎, " + username);
        welcomeLabel.setForeground(Color.WHITE);
        welcomeLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));
        welcomeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        welcomeLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        navPanel.add(welcomeLabel);

        // 导航按钮
        String[] navItems = {"评分标准", "自评打分", "成绩查询", "个人信息"};
        for (String item : navItems) {
            JButton navButton = createNavButton(item);
            navButton.addActionListener(e -> {
                switch (item) {
                    case "评分标准":
                        showScoreStandardPanel();
                        break;
                    case "自评打分":
                        showSelfScorePanel();
                        break;
                    case "成绩查询":
                        showScoreQueryPanel();
                        break;
                    case "个人信息":
                        showProfilePanel();
                        break;
                }
            });
            navPanel.add(navButton);
            navPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        }

        // 退出登录按钮
        navPanel.add(Box.createVerticalGlue());
        JButton logoutButton = createNavButton("退出登录");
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
        navPanel.add(logoutButton);

        return navPanel;
    }

    private JButton createNavButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        button.setForeground(Color.WHITE);
        button.setBackground(new Color(51, 51, 51));
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setMaximumSize(new Dimension(180, 40));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(70, 70, 70));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(51, 51, 51));
            }
        });

        return button;
    }

    private void showScoreStandardPanel() {
        tabbedPane.removeAll();
        tabbedPane.addTab("评分标准", createScoreStandardPanel());
        tabbedPane.setSelectedIndex(0);
    }

    private void showSelfScorePanel() {
        tabbedPane.removeAll();
        tabbedPane.addTab("自评打分", createSelfScorePanel());
        tabbedPane.setSelectedIndex(1);
    }

    private void showScoreQueryPanel() {
        tabbedPane.removeAll();
        tabbedPane.addTab("成绩查询", createScoreQueryPanel());
        tabbedPane.setSelectedIndex(2);
    }

    private void showProfilePanel() {
        tabbedPane.removeAll();
        tabbedPane.addTab("个人信息", createProfilePanel());
        tabbedPane.setSelectedIndex(3);
    }

    private JPanel createScoreStandardPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // 创建标题
        JLabel titleLabel = new JLabel("德育学分评分标准", SwingConstants.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 20));
        titleLabel.setForeground(new Color(51, 51, 51));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));

        // 创建内容面板（使用滚动面板）
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(Color.WHITE);

        // 添加评分项目
        addScoreCategory(contentPanel, "基础分", new String[][]{
            {"思想政治", "20.0", "思想政治表现评分"},
            {"学习态度", "20.0", "学习态度评分"}
        });

        addScoreCategory(contentPanel, "考察分", new String[][]{
            {"出勤情况", "10.0", "课程出勤情况"},
            {"课堂表现", "10.0", "课堂参与度和表现"}
        });

        addScoreCategory(contentPanel, "加分项", new String[][]{
            {"学科竞赛", "5.0", "参加各类学科竞赛获奖"},
            {"社会实践", "5.0", "参加社会实践活动"},
            {"志愿服务", "5.0", "参加志愿服务活动"}
        });

        addScoreCategory(contentPanel, "扣分项", new String[][]{
            {"违纪处分", "-10.0", "受到校纪校规处分"},
            {"考试作弊", "-20.0", "考试作弊行为"},
            {"旷课", "-5.0", "无故旷课"}
        });

        JScrollPane scrollPane = new JScrollPane(contentPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private void addScoreCategory(JPanel parent, String categoryName, String[][] items) {
        // 创建类别面板
        JPanel categoryPanel = new JPanel(new BorderLayout());
        categoryPanel.setBackground(Color.WHITE);
        categoryPanel.setBorder(BorderFactory.createCompoundBorder(
            new EmptyBorder(0, 0, 15, 0),
            BorderFactory.createCompoundBorder(
                new MatteBorder(1, 1, 1, 1, new Color(230, 230, 230)),
                new EmptyBorder(15, 15, 15, 15)
            )
        ));

        // 创建类别标题
        JLabel categoryLabel = new JLabel(categoryName);
        categoryLabel.setFont(new Font("微软雅黑", Font.BOLD, 16));
        categoryLabel.setForeground(new Color(51, 122, 183));
        categoryLabel.setBorder(new EmptyBorder(0, 0, 10, 0));

        // 创建项目面板
        JPanel itemsPanel = new JPanel();
        itemsPanel.setLayout(new BoxLayout(itemsPanel, BoxLayout.Y_AXIS));
        itemsPanel.setBackground(Color.WHITE);

        // 添加各个评分项目
        for (String[] item : items) {
            JPanel itemPanel = new JPanel(new BorderLayout());
            itemPanel.setBackground(Color.WHITE);
            itemPanel.setBorder(new EmptyBorder(5, 0, 5, 0));

            // 项目名称和分值
            JPanel headerPanel = new JPanel(new BorderLayout());
            headerPanel.setBackground(Color.WHITE);
            
            JLabel nameLabel = new JLabel(item[0]);
            nameLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));
            
            JLabel scoreLabel = new JLabel(item[1] + "分");
            scoreLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
            scoreLabel.setForeground(new Color(92, 184, 92));

            headerPanel.add(nameLabel, BorderLayout.WEST);
            headerPanel.add(scoreLabel, BorderLayout.EAST);

            // 说明文字
            JLabel descLabel = new JLabel(item[2]);
            descLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
            descLabel.setForeground(new Color(153, 153, 153));

            itemPanel.add(headerPanel, BorderLayout.NORTH);
            itemPanel.add(descLabel, BorderLayout.CENTER);

            itemsPanel.add(itemPanel);
        }

        categoryPanel.add(categoryLabel, BorderLayout.NORTH);
        categoryPanel.add(itemsPanel, BorderLayout.CENTER);

        parent.add(categoryPanel);
        parent.add(Box.createRigidArea(new Dimension(0, 10)));
    }

    private JPanel createSelfScorePanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // 创建标题
        JLabel titleLabel = new JLabel("德育学分自评", SwingConstants.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 20));
        titleLabel.setForeground(new Color(51, 51, 51));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));

        // 创建主内容面板
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(Color.WHITE);

        // 基础分和考察分面板
        JPanel basicScorePanel = createScoreInputPanel();
        contentPanel.add(basicScorePanel);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 15)));

        // 加分项面板
        JPanel bonusPanel = createBonusPanel();
        contentPanel.add(bonusPanel);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 15)));

        // 扣分项面板
        JPanel deductionPanel = createDeductionPanel();
        contentPanel.add(deductionPanel);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 15)));

        // 提交按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));

        // 创建更醒目的提交按钮
        JButton submitButton = new JButton("提交自评");
        submitButton.setFont(new Font("微软雅黑", Font.BOLD, 16));
        submitButton.setForeground(Color.WHITE);
        submitButton.setBackground(new Color(51, 51, 51));
        submitButton.setBorderPainted(false);
        submitButton.setFocusPainted(false);
        submitButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        submitButton.setPreferredSize(new Dimension(200, 50));
        
        // 添加鼠标悬停效果
        submitButton.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                submitButton.setBackground(new Color(70, 70, 70));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                submitButton.setBackground(new Color(51, 51, 51));
            }
        });

        // 添加提交按钮事件处理
        submitButton.addActionListener(e -> handleSubmission());

        buttonPanel.add(submitButton);

        // 添加到主面板
        JScrollPane scrollPane = new JScrollPane(contentPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createScoreInputPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);
        panel.setBorder(createPanelBorder("基础评分"));

        // 基础分输入
        JPanel baseScorePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        baseScorePanel.setBackground(Color.WHITE);
        baseScorePanel.add(new JLabel("基础分（思想政治+学习态度）:"));
        baseScoreField = createStyledTextField();
        baseScorePanel.add(baseScoreField);
        baseScorePanel.add(new JLabel("分"));

        // 考察分输入
        JPanel examScorePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        examScorePanel.setBackground(Color.WHITE);
        examScorePanel.add(new JLabel("考察分（出勤+课堂表现）:"));
        examScoreField = createStyledTextField();
        examScorePanel.add(examScoreField);
        examScorePanel.add(new JLabel("分"));

        panel.add(baseScorePanel);
        panel.add(examScorePanel);

        return panel;
    }

    private JPanel createBonusPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);
        panel.setBorder(createPanelBorder("加分项"));
        bonusSelections.clear();
        
        try (Connection conn = DButil.getConnection()) {
            // 先获取学生ID
            int studentId = getUserId(username);
            
            // 获取所有加分项
            PreparedStatement stmt = conn.prepareStatement(
                "SELECT bi.bonus_id, bi.item_name, bi.score_value, " +
                "COALESCE(sba.status, 'none') as application_status " +
                "FROM bonus_items bi " +
                "LEFT JOIN student_bonus_applications sba ON bi.bonus_id = sba.bonus_id " +
                "AND sba.student_id = ? " +
                "ORDER BY bi.category, bi.score_value DESC"
            );
            stmt.setInt(1, studentId);
            
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                int bonusId = rs.getInt("bonus_id");
                String itemName = rs.getString("item_name");
                double scoreValue = rs.getDouble("score_value");
                String status = rs.getString("application_status");
                
                JPanel itemPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
                itemPanel.setBackground(Color.WHITE);
                
                JCheckBox checkbox = createStyledCheckBox(itemName + " (+" + scoreValue + "分)");
                // 如果已经申请过，设置为选中状态
                checkbox.setSelected(!"none".equals(status));
                // 如果已经被审批，禁用复选框
                checkbox.setEnabled("none".equals(status) || "pending".equals(status));
                
                BonusSelection selection = new BonusSelection(bonusId, checkbox, null, scoreValue);
                bonusSelections.add(selection);
                
                itemPanel.add(checkbox);
                
                // 如果有状态，显示状态标签
                if (!"none".equals(status)) {
                    JLabel statusLabel = new JLabel("(" + 
                        ("approved".equals(status) ? "已通过" : 
                         "rejected".equals(status) ? "已拒绝" : "审核中") + ")");
                    statusLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
                    statusLabel.setForeground("approved".equals(status) ? new Color(0, 150, 0) : 
                                           "rejected".equals(status) ? Color.RED : Color.ORANGE);
                    itemPanel.add(statusLabel);
                }
                
                panel.add(itemPanel);
            }
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载加分项失败：" + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
        return panel;
    }

    private JPanel createDeductionPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);
        panel.setBorder(createPanelBorder("扣分项"));
        deductionSelections.clear();
        
        try (Connection conn = DButil.getConnection()) {
            // 先获取学生ID
            int studentId = getUserId(username);
            
            // 获取所有扣分项
            PreparedStatement stmt = conn.prepareStatement(
                "SELECT di.deduction_id, di.item_name, di.score_value, " +
                "COALESCE(sda.status, 'none') as application_status " +
                "FROM deduction_items di " +
                "LEFT JOIN student_deduction_applications sda ON di.deduction_id = sda.deduction_id " +
                "AND sda.student_id = ? " +
                "ORDER BY di.category, di.score_value DESC"
            );
            stmt.setInt(1, studentId);
            
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                int deductionId = rs.getInt("deduction_id");
                String itemName = rs.getString("item_name");
                double scoreValue = rs.getDouble("score_value");
                String status = rs.getString("application_status");
                
                JPanel itemPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
                itemPanel.setBackground(Color.WHITE);
                
                JCheckBox checkbox = createStyledCheckBox(itemName + " (-" + scoreValue + "分)");
                // 如果已经申请过，设置为选中状态
                checkbox.setSelected(!"none".equals(status));
                // 如果已经被审批，禁用复选框
                checkbox.setEnabled("none".equals(status) || "pending".equals(status));
                
                DeductionSelection selection = new DeductionSelection(deductionId, checkbox, null, scoreValue);
                deductionSelections.add(selection);
                
                itemPanel.add(checkbox);
                
                // 如果有状态，显示状态标签
                if (!"none".equals(status)) {
                    JLabel statusLabel = new JLabel("(" + 
                        ("approved".equals(status) ? "已通过" : 
                         "rejected".equals(status) ? "已拒绝" : "审核中") + ")");
                    statusLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
                    statusLabel.setForeground("approved".equals(status) ? new Color(0, 150, 0) : 
                                           "rejected".equals(status) ? Color.RED : Color.ORANGE);
                    itemPanel.add(statusLabel);
                }
                
                panel.add(itemPanel);
            }
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载扣分项失败：" + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
        return panel;
    }

    private Border createPanelBorder(String title) {
        return BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(230, 230, 230)),
                title,
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("微软雅黑", Font.BOLD, 14),
                new Color(51, 122, 183)
            ),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        );
    }

    private JTextField createStyledTextField() {
        JTextField textField = new JTextField(15);
        textField.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        textField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(204, 204, 204)),
            BorderFactory.createEmptyBorder(5, 8, 5, 8)
        ));
        return textField;
    }

    private JCheckBox createStyledCheckBox(String text) {
        JCheckBox checkBox = new JCheckBox(text);
        checkBox.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        checkBox.setBackground(Color.WHITE);
        return checkBox;
    }

    private JButton createStyledButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("微软雅黑", Font.BOLD, 14));
        button.setForeground(Color.WHITE);
        button.setBackground(color);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setPreferredSize(new Dimension(100, 35));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // 添加鼠标悬停效果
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

    private void handleSubmission() {
        try {
            int userId = getUserId(username);
            double baseScore = Double.parseDouble(baseScoreField.getText().trim());
            double examScore = Double.parseDouble(examScoreField.getText().trim());
            double bonusScore = 0;
            double deductionScore = 0;
            // 统计加分项
            for (BonusSelection sel : bonusSelections) {
                if (sel.checkbox.isSelected()) {
                    bonusScore += sel.score;
                }
            }
            // 统计扣分项
            for (DeductionSelection sel : deductionSelections) {
                if (sel.checkbox.isSelected()) {
                    deductionScore += sel.score;
                }
            }
            double totalScore = baseScore + examScore + bonusScore - deductionScore;
            // 1. 写入/更新score_records
            try (Connection conn = DButil.getConnection()) {
                // 检查是否已有本学年记录（假设学年为当前年）
                String academicYear = String.valueOf(Calendar.getInstance().get(Calendar.YEAR));
                PreparedStatement checkStmt = conn.prepareStatement("SELECT record_id FROM score_records WHERE student_id=? AND academic_year=?");
                checkStmt.setInt(1, userId);
                checkStmt.setString(2, academicYear);
                ResultSet rs = checkStmt.executeQuery();
                if (rs.next()) {
                    // 更新
                    int recordId = rs.getInt("record_id");
                    PreparedStatement updateStmt = conn.prepareStatement(
                        "UPDATE score_records SET base_score=?, exam_score=?, bonus_score=?, deduction_score=?, total_score=?, status='submitted', updated_at=NOW() WHERE record_id=?");
                    updateStmt.setDouble(1, baseScore);
                    updateStmt.setDouble(2, examScore);
                    updateStmt.setDouble(3, bonusScore);
                    updateStmt.setDouble(4, deductionScore);
                    updateStmt.setDouble(5, totalScore);
                    updateStmt.setInt(6, recordId);
                    updateStmt.executeUpdate();
                    updateStmt.close();
                } else {
                    // 插入
                    PreparedStatement insertStmt = conn.prepareStatement(
                        "INSERT INTO score_records (student_id, academic_year, base_score, exam_score, bonus_score, deduction_score, total_score, status) VALUES (?, ?, ?, ?, ?, ?, ?, 'submitted')");
                    insertStmt.setInt(1, userId);
                    insertStmt.setString(2, academicYear);
                    insertStmt.setDouble(3, baseScore);
                    insertStmt.setDouble(4, examScore);
                    insertStmt.setDouble(5, bonusScore);
                    insertStmt.setDouble(6, deductionScore);
                    insertStmt.setDouble(7, totalScore);
                    insertStmt.executeUpdate();
                    insertStmt.close();
                }
                checkStmt.close();
                // 2. 先删除旧的加分/扣分申请
                PreparedStatement delBonus = conn.prepareStatement("DELETE FROM student_bonus_applications WHERE student_id=?");
                delBonus.setInt(1, userId);
                delBonus.executeUpdate();
                delBonus.close();
                PreparedStatement delDeduct = conn.prepareStatement("DELETE FROM student_deduction_applications WHERE student_id=?");
                delDeduct.setInt(1, userId);
                delDeduct.executeUpdate();
                delDeduct.close();
                // 3. 插入新的加分/扣分申请
                for (BonusSelection sel : bonusSelections) {
                    if (sel.checkbox.isSelected()) {
                        PreparedStatement ins = conn.prepareStatement(
                            "INSERT INTO student_bonus_applications (student_id, bonus_id, proof_materials, status, score) VALUES (?, ?, ?, 'pending', ?)");
                        ins.setInt(1, userId);
                        ins.setInt(2, sel.bonusId);
                        ins.setString(3, sel.proofFile);
                        ins.setDouble(4, sel.score);
                        ins.executeUpdate();
                        ins.close();
                    }
                }
                for (DeductionSelection sel : deductionSelections) {
                    if (sel.checkbox.isSelected()) {
                        PreparedStatement ins = conn.prepareStatement(
                            "INSERT INTO student_deduction_applications (student_id, deduction_id, proof_materials, status, score) VALUES (?, ?, ?, 'pending', ?)");
                        ins.setInt(1, userId);
                        ins.setInt(2, sel.deductionId);
                        ins.setString(3, sel.proofFile);
                        ins.setDouble(4, sel.score);
                        ins.executeUpdate();
                        ins.close();
                    }
                }
            }
            JOptionPane.showMessageDialog(this, "自评提交成功！");
            refreshSelfScoreAndQueryTabs();
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "提交失败：" + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    // 新增：自评提交后刷新自评打分和成绩查询页面
    private void refreshSelfScoreAndQueryTabs() {
        int selfScoreIndex = tabbedPane.indexOfTab("自评打分");
        if (selfScoreIndex != -1) {
            tabbedPane.setComponentAt(selfScoreIndex, createSelfScorePanel());
        }
        int queryIndex = tabbedPane.indexOfTab("成绩查询");
        if (queryIndex != -1) {
            tabbedPane.setComponentAt(queryIndex, createScoreQueryPanel());
        }
    }

    private int getUserId(String username) throws SQLException {
        try (Connection conn = DButil.getConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT user_id FROM users WHERE username = ?")) {
            
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt("user_id");
            }
            throw new SQLException("User not found");
        }
    }

    private JPanel createScoreQueryPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        String[] columns = {"学年", "基础分", "考察分", "加分", "扣分", "总分", "状态"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int col) { return false; }
        };
        JTable table = new JTable(model);
        table.setRowHeight(28);
        table.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        table.getTableHeader().setFont(new Font("微软雅黑", Font.BOLD, 15));

        // 创建定时器，每5秒刷新一次数据
        javax.swing.Timer timer = new javax.swing.Timer(5000, e -> loadScoreData(model));

        // 加载初始数据
        loadScoreData(model);

        // 启动定时器
        timer.start();

        // 当面板被移除时停止定时器
        panel.addAncestorListener(new javax.swing.event.AncestorListener() {
            public void ancestorAdded(javax.swing.event.AncestorEvent event) {}
            public void ancestorRemoved(javax.swing.event.AncestorEvent event) {
                timer.stop();
            }
            public void ancestorMoved(javax.swing.event.AncestorEvent event) {}
        });

        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private void loadScoreData(DefaultTableModel model) {
        model.setRowCount(0); // 清空现有数据
        try {
            int userId = getUserId(username);
            try (Connection conn = DButil.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(
                     "SELECT sr.academic_year, sr.base_score, sr.exam_score, " +
                     "sr.bonus_score, sr.deduction_score, sr.total_score, sr.status, " +
                     "GROUP_CONCAT(DISTINCT ar.audit_type) as audit_types, " +
                     "GROUP_CONCAT(DISTINCT ar.status) as audit_statuses " +
                     "FROM score_records sr " +
                     "LEFT JOIN audit_records ar ON sr.record_id = ar.record_id " +
                     "WHERE sr.student_id = ? " +
                     "GROUP BY sr.record_id " +
                     "ORDER BY sr.academic_year DESC")) {
                
                stmt.setInt(1, userId);
                ResultSet rs = stmt.executeQuery();
                
                while (rs.next()) {
                    String status = rs.getString("status");
                    String auditTypes = rs.getString("audit_types");
                    String auditStatuses = rs.getString("audit_statuses");
                    
                    // 构建状态显示文本
                    String statusDisplay = status;
                    if ("submitted".equals(status) && auditTypes != null) {
                        statusDisplay = "审核中";
                        if (auditStatuses != null && auditStatuses.contains("rejected")) {
                            statusDisplay = "审核未通过";
                        }
                    } else if ("approved".equals(status)) {
                        statusDisplay = "最终认定";
                    } else if ("draft".equals(status)) {
                        statusDisplay = "草稿";
                    }
                    
                    Object[] row = {
                        rs.getString("academic_year"),
                        rs.getDouble("base_score"),
                        rs.getDouble("exam_score"),
                        rs.getDouble("bonus_score"),
                        rs.getDouble("deduction_score"),
                        rs.getDouble("total_score"),
                        statusDisplay
                    };
                    model.addRow(row);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载成绩记录失败：" + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JPanel createProfilePanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel("个人信息", SwingConstants.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 20));
        titleLabel.setForeground(new Color(51, 51, 51));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));

        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setBackground(Color.WHITE);
        infoPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        try (Connection conn = DButil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                "SELECT u.real_name, u.student_id, c.class_name, u.email, u.phone, " +
                "GROUP_CONCAT(r.role_name) as roles " +
                "FROM users u " +
                "LEFT JOIN classes c ON u.class_id = c.class_id " +
                "LEFT JOIN user_roles ur ON u.user_id = ur.user_id " +
                "LEFT JOIN roles r ON ur.role_id = r.role_id " +
                "WHERE u.username = ? " +
                "GROUP BY u.user_id")) {
            
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                addInfoItem(infoPanel, "姓名", rs.getString("real_name"));
                addInfoItem(infoPanel, "学号", rs.getString("student_id"));
                addInfoItem(infoPanel, "班级", rs.getString("class_name"));
                addInfoItem(infoPanel, "邮箱", rs.getString("email"));
                addInfoItem(infoPanel, "电话", rs.getString("phone"));
                String roles = rs.getString("roles");
                if (roles != null) {
                    addInfoItem(infoPanel, "角色", roles.replace(",", ", "));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载个人信息失败：" + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }

        // 修改密码区域
        JPanel pwdPanel = new JPanel();
        pwdPanel.setLayout(new BoxLayout(pwdPanel, BoxLayout.Y_AXIS));
        pwdPanel.setBackground(Color.WHITE);
        pwdPanel.setBorder(BorderFactory.createTitledBorder("修改密码"));
        JPasswordField newPwdField = new JPasswordField(15);
        JPasswordField confirmPwdField = new JPasswordField(15);
        pwdPanel.add(new JLabel("新密码:"));
        pwdPanel.add(newPwdField);
        pwdPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        pwdPanel.add(new JLabel("确认新密码:"));
        pwdPanel.add(confirmPwdField);
        pwdPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        JButton updatePwdBtn = new JButton("更新密码");
        updatePwdBtn.setFont(new Font("微软雅黑", Font.BOLD, 14));
        updatePwdBtn.setBackground(Color.WHITE);
        updatePwdBtn.setForeground(Color.BLACK);
        updatePwdBtn.setFocusPainted(false);
        updatePwdBtn.setBorder(BorderFactory.createLineBorder(Color.BLACK));
        updatePwdBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        updatePwdBtn.addActionListener(e -> {
            String newPwd = new String(newPwdField.getPassword());
            String confirmPwd = new String(confirmPwdField.getPassword());
            if (newPwd.isEmpty()) {
                JOptionPane.showMessageDialog(panel, "请输入新密码！", "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (!newPwd.equals(confirmPwd)) {
                JOptionPane.showMessageDialog(panel, "两次输入的密码不一致！", "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }
            try (Connection conn = DButil.getConnection();
                 PreparedStatement stmt = conn.prepareStatement("UPDATE users SET password=? WHERE username=?")) {
                stmt.setString(1, newPwd);
                stmt.setString(2, username);
                stmt.executeUpdate();
                JOptionPane.showMessageDialog(panel, "密码更新成功！");
                newPwdField.setText("");
                confirmPwdField.setText("");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(panel, "更新失败：" + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            }
        });
        pwdPanel.add(updatePwdBtn);
        infoPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        infoPanel.add(pwdPanel);

        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(infoPanel, BorderLayout.CENTER);
        return panel;
    }

    private void addInfoItem(JPanel panel, String label, String value) {
        JPanel itemPanel = new JPanel(new BorderLayout(10, 0));
        itemPanel.setBackground(Color.WHITE);
        itemPanel.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));

        JLabel labelComponent = new JLabel(label + ":");
        labelComponent.setFont(new Font("微软雅黑", Font.BOLD, 14));
        labelComponent.setForeground(new Color(51, 51, 51));

        JLabel valueComponent = new JLabel(value);
        valueComponent.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        valueComponent.setForeground(new Color(102, 102, 102));

        itemPanel.add(labelComponent, BorderLayout.WEST);
        itemPanel.add(valueComponent, BorderLayout.CENTER);
        panel.add(itemPanel);
        panel.add(Box.createRigidArea(new Dimension(0, 10)));
    }

    // 新增：加分项选择结构
    private static class BonusSelection {
        int bonusId;
        JCheckBox checkbox;
        String proofFile = "";
        double score;
        BonusSelection(int bonusId, JCheckBox checkbox, String proofFile, double score) {
            this.bonusId = bonusId;
            this.checkbox = checkbox;
            this.proofFile = proofFile;
            this.score = score;
        }
    }
    // 新增：扣分项选择结构
    private static class DeductionSelection {
        int deductionId;
        JCheckBox checkbox;
        String proofFile = "";
        double score;
        DeductionSelection(int deductionId, JCheckBox checkbox, String proofFile, double score) {
            this.deductionId = deductionId;
            this.checkbox = checkbox;
            this.proofFile = proofFile;
            this.score = score;
        }
    }
} 