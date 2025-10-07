package view.dialogs;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.*;
import utils.DatabaseConnection;

public class StudentDialog extends JDialog {
    private JTextField studentNumberField;
    private JTextField nameField;
    private JComboBox<String> classCombo;
    private boolean confirmed = false;
    private int studentId = -1;
    private Frame owner;
    
    public StudentDialog(Frame owner, String title, boolean modal) {
        super(owner, title, modal);
        this.owner = owner;
        initComponents();
        loadClassData();
    }
    
    public StudentDialog(Frame owner, String title, boolean modal, int studentId) {
        this(owner, title, modal);
        this.studentId = studentId;
        loadStudentData();
    }
    
    private void initComponents() {
        setLayout(new BorderLayout());
        
        // 创建表单面板
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        
        // 学号
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(new JLabel("学号："), gbc);
        
        gbc.gridx = 1;
        studentNumberField = new JTextField(20);
        formPanel.add(studentNumberField, gbc);
        
        // 姓名
        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(new JLabel("姓名："), gbc);
        
        gbc.gridx = 1;
        nameField = new JTextField(20);
        formPanel.add(nameField, gbc);
        
        // 班级
        gbc.gridx = 0;
        gbc.gridy = 2;
        formPanel.add(new JLabel("班级："), gbc);
        
        gbc.gridx = 1;
        classCombo = new JComboBox<>();
        formPanel.add(classCombo, gbc);
        
        // 按钮面板
        JPanel buttonPanel = new JPanel();
        JButton confirmButton = new JButton("确定");
        JButton cancelButton = new JButton("取消");
        
        confirmButton.addActionListener(e -> {
            if (validateInput()) {
                confirmed = true;
                dispose();
            }
        });
        
        cancelButton.addActionListener(e -> dispose());
        
        buttonPanel.add(confirmButton);
        buttonPanel.add(cancelButton);
        
        // 添加到主面板
        add(formPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
        
        pack();
        setLocationRelativeTo(owner);
    }
    
    private void loadClassData() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT id, class_name FROM classes ORDER BY class_name";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                classCombo.addItem(rs.getString("class_name"));
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "加载班级数据失败：" + e.getMessage());
        }
    }
    
    private void loadStudentData() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT s.*, u.name, c.class_name, c.monitor_id " +
                        "FROM students s " +
                        "JOIN users u ON s.user_id = u.id " +
                        "JOIN classes c ON s.class_id = c.id " +
                        "WHERE s.id = ?";
            
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, studentId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                studentNumberField.setText(rs.getString("student_number"));
                nameField.setText(rs.getString("name"));
                classCombo.setSelectedItem(rs.getString("class_name"));
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "加载学生数据失败：" + e.getMessage());
        }
    }
    
    private boolean validateInput() {
        if (studentNumberField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "请输入学号");
            return false;
        }
        if (nameField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "请输入姓名");
            return false;
        }
        if (classCombo.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "请选择班级");
            return false;
        }
        return true;
    }
    
    public boolean isConfirmed() {
        return confirmed;
    }
    
    public String getStudentNumber() {
        return studentNumberField.getText().trim();
    }
    
    public String getName() {
        return nameField.getText().trim();
    }
    
    public String getClassName() {
        return (String) classCombo.getSelectedItem();
    }
} 