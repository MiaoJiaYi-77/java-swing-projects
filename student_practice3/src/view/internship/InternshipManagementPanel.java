package view.internship;

import entity.Company;
import entity.Internship;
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
import java.util.Date;

/**
 * 实习职位管理面板
 */
public class InternshipManagementPanel extends JPanel {
    private User currentUser;
    private Company company;
    
    private JTable internshipTable;
    private DefaultTableModel tableModel;
    private JButton addButton;
    private JButton editButton;
    private JButton deleteButton;
    
    public InternshipManagementPanel(User currentUser) {
        this.currentUser = currentUser;
        initComponents();
        loadCompanyData();
        loadInternships();
    }
    
    private void initComponents() {
        setLayout(new BorderLayout());
        
        // 创建标题
        JLabel titleLabel = new JLabel("实习职位管理", SwingConstants.CENTER);
        titleLabel.setFont(new Font("宋体", Font.BOLD, 20));
        add(titleLabel, BorderLayout.NORTH);
        
        // 创建表格
        String[] columnNames = {"ID", "职位名称", "招聘要求", "招聘人数", "发布日期", "截止日期", "状态"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // 设置表格不可编辑
            }
        };
        internshipTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(internshipTable);
        add(scrollPane, BorderLayout.CENTER);
        
        // 创建按钮面板
        JPanel buttonPanel = new JPanel();
        addButton = new JButton("添加职位");
        editButton = new JButton("编辑职位");
        deleteButton = new JButton("删除职位");
        
        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showAddInternshipDialog();
            }
        });
        
        editButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int selectedRow = internshipTable.getSelectedRow();
                if (selectedRow >= 0) {
                    int internshipId = (int) tableModel.getValueAt(selectedRow, 0);
                    showEditInternshipDialog(internshipId);
                } else {
                    JOptionPane.showMessageDialog(InternshipManagementPanel.this, "请先选择一个职位！", "提示", JOptionPane.INFORMATION_MESSAGE);
                }
            }
        });
        
        deleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int selectedRow = internshipTable.getSelectedRow();
                if (selectedRow >= 0) {
                    int internshipId = (int) tableModel.getValueAt(selectedRow, 0);
                    deleteInternship(internshipId);
                } else {
                    JOptionPane.showMessageDialog(InternshipManagementPanel.this, "请先选择一个职位！", "提示", JOptionPane.INFORMATION_MESSAGE);
                }
            }
        });
        
        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        add(buttonPanel, BorderLayout.SOUTH);
    }
    
    private void loadCompanyData() {
        try {
            Connection conn = DBUtil.getConnection();
            String sql = "SELECT * FROM companies WHERE user_id = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, currentUser.getId());
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                company = new Company();
                company.setId(rs.getInt("id"));
                company.setUserId(rs.getInt("user_id"));
                company.setName(rs.getString("name"));
                company.setAddress(rs.getString("address"));
                company.setDescription(rs.getString("description"));
            } else {
                // 如果企业信息不存在，禁用按钮
                addButton.setEnabled(false);
                editButton.setEnabled(false);
                deleteButton.setEnabled(false);
                JOptionPane.showMessageDialog(this, "请先完善企业信息！", "提示", JOptionPane.INFORMATION_MESSAGE);
            }
            
            rs.close();
            pstmt.close();
            DBUtil.closeConnection(conn);
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载企业信息失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void loadInternships() {
        // 清空表格
        tableModel.setRowCount(0);
        
        if (company == null) {
            return;
        }
        
        try {
            Connection conn = DBUtil.getConnection();
            String sql = "SELECT * FROM internships WHERE company_id = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, company.getId());
            ResultSet rs = pstmt.executeQuery();
            
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
            
            while (rs.next()) {
                Object[] row = new Object[7];
                row[0] = rs.getInt("id");
                row[1] = rs.getString("position");
                row[2] = rs.getString("requirements");
                row[3] = rs.getInt("quota");
                row[4] = dateFormat.format(rs.getDate("post_date"));
                
                Date deadline = rs.getDate("deadline");
                row[5] = deadline != null ? dateFormat.format(deadline) : "无截止日期";
                
                row[6] = rs.getString("status");
                
                tableModel.addRow(row);
            }
            
            rs.close();
            pstmt.close();
            DBUtil.closeConnection(conn);
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载职位信息失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void showAddInternshipDialog() {
        JDialog dialog = new JDialog();
        dialog.setTitle("添加实习职位");
        dialog.setSize(400, 400);
        dialog.setLocationRelativeTo(this);
        dialog.setModal(true);
        dialog.setLayout(new BorderLayout());
        
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        
        // 职位名称
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(new JLabel("职位名称:"), gbc);
        
        gbc.gridx = 1;
        JTextField positionField = new JTextField(20);
        formPanel.add(positionField, gbc);
        
        // 招聘要求
        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(new JLabel("招聘要求:"), gbc);
        
        gbc.gridx = 1;
        JTextArea requirementsArea = new JTextArea(5, 20);
        JScrollPane scrollPane = new JScrollPane(requirementsArea);
        formPanel.add(scrollPane, gbc);
        
        // 招聘人数
        gbc.gridx = 0;
        gbc.gridy = 2;
        formPanel.add(new JLabel("招聘人数:"), gbc);
        
        gbc.gridx = 1;
        JTextField quotaField = new JTextField(20);
        formPanel.add(quotaField, gbc);
        
        // 截止日期
        gbc.gridx = 0;
        gbc.gridy = 3;
        formPanel.add(new JLabel("截止日期:"), gbc);
        
        gbc.gridx = 1;
        JTextField deadlineField = new JTextField(20);
        formPanel.add(deadlineField, gbc);
        formPanel.add(new JLabel("格式: yyyy-MM-dd"), gbc);
        
        // 状态
        gbc.gridx = 0;
        gbc.gridy = 4;
        formPanel.add(new JLabel("状态:"), gbc);
        
        gbc.gridx = 1;
        String[] statuses = {"开放", "关闭"};
        JComboBox<String> statusComboBox = new JComboBox<>(statuses);
        formPanel.add(statusComboBox, gbc);
        
        dialog.add(formPanel, BorderLayout.CENTER);
        
        // 按钮面板
        JPanel buttonPanel = new JPanel();
        JButton saveButton = new JButton("保存");
        JButton cancelButton = new JButton("取消");
        
        saveButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    String position = positionField.getText();
                    String requirements = requirementsArea.getText();
                    int quota = Integer.parseInt(quotaField.getText());
                    String deadlineStr = deadlineField.getText();
                    String status = (String) statusComboBox.getSelectedItem();
                    
                    if (position.isEmpty()) {
                        JOptionPane.showMessageDialog(dialog, "职位名称不能为空！", "错误", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    
                    Connection conn = DBUtil.getConnection();
                    String sql = "INSERT INTO internships (company_id, position, requirements, quota, post_date, deadline, status) VALUES (?, ?, ?, ?, ?, ?, ?)";
                    PreparedStatement pstmt = conn.prepareStatement(sql);
                    pstmt.setInt(1, company.getId());
                    pstmt.setString(2, position);
                    pstmt.setString(3, requirements);
                    pstmt.setInt(4, quota);
                    pstmt.setDate(5, new java.sql.Date(System.currentTimeMillis()));
                    
                    if (!deadlineStr.isEmpty()) {
                        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
                        Date deadline = dateFormat.parse(deadlineStr);
                        pstmt.setDate(6, new java.sql.Date(deadline.getTime()));
                    } else {
                        pstmt.setNull(6, java.sql.Types.DATE);
                    }
                    
                    pstmt.setString(7, status);
                    pstmt.executeUpdate();
                    pstmt.close();
                    DBUtil.closeConnection(conn);
                    
                    dialog.dispose();
                    loadInternships();
                    JOptionPane.showMessageDialog(InternshipManagementPanel.this, "职位添加成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(dialog, "招聘人数必须是数字！", "错误", JOptionPane.ERROR_MESSAGE);
                } catch (Exception ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(dialog, "添加职位失败: " + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        
        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dialog.dispose();
            }
        });
        
        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        
        dialog.setVisible(true);
    }
    
    private void showEditInternshipDialog(int internshipId) {
        try {
            Connection conn = DBUtil.getConnection();
            String sql = "SELECT * FROM internships WHERE id = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, internshipId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                Internship internship = new Internship();
                internship.setId(rs.getInt("id"));
                internship.setCompanyId(rs.getInt("company_id"));
                internship.setPosition(rs.getString("position"));
                internship.setRequirements(rs.getString("requirements"));
                internship.setQuota(rs.getInt("quota"));
                internship.setPostDate(rs.getDate("post_date"));
                internship.setDeadline(rs.getDate("deadline"));
                internship.setStatus(rs.getString("status"));
                
                rs.close();
                pstmt.close();
                DBUtil.closeConnection(conn);
                
                // 创建编辑对话框
                JDialog dialog = new JDialog();
                dialog.setTitle("编辑实习职位");
                dialog.setSize(400, 400);
                dialog.setLocationRelativeTo(this);
                dialog.setModal(true);
                dialog.setLayout(new BorderLayout());
                
                JPanel formPanel = new JPanel(new GridBagLayout());
                GridBagConstraints gbc = new GridBagConstraints();
                gbc.insets = new Insets(5, 5, 5, 5);
                gbc.anchor = GridBagConstraints.WEST;
                
                // 职位名称
                gbc.gridx = 0;
                gbc.gridy = 0;
                formPanel.add(new JLabel("职位名称:"), gbc);
                
                gbc.gridx = 1;
                JTextField positionField = new JTextField(20);
                positionField.setText(internship.getPosition());
                formPanel.add(positionField, gbc);
                
                // 招聘要求
                gbc.gridx = 0;
                gbc.gridy = 1;
                formPanel.add(new JLabel("招聘要求:"), gbc);
                
                gbc.gridx = 1;
                JTextArea requirementsArea = new JTextArea(5, 20);
                requirementsArea.setText(internship.getRequirements());
                JScrollPane scrollPane = new JScrollPane(requirementsArea);
                formPanel.add(scrollPane, gbc);
                
                // 招聘人数
                gbc.gridx = 0;
                gbc.gridy = 2;
                formPanel.add(new JLabel("招聘人数:"), gbc);
                
                gbc.gridx = 1;
                JTextField quotaField = new JTextField(20);
                quotaField.setText(String.valueOf(internship.getQuota()));
                formPanel.add(quotaField, gbc);
                
                // 截止日期
                gbc.gridx = 0;
                gbc.gridy = 3;
                formPanel.add(new JLabel("截止日期:"), gbc);
                
                gbc.gridx = 1;
                JTextField deadlineField = new JTextField(20);
                SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
                if (internship.getDeadline() != null) {
                    deadlineField.setText(dateFormat.format(internship.getDeadline()));
                }
                formPanel.add(deadlineField, gbc);
                formPanel.add(new JLabel("格式: yyyy-MM-dd"), gbc);
                
                // 状态
                gbc.gridx = 0;
                gbc.gridy = 4;
                formPanel.add(new JLabel("状态:"), gbc);
                
                gbc.gridx = 1;
                String[] statuses = {"开放", "关闭"};
                JComboBox<String> statusComboBox = new JComboBox<>(statuses);
                statusComboBox.setSelectedItem(internship.getStatus());
                formPanel.add(statusComboBox, gbc);
                
                dialog.add(formPanel, BorderLayout.CENTER);
                
                // 按钮面板
                JPanel buttonPanel = new JPanel();
                JButton saveButton = new JButton("保存");
                JButton cancelButton = new JButton("取消");
                
                saveButton.addActionListener(new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        try {
                            String position = positionField.getText();
                            String requirements = requirementsArea.getText();
                            int quota = Integer.parseInt(quotaField.getText());
                            String deadlineStr = deadlineField.getText();
                            String status = (String) statusComboBox.getSelectedItem();
                            
                            if (position.isEmpty()) {
                                JOptionPane.showMessageDialog(dialog, "职位名称不能为空！", "错误", JOptionPane.ERROR_MESSAGE);
                                return;
                            }
                            
                            Connection conn = DBUtil.getConnection();
                            String sql = "UPDATE internships SET position = ?, requirements = ?, quota = ?, deadline = ?, status = ? WHERE id = ?";
                            PreparedStatement pstmt = conn.prepareStatement(sql);
                            pstmt.setString(1, position);
                            pstmt.setString(2, requirements);
                            pstmt.setInt(3, quota);
                            
                            if (!deadlineStr.isEmpty()) {
                                SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
                                Date deadline = dateFormat.parse(deadlineStr);
                                pstmt.setDate(4, new java.sql.Date(deadline.getTime()));
                            } else {
                                pstmt.setNull(4, java.sql.Types.DATE);
                            }
                            
                            pstmt.setString(5, status);
                            pstmt.setInt(6, internshipId);
                            pstmt.executeUpdate();
                            pstmt.close();
                            DBUtil.closeConnection(conn);
                            
                            dialog.dispose();
                            loadInternships();
                            JOptionPane.showMessageDialog(InternshipManagementPanel.this, "职位更新成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
                        } catch (NumberFormatException ex) {
                            JOptionPane.showMessageDialog(dialog, "招聘人数必须是数字！", "错误", JOptionPane.ERROR_MESSAGE);
                        } catch (Exception ex) {
                            ex.printStackTrace();
                            JOptionPane.showMessageDialog(dialog, "更新职位失败: " + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
                        }
                    }
                });
                
                cancelButton.addActionListener(new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        dialog.dispose();
                    }
                });
                
                buttonPanel.add(saveButton);
                buttonPanel.add(cancelButton);
                dialog.add(buttonPanel, BorderLayout.SOUTH);
                
                dialog.setVisible(true);
            } else {
                JOptionPane.showMessageDialog(this, "找不到该职位信息！", "错误", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载职位信息失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void deleteInternship(int internshipId) {
        int confirm = JOptionPane.showConfirmDialog(this, "确定要删除这个职位吗？", "确认删除", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                Connection conn = DBUtil.getConnection();
                
                // 先检查是否有学生申请了该职位
                String checkSql = "SELECT COUNT(*) FROM applications WHERE internship_id = ?";
                PreparedStatement checkStmt = conn.prepareStatement(checkSql);
                checkStmt.setInt(1, internshipId);
                ResultSet rs = checkStmt.executeQuery();
                rs.next();
                int count = rs.getInt(1);
                rs.close();
                checkStmt.close();
                
                if (count > 0) {
                    JOptionPane.showMessageDialog(this, "该职位已有学生申请，不能删除！", "错误", JOptionPane.ERROR_MESSAGE);
                    DBUtil.closeConnection(conn);
                    return;
                }
                
                // 删除职位
                String deleteSql = "DELETE FROM internships WHERE id = ?";
                PreparedStatement deleteStmt = conn.prepareStatement(deleteSql);
                deleteStmt.setInt(1, internshipId);
                deleteStmt.executeUpdate();
                deleteStmt.close();
                
                DBUtil.closeConnection(conn);
                loadInternships();
                JOptionPane.showMessageDialog(this, "职位删除成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "删除职位失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
} 