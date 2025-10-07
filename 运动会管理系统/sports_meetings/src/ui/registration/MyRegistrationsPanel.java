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

public class MyRegistrationsPanel extends JPanel {
    private JTable registrationTable;
    private DefaultTableModel tableModel;
    private JButton cancelButton;
    private JButton refreshButton;
    private JComboBox<String> statusFilterComboBox;
    private final User currentUser;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    public MyRegistrationsPanel(User user) {
        this.currentUser = user;
        initComponents();
        setupLayout();
        loadMyRegistrations();
    }

    private void initComponents() {
        // 初始化表格
        String[] columnNames = {"ID", "项目名称", "类型", "性别", "比赛日期", "地点", "报名时间", "状态"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // 不允许直接编辑表格
            }
        };
        registrationTable = new JTable(tableModel);
        registrationTable.getSelectionModel().setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // 初始化按钮
        cancelButton = new JButton("取消报名");
        refreshButton = new JButton("刷新");
        
        // 初始化状态筛选下拉框
        String[] statuses = {"全部", "待审核", "已通过", "已拒绝"};
        statusFilterComboBox = new JComboBox<>(statuses);

        // 添加按钮事件
        cancelButton.addActionListener(e -> cancelRegistration());
        refreshButton.addActionListener(e -> loadMyRegistrations());
        statusFilterComboBox.addActionListener(e -> loadMyRegistrations());
    }

    private void setupLayout() {
        setLayout(new BorderLayout());

        // 创建顶部面板
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(new JLabel("状态筛选:"));
        topPanel.add(statusFilterComboBox);
        topPanel.add(Box.createHorizontalStrut(20));
        topPanel.add(refreshButton);

        // 创建按钮面板
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(cancelButton);

        // 添加组件到面板
        add(topPanel, BorderLayout.NORTH);
        add(new JScrollPane(registrationTable), BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void loadMyRegistrations() {
        tableModel.setRowCount(0);
        
        try (Connection conn = DBUtil.getConnection()) {
            StringBuilder sqlBuilder = new StringBuilder();
            sqlBuilder.append("""
                SELECT r.id, e.name, e.type, e.gender, e.event_date, e.location, 
                       r.registration_date, r.status
                FROM registrations r
                JOIN events e ON r.event_id = e.id
                WHERE r.user_id = ?
            """);
            
            // 根据筛选条件添加WHERE子句
            String selectedStatus = (String) statusFilterComboBox.getSelectedItem();
            if (!"全部".equals(selectedStatus)) {
                sqlBuilder.append(" AND r.status = ?");
            }
            
            sqlBuilder.append(" ORDER BY r.registration_date DESC");
            
            PreparedStatement pstmt = conn.prepareStatement(sqlBuilder.toString());
            
            // 设置参数
            pstmt.setInt(1, currentUser.getId());
            
            if (!"全部".equals(selectedStatus)) {
                pstmt.setString(2, selectedStatus);
            }
            
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getInt("id"));
                row.add(rs.getString("name"));
                row.add(rs.getString("type"));
                row.add(rs.getString("gender"));
                
                Date eventDate = rs.getDate("event_date");
                row.add(eventDate != null ? new SimpleDateFormat("yyyy-MM-dd").format(eventDate) : "");
                
                row.add(rs.getString("location"));
                
                Date registrationDate = rs.getTimestamp("registration_date");
                row.add(registrationDate != null ? dateFormat.format(registrationDate) : "");
                
                row.add(rs.getString("status"));
                
                tableModel.addRow(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载报名记录失败：" + e.getMessage());
        }
    }

    private void cancelRegistration() {
        int selectedRow = registrationTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请选择要取消的报名记录");
            return;
        }
        
        // 检查报名状态，只允许取消"待审核"的报名
        String status = (String) tableModel.getValueAt(selectedRow, 7);
        if (!"待审核".equals(status)) {
            JOptionPane.showMessageDialog(this, "只能取消待审核的报名记录");
            return;
        }
        
        int registrationId = (int) tableModel.getValueAt(selectedRow, 0);
        String eventName = (String) tableModel.getValueAt(selectedRow, 1);
        
        // 确认取消
        int option = JOptionPane.showConfirmDialog(
            this,
            "确定要取消项目 \"" + eventName + "\" 的报名吗？",
            "确认取消",
            JOptionPane.YES_NO_OPTION
        );
        
        if (option == JOptionPane.YES_OPTION) {
            try (Connection conn = DBUtil.getConnection()) {
                String sql = "DELETE FROM registrations WHERE id = ? AND user_id = ?";
                PreparedStatement pstmt = conn.prepareStatement(sql);
                pstmt.setInt(1, registrationId);
                pstmt.setInt(2, currentUser.getId());
                
                int result = pstmt.executeUpdate();
                if (result > 0) {
                    JOptionPane.showMessageDialog(this, "报名取消成功");
                    loadMyRegistrations();
                } else {
                    JOptionPane.showMessageDialog(this, "报名取消失败");
                }
            } catch (SQLException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "取消报名失败：" + e.getMessage());
            }
        }
    }
} 