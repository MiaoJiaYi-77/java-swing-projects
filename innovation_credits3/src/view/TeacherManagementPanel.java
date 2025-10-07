package view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import utils.DatabaseConnection;

public class TeacherManagementPanel extends JPanel {
    private JTable teacherTable;
    private DefaultTableModel tableModel;
    private JTextField nameField;
    private JTextField usernameField;
    private JTextField departmentField;

    public TeacherManagementPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(Color.WHITE);

        // 创建标题
        JLabel titleLabel = new JLabel("教师信息管理", SwingConstants.LEFT);
        titleLabel.setFont(new Font("微软雅黑", Font.PLAIN, 24));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        add(titleLabel, BorderLayout.NORTH);

        // 创建主面板
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(0, 20, 20, 20));

        // 创建表格面板
        createTablePanel(mainPanel);

        // 创建添加教师面板
        createAddTeacherPanel(mainPanel);

        add(mainPanel, BorderLayout.CENTER);

        // 加载教师数据
        loadTeacherData();
    }

    private void createTablePanel(JPanel mainPanel) {
        // 创建表格模型
        String[] columnNames = {"ID", "姓名", "用户名", "所属院系", "创建时间"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // 使表格不可编辑
            }
        };
        teacherTable = new JTable(tableModel);
        teacherTable.getTableHeader().setFont(new Font("微软雅黑", Font.BOLD, 12));
        teacherTable.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        teacherTable.setRowHeight(25);
        teacherTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // 设置表格的滚动面板
        JScrollPane scrollPane = new JScrollPane(teacherTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        mainPanel.add(scrollPane, BorderLayout.CENTER);
    }

    private void createAddTeacherPanel(JPanel mainPanel) {
        JPanel addPanel = new JPanel(new GridBagLayout());
        addPanel.setBackground(Color.WHITE);
        addPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            "添加教师"
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);

        // 添加输入字段
        nameField = createStyledTextField();
        usernameField = createStyledTextField();
        departmentField = createStyledTextField();

        addFormField(addPanel, "姓名:", nameField, gbc, 0);
        addFormField(addPanel, "用户名:", usernameField, gbc, 1);
        addFormField(addPanel, "所属院系:", departmentField, gbc, 2);

        // 添加按钮
        JButton addButton = new JButton("添加");
        addButton.setBackground(new Color(51, 122, 183));
        addButton.setForeground(Color.BLACK);
        addButton.setFocusPainted(false);
        gbc.gridy = 3;
        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.EAST;
        addPanel.add(addButton, gbc);

        mainPanel.add(addPanel, BorderLayout.SOUTH);

        // 添加按钮事件
        addButton.addActionListener(e -> addTeacher());
    }

    private JTextField createStyledTextField() {
        JTextField field = new JTextField(20);
        field.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        return field;
    }

    private void addFormField(JPanel panel, String labelText, JTextField field, GridBagConstraints gbc, int row) {
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        
        gbc.gridy = row;
        gbc.gridx = 0;
        gbc.gridwidth = 1;
        gbc.weightx = 0.1;
        panel.add(label, gbc);
        
        gbc.gridx = 1;
        gbc.weightx = 0.9;
        panel.add(field, gbc);
    }

    private void loadTeacherData() {
        tableModel.setRowCount(0); // 清空表格数据

        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT * FROM users WHERE role = 'teacher' ORDER BY id DESC";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Object[] row = {
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("username"),
                    rs.getString("department"),
                    rs.getTimestamp("created_at")
                };
                tableModel.addRow(row);
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, 
                "加载教师数据失败：" + e.getMessage(), 
                "错误", 
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void addTeacher() {
        String name = nameField.getText().trim();
        String username = usernameField.getText().trim();
        String department = departmentField.getText().trim();

        // 验证输入
        if (name.isEmpty() || username.isEmpty() || department.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "请填写所有字段！", 
                "错误", 
                JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 生成初始密码（用户名+123）
        String initialPassword = username + "123";

        try (Connection conn = DatabaseConnection.getConnection()) {
            // 检查用户名是否已存在
            String checkSql = "SELECT COUNT(*) FROM users WHERE username = ?";
            PreparedStatement checkStmt = conn.prepareStatement(checkSql);
            checkStmt.setString(1, username);
            ResultSet rs = checkStmt.executeQuery();
            rs.next();
            if (rs.getInt(1) > 0) {
                JOptionPane.showMessageDialog(this, 
                    "用户名已存在！", 
                    "错误", 
                    JOptionPane.ERROR_MESSAGE);
                return;
            }

            // 插入新教师
            String sql = "INSERT INTO users (name, username, password, role, department) VALUES (?, ?, ?, 'teacher', ?)";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, name);
            pstmt.setString(2, username);
            pstmt.setString(3, initialPassword);
            pstmt.setString(4, department);

            int result = pstmt.executeUpdate();
            if (result > 0) {
                JOptionPane.showMessageDialog(this,
                    String.format("教师添加成功！\n初始密码为：%s", initialPassword),
                    "提示",
                    JOptionPane.INFORMATION_MESSAGE);
                
                // 清空输入框
                nameField.setText("");
                usernameField.setText("");
                departmentField.setText("");
                
                // 刷新表格
                loadTeacherData();
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                "添加教师失败：" + e.getMessage(),
                "错误",
                JOptionPane.ERROR_MESSAGE);
        }
    }
} 