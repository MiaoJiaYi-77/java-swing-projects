package view;

import entity.Application;
import utils.InternshipManager;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.List;

public class ApplicationManageView extends JFrame {
    private final Integer companyId;
    private JTable applicationTable;
    private DefaultTableModel tableModel;
    private JButton approveButton;
    private JButton rejectButton;
    private JButton refreshButton;
    private JButton viewResumeButton;
    
    public ApplicationManageView(Integer companyId) {
        this.companyId = companyId;
        initComponents();
        loadApplications();
    }
    
    private void initComponents() {
        setTitle("应聘申请管理");
        setSize(800, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        
        // 创建表格模型
        String[] columnNames = {"ID", "学生姓名", "职位名称", "申请日期", "状态"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // 设置表格不可编辑
            }
        };
        
        // 创建表格
        applicationTable = new JTable(tableModel);
        applicationTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(applicationTable);
        
        // 按钮面板
        JPanel buttonPanel = new JPanel();
        approveButton = new JButton("通过申请");
        rejectButton = new JButton("拒绝申请");
        viewResumeButton = new JButton("查看简历");
        refreshButton = new JButton("刷新列表");
        
        buttonPanel.add(approveButton);
        buttonPanel.add(rejectButton);
        buttonPanel.add(viewResumeButton);
        buttonPanel.add(refreshButton);
        
        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
        
        // 添加事件监听
        setupListeners();
    }
    
    private void setupListeners() {
        // 通过申请按钮事件
        approveButton.addActionListener(e -> {
            int selectedRow = applicationTable.getSelectedRow();
            if (selectedRow >= 0) {
                int applicationId = (int) tableModel.getValueAt(selectedRow, 0);
                processApplication(applicationId, "已通过");
            } else {
                JOptionPane.showMessageDialog(this, "请先选择一个申请！", "提示", JOptionPane.INFORMATION_MESSAGE);
            }
        });
        
        // 拒绝申请按钮事件
        rejectButton.addActionListener(e -> {
            int selectedRow = applicationTable.getSelectedRow();
            if (selectedRow >= 0) {
                int applicationId = (int) tableModel.getValueAt(selectedRow, 0);
                processApplication(applicationId, "已拒绝");
            } else {
                JOptionPane.showMessageDialog(this, "请先选择一个申请！", "提示", JOptionPane.INFORMATION_MESSAGE);
            }
        });
        
        // 查看简历按钮事件
        viewResumeButton.addActionListener(e -> {
            int selectedRow = applicationTable.getSelectedRow();
            if (selectedRow >= 0) {
                String studentName = (String) tableModel.getValueAt(selectedRow, 1);
                JOptionPane.showMessageDialog(this, "查看" + studentName + "的简历功能将在后续版本中实现。", "提示", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "请先选择一个申请！", "提示", JOptionPane.INFORMATION_MESSAGE);
            }
        });
        
        // 刷新列表按钮事件
        refreshButton.addActionListener(e -> loadApplications());
    }
    
    private void loadApplications() {
        // 清空表格
        tableModel.setRowCount(0);
        
        // 获取企业收到的申请
        List<Application> applications = InternshipManager.getCompanyApplications(companyId);
        
        // 格式化日期
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        
        // 添加数据到表格
        for (Application application : applications) {
            Object[] rowData = {
                application.getId(),
                application.getStudentName(),
                application.getPosition(),
                dateFormat.format(application.getApplyDate()),
                application.getStatus()
            };
            tableModel.addRow(rowData);
        }
    }
    
    private void processApplication(int applicationId, String status) {
        // 确认操作
        String action = status.equals("已通过") ? "通过" : "拒绝";
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "确定要" + action + "该申请吗？",
            "确认操作",
            JOptionPane.YES_NO_OPTION
        );
        
        if (confirm == JOptionPane.YES_OPTION) {
            // 处理申请
            boolean success = InternshipManager.processApplication(applicationId, status);
            
            if (success) {
                JOptionPane.showMessageDialog(this, "操作成功！");
                loadApplications(); // 刷新列表
            } else {
                JOptionPane.showMessageDialog(this, "操作失败，请稍后重试！", "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    public static void main(String[] args) {
        // 测试用例
        SwingUtilities.invokeLater(() -> {
            ApplicationManageView view = new ApplicationManageView(1);
            view.setVisible(true);
        });
    }
} 