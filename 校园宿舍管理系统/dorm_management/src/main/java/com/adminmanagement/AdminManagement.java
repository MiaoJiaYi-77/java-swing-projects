package com.adminmanagement;

import com.example.MainJFrame;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class AdminManagement extends JFrame {

    private JPanel mainPanel;
    private JButton addButton;
    private JButton deleteButton;
    private JButton findButton;
    private JButton updateButton;
    private JButton returnButton;

    public AdminManagement() {
        setTitle("宿舍管理员管理系统");
        setSize(400, 300);
        //设置界面居中
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        mainPanel = new JPanel();
        setContentPane(mainPanel);
        mainPanel.setLayout(null);

        addButton = new JButton("添加管理员");
        addButton.setBounds(50, 50, 300, 30);
        mainPanel.add(addButton);

        deleteButton = new JButton("删除管理员");
        deleteButton.setBounds(50, 90, 300, 30);
        mainPanel.add(deleteButton);

        findButton = new JButton("查找管理员");
        findButton.setBounds(50, 130, 300, 30);
        mainPanel.add(findButton);

        updateButton = new JButton("修改管理员");
        updateButton.setBounds(50, 170, 300, 30);
        mainPanel.add(updateButton);

        returnButton=new JButton("返回主页面");
        returnButton.setBounds(50,210,300,30);
        mainPanel.add(returnButton);

        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new AddAdmin();
            }
        });

        deleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new DeleteAdmin();
            }
        });

        findButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new FindAdmin();
            }
        });

        updateButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new UpdateAdmin();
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

