package com.buildInfomanagement;

import com.example.MainJFrame;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class BuildInfoManagement extends JFrame {
    private JPanel panel;
    private JButton addDormitoryButton;
    private JButton deleteDormitoryButton;
    private JButton findDormitoryButton;
    private JButton updateDormitoryButton;
    private JButton importDormitoryButton;
    private JButton exportDormitoryButton;
    private JButton returnButton;

    public BuildInfoManagement() {
        setTitle("宿舍楼信息管理系统");
        setSize(400, 350);
        // 设置界面居中
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        panel = new JPanel();
        setContentPane(panel);
        panel.setLayout(null);

        addDormitoryButton = new JButton("添加宿舍楼信息");
        addDormitoryButton.setBounds(100, 20, 200, 25);
        panel.add(addDormitoryButton);

        deleteDormitoryButton = new JButton("删除宿舍楼信息");
        deleteDormitoryButton.setBounds(100, 60, 200, 25);
        panel.add(deleteDormitoryButton);

        findDormitoryButton = new JButton("查找宿舍楼信息");
        findDormitoryButton.setBounds(100, 100, 200, 25);
        panel.add(findDormitoryButton);

        updateDormitoryButton = new JButton("修改宿舍楼信息");
        updateDormitoryButton.setBounds(100, 140, 200, 25);
        panel.add(updateDormitoryButton);

        importDormitoryButton = new JButton("导入宿舍楼信息");
        importDormitoryButton.setBounds(100, 180, 200, 25);
        panel.add(importDormitoryButton);

        exportDormitoryButton = new JButton("导出宿舍楼信息");
        exportDormitoryButton.setBounds(100, 220, 200, 25);
        panel.add(exportDormitoryButton);

        returnButton=new JButton("返回主页面");
        returnButton.setBounds(100,260,200,25);
        panel.add(returnButton);

        addDormitoryButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new AddDormitory();
            }
        });

        deleteDormitoryButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new DeleteDormitory();
            }
        });

        findDormitoryButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new FindDormitory();
            }
        });

        updateDormitoryButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new UpdateDormitory();
            }
        });

        importDormitoryButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new ImportDormitories();
            }
        });

        exportDormitoryButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new ExportDormitories();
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
