package com.trainticket.ui;

import com.trainticket.model.User;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class AdminMainFrame extends JFrame {
    private User currentUser;
    private JPanel mainPanel;
    private JPanel contentPanel;

    public AdminMainFrame(User user) {
        this.currentUser = user;
        initComponents();
    }

    private void initComponents() {
        setTitle("火车票订票系统 - 管理员界面");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 800);
        setLocationRelativeTo(null);

        // 创建主面板
        mainPanel = new JPanel(new BorderLayout());
        
        // 创建顶部面板
        createTopPanel();
        
        // 创建左侧菜单面板
        createMenuPanel();
        
        // 创建内容面板
        contentPanel = new JPanel(new CardLayout());
        mainPanel.add(contentPanel, BorderLayout.CENTER);
        
        // 添加各个功能面板
        contentPanel.add(new PassengerManagePanel(currentUser), "passengerManage");
        contentPanel.add(new UserManagePanel(currentUser), "userManage");
        contentPanel.add(new OrderManagePanel(currentUser), "orderManage");
        contentPanel.add(new TrainManagePanel(currentUser), "trainManage");
        contentPanel.add(new AnnouncementManagePanel(currentUser), "announcementManage");
        
        setContentPane(mainPanel);
    }

    private void createTopPanel() {
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setPreferredSize(new Dimension(1200, 60));
        topPanel.setBackground(new Color(51, 122, 183));
        
        // 欢迎信息
        JLabel welcomeLabel = new JLabel("管理员：" + currentUser.getUsername());
        welcomeLabel.setForeground(Color.WHITE);
        welcomeLabel.setFont(new Font("微软雅黑", Font.BOLD, 16));
        welcomeLabel.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 0));
        
        // 系统时间和退出按钮面板
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 0));
        rightPanel.setOpaque(false);
        
        // 退出按钮
        JButton logoutButton = new JButton("退出登录");
        logoutButton.addActionListener(e -> logout());
        
        rightPanel.add(logoutButton);
        
        topPanel.add(welcomeLabel, BorderLayout.WEST);
        topPanel.add(rightPanel, BorderLayout.EAST);
        
        mainPanel.add(topPanel, BorderLayout.NORTH);
    }

    private void createMenuPanel() {
        JPanel menuPanel = new JPanel();
        menuPanel.setPreferredSize(new Dimension(200, 700));
        menuPanel.setLayout(new BoxLayout(menuPanel, BoxLayout.Y_AXIS));
        menuPanel.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));
        
        // 创建菜单按钮
        addMenuButton(menuPanel, "乘客管理", "passengerManage");
        addMenuButton(menuPanel, "用户管理", "userManage");
        addMenuButton(menuPanel, "订单管理", "orderManage");
        addMenuButton(menuPanel, "车次管理", "trainManage");
        addMenuButton(menuPanel, "公告管理", "announcementManage");
        
        mainPanel.add(menuPanel, BorderLayout.WEST);
    }

    private void addMenuButton(JPanel menuPanel, String text, String cardName) {
        JButton button = new JButton(text);
        button.setMaximumSize(new Dimension(180, 40));
        button.setPreferredSize(new Dimension(180, 40));
        button.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        button.setFocusPainted(false);
        
        button.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                CardLayout cl = (CardLayout) contentPanel.getLayout();
                cl.show(contentPanel, cardName);
            }
        });
        
        menuPanel.add(button);
        menuPanel.add(Box.createVerticalStrut(10));
    }

    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "确定要退出登录吗？",
                "退出登录",
                JOptionPane.YES_NO_OPTION);
                
        if (confirm == JOptionPane.YES_OPTION) {
            this.dispose();
            new LoginFrame().setVisible(true);
        }
    }
} 