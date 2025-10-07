package com.stuinfomanagement;

import com.example.MainJFrame;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class StuInfoManagement extends JFrame {
    private JPanel panel;
    private JButton addStudentButton;
    private JButton deleteStudentButton;
    private JButton findStudentButton;
    private JButton updateStudentButton;
    private JButton importStudentButton;
    private JButton exportStudentButton;
    private JButton returnButton;

    public StuInfoManagement() {
        setTitle("学生信息管理系统");
        setSize(400, 350);
        //设置界面居中
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        panel = new JPanel();
        setContentPane(panel);
        panel.setLayout(null);

        addStudentButton = new JButton("添加学生");
        addStudentButton.setBounds(100, 20, 200, 25);
        panel.add(addStudentButton);

        deleteStudentButton = new JButton("删除学生");
        deleteStudentButton.setBounds(100, 60, 200, 25);
        panel.add(deleteStudentButton);

        findStudentButton = new JButton("查找学生");
        findStudentButton.setBounds(100, 100, 200, 25);
        panel.add(findStudentButton);

        updateStudentButton = new JButton("修改学生");
        updateStudentButton.setBounds(100, 140, 200, 25);
        panel.add(updateStudentButton);

        importStudentButton = new JButton("导入学生信息");
        importStudentButton.setBounds(100, 180, 200, 25);
        panel.add(importStudentButton);

        exportStudentButton = new JButton("导出学生信息");
        exportStudentButton.setBounds(100, 220, 200, 25);
        panel.add(exportStudentButton);

        returnButton=new JButton("返回主页面");
        returnButton.setBounds(100,260,200,25);
        panel.add(returnButton);

        addStudentButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new AddStudent();
            }
        });

        deleteStudentButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new DeleteStudent();
            }
        });

        findStudentButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new FindStudent();
            }
        });

        updateStudentButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new UpdateStudent();
            }
        });

        importStudentButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new ImportStudents();
            }
        });

        exportStudentButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new ExportStudents();
            }
        });
        returnButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // 关闭当前窗口
                dispose();
                // 打开主页面
                new MainJFrame().setVisible(true);
            }
        });
        setVisible(true);
    }

}

