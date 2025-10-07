package com.stuinfomanagement;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class DeleteStudent extends JFrame {
    private JPanel panel;
    private JTextField studentIdField;
    private JButton deleteButton;

    public DeleteStudent() {
        setTitle("删除学生");
        setSize(300, 200);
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

        deleteButton = new JButton("删除");
        deleteButton.setBounds(100, 60, 80, 25);
        panel.add(deleteButton);

        deleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String studentId = studentIdField.getText();
                StudentDAO dao = new StudentDAO();
                studentIdField.setText("");
                if (dao.deleteStudent(studentId)) {
                    JOptionPane.showMessageDialog(null, "学生删除成功!");
                } else {
                    JOptionPane.showMessageDialog(null, "学生删除失败!");
                }
            }
        });

        setVisible(true);
    }
}

