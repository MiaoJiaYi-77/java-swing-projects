package view.evaluation;

import util.DatabaseUtil;
import util.ReportGenerator;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import java.util.Vector;
import java.sql.Timestamp;

public class EvaluationHistoryFrame extends JFrame {
    private int userId;
    private JTable historyTable;
    private Vector<Integer> evaluationIds = new Vector<>();
    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    public EvaluationHistoryFrame(int userId) {
        this.userId = userId;
        setTitle("测评历史记录");
        setSize(1000, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // 创建主面板
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 创建顶部标题
        JLabel titleLabel = new JLabel("测评历史记录", SwingConstants.CENTER);
        titleLabel.setFont(new Font("宋体", Font.BOLD, 24));
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        // 创建历史记录表格
        createHistoryTable(mainPanel);

        // 创建底部按钮面板
        JPanel buttonPanel = new JPanel();
        JButton viewDetailButton = new JButton("查看详情");
        JButton downloadButton = new JButton("导出报告");
        JButton backButton = new JButton("返回");

        viewDetailButton.addActionListener(e -> viewDetail());
        downloadButton.addActionListener(e -> downloadReport());
        backButton.addActionListener(e -> dispose());

        buttonPanel.add(viewDetailButton);
        buttonPanel.add(downloadButton);
        buttonPanel.add(backButton);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);
        loadHistory();
    }

    private void createHistoryTable(JPanel mainPanel) {
        // 创建表格列
        Vector<String> columnNames = new Vector<>();
        columnNames.add("测评问卷");
        columnNames.add("完成时间");
        columnNames.add("用时(分钟)");
        columnNames.add("总分");
        columnNames.add("评估结果");

        Vector<Vector<String>> data = new Vector<>();
        historyTable = new JTable(data, columnNames);
        historyTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // 设置表格样式
        historyTable.setRowHeight(30);
        historyTable.getTableHeader().setReorderingAllowed(false);
        historyTable.getTableHeader().setResizingAllowed(false);

        // 添加到滚动面板
        JScrollPane scrollPane = new JScrollPane(historyTable);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
    }

    private void loadHistory() {
        try (Connection conn = DatabaseUtil.getConnection()) {
            String sql = "SELECT e.*, q.title as questionnaire_title " +
                        "FROM evaluations e " +
                        "JOIN questionnaires q ON e.questionnaire_id = q.questionnaire_id " +
                        "WHERE e.user_id = ? " +
                        "ORDER BY e.completed_at DESC";
            
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, userId);
                ResultSet rs = pstmt.executeQuery();
                DefaultTableModel model = (DefaultTableModel) historyTable.getModel();
                model.setRowCount(0);
                evaluationIds.clear();

                SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                
                while (rs.next()) {
                    Vector<String> row = new Vector<>();
                    evaluationIds.add(rs.getInt("evaluation_id"));
                    row.add(rs.getString("questionnaire_title"));
                    row.add(String.valueOf(rs.getInt("total_score")));
                    row.add(rs.getString("evaluation_result"));
                    
                    Timestamp completedAt = rs.getTimestamp("completed_at");
                    row.add(completedAt != null ? dateFormat.format(completedAt) : "未完成");
                    
                    model.addRow(row);
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "加载评估历史失败：" + e.getMessage());
            e.printStackTrace();
        }
    }

    private Vector<String> getColumnNames() {
        Vector<String> columnNames = new Vector<>();
        columnNames.add("测评问卷");
        columnNames.add("完成时间");
        columnNames.add("用时(分钟)");
        columnNames.add("总分");
        columnNames.add("评估结果");
        return columnNames;
    }

    private void setColumnWidths() {
        historyTable.getColumnModel().getColumn(0).setPreferredWidth(200);
        historyTable.getColumnModel().getColumn(1).setPreferredWidth(150);
        historyTable.getColumnModel().getColumn(2).setPreferredWidth(100);
        historyTable.getColumnModel().getColumn(3).setPreferredWidth(100);
        historyTable.getColumnModel().getColumn(4).setPreferredWidth(300);
    }

    private void viewDetail() {
        int selectedRow = historyTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请选择一条记录");
            return;
        }

        int evaluationId = evaluationIds.get(selectedRow);
        showDetailDialog(evaluationId);
    }

    private void showDetailDialog(int evaluationId) {
        JDialog dialog = new JDialog(this, "测评详情", true);
        dialog.setSize(600, 400);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        try (Connection conn = DatabaseUtil.getConnection()) {
            String sql = "SELECT q.question_text, o.option_text, o.score " +
                        "FROM evaluation_answers ea " +
                        "JOIN questions q ON ea.question_id = q.question_id " +
                        "JOIN options o ON ea.selected_option_id = o.option_id " +
                        "WHERE ea.evaluation_id = ? " +
                        "ORDER BY q.question_order";
            
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, evaluationId);
                ResultSet rs = pstmt.executeQuery();
                
                while (rs.next()) {
                    JPanel itemPanel = new JPanel(new GridLayout(2, 1, 5, 5));
                    itemPanel.setBorder(BorderFactory.createEtchedBorder());
                    
                    JLabel questionLabel = new JLabel("问题：" + rs.getString("question_text"));
                    JLabel answerLabel = new JLabel("答案：" + rs.getString("option_text") + 
                                                  " (得分：" + rs.getInt("score") + ")");
                    
                    itemPanel.add(questionLabel);
                    itemPanel.add(answerLabel);
                    panel.add(itemPanel);
                    panel.add(Box.createVerticalStrut(10));
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "加载详情失败：" + e.getMessage());
            e.printStackTrace();
        }

        JScrollPane scrollPane = new JScrollPane(panel);
        dialog.add(scrollPane);
        dialog.setVisible(true);
    }

    private void downloadReport() {
        int selectedRow = historyTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请选择一条记录");
            return;
        }

        int evaluationId = evaluationIds.get(selectedRow);
        
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("保存测评报告");
        fileChooser.setSelectedFile(new java.io.File("测评报告_" + 
            historyTable.getValueAt(selectedRow, 0) + "_" + 
            historyTable.getValueAt(selectedRow, 1).toString().replace(":", "-") + ".txt"));
        
        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                String outputPath = fileChooser.getSelectedFile().getAbsolutePath();
                if (!outputPath.toLowerCase().endsWith(".txt")) {
                    outputPath += ".txt";
                }
                
                ReportGenerator.generateReport(evaluationId, outputPath);
                JOptionPane.showMessageDialog(this, "报告已成功导出到：" + outputPath);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "导出报告失败：" + e.getMessage());
                e.printStackTrace();
            }
        }
    }
} 