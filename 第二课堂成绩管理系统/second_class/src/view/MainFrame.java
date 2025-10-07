package view;

import model.User;
import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {
    private User currentUser;
    private JPanel contentPanel;

    public MainFrame(User user) {
        this.currentUser = user;
        initializeUI();
    }

    private void initializeUI() {
        setTitle("第二课堂成绩管理系统");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // 创建顶部面板
        JPanel topPanel = new JPanel(new BorderLayout());
        JLabel welcomeLabel = new JLabel("欢迎, " + currentUser.getName() + " (" + currentUser.getRole() + ")");
        welcomeLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        topPanel.add(welcomeLabel, BorderLayout.WEST);

        // 添加退出登录按钮
        JButton logoutButton = new JButton("退出登录");
        logoutButton.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        logoutButton.setForeground(Color.WHITE);
        logoutButton.setBackground(new Color(220, 20, 60));  // 红色
        logoutButton.setFocusPainted(false);
        logoutButton.setBorderPainted(false);
        logoutButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        logoutButton.addActionListener(e -> logout());

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        rightPanel.add(logoutButton);
        topPanel.add(rightPanel, BorderLayout.EAST);

        // 创建左侧菜单面板
        JPanel menuPanel = new JPanel();
        menuPanel.setLayout(new BoxLayout(menuPanel, BoxLayout.Y_AXIS));
        menuPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 添加菜单按钮
        if ("student".equals(currentUser.getRole())) {
            addMenuButton(menuPanel, "活动浏览", () -> showActivityList());
            addMenuButton(menuPanel, "我的活动", () -> showMyActivities());
            addMenuButton(menuPanel, "学时排行榜", () -> showActivityRanking());
            addMenuButton(menuPanel, "证书申请", () -> showCertificateApplication());
            addMenuButton(menuPanel, "我的成绩单", () -> showTranscript());
        } else if ("teacher".equals(currentUser.getRole()) || "admin".equals(currentUser.getRole())) {
            addMenuButton(menuPanel, "活动管理", () -> showActivityManagement());
            addMenuButton(menuPanel, "学生组织管理", () -> showOrganizationManagement());
            addMenuButton(menuPanel, "成绩单管理", () -> showTranscriptManagement());
            addMenuButton(menuPanel, "学生信息管理", () -> showStudentManagement());
            addMenuButton(menuPanel, "证书审核", () -> showCertificateManagement());
            if ("admin".equals(currentUser.getRole())) {
                addMenuButton(menuPanel, "权限管理", () -> showPermissionManagement());
                addMenuButton(menuPanel, "数据统计", () -> showDataStatistics());
            }
        }

        // 创建内容面板
        contentPanel = new JPanel();
        contentPanel.setLayout(new BorderLayout());
        contentPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        showWelcomePanel(); // 显示欢迎页面

        // 设置整体布局
        setLayout(new BorderLayout());
        add(topPanel, BorderLayout.NORTH);
        add(new JScrollPane(menuPanel), BorderLayout.WEST);
        add(contentPanel, BorderLayout.CENTER);
    }

    private void addMenuButton(JPanel panel, String text, Runnable action) {
        JButton button = new JButton(text);
        button.setMaximumSize(new Dimension(150, 30));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.addActionListener(e -> action.run());
        panel.add(button);
        panel.add(Box.createVerticalStrut(5));
    }

    private void showWelcomePanel() {
        JPanel welcomePanel = new JPanel(new GridBagLayout());
        JLabel welcomeLabel = new JLabel("欢迎使用第二课堂成绩管理系统");
        welcomeLabel.setFont(new Font("宋体", Font.BOLD, 24));
        welcomePanel.add(welcomeLabel);
        
        updateContent(welcomePanel);
    }

    private void updateContent(JPanel newPanel) {
        contentPanel.removeAll();
        contentPanel.add(newPanel, BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    // 以下是各个功能模块的方法存根
    private void showActivityList() {
        // 实现活动浏览面板
        ActivityListPanel panel = new ActivityListPanel(currentUser);
        updateContent(panel);
    }

    private void showMyActivities() {
        // 实现我的活动面板
        MyActivitiesPanel panel = new MyActivitiesPanel(currentUser);
        updateContent(panel);
    }

    private void showActivityRanking() {
        // 实现排行榜弹窗
        ActivityRankingDialog dialog = new ActivityRankingDialog(this);
        dialog.setVisible(true);
    }

    private void showCertificateApplication() {
        CertificateDialog dialog = new CertificateDialog(this, currentUser);
        dialog.setVisible(true);
    }

    private void showTranscript() {
        StudentTranscriptDialog dialog = new StudentTranscriptDialog(this, currentUser.getUserId(), currentUser.getName());
        dialog.setVisible(true);
    }

    private void showActivityManagement() {
        ActivityManagementPanel panel = new ActivityManagementPanel(currentUser);
        updateContent(panel);
    }

    private void showOrganizationManagement() {
        OrganizationManagementPanel panel = new OrganizationManagementPanel(currentUser);
        updateContent(panel);
    }

    private void showTranscriptManagement() {
        // 实现成绩单管理
        TranscriptManagementPanel panel = new TranscriptManagementPanel(currentUser);
        updateContent(panel);
    }

    private void showStudentManagement() {
        StudentManagementPanel panel = new StudentManagementPanel(currentUser);
        updateContent(panel);
    }

    private void showCertificateManagement() {
        CertificateManagementPanel panel = new CertificateManagementPanel(currentUser);
        updateContent(panel);
    }

    private void showPermissionManagement() {
        // 实现权限管理
        PermissionManagementPanel panel = new PermissionManagementPanel(currentUser);
        updateContent(panel);
    }

    private void showDataStatistics() {
        DataStatisticsPanel panel = new DataStatisticsPanel(currentUser);
        updateContent(panel);
    }

    // 添加退出登录方法
    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "确定要退出登录吗？",
            "确认退出",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE
        );

        if (confirm == JOptionPane.YES_OPTION) {
            this.dispose();
            new LoginFrame().setVisible(true);
        }
    }
} 