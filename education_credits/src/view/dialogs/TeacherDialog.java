package view.dialogs;

import javax.swing.*;
import java.awt.*;
import java.sql.*;
import utils.DatabaseConnection;

public class TeacherDialog extends JDialog {
    private JTextField teacherNumberField;
    private JTextField nameField;
    private JComboBox<String> positionCombo;
    private boolean confirmed = false;
    private int teacherId = -1;
    private Frame owner;
    
    public TeacherDialog(Frame owner, String title, boolean modal) {
        super(owner, title, modal);
        this.owner = owner;
        initComponents();
    }
    
    public TeacherDialog(Frame owner, String title, boolean modal, int teacherId) {
        this(owner, title, modal);
        this.teacherId = teacherId;
        loadTeacherData();
    }
    
    private void initComponents() {
        setLayout(new BorderLayout());
        
        // 创建表单面板
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        
        // 工号
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(new JLabel("工号："), gbc);
        
        gbc.gridx = 1;
        teacherNumberField = new JTextField(20);
        formPanel.add(teacherNumberField, gbc);
        
        // 姓名
        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(new JLabel("姓名："), gbc);
        
        gbc.gridx = 1;
        nameField = new JTextField(20);
        formPanel.add(nameField, gbc);
        
        // 职位
        gbc.gridx = 0;
        gbc.gridy = 2;
        formPanel.add(new JLabel("职位："), gbc);
        
        gbc.gridx = 1;
        String[] positions = {"班主任", "辅导员", "任课教师"};
        positionCombo = new JComboBox<>(positions);
        formPanel.add(positionCombo, gbc);
        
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
    
    private void loadTeacherData() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT t.*, u.name " +
                        "FROM teachers t " +
                        "JOIN users u ON t.user_id = u.id " +
                        "WHERE t.id = ?";
            
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, teacherId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                teacherNumberField.setText(rs.getString("teacher_number"));
                nameField.setText(rs.getString("name"));
                positionCombo.setSelectedItem(rs.getString("position"));
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "加载教师数据失败：" + e.getMessage());
        }
    }
    
    private boolean validateInput() {
        if (teacherNumberField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "请输入工号");
            return false;
        }
        if (nameField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "请输入姓名");
            return false;
        }
        if (positionCombo.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "请选择职位");
            return false;
        }
        return true;
    }
    
    public boolean isConfirmed() {
        return confirmed;
    }
    
    public String getTeacherNumber() {
        return teacherNumberField.getText().trim();
    }
    
    public String getName() {
        return nameField.getText().trim();
    }
    
    public String getPosition() {
        return (String) positionCombo.getSelectedItem();
    }
} 