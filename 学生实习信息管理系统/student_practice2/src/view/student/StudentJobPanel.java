package view.student;

import dao.ApplicationDao;
import dao.JobDao;
import dao.impl.ApplicationDaoImpl;
import dao.impl.JobDaoImpl;
import entity.Application;
import entity.Job;
import entity.Student;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Date;
import java.util.List;

/**
 * 学生实习岗位面板
 */
public class StudentJobPanel extends JPanel {
    private Student student;
    private JobDao jobDao = new JobDaoImpl();
    private ApplicationDao applicationDao = new ApplicationDaoImpl();
    private JTable jobTable;
    private DefaultTableModel tableModel;
    private JButton applyButton;
    private JButton refreshButton;
    
    public StudentJobPanel(Student student) {
        this.student = student;
        setLayout(new BorderLayout());
        
        // 创建标题面板
        JPanel titlePanel = new JPanel();
        JLabel titleLabel = new JLabel("实习岗位");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 24));
        titlePanel.add(titleLabel);
        add(titlePanel, BorderLayout.NORTH);
        
        // 创建表格面板
        String[] columnNames = {"ID", "企业名称", "岗位名称", "岗位描述", "要求", "招聘人数", "发布时间", "状态"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        jobTable = new JTable(tableModel);
        jobTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // 设置表格列宽
        jobTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        jobTable.getColumnModel().getColumn(1).setPreferredWidth(100);
        jobTable.getColumnModel().getColumn(2).setPreferredWidth(100);
        jobTable.getColumnModel().getColumn(3).setPreferredWidth(200);
        jobTable.getColumnModel().getColumn(4).setPreferredWidth(200);
        jobTable.getColumnModel().getColumn(5).setPreferredWidth(80);
        jobTable.getColumnModel().getColumn(6).setPreferredWidth(150);
        jobTable.getColumnModel().getColumn(7).setPreferredWidth(80);
        
        // 添加表格滚动面板
        JScrollPane scrollPane = new JScrollPane(jobTable);
        add(scrollPane, BorderLayout.CENTER);
        
        // 创建按钮面板
        JPanel buttonPanel = new JPanel();
        
        // 申请按钮
        applyButton = new JButton("申请岗位");
        applyButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                applyJob();
            }
        });
        buttonPanel.add(applyButton);
        
        // 刷新按钮
        refreshButton = new JButton("刷新");
        refreshButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                refreshJobList();
            }
        });
        buttonPanel.add(refreshButton);
        
        add(buttonPanel, BorderLayout.SOUTH);
        
        // 加载岗位列表
        refreshJobList();
    }
    
    /**
     * 刷新岗位列表
     */
    private void refreshJobList() {
        // 清空表格
        tableModel.setRowCount(0);
        
        // 获取所有岗位
        List<Job> jobs = jobDao.findAll();
        for (Job job : jobs) {
            // 检查是否已申请
            Application application = applicationDao.findByStudentAndJob(student.getId(), job.getId());
            String status = application == null ? "未申请" : 
                          application.getStatus() == 0 ? "待处理" :
                          application.getStatus() == 1 ? "已通过" : "已拒绝";
            
            Object[] rowData = {
                job.getId(),
                job.getCompanyName(),
                job.getTitle(),
                job.getDescription(),
                job.getRequirements(),
                job.getCount(),
                job.getPublishDate(),
                status
            };
            tableModel.addRow(rowData);
        }
    }
    
    /**
     * 申请岗位
     */
    private void applyJob() {
        int selectedRow = jobTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请选择要申请的岗位", "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        // 获取选中的岗位ID
        int jobId = (int) tableModel.getValueAt(selectedRow, 0);
        String status = (String) tableModel.getValueAt(selectedRow, 7);
        
        if (!"未申请".equals(status)) {
            JOptionPane.showMessageDialog(this, "该岗位已申请", "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        // 创建申请记录
        Application application = new Application();
        application.setStudentId(student.getId());
        application.setJobId(jobId);
        application.setApplyDate(new Date());
        application.setStatus(0); // 待处理
        
        // 保存申请记录
        int result = applicationDao.add(application);
        if (result > 0) {
            JOptionPane.showMessageDialog(this, "申请成功", "提示", JOptionPane.INFORMATION_MESSAGE);
            refreshJobList();
        } else {
            JOptionPane.showMessageDialog(this, "申请失败", "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
} 