package view;

import entity.Student;
import utils.StudentManager;
import utils.DBUtil;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.SQLException;
import java.util.List;

public class StudentManagementPanel extends JPanel {
    private JTable studentTable;
    private DefaultTableModel tableModel;
    private JButton addButton;
    private JButton editButton;
    private JButton deleteButton;
    private JButton refreshButton;
    private JTextField searchField;
    private JButton searchButton;
    private JComboBox<String> sortComboBox;
    private JComboBox<String> teacherComboBox;
    private java.util.Map<String, Integer> teacherNameIdMap;
    
    public StudentManagementPanel() {
        initComponents();
        loadStudents();
    }
    
    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        
        // 创建工具栏
        JPanel toolBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        addButton = new JButton("添加学生");
        editButton = new JButton("编辑");
        deleteButton = new JButton("删除");
        refreshButton = new JButton("刷新");
        searchField = new JTextField(15);
        searchButton = new JButton("搜索");
        sortComboBox = new JComboBox<>(new String[]{"按姓名排序", "按院系排序", "按成绩排序"});
        
        toolBar.add(addButton);
        toolBar.add(editButton);
        toolBar.add(deleteButton);
        toolBar.add(refreshButton);
        toolBar.add(new JLabel("搜索:"));
        toolBar.add(searchField);
        toolBar.add(searchButton);
        toolBar.add(new JLabel("排序:"));
        toolBar.add(sortComboBox);
        
        // 创建表格
        String[] columnNames = {"ID", "姓名", "院系", "专业", "班级", "负责教师", "成绩", "擅长技能"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        studentTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(studentTable);
        
        add(toolBar, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        
        // 添加事件监听
        setupListeners();
    }
    
    private void setupListeners() {
        // 添加学生按钮
        addButton.addActionListener(e -> showStudentDialog(null));
        
        // 编辑按钮
        editButton.addActionListener(e -> {
            int row = studentTable.getSelectedRow();
            if (row >= 0) {
                int studentId = (int) studentTable.getValueAt(row, 0);
                Student student = StudentManager.getStudentById(studentId);
                if (student != null) {
                    showStudentDialog(student);
                }
            } else {
                JOptionPane.showMessageDialog(this, "请先选择一个学生！");
            }
        });
        
        // 删除按钮
        deleteButton.addActionListener(e -> {
            int row = studentTable.getSelectedRow();
            if (row >= 0) {
                int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "确定要删除该学生吗？",
                    "确认删除",
                    JOptionPane.YES_NO_OPTION
                );
                
                if (confirm == JOptionPane.YES_OPTION) {
                    int studentId = (int) studentTable.getValueAt(row, 0);
                    if (StudentManager.deleteStudent(studentId)) {
                        JOptionPane.showMessageDialog(this, "删除成功！");
                        loadStudents();
                    } else {
                        JOptionPane.showMessageDialog(this, "删除失败！", "错误", JOptionPane.ERROR_MESSAGE);
                    }
                }
            } else {
                JOptionPane.showMessageDialog(this, "请先选择一个学生！");
            }
        });
        
        // 刷新按钮
        refreshButton.addActionListener(e -> loadStudents());
        
        // 搜索按钮
        searchButton.addActionListener(e -> {
            String keyword = searchField.getText().trim();
            if (!keyword.isEmpty()) {
                List<Student> students = StudentManager.searchStudents(keyword);
                updateTable(students);
            } else {
                loadStudents();
            }
        });
        
        // 排序下拉框
        sortComboBox.addActionListener(e -> {
            String selected = (String) sortComboBox.getSelectedItem();
            if (selected != null) {
                switch (selected) {
                    case "按姓名排序":
                        updateTable(StudentManager.getAllStudentsSortedByName());
                        break;
                    case "按院系排序":
                        updateTable(StudentManager.getAllStudentsSortedByDepartment());
                        break;
                    case "按成绩排序":
                        updateTable(StudentManager.getAllStudentsSortedByScore());
                        break;
                }
            }
        });
    }
    
    private void loadStudents() {
        List<Student> students = StudentManager.getAllStudents();
        updateTable(students);
    }
    
    private void updateTable(List<Student> students) {
        tableModel.setRowCount(0);
        for (Student student : students) {
            Object[] rowData = {
                student.getId(),
                student.getName(),
                student.getDepartment(),
                student.getMajor(),
                student.getClassName(),
                student.getTeacherName(),
                student.getScore(),
                student.getSkills()
            };
            tableModel.addRow(rowData);
        }
    }
    
    private void showStudentDialog(Student student) {
        // 创建对话框
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
                                   student == null ? "添加学生" : "编辑学生",
                                   true);
        dialog.setSize(400, 500);
        dialog.setLayout(new BorderLayout(10, 10));
        
        // 创建表单面板
        JPanel formPanel = new JPanel(new GridLayout(0, 2, 5, 5));
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // 添加表单字段
        JTextField usernameField = new JTextField(20);
        JPasswordField passwordField = new JPasswordField(20);
        JTextField nameField = new JTextField(20);
        JTextField departmentField = new JTextField(20);
        JTextField majorField = new JTextField(20);
        JTextField classNameField = new JTextField(20);
        JTextField scoreField = new JTextField(20);
        JTextArea skillsArea = new JTextArea(3, 20);
        
        teacherComboBox = new JComboBox<>();
        teacherNameIdMap = new java.util.HashMap<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement("SELECT id, username FROM users WHERE role=2");
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                String display = rs.getString("username") + "(ID:" + rs.getInt("id") + ")";
                teacherComboBox.addItem(display);
                teacherNameIdMap.put(display, rs.getInt("id"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (student != null && student.getTeacherId() != null) {
            for (String key : teacherNameIdMap.keySet()) {
                if (teacherNameIdMap.get(key).equals(student.getTeacherId())) {
                    teacherComboBox.setSelectedItem(key);
                    break;
                }
            }
        }
        
        if (student != null) {
            nameField.setText(student.getName());
            departmentField.setText(student.getDepartment());
            majorField.setText(student.getMajor());
            classNameField.setText(student.getClassName());
            scoreField.setText(String.valueOf(student.getScore()));
            skillsArea.setText(student.getSkills());
        }
        
        if (student == null) {
            formPanel.add(new JLabel("用户名:"));
            formPanel.add(usernameField);
            formPanel.add(new JLabel("密码:"));
            formPanel.add(passwordField);
        }
        
        formPanel.add(new JLabel("姓名:"));
        formPanel.add(nameField);
        formPanel.add(new JLabel("院系:"));
        formPanel.add(departmentField);
        formPanel.add(new JLabel("专业:"));
        formPanel.add(majorField);
        formPanel.add(new JLabel("班级:"));
        formPanel.add(classNameField);
        formPanel.add(new JLabel("负责教师:"));
        formPanel.add(teacherComboBox);
        formPanel.add(new JLabel("成绩:"));
        formPanel.add(scoreField);
        formPanel.add(new JLabel("擅长技能:"));
        formPanel.add(new JScrollPane(skillsArea));
        
        // 按钮面板
        JPanel buttonPanel = new JPanel();
        JButton submitButton = new JButton("提交");
        JButton cancelButton = new JButton("取消");
        buttonPanel.add(submitButton);
        buttonPanel.add(cancelButton);
        
        // 添加到对话框
        dialog.add(formPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        
        // 提交按钮事件
        submitButton.addActionListener(e -> {
            // 验证输入
            String name = nameField.getText().trim();
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "请输入姓名！", "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            try {
                float score = Float.parseFloat(scoreField.getText().trim());
                if (score < 0 || score > 100) {
                    throw new NumberFormatException();
                }
                
                // 创建或更新学生对象
                Student newStudent = student == null ? new Student() : student;
                newStudent.setName(name);
                newStudent.setDepartment(departmentField.getText().trim());
                newStudent.setMajor(majorField.getText().trim());
                newStudent.setClassName(classNameField.getText().trim());
                String selectedTeacher = (String) teacherComboBox.getSelectedItem();
                newStudent.setTeacherId(teacherNameIdMap.get(selectedTeacher));
                newStudent.setScore(score);
                newStudent.setSkills(skillsArea.getText().trim());
                
                boolean success;
                if (student == null) {
                    // 先创建用户账号
                    String username = usernameField.getText().trim();
                    String password = new String(passwordField.getPassword());
                    
                    if (username.isEmpty() || password.isEmpty()) {
                        JOptionPane.showMessageDialog(dialog, "请输入用户名和密码！", "错误", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    
                    try (Connection conn = DBUtil.getConnection()) {
                        // 检查用户名是否已存在
                        String checkSql = "SELECT COUNT(*) FROM users WHERE username = ?";
                        PreparedStatement checkStmt = conn.prepareStatement(checkSql);
                        checkStmt.setString(1, username);
                        ResultSet rs = checkStmt.executeQuery();
                        if (rs.next() && rs.getInt(1) > 0) {
                            JOptionPane.showMessageDialog(dialog, "用户名已存在！", "错误", JOptionPane.ERROR_MESSAGE);
                            return;
                        }
                        
                        // 创建用户账号
                        String userSql = "INSERT INTO users (username, password, role) VALUES (?, ?, 1)";
                        PreparedStatement userStmt = conn.prepareStatement(userSql, Statement.RETURN_GENERATED_KEYS);
                        userStmt.setString(1, username);
                        userStmt.setString(2, password);
                        userStmt.executeUpdate();
                        
                        // 获取新创建的用户ID
                        ResultSet generatedKeys = userStmt.getGeneratedKeys();
                        if (generatedKeys.next()) {
                            int userId = generatedKeys.getInt(1);
                            newStudent.setUserId(userId);
                            success = StudentManager.addStudent(newStudent);
                        } else {
                            success = false;
                        }
                    } catch (SQLException ex) {
                        ex.printStackTrace();
                        success = false;
                    }
                } else {
                    success = StudentManager.updateStudent(newStudent);
                }
                
                if (success) {
                    JOptionPane.showMessageDialog(dialog, "操作成功！");
                    dialog.dispose();
                    loadStudents();
                } else {
                    JOptionPane.showMessageDialog(dialog, "操作失败！", "错误", JOptionPane.ERROR_MESSAGE);
                }
                
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "请输入有效的成绩（0-100）！", "错误", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        // 取消按钮事件
        cancelButton.addActionListener(e -> dialog.dispose());
        
        // 显示对话框
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }
} 