package ui.event;

import entity.Event;
import entity.User;
import utils.DBUtil;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.*;
import java.sql.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Vector;

public class EventManagementPanel extends JPanel {
    private JTable eventTable;
    private DefaultTableModel tableModel;
    private JButton addButton;
    private JButton editButton;
    private JButton deleteButton;
    private JButton importButton;
    private JButton exportButton;
    private JTextField searchField;
    private JButton searchButton;
    private final User currentUser;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
    
    public EventManagementPanel(User user) {
        this.currentUser = user;
        initComponents();
        setupLayout();
        loadEventData();
    }

    private void initComponents() {
        // 初始化表格
        String[] columnNames = {"ID", "项目名称", "类型", "性别", "日期", "地点", "人数上限", "状态"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // 不允许直接编辑表格
            }
        };
        eventTable = new JTable(tableModel);
        eventTable.getSelectionModel().setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // 双击表格行编辑项目
        eventTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    editEvent();
                }
            }
        });

        // 初始化按钮
        addButton = new JButton("添加项目");
        editButton = new JButton("编辑项目");
        deleteButton = new JButton("删除项目");
        importButton = new JButton("导入项目");
        exportButton = new JButton("导出项目");
        
        // 初始化搜索框
        searchField = new JTextField(20);
        searchButton = new JButton("搜索");

        // 添加按钮事件
        addButton.addActionListener(e -> addEvent());
        editButton.addActionListener(e -> editEvent());
        deleteButton.addActionListener(e -> deleteEvent());
        importButton.addActionListener(e -> importEvents());
        exportButton.addActionListener(e -> exportEvents());
        searchButton.addActionListener(e -> searchEvents());
    }

    private void setupLayout() {
        setLayout(new BorderLayout());

        // 创建搜索面板
        JPanel searchPanel = new JPanel();
        searchPanel.add(new JLabel("搜索："));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);

        // 创建按钮面板
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(importButton);
        buttonPanel.add(exportButton);

        // 创建顶部面板
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(searchPanel, BorderLayout.WEST);
        topPanel.add(buttonPanel, BorderLayout.EAST);

        // 添加组件到面板
        add(topPanel, BorderLayout.NORTH);
        add(new JScrollPane(eventTable), BorderLayout.CENTER);
    }

    private void loadEventData() {
        tableModel.setRowCount(0);
        
        try (Connection conn = DBUtil.getConnection()) {
            String sql = "SELECT * FROM events ORDER BY event_date";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            
            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getInt("id"));
                row.add(rs.getString("name"));
                row.add(rs.getString("type"));
                row.add(rs.getString("gender"));
                
                Date eventDate = rs.getDate("event_date");
                row.add(eventDate != null ? dateFormat.format(eventDate) : "");
                
                row.add(rs.getString("location"));
                row.add(rs.getInt("max_participants"));
                row.add(rs.getString("status"));
                
                tableModel.addRow(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载项目数据失败：" + e.getMessage());
        }
    }

    private void searchEvents() {
        String keyword = searchField.getText().trim();
        if (keyword.isEmpty()) {
            loadEventData();
            return;
        }
        
        tableModel.setRowCount(0);
        
        try (Connection conn = DBUtil.getConnection()) {
            String sql = "SELECT * FROM events WHERE name LIKE ? OR type LIKE ? OR gender LIKE ? OR location LIKE ? ORDER BY event_date";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            String searchPattern = "%" + keyword + "%";
            pstmt.setString(1, searchPattern);
            pstmt.setString(2, searchPattern);
            pstmt.setString(3, searchPattern);
            pstmt.setString(4, searchPattern);
            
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
                row.add(rs.getInt("max_participants"));
                row.add(rs.getString("status"));
                
                tableModel.addRow(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "搜索项目失败：" + e.getMessage());
        }
    }

    private void addEvent() {
        Event event = new Event();
        EventDialog dialog = new EventDialog(SwingUtilities.getWindowAncestor(this), event, true);
        dialog.setVisible(true);
        
        if (dialog.isConfirmed()) {
            try (Connection conn = DBUtil.getConnection()) {
                String sql = """
                    INSERT INTO events (name, type, gender, description, event_date, location, max_participants, status) 
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;
                
                PreparedStatement pstmt = conn.prepareStatement(sql);
                pstmt.setString(1, event.getName());
                pstmt.setString(2, event.getType());
                pstmt.setString(3, event.getGender());
                pstmt.setString(4, event.getDescription());
                
                if (event.getEventDate() != null) {
                    pstmt.setDate(5, new java.sql.Date(event.getEventDate().getTime()));
                } else {
                    pstmt.setNull(5, Types.DATE);
                }
                
                pstmt.setString(6, event.getLocation());
                pstmt.setInt(7, event.getMaxParticipants());
                pstmt.setString(8, event.getStatus());
                
                pstmt.executeUpdate();
                JOptionPane.showMessageDialog(this, "项目添加成功！");
                loadEventData();
            } catch (SQLException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "添加项目失败：" + e.getMessage());
            }
        }
    }

    private void editEvent() {
        int selectedRow = eventTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请选择要编辑的项目");
            return;
        }
        
        int eventId = (int) tableModel.getValueAt(selectedRow, 0);
        
        try (Connection conn = DBUtil.getConnection()) {
            String sql = "SELECT * FROM events WHERE id = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, eventId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                Event event = new Event();
                event.setId(rs.getInt("id"));
                event.setName(rs.getString("name"));
                event.setType(rs.getString("type"));
                event.setGender(rs.getString("gender"));
                event.setDescription(rs.getString("description"));
                
                Date eventDate = rs.getDate("event_date");
                if (eventDate != null) {
                    event.setEventDate(new Date(eventDate.getTime()));
                }
                
                event.setLocation(rs.getString("location"));
                event.setMaxParticipants(rs.getInt("max_participants"));
                event.setRecordHolder(rs.getString("record_holder"));
                event.setRecord(rs.getString("record"));
                event.setStatus(rs.getString("status"));
                
                EventDialog dialog = new EventDialog(SwingUtilities.getWindowAncestor(this), event, false);
                dialog.setVisible(true);
                
                if (dialog.isConfirmed()) {
                    String updateSql = """
                        UPDATE events 
                        SET name = ?, type = ?, gender = ?, description = ?, 
                            event_date = ?, location = ?, max_participants = ?, 
                            record_holder = ?, record = ?, status = ? 
                        WHERE id = ?
                    """;
                    
                    PreparedStatement updateStmt = conn.prepareStatement(updateSql);
                    updateStmt.setString(1, event.getName());
                    updateStmt.setString(2, event.getType());
                    updateStmt.setString(3, event.getGender());
                    updateStmt.setString(4, event.getDescription());
                    
                    if (event.getEventDate() != null) {
                        updateStmt.setDate(5, new java.sql.Date(event.getEventDate().getTime()));
                    } else {
                        updateStmt.setNull(5, Types.DATE);
                    }
                    
                    updateStmt.setString(6, event.getLocation());
                    updateStmt.setInt(7, event.getMaxParticipants());
                    updateStmt.setString(8, event.getRecordHolder());
                    updateStmt.setString(9, event.getRecord());
                    updateStmt.setString(10, event.getStatus());
                    updateStmt.setInt(11, event.getId());
                    
                    updateStmt.executeUpdate();
                    JOptionPane.showMessageDialog(this, "项目更新成功！");
                    loadEventData();
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "编辑项目失败：" + e.getMessage());
        }
    }

    private void deleteEvent() {
        int selectedRow = eventTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请选择要删除的项目");
            return;
        }
        
        int eventId = (int) tableModel.getValueAt(selectedRow, 0);
        String eventName = (String) tableModel.getValueAt(selectedRow, 1);
        
        int option = JOptionPane.showConfirmDialog(
            this,
            "确定要删除项目 \"" + eventName + "\" 吗？",
            "删除项目",
            JOptionPane.YES_NO_OPTION
        );
        
        if (option == JOptionPane.YES_OPTION) {
            try (Connection conn = DBUtil.getConnection()) {
                // 检查是否有关联的报名记录
                String checkSql = "SELECT COUNT(*) FROM registrations WHERE event_id = ?";
                PreparedStatement checkStmt = conn.prepareStatement(checkSql);
                checkStmt.setInt(1, eventId);
                ResultSet rs = checkStmt.executeQuery();
                rs.next();
                int count = rs.getInt(1);
                
                if (count > 0) {
                    int confirm = JOptionPane.showConfirmDialog(
                        this,
                        "该项目有 " + count + " 条报名记录，删除项目将同时删除所有报名记录。确定要继续吗？",
                        "确认删除",
                        JOptionPane.YES_NO_OPTION
                    );
                    
                    if (confirm != JOptionPane.YES_OPTION) {
                        return;
                    }
                    
                    // 删除关联的报名记录
                    String deleteRegSql = "DELETE FROM registrations WHERE event_id = ?";
                    PreparedStatement deleteRegStmt = conn.prepareStatement(deleteRegSql);
                    deleteRegStmt.setInt(1, eventId);
                    deleteRegStmt.executeUpdate();
                }
                
                // 删除关联的团体积分记录
                String deleteScoreSql = "DELETE FROM team_scores WHERE event_id = ?";
                PreparedStatement deleteScoreStmt = conn.prepareStatement(deleteScoreSql);
                deleteScoreStmt.setInt(1, eventId);
                deleteScoreStmt.executeUpdate();
                
                // 删除关联的破记录信息
                String deleteRecordSql = "DELETE FROM records WHERE event_id = ?";
                PreparedStatement deleteRecordStmt = conn.prepareStatement(deleteRecordSql);
                deleteRecordStmt.setInt(1, eventId);
                deleteRecordStmt.executeUpdate();
                
                // 删除项目
                String deleteEventSql = "DELETE FROM events WHERE id = ?";
                PreparedStatement deleteEventStmt = conn.prepareStatement(deleteEventSql);
                deleteEventStmt.setInt(1, eventId);
                deleteEventStmt.executeUpdate();
                
                JOptionPane.showMessageDialog(this, "项目删除成功！");
                loadEventData();
            } catch (SQLException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "删除项目失败：" + e.getMessage());
            }
        }
    }

    private void importEvents() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("选择CSV文件");
        fileChooser.setFileFilter(new FileNameExtensionFilter("CSV Files", "csv"));
        
        int result = fileChooser.showOpenDialog(this);
        if (result != JFileChooser.APPROVE_OPTION) {
            return;
        }
        
        File selectedFile = fileChooser.getSelectedFile();
        List<Event> events = new ArrayList<>();
        
        try (BufferedReader br = new BufferedReader(new FileReader(selectedFile))) {
            String line;
            // 跳过表头
            br.readLine();
            
            while ((line = br.readLine()) != null) {
                String[] data = line.split(",");
                if (data.length >= 7) {
                    Event event = new Event();
                    event.setName(data[0].trim());
                    event.setType(data[1].trim());
                    event.setGender(data[2].trim());
                    event.setDescription(data[3].trim());
                    
                    try {
                        event.setEventDate(dateFormat.parse(data[4].trim()));
                    } catch (ParseException e) {
                        // 如果日期格式不正确，设为null
                    }
                    
                    event.setLocation(data[5].trim());
                    event.setMaxParticipants(Integer.parseInt(data[6].trim()));
                    event.setStatus("未开始");
                    
                    events.add(event);
                }
            }
            
            // 批量导入数据库
            try (Connection conn = DBUtil.getConnection()) {
                conn.setAutoCommit(false);
                
                String sql = """
                    INSERT INTO events (name, type, gender, description, event_date, location, max_participants, status) 
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;
                
                PreparedStatement pstmt = conn.prepareStatement(sql);
                
                for (Event event : events) {
                    pstmt.setString(1, event.getName());
                    pstmt.setString(2, event.getType());
                    pstmt.setString(3, event.getGender());
                    pstmt.setString(4, event.getDescription());
                    
                    if (event.getEventDate() != null) {
                        pstmt.setDate(5, new java.sql.Date(event.getEventDate().getTime()));
                    } else {
                        pstmt.setNull(5, Types.DATE);
                    }
                    
                    pstmt.setString(6, event.getLocation());
                    pstmt.setInt(7, event.getMaxParticipants());
                    pstmt.setString(8, event.getStatus());
                    
                    pstmt.addBatch();
                }
                
                pstmt.executeBatch();
                conn.commit();
                
                JOptionPane.showMessageDialog(this, "成功导入 " + events.size() + " 个项目！");
                loadEventData();
            } catch (SQLException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "导入项目失败：" + e.getMessage());
            }
        } catch (IOException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "读取文件失败：" + e.getMessage());
        } catch (NumberFormatException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "CSV文件格式错误：" + e.getMessage());
        }
    }

    private void exportEvents() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("保存CSV文件");
        fileChooser.setFileFilter(new FileNameExtensionFilter("CSV Files", "csv"));
        
        int result = fileChooser.showSaveDialog(this);
        if (result != JFileChooser.APPROVE_OPTION) {
            return;
        }
        
        File selectedFile = fileChooser.getSelectedFile();
        String filePath = selectedFile.getAbsolutePath();
        if (!filePath.toLowerCase().endsWith(".csv")) {
            filePath += ".csv";
        }
        
        try (Connection conn = DBUtil.getConnection();
             PrintWriter writer = new PrintWriter(new FileWriter(filePath))) {
            
            // 写入CSV表头
            writer.println("项目名称,类型,性别,描述,日期,地点,人数上限,记录保持者,记录,状态");
            
            String sql = "SELECT * FROM events ORDER BY event_date";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            
            while (rs.next()) {
                StringBuilder sb = new StringBuilder();
                sb.append(rs.getString("name")).append(",");
                sb.append(rs.getString("type")).append(",");
                sb.append(rs.getString("gender")).append(",");
                
                // 处理描述中的逗号
                String description = rs.getString("description");
                if (description != null && description.contains(",")) {
                    sb.append("\"").append(description).append("\"");
                } else {
                    sb.append(description == null ? "" : description);
                }
                sb.append(",");
                
                Date eventDate = rs.getDate("event_date");
                sb.append(eventDate != null ? dateFormat.format(eventDate) : "").append(",");
                
                sb.append(rs.getString("location")).append(",");
                sb.append(rs.getInt("max_participants")).append(",");
                sb.append(rs.getString("record_holder") == null ? "" : rs.getString("record_holder")).append(",");
                sb.append(rs.getString("record") == null ? "" : rs.getString("record")).append(",");
                sb.append(rs.getString("status"));
                
                writer.println(sb.toString());
            }
            
            JOptionPane.showMessageDialog(this, "项目数据导出成功！");
        } catch (SQLException | IOException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "导出项目失败：" + e.getMessage());
        }
    }
} 