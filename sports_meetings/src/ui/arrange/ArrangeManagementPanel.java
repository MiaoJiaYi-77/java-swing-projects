package ui.arrange;

import entity.User;
import utils.DBUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Vector;

public class ArrangeManagementPanel extends JPanel {
    private JTabbedPane tabbedPane;
    private SchedulePanel schedulePanel;
    private GroupingPanel groupingPanel;
    private StartListPanel startListPanel;
    private final User currentUser;

    public ArrangeManagementPanel(User user) {
        this.currentUser = user;
        initComponents();
        setupLayout();
    }

    private void initComponents() {
        tabbedPane = new JTabbedPane();
        schedulePanel = new SchedulePanel(currentUser);
        groupingPanel = new GroupingPanel(currentUser);
        startListPanel = new StartListPanel(currentUser);
        
        tabbedPane.addTab("日程安排", schedulePanel);
        tabbedPane.addTab("分组分道", groupingPanel);
        tabbedPane.addTab("比赛名单", startListPanel);
    }

    private void setupLayout() {
        setLayout(new BorderLayout());
        add(tabbedPane, BorderLayout.CENTER);
    }
    
    // 日程安排面板
    class SchedulePanel extends JPanel {
        private JTable eventTable;
        private DefaultTableModel tableModel;
        private JButton saveButton;
        private JButton refreshButton;
        private final User currentUser;
        private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        
        public SchedulePanel(User user) {
            this.currentUser = user;
            initComponents();
            setupLayout();
            loadEventData();
        }
        
        private void initComponents() {
            // 初始化表格
            String[] columnNames = {"ID", "项目名称", "类型", "性别", "比赛日期", "地点", "已报名人数", "状态"};
            tableModel = new DefaultTableModel(columnNames, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return column == 4 || column == 5; // 只允许编辑日期和地点列
                }
                
                @Override
                public Class<?> getColumnClass(int columnIndex) {
                    return String.class;
                }
            };
            eventTable = new JTable(tableModel);
            
            // 初始化按钮
            saveButton = new JButton("保存日程");
            refreshButton = new JButton("刷新");
            
            // 添加按钮事件
            saveButton.addActionListener(e -> saveSchedule());
            refreshButton.addActionListener(e -> loadEventData());
        }
        
        private void setupLayout() {
            setLayout(new BorderLayout());
            
            // 创建按钮面板
            JPanel buttonPanel = new JPanel();
            buttonPanel.add(saveButton);
            buttonPanel.add(refreshButton);
            
            // 添加组件到面板
            add(new JScrollPane(eventTable), BorderLayout.CENTER);
            add(buttonPanel, BorderLayout.SOUTH);
        }
        
        private void loadEventData() {
            tableModel.setRowCount(0);
            
            try (Connection conn = DBUtil.getConnection()) {
                String sql = """
                    SELECT e.id, e.name, e.type, e.gender, e.event_date, e.location, 
                           e.status, COUNT(r.id) as registered_count
                    FROM events e
                    LEFT JOIN registrations r ON e.id = r.event_id AND r.status = '已通过'
                    WHERE e.status != '未开始'
                    GROUP BY e.id, e.name, e.type, e.gender, e.event_date, e.location, e.status
                    ORDER BY e.event_date
                """;
                
                PreparedStatement pstmt = conn.prepareStatement(sql);
                ResultSet rs = pstmt.executeQuery();
                
                while (rs.next()) {
                    Vector<Object> row = new Vector<>();
                    row.add(rs.getInt("id"));
                    row.add(rs.getString("name"));
                    row.add(rs.getString("type"));
                    row.add(rs.getString("gender"));
                    
                    Date eventDate = rs.getDate("event_date");
                    row.add(eventDate != null ? dateFormat.format(eventDate) : "");
                    
                    row.add(rs.getString("location"));
                    row.add(rs.getInt("registered_count"));
                    row.add(rs.getString("status"));
                    
                    tableModel.addRow(row);
                }
            } catch (SQLException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "加载项目数据失败：" + e.getMessage());
            }
        }
        
        private void saveSchedule() {
            try (Connection conn = DBUtil.getConnection()) {
                conn.setAutoCommit(false);
                
                String sql = "UPDATE events SET event_date = ?, location = ? WHERE id = ?";
                PreparedStatement pstmt = conn.prepareStatement(sql);
                
                int updatedCount = 0;
                
                for (int i = 0; i < tableModel.getRowCount(); i++) {
                    int id = (int) tableModel.getValueAt(i, 0);
                    String dateStr = (String) tableModel.getValueAt(i, 4);
                    String location = (String) tableModel.getValueAt(i, 5);
                    
                    if (dateStr != null && !dateStr.trim().isEmpty()) {
                        try {
                            java.sql.Date sqlDate = new java.sql.Date(dateFormat.parse(dateStr).getTime());
                            pstmt.setDate(1, sqlDate);
                        } catch (Exception e) {
                            JOptionPane.showMessageDialog(this, 
                                "日期格式错误，请使用yyyy-MM-dd格式。行：" + (i + 1), 
                                "错误", JOptionPane.ERROR_MESSAGE);
                            return;
                        }
                    } else {
                        pstmt.setNull(1, java.sql.Types.DATE);
                    }
                    
                    pstmt.setString(2, location);
                    pstmt.setInt(3, id);
                    
                    updatedCount += pstmt.executeUpdate();
                }
                
                conn.commit();
                JOptionPane.showMessageDialog(this, "成功更新 " + updatedCount + " 个项目的日程安排");
                loadEventData();
            } catch (SQLException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "保存日程安排失败：" + e.getMessage());
            }
        }
    }
    
    // 分组分道面板
    class GroupingPanel extends JPanel {
        private JComboBox<String> eventComboBox;
        private JTable participantTable;
        private DefaultTableModel tableModel;
        private JButton autoGroupButton;
        private JButton saveButton;
        private JButton refreshButton;
        private final User currentUser;
        
        public GroupingPanel(User user) {
            this.currentUser = user;
            initComponents();
            setupLayout();
            loadEvents();
        }
        
        private void initComponents() {
            // 初始化项目下拉框
            eventComboBox = new JComboBox<>();
            eventComboBox.addActionListener(e -> loadParticipants());
            
            // 初始化表格
            String[] columnNames = {"ID", "姓名", "学号", "院系", "分组", "赛道"};
            tableModel = new DefaultTableModel(columnNames, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return column == 4 || column == 5; // 只允许编辑分组和赛道列
                }
            };
            participantTable = new JTable(tableModel);
            
            // 初始化按钮
            autoGroupButton = new JButton("自动分组分道");
            saveButton = new JButton("保存");
            refreshButton = new JButton("刷新");
            
            // 添加按钮事件
            autoGroupButton.addActionListener(e -> autoGroup());
            saveButton.addActionListener(e -> saveGrouping());
            refreshButton.addActionListener(e -> loadParticipants());
        }
        
        private void setupLayout() {
            setLayout(new BorderLayout());
            
            // 创建顶部面板
            JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            topPanel.add(new JLabel("选择项目："));
            topPanel.add(eventComboBox);
            
            // 创建按钮面板
            JPanel buttonPanel = new JPanel();
            buttonPanel.add(autoGroupButton);
            buttonPanel.add(saveButton);
            buttonPanel.add(refreshButton);
            
            // 添加组件到面板
            add(topPanel, BorderLayout.NORTH);
            add(new JScrollPane(participantTable), BorderLayout.CENTER);
            add(buttonPanel, BorderLayout.SOUTH);
        }
        
        private void loadEvents() {
            eventComboBox.removeAllItems();
            
            try (Connection conn = DBUtil.getConnection()) {
                String sql = """
                    SELECT e.id, e.name, e.type, e.gender
                    FROM events e
                    WHERE e.status = '已结束' OR e.status = '报名中'
                    ORDER BY e.event_date
                """;
                
                PreparedStatement pstmt = conn.prepareStatement(sql);
                ResultSet rs = pstmt.executeQuery();
                
                while (rs.next()) {
                    String eventItem = rs.getInt("id") + " - " + 
                                      rs.getString("name") + " (" + 
                                      rs.getString("gender") + " " + 
                                      rs.getString("type") + ")";
                    eventComboBox.addItem(eventItem);
                }
            } catch (SQLException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "加载项目数据失败：" + e.getMessage());
            }
        }
        
        private void loadParticipants() {
            tableModel.setRowCount(0);
            
            if (eventComboBox.getSelectedItem() == null) {
                return;
            }
            
            try (Connection conn = DBUtil.getConnection()) {
                String eventId = ((String) eventComboBox.getSelectedItem()).split(" - ")[0];
                
                String sql = """
                    SELECT r.id, u.real_name, u.student_id, u.department, 
                           r.group_number, r.track_number
                    FROM registrations r
                    JOIN users u ON r.user_id = u.id
                    WHERE r.event_id = ? AND r.status = '已通过'
                    ORDER BY r.group_number, r.track_number
                """;
                
                PreparedStatement pstmt = conn.prepareStatement(sql);
                pstmt.setInt(1, Integer.parseInt(eventId));
                ResultSet rs = pstmt.executeQuery();
                
                while (rs.next()) {
                    Vector<Object> row = new Vector<>();
                    row.add(rs.getInt("id"));
                    row.add(rs.getString("real_name"));
                    row.add(rs.getString("student_id"));
                    row.add(rs.getString("department"));
                    row.add(rs.getString("group_number"));
                    row.add(rs.getString("track_number"));
                    
                    tableModel.addRow(row);
                }
            } catch (SQLException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "加载参赛者数据失败：" + e.getMessage());
            }
        }
        
        private void autoGroup() {
            if (eventComboBox.getSelectedItem() == null) {
                JOptionPane.showMessageDialog(this, "请先选择一个项目");
                return;
            }
            
            int rowCount = tableModel.getRowCount();
            if (rowCount == 0) {
                JOptionPane.showMessageDialog(this, "没有参赛者需要分组");
                return;
            }
            
            // 获取项目类型（田赛/径赛）
            String eventItem = (String) eventComboBox.getSelectedItem();
            String eventType = eventItem.contains("田赛") ? "田赛" : "径赛";
            
            // 根据项目类型决定分组方式
            if ("田赛".equals(eventType)) {
                // 田赛：一个组，按顺序分配序号
                for (int i = 0; i < rowCount; i++) {
                    tableModel.setValueAt("1", i, 4); // 组号
                    tableModel.setValueAt(String.valueOf(i + 1), i, 5); // 序号
                }
            } else {
                // 径赛：每组最多8人，按赛道分配
                int maxPerGroup = 8;
                int groupCount = (rowCount + maxPerGroup - 1) / maxPerGroup;
                
                for (int i = 0; i < rowCount; i++) {
                    int groupNumber = (i / maxPerGroup) + 1;
                    int trackNumber = (i % maxPerGroup) + 1;
                    
                    tableModel.setValueAt(String.valueOf(groupNumber), i, 4);
                    tableModel.setValueAt(String.valueOf(trackNumber), i, 5);
                }
            }
            
            JOptionPane.showMessageDialog(this, "自动分组分道完成");
        }
        
        private void saveGrouping() {
            if (eventComboBox.getSelectedItem() == null) {
                JOptionPane.showMessageDialog(this, "请先选择一个项目");
                return;
            }
            
            try (Connection conn = DBUtil.getConnection()) {
                conn.setAutoCommit(false);
                
                String sql = "UPDATE registrations SET group_number = ?, track_number = ? WHERE id = ?";
                PreparedStatement pstmt = conn.prepareStatement(sql);
                
                int updatedCount = 0;
                
                for (int i = 0; i < tableModel.getRowCount(); i++) {
                    int id = (int) tableModel.getValueAt(i, 0);
                    String groupNumber = (String) tableModel.getValueAt(i, 4);
                    String trackNumber = (String) tableModel.getValueAt(i, 5);
                    
                    pstmt.setString(1, groupNumber);
                    pstmt.setString(2, trackNumber);
                    pstmt.setInt(3, id);
                    
                    updatedCount += pstmt.executeUpdate();
                }
                
                conn.commit();
                JOptionPane.showMessageDialog(this, "成功更新 " + updatedCount + " 个参赛者的分组分道信息");
                loadParticipants();
            } catch (SQLException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "保存分组分道信息失败：" + e.getMessage());
            }
        }
    }
    
    // 比赛名单面板
    class StartListPanel extends JPanel {
        private JComboBox<String> eventComboBox;
        private JTextArea startListArea;
        private JButton generateButton;
        private JButton exportButton;
        private final User currentUser;
        
        public StartListPanel(User user) {
            this.currentUser = user;
            initComponents();
            setupLayout();
            loadEvents();
        }
        
        private void initComponents() {
            // 初始化项目下拉框
            eventComboBox = new JComboBox<>();
            eventComboBox.addActionListener(e -> generateStartList());
            
            // 初始化文本区域
            startListArea = new JTextArea(20, 50);
            startListArea.setEditable(false);
            startListArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
            
            // 初始化按钮
            generateButton = new JButton("生成名单");
            exportButton = new JButton("导出名单");
            
            // 添加按钮事件
            generateButton.addActionListener(e -> generateStartList());
            exportButton.addActionListener(e -> exportStartList());
        }
        
        private void setupLayout() {
            setLayout(new BorderLayout());
            
            // 创建顶部面板
            JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            topPanel.add(new JLabel("选择项目："));
            topPanel.add(eventComboBox);
            topPanel.add(generateButton);
            topPanel.add(exportButton);
            
            // 添加组件到面板
            add(topPanel, BorderLayout.NORTH);
            add(new JScrollPane(startListArea), BorderLayout.CENTER);
        }
        
        private void loadEvents() {
            eventComboBox.removeAllItems();
            
            try (Connection conn = DBUtil.getConnection()) {
                String sql = """
                    SELECT e.id, e.name, e.type, e.gender
                    FROM events e
                    WHERE e.status = '已结束' OR e.status = '报名中'
                    ORDER BY e.event_date
                """;
                
                PreparedStatement pstmt = conn.prepareStatement(sql);
                ResultSet rs = pstmt.executeQuery();
                
                while (rs.next()) {
                    String eventItem = rs.getInt("id") + " - " + 
                                      rs.getString("name") + " (" + 
                                      rs.getString("gender") + " " + 
                                      rs.getString("type") + ")";
                    eventComboBox.addItem(eventItem);
                }
            } catch (SQLException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "加载项目数据失败：" + e.getMessage());
            }
        }
        
        private void generateStartList() {
            if (eventComboBox.getSelectedItem() == null) {
                return;
            }
            
            try (Connection conn = DBUtil.getConnection()) {
                String eventId = ((String) eventComboBox.getSelectedItem()).split(" - ")[0];
                
                // 获取项目信息
                String eventSql = "SELECT name, type, gender, event_date, location FROM events WHERE id = ?";
                PreparedStatement eventStmt = conn.prepareStatement(eventSql);
                eventStmt.setInt(1, Integer.parseInt(eventId));
                ResultSet eventRs = eventStmt.executeQuery();
                
                StringBuilder sb = new StringBuilder();
                
                if (eventRs.next()) {
                    String eventName = eventRs.getString("name");
                    String eventType = eventRs.getString("type");
                    String gender = eventRs.getString("gender");
                    Date eventDate = eventRs.getDate("event_date");
                    String location = eventRs.getString("location");
                    
                    sb.append("郑州轻工业大学运动会比赛名单\n");
                    sb.append("================================\n\n");
                    sb.append("项目名称：").append(eventName).append(" (").append(gender).append(" ").append(eventType).append(")\n");
                    sb.append("比赛日期：").append(eventDate != null ? new SimpleDateFormat("yyyy-MM-dd").format(eventDate) : "未安排").append("\n");
                    sb.append("比赛地点：").append(location != null ? location : "未安排").append("\n\n");
                }
                
                // 获取参赛者信息
                String participantSql = """
                    SELECT r.group_number, r.track_number, u.real_name, u.student_id, u.department
                    FROM registrations r
                    JOIN users u ON r.user_id = u.id
                    WHERE r.event_id = ? AND r.status = '已通过'
                    ORDER BY r.group_number, r.track_number
                """;
                
                PreparedStatement participantStmt = conn.prepareStatement(participantSql);
                participantStmt.setInt(1, Integer.parseInt(eventId));
                ResultSet participantRs = participantStmt.executeQuery();
                
                String currentGroup = "";
                while (participantRs.next()) {
                    String groupNumber = participantRs.getString("group_number");
                    String trackNumber = participantRs.getString("track_number");
                    String realName = participantRs.getString("real_name");
                    String studentId = participantRs.getString("student_id");
                    String department = participantRs.getString("department");
                    
                    // 如果是新的组，添加组标题
                    if (groupNumber != null && !groupNumber.equals(currentGroup)) {
                        sb.append("\n第 ").append(groupNumber).append(" 组\n");
                        sb.append("--------------------------------\n");
                        sb.append(String.format("%-5s %-10s %-15s %-20s\n", "赛道", "姓名", "学号", "院系"));
                        currentGroup = groupNumber;
                    }
                    
                    // 添加参赛者信息
                    sb.append(String.format("%-5s %-10s %-15s %-20s\n", 
                        trackNumber != null ? trackNumber : "-", 
                        realName, 
                        studentId, 
                        department));
                }
                
                if (participantRs.getRow() == 0) {
                    sb.append("\n暂无参赛者信息或尚未进行分组分道");
                }
                
                startListArea.setText(sb.toString());
            } catch (SQLException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "生成比赛名单失败：" + e.getMessage());
            }
        }
        
        private void exportStartList() {
            if (startListArea.getText().isEmpty()) {
                JOptionPane.showMessageDialog(this, "请先生成比赛名单");
                return;
            }
            
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("保存比赛名单");
            
            int result = fileChooser.showSaveDialog(this);
            if (result == JFileChooser.APPROVE_OPTION) {
                try {
                    java.io.File file = fileChooser.getSelectedFile();
                    String filePath = file.getAbsolutePath();
                    if (!filePath.toLowerCase().endsWith(".txt")) {
                        filePath += ".txt";
                    }
                    
                    java.io.PrintWriter writer = new java.io.PrintWriter(filePath, "UTF-8");
                    writer.write(startListArea.getText());
                    writer.close();
                    
                    JOptionPane.showMessageDialog(this, "比赛名单已成功导出到：" + filePath);
                } catch (Exception e) {
                    e.printStackTrace();
                    JOptionPane.showMessageDialog(this, "导出比赛名单失败：" + e.getMessage());
                }
            }
        }
    }
} 