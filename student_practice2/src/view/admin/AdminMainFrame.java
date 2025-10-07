package view.admin;

import entity.User;
import view.LoginFrame;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/**
 * 管理员主界面
 */
public class AdminMainFrame extends JFrame {
    private User user;
    private JPanel contentPanel;
    private CardLayout cardLayout;
    
    // 菜单项
    private JMenuItem userMenuItem;
    private JMenuItem statsMenuItem;
    private JMenuItem configMenuItem;
    private JMenuItem logoutMenuItem;
    
    // 面板名称常量
    private static final String USER_PANEL = "USER_PANEL";
    private static final String STATS_PANEL = "STATS_PANEL";
    private static final String CONFIG_PANEL = "CONFIG_PANEL";
    
    public AdminMainFrame(User user) {
        this.user = user;
        
        // 设置窗口属性
        setTitle("学生实习信息管理系统 - 管理员");
        setSize(1000, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        
        // 添加窗口关闭事件
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                int option = JOptionPane.showConfirmDialog(
                    AdminMainFrame.this,
                    "确定要退出系统吗？",
                    "确认退出",
                    JOptionPane.YES_NO_OPTION);
                
                if (option == JOptionPane.YES_OPTION) {
                    System.exit(0);
                }
            }
        });
        
        // 创建菜单栏
        createMenuBar();
        
        // 创建内容面板
        contentPanel = new JPanel();
        cardLayout = new CardLayout();
        contentPanel.setLayout(cardLayout);
        
        // 添加各个功能面板
        contentPanel.add(new UserManagementPanel(), USER_PANEL);
        contentPanel.add(new StatisticsPanel(), STATS_PANEL);
        contentPanel.add(new SystemConfigPanel(), CONFIG_PANEL);
        
        // 添加内容面板到窗口
        add(contentPanel, BorderLayout.CENTER);
        
        // 显示用户管理面板
        cardLayout.show(contentPanel, USER_PANEL);
    }
    
    /**
     * 创建菜单栏
     */
    private void createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        
        // 用户管理菜单
        JMenu userMenu = new JMenu("用户管理");
        userMenuItem = new JMenuItem("用户列表");
        userMenuItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cardLayout.show(contentPanel, USER_PANEL);
            }
        });
        userMenu.add(userMenuItem);
        menuBar.add(userMenu);
        
        // 数据统计菜单
        JMenu statsMenu = new JMenu("数据统计");
        statsMenuItem = new JMenuItem("统计分析");
        statsMenuItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cardLayout.show(contentPanel, STATS_PANEL);
            }
        });
        statsMenu.add(statsMenuItem);
        menuBar.add(statsMenu);
        
        // 系统配置菜单
        JMenu configMenu = new JMenu("系统配置");
        configMenuItem = new JMenuItem("配置管理");
        configMenuItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cardLayout.show(contentPanel, CONFIG_PANEL);
            }
        });
        configMenu.add(configMenuItem);
        menuBar.add(configMenu);
        
        // 系统菜单
        JMenu systemMenu = new JMenu("系统");
        logoutMenuItem = new JMenuItem("退出登录");
        logoutMenuItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                logout();
            }
        });
        systemMenu.add(logoutMenuItem);
        menuBar.add(systemMenu);
        
        // 设置菜单栏
        setJMenuBar(menuBar);
    }
    
    /**
     * 退出登录
     */
    private void logout() {
        int option = JOptionPane.showConfirmDialog(
            this,
            "确定要退出登录吗？",
            "确认退出",
            JOptionPane.YES_NO_OPTION);
        
        if (option == JOptionPane.YES_OPTION) {
            dispose();
            new LoginFrame().setVisible(true);
        }
    }
    
    /**
     * 主方法，用于测试
     */
    public static void main(String[] args) {
        // 创建测试用户
        User testUser = new User();
        testUser.setId(1);
        testUser.setUsername("admin");
        testUser.setRole(4); // 管理员用户
        
        // 显示主界面
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new AdminMainFrame(testUser).setVisible(true);
            }
        });
    }
} 