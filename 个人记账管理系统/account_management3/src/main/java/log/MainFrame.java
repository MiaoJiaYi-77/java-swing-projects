package log;

import category.Category;
import expense.Expense;
import finance.Finance;
import account.Account;
import alert.Alert;
import income.Income;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class MainFrame extends JFrame {
    private JTabbedPane tabbedPane;

    public MainFrame() {
        setTitle("个人记账管理系统");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        tabbedPane = new JTabbedPane();

        tabbedPane.addTab("科目管理", new Category());
        tabbedPane.addTab("支出管理", new Expense());
        tabbedPane.addTab("收入管理", new Income());
        tabbedPane.addTab("账户管理", new Account());
        tabbedPane.addTab("财志报表管理", new Finance());
        tabbedPane.addTab("预警管理", new Alert());
        tabbedPane.addTab("帮助", new Help());

        add(tabbedPane, BorderLayout.CENTER);




    }

    public static void main(String[] args) {
        new MainFrame().setVisible(true);
    }
}

