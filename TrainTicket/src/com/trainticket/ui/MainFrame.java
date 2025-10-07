package com.trainticket.ui;

import com.trainticket.model.User;
import javax.swing.*;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Date;

public class MainFrame extends JFrame {
    private User currentUser;
    private JTabbedPane tabbedPane;
    private SimpleDateFormat dateFormat;
    private JLabel refreshStatusLabel;
    private JButton refreshButton;

    public MainFrame(User user) {
        this.currentUser = user;
        this.dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        initComponents();
        setTitle("火车票订票系统 - " + (user.isAdmin() ? "管理员" : "用户") + ": " + user.getUsername());
        setSize(1000, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

    private void initComponents() {
        // 创建主面板
        JPanel mainPanel = new JPanel(new BorderLayout());
        
        // 创建选项卡面板
        tabbedPane = new JTabbedPane();
        
        // 添加车次查询面板
        tabbedPane.addTab("车次查询", new TicketSearchPanel(currentUser));
        
        // 添加订单管理面板
        tabbedPane.addTab("订单管理", new OrderManagePanel(currentUser));
        
        // 添加乘客管理面板
        tabbedPane.addTab("乘客管理", new PassengerManagePanel(currentUser));
        
        // 如果是管理员，添加用户管理面板
        if (currentUser.isAdmin()) {
            tabbedPane.addTab("用户管理", new UserManagePanel(currentUser));
        }
        
        mainPanel.add(tabbedPane, BorderLayout.CENTER);

        // 创建底部面板
        JPanel bottomPanel = new JPanel(new BorderLayout());
        
        // 创建左侧刷新面板
        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        
        // 创建刷新按钮
        refreshButton = new JButton("刷新");
        refreshButton.addActionListener(e -> refreshCurrentPanel());
        leftPanel.add(refreshButton);
        
        // 创建刷新状态标签
        refreshStatusLabel = new JLabel("最后刷新时间: " + dateFormat.format(new Date()));
        refreshStatusLabel.setForeground(Color.GRAY);
        leftPanel.add(refreshStatusLabel);
        
        bottomPanel.add(leftPanel, BorderLayout.WEST);
        
        // 添加底部面板到主面板
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
    }

    private void refreshCurrentPanel() {
        Component selectedComponent = tabbedPane.getSelectedComponent();
        if (selectedComponent instanceof TicketSearchPanel) {
            ((TicketSearchPanel) selectedComponent).loadTrains();
        } else if (selectedComponent instanceof OrderManagePanel) {
            ((OrderManagePanel) selectedComponent).loadOrders();
        } else if (selectedComponent instanceof PassengerManagePanel) {
            ((PassengerManagePanel) selectedComponent).loadPassengers();
        } else if (selectedComponent instanceof UserManagePanel) {
            ((UserManagePanel) selectedComponent).loadUsers();
        }
        
        // 更新刷新状态
        refreshStatusLabel.setText("最后刷新时间: " + dateFormat.format(new Date()));
    }
} 