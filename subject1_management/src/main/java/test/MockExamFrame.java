package test;

import database.Database;
import javax.swing.*;
import javax.swing.Timer;
import java.awt.event.*;
import java.sql.*;
import java.util.*;
import java.util.List;

public class MockExamFrame extends JFrame {
    private JLabel questionLabel, timerLabel;
    private JRadioButton optionA, optionB, optionC, optionD;
    private JButton nextButton, submitButton;
    private ButtonGroup optionsGroup;
    private List<Question> questions;
    private int currentIndex = 0, score = 0, incorrect = 0, correct = 0, unanswered = 0;
    private long startTime;
    private Map<Question, String> answers; // 用于存储用户的回答

    public MockExamFrame() {
        setTitle("模拟考试");
        setSize(800, 350); // 调整窗口大小以适应所有组件
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(null);

        questionLabel = new JLabel("题目");
        timerLabel = new JLabel("时间: 45:00");

        optionA = new JRadioButton("选项A");
        optionB = new JRadioButton("选项B");
        optionC = new JRadioButton("选项C");
        optionD = new JRadioButton("选项D");

        optionsGroup = new ButtonGroup();
        optionsGroup.add(optionA);
        optionsGroup.add(optionB);
        optionsGroup.add(optionC);
        optionsGroup.add(optionD);

        nextButton = new JButton("下一题");
        submitButton = new JButton("交卷");

        // 设置组件的大小和位置
        setComponentBounds();

        // 添加组件到窗口
        addComponentsToFrame();

        questions = getQuestions();
        answers = new HashMap<>();
        if (questions.size() > 0) {
            showQuestion(questions.get(currentIndex));
        }

        nextButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                recordAnswer();
                nextQuestion();
            }
        });

        submitButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                recordAnswer();
                submitExam();
            }
        });

        startTime = System.currentTimeMillis();
        new Timer(1000, new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                updateTimer();
            }
        }).start();
    }

    private void setComponentBounds() {
        int labelWidth = 700;
        int labelHeight = 30;
        int buttonWidth = 100;
        int buttonHeight = 30;
        int radioWidth = 700;
        int radioHeight = 30;

        timerLabel.setBounds(20, 20, 150, labelHeight);
        questionLabel.setBounds(20, 60, labelWidth, labelHeight);

        optionA.setBounds(20, 100, radioWidth, radioHeight);
        optionB.setBounds(20, 140, radioWidth, radioHeight);
        optionC.setBounds(20, 180, radioWidth, radioHeight);
        optionD.setBounds(20, 220, radioWidth, radioHeight);

        nextButton.setBounds(20, 260, buttonWidth, buttonHeight);
        submitButton.setBounds(130, 260, buttonWidth, buttonHeight);
    }

    private void addComponentsToFrame() {
        add(timerLabel);
        add(questionLabel);
        add(optionA);
        add(optionB);
        add(optionC);
        add(optionD);
        add(nextButton);
        add(submitButton);
    }

    private List<Question> getQuestions() {
        List<Question> questionList = new ArrayList<>();
        try (Connection conn = Database.getConnection()) {
            String sql = "SELECT * FROM question ORDER BY RAND() LIMIT 100";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                Question question = new Question(
                        rs.getInt("id"),
                        rs.getString("type"),
                        rs.getString("question"),
                        rs.getString("optionA"),
                        rs.getString("optionB"),
                        rs.getString("optionC"),
                        rs.getString("optionD"),
                        rs.getString("answer"),
                        rs.getString("explanation"),
                        rs.getString("category"),
                        rs.getString("chapter")
                );
                questionList.add(question);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return questionList;
    }

    private void showQuestion(Question question) {
        questionLabel.setText(question.getQuestion());
        optionA.setText(question.getOptionA());
        optionB.setText(question.getOptionB());
        optionC.setText(question.getOptionC());
        optionD.setText(question.getOptionD());
        optionsGroup.clearSelection();
    }

    private void nextQuestion() {
        if (currentIndex < questions.size() - 1) {
            currentIndex++;
            showQuestion(questions.get(currentIndex));
        } else {
            JOptionPane.showMessageDialog(this, "已到达最后一题。");
        }
    }

    private void recordAnswer() {
        Question currentQuestion = questions.get(currentIndex);
        String selectedAnswer = getSelectedAnswer();
        answers.put(currentQuestion, selectedAnswer);
    }

    private void submitExam() {
        for (Question question : questions) {
            String selectedAnswer = answers.get(question);
            if (selectedAnswer == null) {
                unanswered++;
            } else if (selectedAnswer.equals(question.getAnswer())) {
                correct++;
            } else {
                incorrect++;
            }
        }

        score = correct; // 假设得分只计算正确答案的数量
        saveResults();
        JOptionPane.showMessageDialog(this, "考试结束！\n得分: " + score + "\n正确: " + correct + "\n错误: " + incorrect + "\n未答: " + unanswered);
        System.exit(0);
    }

    private String getSelectedAnswer() {
        if (optionA.isSelected()) return optionA.getText();
        else if (optionB.isSelected()) return optionB.getText();
        else if (optionC.isSelected()) return optionC.getText();
        else if (optionD.isSelected()) return optionD.getText();
        else return null;
    }

    private void updateTimer() {
        long elapsed = System.currentTimeMillis() - startTime;
        long remaining = 45 * 60 * 1000 - elapsed;
        if (remaining <= 0) {
            submitExam();
            return;
        }
        int minutes = (int) (remaining / 1000 / 60);
        int seconds = (int) ((remaining / 1000) % 60);
        timerLabel.setText(String.format("时间: %02d:%02d", minutes, seconds));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                new MockExamFrame().setVisible(true);
            }
        });
    }


    private void saveResults() {
        Connection conn = null;
        try {
            conn = Database.getConnection();
            conn.setAutoCommit(false); // 开启事务

            // 保存考试记录
            String sql = "INSERT INTO records (exam_date, score, correct, incorrect, unanswered, duration) VALUES (?, ?, ?, ?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            stmt.setTimestamp(1, new Timestamp(System.currentTimeMillis()));
            stmt.setInt(2, score);
            stmt.setInt(3, correct);
            stmt.setInt(4, incorrect);
            stmt.setInt(5, unanswered);
            stmt.setTime(6, new Time(System.currentTimeMillis() - startTime));
            stmt.executeUpdate();

            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                int recordId = rs.getInt(1); // 获取生成的记录ID

                // 保存错题
                String wrongQuestionSql = "INSERT INTO wrong_questions (question_id, type, question, optionA, optionB, optionC, optionD, answer, explanation, category, chapter, reason_for_wrong, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
                PreparedStatement stmt2 = conn.prepareStatement(wrongQuestionSql);

                for (Question question : questions) {
                    String selectedAnswer = answers.get(question); // 使用保存的答案
                    if (selectedAnswer != null && !selectedAnswer.equals(question.getAnswer())) {
                        String reason = "答错";

                        stmt2.setInt(1, question.getId());
                        stmt2.setString(2, question.getType());
                        stmt2.setString(3, question.getQuestion());
                        stmt2.setString(4, question.getOptionA());
                        stmt2.setString(5, question.getOptionB());
                        stmt2.setString(6, question.getOptionC());
                        stmt2.setString(7, question.getOptionD());
                        stmt2.setString(8, question.getAnswer());
                        stmt2.setString(9, question.getExplanation());
                        stmt2.setString(10, question.getCategory());
                        stmt2.setString(11, question.getChapter());
                        stmt2.setString(12, reason);
                        stmt2.setString(13, "错题");
                        stmt2.executeUpdate();
                    }
                }
                stmt2.close(); // 关闭 PreparedStatement
            }

            rs.close(); // 关闭 ResultSet
            stmt.close(); // 关闭 PreparedStatement

            conn.commit(); // 提交事务
        } catch (SQLException e) {
            e.printStackTrace();
            if (conn != null) {
                try {
                    conn.rollback(); // 回滚事务
                } catch (SQLException rollbackEx) {
                    rollbackEx.printStackTrace();
                }
            }
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true); // 恢复自动提交模式
                    conn.close(); // 关闭连接
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
        }
    }


}

