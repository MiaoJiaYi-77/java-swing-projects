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

public class RegistrationManagementPanel extends JPanel {
    private JTable registrationTable;
    private DefaultTableModel tableModel;
    private JButton approveButton;
    private JButton rejectButton;
    private JButton refreshButton;
    private JComboBox<String> statusFilterComboBox;
    private final User currentUser;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    public RegistrationManagementPanel(User user) {
        this.currentUser = user;
        initComponents();
        setupLayout();
        loadRegistrationData();
    }

    private void initComponents() {
        // 初始化表格
        String[] columnNames = {"ID", "学生姓名", "学号", "院系", "项目名称", "项目类型", "性别", "报名时间", "状态"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // 不允许直接编辑表格
            }
        };
        registrationTable = new JTable(tableModel);
        registrationTable.getSelectionModel().setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);

        // 初始化按钮
        approveButton = new JButton("通过");
        rejectButton = new JButton("拒绝");
        refreshButton = new JButton("刷新");
        
        // 初始化状态筛选下拉框
        String[] statuses = {"全部", "待审核", "已通过", "已拒绝"};
        statusFilterComboBox = new JComboBox<>(statuses);

        // 添加按钮事件
        approveButton.addActionListener(e -> approveRegistrations());
        rejectButton.addActionListener(e -> rejectRegistrations());
        refreshButton.addActionListener(e -> loadRegistrationData());
        statusFilterComboBox.addActionListener(e -> loadRegistrationData());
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
        buttonPanel.add(approveButton);
        buttonPanel.add(rejectButton);

        // 添加组件到面板
        add(topPanel, BorderLayout.NORTH);
        add(new JScrollPane(registrationTable), BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void loadRegistrationData() {
        tableModel.setRowCount(0);
        
        try (Connection conn = DBUtil.getConnection()) {
            StringBuilder sqlBuilder = new StringBuilder();
            sqlBuilder.append("""
                SELECT r.id, u.real_name, u.student_id, u.department, 
                       e.name, e.type, e.gender, r.registration_date, r.status
                FROM registrations r
                JOIN users u ON r.user_id = u.id
                JOIN events e ON r.event_id = e.id
            """);
            
            // 根据筛选条件添加WHERE子句
            String selectedStatus = (String) statusFilterComboBox.getSelectedItem();
            if (!"全部".equals(selectedStatus)) {
                sqlBuilder.append(" WHERE r.status = ?");
            }
            
            sqlBuilder.append(" ORDER BY r.registration_date DESC");
            
            PreparedStatement pstmt = conn.prepareStatement(sqlBuilder.toString());
            
            // 设置参数
            if (!"全部".equals(selectedStatus)) {
                pstmt.setString(1, selectedStatus);
            }
            
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getInt("id"));
                row.add(rs.getString("real_name"));
                row.add(rs.getString("student_id"));
                row.add(rs.getString("department"));
                row.add(rs.getString("name"));
                row.add(rs.getString("type"));
                row.add(rs.getString("gender"));
                
                Date registrationDate = rs.getTimestamp("registration_date");
                row.add(registrationDate != null ? dateFormat.format(registrationDate) : "");
                
                row.add(rs.getString("status"));
                
                tableModel.addRow(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载报名数据失败：" + e.getMessage());
        }
    }

    private void approveRegistrations() {
        updateRegistrationStatus("已通过");
    }

    private void rejectRegistrations() {
        updateRegistrationStatus("已拒绝");
    }

    private void updateRegistrationStatus(String status) {
        int[] selectedRows = registrationTable.getSelectedRows();
        if (selectedRows.length == 0) {
            JOptionPane.showMessageDialog(this, "请选择要操作的报名记录");
            return;
        }
        
        try (Connection conn = DBUtil.getConnection()) {
            conn.setAutoCommit(false);
            
            String sql = "UPDATE registrations SET status = ? WHERE id = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            
            for (int row : selectedRows) {
                int registrationId = (int) tableModel.getValueAt(row, 0);
                pstmt.setString(1, status);
                pstmt.setInt(2, registrationId);
                pstmt.addBatch();
            }
            
            pstmt.executeBatch();
            conn.commit();
            
            JOptionPane.showMessageDialog(this, "成功更新 " + selectedRows.length + " 条报名记录状态为：" + status);
            loadRegistrationData();
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "更新报名状态失败：" + e.getMessage());
        }
    }
} 