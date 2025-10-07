package view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.DecimalFormat;
import utils.DatabaseConnection;

public class CreditsDetailPanel extends JPanel {
    private int studentId;
    private JTable creditsTable;
    private DefaultTableModel tableModel;
    private JLabel totalCreditsLabel;
    private JLabel averageGradeLabel;
    private JComboBox<String> statusFilter;
    private JComboBox<String> gradeFilter;

    public CreditsDetailPanel(int studentId) {
        this.studentId = studentId;
        
        setLayout(new BorderLayout(10, 10));
        setBackground(Color.WHITE);

        // 创建标题
        JLabel titleLabel = new JLabel("成绩查询", SwingConstants.LEFT);
        titleLabel.setFont(new Font("微软雅黑", Font.PLAIN, 24));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        add(titleLabel, BorderLayout.NORTH);

        // 创建主面板
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(0, 20, 20, 20));

        // 创建统计信息面板
        createStatisticsPanel(mainPanel);

        // 创建过滤面板
        createFilterPanel(mainPanel);

        // 创建表格面板
        createTablePanel(mainPanel);

        add(mainPanel, BorderLayout.CENTER);

        // 加载数据
        loadCreditsData();
    }

    private void createStatisticsPanel(JPanel mainPanel) {
        JPanel statsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 5));
        statsPanel.setBackground(Color.WHITE);

        totalCreditsLabel = new JLabel("总学分：0.0");
        totalCreditsLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));
        
        averageGradeLabel = new JLabel("平均等级：--");
        averageGradeLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));

        statsPanel.add(totalCreditsLabel);
        statsPanel.add(averageGradeLabel);

        mainPanel.add(statsPanel, BorderLayout.NORTH);
    }

    private void createFilterPanel(JPanel mainPanel) {
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 5));
        filterPanel.setBackground(Color.WHITE);

        // 状态过滤器
        JLabel statusLabel = new JLabel("审核状态:");
        statusFilter = new JComboBox<>(new String[]{"全部", "待审核", "已通过", "已驳回"});
        statusFilter.addActionListener(e -> loadCreditsData());

        // 成绩等级过滤器
        JLabel gradeLabel = new JLabel("成绩等级:");
        gradeFilter = new JComboBox<>(new String[]{"全部", "优秀", "良好", "合格", "不合格"});
        gradeFilter.addActionListener(e -> loadCreditsData());

        filterPanel.add(statusLabel);
        filterPanel.add(statusFilter);
        filterPanel.add(gradeLabel);
        filterPanel.add(gradeFilter);

        mainPanel.add(filterPanel, BorderLayout.CENTER);
    }

    private void createTablePanel(JPanel mainPanel) {
        // 创建表格模型
        String[] columnNames = {"申请时间", "认证类型", "认定项目", "申请学分", "认定学分", "审核状态", "成绩等级", "审核意见"};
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

        // 设置表格的滚动面板
        JScrollPane scrollPane = new JScrollPane(creditsTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        mainPanel.add(scrollPane, BorderLayout.SOUTH);
    }

    private void loadCreditsData() {
        tableModel.setRowCount(0);
        double totalCredits = 0;
        int gradeCount = 0;
        int totalGradeValue = 0;

        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT ca.*, cs.category, cs.item_name " +
                        "FROM credit_applications ca " +
                        "JOIN credit_standards cs ON ca.standard_id = cs.id " +
                        "WHERE ca.student_id = ? ";

            String statusFilterValue = (String) statusFilter.getSelectedItem();
            String gradeFilterValue = (String) gradeFilter.getSelectedItem();

            if (!statusFilterValue.equals("全部")) {
                sql += "AND ca.status = ? ";
            }
            if (!gradeFilterValue.equals("全部")) {
                sql += "AND ca.grade = ? ";
            }

            sql += "ORDER BY ca.applied_at DESC";

            PreparedStatement pstmt = conn.prepareStatement(sql);
            int paramIndex = 1;
            pstmt.setInt(paramIndex++, studentId);

            if (!statusFilterValue.equals("全部")) {
                pstmt.setString(paramIndex++, statusFilterValue.equals("待审核") ? "pending" : 
                    statusFilterValue.equals("已通过") ? "approved" : "rejected");
            }
            if (!gradeFilterValue.equals("全部")) {
                pstmt.setString(paramIndex, gradeFilterValue);
            }

            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                double approvedCredits = rs.getDouble("approved_credits");
                String grade = rs.getString("grade");
                
                // 计算总学分和平均等级
                if (approvedCredits > 0) {
                    totalCredits += approvedCredits;
                    if (grade != null) {
                        gradeCount++;
                        switch (grade) {
                            case "优秀": totalGradeValue += 4; break;
                            case "良好": totalGradeValue += 3; break;
                            case "合格": totalGradeValue += 2; break;
                            case "不合格": totalGradeValue += 1; break;
                        }
                    }
                }

                Object[] row = {
                    rs.getTimestamp("applied_at"),
                    rs.getString("category"),
                    rs.getString("item_name"),
                    rs.getDouble("applied_credits"),
                    approvedCredits > 0 ? approvedCredits : "--",
                    getStatusDisplay(rs.getString("status")),
                    grade != null ? grade : "--",
                    rs.getString("comment")
                };
                tableModel.addRow(row);
            }

            // 更新统计信息
            DecimalFormat df = new DecimalFormat("0.0");
            totalCreditsLabel.setText("总学分：" + df.format(totalCredits));
            
            if (gradeCount > 0) {
                double averageGrade = (double) totalGradeValue / gradeCount;
                String gradeText = averageGrade >= 3.5 ? "优秀" :
                                 averageGrade >= 2.5 ? "良好" :
                                 averageGrade >= 1.5 ? "合格" : "不合格";
                averageGradeLabel.setText("平均等级：" + gradeText);
            } else {
                averageGradeLabel.setText("平均等级：--");
            }

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                "加载学分数据失败：" + e.getMessage(),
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