package com.absencemanagement;

import com.example.MainJFrame;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class AbsenceRecordManagement extends JFrame {

    private JPanel mainPanel;
    private JButton addButton;
    private JButton deleteButton;
    private JButton findButton;
    private JButton updateButton;
    private JButton returnButton;

    public AbsenceRecordManagement() {
        setTitle("缺勤记录管理系统");
        setSize(400, 350);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        mainPanel = new JPanel();
        setContentPane(mainPanel);
        mainPanel.setLayout(null);

        addButton = new JButton("添加缺勤记录");
        addButton.setBounds(50, 50, 300, 30);
        mainPanel.add(addButton);

        deleteButton = new JButton("删除缺勤记录");
        deleteButton.setBounds(50, 90, 300, 30);
        mainPanel.add(deleteButton);

        findButton = new JButton("查找缺勤记录");
        findButton.setBounds(50, 130, 300, 30);
        mainPanel.add(findButton);

        updateButton = new JButton("修改缺勤记录");
        updateButton.setBounds(50, 170, 300, 30);
        mainPanel.add(updateButton);

        returnButton=new JButton("返回主页面");
        returnButton.setBounds(50,210,300,30);
        mainPanel.add(returnButton);

        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new AddAbsenceRecord().setVisible(true);
            }
        });

        deleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new DeleteAbsenceRecord().setVisible(true);
            }
        });

        findButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new FindAbsenceRecord().setVisible(true);
            }
        });

        updateButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new UpdateAbsenceRecord().setVisible(true);
            }
        });

        returnButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
                new MainJFrame().setVisible(true);
            }
        });
    }
}

