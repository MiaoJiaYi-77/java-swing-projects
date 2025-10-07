package ui;

import entity.User;
import util.DBUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.sql.*;
import java.util.Vector;
import java.io.*;

public class AdminMainFrame extends JFrame {
    private User user;
    private JTabbedPane tabbedPane;

    public AdminMainFrame(User user) {
        this.user = user;
        
        setTitle("德育学分评定系统 - 管理员");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // 创建顶部面板
        JPanel topPanel = new JPanel(new BorderLayout());
        JButton logoutButton = new JButton("返回登录");
        logoutButton.addActionListener(e -> {
            // 关闭当前窗口
            dispose();
            // 打开登录窗口
            new LoginFrame().setVisible(true);
        });
        topPanel.add(logoutButton, BorderLayout.EAST);

        // 创建选项卡面板
        tabbedPane = new JTabbedPane();
        
        // 添加功能面板
        tabbedPane.addTab("教师管理", createTeacherPanel());
        tabbedPane.addTab("学生管理", createStudentPanel());


        // 使用新的布局
        setLayout(new BorderLayout());
        add(topPanel, BorderLayout.NORTH);
        add(tabbedPane, BorderLayout.CENTER);
    }

    private JPanel createTeacherPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        // 创建工具栏
        JPanel toolBar = new JPanel();
        JButton addButton = new JButton("添加教师");
        JButton importButton = new JButton("导入教师");
        JButton exportButton = new JButton("导出教师");
        
        toolBar.add(addButton);
        toolBar.add(importButton);
        toolBar.add(exportButton);
        
        // 创建表格
        Vector<String> columnNames = new Vector<>();
        columnNames.add("ID");
        columnNames.add("用户名");
        columnNames.add("姓名");
        columnNames.add("角色");
        columnNames.add("管理班级");
        columnNames.add("操作");

        DefaultTableModel model = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == columnNames.size() - 1; // 只有操作列可编辑
            }
        };

        JTable table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);

        // 设置操作列的渲染器和编辑器
        table.getColumnModel().getColumn(5).setCellRenderer(new ButtonRenderer());
        table.getColumnModel().getColumn(5).setCellEditor(new ButtonEditor(new JCheckBox()) {
            @Override
            public void handleButtonClick() {
                int row = table.getSelectedRow();
                if (row != -1) {
                    int id = (int) table.getValueAt(row, 0);
                    String username = (String) table.getValueAt(row, 1);
                    String name = (String) table.getValueAt(row, 2);
                    
                    Object[] options = {"修改", "删除", "取消"};
                    int choice = JOptionPane.showOptionDialog(null,
                            "请选择操作：" + name,
                            "教师管理",
                            JOptionPane.YES_NO_CANCEL_OPTION,
                            JOptionPane.QUESTION_MESSAGE,
                            null,
                            options,
                            options[2]);
                    
                    switch (choice) {
                        case 0: // 修改
                            showEditTeacherDialog(id, model);
                            break;
                        case 1: // 删除
                            deleteTeacher(id, username, model);
                            break;
                    }
                }
            }
        });

        // 加载教师数据
        loadTeacherData(model);

        // 添加事件监听
        addButton.addActionListener(e -> showAddTeacherDialog(model));
        importButton.addActionListener(e -> importTeachers(model));
        exportButton.addActionListener(e -> exportTeachers(table));

        panel.add(toolBar, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    // 添加按钮渲染器类
    private class ButtonRenderer extends JButton implements TableCellRenderer {
        public ButtonRenderer() {
            setOpaque(true);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            setText("操作");
            return this;
        }
    }

    // 添加按钮编辑器类
    private class ButtonEditor extends DefaultCellEditor {
        protected JButton button;
        private boolean isPushed;

        public ButtonEditor(JCheckBox checkBox) {
            super(checkBox);
            button = new JButton();
            button.setOpaque(true);
            button.addActionListener(e -> fireEditingStopped());
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value,
                boolean isSelected, int row, int column) {
            isPushed = true;
            button.setText("操作");
            return button;
        }

        @Override
        public Object getCellEditorValue() {
            if (isPushed) {
                handleButtonClick();
            }
            isPushed = false;
            return "操作";
        }

        public void handleButtonClick() {
            // 由子类实现
        }
    }

    private void loadTeacherData(DefaultTableModel model) {
        model.setRowCount(0);
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                     "SELECT u.*, GROUP_CONCAT(ct.class_name) as classes " +
                     "FROM users u " +
                     "LEFT JOIN class_teacher ct ON u.id = ct.teacher_id " +
                     "WHERE u.role IN (3, 4) " +
                     "GROUP BY u.id")) {
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Vector<Object> row = new Vector<>();
                    row.add(rs.getInt("id"));
                    row.add(rs.getString("username"));
                    row.add(rs.getString("name"));
                    row.add(rs.getInt("role") == 3 ? "班主任" : "辅导员");
                    row.add(rs.getString("classes"));
                    row.add("删除");
                    model.addRow(row);
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    private void showAddTeacherDialog(DefaultTableModel model) {
        JPanel panel = new JPanel(new GridLayout(5, 2));
        JTextField usernameField = new JTextField();
        JTextField nameField = new JTextField();
        JPasswordField passwordField = new JPasswordField();
        JComboBox<String> roleCombo = new JComboBox<>(new String[]{"班主任", "辅导员"});
        JTextField classField = new JTextField();

        panel.add(new JLabel("用户名："));
        panel.add(usernameField);
        panel.add(new JLabel("姓名："));
        panel.add(nameField);
        panel.add(new JLabel("密码："));
        panel.add(passwordField);
        panel.add(new JLabel("角色："));
        panel.add(roleCombo);
        panel.add(new JLabel("管理班级："));
        panel.add(classField);

        int result = JOptionPane.showConfirmDialog(this, panel, "添加教师",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
                
        if (result == JOptionPane.OK_OPTION) {
            try (Connection conn = DBUtil.getConnection()) {
                conn.setAutoCommit(false);
                
                // 插入用户记录
                try (PreparedStatement stmt = conn.prepareStatement(
                        "INSERT INTO users (username, password, name, role) VALUES (?, ?, ?, ?)",
                        Statement.RETURN_GENERATED_KEYS)) {
                    
                    stmt.setString(1, usernameField.getText());
                    stmt.setString(2, new String(passwordField.getPassword()));
                    stmt.setString(3, nameField.getText());
                    stmt.setInt(4, roleCombo.getSelectedIndex() == 0 ? 3 : 4);
                    
                    stmt.executeUpdate();
                    
                    // 获取新插入的教师ID
                    try (ResultSet rs = stmt.getGeneratedKeys()) {
                        if (rs.next()) {
                            int teacherId = rs.getInt(1);
                            
                            // 插入班级关联
                            String[] classes = classField.getText().split(",");
                            try (PreparedStatement ctStmt = conn.prepareStatement(
                                    "INSERT INTO class_teacher (class_name, teacher_id, role) VALUES (?, ?, ?)")) {
                                
                                for (String className : classes) {
                                    if (!className.trim().isEmpty()) {
                                        ctStmt.setString(1, className.trim());
                                        ctStmt.setInt(2, teacherId);
                                        ctStmt.setInt(3, roleCombo.getSelectedIndex() == 0 ? 3 : 4);
                                        ctStmt.executeUpdate();
                                    }
                                }
                            }
                        }
                    }
                }
                
                conn.commit();
                loadTeacherData(model);
                JOptionPane.showMessageDialog(this, "添加成功！");
                
            } catch (SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "添加失败：" + ex.getMessage(),
                                            "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void importTeachers(DefaultTableModel model) {
        JFileChooser fileChooser = new JFileChooser();
        if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            try (BufferedReader reader = new BufferedReader(new FileReader(fileChooser.getSelectedFile()))) {
                String line;
                Connection conn = DBUtil.getConnection();
                conn.setAutoCommit(false);
                
                while ((line = reader.readLine()) != null) {
                    String[] data = line.split(",");
                    if (data.length >= 4) {
                        try {
                            // 插入用户记录
                            PreparedStatement stmt = conn.prepareStatement(
                                    "INSERT INTO users (username, password, name, role) VALUES (?, ?, ?, ?)",
                                    Statement.RETURN_GENERATED_KEYS);
                            
                            stmt.setString(1, data[0].trim());
                            stmt.setString(2, "123456"); // 默认密码
                            stmt.setString(3, data[1].trim());
                            stmt.setInt(4, "班主任".equals(data[2].trim()) ? 3 : 4);
                            
                            stmt.executeUpdate();
                            
                            // 获取新插入的教师ID
                            ResultSet rs = stmt.getGeneratedKeys();
                            if (rs.next()) {
                                int teacherId = rs.getInt(1);
                                
                                // 插入班级关联
                                String[] classes = data[3].split(";");
                                PreparedStatement ctStmt = conn.prepareStatement(
                                        "INSERT INTO class_teacher (class_name, teacher_id, role) VALUES (?, ?, ?)");
                                
                                for (String className : classes) {
                                    if (!className.trim().isEmpty()) {
                                        ctStmt.setString(1, className.trim());
                                        ctStmt.setInt(2, teacherId);
                                        ctStmt.setInt(3, "班主任".equals(data[2].trim()) ? 3 : 4);
                                        ctStmt.executeUpdate();
                                    }
                                }
                            }
                        } catch (SQLException ex) {
                            ex.printStackTrace();
                        }
                    }
                }
                
                conn.commit();
                loadTeacherData(model);
                JOptionPane.showMessageDialog(this, "导入成功！");
                
            } catch (IOException | SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "导入失败：" + ex.getMessage(),
                                            "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void exportTeachers(JTable table) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setSelectedFile(new File("教师信息.csv"));
        
        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try (FileWriter writer = new FileWriter(fileChooser.getSelectedFile())) {
                // 写入表头
                for (int i = 0; i < table.getColumnCount(); i++) {
                    writer.append(table.getColumnName(i));
                    if (i < table.getColumnCount() - 1) {
                        writer.append(",");
                    }
                }
                writer.append("\n");
                
                // 写入数据
                for (int i = 0; i < table.getRowCount(); i++) {
                    for (int j = 0; j < table.getColumnCount(); j++) {
                        writer.append(table.getValueAt(i, j).toString());
                        if (j < table.getColumnCount() - 1) {
                            writer.append(",");
                        }
                    }
                    writer.append("\n");
                }
                
                JOptionPane.showMessageDialog(this, "导出成功！");
                
            } catch (IOException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "导出失败：" + ex.getMessage(),
                                            "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showEditTeacherDialog(int teacherId, DefaultTableModel model) {
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                     "SELECT u.*, GROUP_CONCAT(ct.class_name) as classes " +
                     "FROM users u " +
                     "LEFT JOIN class_teacher ct ON u.id = ct.teacher_id " +
                     "WHERE u.id = ? " +
                     "GROUP BY u.id")) {
            
            stmt.setInt(1, teacherId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                JPanel panel = new JPanel(new GridLayout(5, 2));
                JTextField nameField = new JTextField(rs.getString("name"));
                JPasswordField passwordField = new JPasswordField();
                JComboBox<String> roleCombo = new JComboBox<>(new String[]{"班主任", "辅导员"});
                roleCombo.setSelectedIndex(rs.getInt("role") == 3 ? 0 : 1);
                JTextField classField = new JTextField(rs.getString("classes"));

                panel.add(new JLabel("用户名："));
                panel.add(new JLabel(rs.getString("username")));
                panel.add(new JLabel("姓名："));
                panel.add(nameField);
                panel.add(new JLabel("新密码："));
                panel.add(passwordField);
                panel.add(new JLabel("角色："));
                panel.add(roleCombo);
                panel.add(new JLabel("管理班级："));
                panel.add(classField);

                int result = JOptionPane.showConfirmDialog(this, panel, "修改教师信息",
                        JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
                        
                if (result == JOptionPane.OK_OPTION) {
                    conn.setAutoCommit(false);
                    try {
                        // 更新用户信息
                        String updateUserSql = "UPDATE users SET name = ?, role = ? WHERE id = ?";
                        if (passwordField.getPassword().length > 0) {
                            updateUserSql = "UPDATE users SET name = ?, role = ?, password = ? WHERE id = ?";
                        }
                        
                        PreparedStatement updateStmt = conn.prepareStatement(updateUserSql);
                        updateStmt.setString(1, nameField.getText());
                        updateStmt.setInt(2, roleCombo.getSelectedIndex() == 0 ? 3 : 4);
                        
                        if (passwordField.getPassword().length > 0) {
                            updateStmt.setString(3, new String(passwordField.getPassword()));
                            updateStmt.setInt(4, teacherId);
                        } else {
                            updateStmt.setInt(3, teacherId);
                        }
                        
                        updateStmt.executeUpdate();

                        // 删除原有班级关联
                        PreparedStatement deleteStmt = conn.prepareStatement(
                                "DELETE FROM class_teacher WHERE teacher_id = ?");
                        deleteStmt.setInt(1, teacherId);
                        deleteStmt.executeUpdate();

                        // 添加新的班级关联
                        String[] classes = classField.getText().split(",");
                        PreparedStatement insertStmt = conn.prepareStatement(
                                "INSERT INTO class_teacher (class_name, teacher_id, role) VALUES (?, ?, ?)");
                        
                        for (String className : classes) {
                            if (!className.trim().isEmpty()) {
                                insertStmt.setString(1, className.trim());
                                insertStmt.setInt(2, teacherId);
                                insertStmt.setInt(3, roleCombo.getSelectedIndex() == 0 ? 3 : 4);
                                insertStmt.executeUpdate();
                            }
                        }

                        conn.commit();
                        loadTeacherData(model);
                        JOptionPane.showMessageDialog(this, "修改成功！");
                        
                    } catch (SQLException ex) {
                        conn.rollback();
                        ex.printStackTrace();
                        JOptionPane.showMessageDialog(this, "修改失败：" + ex.getMessage(),
                                                    "错误", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "获取教师信息失败：" + ex.getMessage(),
                                        "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteTeacher(int teacherId, String username, DefaultTableModel model) {
        int confirm = JOptionPane.showConfirmDialog(this,
                "确定要删除教师 " + username + " 吗？",
                "确认删除",
                JOptionPane.YES_NO_OPTION);
                
        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = DBUtil.getConnection()) {
                conn.setAutoCommit(false);
                try {
                    // 删除班级关联
                    PreparedStatement deleteCtStmt = conn.prepareStatement(
                            "DELETE FROM class_teacher WHERE teacher_id = ?");
                    deleteCtStmt.setInt(1, teacherId);
                    deleteCtStmt.executeUpdate();

                    // 删除用户记录
                    PreparedStatement deleteUserStmt = conn.prepareStatement(
                            "DELETE FROM users WHERE id = ?");
                    deleteUserStmt.setInt(1, teacherId);
                    deleteUserStmt.executeUpdate();

                    conn.commit();
                    loadTeacherData(model);
                    JOptionPane.showMessageDialog(this, "删除成功！");
                    
                } catch (SQLException ex) {
                    conn.rollback();
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(this, "删除失败：" + ex.getMessage(),
                                                "错误", JOptionPane.ERROR_MESSAGE);
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "删除失败：" + ex.getMessage(),
                                            "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private JPanel createStudentPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        // 创建工具栏
        JPanel toolBar = new JPanel();
        JButton addButton = new JButton("添加学生");
        JButton importButton = new JButton("导入学生");
        JButton exportButton = new JButton("导出学生");
        
        toolBar.add(addButton);
        toolBar.add(importButton);
        toolBar.add(exportButton);
        
        // 创建表格
        Vector<String> columnNames = new Vector<>();
        columnNames.add("ID");
        columnNames.add("学号");
        columnNames.add("姓名");
        columnNames.add("班级");
        columnNames.add("班长");
        columnNames.add("班主任");
        columnNames.add("辅导员");
        columnNames.add("操作");

        DefaultTableModel model = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == columnNames.size() - 1; // 只有操作列可编辑
            }
        };

        JTable table = new JTable(model);
        table.setRowHeight(30); // 设置行高
        
        // 设置表格列宽
        table.getColumnModel().getColumn(0).setPreferredWidth(50);  // ID
        table.getColumnModel().getColumn(1).setPreferredWidth(100); // 学号
        table.getColumnModel().getColumn(2).setPreferredWidth(80);  // 姓名
        table.getColumnModel().getColumn(3).setPreferredWidth(100); // 班级
        table.getColumnModel().getColumn(4).setPreferredWidth(80);  // 班长
        table.getColumnModel().getColumn(5).setPreferredWidth(80);  // 班主任
        table.getColumnModel().getColumn(6).setPreferredWidth(80);  // 辅导员
        table.getColumnModel().getColumn(7).setPreferredWidth(100); // 操作

        // 设置表格居中显示
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        JScrollPane scrollPane = new JScrollPane(table);

        // 设置操作列的渲染器和编辑器
        table.getColumnModel().getColumn(7).setCellRenderer(new ButtonRenderer());
        table.getColumnModel().getColumn(7).setCellEditor(new ButtonEditor(new JCheckBox()) {
            @Override
            public void handleButtonClick() {
                int row = table.getSelectedRow();
                if (row != -1) {
                    int id = (int) table.getValueAt(row, 0);
                    String studentId = (String) table.getValueAt(row, 1);
                    String name = (String) table.getValueAt(row, 2);
                    
                    Object[] options = {"修改", "删除", "取消"};
                    int choice = JOptionPane.showOptionDialog(null,
                            "请选择操作：" + name,
                            "学生管理",
                            JOptionPane.YES_NO_CANCEL_OPTION,
                            JOptionPane.QUESTION_MESSAGE,
                            null,
                            options,
                            options[2]);
                    
                    switch (choice) {
                        case 0: // 修改
                            showEditStudentDialog(id, model);
                            break;
                        case 1: // 删除
                            deleteStudent(id, studentId, model);
                            break;
                    }
                }
            }
        });

        // 加载学生数据
        loadStudentData(model);

        // 添加事件监听
        addButton.addActionListener(e -> showAddStudentDialog(model));
        importButton.addActionListener(e -> importStudents(model));
        exportButton.addActionListener(e -> exportStudents(table));

        panel.add(toolBar, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private void loadStudentData(DefaultTableModel model) {
        model.setRowCount(0);
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                     "SELECT s.*, u.name, " +
                     "(SELECT u2.name " +
                     " FROM users u2 " +
                     " JOIN students s2 ON u2.id = s2.id " +
                     " WHERE s2.class_name = s.class_name " +
                     " AND u2.role = 2 " +
                     " LIMIT 1) as monitor, " +
                     "(SELECT u3.name " +
                     " FROM users u3 " +
                     " JOIN class_teacher ct ON u3.id = ct.teacher_id " +
                     " WHERE ct.class_name = s.class_name " +
                     " AND ct.role = 3 " +
                     " LIMIT 1) as head_teacher, " +
                     "(SELECT u4.name " +
                     " FROM users u4 " +
                     " JOIN class_teacher ct ON u4.id = ct.teacher_id " +
                     " WHERE ct.class_name = s.class_name " +
                     " AND ct.role = 4 " +
                     " LIMIT 1) as counselor " +
                     "FROM students s " +
                     "JOIN users u ON s.id = u.id " +
                     "WHERE u.role IN (1, 2) " +  // 包括普通学生和班长
                     "ORDER BY s.student_id")) {
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Vector<Object> row = new Vector<>();
                    row.add(rs.getInt("id"));
                    row.add(rs.getString("student_id"));
                    row.add(rs.getString("name"));
                    row.add(rs.getString("class_name"));
                    row.add(rs.getString("monitor"));
                    row.add(rs.getString("head_teacher"));
                    row.add(rs.getString("counselor"));
                    row.add("操作");
                    model.addRow(row);
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载学生数据失败：" + ex.getMessage(),
                                        "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private boolean validateStudentInfo(String studentId, String name, String className) {
        if (studentId == null || studentId.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "学号不能为空！", "错误", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        if (!studentId.matches("^\\d{8,12}$")) {
            JOptionPane.showMessageDialog(this, "学号格式不正确！应为8-12位数字", "错误", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        if (name == null || name.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "姓名不能为空！", "错误", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        if (name.length() > 20) {
            JOptionPane.showMessageDialog(this, "姓名长度不能超过20个字符！", "错误", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        if (className == null || className.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "班级不能为空！", "错误", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        return true;
    }

    private boolean isStudentIdExists(Connection conn, String studentId, Integer excludeId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM students WHERE student_id = ?";
        if (excludeId != null) {
            sql += " AND id != ?";
        }
        
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, studentId);
            if (excludeId != null) {
                stmt.setInt(2, excludeId);
            }
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    private void showAddStudentDialog(DefaultTableModel model) {
        JPanel panel = new JPanel(new GridLayout(4, 2));
        JTextField studentIdField = new JTextField();
        JTextField nameField = new JTextField();
        JTextField classField = new JTextField();
        JCheckBox isMonitorCheck = new JCheckBox("是否为班长");

        panel.add(new JLabel("学号："));
        panel.add(studentIdField);
        panel.add(new JLabel("姓名："));
        panel.add(nameField);
        panel.add(new JLabel("班级："));
        panel.add(classField);
        panel.add(new JLabel(""));
        panel.add(isMonitorCheck);

        int result = JOptionPane.showConfirmDialog(this, panel, "添加学生",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
                
        if (result == JOptionPane.OK_OPTION) {
            String studentId = studentIdField.getText().trim();
            String name = nameField.getText().trim();
            String className = classField.getText().trim();

            if (!validateStudentInfo(studentId, name, className)) {
                return;
            }

            try (Connection conn = DBUtil.getConnection()) {
                conn.setAutoCommit(false);
                
                // 检查学号是否已存在
                if (isStudentIdExists(conn, studentId, null)) {
                    JOptionPane.showMessageDialog(this, "该学号已存在！", "错误", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                // 插入用户记录
                try (PreparedStatement stmt = conn.prepareStatement(
                        "INSERT INTO users (username, password, name, role) VALUES (?, ?, ?, ?)",
                        Statement.RETURN_GENERATED_KEYS)) {
                    
                    stmt.setString(1, studentId);
                    stmt.setString(2, "123456"); // 默认密码
                    stmt.setString(3, name);
                    stmt.setInt(4, isMonitorCheck.isSelected() ? 2 : 1);
                    
                    stmt.executeUpdate();
                    
                    // 获取新插入的学生ID
                    try (ResultSet rs = stmt.getGeneratedKeys()) {
                        if (rs.next()) {
                            int newStudentId = rs.getInt(1);
                            
                            // 插入学生记录
                            try (PreparedStatement sStmt = conn.prepareStatement(
                                    "INSERT INTO students (id, student_id, class_name) VALUES (?, ?, ?)")) {
                                
                                sStmt.setInt(1, newStudentId);
                                sStmt.setString(2, studentId);
                                sStmt.setString(3, className);
                                sStmt.executeUpdate();
                            }
                        }
                    }
                }
                
                conn.commit();
                loadStudentData(model);
                JOptionPane.showMessageDialog(this, "添加成功！\n初始密码为：123456", "提示", JOptionPane.INFORMATION_MESSAGE);
                
            } catch (SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "添加失败：" + ex.getMessage(),
                                            "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void importStudents(DefaultTableModel model) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("CSV文件", "csv"));
        
        if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            try (BufferedReader reader = new BufferedReader(new FileReader(fileChooser.getSelectedFile()))) {
                String line;
                Connection conn = DBUtil.getConnection();
                conn.setAutoCommit(false);
                
                int successCount = 0;
                int failCount = 0;
                StringBuilder errorMsg = new StringBuilder();
                
                // 跳过表头
                reader.readLine();
                
                while ((line = reader.readLine()) != null) {
                    String[] data = line.split(",");
                    if (data.length >= 3) {
                        String studentId = data[0].trim();
                        String name = data[1].trim();
                        String className = data[2].trim();
                        boolean isMonitor = data.length > 3 && "是".equals(data[3].trim());
                        
                        try {
                            // 验证数据
                            if (!validateStudentInfo(studentId, name, className)) {
                                failCount++;
                                errorMsg.append("行数据验证失败：").append(line).append("\n");
                                continue;
                            }
                            
                            // 检查学号是否已存在
                            if (isStudentIdExists(conn, studentId, null)) {
                                failCount++;
                                errorMsg.append("学号已存在：").append(studentId).append("\n");
                                continue;
                            }
                            
                            // 插入用户记录
                            PreparedStatement stmt = conn.prepareStatement(
                                    "INSERT INTO users (username, password, name, role) VALUES (?, ?, ?, ?)",
                                    Statement.RETURN_GENERATED_KEYS);
                            
                            stmt.setString(1, studentId);
                            stmt.setString(2, "123456"); // 默认密码
                            stmt.setString(3, name);
                            stmt.setInt(4, isMonitor ? 2 : 1);
                            
                            stmt.executeUpdate();
                            
                            // 获取新插入的学生ID
                            ResultSet rs = stmt.getGeneratedKeys();
                            if (rs.next()) {
                                int newStudentId = rs.getInt(1);
                                
                                // 插入学生记录
                                PreparedStatement sStmt = conn.prepareStatement(
                                        "INSERT INTO students (id, student_id, class_name) VALUES (?, ?, ?)");
                                
                                sStmt.setInt(1, newStudentId);
                                sStmt.setString(2, studentId);
                                sStmt.setString(3, className);
                                sStmt.executeUpdate();
                                
                                successCount++;
                            }
                        } catch (SQLException ex) {
                            failCount++;
                            errorMsg.append("数据导入失败：").append(line).append(" - ").append(ex.getMessage()).append("\n");
                        }
                    } else {
                        failCount++;
                        errorMsg.append("数据格式错误：").append(line).append("\n");
                    }
                }
                
                conn.commit();
                loadStudentData(model);
                
                // 显示导入结果
                StringBuilder resultMsg = new StringBuilder();
                resultMsg.append("导入完成！\n");
                resultMsg.append("成功：").append(successCount).append("条\n");
                resultMsg.append("失败：").append(failCount).append("条\n");
                if (failCount > 0) {
                    resultMsg.append("\n失败详情：\n").append(errorMsg);
                }
                
                JTextArea textArea = new JTextArea(resultMsg.toString());
                textArea.setEditable(false);
                JScrollPane scrollPane = new JScrollPane(textArea);
                scrollPane.setPreferredSize(new Dimension(400, 300));
                
                JOptionPane.showMessageDialog(this, scrollPane, "导入结果",
                        failCount > 0 ? JOptionPane.WARNING_MESSAGE : JOptionPane.INFORMATION_MESSAGE);
                
            } catch (IOException | SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "导入失败：" + ex.getMessage(),
                                            "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void exportStudents(JTable table) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setSelectedFile(new File("学生信息.csv"));
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("CSV文件", "csv"));
        
        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            // 确保文件扩展名为.csv
            if (!file.getName().toLowerCase().endsWith(".csv")) {
                file = new File(file.getPath() + ".csv");
            }
            
            try (FileWriter writer = new FileWriter(file)) {
                // 写入表头
                writer.append("学号,姓名,班级,是否班长,班主任,辅导员\n");
                
                // 写入数据
                for (int i = 0; i < table.getRowCount(); i++) {
                    writer.append(table.getValueAt(i, 1).toString()).append(","); // 学号
                    writer.append(table.getValueAt(i, 2).toString()).append(","); // 姓名
                    writer.append(table.getValueAt(i, 3).toString()).append(","); // 班级
                    writer.append(table.getValueAt(i, 4) != null ? "是" : "否").append(","); // 是否班长
                    writer.append(table.getValueAt(i, 5) != null ? table.getValueAt(i, 5).toString() : "").append(","); // 班主任
                    writer.append(table.getValueAt(i, 6) != null ? table.getValueAt(i, 6).toString() : ""); // 辅导员
                    writer.append("\n");
                }
                
                JOptionPane.showMessageDialog(this, "导出成功！\n文件保存在：" + file.getPath());
                
            } catch (IOException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "导出失败：" + ex.getMessage(),
                                            "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showEditStudentDialog(int studentId, DefaultTableModel model) {
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                     "SELECT s.*, u.name, u.username, u.role " +
                     "FROM students s " +
                     "JOIN users u ON s.id = u.id " +
                     "WHERE s.id = ?")) {
            
            stmt.setInt(1, studentId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                JPanel panel = new JPanel(new GridLayout(6, 2));
                JTextField studentIdField = new JTextField(rs.getString("student_id"));
                JTextField nameField = new JTextField(rs.getString("name"));
                JPasswordField passwordField = new JPasswordField();
                JTextField classField = new JTextField(rs.getString("class_name"));
                JCheckBox isMonitorCheck = new JCheckBox("是否为班长", rs.getInt("role") == 2);

                panel.add(new JLabel("学号："));
                panel.add(studentIdField);
                panel.add(new JLabel("姓名："));
                panel.add(nameField);
                panel.add(new JLabel("新密码："));
                panel.add(passwordField);
                panel.add(new JLabel("班级："));
                panel.add(classField);
                panel.add(new JLabel(""));
                panel.add(isMonitorCheck);

                int result = JOptionPane.showConfirmDialog(this, panel, "修改学生信息",
                        JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
                        
                if (result == JOptionPane.OK_OPTION) {
                    String newStudentId = studentIdField.getText().trim();
                    String newName = nameField.getText().trim();
                    String newClassName = classField.getText().trim();

                    if (!validateStudentInfo(newStudentId, newName, newClassName)) {
                        return;
                    }

                    conn.setAutoCommit(false);
                    try {
                        // 检查新学号是否与其他学生重复
                        if (!newStudentId.equals(rs.getString("student_id")) && 
                            isStudentIdExists(conn, newStudentId, studentId)) {
                            JOptionPane.showMessageDialog(this, "该学号已存在！", "错误", JOptionPane.ERROR_MESSAGE);
                            return;
                        }

                        // 更新用户信息
                        String updateUserSql = "UPDATE users SET name = ?, role = ?";
                        if (passwordField.getPassword().length > 0) {
                            updateUserSql += ", password = ?";
                        }
                        updateUserSql += " WHERE id = ?";
                        
                        PreparedStatement updateUserStmt = conn.prepareStatement(updateUserSql);
                        int paramIndex = 1;
                        updateUserStmt.setString(paramIndex++, newName);
                        updateUserStmt.setInt(paramIndex++, isMonitorCheck.isSelected() ? 2 : 1);
                        
                        if (passwordField.getPassword().length > 0) {
                            updateUserStmt.setString(paramIndex++, new String(passwordField.getPassword()));
                        }
                        updateUserStmt.setInt(paramIndex, studentId);
                        updateUserStmt.executeUpdate();

                        // 更新学生信息
                        PreparedStatement updateStudentStmt = conn.prepareStatement(
                                "UPDATE students SET student_id = ?, class_name = ? WHERE id = ?");
                        updateStudentStmt.setString(1, newStudentId);
                        updateStudentStmt.setString(2, newClassName);
                        updateStudentStmt.setInt(3, studentId);
                        updateStudentStmt.executeUpdate();

                        conn.commit();
                        loadStudentData(model);
                        JOptionPane.showMessageDialog(this, "修改成功！");
                        
                    } catch (SQLException ex) {
                        conn.rollback();
                        ex.printStackTrace();
                        JOptionPane.showMessageDialog(this, "修改失败：" + ex.getMessage(),
                                                    "错误", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "获取学生信息失败：" + ex.getMessage(),
                                        "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteStudent(int studentId, String studentNumber, DefaultTableModel model) {
        int confirm = JOptionPane.showConfirmDialog(this,
                "确定要删除学生 " + studentNumber + " 吗？\n删除后将无法恢复！",
                "确认删除",
                JOptionPane.YES_NO_OPTION);
                
        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = DBUtil.getConnection()) {
                conn.setAutoCommit(false);
                try {
                    // 删除评分记录
                    PreparedStatement deleteScoreStmt = conn.prepareStatement(
                            "DELETE FROM score_records WHERE student_id = ?");
                    deleteScoreStmt.setInt(1, studentId);
                    deleteScoreStmt.executeUpdate();

                    // 删除学生记录
                    PreparedStatement deleteStudentStmt = conn.prepareStatement(
                            "DELETE FROM students WHERE id = ?");
                    deleteStudentStmt.setInt(1, studentId);
                    deleteStudentStmt.executeUpdate();

                    // 删除用户记录
                    PreparedStatement deleteUserStmt = conn.prepareStatement(
                            "DELETE FROM users WHERE id = ?");
                    deleteUserStmt.setInt(1, studentId);
                    deleteUserStmt.executeUpdate();

                    conn.commit();
                    loadStudentData(model);
                    JOptionPane.showMessageDialog(this, "删除成功！");
                    
                } catch (SQLException ex) {
                    conn.rollback();
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(this, "删除失败：" + ex.getMessage(),
                                                "错误", JOptionPane.ERROR_MESSAGE);
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "删除失败：" + ex.getMessage(),
                                            "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

} 