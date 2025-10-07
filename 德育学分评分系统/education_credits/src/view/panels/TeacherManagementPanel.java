package view.panels;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.sql.*;
import utils.DatabaseConnection;
import view.dialogs.TeacherDialog;

public class TeacherManagementPanel extends JPanel {
    private JTable teacherTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private JComboBox<String> positionFilter;
    private JButton addButton, editButton, deleteButton, importButton, exportButton;
    
    public TeacherManagementPanel() {
        setLayout(new BorderLayout());
        initComponents();
        loadTeacherData();
    }
    
    private void initComponents() {
        // 创建顶部面板
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        
        // 搜索框
        topPanel.add(new JLabel("搜索："));
        searchField = new JTextField(15);
        topPanel.add(searchField);
        
        // 职位筛选
        topPanel.add(new JLabel("职位："));
        positionFilter = new JComboBox<>();
        positionFilter.addItem("全部");
        positionFilter.addItem("班主任");
        positionFilter.addItem("辅导员");
        positionFilter.addItem("任课教师");
        topPanel.add(positionFilter);
        
        // 按钮
        JButton searchButton = new JButton("查询");
        addButton = new JButton("添加教师");
        editButton = new JButton("编辑");
        deleteButton = new JButton("删除");
        exportButton = new JButton("导出");
        importButton = new JButton("导入");
        
        topPanel.add(searchButton);
        topPanel.add(addButton);
        topPanel.add(editButton);
        topPanel.add(deleteButton);
        topPanel.add(exportButton);
        topPanel.add(importButton);
        
        // 创建表格
        String[] columnNames = {"ID", "工号", "姓名", "职位"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        teacherTable = new JTable(tableModel);
        teacherTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // 设置表格列宽
        teacherTable.getColumnModel().getColumn(0).setPreferredWidth(50);  // ID
        teacherTable.getColumnModel().getColumn(1).setPreferredWidth(100); // 工号
        teacherTable.getColumnModel().getColumn(2).setPreferredWidth(80);  // 姓名
        teacherTable.getColumnModel().getColumn(3).setPreferredWidth(100); // 职位
        
        // 创建滚动面板
        JScrollPane scrollPane = new JScrollPane(teacherTable);
        
        // 添加事件监听器
        searchButton.addActionListener(e -> loadTeacherData());
        addButton.addActionListener(e -> showAddDialog());
        editButton.addActionListener(e -> showEditDialog());
        deleteButton.addActionListener(e -> deleteTeacher());
        exportButton.addActionListener(e -> exportData());
        importButton.addActionListener(e -> importData());
        
        // 添加到主面板
        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
    }
    
    private void loadTeacherData() {
        tableModel.setRowCount(0);
        String searchText = searchField.getText().trim();
        String selectedPosition = (String) positionFilter.getSelectedItem();
        
        try (Connection conn = DatabaseConnection.getConnection()) {
            StringBuilder sqlBuilder = new StringBuilder();
            sqlBuilder.append("SELECT t.id, t.teacher_number, u.name, t.position ");
            sqlBuilder.append("FROM teachers t ");
            sqlBuilder.append("JOIN users u ON t.user_id = u.id ");
            sqlBuilder.append("WHERE 1=1 ");
            
            if (!searchText.isEmpty()) {
                sqlBuilder.append("AND (t.teacher_number LIKE ? OR u.name LIKE ?) ");
            }
            
            if (!"全部".equals(selectedPosition)) {
                sqlBuilder.append("AND t.position = ? ");
            }
            
            sqlBuilder.append("ORDER BY t.teacher_number");
            
            PreparedStatement pstmt = conn.prepareStatement(sqlBuilder.toString());
            int paramIndex = 1;
            
            if (!searchText.isEmpty()) {
                String searchPattern = "%" + searchText + "%";
                pstmt.setString(paramIndex++, searchPattern);
                pstmt.setString(paramIndex++, searchPattern);
            }
            
            if (!"全部".equals(selectedPosition)) {
                pstmt.setString(paramIndex, selectedPosition);
            }
            
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Object[] row = {
                    rs.getInt("id"),
                    rs.getString("teacher_number"),
                    rs.getString("name"),
                    rs.getString("position")
                };
                tableModel.addRow(row);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "加载教师数据失败：" + e.getMessage());
        }
    }
    
    private void showAddDialog() {
        TeacherDialog dialog = new TeacherDialog((Frame) SwingUtilities.getWindowAncestor(this), "添加教师", true);
        dialog.setVisible(true);
        
        if (dialog.isConfirmed()) {
            try (Connection conn = DatabaseConnection.getConnection()) {
                conn.setAutoCommit(false);
                
                try {
                    // 插入用户表
                    String sql1 = "INSERT INTO users (username, password, role, name) VALUES (?, ?, 'teacher', ?)";
                    PreparedStatement pstmt1 = conn.prepareStatement(sql1, Statement.RETURN_GENERATED_KEYS);
                    pstmt1.setString(1, dialog.getTeacherNumber());
                    pstmt1.setString(2, "123456"); // 默认密码
                    pstmt1.setString(3, dialog.getName());
                    pstmt1.executeUpdate();
                    
                    ResultSet rs = pstmt1.getGeneratedKeys();
                    if (rs.next()) {
                        int userId = rs.getInt(1);
                        
                        // 插入教师表
                        String sql2 = "INSERT INTO teachers (user_id, teacher_number, position) VALUES (?, ?, ?)";
                        PreparedStatement pstmt2 = conn.prepareStatement(sql2);
                        pstmt2.setInt(1, userId);
                        pstmt2.setString(2, dialog.getTeacherNumber());
                        pstmt2.setString(3, dialog.getPosition());
                        pstmt2.executeUpdate();
                    }
                    
                    conn.commit();
                    JOptionPane.showMessageDialog(this, "添加成功！");
                    loadTeacherData();
                } catch (SQLException e) {
                    conn.rollback();
                    throw e;
                }
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "添加失败：" + e.getMessage());
            }
        }
    }
    
    private void showEditDialog() {
        int selectedRow = teacherTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请选择要编辑的教师");
            return;
        }
        int teacherId = (int) tableModel.getValueAt(selectedRow, 0);
        TeacherDialog dialog = new TeacherDialog((Frame) SwingUtilities.getWindowAncestor(this), "编辑教师", true, teacherId);
        dialog.setVisible(true);
        if (dialog.isConfirmed()) {
            try (Connection conn = DatabaseConnection.getConnection()) {
                conn.setAutoCommit(false);
                try {
                    // 只更新姓名和职位
                    String sql = "UPDATE users u JOIN teachers t ON u.id = t.user_id SET u.name = ?, t.position = ? WHERE t.id = ?";
                    PreparedStatement pstmt = conn.prepareStatement(sql);
                    pstmt.setString(1, dialog.getName());
                    pstmt.setString(2, dialog.getPosition());
                    pstmt.setInt(3, teacherId);
                    pstmt.executeUpdate();
                    conn.commit();
                    JOptionPane.showMessageDialog(this, "更新成功！");
                    loadTeacherData();
                } catch (SQLException e) {
                    conn.rollback();
                    throw e;
                }
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "更新失败：" + e.getMessage());
            }
        }
    }
    
    private void deleteTeacher() {
        int selectedRow = teacherTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请选择要删除的教师");
            return;
        }
        
        int choice = JOptionPane.showConfirmDialog(
            this,
            "确定要删除该教师吗？此操作不可恢复！",
            "确认删除",
            JOptionPane.YES_NO_OPTION
        );
        
        if (choice == JOptionPane.YES_OPTION) {
            int teacherId = (int) tableModel.getValueAt(selectedRow, 0);
            
            try (Connection conn = DatabaseConnection.getConnection()) {
                conn.setAutoCommit(false);
                
                try {
                    // 获取教师用户ID
                    String sql1 = "SELECT user_id FROM teachers WHERE id = ?";
                    PreparedStatement pstmt1 = conn.prepareStatement(sql1);
                    pstmt1.setInt(1, teacherId);
                    ResultSet rs = pstmt1.executeQuery();
                    
                    if (rs.next()) {
                        int userId = rs.getInt("user_id");
                        
                        // 删除教师记录
                        String sql2 = "DELETE FROM teachers WHERE id = ?";
                        PreparedStatement pstmt2 = conn.prepareStatement(sql2);
                        pstmt2.setInt(1, teacherId);
                        pstmt2.executeUpdate();
                        
                        // 删除用户记录
                        String sql3 = "DELETE FROM users WHERE id = ?";
                        PreparedStatement pstmt3 = conn.prepareStatement(sql3);
                        pstmt3.setInt(1, userId);
                        pstmt3.executeUpdate();
                    }
                    
                    conn.commit();
                    JOptionPane.showMessageDialog(this, "删除成功！");
                    loadTeacherData();
                } catch (SQLException e) {
                    conn.rollback();
                    throw e;
                }
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "删除失败：" + e.getMessage());
            }
        }
    }
    
    private void exportData() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("选择保存位置");
        fileChooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
        fileChooser.setSelectedFile(new File("教师信息.csv"));
        
        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            if (!file.getName().toLowerCase().endsWith(".csv")) {
                file = new File(file.getAbsolutePath() + ".csv");
            }
            
            try (PrintWriter writer = new PrintWriter(new OutputStreamWriter(
                    new FileOutputStream(file), "UTF-8"))) {
                
                // 写入表头
                writer.println("工号,姓名,职位");
                
                // 写入数据
                for (int i = 0; i < tableModel.getRowCount(); i++) {
                    StringBuilder line = new StringBuilder();
                    line.append(tableModel.getValueAt(i, 1)).append(","); // 工号
                    line.append(tableModel.getValueAt(i, 2)).append(","); // 姓名
                    line.append(tableModel.getValueAt(i, 3)); // 职位
                    writer.println(line.toString());
                }
                
                JOptionPane.showMessageDialog(this, "导出成功！");
                
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, "导出失败：" + e.getMessage());
            }
        }
    }
    
    private void importData() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("选择CSV文件");
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
            "CSV文件", "csv"));
        
        if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                    new FileInputStream(file), "UTF-8"))) {
                
                // 跳过表头
                reader.readLine();
                
                String line;
                int successCount = 0;
                int failCount = 0;
                
                while ((line = reader.readLine()) != null) {
                    String[] fields = line.split(",");
                    if (fields.length >= 3) {
                        try (Connection conn = DatabaseConnection.getConnection()) {
                            conn.setAutoCommit(false);
                            
                            try {
                                // 插入用户表
                                String sql1 = "INSERT INTO users (username, password, role, name) VALUES (?, ?, 'teacher', ?)";
                                PreparedStatement pstmt1 = conn.prepareStatement(sql1, Statement.RETURN_GENERATED_KEYS);
                                pstmt1.setString(1, fields[0]); // 工号
                                pstmt1.setString(2, "123456"); // 默认密码
                                pstmt1.setString(3, fields[1]); // 姓名
                                pstmt1.executeUpdate();
                                
                                ResultSet rs = pstmt1.getGeneratedKeys();
                                if (rs.next()) {
                                    int userId = rs.getInt(1);
                                    
                                    // 插入教师表
                                    String sql2 = "INSERT INTO teachers (user_id, teacher_number, position) VALUES (?, ?, ?)";
                                    PreparedStatement pstmt2 = conn.prepareStatement(sql2);
                                    pstmt2.setInt(1, userId);
                                    pstmt2.setString(2, fields[0]); // 工号
                                    pstmt2.setString(3, fields[2]); // 职位
                                    pstmt2.executeUpdate();
                                    
                                    successCount++;
                                }
                                
                                conn.commit();
                            } catch (SQLException e) {
                                conn.rollback();
                                failCount++;
                            }
                        } catch (SQLException e) {
                            failCount++;
                        }
                    } else {
                        failCount++;
                    }
                }
                
                JOptionPane.showMessageDialog(this, 
                    String.format("导入完成！成功：%d条，失败：%d条", successCount, failCount));
                loadTeacherData();
                
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, "导入失败：" + e.getMessage());
            }
        }
    }
} 