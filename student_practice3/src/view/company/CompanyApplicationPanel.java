package view.company;

import entity.User;
import utils.DBUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Date;

public class CompanyApplicationPanel extends JPanel {
    private User currentUser;
    private JTable applicationTable;
    private DefaultTableModel tableModel;
    private JButton viewResumeButton;
    private JButton approveButton;
    private JButton rejectButton;

    public CompanyApplicationPanel(User currentUser) {
        this.currentUser = currentUser;
        initComponents();
        loadApplications();
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        // 创建标题
        JLabel titleLabel = new JLabel("申请管理", SwingConstants.CENTER);
        titleLabel.setFont(new Font("宋体", Font.BOLD, 20));
        add(titleLabel, BorderLayout.NORTH);

        // 创建表格
        String[] columnNames = {"申请ID", "职位名称", "学生姓名", "申请日期", "状态"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        applicationTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(applicationTable);
        add(scrollPane, BorderLayout.CENTER);

        // 创建按钮面板
        JPanel buttonPanel = new JPanel();
        viewResumeButton = new JButton("查看简历");
        approveButton = new JButton("通过");
        rejectButton = new JButton("拒绝");

        viewResumeButton.addActionListener(e -> {
            int selectedRow = applicationTable.getSelectedRow();
            if (selectedRow >= 0) {
                int applicationId = (int) applicationTable.getValueAt(selectedRow, 0);
                showResume(applicationId);
            } else {
                JOptionPane.showMessageDialog(this, "请先选择一个申请！");
            }
        });

        approveButton.addActionListener(e -> {
            int selectedRow = applicationTable.getSelectedRow();
            if (selectedRow >= 0) {
                int applicationId = (int) applicationTable.getValueAt(selectedRow, 0);
                updateApplicationStatus(applicationId, "approved");
            } else {
                JOptionPane.showMessageDialog(this, "请先选择一个申请！");
            }
        });

        rejectButton.addActionListener(e -> {
            int selectedRow = applicationTable.getSelectedRow();
            if (selectedRow >= 0) {
                int applicationId = (int) applicationTable.getValueAt(selectedRow, 0);
                updateApplicationStatus(applicationId, "rejected");
            } else {
                JOptionPane.showMessageDialog(this, "请先选择一个申请！");
            }
        });

        buttonPanel.add(viewResumeButton);
        buttonPanel.add(approveButton);
        buttonPanel.add(rejectButton);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void loadApplications() {
        tableModel.setRowCount(0);
        try {
            Connection conn = DBUtil.getConnection();
            String sql = "SELECT a.id, i.position, s.name as student_name, " +
                        "a.apply_date, a.status " +
                        "FROM applications a " +
                        "JOIN internships i ON a.internship_id = i.id " +
                        "JOIN students s ON a.student_id = s.id " +
                        "JOIN companies c ON i.company_id = c.id " +
                        "WHERE c.user_id = ? " +
                        "ORDER BY a.apply_date DESC";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, currentUser.getId());
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                String status = rs.getString("status");
                String displayStatus = translateStatus(status);
                
                Object[] row = {
                    rs.getInt("id"),
                    rs.getString("position"),
                    rs.getString("student_name"),
                    rs.getDate("apply_date"),
                    displayStatus
                };
                tableModel.addRow(row);
            }

            rs.close();
            pstmt.close();
            DBUtil.closeConnection(conn);
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载申请信息失败: " + e.getMessage());
        }
    }

    private String translateStatus(String status) {
        if (status == null) return "未知";
        
        switch (status.toLowerCase()) {
            case "pending":
                return "待处理";
            case "approved":
                return "已通过";
            case "rejected":
                return "已拒绝";
            case "待处理":
            case "已通过":
            case "已拒绝":
                return status;
            default:
                return status;
        }
    }

    private void showResume(int applicationId) {
        try {
            Connection conn = DBUtil.getConnection();
            String sql = "SELECT s.* FROM applications a " +
                        "JOIN students s ON a.student_id = s.id " +
                        "WHERE a.id = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, applicationId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "查看简历", true);
                dialog.setSize(600, 800);
                dialog.setLocationRelativeTo(this);
                dialog.setLayout(new BorderLayout());

                JPanel contentPanel = new JPanel(new GridBagLayout());
                GridBagConstraints gbc = new GridBagConstraints();
                gbc.insets = new Insets(5, 5, 5, 5);
                gbc.fill = GridBagConstraints.HORIZONTAL;
                gbc.gridwidth = 2;

                // 显示学生信息
                addResumeField(contentPanel, gbc, "姓名:", rs.getString("name"));
                addResumeField(contentPanel, gbc, "院系:", rs.getString("department"));
                addResumeField(contentPanel, gbc, "专业:", rs.getString("major"));
                addResumeField(contentPanel, gbc, "班级:", rs.getString("class_name"));
                addResumeField(contentPanel, gbc, "技能:", rs.getString("skills"));

                JScrollPane scrollPane = new JScrollPane(contentPanel);
                dialog.add(scrollPane, BorderLayout.CENTER);

                JButton closeButton = new JButton("关闭");
                closeButton.addActionListener(e -> dialog.dispose());
                JPanel buttonPanel = new JPanel();
                buttonPanel.add(closeButton);
                dialog.add(buttonPanel, BorderLayout.SOUTH);

                dialog.setVisible(true);
            } else {
                JOptionPane.showMessageDialog(this, "未找到该学生的信息！");
            }

            rs.close();
            pstmt.close();
            DBUtil.closeConnection(conn);
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "查看学生信息失败: " + e.getMessage());
        }
    }

    private void addResumeField(JPanel panel, GridBagConstraints gbc, String label, String value) {
        gbc.gridy++;
        gbc.gridx = 0;
        gbc.gridwidth = 1;
        panel.add(new JLabel(label), gbc);
        
        gbc.gridx = 1;
        JTextArea textArea = new JTextArea(value);
        textArea.setEditable(false);
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        textArea.setPreferredSize(new Dimension(400, 60));
        panel.add(textArea, gbc);
    }

    private void updateApplicationStatus(int applicationId, String status) {
        try {
            String dbStatus = status;
            if ("approved".equals(status)) {
                dbStatus = "已通过";
            } else if ("rejected".equals(status)) {
                dbStatus = "已拒绝";
            }
            
            Connection conn = DBUtil.getConnection();
            String sql = "UPDATE applications SET status = ?, updated_at = ? WHERE id = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, dbStatus);
            pstmt.setDate(2, new java.sql.Date(new Date().getTime()));
            pstmt.setInt(3, applicationId);
            pstmt.executeUpdate();

            pstmt.close();
            DBUtil.closeConnection(conn);

            loadApplications();
            JOptionPane.showMessageDialog(this, "申请状态更新成功！");
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "更新申请状态失败: " + e.getMessage());
        }
    }
} 