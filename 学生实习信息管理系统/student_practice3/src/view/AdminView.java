package view;

import javax.swing.*;
import java.awt.*;

public class AdminView extends JFrame {
    private final int userId;
    private JTabbedPane tabbedPane;
    
    public AdminView(int userId) {
        this.userId = userId;
        initComponents();
    }
    
    private void initComponents() {
        setTitle("系统管理");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());
        
        // 创建选项卡面板
        tabbedPane = new JTabbedPane();
        
        // 添加各个管理模块
        tabbedPane.addTab("学生管理", new StudentManagementPanel());
        tabbedPane.addTab("企业管理", new CompanyManagementPanel());
        tabbedPane.addTab("实习管理", new InternshipManagementPanel());
        tabbedPane.addTab("日志管理", new LogManagementPanel());
        tabbedPane.addTab("成绩管理", new ScoreManagementPanel());
        
        add(tabbedPane, BorderLayout.CENTER);
    }
    
    public static void main(String[] args) {
        // 测试用例
        SwingUtilities.invokeLater(() -> {
            AdminView view = new AdminView(1);
            view.setVisible(true);
        });
    }
} 