package test;

import database.Database;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class ExamHistory extends JFrame {
    private JTable historyTable;
    private JScrollPane scrollPane;

    public ExamHistory() {
        setTitle("历史成绩");
        setSize(800, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        historyTable = new JTable();
        scrollPane = new JScrollPane(historyTable);
        add(scrollPane, BorderLayout.CENTER);

        loadHistory();
    }

    private void loadHistory() {
        try (Connection conn = Database.getConnection()) {
            String sql = "SELECT id, exam_date, score, correct, incorrect, unanswered, duration FROM records";
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();

            // 使用 DefaultTableModel 来存储表格数据
            DefaultTableModel model = new DefaultTableModel();
            model.addColumn("ID");
            model.addColumn("考试日期");
            model.addColumn("得分");
            model.addColumn("正确答案数");
            model.addColumn("错误答案数");
            model.addColumn("未答题数");
            model.addColumn("考试时长");

            // 将查询结果添加到表格模型中
            while (rs.next()) {
                int id = rs.getInt("id");
                Timestamp examDate = rs.getTimestamp("exam_date");
                int score = rs.getInt("score");
                int correct = rs.getInt("correct");
                int incorrect = rs.getInt("incorrect");
                int unanswered = rs.getInt("unanswered");
                Time duration = rs.getTime("duration");

                model.addRow(new Object[]{id, examDate, score, correct, incorrect, unanswered, duration});
            }

            // 将表格模型设置给 JTable
            historyTable.setModel(model);

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载历史成绩失败：" + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ExamHistory().setVisible(true));
    }
}
