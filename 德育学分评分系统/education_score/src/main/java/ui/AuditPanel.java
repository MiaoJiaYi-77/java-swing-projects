package main.java.ui;

import main.java.utils.DatabaseUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.sql.*;
import java.io.File;
import java.util.Calendar;

public class AuditPanel extends JPanel {
    private static final Color PRIMARY_COLOR = new Color(51, 122, 183);
    private static final Color SUCCESS_COLOR = new Color(92, 184, 92);
    private static final Color BACKGROUND_COLOR = Color.WHITE;
    private static final Font MAIN_FONT = new Font("微软雅黑", Font.PLAIN, 14);
    private static final Font TITLE_FONT = new Font("微软雅黑", Font.BOLD, 20);
    
    private final String username;
    private JTable auditTable;

    public AuditPanel(String username) {
        this.username = username;
        setLayout(new BorderLayout(10, 10));
        setBackground(BACKGROUND_COLOR);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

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
        auditTable = new JTable(model);
        auditTable.setFont(MAIN_FONT);
        auditTable.setRowHeight(30);
        auditTable.setShowGrid(true);
        auditTable.setGridColor(new Color(230, 230, 230));
        
        // 设置表头样式
        JTableHeader header = auditTable.getTableHeader();
        header.setFont(new Font("微软雅黑", Font.BOLD, 14));
        header.setBackground(new Color(240, 240, 240));
        header.setForeground(new Color(51, 51, 51));
        
        // 设置单元格渲染器
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < auditTable.getColumnCount(); i++) {
            auditTable.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        // 加载数据
        loadAuditData(model);

        // 创建按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonPanel.setBackground(BACKGROUND_COLOR);
        
        // 创建审核按钮
        JButton auditButton = createStyledButton("审核", PRIMARY_COLOR);
        auditButton.addActionListener(e -> {
            int selectedRow = auditTable.getSelectedRow();
            if (selectedRow >= 0) {
                String studentId = (String) auditTable.getValueAt(selectedRow, 0);
                showAuditDialog(studentId);
                loadAuditData(model);
            } else {
                showWarningMessage("请选择要审核的学生！");
            }
        });

        buttonPanel.add(auditButton);

        // 添加到主面板
        add(titleLabel, BorderLayout.NORTH);
        add(new JScrollPane(auditTable), BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void loadAuditData(DefaultTableModel model) {
        model.setRowCount(0); // 清空现有数据
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                 "SELECT u.student_id, u.real_name, c.class_name, " +
                 "sr.base_score, sr.exam_score, sr.bonus_score, sr.total_score, sr.status " +
                 "FROM score_records sr " +
                 "JOIN users u ON sr.student_id = u.user_id " +
                 "JOIN classes c ON u.class_id = c.class_id")) {
            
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
        JDialog dialog = new JDialog((Frame)SwingUtilities.getWindowAncestor(this), "审核学生成绩", true);
        dialog.setSize(800, 600);
        dialog.setLocationRelativeTo(this);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // 基本信息面板
        JPanel infoPanel = new JPanel(new GridLayout(4, 2, 10, 10));
        infoPanel.setBorder(BorderFactory.createTitledBorder("基本信息"));

        // 加载学生成绩信息
        try (Connection conn = DatabaseUtil.getConnection()) {
             PreparedStatement stmt = conn.prepareStatement(
                "SELECT sr.*, u.real_name, u.student_id, c.class_name " +
                "FROM score_records sr " +
                "JOIN users u ON sr.student_id = u.user_id " +
                "JOIN classes c ON u.class_id = c.class_id " +
                "WHERE u.student_id = ?");
            stmt.setString(1, studentId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                infoPanel.add(new JLabel("姓名："));
                infoPanel.add(new JLabel(rs.getString("real_name")));
                infoPanel.add(new JLabel("学号："));
                infoPanel.add(new JLabel(rs.getString("student_id")));
                infoPanel.add(new JLabel("班级："));
                infoPanel.add(new JLabel(rs.getString("class_name")));
                infoPanel.add(new JLabel("总分："));
                infoPanel.add(new JLabel(String.format("%.1f", rs.getDouble("total_score"))));

                // 加分项和扣分项面板
                JPanel detailsPanel = new JPanel(new GridLayout(1, 2, 10, 0));

                // 加分项列表
                JPanel bonusPanel = new JPanel();
                bonusPanel.setLayout(new BoxLayout(bonusPanel, BoxLayout.Y_AXIS));
                bonusPanel.setBorder(BorderFactory.createTitledBorder("加分项"));
                
                PreparedStatement bonusStmt = conn.prepareStatement(
                    "SELECT bi.item_name, sba.score, sba.proof_description, sba.status, " +
                    "GROUP_CONCAT(CONCAT(fa.file_name, '|', fa.file_path)) as files " +
                    "FROM student_bonus_applications sba " +
                    "JOIN bonus_items bi ON sba.bonus_id = bi.bonus_id " +
                    "JOIN users u ON sba.student_id = u.user_id " +
                    "LEFT JOIN bonus_application_files baf ON sba.application_id = baf.application_id " +
                    "LEFT JOIN file_attachments fa ON baf.file_id = fa.file_id " +
                    "WHERE u.student_id = ? " +
                    "GROUP BY sba.application_id");
                bonusStmt.setString(1, studentId);
                ResultSet bonusRs = bonusStmt.executeQuery();
                
                boolean hasBonusItems = false;
                while (bonusRs.next()) {
                    hasBonusItems = true;
                    JPanel itemPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
                    itemPanel.setBackground(Color.WHITE);
                    String itemName = bonusRs.getString("item_name");
                    double score = bonusRs.getDouble("score");
                    String status = bonusRs.getString("status");
                    String proofDesc = bonusRs.getString("proof_description");
                    String files = bonusRs.getString("files");
                    
                    // 创建一个包含所有信息的标签
                    String statusText = getApplicationStatusText(status);
                    JLabel itemLabel = new JLabel(itemName + " (+" + score + "分) - " + statusText);
                    itemLabel.setFont(MAIN_FONT);
                    if ("approved".equals(status)) {
                        itemLabel.setForeground(SUCCESS_COLOR);
                    } else if ("rejected".equals(status)) {
                        itemLabel.setForeground(Color.RED);
                    }
                    itemPanel.add(itemLabel);
                    
                    // 添加附件按钮（如果有文件）
                    if (files != null && !files.trim().isEmpty()) {
                        JButton filesButton = createStyledButton("查看", PRIMARY_COLOR);
                        filesButton.setPreferredSize(new Dimension(80, 25));
                        filesButton.addActionListener(e -> {
                            showFilesDialog(files.split(","), "加分项附件");
                        });
                        itemPanel.add(filesButton);
                    }
                    
                    bonusPanel.add(itemPanel);
                }
                
                if (!hasBonusItems) {
                    JPanel noItemPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
                    noItemPanel.setBackground(Color.WHITE);
                    JLabel noItemLabel = new JLabel("暂无加分项");
                    noItemLabel.setForeground(Color.GRAY);
                    noItemPanel.add(noItemLabel);
                    bonusPanel.add(noItemPanel);
                }

                // 扣分项列表
                JPanel deductionPanel = new JPanel();
                deductionPanel.setLayout(new BoxLayout(deductionPanel, BoxLayout.Y_AXIS));
                deductionPanel.setBorder(BorderFactory.createTitledBorder("扣分项"));
                
                PreparedStatement deductStmt = conn.prepareStatement(
                    "SELECT di.item_name, sda.score, sda.proof_description, sda.status, " +
                    "GROUP_CONCAT(CONCAT(fa.file_name, '|', fa.file_path)) as files " +
                    "FROM student_deduction_applications sda " +
                    "JOIN deduction_items di ON sda.deduction_id = di.deduction_id " +
                    "JOIN users u ON sda.student_id = u.user_id " +
                    "LEFT JOIN deduction_application_files daf ON sda.application_id = daf.application_id " +
                    "LEFT JOIN file_attachments fa ON daf.file_id = fa.file_id " +
                    "WHERE u.student_id = ? " +
                    "GROUP BY sda.application_id");
                deductStmt.setString(1, studentId);
                ResultSet deductRs = deductStmt.executeQuery();
                
                boolean hasDeductItems = false;
                while (deductRs.next()) {
                    hasDeductItems = true;
                    JPanel itemPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
                    itemPanel.setBackground(Color.WHITE);
                    String itemName = deductRs.getString("item_name");
                    double score = deductRs.getDouble("score");
                    String status = deductRs.getString("status");
                    String proofDesc = deductRs.getString("proof_description");
                    String files = deductRs.getString("files");
                    
                    // 创建一个包含所有信息的标签
                    String statusText = getApplicationStatusText(status);
                    JLabel itemLabel = new JLabel(itemName + " (-" + score + "分) - " + statusText);
                    itemLabel.setFont(MAIN_FONT);
                    if ("approved".equals(status)) {
                        itemLabel.setForeground(SUCCESS_COLOR);
                    } else if ("rejected".equals(status)) {
                        itemLabel.setForeground(Color.RED);
                    }
                    itemPanel.add(itemLabel);
                    
                    // 添加附件按钮（如果有文件）
                    if (files != null && !files.trim().isEmpty()) {
                        JButton filesButton = createStyledButton("查看", PRIMARY_COLOR);
                        filesButton.setPreferredSize(new Dimension(80, 25));
                        filesButton.addActionListener(e -> {
                            showFilesDialog(files.split(","), "扣分项附件");
                        });
                        itemPanel.add(filesButton);
                    }
                    
                    deductionPanel.add(itemPanel);
                }
                
                if (!hasDeductItems) {
                    JPanel noItemPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
                    noItemPanel.setBackground(Color.WHITE);
                    JLabel noItemLabel = new JLabel("暂无扣分项");
                    noItemLabel.setForeground(Color.GRAY);
                    noItemPanel.add(noItemLabel);
                    deductionPanel.add(noItemPanel);
                }

                detailsPanel.add(bonusPanel);
                detailsPanel.add(deductionPanel);

                // 审核意见输入框
                JPanel commentPanel = new JPanel(new BorderLayout());
                commentPanel.setBorder(BorderFactory.createTitledBorder("审核意见"));
                JTextArea commentArea = new JTextArea(4, 40);
                commentArea.setLineWrap(true);
                commentArea.setWrapStyleWord(true);
                commentPanel.add(new JScrollPane(commentArea), BorderLayout.CENTER);

                // 按钮面板
                JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
                JButton approveButton = createStyledButton("通过", SUCCESS_COLOR);
                JButton rejectButton = createStyledButton("驳回", new Color(217, 83, 79));
                JButton cancelButton = createStyledButton("取消", new Color(108, 117, 125));

                approveButton.addActionListener(e -> {
                    handleAudit(studentId, true, commentArea.getText());
                    dialog.dispose();
                    loadAuditData((DefaultTableModel) auditTable.getModel());
                });

                rejectButton.addActionListener(e -> {
                    handleAudit(studentId, false, commentArea.getText());
                    dialog.dispose();
                    loadAuditData((DefaultTableModel) auditTable.getModel());
                });

                cancelButton.addActionListener(e -> dialog.dispose());

                buttonPanel.add(approveButton);
                buttonPanel.add(rejectButton);
                buttonPanel.add(cancelButton);

                // 组装主面板
                mainPanel.add(infoPanel, BorderLayout.NORTH);
                mainPanel.add(detailsPanel, BorderLayout.CENTER);
                JPanel bottomPanel = new JPanel(new BorderLayout());
                bottomPanel.add(commentPanel, BorderLayout.CENTER);
                bottomPanel.add(buttonPanel, BorderLayout.SOUTH);
                mainPanel.add(bottomPanel, BorderLayout.SOUTH);

                dialog.add(mainPanel);
                dialog.setVisible(true);
            } else {
                JOptionPane.showMessageDialog(this, "未找到该学生的成绩信息！", "错误", JOptionPane.ERROR_MESSAGE);
                dialog.dispose();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(dialog, "加载数据失败：" + e.getMessage());
            dialog.dispose();
        }
    }

    private void handleAudit(String studentId, boolean isApprove, String comment) {
        Connection conn = null;
        try {
            conn = DatabaseUtil.getConnection();
            conn.setAutoCommit(false);

            // 1. 获取学生的user_id
            PreparedStatement userStmt = conn.prepareStatement(
                "SELECT user_id FROM users WHERE student_id = ?");
            userStmt.setString(1, studentId);
            ResultSet userRs = userStmt.executeQuery();
            if (!userRs.next()) {
                throw new SQLException("找不到该学生");
            }
            int userId = userRs.getInt("user_id");

            // 2. 获取当前教师的user_id
            PreparedStatement teacherStmt = conn.prepareStatement(
                "SELECT user_id FROM users WHERE username = ?");
            teacherStmt.setString(1, username);
            ResultSet teacherRs = teacherStmt.executeQuery();
            if (!teacherRs.next()) {
                throw new SQLException("找不到教师信息");
            }
            int teacherId = teacherRs.getInt("user_id");

            // 3. 获取学生的成绩记录
            String academicYear = String.valueOf(Calendar.getInstance().get(Calendar.YEAR));
            PreparedStatement recordStmt = conn.prepareStatement(
                "SELECT record_id FROM score_records WHERE student_id = ? AND academic_year = ?");
            recordStmt.setInt(1, userId);
            recordStmt.setString(2, academicYear);
            ResultSet recordRs = recordStmt.executeQuery();
            if (!recordRs.next()) {
                throw new SQLException("找不到该学生的成绩记录");
            }
            int recordId = recordRs.getInt("record_id");

            // 4. 更新成绩记录状态
            PreparedStatement updateRecordStmt = conn.prepareStatement(
                "UPDATE score_records SET status = ? WHERE record_id = ?");
            updateRecordStmt.setString(1, isApprove ? "approved" : "rejected");
            updateRecordStmt.setInt(2, recordId);
            updateRecordStmt.executeUpdate();

            // 5. 更新加分项状态
            PreparedStatement updateBonusStmt = conn.prepareStatement(
                "UPDATE student_bonus_applications SET status = ? WHERE student_id = ?");
            updateBonusStmt.setString(1, isApprove ? "approved" : "rejected");
            updateBonusStmt.setInt(2, userId);
            updateBonusStmt.executeUpdate();

            // 6. 更新扣分项状态
            PreparedStatement updateDeductStmt = conn.prepareStatement(
                "UPDATE student_deduction_applications SET status = ? WHERE student_id = ?");
            updateDeductStmt.setString(1, isApprove ? "approved" : "rejected");
            updateDeductStmt.setInt(2, userId);
            updateDeductStmt.executeUpdate();

            // 7. 记录审核信息
            PreparedStatement auditStmt = conn.prepareStatement(
                "INSERT INTO audit_records (record_id, auditor_id, audit_type, status, comments) VALUES (?, ?, 'teacher', ?, ?)");
            auditStmt.setInt(1, recordId);
            auditStmt.setInt(2, teacherId);
            auditStmt.setString(3, isApprove ? "approved" : "rejected");
            auditStmt.setString(4, comment);
            auditStmt.executeUpdate();

            conn.commit();
            JOptionPane.showMessageDialog(this, "审核完成！");

        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "审核失败：" + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        } finally {
            if (conn != null) {
                try {
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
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

    private void showWarningMessage(String message) {
        JOptionPane.showMessageDialog(
            this,
            message,
            "警告",
            JOptionPane.WARNING_MESSAGE
        );
    }

    private String getStatusText(String status) {
        switch (status) {
            case "draft": return "草稿";
            case "submitted": return "已提交";
            case "approved": return "已通过";
            default: return status;
        }
    }

    private String getApplicationStatusText(String status) {
        switch (status) {
            case "pending": return "待审核";
            case "approved": return "已通过";
            case "rejected": return "已驳回";
            default: return status;
        }
    }

    private void showFilesDialog(String[] files, String title) {
        JDialog dialog = new JDialog((Frame)SwingUtilities.getWindowAncestor(this), title, true);
        dialog.setSize(500, 400);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        DefaultListModel<String> listModel = new DefaultListModel<>();
        for (String fileInfo : files) {
            if (fileInfo != null && !fileInfo.trim().isEmpty()) {
                String[] parts = fileInfo.split("\\|");
                if (parts.length == 2) {
                    listModel.addElement(parts[0]); // 只显示文件名
                }
            }
        }

        JList<String> fileList = new JList<>(listModel);
        fileList.setFont(MAIN_FONT);
        fileList.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 2) {
                    int index = fileList.getSelectedIndex();
                    if (index >= 0) {
                        String[] parts = files[index].split("\\|");
                        if (parts.length == 2) {
                            openFile(parts[1]); // 打开文件
                        }
                    }
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(fileList);
        panel.add(scrollPane, BorderLayout.CENTER);

        JLabel tipLabel = new JLabel("双击文件名打开文件");
        tipLabel.setFont(MAIN_FONT);
        tipLabel.setHorizontalAlignment(JLabel.CENTER);
        panel.add(tipLabel, BorderLayout.NORTH);

        JButton closeButton = createStyledButton("关闭", PRIMARY_COLOR);
        closeButton.addActionListener(e -> dialog.dispose());
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.add(closeButton);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        dialog.add(panel);
        dialog.setVisible(true);
    }

    private void openFile(String filePath) {
        try {
            File file = new File(filePath);
            if (file.exists()) {
                Desktop.getDesktop().open(file);
            } else {
                JOptionPane.showMessageDialog(this, 
                    "文件不存在：" + filePath, 
                    "错误", 
                    JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, 
                "无法打开文件：" + e.getMessage(), 
                "错误", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
} 