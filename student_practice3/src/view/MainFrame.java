package view;

import entity.User;
import view.resume.ResumeManagementPanel;
import view.application.ApplicationManagementPanel;
import view.forum.ForumPanel;
import view.teacher.TeacherStudentPanel;
import view.teacher.InternshipEvaluationPanel;
import view.company.CompanyPositionPanel;
import view.company.CompanyApplicationPanel;
import view.StudentManagementPanel;
import view.CompanyManagementPanel;
import view.InternshipManagementPanel;
import view.ScoreManagementPanel;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * 主界面类
 */
public class MainFrame extends JFrame {
    private JMenuBar menuBar;
    private JPanel contentPanel;
    private User currentUser;

    public MainFrame(User currentUser) {
        this.currentUser = currentUser;
        initComponents();
    }

    private void initComponents() {
        // 设置窗口标题和大小
        setTitle("学生实习信息管理系统");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // 创建菜单栏
        menuBar = new JMenuBar();
        createMenuBar();
        // 添加退出登录菜单
        JMenu exitMenu = new JMenu("退出登录");
        JMenuItem exitItem = new JMenuItem("返回登录界面");
        exitItem.addActionListener(e -> {
            dispose(); // 关闭主界面
            SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
        });
        exitMenu.add(exitItem);
        menuBar.add(Box.createHorizontalGlue()); // 推到最右
        menuBar.add(exitMenu);
        setJMenuBar(menuBar);

        // 创建内容面板
        contentPanel = new JPanel();
        contentPanel.setLayout(new BorderLayout());
        add(contentPanel);

        // 显示欢迎信息
        showWelcomeMessage();
    }

    private void createMenuBar() {
        // 根据用户角色创建不同的菜单
        switch (currentUser.getRole()) {
            case 1: // 学生
                createStudentMenu();
                break;
            case 2: // 教师
                createTeacherMenu();
                break;
            case 3: // 企业
                createCompanyMenu();
                break;
            case 4: // 管理员
                createAdminMenu();
                break;
        }
    }

    private void createStudentMenu() {
        // 简历管理菜单
        JMenu resumeMenu = new JMenu("简历管理");
        JMenuItem manageResume = new JMenuItem("管理简历");
        manageResume.addActionListener(e -> {
            contentPanel.removeAll();
            contentPanel.add(new ResumeManagementPanel(currentUser));
            contentPanel.revalidate();
            contentPanel.repaint();
        });
        resumeMenu.add(manageResume);

        // 实习申请菜单
        JMenu internshipMenu = new JMenu("实习申请");
        JMenuItem manageApplications = new JMenuItem("申请管理");
        manageApplications.addActionListener(e -> {
            contentPanel.removeAll();
            contentPanel.add(new ApplicationManagementPanel(currentUser));
            contentPanel.revalidate();
            contentPanel.repaint();
        });
        internshipMenu.add(manageApplications);

        // 日志管理菜单
        JMenu logMenu = new JMenu("日志管理");
        JMenuItem manageLogs = new JMenuItem("日志管理");
        manageLogs.addActionListener(e -> {
            contentPanel.removeAll();
            contentPanel.add(new view.log.LogManagementPanel(currentUser));
            contentPanel.revalidate();
            contentPanel.repaint();
        });
        logMenu.add(manageLogs);

        // 讨论区菜单
        JMenu forumMenu = new JMenu("讨论区");
        JMenuItem viewForum = new JMenuItem("进入讨论区");
        viewForum.addActionListener(e -> {
            contentPanel.removeAll();
            contentPanel.add(new ForumPanel(currentUser));
            contentPanel.revalidate();
            contentPanel.repaint();
        });
        forumMenu.add(viewForum);

        menuBar.add(resumeMenu);
        menuBar.add(internshipMenu);
        menuBar.add(logMenu);
        menuBar.add(forumMenu);
    }

    private void createTeacherMenu() {
        // 学生管理菜单
        JMenu studentMenu = new JMenu("学生管理");
        JMenuItem viewStudents = new JMenuItem("查看学生");
        viewStudents.addActionListener(e -> {
            contentPanel.removeAll();
            contentPanel.add(new TeacherStudentPanel(currentUser));
            contentPanel.revalidate();
            contentPanel.repaint();
        });
        studentMenu.add(viewStudents);

        // 实习评价菜单
        JMenu evaluationMenu = new JMenu("实习评价");
        JMenuItem manageEvaluation = new JMenuItem("评价管理");
        manageEvaluation.addActionListener(e -> {
            contentPanel.removeAll();
            contentPanel.add(new InternshipEvaluationPanel(currentUser));
            contentPanel.revalidate();
            contentPanel.repaint();
        });
        evaluationMenu.add(manageEvaluation);

        menuBar.add(studentMenu);
        menuBar.add(evaluationMenu);
    }

    private void createCompanyMenu() {
        // 职位管理菜单
        JMenu positionMenu = new JMenu("职位管理");
        JMenuItem managePositions = new JMenuItem("管理职位");
        managePositions.addActionListener(e -> {
            contentPanel.removeAll();
            contentPanel.add(new CompanyPositionPanel(currentUser));
            contentPanel.revalidate();
            contentPanel.repaint();
        });
        positionMenu.add(managePositions);

        // 申请管理菜单
        JMenu applicationMenu = new JMenu("申请管理");
        JMenuItem viewApplications = new JMenuItem("查看申请");
        viewApplications.addActionListener(e -> {
            contentPanel.removeAll();
            contentPanel.add(new CompanyApplicationPanel(currentUser));
            contentPanel.revalidate();
            contentPanel.repaint();
        });
        applicationMenu.add(viewApplications);

        menuBar.add(positionMenu);
        menuBar.add(applicationMenu);
    }

    private void createAdminMenu() {
        // 用户管理菜单
        JMenu userMenu = new JMenu("用户管理");
        JMenuItem manageUsers = new JMenuItem("管理用户");
        manageUsers.addActionListener(e -> {
            contentPanel.removeAll();
            contentPanel.add(new StudentManagementPanel());
            contentPanel.revalidate();
            contentPanel.repaint();
        });
        userMenu.add(manageUsers);

        // 企业管理菜单
        JMenu companyMenu = new JMenu("企业管理");
        JMenuItem manageCompanies = new JMenuItem("管理企业");
        manageCompanies.addActionListener(e -> {
            contentPanel.removeAll();
            contentPanel.add(new CompanyManagementPanel());
            contentPanel.revalidate();
            contentPanel.repaint();
        });
        companyMenu.add(manageCompanies);

        // 实习管理菜单
        JMenu internshipMenu = new JMenu("实习管理");
        JMenuItem manageInternships = new JMenuItem("管理实习");
        manageInternships.addActionListener(e -> {
            contentPanel.removeAll();
            contentPanel.add(new InternshipManagementPanel());
            contentPanel.revalidate();
            contentPanel.repaint();
        });
        internshipMenu.add(manageInternships);

        // 日志管理菜单
        JMenu logMenu = new JMenu("日志管理");
        JMenuItem manageLogs = new JMenuItem("管理日志");
        manageLogs.addActionListener(e -> {
            contentPanel.removeAll();
            contentPanel.add(new view.LogManagementPanel()); // 使用管理员版本的日志管理面板
            contentPanel.revalidate();
            contentPanel.repaint();
        });
        logMenu.add(manageLogs);

        // 成绩管理菜单
        JMenu scoreMenu = new JMenu("成绩管理");
        JMenuItem manageScores = new JMenuItem("管理成绩");
        manageScores.addActionListener(e -> {
            contentPanel.removeAll();
            contentPanel.add(new ScoreManagementPanel());
            contentPanel.revalidate();
            contentPanel.repaint();
        });
        scoreMenu.add(manageScores);

        menuBar.add(userMenu);
        menuBar.add(companyMenu);
        menuBar.add(internshipMenu);
        menuBar.add(logMenu);
        menuBar.add(scoreMenu);
    }

    private void showWelcomeMessage() {
        JLabel welcomeLabel = new JLabel("欢迎使用学生实习信息管理系统", SwingConstants.CENTER);
        welcomeLabel.setFont(new Font("宋体", Font.BOLD, 24));
        contentPanel.add(welcomeLabel, BorderLayout.CENTER);
    }
} 