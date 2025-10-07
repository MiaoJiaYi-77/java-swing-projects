package view;

import javax.swing.*;
import java.awt.*;
import view.panels.CreditStandardPanel;
import view.panels.SelfEvaluationPanel;
import view.panels.CreditRecordPanel;
import view.panels.PersonalInfoPanel;

public class StudentMainFrame extends JFrame {
    private int userId;
    private JPanel contentPanel;
    
    public StudentMainFrame(int userId) {
        this.userId = userId;
        initializeUI();
    }
    
    private void initializeUI() {
        setTitle("教育学分管理系统 - 学生界面");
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
        addMenuButton(sidebar, "个人信息");
        addMenuButton(sidebar, "评分标准");
        addMenuButton(sidebar, "德育自评");
        addMenuButton(sidebar, "我的学分");
        addMenuButton(sidebar, "退出登录");
        
        // 创建内容面板
        contentPanel = new JPanel();
        contentPanel.setBackground(backgroundColor);
        contentPanel.setLayout(new BorderLayout());
        
        // 默认显示个人信息
        showPersonalInfo();
        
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
                case "个人信息":
                    showPersonalInfo();
                    break;
                case "评分标准":
                    showCreditStandard();
                    break;
                case "德育自评":
                    showSelfEvaluation();
                    break;
                case "我的学分":
                    showMyCredits();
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
    
    private void showPersonalInfo() {
        contentPanel.removeAll();
        PersonalInfoPanel panel = new PersonalInfoPanel(userId);
        contentPanel.add(panel, BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
    }
    
    private void showCreditStandard() {
        contentPanel.removeAll();
        CreditStandardPanel panel = new CreditStandardPanel();
        contentPanel.add(panel, BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
    }
    
    private void showSelfEvaluation() {
        contentPanel.removeAll();
        SelfEvaluationPanel panel = new SelfEvaluationPanel(userId);
        contentPanel.add(panel, BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
    }
    
    private void showMyCredits() {
        contentPanel.removeAll();
        CreditRecordPanel panel = new CreditRecordPanel(userId);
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