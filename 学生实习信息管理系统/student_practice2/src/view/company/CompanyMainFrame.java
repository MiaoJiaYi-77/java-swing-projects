package view.company;

import dao.CompanyDao;
import dao.impl.CompanyDaoImpl;
import entity.Company;
import entity.User;
import view.LoginFrame;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/**
 * 企业主界面
 */
public class CompanyMainFrame extends JFrame {
    private User user;
    private Company company;
    private CompanyDao companyDao = new CompanyDaoImpl();
    private JPanel contentPanel;
    private CardLayout cardLayout;
    
    // 菜单项
    private JMenuItem infoMenuItem;
    private JMenuItem jobMenuItem;
    private JMenuItem applicationMenuItem;
    private JMenuItem logoutMenuItem;
    
    // 面板名称常量
    private static final String INFO_PANEL = "INFO_PANEL";
    private static final String JOB_PANEL = "JOB_PANEL";
    private static final String APPLICATION_PANEL = "APPLICATION_PANEL";
    
    public CompanyMainFrame(User user) {
        this.user = user;
        
        // 获取企业信息
        company = companyDao.findByUserId(user.getId());
        if (company == null) {
            JOptionPane.showMessageDialog(this, "无法获取企业信息", "错误", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
        
        // 设置窗口属性
        setTitle("企业实习管理系统 - " + company.getName());
        setSize(1000, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        
        // 添加窗口关闭事件
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                int option = JOptionPane.showConfirmDialog(
                    CompanyMainFrame.this,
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
        contentPanel.add(new CompanyInfoPanel(company), INFO_PANEL);
        contentPanel.add(new CompanyJobPanel(company), JOB_PANEL);
        contentPanel.add(new CompanyApplicationPanel(company), APPLICATION_PANEL);
        
        // 添加内容面板到窗口
        add(contentPanel, BorderLayout.CENTER);
        
        // 显示企业信息面板
        cardLayout.show(contentPanel, INFO_PANEL);
    }
    
    /**
     * 创建菜单栏
     */
    private void createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        
        // 企业信息菜单
        JMenu infoMenu = new JMenu("企业信息");
        infoMenuItem = new JMenuItem("查看/编辑企业信息");
        infoMenuItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cardLayout.show(contentPanel, INFO_PANEL);
            }
        });
        infoMenu.add(infoMenuItem);
        menuBar.add(infoMenu);
        
        // 岗位管理菜单
        JMenu jobMenu = new JMenu("岗位管理");
        jobMenuItem = new JMenuItem("岗位列表");
        jobMenuItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cardLayout.show(contentPanel, JOB_PANEL);
            }
        });
        jobMenu.add(jobMenuItem);
        menuBar.add(jobMenu);
        
        // 应聘管理菜单
        JMenu applicationMenu = new JMenu("应聘管理");
        applicationMenuItem = new JMenuItem("应聘列表");
        applicationMenuItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cardLayout.show(contentPanel, APPLICATION_PANEL);
            }
        });
        applicationMenu.add(applicationMenuItem);
        menuBar.add(applicationMenu);
        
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
        testUser.setUsername("company");
        testUser.setRole(3); // 企业用户
        
        // 显示主界面
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new CompanyMainFrame(testUser).setVisible(true);
            }
        });
    }
} 