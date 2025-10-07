package com.记账管理;

import com.example.MainFrame;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class ExpenseFrame extends JFrame {

    public ExpenseFrame() {
        setTitle("记账管理页面");
        setSize(600, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // 创建主面板
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new GridLayout(3, 2, 10, 10)); // 设置网格布局，3行2列，间距10像素

        // 创建按钮
        JButton addExpenseButton = new JButton("添加支出");
        JButton addIncomeButton = new JButton("添加收入");
        JButton viewRecordsButton = new JButton("查看记录");
        JButton editExpenseButton = new JButton("修改支出");
        JButton editIncomeButton = new JButton("修改收入");
        JButton exportRecordsButton = new JButton("导出记录");
        JButton importRecordsButton = new JButton("导入记录");
        JButton returnButton = new JButton("返回主页面");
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
                new AddExpenseFrame().setVisible(true);
            }
        });

        addIncomeButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new AddIncomeFrame().setVisible(true);
            }
        });

        viewRecordsButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new ViewRecordsFrame().setVisible(true);
            }
        });

        editExpenseButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String input = JOptionPane.showInputDialog("请输入要修改的支出记录ID:");
                if (input != null && !input.isEmpty()) {
                    int id = Integer.parseInt(input);
                    new EditExpenseFrame(id).setVisible(true);
                }
            }
        });

        editIncomeButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String input = JOptionPane.showInputDialog("请输入要修改的收入记录ID:");
                if (input != null && !input.isEmpty()) {
                    int id = Integer.parseInt(input);
                    new EditIncomeFrame(id).setVisible(true);
                }
            }
        });

        exportRecordsButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new ExportRecordsFrame().exportRecords();
            }
        });

        importRecordsButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new ImportRecordsFrame().importRecords();
            }
        });
        returnButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // 关闭当前窗口
                dispose();
                // 打开主页面
                new MainFrame().setVisible(true);
            }
        });
        // 添加主面板到内容面板
        getContentPane().add(mainPanel);
    }

    // 主方法
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new ExpenseFrame().setVisible(true);
            }
        });
    }
}
