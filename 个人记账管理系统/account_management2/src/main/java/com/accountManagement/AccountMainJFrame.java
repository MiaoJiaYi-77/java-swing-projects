package com.accountManagement;

import com.center.DatabaseConnection;
import com.center.MainJFrame;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class AccountMainJFrame extends JFrame {
    public static void main(String[] args) {
        new AccountMainJFrame().setVisible(true);
    }

    public AccountMainJFrame() {
        setTitle("账户管理");
        setSize(400, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(null);  // 设置为绝对布局

        JPanel panel = new JPanel();
        panel.setLayout(null);  // 设置为绝对布局
        panel.setBounds(0, 0, 400, 400);

        JButton addButton = new JButton("添加账户");
        JButton updateButton = new JButton("修改账户");
        JButton deleteButton = new JButton("删除账户");
        JButton findButton = new JButton("查找账户");
        JButton importButton = new JButton("导入账户");
        JButton exportButton = new JButton("导出账户");
        JButton returnButton = new JButton("返回主页面");

        findButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new FindAccount().setVisible(true);
            }
        });
        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new AddAccount().setVisible(true);
            }
        });

        updateButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new UpdateAccount().setVisible(true);
            }
        });

        deleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new DeleteAccount().setVisible(true);
            }
        });

        importButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new ImportAccount().setVisible(true);
            }
        });

        exportButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new ExportAccount().setVisible(true);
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

        // 设置按钮大小和位置
        addButton.setBounds(50, 30, 300, 30);
        updateButton.setBounds(50, 70, 300, 30);
        deleteButton.setBounds(50, 110, 300, 30);
        findButton.setBounds(50, 150, 300, 30);
        importButton.setBounds(50, 190, 300, 30);
        exportButton.setBounds(50, 230, 300, 30);
        returnButton.setBounds(50, 270, 300, 30);

        // 添加按钮到面板
        panel.add(addButton);
        panel.add(updateButton);
        panel.add(deleteButton);
        panel.add(findButton);
        panel.add(importButton);
        panel.add(exportButton);
        panel.add(returnButton);

        add(panel);
    }
}
