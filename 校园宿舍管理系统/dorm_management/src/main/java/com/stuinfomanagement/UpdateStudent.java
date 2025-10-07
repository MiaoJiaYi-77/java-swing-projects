package com.stuinfomanagement;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class UpdateStudent extends JFrame {
    private JPanel panel;
    private JTextField studentIdField;
    private JTextField nameField;
    private JTextField genderField;
    private JTextField ageField;
    private JTextField contactField;
    private JButton updateButton;

    public UpdateStudent() {
        setTitle("修改学生");
        setSize(400, 300);
        //设置界面居中
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        panel = new JPanel();
        setContentPane(panel);
        panel.setLayout(null);

        JLabel studentIdLabel = new JLabel("学号:");
        studentIdLabel.setBounds(10, 20, 80, 25);
        panel.add(studentIdLabel);

        studentIdField = new JTextField(20);
        studentIdField.setBounds(100, 20, 165, 25);
        panel.add(studentIdField);

        JLabel nameLabel = new JLabel("姓名:");
        nameLabel.setBounds(10, 60, 80, 25);
        panel.add(nameLabel);

        nameField = new JTextField(20);
        nameField.setBounds(100, 60, 165, 25);
        panel.add(nameField);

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

        updateButton = new JButton("修改");
        updateButton.setBounds(100, 220, 80, 25);
        panel.add(updateButton);

        updateButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Student student = new Student();
                student.setStudentId(studentIdField.getText());
                student.setName(nameField.getText());
                student.setGender(genderField.getText());
                student.setAge(Integer.parseInt(ageField.getText()));
                student.setContact(contactField.getText());

                StudentDAO dao = new StudentDAO();
                nameField.setText("");
                studentIdField.setText("");
                genderField.setText("");
                ageField.setText("");
                contactField.setText("");
                if (dao.updateStudent(student)) {
                    JOptionPane.showMessageDialog(null, "学生信息修改成功!");
                } else {
                    JOptionPane.showMessageDialog(null,"学生信息修改失败!");
                }
            }
        });

        setVisible(true);
    }
}
