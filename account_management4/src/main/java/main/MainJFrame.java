package main;

import account.AccountJPanel;
import bill.IncomeJPanel;
import warn.Warn;
import type.TypeJPanel;
import bill.ExpenseJPanel;
import finance.FinanceJPanel;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class MainJFrame extends JFrame {
    private JTabbedPane tabbedPane;

    public MainJFrame() {
        setTitle("个人记账管理系统");
        setSize(700, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        tabbedPane = new JTabbedPane(JTabbedPane.LEFT); // 设置选项卡位置为左侧

        tabbedPane.addTab("账户管理", new AccountJPanel());
        tabbedPane.addTab("支出管理", new ExpenseJPanel());
        tabbedPane.addTab("收入管理", new IncomeJPanel());
        tabbedPane.addTab("科目管理", new TypeJPanel());
        tabbedPane.addTab("财志报表管理", new FinanceJPanel());
        tabbedPane.addTab("预警管理", new Warn());

        add(tabbedPane, BorderLayout.WEST); // 将选项卡面板添加到布局的西侧

        JMenuBar menuBar = new JMenuBar();
        setJMenuBar(menuBar);

        JMenu fileMenu = new JMenu("关于系统");
        menuBar.add(fileMenu);

        JMenuItem exitMenuItem = new JMenuItem("返回登陆");
        fileMenu.add(exitMenuItem);

        JMenuItem refreshMenuItem=new JMenuItem("刷新");
        fileMenu.add(refreshMenuItem);


        refreshMenuItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new MainJFrame().setVisible(true);
            }
        });
        exitMenuItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
                new PersonalFinanceLogin().setVisible(true);

            }
        });
    }

    public static void main(String[] args) {
        new MainJFrame().setVisible(true);
    }
}
