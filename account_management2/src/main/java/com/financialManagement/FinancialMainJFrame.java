package com.financialManagement;

import com.center.MainJFrame;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class FinancialMainJFrame extends JFrame {

    public FinancialMainJFrame() {
        setTitle("账志报表管理");
        setSize(300, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // 使用绝对布局管理器
        setLayout(null);

        // 创建按钮和面板
        JButton queryButton = new JButton("查询");
        queryButton.setFont(new Font("宋体", Font.PLAIN, 24));
        queryButton.setBounds(50, 50, 200, 50); // 设置按钮位置和大小
        queryButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new FindFinance().setVisible(true);
            }
        });
        add(queryButton);

        JButton addButton = new JButton("添加");
        addButton.setFont(new Font("宋体", Font.PLAIN, 24));
        addButton.setBounds(50, 110, 200, 50); // 设置按钮位置和大小
        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new AddFinance(FinancialMainJFrame.this).setVisible(true);
            }
        });
        add(addButton);

        JButton updateButton = new JButton("修改");
        updateButton.setFont(new Font("宋体", Font.PLAIN, 24));
        updateButton.setBounds(50, 170, 200, 50); // 设置按钮位置和大小
        updateButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new UpdateFinance().setVisible(true);
            }
        });
        add(updateButton);

        JButton returnButton = new JButton("返回主页面");
        returnButton.setFont(new Font("宋体", Font.PLAIN, 24));
        returnButton.setBounds(50, 230, 200, 50); // 设置按钮位置和大小
        returnButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
                new MainJFrame().setVisible(true);
            }
        });
        add(returnButton);

        JPanel panel = new JPanel();
        panel.setBounds(50, 150, 700, 400); // 设置面板位置和大小
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(panel);
    }

    public static void main(String[] args) {
        new FinancialMainJFrame().setVisible(true);
    }
}
