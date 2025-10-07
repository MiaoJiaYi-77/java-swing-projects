package main.java.ui;

import main.java.utils.DatabaseUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellEditor;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.sql.*;

public class StudentManagementPanel extends JPanel {
    private DefaultTableModel model;
    private JTable table;

    public StudentManagementPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // 创建工具栏
        JPanel toolBar = createToolBar();
        add(toolBar, BorderLayout.NORTH);
        
        // 创建表格
        createTable();
        
        // 创建带滚动条的表格面板
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(Color.WHITE);
        add(scrollPane, BorderLayout.CENTER);
    }

    private JPanel createToolBar() {
        JPanel toolBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        toolBar.setBackground(Color.WHITE);
        toolBar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(230, 230, 230)),
            BorderFactory.createEmptyBorder(5, 0, 10, 0)
        ));

        // 创建按钮
        JButton addButton = createStyledButton("添加学生", null);
        JButton importButton = createStyledButton("导入", null);
        JButton exportButton = createStyledButton("导出", null);
        JButton assignButton = createStyledButton("分配角色", null);

        // 添加学生按钮事件
        addButton.addActionListener(e -> showAddStudentDialog());

        // 导入按钮事件
        importButton.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                importStudentData(fileChooser.getSelectedFile().getPath());
                loadStudentData();
            }
        });

        // 导出按钮事件
        exportButton.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                exportStudentData(fileChooser.getSelectedFile().getPath());
            }
        });

        // 分配角色按钮事件
        assignButton.addActionListener(e -> {
            int selectedRow = table.getSelectedRow();
            if (selectedRow >= 0) {
                int userId = (int) table.getValueAt(selectedRow, 0);
                showAssignRoleDialog(userId);
            } else {
                JOptionPane.showMessageDialog(this, "请选择要分配角色的学生！");
            }
        });

        toolBar.add(addButton);
        toolBar.add(importButton);
        toolBar.add(exportButton);
        toolBar.add(assignButton);

        return toolBar;
    }

    private void createTable() {
        model = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 6;
            }
        };

        model.addColumn("ID");
        model.addColumn("学号");
        model.addColumn("姓名");
        model.addColumn("班级");
        model.addColumn("邮箱");
        model.addColumn("电话");
        model.addColumn("操作");

        table = new JTable(model);
        table.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        table.setRowHeight(35);
        table.setShowGrid(true);
        table.setGridColor(new Color(230, 230, 230));
        table.getTableHeader().setFont(new Font("微软雅黑", Font.BOLD, 12));
        table.getTableHeader().setBackground(new Color(245, 245, 245));
        table.getTableHeader().setForeground(new Color(51, 51, 51));
        table.setSelectionBackground(new Color(232, 242, 254));
        table.setSelectionForeground(new Color(51, 51, 51));

        // 设置表格列宽
        table.getColumnModel().getColumn(0).setPreferredWidth(50);
        table.getColumnModel().getColumn(1).setPreferredWidth(100);
        table.getColumnModel().getColumn(2).setPreferredWidth(100);
        table.getColumnModel().getColumn(3).setPreferredWidth(100);
        table.getColumnModel().getColumn(4).setPreferredWidth(150);
        table.getColumnModel().getColumn(5).setPreferredWidth(120);
        table.getColumnModel().getColumn(6).setPreferredWidth(100);

        // 设置操作列的渲染和事件处理
        table.getColumn("操作").setCellRenderer(new StudentButtonRenderer());
        table.getColumn("操作").setCellEditor(new StudentButtonEditor(table));

        loadStudentData();
    }

    private JButton createStyledButton(String text, String iconPath) {
        JButton button = new JButton(text);
        button.setFont(new Font("微软雅黑", Font.BOLD, 14));
        button.setForeground(Color.WHITE);
        button.setBackground(new Color(51, 122, 183));  // 蓝色主题
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setPreferredSize(new Dimension(100, 35));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(40, 96, 144));  // 深蓝色
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(51, 122, 183));  // 恢复原色
            }
        });
        
        return button;
    }

    public void loadStudentData() {
        model.setRowCount(0);
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                 "SELECT u.user_id, u.student_id, u.real_name, c.class_name, u.email, u.phone " +
                 "FROM users u " +
                 "JOIN user_roles ur ON u.user_id = ur.user_id " +
                 "JOIN roles r ON ur.role_id = r.role_id " +
                 "LEFT JOIN classes c ON u.class_id = c.class_id " +
                 "WHERE r.role_name = 'student'")) {
            
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("user_id"),
                    rs.getString("student_id"),
                    rs.getString("real_name"),
                    rs.getString("class_name"),
                    rs.getString("email"),
                    rs.getString("phone"),
                    "删除"
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载学生数据失败：" + e.getMessage());
        }
    }

    private void loadClasses(JComboBox<String> classCombo) {
        try (Connection conn = DatabaseUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT class_name FROM classes")) {
            
            while (rs.next()) {
                classCombo.addItem(rs.getString("class_name"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载班级数据失败：" + e.getMessage());
        }
    }

    private void showAddStudentDialog() {
        JDialog dialog = new JDialog((Frame)SwingUtilities.getWindowAncestor(this), "添加学生", true);
        dialog.setSize(400, 400);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // 学号
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("学号:"), gbc);
        JTextField studentIdField = new JTextField(20);
        gbc.gridx = 1;
        panel.add(studentIdField, gbc);

        // 用户名
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("用户名:"), gbc);
        JTextField usernameField = new JTextField(20);
        gbc.gridx = 1;
        panel.add(usernameField, gbc);

        // 真实姓名
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("真实姓名:"), gbc);
        JTextField realNameField = new JTextField(20);
        gbc.gridx = 1;
        panel.add(realNameField, gbc);

        // 班级
        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(new JLabel("班级:"), gbc);
        JComboBox<String> classCombo = new JComboBox<>();
        loadClasses(classCombo);
        gbc.gridx = 1;
        panel.add(classCombo, gbc);

        // 邮箱
        gbc.gridx = 0; gbc.gridy = 4;
        panel.add(new JLabel("邮箱:"), gbc);
        JTextField emailField = new JTextField(20);
        gbc.gridx = 1;
        panel.add(emailField, gbc);

        // 电话
        gbc.gridx = 0; gbc.gridy = 5;
        panel.add(new JLabel("电话:"), gbc);
        JTextField phoneField = new JTextField(20);
        gbc.gridx = 1;
        panel.add(phoneField, gbc);

        // 确认按钮
        JButton confirmButton = new JButton("确认");
        gbc.gridx = 1; gbc.gridy = 6;
        panel.add(confirmButton, gbc);

        confirmButton.addActionListener(e -> {
            try {
                addStudent(
                    studentIdField.getText(),
                    usernameField.getText(),
                    realNameField.getText(),
                    (String) classCombo.getSelectedItem(),
                    emailField.getText(),
                    phoneField.getText()
                );
                dialog.dispose();
                loadStudentData();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(dialog, "添加学生失败：" + ex.getMessage());
            }
        });

        dialog.add(panel);
        dialog.setVisible(true);
    }

    private void addStudent(String studentId, String username, String realName, String className, String email, String phone) throws SQLException {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseUtil.getConnection();
            conn.setAutoCommit(false);

            // 获取班级ID
            int classId = 0;
            String classQuery = "SELECT class_id FROM classes WHERE class_name = ?";
            stmt = conn.prepareStatement(classQuery);
            stmt.setString(1, className);
            rs = stmt.executeQuery();
            if (rs.next()) {
                classId = rs.getInt("class_id");
            }

            // 插入用户信息
            String insertUser = "INSERT INTO users (username, password, real_name, student_id, class_id, email, phone) VALUES (?, ?, ?, ?, ?, ?, ?)";
            stmt = conn.prepareStatement(insertUser, Statement.RETURN_GENERATED_KEYS);
            stmt.setString(1, username);
            stmt.setString(2, "123456"); // 初始密码
            stmt.setString(3, realName);
            stmt.setString(4, studentId);
            stmt.setInt(5, classId);
            stmt.setString(6, email);
            stmt.setString(7, phone);
            stmt.executeUpdate();

            // 获取新插入用户的ID
            rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                int userId = rs.getInt(1);
                
                // 分配学生角色
                String insertRole = "INSERT INTO user_roles (user_id, role_id) SELECT ?, role_id FROM roles WHERE role_name = 'student'";
                stmt = conn.prepareStatement(insertRole);
                stmt.setInt(1, userId);
                stmt.executeUpdate();
            }

            conn.commit();
            JOptionPane.showMessageDialog(this, "学生添加成功！\n学号：" + studentId + "\n初始密码：123456");
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            throw e;
        } finally {
            DatabaseUtil.closeResources(conn, stmt, rs);
        }
    }

    private void showEditStudentDialog(int userId) {
        JDialog dialog = new JDialog((Frame)SwingUtilities.getWindowAncestor(this), "编辑学生", true);
        dialog.setSize(400, 400);
        dialog.setLocationRelativeTo(this);
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // 查询学生信息
        String username = "", realName = "", email = "", phone = "", studentId = "", className = "";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                "SELECT u.username, u.real_name, u.email, u.phone, u.student_id, c.class_name FROM users u " +
                "LEFT JOIN classes c ON u.class_id = c.class_id WHERE u.user_id = ? LIMIT 1")) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                username = rs.getString("username");
                realName = rs.getString("real_name");
                email = rs.getString("email");
                phone = rs.getString("phone");
                studentId = rs.getString("student_id");
                className = rs.getString("class_name");
            }
        } catch (SQLException e) { e.printStackTrace(); }

        // 学号
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("学号:"), gbc);
        JTextField studentIdField = new JTextField(studentId, 20);
        gbc.gridx = 1;
        panel.add(studentIdField, gbc);

        // 用户名
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("用户名:"), gbc);
        JTextField usernameField = new JTextField(username, 20);
        gbc.gridx = 1;
        panel.add(usernameField, gbc);

        // 真实姓名
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("真实姓名:"), gbc);
        JTextField realNameField = new JTextField(realName, 20);
        gbc.gridx = 1;
        panel.add(realNameField, gbc);

        // 班级
        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(new JLabel("班级:"), gbc);
        JComboBox<String> classCombo = new JComboBox<>();
        loadClasses(classCombo);
        classCombo.setSelectedItem(className);
        gbc.gridx = 1;
        panel.add(classCombo, gbc);

        // 邮箱
        gbc.gridx = 0; gbc.gridy = 4;
        panel.add(new JLabel("邮箱:"), gbc);
        JTextField emailField = new JTextField(email, 20);
        gbc.gridx = 1;
        panel.add(emailField, gbc);

        // 电话
        gbc.gridx = 0; gbc.gridy = 5;
        panel.add(new JLabel("电话:"), gbc);
        JTextField phoneField = new JTextField(phone, 20);
        gbc.gridx = 1;
        panel.add(phoneField, gbc);

        // 确认按钮
        JButton confirmButton = new JButton("保存");
        gbc.gridx = 1; gbc.gridy = 6;
        panel.add(confirmButton, gbc);

        confirmButton.addActionListener(e -> {
            try {
                updateStudent(userId, studentIdField.getText(), usernameField.getText(), realNameField.getText(),
                    (String) classCombo.getSelectedItem(), emailField.getText(), phoneField.getText());
                dialog.dispose();
                loadStudentData();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(dialog, "保存失败：" + ex.getMessage());
            }
        });

        dialog.add(panel);
        dialog.setVisible(true);
    }

    private void deleteStudent(int userId) throws SQLException {
        Connection conn = null;
        PreparedStatement stmt = null;
        try {
            conn = DatabaseUtil.getConnection();
            conn.setAutoCommit(false);

            // 先删除user_roles表中的关联
            stmt = conn.prepareStatement("DELETE FROM user_roles WHERE user_id = ?");
            stmt.setInt(1, userId);
            stmt.executeUpdate();

            // 再删除users表中的用户
            stmt = conn.prepareStatement("DELETE FROM users WHERE user_id = ?");
            stmt.setInt(1, userId);
            stmt.executeUpdate();

            conn.commit();
        } catch (SQLException e) {
            if (conn != null) conn.rollback();
            throw e;
        } finally {
            DatabaseUtil.closeResources(conn, stmt, null);
        }
    }

    private void updateStudent(int userId, String studentId, String username, String realName, String className, String email, String phone) throws SQLException {
        try (Connection conn = DatabaseUtil.getConnection()) {
            // 获取班级ID
            int classId = 0;
            PreparedStatement stmt = conn.prepareStatement("SELECT class_id FROM classes WHERE class_name = ?");
            stmt.setString(1, className);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) classId = rs.getInt("class_id");

            // 更新用户表
            stmt = conn.prepareStatement(
                "UPDATE users SET student_id=?, username=?, real_name=?, class_id=?, email=?, phone=? WHERE user_id=?");
            stmt.setString(1, studentId);
            stmt.setString(2, username);
            stmt.setString(3, realName);
            stmt.setInt(4, classId);
            stmt.setString(5, email);
            stmt.setString(6, phone);
            stmt.setInt(7, userId);
            stmt.executeUpdate();
        }
    }

    private void showAssignRoleDialog(int userId) {
        JDialog dialog = new JDialog((Frame)SwingUtilities.getWindowAncestor(this), "分配角色", true);
        dialog.setSize(300, 200);
        dialog.setLocationRelativeTo(this);
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // 角色选择
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("选择角色:"), gbc);
        String[] roles = {"班长", "班主任", "辅导员"};
        JComboBox<String> roleCombo = new JComboBox<>(roles);
        gbc.gridx = 1;
        panel.add(roleCombo, gbc);

        // 确认按钮
        JButton confirmButton = new JButton("确认");
        gbc.gridx = 1; gbc.gridy = 1;
        panel.add(confirmButton, gbc);

        confirmButton.addActionListener(e -> {
            try {
                String roleName = "monitor";
                if (roleCombo.getSelectedItem().equals("班主任")) roleName = "teacher";
                if (roleCombo.getSelectedItem().equals("辅导员")) roleName = "counselor";
                assignRole(userId, roleName);
                dialog.dispose();
                JOptionPane.showMessageDialog(this, "角色分配成功！");
                loadStudentData();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(dialog, "角色分配失败：" + ex.getMessage());
            }
        });

        dialog.add(panel);
        dialog.setVisible(true);
    }

    private void assignRole(int userId, String roleName) throws SQLException {
        Connection conn = null;
        PreparedStatement stmt = null;
        
        try {
            conn = DatabaseUtil.getConnection();
            conn.setAutoCommit(false);

            // 先删除已有的monitor/teacher/counselor角色
            stmt = conn.prepareStatement(
                "DELETE FROM user_roles WHERE user_id = ? AND role_id IN " +
                "(SELECT role_id FROM roles WHERE role_name IN ('monitor', 'teacher', 'counselor'))");
            stmt.setInt(1, userId);
            stmt.executeUpdate();

            // 添加新角色
            stmt = conn.prepareStatement(
                "INSERT INTO user_roles (user_id, role_id) " +
                "SELECT ?, role_id FROM roles WHERE role_name = ?");
            stmt.setInt(1, userId);
            stmt.setString(2, roleName);
            stmt.executeUpdate();

            conn.commit();
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            if (stmt != null) {
                try {
                    stmt.close();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
        }
    }

    private void importStudentData(String filePath) {
        // TODO: 实现从Excel或CSV文件导入学生数据
        JOptionPane.showMessageDialog(this, "导入功能待实现");
    }

    private void exportStudentData(String filePath) {
        try (Connection conn = DatabaseUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(
                 "SELECT u.student_id, u.real_name, c.class_name, u.email, u.phone " +
                 "FROM users u " +
                 "JOIN user_roles ur ON u.user_id = ur.user_id " +
                 "JOIN roles r ON ur.role_id = r.role_id " +
                 "LEFT JOIN classes c ON u.class_id = c.class_id " +
                 "WHERE r.role_name = 'student'")) {

            StringBuilder content = new StringBuilder();
            content.append("学号\t姓名\t班级\t邮箱\t电话\n");

            while (rs.next()) {
                content.append(rs.getString("student_id")).append("\t")
                      .append(rs.getString("real_name")).append("\t")
                      .append(rs.getString("class_name")).append("\t")
                      .append(rs.getString("email")).append("\t")
                      .append(rs.getString("phone")).append("\n");
            }

            java.nio.file.Files.write(
                java.nio.file.Paths.get(filePath),
                content.toString().getBytes()
            );

            JOptionPane.showMessageDialog(this, "导出成功！");
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "导出失败：" + e.getMessage());
        }
    }

    // 学生表格按钮渲染器
    class StudentButtonRenderer extends JPanel implements TableCellRenderer {
        private JButton editButton;
        private JButton deleteButton;

        public StudentButtonRenderer() {
            setLayout(new GridLayout(1, 2, 10, 0)); // 横向排列两个按钮，间距10
            editButton = createTableButton("编辑", new Color(51, 122, 183));  // 蓝色
            deleteButton = createTableButton("删除", new Color(217, 83, 79));  // 红色
            add(editButton);
            add(deleteButton);
            setOpaque(true);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            setBackground(isSelected ? table.getSelectionBackground() : table.getBackground());
            return this;
        }
    }

    // 学生表格按钮编辑器
    class StudentButtonEditor extends AbstractCellEditor implements TableCellEditor {
        private JPanel panel;
        private JButton editButton;
        private JButton deleteButton;
        private JTable table;
        private int clickedRow;

        public StudentButtonEditor(JTable table) {
            this.table = table;
            panel = new JPanel(new GridLayout(1, 2, 10, 0)); // 横向排列两个按钮，间距10
            
            editButton = createTableButton("编辑", new Color(51, 122, 183));  // 蓝色
            deleteButton = createTableButton("删除", new Color(217, 83, 79));  // 红色
            
            editButton.addActionListener(e -> {
                int userId = (int) table.getModel().getValueAt(clickedRow, 0);
                showEditStudentDialog(userId);
                fireEditingStopped();
            });
            
            deleteButton.addActionListener(e -> {
                int userId = (int) table.getModel().getValueAt(clickedRow, 0);
                int confirm = JOptionPane.showConfirmDialog(null,
                    "确定要删除该学生吗？", "确认", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    try {
                        // 先结束编辑状态，避免刷新表格时越界
                        fireEditingStopped();
                        // 再删除数据并刷新
                        deleteStudent(userId);
                        loadStudentData();
                    } catch (SQLException ex) {
                        JOptionPane.showMessageDialog(null, "删除失败：" + ex.getMessage());
                    }
                } else {
                    fireEditingStopped();
                }
            });
            
            panel.add(editButton);
            panel.add(deleteButton);
            panel.setOpaque(true);
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value,
                boolean isSelected, int row, int column) {
            clickedRow = row;
            panel.setBackground(table.getSelectionBackground());
            return panel;
        }

        @Override
        public Object getCellEditorValue() {
            return "";
        }
    }

    private JButton createTableButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("微软雅黑", Font.BOLD, 14));
        button.setForeground(Color.WHITE);
        button.setBackground(color);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setPreferredSize(new Dimension(80, 30));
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
} 