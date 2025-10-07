package com.example;

import com.科目管理.CategoryFrame;
import com.记账管理.ExpenseFrame;
import com.财志报表管理.LedgerFrame;
import com.账户管理.AccountFrame;
import com.预警管理.ExpenseAlertApp;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class MainFrame extends JFrame {
    public MainFrame() {
        setTitle("个人记账管理系统");
        setSize(500, 250);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // 创建顶部标题面板
        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new FlowLayout());
        JLabel titleLabel = new JLabel("个人记账管理系统");
        titleLabel.setFont(new Font("宋体", Font.BOLD, 24));
        titlePanel.add(titleLabel);

        // 创建按钮面板
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new GridLayout(3, 2, 10, 10));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 创建账户管理按钮
        JButton accountButton = createButton("账户管理", new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new AccountFrame().setVisible(true);
            }
        });
        buttonPanel.add(accountButton);

        // 创建账单管理按钮
        JButton expenseButton = createButton("账单管理", new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new ExpenseFrame().setVisible(true);
            }
        });
        buttonPanel.add(expenseButton);


        // 创建科目管理按钮
        JButton categoryButton = createButton("科目管理", new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new CategoryFrame().setVisible(true);
            }
        });
        buttonPanel.add(categoryButton);

        //创建财智报表按钮
        JButton ledgerButton = createButton("财志报表管理", new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new LedgerFrame().setVisible(true);
            }
        });
        buttonPanel.add(ledgerButton);

        // 创建预警管理按钮
        JButton warningButton = createButton("预警管理", new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new ExpenseAlertApp().setVisible(true);
            }
        });
        buttonPanel.add(warningButton);

        // 创建系统退出按钮
        JButton exitButton = createButton("退出", new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                System.exit(0);
            }
        });
        buttonPanel.add(exitButton);

        // 将面板添加到主界面
        setLayout(new BorderLayout());
        add(titlePanel, BorderLayout.NORTH);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    //创建按钮的方法
    private JButton createButton(String text, ActionListener actionListener) {
        JButton button = new JButton(text);
        button.setFont(new Font("宋体", Font.PLAIN, 18));
        button.addActionListener(actionListener);
        button.setBackground(new Color(60, 179, 113));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        return button;
    }

    // 主方法
    public static void main(String[] args) {
        new MainFrame().setVisible(true);
    }
}
