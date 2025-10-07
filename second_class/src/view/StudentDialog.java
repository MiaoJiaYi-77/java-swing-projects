package view;

import model.User;
import util.DatabaseUtil;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class StudentDialog extends JDialog {
    private JTextField userIdField;
    private JTextField nameField;
    private JTextField collegeField;
    private JTextField majorField;
    private JTextField classNameField;
    private JPasswordField passwordField;
    
    private User student;

    public StudentDialog(JFrame parent, User student) {
        super(parent, "编辑学生信息", true);
        this.student = student;
        
        initializeUI();
        loadStudentData();
    }

    private void initializeUI() {
        setSize(400, 300);
        setLocationRelativeTo(getParent());
        setLayout(new BorderLayout());

        // 创建表单面板
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // 添加表单字段
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(new JLabel("学号："), gbc);
        gbc.gridx = 1;
        userIdField = new JTextField(20);
        userIdField.setEditable(false);
        formPanel.add(userIdField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(new JLabel("姓名："), gbc);
        gbc.gridx = 1;
        nameField = new JTextField(20);
        formPanel.add(nameField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        formPanel.add(new JLabel("密码："), gbc);
        gbc.gridx = 1;
        passwordField = new JPasswordField(20);
        formPanel.add(passwordField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        formPanel.add(new JLabel("学院："), gbc);
        gbc.gridx = 1;
        collegeField = new JTextField(20);
        formPanel.add(collegeField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 4;
        formPanel.add(new JLabel("专业："), gbc);
        gbc.gridx = 1;
        majorField = new JTextField(20);
        formPanel.add(majorField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 5;
        formPanel.add(new JLabel("班级："), gbc);
        gbc.gridx = 1;
        classNameField = new JTextField(20);
        formPanel.add(classNameField, gbc);

        // 创建按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton saveButton = new JButton("保存");
        JButton cancelButton = new JButton("取消");

        saveButton.addActionListener(e -> saveStudent());
        cancelButton.addActionListener(e -> dispose());

        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);

        // 添加面板到对话框
        add(new JScrollPane(formPanel), BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void loadStudentData() {
        userIdField.setText(student.getUserId());
        nameField.setText(student.getName());
        collegeField.setText(student.getCollege());
        majorField.setText(student.getMajor());
        classNameField.setText(student.getClassName());
    }

    private void saveStudent() {
        try {
            // 验证输入
            if (nameField.getText().trim().isEmpty()) {
                throw new IllegalArgumentException("姓名不能为空！");
            }

            String password = new String(passwordField.getPassword());
            
            // 保存到数据库
            try (Connection conn = DatabaseUtil.getConnection()) {
                String sql = password.isEmpty() ?
                    "UPDATE users SET name = ?, college = ?, major = ?, class_name = ? WHERE user_id = ?" :
                    "UPDATE users SET name = ?, college = ?, major = ?, class_name = ?, password = ? WHERE user_id = ?";
                
                try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                    stmt.setString(1, nameField.getText());
                    stmt.setString(2, collegeField.getText());
                    stmt.setString(3, majorField.getText());
                    stmt.setString(4, classNameField.getText());
                    
                    if (password.isEmpty()) {
                        stmt.setString(5, student.getUserId());
                    } else {
                        stmt.setString(5, password);
                        stmt.setString(6, student.getUserId());
                    }
                    
                    stmt.executeUpdate();
                }
                
                JOptionPane.showMessageDialog(this, "学生信息保存成功！");
                dispose();
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "保存失败：" + e.getMessage());
        }
    }
} 