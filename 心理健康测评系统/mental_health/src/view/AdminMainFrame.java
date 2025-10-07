package view;

import view.questionnaire.QuestionnaireManagementFrame;
import view.user.UserManagementFrame;
import view.statistics.StatisticsFrame;
import view.consultation.ConsultationManagementFrame;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class AdminMainFrame extends JFrame {
    private int adminId;
    private String adminRole;

    public AdminMainFrame(int adminId, String adminRole) {
        this.adminId = adminId;
        this.adminRole = adminRole;
        
        setTitle("心理健康测评系统 - 管理端");
        setSize(1000, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // 创建主面板
        JPanel mainPanel = new JPanel(new BorderLayout(20, 20));
        mainPanel.setBorder(new EmptyBorder(25, 40, 25, 40));
        mainPanel.setBackground(new Color(240, 240, 240));

        // 创建顶部面板
        JPanel topPanel = new JPanel(new BorderLayout(15, 15));
        topPanel.setOpaque(false);

        // 创建欢迎标签
        JLabel welcomeLabel = new JLabel("心理健康测评系统", SwingConstants.CENTER);
        welcomeLabel.setFont(new Font("微软雅黑", Font.BOLD, 32));
        welcomeLabel.setForeground(new Color(51, 51, 51));

        // 创建角色信息标签
        JLabel roleLabel = new JLabel("当前角色：" + adminRole, SwingConstants.CENTER);
        roleLabel.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        roleLabel.setForeground(new Color(102, 102, 102));

        topPanel.add(welcomeLabel, BorderLayout.CENTER);
        topPanel.add(roleLabel, BorderLayout.SOUTH);
        mainPanel.add(topPanel, BorderLayout.NORTH);

        // 创建功能按钮面板
        JPanel buttonPanel = new JPanel(new GridLayout(2, 2, 30, 30));
        buttonPanel.setOpaque(false);
        buttonPanel.setBorder(new EmptyBorder(40, 60, 40, 60));

        // 创建功能按钮
        JButton userManageButton = createMenuButton("用户管理", "管理系统用户信息");
        JButton questionnaireButton = createMenuButton("问卷管理", "创建和管理心理测评问卷");
        JButton statisticsButton = createMenuButton("统计分析", "查看测评数据统计");
        JButton consultationButton = createMenuButton("咨询管理", "处理用户咨询请求");

        // 添加按钮事件
        userManageButton.addActionListener(e -> openUserManagement());
        questionnaireButton.addActionListener(e -> openQuestionnaireManagement());
        statisticsButton.addActionListener(e -> openStatistics());
        consultationButton.addActionListener(e -> openConsultation());

        // 根据角色设置按钮权限
        if ("辅导员".equals(adminRole)) {
            questionnaireButton.setEnabled(false);
        }

        // 添加按钮到面板
        buttonPanel.add(userManageButton);
        buttonPanel.add(questionnaireButton);
        buttonPanel.add(statisticsButton);
        buttonPanel.add(consultationButton);

        mainPanel.add(buttonPanel, BorderLayout.CENTER);

        // 创建底部面板
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.setOpaque(false);
        JButton logoutButton = new JButton("退出登录");
        logoutButton.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        logoutButton.addActionListener(e -> logout());
        bottomPanel.add(logoutButton);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private JButton createMenuButton(String title, String description) {
        JButton button = new JButton("<html><center>" + title + "<br><font size='3' color='#666666'>" + description + "</font></center></html>");
        button.setFont(new Font("微软雅黑", Font.BOLD, 16));
        button.setForeground(new Color(51, 51, 51));
        button.setBackground(new Color(255, 255, 255));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
            BorderFactory.createEmptyBorder(20, 10, 20, 10)
        ));
        
        // 添加鼠标悬停效果
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                if (button.isEnabled()) {
                    button.setBackground(new Color(245, 245, 245));
                }
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                if (button.isEnabled()) {
                    button.setBackground(new Color(255, 255, 255));
                }
            }
        });

        // 设置禁用状态的样式
        if (!button.isEnabled()) {
            button.setBackground(new Color(240, 240, 240));
            button.setForeground(new Color(150, 150, 150));
        }

        return button;
    }

    private void openUserManagement() {
        new UserManagementFrame(adminId).setVisible(true);
    }

    private void openQuestionnaireManagement() {
        new QuestionnaireManagementFrame(adminId).setVisible(true);
    }

    private void openStatistics() {
        new StatisticsFrame(adminId).setVisible(true);
    }

    private void openConsultation() {
        new ConsultationManagementFrame(adminId).setVisible(true);
    }

    private void logout() {
        int choice = JOptionPane.showConfirmDialog(
            this,
            "确定要退出登录吗？",
            "退出确认",
            JOptionPane.YES_NO_OPTION
        );
        
        if (choice == JOptionPane.YES_OPTION) {
            dispose();
            new LoginFrame().setVisible(true);
        }
    }
} 