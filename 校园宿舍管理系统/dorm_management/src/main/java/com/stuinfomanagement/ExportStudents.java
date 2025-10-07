package com.stuinfomanagement;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

public class ExportStudents extends JFrame {
    private JPanel panel;
    private JButton exportButton;

    public ExportStudents() {
        setTitle("导出学生信息");
        setSize(300, 150);
        //设置界面居中
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        panel = new JPanel();
        setContentPane(panel);
        panel.setLayout(null);

        exportButton = new JButton("导出");
        exportButton.setBounds(100, 60, 80, 25);
        panel.add(exportButton);

        exportButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                JFileChooser fileChooser = new JFileChooser();
                int returnValue = fileChooser.showSaveDialog(null);
                if (returnValue == JFileChooser.APPROVE_OPTION) {
                    String filePath = fileChooser.getSelectedFile().getPath();
                    exportStudents(filePath);
                }
            }
        });

        setVisible(true);
    }

    private void exportStudents(String filePath) {
        StudentDAO dao = new StudentDAO();
        List<Student> students = dao.getAllStudents();
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(filePath))) {
            for (Student student : students) {
                bw.write(student.getName() + "," + student.getStudentId() + "," + student.getGender() + "," + student.getAge() + "," + student.getContact());
                bw.newLine();
            }
            JOptionPane.showMessageDialog(null, "学生信息导出成功!");
        } catch (IOException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "学生信息导出失败!");
        }
    }
}

