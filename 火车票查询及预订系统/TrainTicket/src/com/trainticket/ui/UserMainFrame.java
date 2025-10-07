package com.trainticket.ui;

import com.trainticket.model.User;
import javax.swing.*;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Date;

public class UserMainFrame extends JFrame {
    private User currentUser;
    private JPanel mainPanel;
    private JPanel contentPanel;
    private SimpleDateFormat dateFormat;
    private JLabel refreshStatusLabel;
    private JLabel balanceLabel;

    public UserMainFrame(User user) {
        this.currentUser = user;
        this.dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        initComponents();
    }

    private void initComponents() {
        setTitle("火车票订票系统 - 用户界面");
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
        contentPanel.add(new TicketSearchPanel(currentUser), "ticketSearch");
        contentPanel.add(new MyOrdersPanel(currentUser), "orderManage");
        contentPanel.add(new MyPassengersPanel(currentUser), "passengerManage");
        contentPanel.add(new UserProfilePanel(currentUser), "userProfile");
        contentPanel.add(new AnnouncementPanel(currentUser), "announcement");
        contentPanel.add(new TravelHelpPanel(), "travelHelp");
        
        setContentPane(mainPanel);
    }

    private void createTopPanel() {
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setPreferredSize(new Dimension(1200, 60));
        topPanel.setBackground(new Color(51, 122, 183));
        
        // 欢迎信息
        JLabel welcomeLabel = new JLabel("用户：" + currentUser.getUsername());
        welcomeLabel.setForeground(Color.WHITE);
        welcomeLabel.setFont(new Font("微软雅黑", Font.BOLD, 16));
        welcomeLabel.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 0));
        
        // 用户信息和退出按钮面板
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 0));
        rightPanel.setOpaque(false);
        
        // 用户余额和积分信息
        balanceLabel = new JLabel("余额: ￥" + String.format("%.2f", currentUser.getBalance()) + 
                                       " | 积分: " + currentUser.getPoints());
        balanceLabel.setForeground(Color.WHITE);
        balanceLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        
        // 退出按钮
        JButton logoutButton = new JButton("退出登录");
        logoutButton.addActionListener(e -> logout());
        
        rightPanel.add(balanceLabel);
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
        addMenuButton(menuPanel, "车票查询", "ticketSearch");
        addMenuButton(menuPanel, "我的订单", "orderManage");
        addMenuButton(menuPanel, "乘客管理", "passengerManage");
        addMenuButton(menuPanel, "个人信息", "userProfile");
        addMenuButton(menuPanel, "系统公告", "announcement");
        addMenuButton(menuPanel, "出行帮助", "travelHelp");
        
        mainPanel.add(menuPanel, BorderLayout.WEST);
    }

    private void addMenuButton(JPanel menuPanel, String text, String cardName) {
        JButton button = new JButton(text);
        button.setMaximumSize(new Dimension(180, 40));
        button.setPreferredSize(new Dimension(180, 40));
        button.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        button.setFocusPainted(false);
        
        button.addActionListener(e -> {
            CardLayout cl = (CardLayout) contentPanel.getLayout();
            cl.show(contentPanel, cardName);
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

    // 统一刷新方法
    public void refreshUserInfoAndPanels() {
        // 刷新顶部余额和积分
        balanceLabel.setText("余额: ￥" + String.format("%.2f", currentUser.getBalance()) +
                             " | 积分: " + currentUser.getPoints());
        // 刷新个人信息和订单面板
        for (Component comp : contentPanel.getComponents()) {
            if (comp instanceof UserProfilePanel) {
                ((UserProfilePanel) comp).updateUserInfo();
            }
            if (comp instanceof MyOrdersPanel) {
                ((MyOrdersPanel) comp).loadOrders();
            }
        }
    }
}