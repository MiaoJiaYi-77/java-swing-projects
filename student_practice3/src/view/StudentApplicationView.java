package view;

import entity.Application;
import utils.InternshipManager;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.List;

public class StudentApplicationView extends JFrame {
    private final Integer studentId;
    private JTable applicationTable;
    private DefaultTableModel tableModel;
    private JButton refreshButton;
    private JButton cancelButton;
    
    public StudentApplicationView(Integer studentId) {
        this.studentId = studentId;
        initComponents();
        loadApplications();
    }
    
    private void initComponents() {
        setTitle("我的申请");
        setSize(700, 400);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        
        // 创建表格模型
        String[] columnNames = {"ID", "职位名称", "企业名称", "申请日期", "状态"};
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
        refreshButton = new JButton("刷新列表");
        cancelButton = new JButton("取消申请");
        
        buttonPanel.add(refreshButton);
        buttonPanel.add(cancelButton);
        
        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
        
        // 添加事件监听
        setupListeners();
    }
    
    private void setupListeners() {
        // 刷新列表按钮事件
        refreshButton.addActionListener(e -> loadApplications());
        
        // 取消申请按钮事件
        cancelButton.addActionListener(e -> {
            int selectedRow = applicationTable.getSelectedRow();
            if (selectedRow >= 0) {
                String status = (String) tableModel.getValueAt(selectedRow, 4);
                if ("待处理".equals(status)) {
                    int applicationId = (int) tableModel.getValueAt(selectedRow, 0);
                    cancelApplication(applicationId);
                } else {
                    JOptionPane.showMessageDialog(this, "只能取消'待处理'状态的申请！", "提示", JOptionPane.INFORMATION_MESSAGE);
                }
            } else {
                JOptionPane.showMessageDialog(this, "请先选择一个申请！", "提示", JOptionPane.INFORMATION_MESSAGE);
            }
        });
    }
    
    private void loadApplications() {
        // 清空表格
        tableModel.setRowCount(0);
        
        // 获取学生的申请列表
        List<Application> applications = InternshipManager.getStudentApplications(studentId);
        
        // 格式化日期
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        
        // 添加数据到表格
        for (Application application : applications) {
            Object[] rowData = {
                application.getId(),
                application.getPosition(),
                application.getCompanyName(),
                dateFormat.format(application.getApplyDate()),
                application.getStatus()
            };
            tableModel.addRow(rowData);
        }
    }
    
    private void cancelApplication(int applicationId) {
        // 确认取消
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "确定要取消该申请吗？",
            "确认取消",
            JOptionPane.YES_NO_OPTION
        );
        
        if (confirm == JOptionPane.YES_OPTION) {
            // 取消申请（设置状态为"已取消"）
            boolean success = InternshipManager.processApplication(applicationId, "已取消");
            
            if (success) {
                JOptionPane.showMessageDialog(this, "申请已取消！");
                loadApplications(); // 刷新列表
            } else {
                JOptionPane.showMessageDialog(this, "操作失败，请稍后重试！", "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    public static void main(String[] args) {
        // 测试用例
        SwingUtilities.invokeLater(() -> {
            StudentApplicationView view = new StudentApplicationView(1);
            view.setVisible(true);
        });
    }
} 