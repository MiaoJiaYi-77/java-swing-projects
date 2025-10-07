package view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.HashMap;
import java.util.Map;
import utils.DatabaseConnection;

public class CreditDetailsPanel extends JPanel {
    private int teacherId;
    private JTable studentTable;
    private DefaultTableModel studentTableModel;
    private JTable detailsTable;
    private DefaultTableModel detailsTableModel;
    private JTextField searchField;
    private JLabel studentInfoLabel;
    private JLabel totalCreditsLabel;
    private JTextArea auditCommentArea;

    public CreditDetailsPanel(int teacherId) {
        this.teacherId = teacherId;
        
        setLayout(new BorderLayout(10, 10));
        setBackground(Color.WHITE);

        // 创建标题
        JLabel titleLabel = new JLabel("学分明细查看", SwingConstants.LEFT);
        titleLabel.setFont(new Font("微软雅黑", Font.PLAIN, 24));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        add(titleLabel, BorderLayout.NORTH);

        // 创建主面板
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerLocation(300);
        splitPane.setBorder(BorderFactory.createEmptyBorder(0, 20, 20, 20));

        // 创建左侧学生列表面板
        createStudentListPanel(splitPane);

        // 创建右侧明细面板
        createDetailsPanel(splitPane);

        add(splitPane, BorderLayout.CENTER);

        // 加载学生数据
        loadStudentData();
    }

    private void createStudentListPanel(JSplitPane splitPane) {
        JPanel leftPanel = new JPanel(new BorderLayout(5, 5));
        leftPanel.setBackground(Color.WHITE);

        // 创建搜索面板
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.setBackground(Color.WHITE);
        
        searchField = new JTextField(15);
        searchField.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        
        JButton searchButton = new JButton("搜索");
        searchButton.setBackground(new Color(51, 122, 183));
        searchButton.setForeground(Color.WHITE);
        searchButton.setFocusPainted(false);
        searchButton.addActionListener(e -> searchStudents());

        searchPanel.add(new JLabel("学生搜索:"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);

        leftPanel.add(searchPanel, BorderLayout.NORTH);

        // 创建学生表格
        String[] columnNames = {"学号", "姓名", "院系"};
        studentTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        studentTable = new JTable(studentTableModel);
        studentTable.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        studentTable.setRowHeight(25);
        studentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        studentTable.getTableHeader().setFont(new Font("微软雅黑", Font.BOLD, 12));

        // 添加选择监听器
        studentTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadStudentDetails();
            }
        });

        JScrollPane scrollPane = new JScrollPane(studentTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        leftPanel.add(scrollPane, BorderLayout.CENTER);

        splitPane.setLeftComponent(leftPanel);
    }

    private void createDetailsPanel(JSplitPane splitPane) {
        JPanel rightPanel = new JPanel(new BorderLayout(10, 10));
        rightPanel.setBackground(Color.WHITE);

        // 创建学生信息面板
        JPanel infoPanel = new JPanel(new BorderLayout(5, 5));
        infoPanel.setBackground(Color.WHITE);
        infoPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            "学生信息"
        ));

        studentInfoLabel = new JLabel("请选择学生查看详情");
        studentInfoLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));
        infoPanel.add(studentInfoLabel, BorderLayout.NORTH);

        totalCreditsLabel = new JLabel("总申请学分: 0.0  总认定学分: 0.0  成绩等级: --");
        totalCreditsLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        infoPanel.add(totalCreditsLabel, BorderLayout.CENTER);

        rightPanel.add(infoPanel, BorderLayout.NORTH);

        // 创建明细表格
        String[] columnNames = {
            "申请项目", "申请学分", "认定学分", "成绩等级", 
            "审核状态", "审核日期", "审核意见"
        };
        detailsTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        detailsTable = new JTable(detailsTableModel);
        detailsTable.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        detailsTable.setRowHeight(25);
        detailsTable.getTableHeader().setFont(new Font("微软雅黑", Font.BOLD, 12));

        JScrollPane detailsScrollPane = new JScrollPane(detailsTable);
        detailsScrollPane.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            "学分申请明细"
        ));

        rightPanel.add(detailsScrollPane, BorderLayout.CENTER);

        splitPane.setRightComponent(rightPanel);
    }

    private void loadStudentData() {
        studentTableModel.setRowCount(0);
        
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT DISTINCT u.student_id, u.name, u.department " +
                        "FROM users u " +
                        "JOIN credit_applications ca ON u.id = ca.student_id " +
                        "WHERE ca.teacher_id = ? " +
                        "ORDER BY u.student_id";
            
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, teacherId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Object[] row = {
                    rs.getString("student_id"),
                    rs.getString("name"),
                    rs.getString("department")
                };
                studentTableModel.addRow(row);
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                "加载学生数据失败：" + e.getMessage(),
                "错误",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void searchStudents() {
        String searchText = searchField.getText().trim();
        if (searchText.isEmpty()) {
            loadStudentData();
            return;
        }

        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT DISTINCT u.student_id, u.name, u.department " +
                        "FROM users u " +
                        "JOIN credit_applications ca ON u.id = ca.student_id " +
                        "WHERE ca.teacher_id = ? " +
                        "AND (u.student_id LIKE ? OR u.name LIKE ? OR u.department LIKE ?) " +
                        "ORDER BY u.student_id";
            
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, teacherId);
            String searchPattern = "%" + searchText + "%";
            pstmt.setString(2, searchPattern);
            pstmt.setString(3, searchPattern);
            pstmt.setString(4, searchPattern);

            ResultSet rs = pstmt.executeQuery();
            studentTableModel.setRowCount(0);

            while (rs.next()) {
                Object[] row = {
                    rs.getString("student_id"),
                    rs.getString("name"),
                    rs.getString("department")
                };
                studentTableModel.addRow(row);
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                "搜索学生失败：" + e.getMessage(),
                "错误",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadStudentDetails() {
        int selectedRow = studentTable.getSelectedRow();
        if (selectedRow == -1) {
            clearDetailsPanel();
            return;
        }

        String studentId = studentTable.getValueAt(selectedRow, 0).toString();
        String studentName = studentTable.getValueAt(selectedRow, 1).toString();
        String department = studentTable.getValueAt(selectedRow, 2).toString();

        try (Connection conn = DatabaseConnection.getConnection()) {
            // 更新学生信息标签
            studentInfoLabel.setText(String.format("学号: %s  姓名: %s  院系: %s", 
                studentId, studentName, department));

            // 加载学分申请明细
            String sql = "SELECT cs.item_name, ca.applied_credits, ca.approved_credits, " +
                        "ca.grade, ca.status, ca.approved_at, ca.comment " +
                        "FROM credit_applications ca " +
                        "JOIN credit_standards cs ON ca.standard_id = cs.id " +
                        "JOIN users u ON ca.student_id = u.id " +
                        "WHERE u.student_id = ? AND ca.teacher_id = ? " +
                        "ORDER BY ca.applied_at DESC";

            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, studentId);
            pstmt.setInt(2, teacherId);

            ResultSet rs = pstmt.executeQuery();
            detailsTableModel.setRowCount(0);

            double totalAppliedCredits = 0.0;
            double totalApprovedCredits = 0.0;
            String finalGrade = "";

            while (rs.next()) {
                double appliedCredits = rs.getDouble("applied_credits");
                Double approvedCredits = rs.getDouble("approved_credits");
                if (rs.wasNull()) {
                    approvedCredits = null;
                }

                totalAppliedCredits += appliedCredits;
                if (approvedCredits != null) {
                    totalApprovedCredits += approvedCredits;
                }

                Object[] row = {
                    rs.getString("item_name"),
                    appliedCredits,
                    approvedCredits == null ? "--" : approvedCredits,
                    rs.getString("grade") == null ? "--" : rs.getString("grade"),
                    getStatusDisplay(rs.getString("status")),
                    rs.getTimestamp("approved_at") == null ? "--" : rs.getTimestamp("approved_at"),
                    rs.getString("comment") == null ? "--" : rs.getString("comment")
                };
                detailsTableModel.addRow(row);

                // 更新最终等级（使用最高等级）
                String grade = rs.getString("grade");
                if (grade != null) {
                    if (finalGrade.isEmpty() || compareGrades(grade, finalGrade) > 0) {
                        finalGrade = grade;
                    }
                }
            }

            // 更新总学分和等级标签
            totalCreditsLabel.setText(String.format("总申请学分: %.1f  总认定学分: %.1f  成绩等级: %s",
                totalAppliedCredits, totalApprovedCredits, 
                finalGrade.isEmpty() ? "--" : finalGrade));

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                "加载学分明细失败：" + e.getMessage(),
                "错误",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearDetailsPanel() {
        studentInfoLabel.setText("请选择学生查看详情");
        totalCreditsLabel.setText("总申请学分: 0.0  总认定学分: 0.0  成绩等级: --");
        detailsTableModel.setRowCount(0);
    }

    private String getStatusDisplay(String status) {
        switch (status) {
            case "pending": return "待审核";
            case "approved": return "已通过";
            case "rejected": return "已驳回";
            default: return status;
        }
    }

    private int compareGrades(String grade1, String grade2) {
        Map<String, Integer> gradeValues = new HashMap<>();
        gradeValues.put("优秀", 5);
        gradeValues.put("良好", 4);
        gradeValues.put("中等", 3);
        gradeValues.put("及格", 2);
        gradeValues.put("不及格", 1);

        Integer value1 = gradeValues.get(grade1);
        Integer value2 = gradeValues.get(grade2);

        if (value1 == null) value1 = 0;
        if (value2 == null) value2 = 0;

        return value1.compareTo(value2);
    }
} 