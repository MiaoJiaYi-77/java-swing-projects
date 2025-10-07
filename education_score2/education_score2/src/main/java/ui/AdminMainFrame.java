package main.java.ui;

import main.java.db.DButil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellEditor;
import javax.swing.table.TableCellRenderer;

import java.awt.*;
import java.sql.*;
import java.util.List;


public class AdminMainFrame extends JFrame {
    private final String username;
    private JPanel contentPanel;

    public AdminMainFrame(String username) {
        this.username = username;
        setTitle("软件学院德育评分系统 - 管理员界面");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel navPanel = new JPanel();
        navPanel.setLayout(new BoxLayout(navPanel, BoxLayout.Y_AXIS));
        navPanel.setBackground(new Color(51, 51, 51));
        navPanel.setPreferredSize(new Dimension(200, 0));
        navPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));

        JLabel welcomeLabel = new JLabel("欢迎, " + username);
        welcomeLabel.setForeground(Color.WHITE);
        welcomeLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));
        welcomeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        welcomeLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        navPanel.add(welcomeLabel);

        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(Color.WHITE);

        String[] navItems = {"学生管理", "教师管理", "班级管理", "评分标准管理"};
        JPanel[] panels = {
            createStudentPanel(),
            createTeacherPanel(),
            createClassPanel(),
            createScoreStandardPanel()
        };
        final int[] currentPanel = {0};
        for (int i = 0; i < navItems.length; i++) {
            int idx = i;
            JButton navButton = new JButton(navItems[i]);
            navButton.setFont(new Font("微软雅黑", Font.PLAIN, 14));
            navButton.setForeground(Color.WHITE);
            navButton.setBackground(new Color(51, 51, 51));
            navButton.setBorderPainted(false);
            navButton.setFocusPainted(false);
            navButton.setAlignmentX(Component.CENTER_ALIGNMENT);
            navButton.setMaximumSize(new Dimension(180, 40));
            navButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
            navButton.addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseEntered(java.awt.event.MouseEvent evt) {
                    navButton.setBackground(new Color(70, 70, 70));
                }
                public void mouseExited(java.awt.event.MouseEvent evt) {
                    navButton.setBackground(new Color(51, 51, 51));
                }
            });
            navButton.addActionListener(e -> {
                contentPanel.removeAll();
                contentPanel.add(panels[idx], BorderLayout.CENTER);
                contentPanel.revalidate();
                contentPanel.repaint();
                currentPanel[0] = idx;
            });
            navPanel.add(navButton);
            navPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        }

        JButton logoutButton = new JButton("退出登录");
        logoutButton.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        logoutButton.setForeground(Color.WHITE);
        logoutButton.setBackground(new Color(51, 51, 51));
        logoutButton.setBorderPainted(false);
        logoutButton.setFocusPainted(false);
        logoutButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        logoutButton.setMaximumSize(new Dimension(180, 40));
        logoutButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        logoutButton.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(
                this,
                "确定要退出登录吗？",
                "确认",
                JOptionPane.YES_NO_OPTION
            );
            if (confirm == JOptionPane.YES_OPTION) {
                this.dispose();
                new LoginFrame().setVisible(true);
            }
        });
        logoutButton.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                logoutButton.setBackground(new Color(70, 70, 70));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                logoutButton.setBackground(new Color(51, 51, 51));
            }
        });
        navPanel.add(Box.createVerticalGlue());
        navPanel.add(logoutButton);

        contentPanel.add(panels[0], BorderLayout.CENTER);

        mainPanel.add(navPanel, BorderLayout.WEST);
        mainPanel.add(contentPanel, BorderLayout.CENTER);
        add(mainPanel);
    }

    private JPanel createTeacherPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // 创建工具栏
        JPanel toolBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        toolBar.setBackground(Color.WHITE);
        toolBar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(230, 230, 230)),
            BorderFactory.createEmptyBorder(5, 0, 10, 0)
        ));

        // 创建按钮
        JButton addButton = createStyledButton("添加教师", null);
        JButton importButton = createStyledButton("导入", null);
        JButton exportButton = createStyledButton("导出", null);

        toolBar.add(addButton);
        toolBar.add(importButton);
        toolBar.add(exportButton);

        // 创建表格
        DefaultTableModel model = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 6;
            }
        };

        model.addColumn("ID");
        model.addColumn("用户名");
        model.addColumn("真实姓名");
        model.addColumn("角色");
        model.addColumn("邮箱");
        model.addColumn("电话");
        model.addColumn("操作");

        JTable table = new JTable(model);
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
        table.getColumnModel().getColumn(3).setPreferredWidth(80);
        table.getColumnModel().getColumn(4).setPreferredWidth(150);
        table.getColumnModel().getColumn(5).setPreferredWidth(120);
        table.getColumnModel().getColumn(6).setPreferredWidth(100);

        loadTeacherData(model);

        // 设置操作列的渲染和事件处理
        table.getColumn("操作").setCellRenderer(new TeacherButtonRenderer());
        table.getColumn("操作").setCellEditor(new TeacherButtonEditor(table));

        // 添加教师按钮事件
        addButton.addActionListener(e -> showAddTeacherDialog());

        // 导入按钮事件
        importButton.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                importTeacherData(fileChooser.getSelectedFile().getPath());
                loadTeacherData(model);
            }
        });

        // 导出按钮事件
        exportButton.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                exportTeacherData(fileChooser.getSelectedFile().getPath());
            }
        });

        panel.add(toolBar, BorderLayout.NORTH);
        
        // 创建带滚动条的表格面板
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(Color.WHITE);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    // 创建统一风格的按钮
    private JButton createStyledButton(String text, String iconPath) {
        JButton button = new JButton(text);
        button.setFont(new Font("微软雅黑", Font.BOLD, 14));
        button.setForeground(Color.WHITE);
        button.setBackground(new Color(51, 122, 183));  // 蓝色主题
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setPreferredSize(new Dimension(100, 35));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // 添加鼠标悬停效果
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

    // 创建表格中的按钮
    private JButton createTableButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("微软雅黑", Font.BOLD, 14));
        button.setForeground(Color.WHITE);
        button.setBackground(color);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setPreferredSize(new Dimension(80, 30));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // 添加鼠标悬停效果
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

    private void loadTeacherData(DefaultTableModel model) {
        model.setRowCount(0);
        
        try (Connection conn = DButil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                 "SELECT u.user_id, u.username, u.real_name, r.role_name, u.email, u.phone " +
                 "FROM users u " +
                 "JOIN user_roles ur ON u.user_id = ur.user_id " +
                 "JOIN roles r ON ur.role_id = r.role_id " +
                 "WHERE r.role_name IN ('teacher', 'counselor')")) {
            
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("user_id"),
                    rs.getString("username"),
                    rs.getString("real_name"),
                    rs.getString("role_name"),
                    rs.getString("email"),
                    rs.getString("phone"),
                    "删除"
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载教师数据失败：" + e.getMessage());
        }
    }

    private void showAddTeacherDialog() {
        JDialog dialog = new JDialog(this, "添加教师", true);
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // 用户名
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("用户名:"), gbc);
        
        JTextField usernameField = new JTextField(20);
        gbc.gridx = 1;
        panel.add(usernameField, gbc);

        // 真实姓名
        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(new JLabel("真实姓名:"), gbc);
        
        JTextField realNameField = new JTextField(20);
        gbc.gridx = 1;
        panel.add(realNameField, gbc);

        // 角色
        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(new JLabel("角色:"), gbc);
        
        String[] roles = {"班主任", "辅导员"};
        JComboBox<String> roleCombo = new JComboBox<>(roles);
        gbc.gridx = 1;
        panel.add(roleCombo, gbc);

        // 邮箱
        gbc.gridx = 0;
        gbc.gridy = 3;
        panel.add(new JLabel("邮箱:"), gbc);
        
        JTextField emailField = new JTextField(20);
        gbc.gridx = 1;
        panel.add(emailField, gbc);

        // 电话
        gbc.gridx = 0;
        gbc.gridy = 4;
        panel.add(new JLabel("电话:"), gbc);
        
        JTextField phoneField = new JTextField(20);
        gbc.gridx = 1;
        panel.add(phoneField, gbc);

        // 确认按钮
        JButton confirmButton = new JButton("确认");
        gbc.gridx = 1;
        gbc.gridy = 5;
        panel.add(confirmButton, gbc);

        confirmButton.addActionListener(e -> {
            try {
                addTeacher(
                    usernameField.getText(),
                    realNameField.getText(),
                    roleCombo.getSelectedItem().toString().equals("班主任") ? "teacher" : "counselor",
                    emailField.getText(),
                    phoneField.getText()
                );
                dialog.dispose();
                loadTeacherData((DefaultTableModel) ((JTable) ((JScrollPane) ((JPanel) contentPanel.getComponent(0))
                    .getComponent(1)).getViewport().getView()).getModel());
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(dialog, "添加教师失败：" + ex.getMessage());
            }
        });

        dialog.add(panel);
        dialog.setVisible(true);
    }

    private void addTeacher(String username, String realName, String role, String email, String phone) throws SQLException {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = DButil.getConnection();
            conn.setAutoCommit(false);

            // 插入用户信息
            String insertUser = "INSERT INTO users (username, password, real_name, email, phone) VALUES (?, ?, ?, ?, ?)";
            stmt = conn.prepareStatement(insertUser, Statement.RETURN_GENERATED_KEYS);
            stmt.setString(1, username);
            stmt.setString(2, "123456"); // 初始密码
            stmt.setString(3, realName);
            stmt.setString(4, email);
            stmt.setString(5, phone);
            stmt.executeUpdate();

            // 获取新插入用户的ID
            rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                int userId = rs.getInt(1);
                
                // 分配角色
                String insertRole = "INSERT INTO user_roles (user_id, role_id) SELECT ?, role_id FROM roles WHERE role_name = ?";
                stmt = conn.prepareStatement(insertRole);
                stmt.setInt(1, userId);
                stmt.setString(2, role);
                stmt.executeUpdate();
            }

            conn.commit();
            JOptionPane.showMessageDialog(this, "教师添加成功！\n初始密码：123456");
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
            DButil.closeResources(conn, stmt, rs);
        }
    }

    private void importTeacherData(String filePath) {
        // TODO: 实现从Excel或CSV文件导入教师数据
        JOptionPane.showMessageDialog(this, "导入功能待实现");
    }

    private void exportTeacherData(String filePath) {
        try (Connection conn = DButil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(
                 "SELECT u.username, u.real_name, r.role_name, u.email, u.phone " +
                 "FROM users u " +
                 "JOIN user_roles ur ON u.user_id = ur.user_id " +
                 "JOIN roles r ON ur.role_id = r.role_id " +
                 "WHERE r.role_name IN ('teacher', 'counselor')")) {

            StringBuilder content = new StringBuilder();
            content.append("用户名\t真实姓名\t角色\t邮箱\t电话\n");

            while (rs.next()) {
                content.append(rs.getString("username")).append("\t")
                      .append(rs.getString("real_name")).append("\t")
                      .append(rs.getString("role_name")).append("\t")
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

    private JPanel createStudentPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // 创建工具栏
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

        toolBar.add(addButton);
        toolBar.add(importButton);
        toolBar.add(exportButton);
        toolBar.add(assignButton);

        // 创建表格
        DefaultTableModel model = new DefaultTableModel() {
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

        JTable table = new JTable(model);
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

        loadStudentData(model);

        // 设置操作列的渲染和事件处理
        table.getColumn("操作").setCellRenderer(new StudentButtonRenderer());
        table.getColumn("操作").setCellEditor(new StudentButtonEditor(table));

        // 添加学生按钮事件
        addButton.addActionListener(e -> showAddStudentDialog());

        // 导入按钮事件
        importButton.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                importStudentData(fileChooser.getSelectedFile().getPath());
                loadStudentData(model);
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

        panel.add(toolBar, BorderLayout.NORTH);
        
        // 创建带滚动条的表格面板
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(Color.WHITE);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private void loadStudentData(DefaultTableModel model) {
        model.setRowCount(0);
        
        try (Connection conn = DButil.getConnection();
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

    private void showAddStudentDialog() {
        JDialog dialog = new JDialog(this, "添加学生", true);
        dialog.setSize(400, 400);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // 学号
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("学号:"), gbc);
        
        JTextField studentIdField = new JTextField(20);
        gbc.gridx = 1;
        panel.add(studentIdField, gbc);

        // 用户名
        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(new JLabel("用户名:"), gbc);
        
        JTextField usernameField = new JTextField(20);
        gbc.gridx = 1;
        panel.add(usernameField, gbc);

        // 真实姓名
        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(new JLabel("真实姓名:"), gbc);
        
        JTextField realNameField = new JTextField(20);
        gbc.gridx = 1;
        panel.add(realNameField, gbc);

        // 班级
        gbc.gridx = 0;
        gbc.gridy = 3;
        panel.add(new JLabel("班级:"), gbc);
        
        JComboBox<String> classCombo = new JComboBox<>();
        loadClasses(classCombo);
        gbc.gridx = 1;
        panel.add(classCombo, gbc);

        // 邮箱
        gbc.gridx = 0;
        gbc.gridy = 4;
        panel.add(new JLabel("邮箱:"), gbc);
        
        JTextField emailField = new JTextField(20);
        gbc.gridx = 1;
        panel.add(emailField, gbc);

        // 电话
        gbc.gridx = 0;
        gbc.gridy = 5;
        panel.add(new JLabel("电话:"), gbc);
        
        JTextField phoneField = new JTextField(20);
        gbc.gridx = 1;
        panel.add(phoneField, gbc);

        // 确认按钮
        JButton confirmButton = new JButton("确认");
        gbc.gridx = 1;
        gbc.gridy = 6;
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
                loadStudentData((DefaultTableModel) ((JTable) ((JScrollPane) ((JPanel) contentPanel.getComponent(0))
                    .getComponent(1)).getViewport().getView()).getModel());
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(dialog, "添加学生失败：" + ex.getMessage());
            }
        });

        dialog.add(panel);
        dialog.setVisible(true);
    }

    private void loadClasses(JComboBox<String> classCombo) {
        try (Connection conn = DButil.getConnection();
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

    private void addStudent(String studentId, String username, String realName, String className, String email, String phone) throws SQLException {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = DButil.getConnection();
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
            DButil.closeResources(conn, stmt, rs);
        }
    }

    private void showAssignRoleDialog(int userId) {
        JDialog dialog = new JDialog(this, "分配角色", true);
        dialog.setSize(300, 200);
        dialog.setLocationRelativeTo(this);
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        // 角色选择
        gbc.gridx = 0; gbc.gridy = 0; panel.add(new JLabel("选择角色:"), gbc);
        String[] roles = {"班长", "班主任", "辅导员"};
        JComboBox<String> roleCombo = new JComboBox<>(roles);
        gbc.gridx = 1; panel.add(roleCombo, gbc);
        // 确认按钮
        JButton confirmButton = new JButton("确认");
        gbc.gridx = 1; gbc.gridy = 1; panel.add(confirmButton, gbc);
        confirmButton.addActionListener(e -> {
            try {
                String roleName = "monitor";
                if (roleCombo.getSelectedItem().equals("班主任")) roleName = "teacher";
                if (roleCombo.getSelectedItem().equals("辅导员")) roleName = "counselor";
                assignRole(userId, roleName);
                dialog.dispose();
                JOptionPane.showMessageDialog(this, "角色分配成功！");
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
            conn = DButil.getConnection();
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
        try (Connection conn = DButil.getConnection();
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

    // 新增：编辑教师对话框
    private void showEditTeacherDialog(int userId) {
        JDialog dialog = new JDialog(this, "编辑教师", true);
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        // 查询教师信息
        String username = "", realName = "", email = "", phone = "", role = "";
        try (Connection conn = DButil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                "SELECT u.username, u.real_name, u.email, u.phone, r.role_name FROM users u " +
                "JOIN user_roles ur ON u.user_id = ur.user_id " +
                "JOIN roles r ON ur.role_id = r.role_id WHERE u.user_id = ? LIMIT 1")) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                username = rs.getString("username");
                realName = rs.getString("real_name");
                email = rs.getString("email");
                phone = rs.getString("phone");
                role = rs.getString("role_name");
            }
        } catch (SQLException e) { e.printStackTrace(); }
        // 用户名
        gbc.gridx = 0; gbc.gridy = 0; panel.add(new JLabel("用户名:"), gbc);
        JTextField usernameField = new JTextField(username, 20);
        gbc.gridx = 1; panel.add(usernameField, gbc);
        // 真实姓名
        gbc.gridx = 0; gbc.gridy = 1; panel.add(new JLabel("真实姓名:"), gbc);
        JTextField realNameField = new JTextField(realName, 20);
        gbc.gridx = 1; panel.add(realNameField, gbc);
        // 角色
        gbc.gridx = 0; gbc.gridy = 2; panel.add(new JLabel("角色:"), gbc);
        String[] roles = {"teacher", "counselor"};
        JComboBox<String> roleCombo = new JComboBox<>(roles);
        roleCombo.setSelectedItem(role);
        gbc.gridx = 1; panel.add(roleCombo, gbc);
        // 邮箱
        gbc.gridx = 0; gbc.gridy = 3; panel.add(new JLabel("邮箱:"), gbc);
        JTextField emailField = new JTextField(email, 20);
        gbc.gridx = 1; panel.add(emailField, gbc);
        // 电话
        gbc.gridx = 0; gbc.gridy = 4; panel.add(new JLabel("电话:"), gbc);
        JTextField phoneField = new JTextField(phone, 20);
        gbc.gridx = 1; panel.add(phoneField, gbc);
        // 确认按钮
        JButton confirmButton = new JButton("保存");
        gbc.gridx = 1; gbc.gridy = 5; panel.add(confirmButton, gbc);
        confirmButton.addActionListener(e -> {
            try {
                updateTeacher(userId, usernameField.getText(), realNameField.getText(),
                    (String) roleCombo.getSelectedItem(), emailField.getText(), phoneField.getText());
                dialog.dispose();
                loadTeacherData((DefaultTableModel) ((JTable) ((JScrollPane) ((JPanel) contentPanel.getComponent(0))
                    .getComponent(1)).getViewport().getView()).getModel());
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(dialog, "保存失败：" + ex.getMessage());
            }
        });
        dialog.add(panel);
        dialog.setVisible(true);
    }

    // 新增：删除教师
    private void deleteTeacher(int userId) throws SQLException {
        try (Connection conn = DButil.getConnection();
             PreparedStatement stmt = conn.prepareStatement("DELETE FROM users WHERE user_id = ?")) {
            stmt.setInt(1, userId);
            stmt.executeUpdate();
        }
    }

    // 新增：更新教师
    private void updateTeacher(int userId, String username, String realName, String role, String email, String phone) throws SQLException {
        try (Connection conn = DButil.getConnection()) {
            // 更新用户表
            PreparedStatement stmt = conn.prepareStatement(
                "UPDATE users SET username=?, real_name=?, email=?, phone=? WHERE user_id=?");
            stmt.setString(1, username);
            stmt.setString(2, realName);
            stmt.setString(3, email);
            stmt.setString(4, phone);
            stmt.setInt(5, userId);
            stmt.executeUpdate();
            // 更新角色
            stmt = conn.prepareStatement("UPDATE user_roles SET role_id=(SELECT role_id FROM roles WHERE role_name=?) WHERE user_id=?");
            stmt.setString(1, role);
            stmt.setInt(2, userId);
            stmt.executeUpdate();
        }
    }

    // 新增：编辑学生对话框
    private void showEditStudentDialog(int userId) {
        JDialog dialog = new JDialog(this, "编辑学生", true);
        dialog.setSize(400, 400);
        dialog.setLocationRelativeTo(this);
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        // 查询学生信息
        String username = "", realName = "", email = "", phone = "", studentId = "", className = "";
        try (Connection conn = DButil.getConnection();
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
        gbc.gridx = 0; gbc.gridy = 0; panel.add(new JLabel("学号:"), gbc);
        JTextField studentIdField = new JTextField(studentId, 20);
        gbc.gridx = 1; panel.add(studentIdField, gbc);
        // 用户名
        gbc.gridx = 0; gbc.gridy = 1; panel.add(new JLabel("用户名:"), gbc);
        JTextField usernameField = new JTextField(username, 20);
        gbc.gridx = 1; panel.add(usernameField, gbc);
        // 真实姓名
        gbc.gridx = 0; gbc.gridy = 2; panel.add(new JLabel("真实姓名:"), gbc);
        JTextField realNameField = new JTextField(realName, 20);
        gbc.gridx = 1; panel.add(realNameField, gbc);
        // 班级
        gbc.gridx = 0; gbc.gridy = 3; panel.add(new JLabel("班级:"), gbc);
        JComboBox<String> classCombo = new JComboBox<>();
        loadClasses(classCombo);
        classCombo.setSelectedItem(className);
        gbc.gridx = 1; panel.add(classCombo, gbc);
        // 邮箱
        gbc.gridx = 0; gbc.gridy = 4; panel.add(new JLabel("邮箱:"), gbc);
        JTextField emailField = new JTextField(email, 20);
        gbc.gridx = 1; panel.add(emailField, gbc);
        // 电话
        gbc.gridx = 0; gbc.gridy = 5; panel.add(new JLabel("电话:"), gbc);
        JTextField phoneField = new JTextField(phone, 20);
        gbc.gridx = 1; panel.add(phoneField, gbc);
        // 确认按钮
        JButton confirmButton = new JButton("保存");
        gbc.gridx = 1; gbc.gridy = 6; panel.add(confirmButton, gbc);
        confirmButton.addActionListener(e -> {
            try {
                updateStudent(userId, studentIdField.getText(), usernameField.getText(), realNameField.getText(),
                    (String) classCombo.getSelectedItem(), emailField.getText(), phoneField.getText());
                dialog.dispose();
                loadStudentData((DefaultTableModel) ((JTable) ((JScrollPane) ((JPanel) contentPanel.getComponent(0))
                    .getComponent(1)).getViewport().getView()).getModel());
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(dialog, "保存失败：" + ex.getMessage());
            }
        });
        dialog.add(panel);
        dialog.setVisible(true);
    }

    // 新增：删除学生
    private void deleteStudent(int userId) throws SQLException {
        try (Connection conn = DButil.getConnection();
             PreparedStatement stmt = conn.prepareStatement("DELETE FROM users WHERE user_id = ?")) {
            stmt.setInt(1, userId);
            stmt.executeUpdate();
        }
    }

    // 新增：更新学生
    private void updateStudent(int userId, String studentId, String username, String realName, String className, String email, String phone) throws SQLException {
        try (Connection conn = DButil.getConnection()) {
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

    // 学生表格按钮渲染器
    class StudentButtonRenderer extends JPanel implements TableCellRenderer {
        private JButton editButton;
        private JButton deleteButton;

        public StudentButtonRenderer() {
            setLayout(new FlowLayout(FlowLayout.CENTER, 10, 2));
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
            panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 2));
            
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
                        deleteStudent(userId);
                        ((DefaultTableModel) table.getModel()).setRowCount(0);
                        loadStudentData((DefaultTableModel) table.getModel());
                    } catch (SQLException ex) {
                        JOptionPane.showMessageDialog(null, "删除失败：" + ex.getMessage());
                    }
                }
                fireEditingStopped();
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

    // 新增：教师表格按钮渲染器
    class TeacherButtonRenderer extends JPanel implements TableCellRenderer {
        private JButton editButton;
        private JButton deleteButton;

        public TeacherButtonRenderer() {
            setLayout(new FlowLayout(FlowLayout.CENTER, 10, 2));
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

    // 新增：教师表格按钮编辑器
    class TeacherButtonEditor extends AbstractCellEditor implements TableCellEditor {
        private JPanel panel;
        private JButton editButton;
        private JButton deleteButton;
        private JTable table;
        private int clickedRow;

        public TeacherButtonEditor(JTable table) {
            this.table = table;
            panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 2));
            
            editButton = createTableButton("编辑", new Color(51, 122, 183));  // 蓝色
            deleteButton = createTableButton("删除", new Color(217, 83, 79));  // 红色
            
            editButton.addActionListener(e -> {
                int userId = (int) table.getModel().getValueAt(clickedRow, 0);
                showEditTeacherDialog(userId);
                fireEditingStopped();
            });
            
            deleteButton.addActionListener(e -> {
                int userId = (int) table.getModel().getValueAt(clickedRow, 0);
                int confirm = JOptionPane.showConfirmDialog(null,
                    "确定要删除该教师吗？", "确认", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    try {
                        deleteTeacher(userId);
                        ((DefaultTableModel) table.getModel()).setRowCount(0);
                        loadTeacherData((DefaultTableModel) table.getModel());
                    } catch (SQLException ex) {
                        JOptionPane.showMessageDialog(null, "删除失败：" + ex.getMessage());
                    }
                }
                fireEditingStopped();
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

    private JPanel createClassPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // 创建工具栏
        JPanel toolBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        toolBar.setBackground(Color.WHITE);
        toolBar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(230, 230, 230)),
            BorderFactory.createEmptyBorder(5, 0, 10, 0)
        ));

        // 创建按钮
        JButton addButton = createStyledButton("添加班级", null);
        JButton importButton = createStyledButton("导入", null);
        JButton exportButton = createStyledButton("导出", null);

        toolBar.add(addButton);
        toolBar.add(importButton);
        toolBar.add(exportButton);

        // 创建表格
        DefaultTableModel model = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 4;
            }
        };

        model.addColumn("ID");
        model.addColumn("班级名称");
        model.addColumn("年级");
        model.addColumn("班主任");
        model.addColumn("操作");

        JTable table = new JTable(model);
        table.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        table.setRowHeight(35);
        table.setShowGrid(true);
        table.setGridColor(new Color(230, 230, 230));
        table.getTableHeader().setFont(new Font("微软雅黑", Font.BOLD, 12));
        table.getTableHeader().setBackground(new Color(245, 245, 245));
        table.getTableHeader().setForeground(new Color(51, 51, 51));

        // 设置表格列宽
        table.getColumnModel().getColumn(0).setPreferredWidth(50);
        table.getColumnModel().getColumn(1).setPreferredWidth(150);
        table.getColumnModel().getColumn(2).setPreferredWidth(100);
        table.getColumnModel().getColumn(3).setPreferredWidth(100);
        table.getColumnModel().getColumn(4).setPreferredWidth(100);

        // 设置操作列的渲染器和编辑器
        table.getColumn("操作").setCellRenderer(new ClassButtonRenderer());
        table.getColumn("操作").setCellEditor(new ClassButtonEditor(table));

        // 加载数据
        loadClassData(model);

        // 添加班级按钮事件
        addButton.addActionListener(e -> showAddClassDialog());

        // 导入按钮事件
        importButton.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                importClassData(fileChooser.getSelectedFile().getPath());
                loadClassData(model);
            }
        });

        // 导出按钮事件
        exportButton.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                exportClassData(fileChooser.getSelectedFile().getPath());
            }
        });

        panel.add(toolBar, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        return panel;
    }

    private void loadClassData(DefaultTableModel model) {
        model.setRowCount(0);
        try (Connection conn = DButil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(
                 "SELECT DISTINCT c.class_id, c.class_name, c.grade_year, u.real_name " +
                 "FROM classes c " +
                 "LEFT JOIN users u ON u.class_id = c.class_id " +
                 "LEFT JOIN user_roles ur ON u.user_id = ur.user_id " +
                 "LEFT JOIN roles r ON ur.role_id = r.role_id " +
                 "AND r.role_name = 'teacher'")) {
            
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("class_id"),
                    rs.getString("class_name"),
                    rs.getString("grade_year"),
                    rs.getString("real_name"),
                    "操作"
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载班级数据失败：" + e.getMessage());
        }
    }

    private JPanel createScoreStandardPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // 创建工具栏
        JPanel toolBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        toolBar.setBackground(Color.WHITE);
        toolBar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(230, 230, 230)),
            BorderFactory.createEmptyBorder(5, 0, 10, 0)
        ));

        // 创建按钮
        JButton addButton = createStyledButton("添加标准", null);
        JButton deleteButton = createStyledButton("删除标准", null);

        toolBar.add(addButton);
        toolBar.add(deleteButton);

        // 创建表格
        DefaultTableModel model = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 4;
            }
        };

        model.addColumn("ID");
        model.addColumn("项目名称");
        model.addColumn("分值");
        model.addColumn("类型");
        model.addColumn("操作");

        JTable table = new JTable(model);
        table.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        table.setRowHeight(35);
        table.setShowGrid(true);
        table.setGridColor(new Color(230, 230, 230));
        table.getTableHeader().setFont(new Font("微软雅黑", Font.BOLD, 12));
        table.getTableHeader().setBackground(new Color(245, 245, 245));
        table.getTableHeader().setForeground(new Color(51, 51, 51));

        // 设置表格列宽
        table.getColumnModel().getColumn(0).setPreferredWidth(50);
        table.getColumnModel().getColumn(1).setPreferredWidth(200);
        table.getColumnModel().getColumn(2).setPreferredWidth(100);
        table.getColumnModel().getColumn(3).setPreferredWidth(100);
        table.getColumnModel().getColumn(4).setPreferredWidth(100);

        // 设置操作列的渲染器和编辑器
        table.getColumn("操作").setCellRenderer(new ScoreStandardButtonRenderer());
        table.getColumn("操作").setCellEditor(new ScoreStandardButtonEditor(table));

        // 加载数据
        loadScoreStandardData(model);

        // 添加标准按钮事件
        addButton.addActionListener(e -> showAddScoreStandardDialog());

        // 删除标准按钮事件
        deleteButton.addActionListener(e -> {
            int selectedRow = table.getSelectedRow();
            if (selectedRow >= 0) {
                int itemId = (int) table.getValueAt(selectedRow, 0);
                String type = (String) table.getValueAt(selectedRow, 3);
                int confirm = JOptionPane.showConfirmDialog(this,
                    "确定要删除该评分标准吗？", "确认", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    try {
                        deleteScoreStandard(itemId, type);
                        loadScoreStandardData(model);
                        JOptionPane.showMessageDialog(this, "删除成功！");
                    } catch (SQLException ex) {
                        JOptionPane.showMessageDialog(this, "删除失败：" + ex.getMessage());
                    }
                }
            } else {
                JOptionPane.showMessageDialog(this, "请选择要删除的评分标准！");
            }
        });

        panel.add(toolBar, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        return panel;
    }

    private void loadScoreStandardData(DefaultTableModel model) {
        model.setRowCount(0);
        try (Connection conn = DButil.getConnection()) {
            // 加载加分项
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(
                     "SELECT bonus_id as id, item_name, score_value, '加分项' as type " +
                     "FROM bonus_items")) {
                while (rs.next()) {
                    model.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("item_name"),
                        rs.getDouble("score_value"),
                        rs.getString("type"),
                        "操作"
                    });
                }
            }

            // 加载扣分项
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(
                     "SELECT deduction_id as id, item_name, score_value, '扣分项' as type " +
                     "FROM deduction_items")) {
                while (rs.next()) {
                    model.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("item_name"),
                        rs.getDouble("score_value"),
                        rs.getString("type"),
                        "操作"
                    });
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载评分标准数据失败：" + e.getMessage());
        }
    }

    // 班级表格按钮渲染器
    class ClassButtonRenderer extends JPanel implements TableCellRenderer {
        private JButton editButton;

        public ClassButtonRenderer() {
            setLayout(new FlowLayout(FlowLayout.CENTER, 10, 2));
            editButton = createTableButton("编辑", new Color(51, 122, 183));  // 蓝色
            add(editButton);
            setOpaque(true);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            setBackground(isSelected ? table.getSelectionBackground() : table.getBackground());
            return this;
        }
    }

    // 班级表格按钮编辑器
    class ClassButtonEditor extends AbstractCellEditor implements TableCellEditor {
        private JPanel panel;
        private JButton editButton;
        private JTable table;
        private int clickedRow;

        public ClassButtonEditor(JTable table) {
            this.table = table;
            panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 2));
            
            editButton = createTableButton("编辑", new Color(51, 122, 183));  // 蓝色
            
            editButton.addActionListener(e -> {
                int classId = (int) table.getModel().getValueAt(clickedRow, 0);
                showEditClassDialog(classId);
                fireEditingStopped();
            });
            
            panel.add(editButton);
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

    // 显示添加班级对话框
    private void showAddClassDialog() {
        JDialog dialog = new JDialog(this, "添加班级", true);
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // 班级名称
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("班级名称:"), gbc);
        
        JTextField classNameField = new JTextField(20);
        gbc.gridx = 1;
        panel.add(classNameField, gbc);

        // 年级
        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(new JLabel("年级:"), gbc);
        
        JTextField gradeYearField = new JTextField(20);
        gbc.gridx = 1;
        panel.add(gradeYearField, gbc);

        // 专业
        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(new JLabel("专业:"), gbc);
        
        JTextField majorField = new JTextField(20);
        gbc.gridx = 1;
        panel.add(majorField, gbc);

        // 确认按钮
        JButton confirmButton = new JButton("确认");
        gbc.gridx = 1;
        gbc.gridy = 3;
        panel.add(confirmButton, gbc);

        confirmButton.addActionListener(e -> {
            try {
                addClass(classNameField.getText(), gradeYearField.getText(), majorField.getText());
                dialog.dispose();
                loadClassData((DefaultTableModel) ((JTable) ((JScrollPane) ((JPanel) contentPanel.getComponent(0))
                    .getComponent(1)).getViewport().getView()).getModel());
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(dialog, "添加班级失败：" + ex.getMessage());
            }
        });

        dialog.add(panel);
        dialog.setVisible(true);
    }

    // 显示编辑班级对话框
    private void showEditClassDialog(int classId) {
        JDialog dialog = new JDialog(this, "编辑班级", true);
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // 查询班级信息
        String className = "", gradeYear = "", major = "";
        try (Connection conn = DButil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                "SELECT class_name, grade_year, major FROM classes WHERE class_id = ?")) {
            stmt.setInt(1, classId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                className = rs.getString("class_name");
                gradeYear = rs.getString("grade_year");
                major = rs.getString("major");
            }
        } catch (SQLException e) { e.printStackTrace(); }

        // 班级名称
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("班级名称:"), gbc);
        
        JTextField classNameField = new JTextField(className, 20);
        gbc.gridx = 1;
        panel.add(classNameField, gbc);

        // 年级
        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(new JLabel("年级:"), gbc);
        
        JTextField gradeYearField = new JTextField(gradeYear, 20);
        gbc.gridx = 1;
        panel.add(gradeYearField, gbc);

        // 专业
        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(new JLabel("专业:"), gbc);
        
        JTextField majorField = new JTextField(major, 20);
        gbc.gridx = 1;
        panel.add(majorField, gbc);

        // 确认按钮
        JButton confirmButton = new JButton("保存");
        gbc.gridx = 1;
        gbc.gridy = 3;
        panel.add(confirmButton, gbc);

        confirmButton.addActionListener(e -> {
            try {
                updateClass(classId, classNameField.getText(), gradeYearField.getText(), majorField.getText());
                dialog.dispose();
                loadClassData((DefaultTableModel) ((JTable) ((JScrollPane) ((JPanel) contentPanel.getComponent(0))
                    .getComponent(1)).getViewport().getView()).getModel());
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(dialog, "保存失败：" + ex.getMessage());
            }
        });

        dialog.add(panel);
        dialog.setVisible(true);
    }

    // 添加班级
    private void addClass(String className, String gradeYear, String major) throws SQLException {
        try (Connection conn = DButil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                "INSERT INTO classes (class_name, grade_year, major) VALUES (?, ?, ?)")) {
            stmt.setString(1, className);
            stmt.setString(2, gradeYear);
            stmt.setString(3, major);
            stmt.executeUpdate();
            JOptionPane.showMessageDialog(this, "班级添加成功！");
        }
    }

    // 更新班级
    private void updateClass(int classId, String className, String gradeYear, String major) throws SQLException {
        try (Connection conn = DButil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                "UPDATE classes SET class_name = ?, grade_year = ?, major = ? WHERE class_id = ?")) {
            stmt.setString(1, className);
            stmt.setString(2, gradeYear);
            stmt.setString(3, major);
            stmt.setInt(4, classId);
            stmt.executeUpdate();
            JOptionPane.showMessageDialog(this, "班级更新成功！");
        }
    }

    // 导入班级数据
    private void importClassData(String filePath) {
        try {
            List<String> lines = java.nio.file.Files.readAllLines(java.nio.file.Paths.get(filePath));
            Connection conn = DButil.getConnection();
            conn.setAutoCommit(false);
            
            try {
                PreparedStatement stmt = conn.prepareStatement(
                    "INSERT INTO classes (class_name, grade_year, major) VALUES (?, ?, ?)");
                
                // 跳过标题行
                for (int i = 1; i < lines.size(); i++) {
                    String[] data = lines.get(i).split("\t");
                    if (data.length >= 3) {
                        stmt.setString(1, data[0].trim()); // 班级名称
                        stmt.setString(2, data[1].trim()); // 年级
                        stmt.setString(3, data[2].trim()); // 专业
                        stmt.executeUpdate();
                    }
                }
                
                conn.commit();
                JOptionPane.showMessageDialog(this, "导入成功！");
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
                conn.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "导入失败：" + e.getMessage());
        }
    }

    // 导出班级数据
    private void exportClassData(String filePath) {
        try (Connection conn = DButil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(
                 "SELECT c.class_name, c.grade_year, c.major, u.real_name " +
                 "FROM classes c " +
                 "LEFT JOIN users u ON u.class_id = c.class_id " +
                 "LEFT JOIN user_roles ur ON u.user_id = ur.user_id " +
                 "LEFT JOIN roles r ON ur.role_id = r.role_id AND r.role_name = 'teacher'")) {

            StringBuilder content = new StringBuilder();
            content.append("班级名称\t年级\t专业\t班主任\n");

            while (rs.next()) {
                content.append(rs.getString("class_name")).append("\t")
                      .append(rs.getString("grade_year")).append("\t")
                      .append(rs.getString("major")).append("\t")
                      .append(rs.getString("real_name") != null ? rs.getString("real_name") : "").append("\n");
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

    // 评分标准表格按钮渲染器
    class ScoreStandardButtonRenderer extends JPanel implements TableCellRenderer {
        private JButton editButton;

        public ScoreStandardButtonRenderer() {
            setLayout(new FlowLayout(FlowLayout.CENTER, 10, 2));
            editButton = createTableButton("编辑", new Color(51, 122, 183));  // 蓝色
            add(editButton);
            setOpaque(true);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            setBackground(isSelected ? table.getSelectionBackground() : table.getBackground());
            return this;
        }
    }

    // 评分标准表格按钮编辑器
    class ScoreStandardButtonEditor extends AbstractCellEditor implements TableCellEditor {
        private JPanel panel;
        private JButton editButton;
        private JTable table;
        private int clickedRow;

        public ScoreStandardButtonEditor(JTable table) {
            this.table = table;
            panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 2));
            
            editButton = createTableButton("编辑", new Color(51, 122, 183));  // 蓝色
            
            editButton.addActionListener(e -> {
                int itemId = (int) table.getModel().getValueAt(clickedRow, 0);
                String type = (String) table.getModel().getValueAt(clickedRow, 3);
                showEditScoreStandardDialog(itemId, type);
                fireEditingStopped();
            });
            
            panel.add(editButton);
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

    // 显示添加评分标准对话框
    private void showAddScoreStandardDialog() {
        JDialog dialog = new JDialog(this, "添加评分标准", true);
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // 项目名称
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("项目名称:"), gbc);
        
        JTextField itemNameField = new JTextField(20);
        gbc.gridx = 1;
        panel.add(itemNameField, gbc);

        // 分值
        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(new JLabel("分值:"), gbc);
        
        JTextField scoreField = new JTextField(20);
        gbc.gridx = 1;
        panel.add(scoreField, gbc);

        // 类型
        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(new JLabel("类型:"), gbc);
        
        String[] types = {"加分项", "扣分项"};
        JComboBox<String> typeCombo = new JComboBox<>(types);
        gbc.gridx = 1;
        panel.add(typeCombo, gbc);

        // 确认按钮
        JButton confirmButton = new JButton("确认");
        gbc.gridx = 1;
        gbc.gridy = 3;
        panel.add(confirmButton, gbc);

        confirmButton.addActionListener(e -> {
            try {
                addScoreStandard(
                    itemNameField.getText(),
                    Double.parseDouble(scoreField.getText()),
                    (String) typeCombo.getSelectedItem()
                );
                dialog.dispose();
                loadScoreStandardData((DefaultTableModel) ((JTable) ((JScrollPane) ((JPanel) contentPanel.getComponent(0))
                    .getComponent(1)).getViewport().getView()).getModel());
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(dialog, "添加评分标准失败：" + ex.getMessage());
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "分值必须是数字！");
            }
        });

        dialog.add(panel);
        dialog.setVisible(true);
    }

    // 显示编辑评分标准对话框
    private void showEditScoreStandardDialog(int itemId, String type) {
        JDialog dialog = new JDialog(this, "编辑评分标准", true);
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // 查询评分标准信息
        String itemName = "";
        double scoreValue = 0.0;
        try (Connection conn = DButil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                "SELECT item_name, score_value FROM " + 
                (type.equals("加分项") ? "bonus_items" : "deduction_items") +
                " WHERE " + (type.equals("加分项") ? "bonus_id" : "deduction_id") + " = ?")) {
            stmt.setInt(1, itemId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                itemName = rs.getString("item_name");
                scoreValue = rs.getDouble("score_value");
            }
        } catch (SQLException e) { e.printStackTrace(); }

        // 项目名称
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("项目名称:"), gbc);
        
        JTextField itemNameField = new JTextField(itemName, 20);
        gbc.gridx = 1;
        panel.add(itemNameField, gbc);

        // 分值
        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(new JLabel("分值:"), gbc);
        
        JTextField scoreField = new JTextField(String.valueOf(scoreValue), 20);
        gbc.gridx = 1;
        panel.add(scoreField, gbc);

        // 类型（不可修改）
        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(new JLabel("类型:"), gbc);
        
        JLabel typeLabel = new JLabel(type);
        gbc.gridx = 1;
        panel.add(typeLabel, gbc);

        // 确认按钮
        JButton confirmButton = new JButton("保存");
        gbc.gridx = 1;
        gbc.gridy = 3;
        panel.add(confirmButton, gbc);

        confirmButton.addActionListener(e -> {
            try {
                updateScoreStandard(
                    itemId,
                    itemNameField.getText(),
                    Double.parseDouble(scoreField.getText()),
                    type
                );
                dialog.dispose();
                loadScoreStandardData((DefaultTableModel) ((JTable) ((JScrollPane) ((JPanel) contentPanel.getComponent(0))
                    .getComponent(1)).getViewport().getView()).getModel());
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(dialog, "保存失败：" + ex.getMessage());
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "分值必须是数字！");
            }
        });

        dialog.add(panel);
        dialog.setVisible(true);
    }

    // 添加评分标准
    private void addScoreStandard(String itemName, double scoreValue, String type) throws SQLException {
        String tableName = type.equals("加分项") ? "bonus_items" : "deduction_items";
        try (Connection conn = DButil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                "INSERT INTO " + tableName + " (category, item_name, score_value) VALUES (?, ?, ?)")) {
            stmt.setString(1, "其他"); // 默认类别
            stmt.setString(2, itemName);
            stmt.setDouble(3, scoreValue);
            stmt.executeUpdate();
            JOptionPane.showMessageDialog(this, "评分标准添加成功！");
        }
    }

    // 更新评分标准
    private void updateScoreStandard(int itemId, String itemName, double scoreValue, String type) throws SQLException {
        String tableName = type.equals("加分项") ? "bonus_items" : "deduction_items";
        String idColumn = type.equals("加分项") ? "bonus_id" : "deduction_id";
        try (Connection conn = DButil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                "UPDATE " + tableName + " SET item_name = ?, score_value = ? WHERE " + idColumn + " = ?")) {
            stmt.setString(1, itemName);
            stmt.setDouble(2, scoreValue);
            stmt.setInt(3, itemId);
            stmt.executeUpdate();
            JOptionPane.showMessageDialog(this, "评分标准更新成功！");
        }
    }

    // 删除评分标准
    private void deleteScoreStandard(int itemId, String type) throws SQLException {
        String tableName = type.equals("加分项") ? "bonus_items" : "deduction_items";
        String idColumn = type.equals("加分项") ? "bonus_id" : "deduction_id";
        try (Connection conn = DButil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                "DELETE FROM " + tableName + " WHERE " + idColumn + " = ?")) {
            stmt.setInt(1, itemId);
            stmt.executeUpdate();
        }
    }
} 