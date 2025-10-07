package view;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class MainFrame extends JFrame {
    private String role;
    private int userId;
    private JPanel contentPanel;

    public MainFrame(String role, int userId) {
        this.role = role;
        this.userId = userId;
        
        // 设置窗口属性
        setTitle("软件学院德育评分系统 - " + getRoleDisplayName());
        setSize(1000, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // 创建主面板
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(Color.WHITE);

        // 创建左侧导航栏
        JPanel navPanel = createNavigationPanel();
        mainPanel.add(navPanel, BorderLayout.WEST);

        // 创建内容面板
        contentPanel = new JPanel(new CardLayout());
        contentPanel.setBackground(Color.WHITE);
        mainPanel.add(contentPanel, BorderLayout.CENTER);

        setContentPane(mainPanel);
        
        // 默认显示个人信息页面
        showProfilePanel();
    }

    private JPanel createNavigationPanel() {
        JPanel navPanel = new JPanel();
        navPanel.setLayout(new BoxLayout(navPanel, BoxLayout.Y_AXIS));
        navPanel.setBackground(new Color(51, 51, 51));
        navPanel.setPreferredSize(new Dimension(200, 0));
        
        // 添加欢迎信息
        JLabel welcomeLabel = new JLabel("欢迎, " + userId);
        welcomeLabel.setForeground(Color.WHITE);
        welcomeLabel.setFont(new Font("微软雅黑", Font.BOLD, 16));
        welcomeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        welcomeLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        navPanel.add(welcomeLabel);
        
        // 根据角色创建不同的导航按钮
        if (role.equals("student")) {
            addNavButton(navPanel, "评分标准", e -> showStandardPanel());
            addNavButton(navPanel, "自评打分", e -> showApplyCreditsPanel());
            addNavButton(navPanel, "成绩查询", e -> showCreditsDetailPanel());
            addNavButton(navPanel, "个人信息", e -> showProfilePanel());
        } else if (role.equals("teacher")) {
            addNavButton(navPanel, "审核学分", e -> showAuditPanel());
            addNavButton(navPanel, "查看学分明细", e -> showCreditsDetailPanel());
            addNavButton(navPanel, "个人信息", e -> showProfilePanel());
        } else if (role.equals("admin")) {
            addNavButton(navPanel, "教师信息管理", e -> showTeacherManagementPanel());
            addNavButton(navPanel, "学生信息管理", e -> showStudentManagementPanel());
            addNavButton(navPanel, "统计信息", e -> showStatisticsPanel());
        }

        // 添加退出按钮
        navPanel.add(Box.createVerticalGlue());
        JButton logoutButton = new JButton("退出登录");
        logoutButton.setForeground(Color.BLACK);
        logoutButton.setBackground(new Color(51, 122, 183));
        logoutButton.setFocusPainted(false);
        logoutButton.setBorderPainted(false);
        logoutButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        logoutButton.setMaximumSize(new Dimension(150, 30));
        logoutButton.addActionListener(e -> logout());
        navPanel.add(logoutButton);
        navPanel.add(Box.createVerticalStrut(20));

        return navPanel;
    }

    private void addNavButton(JPanel panel, String text, ActionListener listener) {
        JButton button = new JButton(text);
        button.setForeground(Color.BLACK);
        button.setBackground(new Color(51, 122, 183));
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setMaximumSize(new Dimension(200, 40));
        button.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        button.addActionListener(listener);
        panel.add(button);
        panel.add(Box.createVerticalStrut(5));
    }

    private String getRoleDisplayName() {
        switch (role) {
            case "student": return "学生界面";
            case "teacher": return "教师界面";
            case "admin": return "管理员界面";
            default: return "";
        }
    }

    // 导航按钮的事件处理方法
    private void showStandardPanel() {
        contentPanel.removeAll();
        contentPanel.add(new StandardPanel());
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void showApplyCreditsPanel() {
        contentPanel.removeAll();
        contentPanel.add(new ApplyCreditsPanel(userId));
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void showProfilePanel() {
        contentPanel.removeAll();
        contentPanel.add(new ProfilePanel(userId));
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void showAuditPanel() {
        contentPanel.removeAll();
        contentPanel.add(new AuditPanel(userId));
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void showCreditsDetailPanel() {
        contentPanel.removeAll();
        if (role.equals("teacher")) {
            contentPanel.add(new TeacherCreditsDetailPanel(userId));
        } else {
            contentPanel.add(new CreditsDetailPanel(userId));
        }
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void showTeacherManagementPanel() {
        contentPanel.removeAll();
        contentPanel.add(new TeacherManagementPanel());
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void showStudentManagementPanel() {
        contentPanel.removeAll();
        contentPanel.add(new StudentManagementPanel());
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void showStatisticsPanel() {
        contentPanel.removeAll();
        contentPanel.add(new StatisticsPanel());
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void logout() {
        int option = JOptionPane.showConfirmDialog(this,
                "确定要退出登录吗？",
                "退出确认",
                JOptionPane.YES_NO_OPTION);
        
        if (option == JOptionPane.YES_OPTION) {
            this.dispose();
            new LoginFrame().setVisible(true);
        }
    }
} 