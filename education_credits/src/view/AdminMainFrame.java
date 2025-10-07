package view;

import javax.swing.*;
import java.awt.*;
import view.panels.TeacherManagementPanel;
import view.panels.StudentManagementPanel;

public class AdminMainFrame extends JFrame {

    private int userId;
    private JPanel contentPanel;
    
    public AdminMainFrame(int userId) {
        this.userId = userId;
        initializeUI();
    }

    private void initializeUI() {
        setTitle("教育学分管理系统 - 管理员界面");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 600);
        setLocationRelativeTo(null);
        
        // 使用蓝白配色
        Color backgroundColor = new Color(240, 248, 255);
        Color sidebarColor = new Color(70, 130, 180);
        
        // 创建主面板
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout());
        
        // 创建侧边栏
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(sidebarColor);
        sidebar.setPreferredSize(new Dimension(200, getHeight()));
        
        // 创建菜单按钮
        addMenuButton(sidebar, "教师信息管理");
        addMenuButton(sidebar, "学生信息管理");

        addMenuButton(sidebar, "退出登录");
        
        // 创建内容面板
        contentPanel = new JPanel();
        contentPanel.setBackground(backgroundColor);
        contentPanel.setLayout(new BorderLayout());
        
        // 默认显示欢迎信息
        showWelcomeMessage();
        
        // 添加组件到主面板
        mainPanel.add(sidebar, BorderLayout.WEST);
        mainPanel.add(contentPanel, BorderLayout.CENTER);
        
        // 添加主面板到窗口
        add(mainPanel);
    }
    
    private void addMenuButton(JPanel sidebar, String text) {
        JButton button = new JButton(text);
        button.setMaximumSize(new Dimension(200, 40));
        button.setBackground(new Color(70, 130, 180));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        
        button.addActionListener(e -> {
            switch(text) {
                case "教师信息管理":
                    showTeacherManagement();
                    break;
                case "学生信息管理":
                    showStudentManagement();
                    break;
                case "退出登录":
                    logout();
                    break;
            }
        });
        
        sidebar.add(Box.createRigidArea(new Dimension(0, 5)));
        sidebar.add(button);
    }
    
    private void showWelcomeMessage() {
        contentPanel.removeAll();
        JLabel welcomeLabel = new JLabel("欢迎使用教育学分管理系统", SwingConstants.CENTER);
        welcomeLabel.setFont(new Font("微软雅黑", Font.BOLD, 24));
        contentPanel.add(welcomeLabel, BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
    }
    
    private void showTeacherManagement() {
        contentPanel.removeAll();
        TeacherManagementPanel panel = new TeacherManagementPanel();
        contentPanel.add(panel, BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
    }
    
    private void showStudentManagement() {
        contentPanel.removeAll();
        StudentManagementPanel panel = new StudentManagementPanel();
        contentPanel.add(panel, BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
    }
    

    

    
    private void logout() {
        int choice = JOptionPane.showConfirmDialog(
            this,
            "确定要退出登录吗？",
            "退出确认",
            JOptionPane.YES_NO_OPTION
        );
        
        if (choice == JOptionPane.YES_OPTION) {
            this.dispose();
            new LoginFrame().setVisible(true);
        }
    }
} 