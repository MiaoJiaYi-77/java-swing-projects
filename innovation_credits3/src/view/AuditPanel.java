package view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.awt.Desktop;
import java.sql.Timestamp;
import java.util.Vector;
import utils.DatabaseConnection;

public class AuditPanel extends JPanel {
    private int teacherId;
    private JTable applicationsTable;
    private DefaultTableModel tableModel;
    private JComboBox<String> statusFilter;
    private JTextField searchField;
    private JButton downloadButton;
    private JButton approveButton;
    private JButton rejectButton;

    public AuditPanel(int teacherId) {
        this.teacherId = teacherId;
        
        setLayout(new BorderLayout(10, 10));
        setBackground(Color.WHITE);

        // 创建标题
        JLabel titleLabel = new JLabel("审核学分", SwingConstants.LEFT);
        titleLabel.setFont(new Font("微软雅黑", Font.PLAIN, 24));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        add(titleLabel, BorderLayout.NORTH);

        // 创建主面板
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(0, 20, 20, 20));

        // 创建过滤和搜索面板
        createFilterPanel(mainPanel);

        // 创建表格面板
        createTablePanel(mainPanel);

        // 创建操作按钮面板
        createButtonPanel(mainPanel);

        add(mainPanel, BorderLayout.CENTER);

        // 加载数据
        loadApplicationsData();
    }

    private void createFilterPanel(JPanel mainPanel) {
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 5));
        filterPanel.setBackground(Color.WHITE);

        // 状态过滤器
        JLabel statusLabel = new JLabel("审核状态:");
        statusFilter = new JComboBox<>(new String[]{"全部", "待审核", "已通过", "已驳回"});
        statusFilter.addActionListener(e -> loadApplicationsData());

        // 搜索框
        JLabel searchLabel = new JLabel("搜索学生:");
        searchField = new JTextField(15);
        JButton searchButton = new JButton("搜索");
        searchButton.setBackground(new Color(51, 122, 183));
        searchButton.setForeground(Color.BLACK);
        searchButton.setFocusPainted(false);
        searchButton.addActionListener(e -> loadApplicationsData());

        filterPanel.add(statusLabel);
        filterPanel.add(statusFilter);
        filterPanel.add(searchLabel);
        filterPanel.add(searchField);
        filterPanel.add(searchButton);

        mainPanel.add(filterPanel, BorderLayout.NORTH);
    }

    private void createTablePanel(JPanel mainPanel) {
        // 创建表格模型
        String[] columnNames = {"申请时间", "学生姓名", "学号", "认证类型", "认定项目", "申请学分", "申请内容", "审核状态"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        applicationsTable = new JTable(tableModel);
        applicationsTable.getTableHeader().setFont(new Font("微软雅黑", Font.BOLD, 12));
        applicationsTable.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        applicationsTable.setRowHeight(25);
        applicationsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        applicationsTable.getSelectionModel().addListSelectionListener(e -> {
            boolean hasSelection = applicationsTable.getSelectedRow() != -1;
            downloadButton.setEnabled(hasSelection);
            approveButton.setEnabled(hasSelection);
            rejectButton.setEnabled(hasSelection);
        });

        // 设置表格的滚动面板
        JScrollPane scrollPane = new JScrollPane(applicationsTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        mainPanel.add(scrollPane, BorderLayout.CENTER);
    }

    private void createButtonPanel(JPanel mainPanel) {
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 5));
        buttonPanel.setBackground(Color.WHITE);

        downloadButton = new JButton("查看材料");
        approveButton = new JButton("通过");
        rejectButton = new JButton("驳回");

        // 设置按钮样式
        for (JButton button : new JButton[]{downloadButton, approveButton, rejectButton}) {
            button.setBackground(new Color(51, 122, 183));
            button.setForeground(Color.BLACK);
            button.setFocusPainted(false);
            button.setEnabled(false);
        }

        // 添加按钮事件监听器
        downloadButton.addActionListener(e -> downloadMaterials());
        approveButton.addActionListener(e -> showAuditDialog(true));
        rejectButton.addActionListener(e -> showAuditDialog(false));

        buttonPanel.add(downloadButton);
        buttonPanel.add(approveButton);
        buttonPanel.add(rejectButton);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
    }

    private void loadApplicationsData() {
        tableModel.setRowCount(0);

        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT ca.*, cs.category, cs.item_name, u.name as student_name, u.student_id " +
                        "FROM credit_applications ca " +
                        "JOIN credit_standards cs ON ca.standard_id = cs.id " +
                        "JOIN users u ON ca.student_id = u.id " +
                        "WHERE ca.teacher_id = ? ";

            String statusFilterValue = (String) statusFilter.getSelectedItem();
            String searchText = searchField.getText().trim();

            if (!statusFilterValue.equals("全部")) {
                sql += "AND ca.status = ? ";
            }
            if (!searchText.isEmpty()) {
                sql += "AND (u.name LIKE ? OR u.student_id LIKE ?) ";
            }

            sql += "ORDER BY ca.applied_at DESC";

            PreparedStatement pstmt = conn.prepareStatement(sql);
            int paramIndex = 1;
            pstmt.setInt(paramIndex++, teacherId);

            if (!statusFilterValue.equals("全部")) {
                pstmt.setString(paramIndex++, statusFilterValue.equals("待审核") ? "pending" : 
                    statusFilterValue.equals("已通过") ? "approved" : "rejected");
            }
            if (!searchText.isEmpty()) {
                pstmt.setString(paramIndex++, "%" + searchText + "%");
                pstmt.setString(paramIndex++, "%" + searchText + "%");
            }

            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Object[] row = {
                    rs.getTimestamp("applied_at"),
                    rs.getString("student_name"),
                    rs.getString("student_id"),
                    rs.getString("category"),
                    rs.getString("item_name"),
                    rs.getDouble("applied_credits"),
                    rs.getString("content"),
                    getStatusDisplay(rs.getString("status"))
                };
                tableModel.addRow(row);
            }

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                "加载申请数据失败：" + e.getMessage(),
                "错误",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void downloadMaterials() {
        int selectedRow = applicationsTable.getSelectedRow();
        if (selectedRow == -1) return;

        String materialsPath = getMaterialsPath(selectedRow);
        if (materialsPath == null || materialsPath.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "该申请没有上传材料",
                "提示",
                JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        try {
            File file = new File(materialsPath);
            if (!file.exists()) {
                JOptionPane.showMessageDialog(this,
                    "材料文件不存在：" + materialsPath,
                    "错误",
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
            Desktop.getDesktop().open(file);
        } catch (IOException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this,
                "打开材料文件失败：" + ex.getMessage(),
                "错误",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showAuditDialog(boolean isApprove) {
        int selectedRow = applicationsTable.getSelectedRow();
        if (selectedRow == -1) return;

        String status = getStatusFromDisplay((String) tableModel.getValueAt(selectedRow, 7));
        if (!status.equals("pending")) {
            JOptionPane.showMessageDialog(this,
                "该申请已经被审核",
                "提示",
                JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        // 创建审核对话框
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "审核申请", true);
        dialog.setLayout(new BorderLayout(10, 10));
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 添加成绩等级选择（仅通过时显示）
        JPanel gradePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JLabel gradeLabel = new JLabel("成绩等级:");
        JComboBox<String> gradeCombo = new JComboBox<>(new String[]{"优秀", "良好", "合格", "不合格"});
        gradePanel.add(gradeLabel);
        gradePanel.add(gradeCombo);
        gradePanel.setVisible(isApprove);

        // 添加审核意见输入
        JLabel commentLabel = new JLabel("审核意见:");
        JTextArea commentArea = new JTextArea(5, 30);
        commentArea.setLineWrap(true);
        commentArea.setWrapStyleWord(true);
        JScrollPane commentScroll = new JScrollPane(commentArea);

        // 添加按钮
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton confirmButton = new JButton("确认");
        JButton cancelButton = new JButton("取消");

        confirmButton.setBackground(new Color(51, 122, 183));
        confirmButton.setForeground(Color.BLACK);
        confirmButton.setFocusPainted(false);
        cancelButton.setBackground(new Color(51, 122, 183));
        cancelButton.setForeground(Color.BLACK);
        cancelButton.setFocusPainted(false);

        confirmButton.addActionListener(e -> {
            String comment = commentArea.getText().trim();
            if (comment.isEmpty()) {
                JOptionPane.showMessageDialog(dialog,
                    "请输入审核意见",
                    "提示",
                    JOptionPane.WARNING_MESSAGE);
                return;
            }

            String grade = isApprove ? (String) gradeCombo.getSelectedItem() : null;
            updateApplicationStatus(selectedRow, isApprove ? "approved" : "rejected", grade, comment);
            dialog.dispose();
        });

        cancelButton.addActionListener(e -> dialog.dispose());

        buttonPanel.add(confirmButton);
        buttonPanel.add(cancelButton);

        panel.add(gradePanel, BorderLayout.NORTH);
        panel.add(commentLabel, BorderLayout.CENTER);
        panel.add(commentScroll, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        dialog.add(panel);
        dialog.setVisible(true);
    }

    private void updateApplicationStatus(int selectedRow, String status, String grade, String comment) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "UPDATE credit_applications SET status = ?, grade = ?, comment = ?, approved_at = ? " +
                        "WHERE id = (SELECT id FROM (SELECT id FROM credit_applications WHERE teacher_id = ? " +
                        "ORDER BY applied_at DESC LIMIT ?, 1) AS temp)";

            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, status);
            pstmt.setString(2, grade);
            pstmt.setString(3, comment);
            pstmt.setTimestamp(4, new Timestamp(System.currentTimeMillis()));
            pstmt.setInt(5, teacherId);
            pstmt.setInt(6, selectedRow);

            int result = pstmt.executeUpdate();
            if (result > 0) {
                JOptionPane.showMessageDialog(this,
                    "审核成功",
                    "提示",
                    JOptionPane.INFORMATION_MESSAGE);
                loadApplicationsData();
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                "更新申请状态失败：" + e.getMessage(),
                "错误",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private String getMaterialsPath(int row) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT materials_path FROM credit_applications WHERE teacher_id = ? ORDER BY applied_at DESC LIMIT ?, 1";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, teacherId);
            pstmt.setInt(2, row);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getString("materials_path");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    private String getStatusDisplay(String status) {
        switch (status) {
            case "pending": return "待审核";
            case "approved": return "已通过";
            case "rejected": return "已驳回";
            default: return status;
        }
    }

    private String getStatusFromDisplay(String display) {
        switch (display) {
            case "待审核": return "pending";
            case "已通过": return "approved";
            case "已驳回": return "rejected";
            default: return display;
        }
    }
} 