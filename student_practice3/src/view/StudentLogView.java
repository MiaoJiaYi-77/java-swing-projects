package view;

import entity.Log;
import utils.LogManager;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class StudentLogView extends JFrame {
    private final int studentId;
    private JTable logTable;
    private DefaultTableModel tableModel;
    private JButton addButton;
    private JButton editButton;
    private JButton deleteButton;
    private JButton refreshButton;
    private JTextField startDateField;
    private JTextField endDateField;
    private JButton searchButton;
    
    public StudentLogView(int studentId) {
        this.studentId = studentId;
        initComponents();
        loadLogs(null, null);
    }
    
    private void initComponents() {
        setTitle("实习日志管理");
        setSize(800, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        
        // 创建顶部搜索面板
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.add(new JLabel("开始日期 (yyyy-MM-dd):"));
        startDateField = new JTextField(10);
        searchPanel.add(startDateField);
        
        searchPanel.add(new JLabel("结束日期 (yyyy-MM-dd):"));
        endDateField = new JTextField(10);
        searchPanel.add(endDateField);
        
        searchButton = new JButton("搜索");
        searchPanel.add(searchButton);
        
        // 创建表格模型
        String[] columnNames = {"日期", "内容", "创建时间"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        // 创建表格
        logTable = new JTable(tableModel);
        logTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(logTable);
        
        // 按钮面板
        JPanel buttonPanel = new JPanel();
        addButton = new JButton("添加日志");
        editButton = new JButton("修改日志");
        deleteButton = new JButton("删除日志");
        refreshButton = new JButton("刷新列表");
        
        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(refreshButton);
        
        add(searchPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
        
        // 添加事件监听
        setupListeners();
    }
    
    private void setupListeners() {
        // 搜索按钮事件
        searchButton.addActionListener(e -> {
            try {
                SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
                Date startDate = null;
                Date endDate = null;
                
                String startDateStr = startDateField.getText().trim();
                String endDateStr = endDateField.getText().trim();
                
                if (!startDateStr.isEmpty()) {
                    startDate = dateFormat.parse(startDateStr);
                }
                if (!endDateStr.isEmpty()) {
                    endDate = dateFormat.parse(endDateStr);
                }
                
                loadLogs(startDate, endDate);
            } catch (ParseException ex) {
                JOptionPane.showMessageDialog(this, "日期格式错误，请使用 yyyy-MM-dd 格式！", "错误", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        // 添加日志按钮事件
        addButton.addActionListener(e -> showLogDialog(null));
        
        // 修改日志按钮事件
        editButton.addActionListener(e -> {
            int selectedRow = logTable.getSelectedRow();
            if (selectedRow >= 0) {
                int logId = (int) logTable.getValueAt(selectedRow, 3); // 隐藏的ID列
                Log log = LogManager.getLogById(logId);
                if (log != null) {
                    showLogDialog(log);
                }
            } else {
                JOptionPane.showMessageDialog(this, "请先选择一个日志！", "提示", JOptionPane.INFORMATION_MESSAGE);
            }
        });
        
        // 删除日志按钮事件
        deleteButton.addActionListener(e -> {
            int selectedRow = logTable.getSelectedRow();
            if (selectedRow >= 0) {
                int logId = (int) logTable.getValueAt(selectedRow, 3); // 隐藏的ID列
                deleteLog(logId);
            } else {
                JOptionPane.showMessageDialog(this, "请先选择一个日志！", "提示", JOptionPane.INFORMATION_MESSAGE);
            }
        });
        
        // 刷新列表按钮事件
        refreshButton.addActionListener(e -> loadLogs(null, null));
    }
    
    private void loadLogs(Date startDate, Date endDate) {
        // 清空表格
        tableModel.setRowCount(0);
        
        // 获取学生的日志
        List<Log> logs;
        if (startDate != null && endDate != null) {
            // 如果有日期范围，使用日期范围查询
            logs = LogManager.getLogsByDateRange(startDate, endDate);
            // 过滤出当前学生的日志
            logs.removeIf(log -> log.getStudentId() != studentId);
        } else {
            // 否则获取所有该学生的日志
            logs = LogManager.getStudentLogs(studentId);
        }
        
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        SimpleDateFormat timeFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        
        // 添加数据到表格
        for (Log log : logs) {
            Object[] rowData = {
                dateFormat.format(log.getLogDate()),
                log.getContent(),
                timeFormat.format(log.getCreatedAt()),
                log.getId() // 隐藏的ID列
            };
            tableModel.addRow(rowData);
        }
        
        // 隐藏ID列
        logTable.getColumnModel().getColumn(3).setMinWidth(0);
        logTable.getColumnModel().getColumn(3).setMaxWidth(0);
        logTable.getColumnModel().getColumn(3).setWidth(0);
    }
    
    private void showLogDialog(Log log) {
        // 创建对话框
        JDialog dialog = new JDialog(this, log == null ? "添加日志" : "修改日志", true);
        dialog.setSize(400, 300);
        dialog.setLayout(new BorderLayout(10, 10));
        
        // 创建表单面板
        JPanel formPanel = new JPanel(new GridLayout(0, 2, 5, 5));
        
        formPanel.add(new JLabel("日期 (yyyy-MM-dd):"));
        JTextField dateField = new JTextField(10);
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        if (log != null) {
            dateField.setText(dateFormat.format(log.getLogDate()));
        } else {
            dateField.setText(dateFormat.format(new Date()));
        }
        formPanel.add(dateField);
        
        formPanel.add(new JLabel("内容:"));
        JTextArea contentArea = new JTextArea(5, 20);
        contentArea.setLineWrap(true);
        if (log != null) {
            contentArea.setText(log.getContent());
        }
        JScrollPane contentScrollPane = new JScrollPane(contentArea);
        formPanel.add(contentScrollPane);
        
        // 按钮面板
        JPanel buttonPanel = new JPanel();
        JButton submitButton = new JButton("提交");
        JButton cancelButton = new JButton("取消");
        buttonPanel.add(submitButton);
        buttonPanel.add(cancelButton);
        
        // 添加到对话框
        dialog.add(formPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        
        // 提交按钮事件
        submitButton.addActionListener(e -> {
            try {
                // 验证日期
                String dateStr = dateField.getText().trim();
                Date logDate = dateFormat.parse(dateStr);
                
                // 验证内容
                String content = contentArea.getText().trim();
                if (content.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "请输入日志内容！", "错误", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                if (log == null) {
                    // 添加日志
                    Log newLog = new Log(studentId, content, logDate);
                    if (LogManager.addLog(newLog)) {
                        JOptionPane.showMessageDialog(dialog, "日志添加成功！");
                        dialog.dispose();
                        loadLogs(null, null);
                    } else {
                        JOptionPane.showMessageDialog(dialog, "日志添加失败！", "错误", JOptionPane.ERROR_MESSAGE);
                    }
                } else {
                    // 修改日志
                    log.setLogDate(logDate);
                    log.setContent(content);
                    if (LogManager.updateLog(log)) {
                        JOptionPane.showMessageDialog(dialog, "日志修改成功！");
                        dialog.dispose();
                        loadLogs(null, null);
                    } else {
                        JOptionPane.showMessageDialog(dialog, "日志修改失败！", "错误", JOptionPane.ERROR_MESSAGE);
                    }
                }
            } catch (ParseException ex) {
                JOptionPane.showMessageDialog(dialog, "日期格式错误，请使用 yyyy-MM-dd 格式！", "错误", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        // 取消按钮事件
        cancelButton.addActionListener(e -> dialog.dispose());
        
        // 显示对话框
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }
    
    private void deleteLog(int logId) {
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "确定要删除该日志吗？",
            "确认删除",
            JOptionPane.YES_NO_OPTION
        );
        
        if (confirm == JOptionPane.YES_OPTION) {
            if (LogManager.deleteLog(logId)) {
                JOptionPane.showMessageDialog(this, "日志删除成功！");
                loadLogs(null, null);
            } else {
                JOptionPane.showMessageDialog(this, "日志删除失败！", "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    public static void main(String[] args) {
        // 测试用例
        SwingUtilities.invokeLater(() -> {
            StudentLogView view = new StudentLogView(1);
            view.setVisible(true);
        });
    }
} 