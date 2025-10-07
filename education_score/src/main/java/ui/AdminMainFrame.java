package main.java.ui;

import javax.swing.*;
import java.awt.*;

public class AdminMainFrame extends JFrame {
    private final String username;
    private JTabbedPane tabbedPane;

    public AdminMainFrame(String username) {
        this.username = username;
        setTitle("软件学院德育评分系统 - 管理员界面");
        setSize(1200, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // 创建主面板
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        mainPanel.setBackground(new Color(240, 240, 240));

        // 创建顶部面板
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(51, 122, 183));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        // 添加欢迎信息
        JLabel welcomeLabel = new JLabel("欢迎, " + username);
        welcomeLabel.setForeground(Color.WHITE);
        welcomeLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));
        headerPanel.add(welcomeLabel, BorderLayout.WEST);

        // 添加退出登录按钮
        JButton logoutButton = new JButton("退出登录");
        logoutButton.setFont(new Font("微软雅黑", Font.BOLD, 14));
        logoutButton.setForeground(Color.WHITE);
        logoutButton.setBackground(new Color(217, 83, 79));  // 红色
        logoutButton.setFocusPainted(false);
        logoutButton.setBorderPainted(false);
        logoutButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        logoutButton.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(
                this,
                "确定要退出登录吗？",
                "确认",
                JOptionPane.YES_NO_OPTION
            );
            if (confirm == JOptionPane.YES_OPTION) {
                this.dispose();
                new LoginFrame().setVisible(true);
            }
        });
        
        // 添加鼠标悬停效果
        logoutButton.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                logoutButton.setBackground(new Color(201, 48, 44));  // 深红色
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                logoutButton.setBackground(new Color(217, 83, 79));  // 恢复原色
            }
        });

        headerPanel.add(logoutButton, BorderLayout.EAST);

        // 创建选项卡面板
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        tabbedPane.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        
        // 添加功能选项卡
        tabbedPane.addTab("教师管理", new TeacherManagementPanel());
        tabbedPane.addTab("学生管理", new StudentManagementPanel());

        // 设置选项卡外观
        tabbedPane.setBackground(Color.WHITE);
        tabbedPane.setForeground(new Color(51, 51, 51));

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(tabbedPane, BorderLayout.CENTER);

        add(mainPanel);
    }
} 