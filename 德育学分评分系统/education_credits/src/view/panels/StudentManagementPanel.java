package view.panels;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.sql.*;
import utils.DatabaseConnection;
import view.dialogs.StudentDialog;

public class StudentManagementPanel extends JPanel {
    private JTable studentTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private JButton addButton, editButton, deleteButton, importButton, exportButton;
    private JComboBox<String> searchTypeCombo;
    
    public StudentManagementPanel() {
        setLayout(new BorderLayout());
        initComponents();
        loadStudentData();
    }
    
    private void initComponents() {
        // 创建顶部面板
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchField = new JTextField(20);
        String[] searchTypes = {"全部", "学号", "姓名", "班级"};
        searchTypeCombo = new JComboBox<>(searchTypes);
        JButton searchButton = new JButton("搜索");
        addButton = new JButton("添加学生");
        editButton = new JButton("编辑");
        deleteButton = new JButton("删除");
        importButton = new JButton("导入");
        exportButton = new JButton("导出");
        
        topPanel.add(new JLabel("搜索类型："));
        topPanel.add(searchTypeCombo);
        topPanel.add(new JLabel("关键字："));
        topPanel.add(searchField);
        topPanel.add(searchButton);
        topPanel.add(addButton);
        topPanel.add(editButton);
        topPanel.add(deleteButton);
        topPanel.add(importButton);
        topPanel.add(exportButton);
        
        // 创建表格
        String[] columnNames = {"ID", "学号", "姓名", "班级", "年级", "班长", "用户名", "创建时间"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        studentTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(studentTable);
        
        // 添加到主面板
        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        
        // 添加事件监听器
        addButton.addActionListener(e -> showAddDialog());
        editButton.addActionListener(e -> showEditDialog());
        deleteButton.addActionListener(e -> deleteStudent());
        importButton.addActionListener(e -> importStudents());
        exportButton.addActionListener(e -> exportStudents());
        searchButton.addActionListener(e -> searchStudents());
        
        // 设置表格选择模式
        studentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    }
    
    private void loadStudentData() {
        tableModel.setRowCount(0);
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT s.id, s.student_number, u.name, c.class_name, c.grade, " +
                        "CASE WHEN c.monitor_id = u.id THEN '是' ELSE '否' END as is_monitor, " +
                        "u.username, s.created_at " +
                        "FROM students s " +
                        "JOIN users u ON s.user_id = u.id " +
                        "JOIN classes c ON s.class_id = c.id " +
                        "ORDER BY s.id DESC";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Object[] row = {
                    rs.getInt("id"),
                    rs.getString("student_number"),
                    rs.getString("name"),
                    rs.getString("class_name"),
                    rs.getString("grade"),
                    rs.getString("is_monitor"),
                    rs.getString("username"),
                    rs.getTimestamp("created_at")
                };
                tableModel.addRow(row);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "加载学生数据失败：" + e.getMessage());
        }
    }
    
    private void showAddDialog() {
        StudentDialog dialog = new StudentDialog((Frame) SwingUtilities.getWindowAncestor(this), "添加学生", true);
        dialog.setVisible(true);
        if (dialog.isConfirmed()) {
            try (Connection conn = DatabaseConnection.getConnection()) {
                conn.setAutoCommit(false);
                try {
                    // 插入用户表
                    String sql1 = "INSERT INTO users (username, password, role, name) VALUES (?, ?, 'student', ?)";
                    PreparedStatement pstmt1 = conn.prepareStatement(sql1, Statement.RETURN_GENERATED_KEYS);
                    pstmt1.setString(1, dialog.getStudentNumber());
                    pstmt1.setString(2, "123456"); // 默认密码
                    pstmt1.setString(3, dialog.getName());
                    pstmt1.executeUpdate();
                    ResultSet rs = pstmt1.getGeneratedKeys();
                    if (rs.next()) {
                        int userId = rs.getInt(1);
                        // 获取班级ID
                        String sql2 = "SELECT id FROM classes WHERE class_name = ?";
                        PreparedStatement pstmt2 = conn.prepareStatement(sql2);
                        pstmt2.setString(1, dialog.getClassName());
                        ResultSet rs2 = pstmt2.executeQuery();
                        if (rs2.next()) {
                            int classId = rs2.getInt("id");
                            // 插入学生表
                            String sql3 = "INSERT INTO students (user_id, student_number, class_id) VALUES (?, ?, ?)";
                            PreparedStatement pstmt3 = conn.prepareStatement(sql3);
                            pstmt3.setInt(1, userId);
                            pstmt3.setString(2, dialog.getStudentNumber());
                            pstmt3.setInt(3, classId);
                            pstmt3.executeUpdate();
                        }
                    }
                    conn.commit();
                    JOptionPane.showMessageDialog(this, "添加成功！");
                    loadStudentData();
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
        int selectedRow = studentTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请选择要编辑的学生");
            return;
        }
        int studentId = (int) tableModel.getValueAt(selectedRow, 0);
        StudentDialog dialog = new StudentDialog((Frame) SwingUtilities.getWindowAncestor(this), "编辑学生", true, studentId);
        dialog.setVisible(true);
        if (dialog.isConfirmed()) {
            try (Connection conn = DatabaseConnection.getConnection()) {
                conn.setAutoCommit(false);
                try {
                    // 获取班级ID
                    String sql1 = "SELECT id FROM classes WHERE class_name = ?";
                    PreparedStatement pstmt1 = conn.prepareStatement(sql1);
                    pstmt1.setString(1, dialog.getClassName());
                    ResultSet rs1 = pstmt1.executeQuery();
                    if (rs1.next()) {
                        int classId = rs1.getInt("id");
                        // 只更新姓名和班级
                        String sql2 = "UPDATE users u JOIN students s ON u.id = s.user_id SET u.name = ?, s.class_id = ? WHERE s.id = ?";
                        PreparedStatement pstmt2 = conn.prepareStatement(sql2);
                        pstmt2.setString(1, dialog.getName());
                        pstmt2.setInt(2, classId);
                        pstmt2.setInt(3, studentId);
                        pstmt2.executeUpdate();
                    }
                    conn.commit();
                    JOptionPane.showMessageDialog(this, "更新成功！");
                    loadStudentData();
                } catch (SQLException e) {
                    conn.rollback();
                    throw e;
                }
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "更新失败：" + e.getMessage());
            }
        }
    }
    
    private void deleteStudent() {
        int selectedRow = studentTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请先选择要删除的学生");
            return;
        }
        
        int studentId = (int) studentTable.getValueAt(selectedRow, 0);
        
        int choice = JOptionPane.showConfirmDialog(this,
            "确定要删除这位学生吗？",
            "确认删除",
            JOptionPane.YES_NO_OPTION);
            
        if (choice == JOptionPane.YES_OPTION) {
            try (Connection conn = DatabaseConnection.getConnection()) {
                conn.setAutoCommit(false);
                try {
                    // 首先检查是否为班长
                    String checkSql = "SELECT c.id FROM classes c WHERE c.monitor_id = (SELECT user_id FROM students WHERE id = ?)";
                    PreparedStatement checkStmt = conn.prepareStatement(checkSql);
                    checkStmt.setInt(1, studentId);
                    ResultSet rs = checkStmt.executeQuery();
                    
                    if (rs.next()) {
                        // 如果是班长，先移除班长身份
                        String updateSql = "UPDATE classes SET monitor_id = NULL WHERE monitor_id = (SELECT user_id FROM students WHERE id = ?)";
                        PreparedStatement updateStmt = conn.prepareStatement(updateSql);
                        updateStmt.setInt(1, studentId);
                        updateStmt.executeUpdate();
                    }
                    
                    // 删除学分记录
                    String sql1 = "DELETE FROM credit_records WHERE student_id = ?";
                    PreparedStatement pstmt1 = conn.prepareStatement(sql1);
                    pstmt1.setInt(1, studentId);
                    pstmt1.executeUpdate();
                    
                    // 删除学生表记录
                    String sql2 = "DELETE FROM students WHERE id = ?";
                    PreparedStatement pstmt2 = conn.prepareStatement(sql2);
                    pstmt2.setInt(1, studentId);
                    pstmt2.executeUpdate();
                    
                    // 删除用户表记录
                    String sql3 = "DELETE FROM users WHERE id = (SELECT user_id FROM students WHERE id = ?)";
                    PreparedStatement pstmt3 = conn.prepareStatement(sql3);
                    pstmt3.setInt(1, studentId);
                    pstmt3.executeUpdate();
                    
                    conn.commit();
                    JOptionPane.showMessageDialog(this, "删除成功！");
                    loadStudentData();
                } catch (SQLException e) {
                    conn.rollback();
                    throw e;
                } finally {
                    conn.setAutoCommit(true);
                }
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "删除失败：" + e.getMessage());
            }
        }
    }
    
    private void importStudents() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new FileNameExtensionFilter("CSV文件", "csv"));
        
        if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            try (BufferedReader br = new BufferedReader(new FileReader(file))) {
                String line;
                boolean firstLine = true;
                Connection conn = DatabaseConnection.getConnection();
                conn.setAutoCommit(false);
                
                try {
                    while ((line = br.readLine()) != null) {
                        if (firstLine) {
                            firstLine = false;
                            continue;
                        }
                        
                        String[] data = line.split(",");
                        if (data.length >= 4) {
                            String studentNumber = data[0].trim();
                            String name = data[1].trim();
                            String className = data[2].trim();
                            String grade = data[3].trim();
                            
                            // 检查或创建班级
                            int classId;
                            String classSql = "SELECT id FROM classes WHERE class_name = ? AND grade = ?";
                            PreparedStatement classStmt = conn.prepareStatement(classSql);
                            classStmt.setString(1, className);
                            classStmt.setString(2, grade);
                            ResultSet rs = classStmt.executeQuery();
                            
                            if (rs.next()) {
                                classId = rs.getInt("id");
                            } else {
                                String insertClassSql = "INSERT INTO classes (class_name, grade) VALUES (?, ?)";
                                PreparedStatement insertClassStmt = conn.prepareStatement(insertClassSql, Statement.RETURN_GENERATED_KEYS);
                                insertClassStmt.setString(1, className);
                                insertClassStmt.setString(2, grade);
                                insertClassStmt.executeUpdate();
                                
                                ResultSet classRs = insertClassStmt.getGeneratedKeys();
                                classRs.next();
                                classId = classRs.getInt(1);
                            }
                            
                            // 插入用户表
                            String sql1 = "INSERT INTO users (username, password, role, name) VALUES (?, ?, 'student', ?)";
                            PreparedStatement pstmt1 = conn.prepareStatement(sql1, Statement.RETURN_GENERATED_KEYS);
                            pstmt1.setString(1, studentNumber);
                            pstmt1.setString(2, "123456"); // 默认密码
                            pstmt1.setString(3, name);
                            pstmt1.executeUpdate();
                            
                            ResultSet userRs = pstmt1.getGeneratedKeys();
                            if (userRs.next()) {
                                int userId = userRs.getInt(1);
                                
                                // 插入学生表
                                String sql2 = "INSERT INTO students (user_id, student_number, class_id) VALUES (?, ?, ?)";
                                PreparedStatement pstmt2 = conn.prepareStatement(sql2);
                                pstmt2.setInt(1, userId);
                                pstmt2.setString(2, studentNumber);
                                pstmt2.setInt(3, classId);
                                pstmt2.executeUpdate();
                            }
                        }
                    }
                    
                    conn.commit();
                    JOptionPane.showMessageDialog(this, "导入成功！");
                    loadStudentData();
                } catch (SQLException e) {
                    conn.rollback();
                    throw e;
                } finally {
                    conn.setAutoCommit(true);
                    conn.close();
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "导入失败：" + e.getMessage());
            }
        }
    }
    
    private void exportStudents() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new FileNameExtensionFilter("CSV文件", "csv"));
        
        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            if (!file.getName().toLowerCase().endsWith(".csv")) {
                file = new File(file.getAbsolutePath() + ".csv");
            }
            
            try (PrintWriter writer = new PrintWriter(file)) {
                // 写入表头
                writer.println("学号,姓名,班级,年级,班长,用户名,创建时间");
                
                // 写入数据
                for (int i = 0; i < tableModel.getRowCount(); i++) {
                    StringBuilder line = new StringBuilder();
                    for (int j = 1; j < tableModel.getColumnCount(); j++) {
                        if (j > 1) line.append(",");
                        line.append(tableModel.getValueAt(i, j));
                    }
                    writer.println(line.toString());
                }
                
                JOptionPane.showMessageDialog(this, "导出成功！");
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "导出失败：" + e.getMessage());
            }
        }
    }
    
    private void searchStudents() {
        String searchText = searchField.getText().trim();
        String searchType = (String) searchTypeCombo.getSelectedItem();
        tableModel.setRowCount(0);
        
        try (Connection conn = DatabaseConnection.getConnection()) {
            StringBuilder sqlBuilder = new StringBuilder();
            sqlBuilder.append("SELECT s.id, s.student_number, u.name, c.class_name, c.grade, ");
            sqlBuilder.append("CASE WHEN c.monitor_id = u.id THEN '是' ELSE '否' END as is_monitor, ");
            sqlBuilder.append("u.username, s.created_at ");
            sqlBuilder.append("FROM students s ");
            sqlBuilder.append("JOIN users u ON s.user_id = u.id ");
            sqlBuilder.append("JOIN classes c ON s.class_id = c.id ");
            
            if (!searchText.isEmpty() && !searchType.equals("全部")) {
                sqlBuilder.append("WHERE ");
                switch (searchType) {
                    case "学号":
                        sqlBuilder.append("s.student_number LIKE ?");
                        break;
                    case "姓名":
                        sqlBuilder.append("u.name LIKE ?");
                        break;
                    case "班级":
                        sqlBuilder.append("c.class_name LIKE ?");
                        break;
                }
            }
            
            sqlBuilder.append(" ORDER BY s.id DESC");
            
            PreparedStatement pstmt = conn.prepareStatement(sqlBuilder.toString());
            if (!searchText.isEmpty() && !searchType.equals("全部")) {
                pstmt.setString(1, "%" + searchText + "%");
            }
            
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Object[] row = {
                    rs.getInt("id"),
                    rs.getString("student_number"),
                    rs.getString("name"),
                    rs.getString("class_name"),
                    rs.getString("grade"),
                    rs.getString("is_monitor"),
                    rs.getString("username"),
                    rs.getTimestamp("created_at")
                };
                tableModel.addRow(row);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "搜索失败：" + e.getMessage());
        }
    }
} 