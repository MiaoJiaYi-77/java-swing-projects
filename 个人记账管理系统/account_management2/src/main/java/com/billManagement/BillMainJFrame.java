package com.billManagement;

import com.center.MainJFrame;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class BillMainJFrame extends JFrame {

    public BillMainJFrame() {
        setTitle("记账管理页面");
        setSize(300, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(null);  // 设置为绝对布局

        // 创建主面板
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(null);  // 设置为绝对布局
        mainPanel.setBounds(0, 0, 600, 400);

        // 创建按钮
        JButton addExpenseButton = new JButton("添加支出");
        JButton addIncomeButton = new JButton("添加收入");
        JButton viewRecordsButton = new JButton("查看记录");
        JButton editExpenseButton = new JButton("修改支出");
        JButton editIncomeButton = new JButton("修改收入");
        JButton exportRecordsButton = new JButton("导出记录");
        JButton importRecordsButton = new JButton("导入记录");
        JButton returnButton = new JButton("返回主页面");

        // 设置按钮大小和位置
        addExpenseButton.setBounds(50, 30, 200, 30);
        addIncomeButton.setBounds(50, 70, 200, 30);
        viewRecordsButton.setBounds(50, 110, 200, 30);
        editExpenseButton.setBounds(50, 150, 200, 30);
        editIncomeButton.setBounds(50, 190, 200, 30);
        exportRecordsButton.setBounds(50, 230, 200, 30);
        importRecordsButton.setBounds(50, 270, 200, 30);
        returnButton.setBounds(50, 310, 200, 30);

        // 添加按钮到主面板
        mainPanel.add(addExpenseButton);
        mainPanel.add(addIncomeButton);
        mainPanel.add(viewRecordsButton);
        mainPanel.add(editExpenseButton);
        mainPanel.add(editIncomeButton);
        mainPanel.add(exportRecordsButton);
        mainPanel.add(importRecordsButton);
        mainPanel.add(returnButton);

        // 添加按钮的点击事件监听器
        addExpenseButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new AddExpense().setVisible(true);
            }
        });

        addIncomeButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new AddIncome().setVisible(true);
            }
        });

        viewRecordsButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new FindRecord().setVisible(true);
            }
        });

        editExpenseButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String input = JOptionPane.showInputDialog("请输入要修改的支出记录ID:");
                if (input != null && !input.isEmpty()) {
                    int id = Integer.parseInt(input);
                    new UpdateExpense(id).setVisible(true);
                }
            }
        });

        editIncomeButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String input = JOptionPane.showInputDialog("请输入要修改的收入记录ID:");
                if (input != null && !input.isEmpty()) {
                    int id = Integer.parseInt(input);
                    new UpdateIncome(id).setVisible(true);
                }
            }
        });

        exportRecordsButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new ExportRecord().exportRecords();
            }
        });

        importRecordsButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new ImportRecord().importRecords();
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

        // 添加主面板到内容面板
        getContentPane().add(mainPanel);
    }

    public static void main(String[] args) {
        new BillMainJFrame().setVisible(true);
    }
}
