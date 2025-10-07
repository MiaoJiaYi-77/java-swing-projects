package com.edu.moral.ui.teacher;

import com.edu.moral.model.User;
import javax.swing.*;
import java.awt.*;

public class TeacherMainFrame extends JFrame {
    private User currentUser;
    private JPanel contentPanel;
    private CardLayout cardLayout;

    public TeacherMainFrame(User user) {
        this.currentUser = user;
        initComponents();
    }

    private void initComponents() {
        setTitle("德育学分管理系统 - 教师端");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 650);
        setLocationRelativeTo(null);

        // 创建菜单栏
        JMenuBar menuBar = new JMenuBar();
        setJMenuBar(menuBar);

        // 审核管理菜单
        JMenu reviewMenu = new JMenu("审核管理");
        menuBar.add(reviewMenu);

        JMenuItem pendingReviewItem = new JMenuItem("待审核列表");
        JMenuItem approvedReviewItem = new JMenuItem("已审核列表");
        
        reviewMenu.add(pendingReviewItem);
        reviewMenu.add(approvedReviewItem);

        // 统计分析菜单
        JMenu statisticsMenu = new JMenu("统计分析");
        menuBar.add(statisticsMenu);

        JMenuItem classStatsItem = new JMenuItem("班级统计");
        JMenuItem gradeStatsItem = new JMenuItem("年级统计");
        JMenuItem rankingItem = new JMenuItem("学生排名");
        
        statisticsMenu.add(classStatsItem);
        statisticsMenu.add(gradeStatsItem);
        statisticsMenu.add(rankingItem);

        // 个人信息菜单
        JMenu profileMenu = new JMenu("个人信息");
        menuBar.add(profileMenu);

        JMenuItem modifyProfileItem = new JMenuItem("修改个人信息");
        JMenuItem changePasswordItem = new JMenuItem("修改密码");
        
        profileMenu.add(modifyProfileItem);
        profileMenu.add(changePasswordItem);

        // 系统菜单
        JMenu systemMenu = new JMenu("系统");
        menuBar.add(systemMenu);

        JMenuItem logoutItem = new JMenuItem("退出登录");
        systemMenu.add(logoutItem);

        // 创建内容面板
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        add(contentPanel);

        // 添加欢迎面板
        JPanel welcomePanel = createWelcomePanel();
        contentPanel.add(welcomePanel, "WELCOME");
        
        // 添加待审核列表面板
        PendingReviewPanel pendingReviewPanel = new PendingReviewPanel(currentUser);
        contentPanel.add(pendingReviewPanel, "PENDING_REVIEW");
        
        // 添加已审核列表面板
        ApprovedReviewPanel approvedReviewPanel = new ApprovedReviewPanel(currentUser);
        contentPanel.add(approvedReviewPanel, "APPROVED_REVIEW");
        
        // 添加班级统计面板
        ClassStatisticsPanel classStatsPanel = new ClassStatisticsPanel(currentUser);
        contentPanel.add(classStatsPanel, "CLASS_STATISTICS");
        
        // 添加年级统计面板
        GradeStatisticsPanel gradeStatsPanel = new GradeStatisticsPanel(currentUser);
        contentPanel.add(gradeStatsPanel, "GRADE_STATISTICS");
        
        // 添加学生排名面板
        StudentRankingPanel rankingPanel = new StudentRankingPanel(currentUser);
        contentPanel.add(rankingPanel, "STUDENT_RANKING");
        
        // 添加个人信息面板
        ProfilePanel profilePanel = new ProfilePanel(currentUser);
        contentPanel.add(profilePanel, "PROFILE");
        
        // 添加密码修改面板
        PasswordPanel passwordPanel = new PasswordPanel(currentUser);
        contentPanel.add(passwordPanel, "PASSWORD");

        // 添加事件监听器
        pendingReviewItem.addActionListener(e -> showPendingReview());
        approvedReviewItem.addActionListener(e -> showApprovedReview());
        classStatsItem.addActionListener(e -> showClassStatistics());
        gradeStatsItem.addActionListener(e -> showGradeStatistics());
        rankingItem.addActionListener(e -> showStudentRanking());
        modifyProfileItem.addActionListener(e -> showProfileEditor());
        changePasswordItem.addActionListener(e -> showPasswordChanger());
        logoutItem.addActionListener(e -> handleLogout());

        // 初始显示欢迎面板
        cardLayout.show(contentPanel, "WELCOME");
    }

    private JPanel createWelcomePanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        JLabel welcomeLabel = new JLabel("欢迎使用德育学分管理系统");
        welcomeLabel.setFont(new Font("宋体", Font.BOLD, 24));
        
        JLabel userLabel = new JLabel("当前用户：" + currentUser.getName() + " (" + currentUser.getUsername() + ")");
        userLabel.setFont(new Font("宋体", Font.PLAIN, 16));
        
        JLabel roleLabel = new JLabel("身份：教师");
        roleLabel.setFont(new Font("宋体", Font.PLAIN, 16));

        gbc.gridy = 0;
        panel.add(welcomeLabel, gbc);
        
        gbc.gridy = 1;
        panel.add(userLabel, gbc);
        
        gbc.gridy = 2;
        panel.add(roleLabel, gbc);

        return panel;
    }

    private void showPendingReview() {
        cardLayout.show(contentPanel, "PENDING_REVIEW");
    }

    private void showApprovedReview() {
        cardLayout.show(contentPanel, "APPROVED_REVIEW");
    }

    private void showClassStatistics() {
        cardLayout.show(contentPanel, "CLASS_STATISTICS");
    }

    private void showGradeStatistics() {
        cardLayout.show(contentPanel, "GRADE_STATISTICS");
    }

    private void showStudentRanking() {
        cardLayout.show(contentPanel, "STUDENT_RANKING");
    }

    private void showProfileEditor() {
        cardLayout.show(contentPanel, "PROFILE");
    }

    private void showPasswordChanger() {
        cardLayout.show(contentPanel, "PASSWORD");
    }

    private void handleLogout() {
        int choice = JOptionPane.showConfirmDialog(
            this,
            "确定要退出登录吗？",
            "退出确认",
            JOptionPane.YES_NO_OPTION
        );
        
        if (choice == JOptionPane.YES_OPTION) {
            dispose();
            new com.edu.moral.ui.LoginFrame().setVisible(true);
        }
    }
} 