package com.roominformanagement;

import com.example.MainJFrame;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class RoomInfoManagement extends JFrame {
    private JPanel mainPanel;
    private JButton addButton;
    private JButton deleteButton;
    private JButton findButton;
    private JButton updateButton;
    private JButton importButton;
    private JButton exportButton;
    private JButton returnButton;

    public RoomInfoManagement() {
        setTitle("宿舍信息管理系统");
        setSize(400, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        mainPanel = new JPanel();
        setContentPane(mainPanel);
        mainPanel.setLayout(null);

        addButton = new JButton("添加宿舍信息");
        addButton.setBounds(50, 50, 300, 30);
        mainPanel.add(addButton);

        deleteButton = new JButton("删除宿舍信息");
        addButton.setBounds(50, 90, 300, 30);
        mainPanel.add(deleteButton);

        findButton = new JButton("查找宿舍信息");
        findButton.setBounds(50, 130, 300, 30);
        mainPanel.add(findButton);

        updateButton = new JButton("修改宿舍信息");
        updateButton.setBounds(50, 170, 300, 30);
        mainPanel.add(updateButton);

        importButton = new JButton("导入宿舍信息");
        importButton.setBounds(50,210,300,30);
        mainPanel.add(importButton);

        exportButton = new JButton("导出宿舍信息");
        exportButton.setBounds(50,250,300,30);
        mainPanel.add(exportButton);

        returnButton = new JButton("返回主页面");
        returnButton.setBounds(50,290,300,30);
        mainPanel.add(returnButton);

        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new AddRoom();
            }
        });

        deleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new DeleteRoom();
            }
        });

        findButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new FindRoom();
            }
        });

        updateButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new UpdateRoom();
            }
        });

        importButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new ImportRooms();
            }
        });

        exportButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new ExportRooms();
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
    }

}
