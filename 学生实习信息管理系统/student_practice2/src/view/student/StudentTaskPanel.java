package view.student;

import dao.TaskDao;
import dao.impl.TaskDaoImpl;
import entity.Student;
import entity.Task;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

/**
 * 学生任务管理面板
 */
public class StudentTaskPanel extends JPanel {
    private Student student;
    private TaskDao taskDao = new TaskDaoImpl();
    private JTable taskTable;
    private DefaultTableModel tableModel;
    private JButton completeButton;
    private JButton refreshButton;
    
    public StudentTaskPanel(Student student) {
        this.student = student;
        setLayout(new BorderLayout());
        
        // 创建标题面板
        JPanel titlePanel = new JPanel();
        JLabel titleLabel = new JLabel("任务管理");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 24));
        titlePanel.add(titleLabel);
        add(titlePanel, BorderLayout.NORTH);
        
        // 创建表格面板
        String[] columnNames = {"ID", "任务名称", "任务描述", "分配者", "创建时间", "截止时间", "状态"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        taskTable = new JTable(tableModel);
        taskTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // 设置表格列宽
        taskTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        taskTable.getColumnModel().getColumn(1).setPreferredWidth(150);
        taskTable.getColumnModel().getColumn(2).setPreferredWidth(300);
        taskTable.getColumnModel().getColumn(3).setPreferredWidth(100);
        taskTable.getColumnModel().getColumn(4).setPreferredWidth(150);
        taskTable.getColumnModel().getColumn(5).setPreferredWidth(150);
        taskTable.getColumnModel().getColumn(6).setPreferredWidth(80);
        
        // 添加表格滚动面板
        JScrollPane scrollPane = new JScrollPane(taskTable);
        add(scrollPane, BorderLayout.CENTER);
        
        // 创建按钮面板
        JPanel buttonPanel = new JPanel();
        
        // 完成按钮
        completeButton = new JButton("完成任务");
        completeButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                completeTask();
            }
        });
        buttonPanel.add(completeButton);
        
        // 刷新按钮
        refreshButton = new JButton("刷新");
        refreshButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                refreshTaskList();
            }
        });
        buttonPanel.add(refreshButton);
        
        add(buttonPanel, BorderLayout.SOUTH);
        
        // 加载任务列表
        refreshTaskList();
    }
    
    /**
     * 刷新任务列表
     */
    private void refreshTaskList() {
        // 清空表格
        tableModel.setRowCount(0);
        
        // 获取学生的所有任务
        List<Task> tasks = taskDao.findByStudentId(student.getId());
        for (Task task : tasks) {
            Object[] rowData = {
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getAssignerName(),
                task.getCreateTime(),
                task.getDeadline(),
                task.getStatus() == 0 ? "未完成" : "已完成"
            };
            tableModel.addRow(rowData);
        }
    }
    
    /**
     * 完成任务
     */
    private void completeTask() {
        int selectedRow = taskTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请选择要完成的任务", "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        // 获取选中的任务ID
        int taskId = (int) tableModel.getValueAt(selectedRow, 0);
        String status = (String) tableModel.getValueAt(selectedRow, 6);
        
        if ("已完成".equals(status)) {
            JOptionPane.showMessageDialog(this, "该任务已完成", "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        // 更新任务状态
        Task task = taskDao.findById(taskId);
        if (task != null) {
            task.setStatus(1); // 已完成
            int result = taskDao.update(task);
            if (result > 0) {
                JOptionPane.showMessageDialog(this, "任务已完成", "提示", JOptionPane.INFORMATION_MESSAGE);
                refreshTaskList();
            } else {
                JOptionPane.showMessageDialog(this, "操作失败", "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
} 