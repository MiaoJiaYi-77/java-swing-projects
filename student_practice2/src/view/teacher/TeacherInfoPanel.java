package view.teacher;

import dao.TeacherDao;
import dao.impl.TeacherDaoImpl;
import entity.Teacher;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * 教师个人信息面板
 */
public class TeacherInfoPanel extends JPanel {
    private Teacher teacher;
    private TeacherDao teacherDao = new TeacherDaoImpl();
    private JTextField nameField;
    private JTextField departmentField;
    private JTextField titleField;
    private JButton editButton;
    private JButton saveButton;
    
    public TeacherInfoPanel(Teacher teacher) {
        this.teacher = teacher;
        setLayout(new BorderLayout());
        
        // 创建标题面板
        JPanel titlePanel = new JPanel();
        JLabel titleLabel = new JLabel("个人信息");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 24));
        titlePanel.add(titleLabel);
        add(titlePanel, BorderLayout.NORTH);
        
        // 创建表单面板
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        
        // 姓名
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(new JLabel("姓名:"), gbc);
        
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;
        nameField = new JTextField(teacher.getName(), 20);
        nameField.setEditable(false);
        formPanel.add(nameField, gbc);
        
        // 院系
        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(new JLabel("院系:"), gbc);
        
        gbc.gridx = 1;
        departmentField = new JTextField(teacher.getDepartment(), 20);
        departmentField.setEditable(false);
        formPanel.add(departmentField, gbc);
        
        // 职称
        gbc.gridx = 0;
        gbc.gridy = 2;
        formPanel.add(new JLabel("职称:"), gbc);
        
        gbc.gridx = 1;
        titleField = new JTextField(teacher.getTitle(), 20);
        titleField.setEditable(false);
        formPanel.add(titleField, gbc);
        
        add(formPanel, BorderLayout.CENTER);
        
        // 创建按钮面板
        JPanel buttonPanel = new JPanel();
        
        // 编辑按钮
        editButton = new JButton("编辑");
        editButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                setEditable(true);
            }
        });
        buttonPanel.add(editButton);
        
        // 保存按钮
        saveButton = new JButton("保存");
        saveButton.setEnabled(false);
        saveButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                saveInfo();
            }
        });
        buttonPanel.add(saveButton);
        
        add(buttonPanel, BorderLayout.SOUTH);
    }
    
    /**
     * 设置表单是否可编辑
     */
    private void setEditable(boolean editable) {
        departmentField.setEditable(editable);
        titleField.setEditable(editable);
        
        editButton.setEnabled(!editable);
        saveButton.setEnabled(editable);
    }
    
    /**
     * 保存个人信息
     */
    private void saveInfo() {
        teacher.setDepartment(departmentField.getText().trim());
        teacher.setTitle(titleField.getText().trim());
        
        int result = teacherDao.update(teacher);
        if (result > 0) {
            JOptionPane.showMessageDialog(this, "保存成功", "提示", JOptionPane.INFORMATION_MESSAGE);
            setEditable(false);
        } else {
            JOptionPane.showMessageDialog(this, "保存失败", "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
} 