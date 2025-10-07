package com.edu.moral.ui.student;

import com.edu.moral.model.User;
import javax.swing.*;
import java.awt.*;

public class StudentMainFrame extends JFrame {
    private User currentUser;
    private JPanel contentPanel;
    private CardLayout cardLayout;

    public StudentMainFrame(User user) {
        this.currentUser = user;
        initComponents();
    }

    private void initComponents() {
        setTitle("德育学分管理系统 - 学生端");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);

        // 创建菜单栏
        JMenuBar menuBar = new JMenuBar();
        setJMenuBar(menuBar);

        // 德育学分菜单
        JMenu scoreMenu = new JMenu("德育学分");
        menuBar.add(scoreMenu);

        JMenuItem viewStandardItem = new JMenuItem("查看评分标准");
        JMenuItem selfEvalItem = new JMenuItem("自评打分");
        JMenuItem viewScoreItem = new JMenuItem("查看学分情况");
        
        scoreMenu.add(viewStandardItem);
        scoreMenu.add(selfEvalItem);
        scoreMenu.add(viewScoreItem);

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

        // 添加自评面板
        SelfEvaluationPanel selfEvalPanel = new SelfEvaluationPanel(currentUser);
        contentPanel.add(selfEvalPanel, "SELF_EVAL");
        
        // 添加评分标准面板
        ScoreStandardPanel standardPanel = new ScoreStandardPanel();
        contentPanel.add(standardPanel, "SCORE_STANDARD");
        
        // 添加学分历史面板
        ScoreHistoryPanel historyPanel = new ScoreHistoryPanel(currentUser);
        contentPanel.add(historyPanel, "SCORE_HISTORY");
        
        // 添加个人信息面板
        ProfilePanel profilePanel = new ProfilePanel(currentUser);
        contentPanel.add(profilePanel, "PROFILE");
        
        // 添加密码修改面板
        PasswordPanel passwordPanel = new PasswordPanel(currentUser);
        contentPanel.add(passwordPanel, "PASSWORD");

        // 添加事件监听器
        viewStandardItem.addActionListener(e -> showScoreStandard());
        selfEvalItem.addActionListener(e -> showSelfEvaluation());
        viewScoreItem.addActionListener(e -> showScoreDetails());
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
        
        JLabel userLabel = new JLabel("当前用户：" + currentUser.getName() + " (" + currentUser.getStudentId() + ")");
        userLabel.setFont(new Font("宋体", Font.PLAIN, 16));

        gbc.gridy = 0;
        panel.add(welcomeLabel, gbc);
        
        gbc.gridy = 1;
        panel.add(userLabel, gbc);

        return panel;
    }

    private void showScoreStandard() {
        cardLayout.show(contentPanel, "SCORE_STANDARD");
    }

    private void showSelfEvaluation() {
        cardLayout.show(contentPanel, "SELF_EVAL");
    }

    private void showScoreDetails() {
        cardLayout.show(contentPanel, "SCORE_HISTORY");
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