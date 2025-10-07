package view.evaluation;

import util.DatabaseUtil;
import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.*;
import java.util.List;

public class QuestionnaireFrame extends JFrame {
    private int userId;
    private int questionnaireId;
    private List<Question> questions = new ArrayList<>();
    private Map<Integer, ButtonGroup> questionGroups = new HashMap<>();
    private Map<Integer, Map<Integer, Integer>> optionScores = new HashMap<>();
    private long startTime;
    private JPanel questionsPanel;
    private JScrollPane scrollPane;

    public QuestionnaireFrame(int userId, int questionnaireId) {
        this.userId = userId;
        this.questionnaireId = questionnaireId;
        this.startTime = System.currentTimeMillis();

        setTitle("问卷测评");
        setSize(800, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // 创建主面板
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 创建问题面板
        questionsPanel = new JPanel();
        questionsPanel.setLayout(new BoxLayout(questionsPanel, BoxLayout.Y_AXIS));
        
        // 添加滚动面板
        scrollPane = new JScrollPane(questionsPanel);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        // 创建底部按钮面板
        JPanel buttonPanel = new JPanel();
        JButton submitButton = new JButton("提交答案");
        JButton cancelButton = new JButton("取消");

        submitButton.addActionListener(e -> submitAnswers());
        cancelButton.addActionListener(e -> dispose());

        buttonPanel.add(submitButton);
        buttonPanel.add(cancelButton);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);
        loadQuestions();
    }

    private void loadQuestions() {
        try (Connection conn = DatabaseUtil.getConnection()) {
            // 加载问题
            String questionSql = "SELECT question_id, question_text, question_order FROM questions " +
                               "WHERE questionnaire_id = ? ORDER BY question_order";
            
            try (PreparedStatement pstmt = conn.prepareStatement(questionSql)) {
                pstmt.setInt(1, questionnaireId);
                ResultSet rs = pstmt.executeQuery();
                
                while (rs.next()) {
                    Question question = new Question(
                        rs.getInt("question_id"),
                        rs.getString("question_text"),
                        rs.getInt("question_order")
                    );
                    questions.add(question);
                }
            }

            // 加载选项
            for (Question question : questions) {
                String optionSql = "SELECT option_id, option_text, score, option_order FROM options " +
                                 "WHERE question_id = ? ORDER BY option_order";
                
                try (PreparedStatement pstmt = conn.prepareStatement(optionSql)) {
                    pstmt.setInt(1, question.getId());
                    ResultSet rs = pstmt.executeQuery();
                    
                    ButtonGroup group = new ButtonGroup();
                    questionGroups.put(question.getId(), group);
                    Map<Integer, Integer> scores = new HashMap<>();
                    optionScores.put(question.getId(), scores);
                    
                    // 创建问题面板
                    JPanel questionPanel = new JPanel();
                    questionPanel.setLayout(new BoxLayout(questionPanel, BoxLayout.Y_AXIS));
                    questionPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
                    
                    // 添加问题文本
                    JLabel questionLabel = new JLabel((question.getOrder()) + ". " + question.getText());
                    questionLabel.setFont(new Font("宋体", Font.BOLD, 14));
                    questionPanel.add(questionLabel);
                    questionPanel.add(Box.createVerticalStrut(10));
                    
                    // 添加选项
                    while (rs.next()) {
                        int optionId = rs.getInt("option_id");
                        String optionText = rs.getString("option_text");
                        int score = rs.getInt("score");
                        
                        JRadioButton option = new JRadioButton(optionText);
                        option.setActionCommand(String.valueOf(optionId));
                        group.add(option);
                        questionPanel.add(option);
                        
                        scores.put(optionId, score);
                    }
                    
                    questionsPanel.add(questionPanel);
                    questionsPanel.add(Box.createVerticalStrut(20));
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "加载问题失败：" + e.getMessage());
            e.printStackTrace();
            dispose();
        }
    }

    private void submitAnswers() {
        // 检查是否所有问题都已回答
        for (Question question : questions) {
            ButtonGroup group = questionGroups.get(question.getId());
            if (group.getSelection() == null) {
                JOptionPane.showMessageDialog(this, "请回答所有问题");
                return;
            }
        }

        try (Connection conn = DatabaseUtil.getConnection()) {
            conn.setAutoCommit(false);
            try {
                // 计算总分
                int totalScore = 0;
                for (Question question : questions) {
                    ButtonGroup group = questionGroups.get(question.getId());
                    int optionId = Integer.parseInt(group.getSelection().getActionCommand());
                    totalScore += optionScores.get(question.getId()).get(optionId);
                }

                // 计算用时（秒）
                int completionTime = (int)((System.currentTimeMillis() - startTime) / 1000);

                // 生成评估结果
                String evaluationResult = generateEvaluationResult(totalScore);

                // 插入评估记录
                String evaluationSql = "INSERT INTO evaluations (user_id, questionnaire_id, total_score, " +
                                     "evaluation_result, completion_time, status, completed_at) " +
                                     "VALUES (?, ?, ?, ?, ?, 'completed', CURRENT_TIMESTAMP)";
                
                int evaluationId;
                try (PreparedStatement pstmt = conn.prepareStatement(evaluationSql, PreparedStatement.RETURN_GENERATED_KEYS)) {
                    pstmt.setInt(1, userId);
                    pstmt.setInt(2, questionnaireId);
                    pstmt.setInt(3, totalScore);
                    pstmt.setString(4, evaluationResult);
                    pstmt.setInt(5, completionTime);
                    pstmt.executeUpdate();

                    ResultSet rs = pstmt.getGeneratedKeys();
                    if (rs.next()) {
                        evaluationId = rs.getInt(1);
                    } else {
                        throw new Exception("Failed to get evaluation ID");
                    }
                }

                // 插入答题详情
                String answerSql = "INSERT INTO evaluation_answers (evaluation_id, question_id, selected_option_id) " +
                                 "VALUES (?, ?, ?)";
                
                try (PreparedStatement pstmt = conn.prepareStatement(answerSql)) {
                    for (Question question : questions) {
                        ButtonGroup group = questionGroups.get(question.getId());
                        int optionId = Integer.parseInt(group.getSelection().getActionCommand());
                        
                        pstmt.setInt(1, evaluationId);
                        pstmt.setInt(2, question.getId());
                        pstmt.setInt(3, optionId);
                        pstmt.addBatch();
                    }
                    pstmt.executeBatch();
                }

                conn.commit();
                JOptionPane.showMessageDialog(this, "测评完成！\n" + evaluationResult);
                dispose();
                
            } catch (Exception e) {
                conn.rollback();
                throw e;
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "提交答案失败：" + e.getMessage());
            e.printStackTrace();
        }
    }

    private String generateEvaluationResult(int totalScore) {
        // 根据总分生成评估结果
        if (totalScore >= 12) {
            return "心理状态良好，建议继续保持";
        } else if (totalScore >= 8) {
            return "心理状态一般，建议适当调节";
        } else {
            return "心理状态需要关注，建议寻求专业帮助";
        }
    }

    private static class Question {
        private int id;
        private String text;
        private int order;

        public Question(int id, String text, int order) {
            this.id = id;
            this.text = text;
            this.order = order;
        }

        public int getId() { return id; }
        public String getText() { return text; }
        public int getOrder() { return order; }
    }
} 