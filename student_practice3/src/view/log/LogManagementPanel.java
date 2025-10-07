package view.log;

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
import java.util.Date;

/**
 * 日志管理面板
 */
public class LogManagementPanel extends JPanel {
    private User currentUser;
    private Student student;
    
    private JTable logTable;
    private DefaultTableModel tableModel;
    private JButton addButton;
    private JButton editButton;
    private JButton deleteButton;
    
    public LogManagementPanel(User currentUser) {
        this.currentUser = currentUser;
        initComponents();
        loadStudentData();
        loadLogs();
    }
    
    private void initComponents() {
        setLayout(new BorderLayout());
        
        // 创建标题
        JLabel titleLabel = new JLabel("实习日志管理", SwingConstants.CENTER);
        titleLabel.setFont(new Font("宋体", Font.BOLD, 20));
        add(titleLabel, BorderLayout.NORTH);
        
        // 创建表格
        String[] columnNames = {"ID", "日志日期", "日志内容"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // 设置表格不可编辑
            }
        };
        logTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(logTable);
        add(scrollPane, BorderLayout.CENTER);
        
        // 创建按钮面板
        JPanel buttonPanel = new JPanel();
        addButton = new JButton("添加日志");
        editButton = new JButton("编辑日志");
        deleteButton = new JButton("删除日志");
        
        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showAddLogDialog();
            }
        });
        
        editButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int selectedRow = logTable.getSelectedRow();
                if (selectedRow >= 0) {
                    int logId = (int) tableModel.getValueAt(selectedRow, 0);
                    showEditLogDialog(logId);
                } else {
                    JOptionPane.showMessageDialog(LogManagementPanel.this, "请先选择一条日志！", "提示", JOptionPane.INFORMATION_MESSAGE);
                }
            }
        });
        
        deleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int selectedRow = logTable.getSelectedRow();
                if (selectedRow >= 0) {
                    int logId = (int) tableModel.getValueAt(selectedRow, 0);
                    deleteLog(logId);
                } else {
                    JOptionPane.showMessageDialog(LogManagementPanel.this, "请先选择一条日志！", "提示", JOptionPane.INFORMATION_MESSAGE);
                }
            }
        });
        
        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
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
                // addButton.setEnabled(false);
                // editButton.setEnabled(false);
                // deleteButton.setEnabled(false);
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
    
    private void loadLogs() {
        // 清空表格
        tableModel.setRowCount(0);
        
        if (student == null) {
            return;
        }
        
        try {
            Connection conn = DBUtil.getConnection();
            String sql = "SELECT * FROM logs WHERE student_id = ? ORDER BY log_date DESC";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, student.getId());
            ResultSet rs = pstmt.executeQuery();
            
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
            
            while (rs.next()) {
                Object[] row = new Object[3];
                row[0] = rs.getInt("id");
                row[1] = dateFormat.format(rs.getDate("log_date"));
                
                // 截取内容，避免表格显示过长
                String content = rs.getString("content");
                if (content.length() > 50) {
                    content = content.substring(0, 50) + "...";
                }
                row[2] = content;
                
                tableModel.addRow(row);
            }
            
            rs.close();
            pstmt.close();
            DBUtil.closeConnection(conn);
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载日志信息失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void showAddLogDialog() {
        JDialog dialog = new JDialog();
        dialog.setTitle("添加实习日志");
        dialog.setSize(500, 400);
        dialog.setLocationRelativeTo(this);
        dialog.setModal(true);
        dialog.setLayout(new BorderLayout());
        
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        
        // 日志日期
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(new JLabel("日志日期:"), gbc);
        
        gbc.gridx = 1;
        JTextField dateField = new JTextField(20);
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        dateField.setText(dateFormat.format(new Date())); // 默认为当前日期
        formPanel.add(dateField, gbc);
        formPanel.add(new JLabel("格式: yyyy-MM-dd"), gbc);
        
        // 日志内容
        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(new JLabel("日志内容:"), gbc);
        
        gbc.gridx = 1;
        JTextArea contentArea = new JTextArea(10, 30);
        JScrollPane scrollPane = new JScrollPane(contentArea);
        formPanel.add(scrollPane, gbc);
        
        dialog.add(formPanel, BorderLayout.CENTER);
        
        // 按钮面板
        JPanel buttonPanel = new JPanel();
        JButton saveButton = new JButton("保存");
        JButton cancelButton = new JButton("取消");
        
        saveButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    String dateStr = dateField.getText();
                    String content = contentArea.getText();
                    
                    if (dateStr.isEmpty() || content.isEmpty()) {
                        JOptionPane.showMessageDialog(dialog, "日期和内容不能为空！", "错误", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    
                    SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
                    Date logDate = dateFormat.parse(dateStr);
                    
                    Connection conn = DBUtil.getConnection();
                    String sql = "INSERT INTO logs (student_id, content, log_date) VALUES (?, ?, ?)";
                    PreparedStatement pstmt = conn.prepareStatement(sql);
                    pstmt.setInt(1, student.getId());
                    pstmt.setString(2, content);
                    pstmt.setDate(3, new java.sql.Date(logDate.getTime()));
                    pstmt.executeUpdate();
                    pstmt.close();
                    
                    DBUtil.closeConnection(conn);
                    dialog.dispose();
                    loadLogs();
                    JOptionPane.showMessageDialog(LogManagementPanel.this, "日志添加成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
                } catch (Exception ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(dialog, "添加日志失败: " + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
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
    
    private void showEditLogDialog(int logId) {
        try {
            Connection conn = DBUtil.getConnection();
            String sql = "SELECT * FROM logs WHERE id = ? AND student_id = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, logId);
            pstmt.setInt(2, student.getId());
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                JDialog dialog = new JDialog();
                dialog.setTitle("编辑实习日志");
                dialog.setSize(500, 400);
                dialog.setLocationRelativeTo(this);
                dialog.setModal(true);
                dialog.setLayout(new BorderLayout());
                
                JPanel formPanel = new JPanel(new GridBagLayout());
                GridBagConstraints gbc = new GridBagConstraints();
                gbc.insets = new Insets(5, 5, 5, 5);
                gbc.anchor = GridBagConstraints.WEST;
                
                // 日志日期
                gbc.gridx = 0;
                gbc.gridy = 0;
                formPanel.add(new JLabel("日志日期:"), gbc);
                
                gbc.gridx = 1;
                JTextField dateField = new JTextField(20);
                SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
                dateField.setText(dateFormat.format(rs.getDate("log_date")));
                formPanel.add(dateField, gbc);
                formPanel.add(new JLabel("格式: yyyy-MM-dd"), gbc);
                
                // 日志内容
                gbc.gridx = 0;
                gbc.gridy = 1;
                formPanel.add(new JLabel("日志内容:"), gbc);
                
                gbc.gridx = 1;
                JTextArea contentArea = new JTextArea(10, 30);
                contentArea.setText(rs.getString("content"));
                JScrollPane scrollPane = new JScrollPane(contentArea);
                formPanel.add(scrollPane, gbc);
                
                dialog.add(formPanel, BorderLayout.CENTER);
                
                // 按钮面板
                JPanel buttonPanel = new JPanel();
                JButton saveButton = new JButton("保存");
                JButton cancelButton = new JButton("取消");
                
                saveButton.addActionListener(new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        try {
                            String dateStr = dateField.getText();
                            String content = contentArea.getText();
                            
                            if (dateStr.isEmpty() || content.isEmpty()) {
                                JOptionPane.showMessageDialog(dialog, "日期和内容不能为空！", "错误", JOptionPane.ERROR_MESSAGE);
                                return;
                            }
                            
                            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
                            Date logDate = dateFormat.parse(dateStr);
                            
                            Connection conn = DBUtil.getConnection();
                            String sql = "UPDATE logs SET content = ?, log_date = ? WHERE id = ? AND student_id = ?";
                            PreparedStatement pstmt = conn.prepareStatement(sql);
                            pstmt.setString(1, content);
                            pstmt.setDate(2, new java.sql.Date(logDate.getTime()));
                            pstmt.setInt(3, logId);
                            pstmt.setInt(4, student.getId());
                            pstmt.executeUpdate();
                            pstmt.close();
                            
                            DBUtil.closeConnection(conn);
                            dialog.dispose();
                            loadLogs();
                            JOptionPane.showMessageDialog(LogManagementPanel.this, "日志更新成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
                        } catch (Exception ex) {
                            ex.printStackTrace();
                            JOptionPane.showMessageDialog(dialog, "更新日志失败: " + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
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
                JOptionPane.showMessageDialog(this, "找不到该日志信息！", "错误", JOptionPane.ERROR_MESSAGE);
            }
            
            rs.close();
            pstmt.close();
            DBUtil.closeConnection(conn);
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载日志信息失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void deleteLog(int logId) {
        int confirm = JOptionPane.showConfirmDialog(this, "确定要删除这条日志吗？", "确认删除", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                Connection conn = DBUtil.getConnection();
                String sql = "DELETE FROM logs WHERE id = ? AND student_id = ?";
                PreparedStatement pstmt = conn.prepareStatement(sql);
                pstmt.setInt(1, logId);
                pstmt.setInt(2, student.getId());
                pstmt.executeUpdate();
                pstmt.close();
                
                DBUtil.closeConnection(conn);
                loadLogs();
                JOptionPane.showMessageDialog(this, "日志删除成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "删除日志失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
} 