package com.center;

import com.categoryManagement.CategoryMainJFrame;
import com.billManagement.BillMainJFrame;
import com.financialManagement.FinancialMainJFrame;
import com.accountManagement.AccountMainJFrame;
import com.warnManagement.WarnMainJFrame;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class MainJFrame extends JFrame {
    public MainJFrame() {
        setTitle("个人记账管理系统");
        setSize(500, 250);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new FlowLayout());
        JLabel titleLabel = new JLabel("个人记账管理系统");
        titleLabel.setFont(new Font("宋体", Font.BOLD, 27));
        titlePanel.add(titleLabel);


        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new GridLayout(3, 2, 10, 10));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton accountButton = new JButton("管理账户");
        accountButton.setFont(new Font("宋体", Font.PLAIN, 24));
        accountButton.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        accountButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new AccountMainJFrame().setVisible(true);
            }
        });
        buttonPanel.add(accountButton);

        JButton billButton = new JButton("管理账单");
        billButton.setFont(new Font("宋体", Font.PLAIN, 24));
        billButton.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        billButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new BillMainJFrame().setVisible(true);
            }
        });
        buttonPanel.add(billButton);

        JButton categoryButton = new JButton("管理科目");
        categoryButton.setFont(new Font("宋体", Font.PLAIN, 24));
        categoryButton.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        categoryButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new CategoryMainJFrame().setVisible(true);
            }
        });
        buttonPanel.add(categoryButton);

        JButton financialButton = new JButton("财务报表");
        financialButton.setFont(new Font("宋体", Font.PLAIN, 24));
        financialButton.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        financialButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new FinancialMainJFrame().setVisible(true);
            }
        });
        buttonPanel.add(financialButton);

        JButton warnButton = new JButton("管理预警");
        warnButton.setFont(new Font("宋体", Font.PLAIN, 24));
        warnButton.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        warnButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new WarnMainJFrame().setVisible(true);
            }
        });
        buttonPanel.add(warnButton);

        JButton exitButton = new JButton("退出系统");
        exitButton.setFont(new Font("宋体", Font.PLAIN, 24));
        exitButton.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        exitButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                System.exit(0);
            }
        });
        buttonPanel.add(exitButton);

        setLayout(new BorderLayout());
        add(titlePanel, BorderLayout.NORTH);
        add(buttonPanel, BorderLayout.CENTER);
    }

    public static void main(String[] args) {
        new MainJFrame().setVisible(true);
    }
}
