package view;

import javax.swing.*;
import java.awt.*;
import view.panels.CreditReviewPanel;
import view.panels.CreditStatisticsPanel;

public class TeacherMainFrame extends JFrame {
    private int teacherId;
    private JPanel contentPanel;
    
    public TeacherMainFrame(int teacherId) {
        this.teacherId = teacherId;
        initializeUI();
    }
    
    private void initializeUI() {
        setTitle("教育学分管理系统 - 教师界面");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 700);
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
        addMenuButton(sidebar, "学分审核");
        addMenuButton(sidebar, "学分统计");
        addMenuButton(sidebar, "退出登录");
        
        // 创建内容面板
        contentPanel = new JPanel();
        contentPanel.setBackground(backgroundColor);
        contentPanel.setLayout(new BorderLayout());
        
        // 默认显示学分审核页面
        showCreditReview();
        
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
                case "学分审核":
                    showCreditReview();
                    break;
                case "学分统计":
                    showCreditStatistics();
                    break;
                case "退出登录":
                    logout();
                    break;
            }
        });
        
        // 添加鼠标悬停效果
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(100, 149, 237));
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(70, 130, 180));
            }
        });
        
        sidebar.add(Box.createRigidArea(new Dimension(0, 5)));
        sidebar.add(button);
    }
    
    private void showCreditReview() {
        contentPanel.removeAll();
        CreditReviewPanel panel = new CreditReviewPanel(teacherId);
        contentPanel.add(panel, BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
    }
    
    private void showCreditStatistics() {
        contentPanel.removeAll();
        CreditStatisticsPanel panel = new CreditStatisticsPanel(teacherId);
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