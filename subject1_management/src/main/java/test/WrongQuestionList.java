package test;

import database.Database;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class WrongQuestionList extends JFrame {
    private JList<String> wrongQuestionList;
    private DefaultListModel<String> listModel;

    public WrongQuestionList() {
        setTitle("错题列表");
        setSize(1000, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        listModel = new DefaultListModel<>();
        wrongQuestionList = new JList<>(listModel);
        wrongQuestionList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        wrongQuestionList.setFont(new Font("SimSun", Font.PLAIN, 14));
        wrongQuestionList.setBorder(new EmptyBorder(10, 10, 10, 10)); // 设置边距

        JScrollPane scrollPane = new JScrollPane(wrongQuestionList);
        getContentPane().add(scrollPane, BorderLayout.CENTER);

        fetchWrongQuestions(); // 获取错题列表

        setVisible(true);
    }

    private void fetchWrongQuestions() {
        listModel.clear(); // 清空列表模型

        try (Connection conn = Database.getConnection()) {
            String sql = "SELECT * FROM wrong_questions";
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                int id = rs.getInt("id");
                int questionId = rs.getInt("question_id");
                String type = rs.getString("type");
                String questionText = rs.getString("question");
                String optionA = rs.getString("optionA");
                String optionB = rs.getString("optionB");
                String optionC = rs.getString("optionC");
                String optionD = rs.getString("optionD");
                String answer = rs.getString("answer");
                String explanation = rs.getString("explanation");
                String category = rs.getString("category");
                String chapter = rs.getString("chapter");
                String reasonForWrong = rs.getString("reason_for_wrong");
                String status = rs.getString("status");

                StringBuilder displayText = new StringBuilder();
                displayText.append("错题ID: ").append(id).append("  ");
                displayText.append("问题ID: ").append(questionId).append("  ");
                displayText.append("类型: ").append(type).append("  ");
                displayText.append("问题: ").append(questionText).append("  ");
                displayText.append("选项A: ").append(optionA).append("  ");
                displayText.append("选项B: ").append(optionB).append("  ");
                displayText.append("选项C: ").append(optionC).append("  ");
                displayText.append("选项D: ").append(optionD).append("  ");
                displayText.append("答案: ").append(answer).append("  ");
                displayText.append("解释: ").append(explanation).append("  ");
                displayText.append("类别: ").append(category).append("  ");
                displayText.append("章节: ").append(chapter).append("  ");
                displayText.append("错题原因: ").append(reasonForWrong).append("  ");
                displayText.append("状态: ").append(status);

                listModel.addElement(displayText.toString());
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "获取错题列表失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new WrongQuestionList());
    }
}
