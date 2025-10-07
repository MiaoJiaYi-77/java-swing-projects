package com.stuinfomanagement;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class ImportStudents extends JFrame {
    private JPanel panel;
    private JButton importButton;

    public ImportStudents() {
        setTitle("导入学生信息");
        setSize(300, 150);
        //设置界面居中
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        panel = new JPanel();
        setContentPane(panel);
        panel.setLayout(null);

        importButton = new JButton("导入");
        importButton.setBounds(100, 60, 80, 25);
        panel.add(importButton);

        importButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                JFileChooser fileChooser = new JFileChooser();
                int returnValue = fileChooser.showOpenDialog(null);
                if (returnValue == JFileChooser.APPROVE_OPTION) {
                    String filePath = fileChooser.getSelectedFile().getPath();
                    importStudents(filePath);
                }
            }
        });

        setVisible(true);
    }

    private void importStudents(String filePath) {
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            StudentDAO dao = new StudentDAO();
            while ((line = br.readLine()) != null) {
                String[] data = line.split(",");
                Student student = new Student();
                student.setName(data[0]);
                student.setStudentId(data[1]);
                student.setGender(data[2]);
                student.setAge(Integer.parseInt(data[3]));
                student.setContact(data[4]);
                dao.addStudent(student);
            }
            JOptionPane.showMessageDialog(null, "学生信息导入成功!");
        } catch (IOException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "学生信息导入失败!");
        }
    }
}

