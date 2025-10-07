package view.teacher;

import dao.TeacherDao;
import dao.impl.TeacherDaoImpl;
import entity.Teacher;
import entity.User;
import view.LoginFrame;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * 教师主界面
 */
public class TeacherMainFrame extends JFrame {
    private User user;
    private Teacher teacher;
    private TeacherDao teacherDao = new TeacherDaoImpl();
    private JPanel contentPanel;
    private CardLayout cardLayout;

    public TeacherMainFrame(User user) {
        this.user = user;
        // 加载教师信息
        this.teacher = teacherDao.findByUserId(user.getId());

        // 设置窗口标题
        setTitle("学生实习信息管理系统 - 教师端");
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

        // 学生管理菜单
        JMenu studentMenu = new JMenu("学生管理");
        menuBar.add(studentMenu);

        JMenuItem studentItem = new JMenuItem("学生管理");
        studentItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cardLayout.show(contentPanel, "student");
            }
        });
        studentMenu.add(studentItem);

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

        // 评分管理菜单
        JMenu scoreMenu = new JMenu("评分管理");
        menuBar.add(scoreMenu);

        JMenuItem scoreItem = new JMenuItem("评分管理");
        scoreItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cardLayout.show(contentPanel, "score");
            }
        });
        scoreMenu.add(scoreItem);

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
        contentPanel.add(new TeacherInfoPanel(teacher), "info");
        contentPanel.add(new TeacherStudentPanel(teacher), "student");
        contentPanel.add(new TeacherTaskPanel(teacher), "task");
        contentPanel.add(new TeacherScorePanel(teacher), "score");
        contentPanel.add(new TeacherDiscussionPanel(teacher), "discussion");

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