package view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Vector;
import utils.DatabaseConnection;

public class StudentManagementPanel extends JPanel {
    private JTable studentTable;
    private DefaultTableModel tableModel;
    private JTextField nameField;
    private JTextField usernameField;
    private JTextField studentIdField;
    private JTextField departmentField;
    private JComboBox<String> teacherComboBox;
    private Map<String, Integer> teacherMap; // 存储教师名字和ID的映射

    public StudentManagementPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(Color.WHITE);

        // 创建标题
        JLabel titleLabel = new JLabel("学生信息管理", SwingConstants.LEFT);
        titleLabel.setFont(new Font("微软雅黑", Font.PLAIN, 24));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        add(titleLabel, BorderLayout.NORTH);

        // 创建主面板
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(0, 20, 20, 20));

        // 创建表格面板
        createTablePanel(mainPanel);

        // 创建添加学生面板
        createAddStudentPanel(mainPanel);

        add(mainPanel, BorderLayout.CENTER);

        // 加载教师数据
        loadTeacherData();

        // 加载学生数据
        loadStudentData();
    }

    private void createTablePanel(JPanel mainPanel) {
        // 创建表格模型
        String[] columnNames = {"ID", "姓名", "用户名", "学号", "所属院系", "指导教师", "创建时间"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        studentTable = new JTable(tableModel);
        studentTable.getTableHeader().setFont(new Font("微软雅黑", Font.BOLD, 12));
        studentTable.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        studentTable.setRowHeight(25);
        studentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // 设置表格的滚动面板
        JScrollPane scrollPane = new JScrollPane(studentTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        // 添加右键菜单
        JPopupMenu popupMenu = new JPopupMenu();
        JMenuItem assignTeacherItem = new JMenuItem("分配导师");
        assignTeacherItem.addActionListener(e -> showAssignTeacherDialog());
        popupMenu.add(assignTeacherItem);

        studentTable.setComponentPopupMenu(popupMenu);
    }

    private void createAddStudentPanel(JPanel mainPanel) {
        JPanel addPanel = new JPanel(new GridBagLayout());
        addPanel.setBackground(Color.WHITE);
        addPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            "添加学生"
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);

        // 添加输入字段
        nameField = createStyledTextField();
        usernameField = createStyledTextField();
        studentIdField = createStyledTextField();
        departmentField = createStyledTextField();
        teacherComboBox = new JComboBox<>();
        teacherComboBox.setFont(new Font("微软雅黑", Font.PLAIN, 14));

        addFormField(addPanel, "姓名:", nameField, gbc, 0);
        addFormField(addPanel, "用户名:", usernameField, gbc, 1);
        addFormField(addPanel, "学号:", studentIdField, gbc, 2);
        addFormField(addPanel, "所属院系:", departmentField, gbc, 3);
        addFormField(addPanel, "指导教师:", teacherComboBox, gbc, 4);

        // 添加按钮
        JButton addButton = new JButton("添加");
        addButton.setBackground(new Color(51, 122, 183));
        addButton.setForeground(Color.BLACK);
        addButton.setFocusPainted(false);
        gbc.gridy = 5;
        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.EAST;
        addPanel.add(addButton, gbc);

        mainPanel.add(addPanel, BorderLayout.SOUTH);

        // 添加按钮事件
        addButton.addActionListener(e -> addStudent());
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

    private void addFormField(JPanel panel, String labelText, JComponent field, GridBagConstraints gbc, int row) {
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
        teacherMap = new HashMap<>();
        teacherComboBox.removeAllItems();
        teacherComboBox.addItem("--请选择--");

        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT id, name FROM users WHERE role = 'teacher' ORDER BY name";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                String name = rs.getString("name");
                int id = rs.getInt("id");
                teacherMap.put(name, id);
                teacherComboBox.addItem(name);
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                "加载教师数据失败：" + e.getMessage(),
                "错误",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadStudentData() {
        tableModel.setRowCount(0);

        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT s.*, t.name as teacher_name FROM users s " +
                        "LEFT JOIN users t ON s.teacher_id = t.id " +
                        "WHERE s.role = 'student' ORDER BY s.id DESC";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Object[] row = {
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("username"),
                    rs.getString("student_id"),
                    rs.getString("department"),
                    rs.getString("teacher_name"),
                    rs.getTimestamp("created_at")
                };
                tableModel.addRow(row);
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                "加载学生数据失败：" + e.getMessage(),
                "错误",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void addStudent() {
        String name = nameField.getText().trim();
        String username = usernameField.getText().trim();
        String studentId = studentIdField.getText().trim();
        String department = departmentField.getText().trim();
        String teacherName = teacherComboBox.getSelectedItem().toString();

        // 验证输入
        if (name.isEmpty() || username.isEmpty() || studentId.isEmpty() || department.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "请填写所有必填字段！",
                "错误",
                JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 生成初始密码（学号后6位）
        String initialPassword = studentId.length() > 6 ? 
            studentId.substring(studentId.length() - 6) : studentId;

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

            // 检查学号是否已存在
            checkSql = "SELECT COUNT(*) FROM users WHERE student_id = ?";
            checkStmt = conn.prepareStatement(checkSql);
            checkStmt.setString(1, studentId);
            rs = checkStmt.executeQuery();
            rs.next();
            if (rs.getInt(1) > 0) {
                JOptionPane.showMessageDialog(this,
                    "学号已存在！",
                    "错误",
                    JOptionPane.ERROR_MESSAGE);
                return;
            }

            // 插入新学生
            String sql = "INSERT INTO users (name, username, password, role, student_id, department, teacher_id) " +
                        "VALUES (?, ?, ?, 'student', ?, ?, ?)";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, name);
            pstmt.setString(2, username);
            pstmt.setString(3, initialPassword);
            pstmt.setString(4, studentId);
            pstmt.setString(5, department);
            
            // 设置教师ID
            if (!teacherName.equals("--请选择--")) {
                pstmt.setInt(6, teacherMap.get(teacherName));
            } else {
                pstmt.setNull(6, java.sql.Types.INTEGER);
            }

            int result = pstmt.executeUpdate();
            if (result > 0) {
                JOptionPane.showMessageDialog(this,
                    String.format("学生添加成功！\n初始密码为：%s", initialPassword),
                    "提示",
                    JOptionPane.INFORMATION_MESSAGE);
                
                // 清空输入框
                nameField.setText("");
                usernameField.setText("");
                studentIdField.setText("");
                departmentField.setText("");
                teacherComboBox.setSelectedIndex(0);
                
                // 刷新表格
                loadStudentData();
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                "添加学生失败：" + e.getMessage(),
                "错误",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showAssignTeacherDialog() {
        int selectedRow = studentTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                "请先选择一个学生！",
                "提示",
                JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int studentId = (int) tableModel.getValueAt(selectedRow, 0);
        String studentName = (String) tableModel.getValueAt(selectedRow, 1);

        // 创建对话框
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "分配导师", true);
        dialog.setLayout(new BorderLayout(10, 10));
        dialog.setSize(300, 150);
        dialog.setLocationRelativeTo(this);

        // 创建内容面板
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);

        // 添加教师选择下拉框
        JComboBox<String> teacherSelect = new JComboBox<>(new Vector<>(teacherMap.keySet()));
        teacherSelect.insertItemAt("--请选择--", 0);
        teacherSelect.setSelectedIndex(0);

        addFormField(panel, "选择导师:", teacherSelect, gbc, 0);

        // 添加按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton confirmButton = new JButton("确认");
        confirmButton.setBackground(new Color(51, 122, 183));
        confirmButton.setForeground(Color.BLACK);
        confirmButton.setFocusPainted(false);
        gbc.gridy = 1;
        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.EAST;
        buttonPanel.add(confirmButton, gbc);

        JButton cancelButton = new JButton("取消");
        cancelButton.setBackground(new Color(51, 122, 183));
        cancelButton.setForeground(Color.BLACK);
        cancelButton.setFocusPainted(false);
        gbc.gridy = 1;
        gbc.gridx = 2;
        gbc.anchor = GridBagConstraints.EAST;
        buttonPanel.add(cancelButton, gbc);

        dialog.add(panel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);

        // 添加按钮事件
        confirmButton.addActionListener(e -> {
            String selectedTeacher = (String) teacherSelect.getSelectedItem();
            if (selectedTeacher.equals("--请选择--")) {
                JOptionPane.showMessageDialog(dialog,
                    "请选择一个导师！",
                    "提示",
                    JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            // 更新数据库
            try (Connection conn = DatabaseConnection.getConnection()) {
                String sql = "UPDATE users SET teacher_id = ? WHERE id = ?";
                PreparedStatement pstmt = conn.prepareStatement(sql);
                pstmt.setInt(1, teacherMap.get(selectedTeacher));
                pstmt.setInt(2, studentId);

                int result = pstmt.executeUpdate();
                if (result > 0) {
                    JOptionPane.showMessageDialog(dialog,
                        "导师分配成功！",
                        "提示",
                        JOptionPane.INFORMATION_MESSAGE);
                    loadStudentData(); // 刷新表格
                    dialog.dispose();
                }
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(dialog,
                    "分配导师失败：" + ex.getMessage(),
                    "错误",
                    JOptionPane.ERROR_MESSAGE);
            }
        });

        cancelButton.addActionListener(e -> dialog.dispose());
    }
} 