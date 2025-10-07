package view.teacher;

import utils.DBUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class StudentLogViewPanel extends JPanel {
    private int studentId;
    private JTable logTable;
    private DefaultTableModel tableModel;

    public StudentLogViewPanel(int studentId) {
        this.studentId = studentId;
        initComponents();
        loadLogs();
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        // 创建标题
        JLabel titleLabel = new JLabel("学生日志记录", SwingConstants.CENTER);
        titleLabel.setFont(new Font("宋体", Font.BOLD, 20));
        add(titleLabel, BorderLayout.NORTH);

        // 创建表格
        String[] columnNames = {"日期", "实习内容", "工作时长", "心得体会"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        logTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(logTable);
        add(scrollPane, BorderLayout.CENTER);
    }

    private void loadLogs() {
        tableModel.setRowCount(0);
        try {
            Connection conn = DBUtil.getConnection();
            String sql = "SELECT * FROM internship_logs WHERE student_id = ? ORDER BY log_date DESC";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, studentId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Object[] row = {
                    rs.getDate("log_date"),
                    rs.getString("content"),
                    rs.getInt("work_hours"),
                    rs.getString("reflection")
                };
                tableModel.addRow(row);
            }

            rs.close();
            pstmt.close();
            DBUtil.closeConnection(conn);
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载日志失败: " + e.getMessage());
        }
    }
} 