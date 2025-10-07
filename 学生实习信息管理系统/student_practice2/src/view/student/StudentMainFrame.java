package view.student;

import dao.StudentDao;
import dao.impl.StudentDaoImpl;
import entity.Student;
import entity.User;
import view.LoginFrame;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * 学生主界面
 */
public class StudentMainFrame extends JFrame {
    private User user;
    private Student student;
    private StudentDao studentDao = new StudentDaoImpl();
    private JPanel contentPanel;
    private CardLayout cardLayout;

    public StudentMainFrame(User user) {
        this.user = user;
        // 加载学生信息
        this.student = studentDao.findByUserId(user.getId());

        // 设置窗口标题
        setTitle("学生实习信息管理系统 - 学生端");
        // 设置窗口大小
        setSize(1000, 600);
        // 设置窗口居中显示
        setLocationRelativeTo(null);
        // 设置关闭窗口时退出程序
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // 创建菜单栏
        JMenuBar menuBar = new JMenuBar();
        setJMenuBar(menuBar);

        // 个人信息菜单
        JMenu profileMenu = new JMenu("个人信息");
        menuBar.add(profileMenu);

        JMenuItem viewProfileItem = new JMenuItem("查看个人信息");
        viewProfileItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cardLayout.show(contentPanel, "info");
            }
        });
        profileMenu.add(viewProfileItem);

        // 简历管理菜单
        JMenu resumeMenu = new JMenu("简历管理");
        menuBar.add(resumeMenu);

        JMenuItem resumeItem = new JMenuItem("简历管理");
        resumeItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cardLayout.show(contentPanel, "resume");
            }
        });
        resumeMenu.add(resumeItem);

        // 实习岗位菜单
        JMenu jobMenu = new JMenu("实习岗位");
        menuBar.add(jobMenu);

        JMenuItem jobItem = new JMenuItem("岗位管理");
        jobItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cardLayout.show(contentPanel, "job");
            }
        });
        jobMenu.add(jobItem);

        // 任务管理菜单
        JMenu taskMenu = new JMenu("任务管理");
        menuBar.add(taskMenu);

        JMenuItem taskItem = new JMenuItem("任务管理");
        taskItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cardLayout.show(contentPanel, "task");
            }
        });
        taskMenu.add(taskItem);

        // 日志管理菜单
        JMenu journalMenu = new JMenu("日志管理");
        menuBar.add(journalMenu);

        JMenuItem journalItem = new JMenuItem("日志管理");
        journalItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cardLayout.show(contentPanel, "journal");
            }
        });
        journalMenu.add(journalItem);

        // 讨论区菜单
        JMenu discussionMenu = new JMenu("讨论区");
        menuBar.add(discussionMenu);

        JMenuItem discussionItem = new JMenuItem("讨论区");
        discussionItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cardLayout.show(contentPanel, "discussion");
            }
        });
        discussionMenu.add(discussionItem);

        // 系统菜单
        JMenu systemMenu = new JMenu("系统");
        menuBar.add(systemMenu);

        JMenuItem logoutItem = new JMenuItem("退出登录");
        logoutItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                logout();
            }
        });
        systemMenu.add(logoutItem);

        // 创建内容面板
        contentPanel = new JPanel();
        cardLayout = new CardLayout();
        contentPanel.setLayout(cardLayout);

        // 添加各个功能面板
        contentPanel.add(new StudentInfoPanel(student), "info");
        contentPanel.add(new StudentResumePanel(student), "resume");
        contentPanel.add(new StudentJobPanel(student), "job");
        contentPanel.add(new StudentTaskPanel(student), "task");
        contentPanel.add(new StudentJournalPanel(student), "journal");
        contentPanel.add(new StudentDiscussionPanel(student), "discussion");

        // 默认显示个人信息面板
        cardLayout.show(contentPanel, "info");

        // 添加内容面板
        add(contentPanel);
    }

    /**
     * 退出登录
     */
    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(this, "确定要退出登录吗？", "确认",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            dispose();
            new LoginFrame().setVisible(true);
        }
    }
} 