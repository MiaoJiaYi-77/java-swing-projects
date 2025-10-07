package ui.registration;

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

public class EventRegistrationPanel extends JPanel {
    private JTable eventTable;
    private DefaultTableModel tableModel;
    private JButton registerButton;
    private JButton refreshButton;
    private JComboBox<String> typeFilterComboBox;
    private JComboBox<String> genderFilterComboBox;
    private JTextField searchField;
    private JButton searchButton;
    private final User currentUser;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");

    public EventRegistrationPanel(User user) {
        this.currentUser = user;
        initComponents();
        setupLayout();
        loadEventData();
    }

    private void initComponents() {
        // 初始化表格
        String[] columnNames = {"ID", "项目名称", "类型", "性别", "日期", "地点", "已报名/人数上限", "状态"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // 不允许直接编辑表格
            }
        };
        eventTable = new JTable(tableModel);
        eventTable.getSelectionModel().setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // 初始化按钮
        registerButton = new JButton("报名");
        refreshButton = new JButton("刷新");
        
        // 初始化筛选控件
        String[] types = {"全部", "田赛", "径赛"};
        typeFilterComboBox = new JComboBox<>(types);
        
        String[] genders = {"全部", "男子", "女子"};
        genderFilterComboBox = new JComboBox<>(genders);
        
        searchField = new JTextField(15);
        searchButton = new JButton("搜索");

        // 添加按钮事件
        registerButton.addActionListener(e -> registerEvent());
        refreshButton.addActionListener(e -> loadEventData());
        searchButton.addActionListener(e -> loadEventData());
        typeFilterComboBox.addActionListener(e -> loadEventData());
        genderFilterComboBox.addActionListener(e -> loadEventData());
    }

    private void setupLayout() {
        setLayout(new BorderLayout());

        // 创建顶部筛选面板
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filterPanel.add(new JLabel("项目类型:"));
        filterPanel.add(typeFilterComboBox);
        filterPanel.add(Box.createHorizontalStrut(10));
        filterPanel.add(new JLabel("性别:"));
        filterPanel.add(genderFilterComboBox);
        filterPanel.add(Box.createHorizontalStrut(10));
        filterPanel.add(new JLabel("搜索:"));
        filterPanel.add(searchField);
        filterPanel.add(searchButton);
        filterPanel.add(Box.createHorizontalStrut(20));
        filterPanel.add(refreshButton);

        // 创建按钮面板
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(registerButton);

        // 添加组件到面板
        add(filterPanel, BorderLayout.NORTH);
        add(new JScrollPane(eventTable), BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void loadEventData() {
        tableModel.setRowCount(0);
        
        try (Connection conn = DBUtil.getConnection()) {
            StringBuilder sqlBuilder = new StringBuilder();
            sqlBuilder.append("""
                SELECT e.id, e.name, e.type, e.gender, e.event_date, e.location, 
                       e.max_participants, e.status, COUNT(r.id) as registered_count
                FROM events e
                LEFT JOIN registrations r ON e.id = r.event_id AND r.status != '已拒绝'
                WHERE e.status = '报名中'
            """);
            
            // 添加筛选条件
            boolean hasCondition = true;
            
            String selectedType = (String) typeFilterComboBox.getSelectedItem();
            if (!"全部".equals(selectedType)) {
                sqlBuilder.append(" AND e.type = ?");
            }
            
            String selectedGender = (String) genderFilterComboBox.getSelectedItem();
            if (!"全部".equals(selectedGender)) {
                sqlBuilder.append(" AND e.gender = ?");
            }
            
            String searchKeyword = searchField.getText().trim();
            if (!searchKeyword.isEmpty()) {
                sqlBuilder.append(" AND (e.name LIKE ? OR e.location LIKE ?)");
            }
            
            sqlBuilder.append(" GROUP BY e.id, e.name, e.type, e.gender, e.event_date, e.location, e.max_participants, e.status");
            sqlBuilder.append(" ORDER BY e.event_date");
            
            PreparedStatement pstmt = conn.prepareStatement(sqlBuilder.toString());
            
            // 设置参数
            int paramIndex = 1;
            
            if (!"全部".equals(selectedType)) {
                pstmt.setString(paramIndex++, selectedType);
            }
            
            if (!"全部".equals(selectedGender)) {
                pstmt.setString(paramIndex++, selectedGender);
            }
            
            if (!searchKeyword.isEmpty()) {
                String likePattern = "%" + searchKeyword + "%";
                pstmt.setString(paramIndex++, likePattern);
                pstmt.setString(paramIndex++, likePattern);
            }
            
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
                
                int registeredCount = rs.getInt("registered_count");
                int maxParticipants = rs.getInt("max_participants");
                row.add(registeredCount + "/" + maxParticipants);
                
                row.add(rs.getString("status"));
                
                tableModel.addRow(row);
            }
            
            // 检查用户已报名的项目
            checkUserRegistrations();
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载项目数据失败：" + e.getMessage());
        }
    }
    
    private void checkUserRegistrations() {
        try (Connection conn = DBUtil.getConnection()) {
            String sql = "SELECT event_id FROM registrations WHERE user_id = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, currentUser.getId());
            ResultSet rs = pstmt.executeQuery();
            
            // 存储用户已报名的项目ID
            while (rs.next()) {
                int eventId = rs.getInt("event_id");
                
                // 在表格中标记已报名的项目
                for (int i = 0; i < tableModel.getRowCount(); i++) {
                    if ((int) tableModel.getValueAt(i, 0) == eventId) {
                        // 将状态列改为"已报名"
                        tableModel.setValueAt("已报名", i, 7);
                        break;
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void registerEvent() {
        int selectedRow = eventTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请选择要报名的项目");
            return;
        }
        
        // 检查是否已报名
        String status = (String) tableModel.getValueAt(selectedRow, 7);
        if ("已报名".equals(status)) {
            JOptionPane.showMessageDialog(this, "您已经报名了该项目");
            return;
        }
        
        // 检查人数是否已满
        String capacityStr = (String) tableModel.getValueAt(selectedRow, 6);
        String[] parts = capacityStr.split("/");
        int current = Integer.parseInt(parts[0]);
        int max = Integer.parseInt(parts[1]);
        if (current >= max) {
            JOptionPane.showMessageDialog(this, "该项目报名人数已满");
            return;
        }
        
        int eventId = (int) tableModel.getValueAt(selectedRow, 0);
        String eventName = (String) tableModel.getValueAt(selectedRow, 1);
        
        // 确认报名
        int option = JOptionPane.showConfirmDialog(
            this,
            "确定要报名项目 \"" + eventName + "\" 吗？",
            "确认报名",
            JOptionPane.YES_NO_OPTION
        );
        
        if (option == JOptionPane.YES_OPTION) {
            try (Connection conn = DBUtil.getConnection()) {
                // 检查是否已经报名
                String checkSql = "SELECT COUNT(*) FROM registrations WHERE user_id = ? AND event_id = ?";
                PreparedStatement checkStmt = conn.prepareStatement(checkSql);
                checkStmt.setInt(1, currentUser.getId());
                checkStmt.setInt(2, eventId);
                ResultSet rs = checkStmt.executeQuery();
                rs.next();
                int count = rs.getInt(1);
                
                if (count > 0) {
                    JOptionPane.showMessageDialog(this, "您已经报名了该项目");
                    return;
                }
                
                // 插入报名记录
                String insertSql = "INSERT INTO registrations (user_id, event_id, status) VALUES (?, ?, '待审核')";
                PreparedStatement insertStmt = conn.prepareStatement(insertSql);
                insertStmt.setInt(1, currentUser.getId());
                insertStmt.setInt(2, eventId);
                insertStmt.executeUpdate();
                
                JOptionPane.showMessageDialog(this, "报名成功，请等待管理员审核");
                loadEventData();
            } catch (SQLException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "报名失败：" + e.getMessage());
            }
        }
    }
} 