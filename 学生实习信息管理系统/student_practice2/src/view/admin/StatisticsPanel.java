package view.admin;

import dao.*;
import dao.impl.*;
import entity.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

/**
 * 管理员数据统计分析面板
 */
public class StatisticsPanel extends JPanel {
    private UserDao userDao = new UserDaoImpl();
    private StudentDao studentDao = new StudentDaoImpl();
    private TeacherDao teacherDao = new TeacherDaoImpl();
    private CompanyDao companyDao = new CompanyDaoImpl();
    private JobDao jobDao = new JobDaoImpl();
    private ApplicationDao applicationDao = new ApplicationDaoImpl();
    
    // 统计数据标签
    private JLabel totalUsersLabel;
    private JLabel totalStudentsLabel;
    private JLabel totalTeachersLabel;
    private JLabel totalCompaniesLabel;
    private JLabel totalJobsLabel;
    private JLabel totalApplicationsLabel;
    
    // 表格
    private JTable dataTable;
    private DefaultTableModel tableModel;
    
    public StatisticsPanel() {
        setLayout(new BorderLayout());
        
        // 创建标题面板
        JPanel titlePanel = new JPanel();
        JLabel titleLabel = new JLabel("数据统计分析");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 24));
        titlePanel.add(titleLabel);
        add(titlePanel, BorderLayout.NORTH);
        
        // 创建统计面板
        JPanel statsPanel = new JPanel(new GridLayout(2, 3, 10, 10));
        statsPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // 用户统计
        JPanel userStatsPanel = createStatsPanel("用户统计");
        totalUsersLabel = new JLabel("0");
        totalUsersLabel.setFont(new Font("微软雅黑", Font.BOLD, 24));
        userStatsPanel.add(totalUsersLabel);
        statsPanel.add(userStatsPanel);
        
        // 学生统计
        JPanel studentStatsPanel = createStatsPanel("学生统计");
        totalStudentsLabel = new JLabel("0");
        totalStudentsLabel.setFont(new Font("微软雅黑", Font.BOLD, 24));
        studentStatsPanel.add(totalStudentsLabel);
        statsPanel.add(studentStatsPanel);
        
        // 教师统计
        JPanel teacherStatsPanel = createStatsPanel("教师统计");
        totalTeachersLabel = new JLabel("0");
        totalTeachersLabel.setFont(new Font("微软雅黑", Font.BOLD, 24));
        teacherStatsPanel.add(totalTeachersLabel);
        statsPanel.add(teacherStatsPanel);
        
        // 企业统计
        JPanel companyStatsPanel = createStatsPanel("企业统计");
        totalCompaniesLabel = new JLabel("0");
        totalCompaniesLabel.setFont(new Font("微软雅黑", Font.BOLD, 24));
        companyStatsPanel.add(totalCompaniesLabel);
        statsPanel.add(companyStatsPanel);
        
        // 岗位统计
        JPanel jobStatsPanel = createStatsPanel("岗位统计");
        totalJobsLabel = new JLabel("0");
        totalJobsLabel.setFont(new Font("微软雅黑", Font.BOLD, 24));
        jobStatsPanel.add(totalJobsLabel);
        statsPanel.add(jobStatsPanel);
        
        // 应聘统计
        JPanel applicationStatsPanel = createStatsPanel("应聘统计");
        totalApplicationsLabel = new JLabel("0");
        totalApplicationsLabel.setFont(new Font("微软雅黑", Font.BOLD, 24));
        applicationStatsPanel.add(totalApplicationsLabel);
        statsPanel.add(applicationStatsPanel);
        
        // 添加统计面板
        add(statsPanel, BorderLayout.CENTER);
        
        // 创建数据表格面板
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBorder(BorderFactory.createTitledBorder("详细数据"));
        
        // 创建表格模型
        String[] columnNames = {"类别", "数量", "备注"};
        tableModel = new DefaultTableModel(columnNames, 0);
        
        // 创建表格
        dataTable = new JTable(tableModel);
        dataTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        dataTable.getTableHeader().setReorderingAllowed(false);
        
        // 添加表格到滚动面板
        JScrollPane scrollPane = new JScrollPane(dataTable);
        tablePanel.add(scrollPane, BorderLayout.CENTER);
        
        // 添加表格面板
        add(tablePanel, BorderLayout.SOUTH);
        
        // 创建按钮面板
        JPanel buttonPanel = new JPanel();
        
        // 刷新按钮
        JButton refreshButton = new JButton("刷新数据");
        refreshButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadStatisticsData();
            }
        });
        buttonPanel.add(refreshButton);
        
        // 导出按钮
        JButton exportButton = new JButton("导出数据");
        exportButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                JOptionPane.showMessageDialog(StatisticsPanel.this, 
                    "导出功能待实现", "提示", JOptionPane.INFORMATION_MESSAGE);
            }
        });
        buttonPanel.add(exportButton);
        
        // 添加按钮面板
        add(buttonPanel, BorderLayout.SOUTH);
        
        // 加载统计数据
        loadStatisticsData();
    }
    
    /**
     * 创建统计面板
     */
    private JPanel createStatsPanel(String title) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createTitledBorder(title));
        
        return panel;
    }
    
    /**
     * 加载统计数据
     */
    private void loadStatisticsData() {
        // 清空表格
        tableModel.setRowCount(0);
        
        try {
            // 获取用户总数
            List<User> users = userDao.findAll();
            int totalUsers = users.size();
            totalUsersLabel.setText(String.valueOf(totalUsers));
            tableModel.addRow(new Object[]{"用户总数", totalUsers, ""});
            
            // 获取学生总数
            int totalStudents = 0;
            for (User user : users) {
                if (user.getRole() == 1) {
                    totalStudents++;
                }
            }
            totalStudentsLabel.setText(String.valueOf(totalStudents));
            tableModel.addRow(new Object[]{"学生总数", totalStudents, ""});
            
            // 获取教师总数
            int totalTeachers = 0;
            for (User user : users) {
                if (user.getRole() == 2) {
                    totalTeachers++;
                }
            }
            totalTeachersLabel.setText(String.valueOf(totalTeachers));
            tableModel.addRow(new Object[]{"教师总数", totalTeachers, ""});
            
            // 获取企业总数
            int totalCompanies = 0;
            for (User user : users) {
                if (user.getRole() == 3) {
                    totalCompanies++;
                }
            }
            totalCompaniesLabel.setText(String.valueOf(totalCompanies));
            tableModel.addRow(new Object[]{"企业总数", totalCompanies, ""});
            
            // 获取岗位总数
            List<Job> jobs = jobDao.findAll();
            int totalJobs = jobs.size();
            totalJobsLabel.setText(String.valueOf(totalJobs));
            tableModel.addRow(new Object[]{"岗位总数", totalJobs, ""});
            
            // 统计招聘中的岗位
            int activeJobs = 0;
            for (Job job : jobs) {
                if (job.getStatus() == 0) { // 招聘中
                    activeJobs++;
                }
            }
            tableModel.addRow(new Object[]{"招聘中岗位", activeJobs, ""});
            
            // 统计已结束的岗位
            int closedJobs = totalJobs - activeJobs;
            tableModel.addRow(new Object[]{"已结束岗位", closedJobs, ""});
            
            // 获取应聘总数
            // 注意：这里假设applicationDao有findAll方法，如果没有，需要添加
            List<Application> applications = applicationDao.findAll();
            int totalApplications = applications.size();
            totalApplicationsLabel.setText(String.valueOf(totalApplications));
            tableModel.addRow(new Object[]{"应聘总数", totalApplications, ""});
            
            // 统计待处理的应聘
            int pendingApplications = 0;
            for (Application application : applications) {
                if (application.getStatus() == 0) { // 待处理
                    pendingApplications++;
                }
            }
            tableModel.addRow(new Object[]{"待处理应聘", pendingApplications, ""});
            
            // 统计已通过的应聘
            int acceptedApplications = 0;
            for (Application application : applications) {
                if (application.getStatus() == 1) { // 已通过
                    acceptedApplications++;
                }
            }
            tableModel.addRow(new Object[]{"已通过应聘", acceptedApplications, ""});
            
            // 统计已拒绝的应聘
            int rejectedApplications = 0;
            for (Application application : applications) {
                if (application.getStatus() == 2) { // 已拒绝
                    rejectedApplications++;
                }
            }
            tableModel.addRow(new Object[]{"已拒绝应聘", rejectedApplications, ""});
            
            // 统计已评分的应聘
            int scoredApplications = 0;
            for (Application application : applications) {
                if (application.getScore() != null) {
                    scoredApplications++;
                }
            }
            tableModel.addRow(new Object[]{"已评分应聘", scoredApplications, ""});
            
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, 
                "加载统计数据失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
} 