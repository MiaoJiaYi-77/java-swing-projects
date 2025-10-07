package view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import utils.DatabaseConnection;

public class TeacherCreditsDetailPanel extends JPanel {
    private int teacherId;
    private JTable creditsTable;
    private DefaultTableModel tableModel;
    private JComboBox<String> statusFilter;
    private JComboBox<String> gradeFilter;
    private JTextField studentSearchField;

    public TeacherCreditsDetailPanel(int teacherId) {
        this.teacherId = teacherId;
        setLayout(new BorderLayout(10, 10));
        setBackground(Color.WHITE);

        // 标题
        JLabel titleLabel = new JLabel("参考学分明细", SwingConstants.LEFT);
        titleLabel.setFont(new Font("微软雅黑", Font.PLAIN, 24));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        add(titleLabel, BorderLayout.NORTH);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(0, 20, 20, 20));

        // 过滤面板
        createFilterPanel(mainPanel);
        // 表格面板
        createTablePanel(mainPanel);

        add(mainPanel, BorderLayout.CENTER);
        loadCreditsData();
    }

    private void createFilterPanel(JPanel mainPanel) {
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 5));
        filterPanel.setBackground(Color.WHITE);

        JLabel statusLabel = new JLabel("审核状态:");
        statusFilter = new JComboBox<>(new String[]{"全部", "待审核", "已通过", "已驳回"});
        statusFilter.addActionListener(e -> loadCreditsData());

        JLabel gradeLabel = new JLabel("成绩等级:");
        gradeFilter = new JComboBox<>(new String[]{"全部", "优秀", "良好", "合格", "不合格"});
        gradeFilter.addActionListener(e -> loadCreditsData());

        JLabel studentLabel = new JLabel("学生搜索:");
        studentSearchField = new JTextField(12);
        JButton searchButton = new JButton("搜索");
        searchButton.setBackground(new Color(51, 122, 183));
        searchButton.setForeground(Color.BLACK);
        searchButton.setFocusPainted(false);
        searchButton.addActionListener(e -> loadCreditsData());

        filterPanel.add(statusLabel);
        filterPanel.add(statusFilter);
        filterPanel.add(gradeLabel);
        filterPanel.add(gradeFilter);
        filterPanel.add(studentLabel);
        filterPanel.add(studentSearchField);
        filterPanel.add(searchButton);

        mainPanel.add(filterPanel, BorderLayout.NORTH);
    }

    private void createTablePanel(JPanel mainPanel) {
        String[] columnNames = {"学生姓名", "学号", "申请时间", "认证类型", "认定项目", "申请学分", "认定学分", "审核状态", "成绩等级", "审核意见"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        creditsTable = new JTable(tableModel);
        creditsTable.getTableHeader().setFont(new Font("微软雅黑", Font.BOLD, 12));
        creditsTable.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        creditsTable.setRowHeight(25);
        creditsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(creditsTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        mainPanel.add(scrollPane, BorderLayout.CENTER);
    }

    private void loadCreditsData() {
        tableModel.setRowCount(0);
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT ca.*, cs.category, cs.item_name, u.name as student_name, u.student_id " +
                        "FROM credit_applications ca " +
                        "JOIN credit_standards cs ON ca.standard_id = cs.id " +
                        "JOIN users u ON ca.student_id = u.id " +
                        "WHERE ca.teacher_id = ? ";
            String statusValue = (String) statusFilter.getSelectedItem();
            String gradeValue = (String) gradeFilter.getSelectedItem();
            String studentSearch = studentSearchField.getText().trim();
            if (!statusValue.equals("全部")) {
                sql += "AND ca.status = ? ";
            }
            if (!gradeValue.equals("全部")) {
                sql += "AND ca.grade = ? ";
            }
            if (!studentSearch.isEmpty()) {
                sql += "AND (u.name LIKE ? OR u.student_id LIKE ?) ";
            }
            sql += "ORDER BY ca.applied_at DESC";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            int paramIndex = 1;
            pstmt.setInt(paramIndex++, teacherId);
            if (!statusValue.equals("全部")) {
                pstmt.setString(paramIndex++, statusValue.equals("待审核") ? "pending" : statusValue.equals("已通过") ? "approved" : "rejected");
            }
            if (!gradeValue.equals("全部")) {
                pstmt.setString(paramIndex++, gradeValue);
            }
            if (!studentSearch.isEmpty()) {
                pstmt.setString(paramIndex++, "%" + studentSearch + "%");
                pstmt.setString(paramIndex++, "%" + studentSearch + "%");
            }
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Object[] row = {
                    rs.getString("student_name"),
                    rs.getString("student_id"),
                    rs.getTimestamp("applied_at"),
                    rs.getString("category"),
                    rs.getString("item_name"),
                    rs.getDouble("applied_credits"),
                    rs.getObject("approved_credits") != null ? rs.getDouble("approved_credits") : "--",
                    getStatusDisplay(rs.getString("status")),
                    rs.getString("grade") != null ? rs.getString("grade") : "--",
                    rs.getString("comment")
                };
                tableModel.addRow(row);
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                "加载学分明细失败：" + e.getMessage(),
                "错误",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private String getStatusDisplay(String status) {
        switch (status) {
            case "pending": return "待审核";
            case "approved": return "已通过";
            case "rejected": return "已驳回";
            default: return status;
        }
    }
} 