package view;

import entity.Log;
import utils.LogManager;
import utils.DBUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class TeacherLogView extends JFrame {
    private final int teacherId;
    private JTable logTable;
    private DefaultTableModel tableModel;
    private JButton refreshButton;
    private JTextField startDateField;
    private JTextField endDateField;
    private JButton searchButton;
    
    public TeacherLogView(int teacherId) {
        this.teacherId = teacherId;
        initComponents();
        loadLogs(null, null);
    }
    
    private void initComponents() {
        setTitle("学生实习日志查看");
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
        String[] columnNames = {"学生姓名", "日期", "内容", "创建时间"};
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
        refreshButton = new JButton("刷新列表");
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
        
        // 刷新列表按钮事件
        refreshButton.addActionListener(e -> loadLogs(null, null));
        
        // 表格双击事件
        logTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 2) {
                    int row = logTable.getSelectedRow();
                    if (row >= 0) {
                        showLogDetail(row);
                    }
                }
            }
        });
    }
    
    private void loadLogs(Date startDate, Date endDate) {
        // 清空表格
        tableModel.setRowCount(0);
        
        // 获取所有日志
        List<Log> allLogs;
        if (startDate != null && endDate != null) {
            allLogs = LogManager.getLogsByDateRange(startDate, endDate);
        } else {
            allLogs = LogManager.getAllLogs();
        }
        
        // 过滤出教师负责的学生的日志
        List<Log> teacherLogs = new ArrayList<>();
        for (Log log : allLogs) {
            // 检查该日志是否属于当前教师负责的学生
            if (isStudentOfTeacher(log.getStudentId(), teacherId)) {
                teacherLogs.add(log);
            }
        }
        
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        SimpleDateFormat timeFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        
        // 添加数据到表格
        for (Log log : teacherLogs) {
            Object[] rowData = {
                log.getStudentName(),
                dateFormat.format(log.getLogDate()),
                log.getContent(),
                timeFormat.format(log.getCreatedAt())
            };
            tableModel.addRow(rowData);
        }
    }
    
    private void showLogDetail(int row) {
        String studentName = (String) tableModel.getValueAt(row, 0);
        String date = (String) tableModel.getValueAt(row, 1);
        String content = (String) tableModel.getValueAt(row, 2);
        String time = (String) tableModel.getValueAt(row, 3);
        
        // 创建详情对话框
        JDialog dialog = new JDialog(this, "日志详情", true);
        dialog.setSize(400, 300);
        dialog.setLayout(new BorderLayout(10, 10));
        
        // 创建详情面板
        JPanel detailPanel = new JPanel(new GridLayout(0, 1, 5, 5));
        detailPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        detailPanel.add(new JLabel("学生：" + studentName));
        detailPanel.add(new JLabel("日期：" + date));
        detailPanel.add(new JLabel("创建时间：" + time));
        detailPanel.add(new JLabel("内容："));
        
        JTextArea contentArea = new JTextArea(content);
        contentArea.setEditable(false);
        contentArea.setLineWrap(true);
        contentArea.setWrapStyleWord(true);
        JScrollPane contentScrollPane = new JScrollPane(contentArea);
        
        // 按钮面板
        JPanel buttonPanel = new JPanel();
        JButton closeButton = new JButton("关闭");
        closeButton.addActionListener(e -> dialog.dispose());
        buttonPanel.add(closeButton);
        
        dialog.add(detailPanel, BorderLayout.NORTH);
        dialog.add(contentScrollPane, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        
        // 显示对话框
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }
    
    // 判断学生是否由当前教师负责
    private boolean isStudentOfTeacher(int studentId, int teacherId) {
        String sql = "SELECT * FROM students WHERE id = ? AND teacher = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, studentId);
            pstmt.setInt(2, teacherId);
            ResultSet rs = pstmt.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public static void main(String[] args) {
        // 测试用例
        SwingUtilities.invokeLater(() -> {
            TeacherLogView view = new TeacherLogView(1);
            view.setVisible(true);
        });
    }
} 