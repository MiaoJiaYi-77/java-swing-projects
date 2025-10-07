package com.stuinfomanagement;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class AddStudent extends JFrame {
    private JPanel panel;
    private JTextField nameField;
    private JTextField studentIdField;
    private JTextField genderField;
    private JTextField ageField;
    private JTextField contactField;
    private JButton addButton;

    public AddStudent() {
        setTitle("添加学生");
        setSize(300, 300);
        //设置界面居中
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        panel = new JPanel();
        setContentPane(panel);
        panel.setLayout(null);

        JLabel nameLabel = new JLabel("姓名:");
        nameLabel.setBounds(10, 20, 80, 25);
        panel.add(nameLabel);

        nameField = new JTextField(20);
        nameField.setBounds(100, 20, 165, 25);
        panel.add(nameField);

        JLabel studentIdLabel = new JLabel("学号:");
        studentIdLabel.setBounds(10, 60, 80, 25);
        panel.add(studentIdLabel);

        studentIdField = new JTextField(20);
        studentIdField.setBounds(100, 60, 165, 25);
        panel.add(studentIdField);

        JLabel genderLabel = new JLabel("性别:");
        genderLabel.setBounds(10, 100, 80, 25);
        panel.add(genderLabel);

        genderField = new JTextField(20);
        genderField.setBounds(100, 100, 165, 25);
        panel.add(genderField);

        JLabel ageLabel = new JLabel("年龄:");
        ageLabel.setBounds(10, 140, 80, 25);
        panel.add(ageLabel);

        ageField = new JTextField(20);
        ageField.setBounds(100, 140, 165, 25);
        panel.add(ageField);

        JLabel contactLabel = new JLabel("联系方式:");
        contactLabel.setBounds(10, 180, 80, 25);
        panel.add(contactLabel);

        contactField = new JTextField(20);
        contactField.setBounds(100, 180, 165, 25);
        panel.add(contactField);

        addButton = new JButton("添加");
        addButton.setBounds(100, 220, 80, 25);
        panel.add(addButton);

        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Student student = new Student();
                student.setName(nameField.getText());
                student.setStudentId(studentIdField.getText());
                student.setGender(genderField.getText());
                student.setAge(Integer.parseInt(ageField.getText()));
                student.setContact(contactField.getText());

                StudentDAO dao = new StudentDAO();
                //点击添加后将文本框设置为空
                nameField.setText("");
                studentIdField.setText("");
                genderField.setText("");
                ageField.setText("");
                contactField.setText("");
                if (dao.addStudent(student)) {
                    JOptionPane.showMessageDialog(null, "学生添加成功!");
                } else {
                    JOptionPane.showMessageDialog(null, "学生添加失败!");
                }
            }
        });

        setVisible(true);
    }
}

