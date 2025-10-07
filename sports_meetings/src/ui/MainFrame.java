package ui;

import entity.User;
import ui.event.EventManagementPanel;
import ui.registration.EventRegistrationPanel;
import ui.registration.MyRegistrationsPanel;
import ui.registration.RegistrationManagementPanel;
import ui.arrange.ArrangeManagementPanel;
import ui.result.ResultManagementPanel;
import ui.result.ResultQueryUserPanel;
import ui.record.RecordInfoPanel;
import ui.certificate.CertificatePrintPanel;
import ui.user.UserManagementPanel;
import ui.user.ProfilePanel;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class MainFrame extends JFrame {
    private User currentUser;
    private JPanel contentPanel;
    private JPanel menuPanel;
    private Color menuBackground = new Color(51, 51, 51);
    private Color menuForeground = Color.WHITE;
    private Font menuFont = new Font("微软雅黑", Font.PLAIN, 14);

    public MainFrame(User user) {
        this.currentUser = user;
        initComponents();
        setupLayout();
        this.setTitle("郑州轻工业大学运动会管理系统");
        this.setSize(1024, 768);
        this.setLocationRelativeTo(null);
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

    private void initComponents() {
        contentPanel = new JPanel();
        contentPanel.setLayout(new BorderLayout());
        contentPanel.setBackground(Color.WHITE);

        menuPanel = new JPanel();
        menuPanel.setLayout(new BoxLayout(menuPanel, BoxLayout.Y_AXIS));
        menuPanel.setBackground(menuBackground);
        menuPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

        // 创建菜单
        if (currentUser.getRole() == 1) { // 管理员
            createAdminMenu();
        } else { // 普通用户
            createUserMenu();
        }
    }

    private JButton createMenuButton(String text) {
        JButton button = new JButton(text);
        button.setFont(menuFont);
        button.setForeground(menuForeground);
        button.setBackground(menuBackground);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setMaximumSize(new Dimension(200, 40));
        button.setPreferredSize(new Dimension(200, 40));
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // 添加鼠标悬停效果
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(70, 70, 70));
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(menuBackground);
            }
        });
        
        return button;
    }

    private void createAdminMenu() {
        // 添加系统标题
        JLabel titleLabel = new JLabel("运动会管理系统", SwingConstants.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 18));
        titleLabel.setForeground(menuForeground);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        titleLabel.setMaximumSize(new Dimension(200, 60));
        titleLabel.setPreferredSize(new Dimension(200, 60));
        menuPanel.add(titleLabel);
        menuPanel.add(Box.createVerticalStrut(20));

        // 用户管理菜单
        JButton userManagementBtn = createMenuButton("用户管理");
        userManagementBtn.addActionListener(e -> showUserManagement());
        menuPanel.add(userManagementBtn);
        
        // 项目管理菜单
        JButton eventManagementBtn = createMenuButton("项目管理");
        eventManagementBtn.addActionListener(e -> showEventManagement());
        menuPanel.add(eventManagementBtn);
        
        // 报名管理菜单
        JButton registrationManagementBtn = createMenuButton("报名管理");
        registrationManagementBtn.addActionListener(e -> showRegistrationManagement());
        menuPanel.add(registrationManagementBtn);
        
        // 比赛编排菜单
        JButton arrangeManagementBtn = createMenuButton("比赛编排");
        arrangeManagementBtn.addActionListener(e -> showArrangeManagement());
        menuPanel.add(arrangeManagementBtn);
        
        // 成绩管理菜单
        JButton resultManagementBtn = createMenuButton("成绩管理");
        resultManagementBtn.addActionListener(e -> showResultManagement());
        menuPanel.add(resultManagementBtn);
        
        // 系统管理菜单
        menuPanel.add(Box.createVerticalStrut(20));
        
        JButton recordInfoBtn = createMenuButton("破记录信息");
        recordInfoBtn.addActionListener(e -> showRecordInfo());
        menuPanel.add(recordInfoBtn);
        
        JButton certificatePrintBtn = createMenuButton("奖状打印");
        certificatePrintBtn.addActionListener(e -> showCertificatePrint());
        menuPanel.add(certificatePrintBtn);
        
        menuPanel.add(Box.createVerticalGlue());
        
        JButton logoutBtn = createMenuButton("退出登录");
        logoutBtn.addActionListener(e -> logout());
        menuPanel.add(logoutBtn);
        
        menuPanel.add(Box.createVerticalStrut(10));
    }

    private void createUserMenu() {
        // 添加系统标题
        JLabel titleLabel = new JLabel("运动会管理系统", SwingConstants.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 18));
        titleLabel.setForeground(menuForeground);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        titleLabel.setMaximumSize(new Dimension(200, 60));
        titleLabel.setPreferredSize(new Dimension(200, 60));
        menuPanel.add(titleLabel);
        menuPanel.add(Box.createVerticalStrut(20));


        
        // 我的报名菜单
        JButton registerBtn = createMenuButton("项目报名");
        registerBtn.addActionListener(e -> showEventRegistration());
        menuPanel.add(registerBtn);
        
        JButton myRegistrationsBtn = createMenuButton("我的报名记录");
        myRegistrationsBtn.addActionListener(e -> showMyRegistrations());
        menuPanel.add(myRegistrationsBtn);
        
        // 成绩查询菜单
        JButton resultQueryBtn = createMenuButton("成绩查询");
        resultQueryBtn.addActionListener(e -> showResultQuery());
        menuPanel.add(resultQueryBtn);
        
        // 系统菜单
        menuPanel.add(Box.createVerticalStrut(20));
        
        JButton profileBtn = createMenuButton("个人信息");
        profileBtn.addActionListener(e -> showProfile());
        menuPanel.add(profileBtn);
        
        menuPanel.add(Box.createVerticalGlue());
        
        JButton logoutBtn = createMenuButton("退出登录");
        logoutBtn.addActionListener(e -> logout());
        menuPanel.add(logoutBtn);
        
        menuPanel.add(Box.createVerticalStrut(10));
    }

    private void setupLayout() {
        // 设置整体布局
        this.setLayout(new BorderLayout());
        
        // 添加左侧菜单面板
        JScrollPane menuScrollPane = new JScrollPane(menuPanel);
        menuScrollPane.setBorder(null);
        menuScrollPane.setPreferredSize(new Dimension(200, this.getHeight()));
        this.add(menuScrollPane, BorderLayout.WEST);
        
        // 添加内容面板
        JPanel mainContent = new JPanel(new BorderLayout());
        mainContent.setBackground(Color.WHITE);
        mainContent.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // 添加欢迎信息
        JLabel welcomeLabel = new JLabel("欢迎使用郑州轻工业大学运动会管理系统", SwingConstants.CENTER);
        welcomeLabel.setFont(new Font("微软雅黑", Font.BOLD, 24));
        mainContent.add(welcomeLabel, BorderLayout.CENTER);
        
        contentPanel.add(mainContent, BorderLayout.CENTER);
        this.add(contentPanel, BorderLayout.CENTER);
    }
    
    // 显示不同的功能面板
    private void showUserManagement() {
        // 用户管理面板
        UserManagementPanel panel = new UserManagementPanel(currentUser);
        setContentPanel(panel, "用户管理");
    }
    
    private void showEventManagement() {
        // 项目管理面板
        EventManagementPanel panel = new EventManagementPanel(currentUser);
        setContentPanel(panel, "项目管理");
    }
    
    private void showRegistrationManagement() {
        // 报名管理面板
        RegistrationManagementPanel panel = new RegistrationManagementPanel(currentUser);
        setContentPanel(panel, "报名管理");
    }
    
    private void showArrangeManagement() {
        // 比赛编排面板
        ArrangeManagementPanel panel = new ArrangeManagementPanel(currentUser);
        setContentPanel(panel, "比赛编排");
    }
    
    private void showResultManagement() {
        // 成绩管理面板
        ResultManagementPanel panel = new ResultManagementPanel(currentUser);
        setContentPanel(panel, "成绩管理");
    }
    
    private void showRecordInfo() {
        // 破记录信息面板
        RecordInfoPanel panel = new RecordInfoPanel(currentUser);
        setContentPanel(panel, "破记录信息");
    }
    
    private void showCertificatePrint() {
        // 奖状打印面板
        CertificatePrintPanel panel = new CertificatePrintPanel(currentUser);
        setContentPanel(panel, "奖状打印");
    }
    

    
    private void showEventRegistration() {
        // 项目报名面板
        EventRegistrationPanel panel = new EventRegistrationPanel(currentUser);
        setContentPanel(panel, "项目报名");
    }
    
    private void showMyRegistrations() {
        // 我的报名记录面板
        MyRegistrationsPanel panel = new MyRegistrationsPanel(currentUser);
        setContentPanel(panel, "我的报名记录");
    }
    
    private void showResultQuery() {
        // 成绩查询面板
        ResultQueryUserPanel panel = new ResultQueryUserPanel(currentUser);
        setContentPanel(panel, "成绩查询");
    }
    
    private void showProfile() {
        // 个人信息面板
        ProfilePanel panel = new ProfilePanel(currentUser);
        setContentPanel(panel, "个人信息");
    }
    
    private void logout() {
        // 退出登录
        int option = JOptionPane.showConfirmDialog(
            this,
            "确定要退出登录吗？",
            "退出登录",
            JOptionPane.YES_NO_OPTION
        );
        
        if (option == JOptionPane.YES_OPTION) {
            this.dispose();
            new LoginFrame().setVisible(true);
        }
    }
    
    // 设置内容面板
    private void setContentPanel(JPanel panel, String title) {
        contentPanel.removeAll();
        contentPanel.add(panel, BorderLayout.CENTER);
        
        // 设置标题
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 18));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.add(titleLabel, BorderLayout.WEST);
        titlePanel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.LIGHT_GRAY));
        
        contentPanel.add(titlePanel, BorderLayout.NORTH);
        
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    public static void main(String[] args) {
        // 设置界面外观
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        // 测试用户界面
        SwingUtilities.invokeLater(() -> {
            User testUser = new User();
            testUser.setRole(1); // 设置为管理员
            MainFrame frame = new MainFrame(testUser);
            frame.setVisible(true);
        });
    }
} 