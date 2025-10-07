package view;

import entity.Log;
import utils.LogManager;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class LogManagementPanel extends JPanel {
    private JTable logTable;
    private DefaultTableModel tableModel;
    private JButton refreshButton;
    private JButton deleteButton;
    private JTextField searchField;
    private JButton searchButton;
    private JTextField startDateField;
    private JTextField endDateField;
    private JButton filterButton;
    
    public LogManagementPanel() {
        initComponents();
        loadLogs();
    }
    
    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        
        // 创建工具栏
        JPanel toolBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        refreshButton = new JButton("刷新");
        deleteButton = new JButton("删除");
        searchField = new JTextField(15);
        searchButton = new JButton("搜索");
        startDateField = new JTextField(10);
        endDateField = new JTextField(10);
        filterButton = new JButton("按日期筛选");
        
        toolBar.add(refreshButton);
        toolBar.add(deleteButton);
        toolBar.add(new JLabel("搜索:"));
        toolBar.add(searchField);
        toolBar.add(searchButton);
        toolBar.add(new JLabel("起始日期:"));
        toolBar.add(startDateField);
        toolBar.add(new JLabel("结束日期:"));
        toolBar.add(endDateField);
        toolBar.add(filterButton);
        
        // 创建表格
        String[] columnNames = {"ID", "学生", "日期", "内容"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        logTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(logTable);
        
        add(toolBar, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        
        // 添加事件监听
        setupListeners();
    }
    
    private void setupListeners() {
        // 刷新按钮
        refreshButton.addActionListener(e -> loadLogs());
        
        // 删除按钮
        deleteButton.addActionListener(e -> {
            int row = logTable.getSelectedRow();
            if (row >= 0) {
                int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "确定要删除该日志吗？",
                    "确认删除",
                    JOptionPane.YES_NO_OPTION
                );
                
                if (confirm == JOptionPane.YES_OPTION) {
                    int logId = (int) logTable.getValueAt(row, 0);
                    if (LogManager.deleteLog(logId)) {
                        JOptionPane.showMessageDialog(this, "删除成功！");
                        loadLogs();
                    } else {
                        JOptionPane.showMessageDialog(this, "删除失败！", "错误", JOptionPane.ERROR_MESSAGE);
                    }
                }
            } else {
                JOptionPane.showMessageDialog(this, "请先选择一个日志！");
            }
        });
        
        // 搜索按钮
        searchButton.addActionListener(e -> {
            String keyword = searchField.getText().trim();
            if (!keyword.isEmpty()) {
                List<Log> logs = LogManager.searchLogs(keyword);
                updateTable(logs);
            } else {
                loadLogs();
            }
        });
        
        // 日期筛选按钮
        filterButton.addActionListener(e -> {
            try {
                SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
                String startDateStr = startDateField.getText().trim();
                String endDateStr = endDateField.getText().trim();
                
                Date startDate = null;
                Date endDate = null;
                
                if (!startDateStr.isEmpty()) {
                    startDate = dateFormat.parse(startDateStr);
                }
                if (!endDateStr.isEmpty()) {
                    endDate = dateFormat.parse(endDateStr);
                }
                
                if (startDate != null && endDate != null) {
                    List<Log> logs = LogManager.getLogsByDateRange(startDate, endDate);
                    updateTable(logs);
                } else {
                    JOptionPane.showMessageDialog(this, "请输入完整的日期范围！", "错误", JOptionPane.ERROR_MESSAGE);
                }
                
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "请输入正确的日期格式（yyyy-MM-dd）！", "错误", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        // 表格双击事件
        logTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 2) {
                    int row = logTable.getSelectedRow();
                    if (row >= 0) {
                        int logId = (int) logTable.getValueAt(row, 0);
                        Log log = LogManager.getLogById(logId);
                        if (log != null) {
                            showLogDetailDialog(log);
                        }
                    }
                }
            }
        });
    }
    
    private void loadLogs() {
        List<Log> logs = LogManager.getAllLogs();
        updateTable(logs);
    }
    
    private void updateTable(List<Log> logs) {
        tableModel.setRowCount(0);
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        
        for (Log log : logs) {
            Object[] rowData = {
                log.getId(),
                log.getStudentName(),
                dateFormat.format(log.getLogDate()),
                log.getContent()
            };
            tableModel.addRow(rowData);
        }
    }
    
    private void showLogDetailDialog(Log log) {
        // 创建对话框
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
                                   "日志详情",
                                   true);
        dialog.setSize(500, 400);
        dialog.setLayout(new BorderLayout(10, 10));
        
        // 创建信息面板
        JPanel infoPanel = new JPanel(new GridLayout(0, 2, 5, 5));
        infoPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        
        infoPanel.add(new JLabel("学生:"));
        infoPanel.add(new JLabel(log.getStudentName()));
        infoPanel.add(new JLabel("日期:"));
        infoPanel.add(new JLabel(dateFormat.format(log.getLogDate())));
        
        // 创建内容面板
        JTextArea contentArea = new JTextArea(log.getContent());
        contentArea.setEditable(false);
        contentArea.setLineWrap(true);
        contentArea.setWrapStyleWord(true);
        JScrollPane scrollPane = new JScrollPane(contentArea);
        
        // 按钮面板
        JPanel buttonPanel = new JPanel();
        JButton closeButton = new JButton("关闭");
        buttonPanel.add(closeButton);
        
        // 添加到对话框
        dialog.add(infoPanel, BorderLayout.NORTH);
        dialog.add(scrollPane, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        
        // 关闭按钮事件
        closeButton.addActionListener(e -> dialog.dispose());
        
        // 显示对话框
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }
} 