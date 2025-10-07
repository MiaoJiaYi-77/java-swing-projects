package view.application;

import entity.Student;
import entity.User;
import utils.DBUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;

/**
 * 实习申请管理面板
 */
public class ApplicationManagementPanel extends JPanel {
    private User currentUser;
    private Student student;
    
    private JTable applicationTable;
    private DefaultTableModel tableModel;
    private JButton applyButton;
    private JButton cancelButton;
    private JButton viewButton;
    
    public ApplicationManagementPanel(User currentUser) {
        this.currentUser = currentUser;
        initComponents();
        loadStudentData();
        loadApplications();
    }
    
    private void initComponents() {
        setLayout(new BorderLayout());
        
        // 创建标题
        JLabel titleLabel = new JLabel("实习申请管理", SwingConstants.CENTER);
        titleLabel.setFont(new Font("宋体", Font.BOLD, 20));
        add(titleLabel, BorderLayout.NORTH);
        
        // 创建表格
        String[] columnNames = {"ID", "职位名称", "企业名称", "招聘要求", "申请日期", "状态"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // 设置表格不可编辑
            }
        };
        applicationTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(applicationTable);
        add(scrollPane, BorderLayout.CENTER);
        
        // 创建按钮面板
        JPanel buttonPanel = new JPanel();
        applyButton = new JButton("申请职位");
        cancelButton = new JButton("取消申请");
        viewButton = new JButton("查看详情");
        
        applyButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showInternshipListDialog();
            }
        });
        
        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int selectedRow = applicationTable.getSelectedRow();
                if (selectedRow >= 0) {
                    int applicationId = (int) tableModel.getValueAt(selectedRow, 0);
                    String status = (String) tableModel.getValueAt(selectedRow, 5);
                    
                    if ("已通过".equals(status) || "已拒绝".equals(status)) {
                        JOptionPane.showMessageDialog(ApplicationManagementPanel.this, "已处理的申请不能取消！", "提示", JOptionPane.INFORMATION_MESSAGE);
                        return;
                    }
                    
                    cancelApplication(applicationId);
                } else {
                    JOptionPane.showMessageDialog(ApplicationManagementPanel.this, "请先选择一个申请！", "提示", JOptionPane.INFORMATION_MESSAGE);
                }
            }
        });
        
        viewButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int selectedRow = applicationTable.getSelectedRow();
                if (selectedRow >= 0) {
                    int applicationId = (int) tableModel.getValueAt(selectedRow, 0);
                    showApplicationDetailDialog(applicationId);
                } else {
                    JOptionPane.showMessageDialog(ApplicationManagementPanel.this, "请先选择一个申请！", "提示", JOptionPane.INFORMATION_MESSAGE);
                }
            }
        });
        
        buttonPanel.add(applyButton);
        buttonPanel.add(cancelButton);
        buttonPanel.add(viewButton);
        add(buttonPanel, BorderLayout.SOUTH);
    }
    
    private void loadStudentData() {
        try {
            Connection conn = DBUtil.getConnection();
            String sql = "SELECT * FROM students WHERE user_id = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, currentUser.getId());
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                student = new Student();
                student.setId(rs.getInt("id"));
                student.setUserId(rs.getInt("user_id"));
                student.setName(rs.getString("name"));
            } else {
                // 删除：如果学生信息不存在，禁用按钮和弹窗
                // applyButton.setEnabled(false);
                // cancelButton.setEnabled(false);
                // viewButton.setEnabled(false);
                // JOptionPane.showMessageDialog(this, "请先完善学生信息！", "提示", JOptionPane.INFORMATION_MESSAGE);
            }
            
            rs.close();
            pstmt.close();
            DBUtil.closeConnection(conn);
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载学生信息失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void loadApplications() {
        // 清空表格
        tableModel.setRowCount(0);
        
        if (student == null) {
            return;
        }
        
        try {
            Connection conn = DBUtil.getConnection();
            String sql = "SELECT a.id, i.position, c.name as company_name, i.requirements, a.apply_date, a.status " +
                         "FROM applications a " +
                         "JOIN internships i ON a.internship_id = i.id " +
                         "JOIN companies c ON i.company_id = c.id " +
                         "WHERE a.student_id = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, student.getId());
            ResultSet rs = pstmt.executeQuery();
            
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
            
            while (rs.next()) {
                Object[] row = new Object[6];
                row[0] = rs.getInt("id");
                row[1] = rs.getString("position");
                row[2] = rs.getString("company_name");
                row[3] = rs.getString("requirements");
                row[4] = dateFormat.format(rs.getDate("apply_date"));
                row[5] = rs.getString("status");
                
                tableModel.addRow(row);
            }
            
            rs.close();
            pstmt.close();
            DBUtil.closeConnection(conn);
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载申请信息失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void showInternshipListDialog() {
        JDialog dialog = new JDialog();
        dialog.setTitle("可申请的实习职位");
        dialog.setSize(800, 500);
        dialog.setLocationRelativeTo(this);
        dialog.setModal(true);
        dialog.setLayout(new BorderLayout());
        
        // 创建表格
        String[] columnNames = {"ID", "职位名称", "企业名称", "招聘要求", "招聘人数", "发布日期", "截止日期", "状态"};
        DefaultTableModel internshipModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable internshipTable = new JTable(internshipModel);
        JScrollPane scrollPane = new JScrollPane(internshipTable);
        dialog.add(scrollPane, BorderLayout.CENTER);
        
        try {
            Connection conn = DBUtil.getConnection();
            
            // 查询所有开放的职位，且当前学生未申请过的
            String sql = "SELECT i.id, i.position, c.name as company_name, i.requirements, i.quota, i.post_date, i.deadline, i.status " +
                         "FROM internships i " +
                         "JOIN companies c ON i.company_id = c.id " +
                         "WHERE i.status = '开放' " +
                         "AND i.id NOT IN (SELECT internship_id FROM applications WHERE student_id = ?)";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, student.getId());
            ResultSet rs = pstmt.executeQuery();
            
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
            
            while (rs.next()) {
                Object[] row = new Object[8];
                row[0] = rs.getInt("id");
                row[1] = rs.getString("position");
                row[2] = rs.getString("company_name");
                row[3] = rs.getString("requirements");
                row[4] = rs.getInt("quota");
                row[5] = dateFormat.format(rs.getDate("post_date"));
                
                java.sql.Date deadline = rs.getDate("deadline");
                row[6] = deadline != null ? dateFormat.format(deadline) : "无截止日期";
                
                row[7] = rs.getString("status");
                
                internshipModel.addRow(row);
            }
            
            rs.close();
            pstmt.close();
            DBUtil.closeConnection(conn);
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(dialog, "加载职位信息失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
        
        // 按钮面板
        JPanel buttonPanel = new JPanel();
        JButton applyButton = new JButton("申请");
        JButton cancelButton = new JButton("取消");
        
        applyButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int selectedRow = internshipTable.getSelectedRow();
                if (selectedRow >= 0) {
                    int internshipId = (int) internshipModel.getValueAt(selectedRow, 0);
                    applyInternship(internshipId);
                    dialog.dispose();
                } else {
                    JOptionPane.showMessageDialog(dialog, "请先选择一个职位！", "提示", JOptionPane.INFORMATION_MESSAGE);
                }
            }
        });
        
        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dialog.dispose();
            }
        });
        
        buttonPanel.add(applyButton);
        buttonPanel.add(cancelButton);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        
        dialog.setVisible(true);
    }
    
    private void applyInternship(int internshipId) {
        try {
            Connection conn = DBUtil.getConnection();
            
            // 检查是否已经申请过这个职位
            String checkSql = "SELECT COUNT(*) FROM applications WHERE student_id = ? AND internship_id = ?";
            PreparedStatement checkStmt = conn.prepareStatement(checkSql);
            checkStmt.setInt(1, student.getId());
            checkStmt.setInt(2, internshipId);
            ResultSet rs = checkStmt.executeQuery();
            rs.next();
            int count = rs.getInt(1);
            rs.close();
            checkStmt.close();
            
            if (count > 0) {
                JOptionPane.showMessageDialog(this, "您已经申请过这个职位！", "提示", JOptionPane.INFORMATION_MESSAGE);
                DBUtil.closeConnection(conn);
                return;
            }
            
            // 插入申请记录
            String insertSql = "INSERT INTO applications (student_id, internship_id, status, apply_date) VALUES (?, ?, ?, ?)";
            PreparedStatement insertStmt = conn.prepareStatement(insertSql);
            insertStmt.setInt(1, student.getId());
            insertStmt.setInt(2, internshipId);
            insertStmt.setString(3, "待处理");
            insertStmt.setDate(4, new java.sql.Date(System.currentTimeMillis()));
            insertStmt.executeUpdate();
            insertStmt.close();
            
            DBUtil.closeConnection(conn);
            loadApplications();
            JOptionPane.showMessageDialog(this, "申请成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "申请职位失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void cancelApplication(int applicationId) {
        int confirm = JOptionPane.showConfirmDialog(this, "确定要取消这个申请吗？", "确认取消", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                Connection conn = DBUtil.getConnection();
                String sql = "DELETE FROM applications WHERE id = ? AND student_id = ?";
                PreparedStatement pstmt = conn.prepareStatement(sql);
                pstmt.setInt(1, applicationId);
                pstmt.setInt(2, student.getId());
                pstmt.executeUpdate();
                pstmt.close();
                
                DBUtil.closeConnection(conn);
                loadApplications();
                JOptionPane.showMessageDialog(this, "申请取消成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "取消申请失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void showApplicationDetailDialog(int applicationId) {
        try {
            Connection conn = DBUtil.getConnection();
            String sql = "SELECT a.id, i.position, c.name as company_name, c.address, i.requirements, i.quota, " +
                         "a.apply_date, a.status, i.post_date, i.deadline " +
                         "FROM applications a " +
                         "JOIN internships i ON a.internship_id = i.id " +
                         "JOIN companies c ON i.company_id = c.id " +
                         "WHERE a.id = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, applicationId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                JDialog dialog = new JDialog();
                dialog.setTitle("申请详情");
                dialog.setSize(500, 400);
                dialog.setLocationRelativeTo(this);
                dialog.setModal(true);
                dialog.setLayout(new BorderLayout());
                
                JPanel detailPanel = new JPanel(new GridBagLayout());
                GridBagConstraints gbc = new GridBagConstraints();
                gbc.insets = new Insets(5, 5, 5, 5);
                gbc.anchor = GridBagConstraints.WEST;
                
                SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
                
                // 职位名称
                gbc.gridx = 0;
                gbc.gridy = 0;
                detailPanel.add(new JLabel("职位名称:"), gbc);
                
                gbc.gridx = 1;
                detailPanel.add(new JLabel(rs.getString("position")), gbc);
                
                // 企业名称
                gbc.gridx = 0;
                gbc.gridy = 1;
                detailPanel.add(new JLabel("企业名称:"), gbc);
                
                gbc.gridx = 1;
                detailPanel.add(new JLabel(rs.getString("company_name")), gbc);
                
                // 企业地址
                gbc.gridx = 0;
                gbc.gridy = 2;
                detailPanel.add(new JLabel("企业地址:"), gbc);
                
                gbc.gridx = 1;
                detailPanel.add(new JLabel(rs.getString("address")), gbc);
                
                // 招聘要求
                gbc.gridx = 0;
                gbc.gridy = 3;
                detailPanel.add(new JLabel("招聘要求:"), gbc);
                
                gbc.gridx = 1;
                JTextArea requirementsArea = new JTextArea(5, 20);
                requirementsArea.setText(rs.getString("requirements"));
                requirementsArea.setEditable(false);
                JScrollPane scrollPane = new JScrollPane(requirementsArea);
                detailPanel.add(scrollPane, gbc);
                
                // 招聘人数
                gbc.gridx = 0;
                gbc.gridy = 4;
                detailPanel.add(new JLabel("招聘人数:"), gbc);
                
                gbc.gridx = 1;
                detailPanel.add(new JLabel(String.valueOf(rs.getInt("quota"))), gbc);
                
                // 发布日期
                gbc.gridx = 0;
                gbc.gridy = 5;
                detailPanel.add(new JLabel("发布日期:"), gbc);
                
                gbc.gridx = 1;
                detailPanel.add(new JLabel(dateFormat.format(rs.getDate("post_date"))), gbc);
                
                // 截止日期
                gbc.gridx = 0;
                gbc.gridy = 6;
                detailPanel.add(new JLabel("截止日期:"), gbc);
                
                gbc.gridx = 1;
                java.sql.Date deadline = rs.getDate("deadline");
                detailPanel.add(new JLabel(deadline != null ? dateFormat.format(deadline) : "无截止日期"), gbc);
                
                // 申请日期
                gbc.gridx = 0;
                gbc.gridy = 7;
                detailPanel.add(new JLabel("申请日期:"), gbc);
                
                gbc.gridx = 1;
                detailPanel.add(new JLabel(dateFormat.format(rs.getDate("apply_date"))), gbc);
                
                // 申请状态
                gbc.gridx = 0;
                gbc.gridy = 8;
                detailPanel.add(new JLabel("申请状态:"), gbc);
                
                gbc.gridx = 1;
                detailPanel.add(new JLabel(rs.getString("status")), gbc);
                
                dialog.add(detailPanel, BorderLayout.CENTER);
                
                // 按钮面板
                JPanel buttonPanel = new JPanel();
                JButton closeButton = new JButton("关闭");
                closeButton.addActionListener(new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        dialog.dispose();
                    }
                });
                buttonPanel.add(closeButton);
                dialog.add(buttonPanel, BorderLayout.SOUTH);
                
                dialog.setVisible(true);
            } else {
                JOptionPane.showMessageDialog(this, "找不到该申请信息！", "错误", JOptionPane.ERROR_MESSAGE);
            }
            
            rs.close();
            pstmt.close();
            DBUtil.closeConnection(conn);
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载申请详情失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
} 