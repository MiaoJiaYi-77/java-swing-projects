package com.stuinfomanagement;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class FindStudent extends JFrame {
    private JPanel panel;
    private JTextField studentIdField;
    private JButton findButton;
    private JTextArea resultArea;

    public FindStudent() {
        setTitle("查找学生");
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

        findButton = new JButton("查找");
        findButton.setBounds(100, 60, 80, 25);
        panel.add(findButton);

        resultArea = new JTextArea();
        resultArea.setBounds(10, 100, 360, 150);
        resultArea.setEditable(false);
        panel.add(resultArea);

        findButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String studentId = studentIdField.getText();
                StudentDAO dao = new StudentDAO();
                studentIdField.setText("");
                Student student = dao.findStudent(studentId);
                if (student != null) {
                    resultArea.setText("ID: " + student.getId() + "\n"
                            + "姓名: " + student.getName() + "\n"
                            + "学号: " + student.getStudentId() + "\n"
                            + "性别: " + student.getGender() + "\n"
                            + "年龄: " + student.getAge() + "\n"
                            + "联系方式: " + student.getContact());
                } else {
                    resultArea.setText("未找到学生!");
                }
            }
        });

        setVisible(true);
    }
}
