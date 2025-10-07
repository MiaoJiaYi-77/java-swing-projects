package view;

import view.evaluation.QuestionnaireListFrame;
import view.evaluation.EvaluationHistoryFrame;
import view.chat.ChatFrame;
import view.message.MessageBoardFrame;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class UserMainFrame extends JFrame {
    private int userId;

    public UserMainFrame(int userId) {
        this.userId = userId;
        setTitle("心理健康测评系统 - 用户主页");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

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

        // 创建用户角色标签
        JLabel roleLabel = new JLabel("当前角色：用户", SwingConstants.CENTER);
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
        JButton evaluationButton = createMenuButton("心理健康测评", "开始新的测评或查看历史记录");
        JButton historyButton = createMenuButton("测评历史", "查看所有测评记录");
        JButton consultButton = createMenuButton("在线咨询", "与咨询师在线交流");
        JButton messageButton = createMenuButton("留言板", "查看或发送离线留言");

        // 添加按钮点击事件
        evaluationButton.addActionListener(e -> openEvaluation());
        historyButton.addActionListener(e -> openHistory());
        consultButton.addActionListener(e -> openConsultation());
        messageButton.addActionListener(e -> openMessage());

        // 添加按钮到面板
        buttonPanel.add(evaluationButton);
        buttonPanel.add(historyButton);
        buttonPanel.add(consultButton);
        buttonPanel.add(messageButton);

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
                button.setBackground(new Color(245, 245, 245));
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(255, 255, 255));
            }
        });

        return button;
    }

    private void openEvaluation() {
        new QuestionnaireListFrame(userId).setVisible(true);
    }

    private void openHistory() {
        new EvaluationHistoryFrame(userId).setVisible(true);
    }

    private void openConsultation() {
        new ChatFrame("user", userId).setVisible(true);
    }

    private void openMessage() {
        new MessageBoardFrame(userId).setVisible(true);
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