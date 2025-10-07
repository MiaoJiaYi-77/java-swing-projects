package view.student;

import dao.StudentDao;
import dao.impl.StudentDaoImpl;
import entity.Student;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * 学生个人信息面板
 */
public class StudentInfoPanel extends JPanel {
    private Student student;
    private StudentDao studentDao = new StudentDaoImpl();
    private JTextField nameField;
    private JTextField departmentField;
    private JTextField majorField;
    private JTextField classNameField;
    private JTextField teacherNameField;
    private JTextArea skillsArea;
    private JButton editButton;
    private JButton saveButton;
    
    public StudentInfoPanel(Student student) {
        this.student = student;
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
        nameField = new JTextField(student.getName(), 20);
        nameField.setEditable(false);
        formPanel.add(nameField, gbc);
        
        // 院系
        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(new JLabel("院系:"), gbc);
        
        gbc.gridx = 1;
        departmentField = new JTextField(student.getDepartment(), 20);
        departmentField.setEditable(false);
        formPanel.add(departmentField, gbc);
        
        // 专业
        gbc.gridx = 0;
        gbc.gridy = 2;
        formPanel.add(new JLabel("专业:"), gbc);
        
        gbc.gridx = 1;
        majorField = new JTextField(student.getMajor(), 20);
        majorField.setEditable(false);
        formPanel.add(majorField, gbc);
        
        // 班级
        gbc.gridx = 0;
        gbc.gridy = 3;
        formPanel.add(new JLabel("班级:"), gbc);
        
        gbc.gridx = 1;
        classNameField = new JTextField(student.getClassName(), 20);
        classNameField.setEditable(false);
        formPanel.add(classNameField, gbc);
        
        // 指导教师
        gbc.gridx = 0;
        gbc.gridy = 4;
        formPanel.add(new JLabel("指导教师:"), gbc);
        
        gbc.gridx = 1;
        teacherNameField = new JTextField(student.getTeacherName(), 20);
        teacherNameField.setEditable(false);
        formPanel.add(teacherNameField, gbc);
        
        // 擅长技能
        gbc.gridx = 0;
        gbc.gridy = 5;
        formPanel.add(new JLabel("擅长技能:"), gbc);
        
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1;
        skillsArea = new JTextArea(student.getSkills(), 5, 20);
        skillsArea.setLineWrap(true);
        skillsArea.setEditable(false);
        formPanel.add(new JScrollPane(skillsArea), gbc);
        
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
        majorField.setEditable(editable);
        classNameField.setEditable(editable);
        skillsArea.setEditable(editable);
        
        editButton.setEnabled(!editable);
        saveButton.setEnabled(editable);
    }
    
    /**
     * 保存个人信息
     */
    private void saveInfo() {
        student.setDepartment(departmentField.getText().trim());
        student.setMajor(majorField.getText().trim());
        student.setClassName(classNameField.getText().trim());
        student.setSkills(skillsArea.getText().trim());
        
        int result = studentDao.update(student);
        if (result > 0) {
            JOptionPane.showMessageDialog(this, "保存成功", "提示", JOptionPane.INFORMATION_MESSAGE);
            setEditable(false);
        } else {
            JOptionPane.showMessageDialog(this, "保存失败", "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
} 