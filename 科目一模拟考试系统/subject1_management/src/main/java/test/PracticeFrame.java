package test;

import database.Database;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

public class PracticeFrame extends JFrame {
    private JComboBox<String> chapterComboBox;
    private JButton startButton;
    private JButton nextButton;
    private JComboBox<String> categoryComboBox;
    private JLabel questionLabel;
    private JRadioButton optionARadio;
    private JRadioButton optionBRadio;
    private JRadioButton optionCRadio;
    private JRadioButton optionDRadio;
    private ButtonGroup optionsGroup;
    private JLabel timeLabel;

    private List<Question> questions;
    private int currentIndex;
    private int score;
    private int correctAnswers;
    private int wrongAnswers;
    private int unanswered;
    private int timeLeft;
    private Timer timer;

    public PracticeFrame() {
        setTitle("章节练习");
        setSize(600, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(null); // 使用绝对布局

        chapterComboBox = new JComboBox<>(getChapters());
        startButton = new JButton("开始练习");
        nextButton = new JButton("下一题");
        categoryComboBox = new JComboBox<>(getCategories());

        questionLabel = new JLabel();
        optionARadio = new JRadioButton();
        optionBRadio = new JRadioButton();
        optionCRadio = new JRadioButton();
        optionDRadio = new JRadioButton();
        optionsGroup = new ButtonGroup();
        optionsGroup.add(optionARadio);
        optionsGroup.add(optionBRadio);
        optionsGroup.add(optionCRadio);
        optionsGroup.add(optionDRadio);
        timeLabel = new JLabel("剩余时间：10:00");

        // 设置组件的大小和位置
        setComponentBounds();

        // 添加组件到窗口
        addComponentsToFrame();

        startButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                startPractice((String) chapterComboBox.getSelectedItem());
            }
        });

        nextButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                nextQuestion();
            }
        });

        initializeQuestions();
    }

    private void setComponentBounds() {
        chapterComboBox.setBounds(100, 20, 150, 25);
        startButton.setBounds(270, 20, 100, 25);
        nextButton.setBounds(380, 20, 100, 25);
        categoryComboBox.setBounds(100, 60, 150, 25);
        questionLabel.setBounds(20, 100, 550, 25);
        optionARadio.setBounds(20, 140, 550, 25);
        optionBRadio.setBounds(20, 180, 550, 25);
        optionCRadio.setBounds(20, 220, 550, 25);
        optionDRadio.setBounds(20, 260, 550, 25);
        timeLabel.setBounds(20, 300, 200, 25);

        JLabel chapterLabel = new JLabel("章节:");
        chapterLabel.setBounds(20, 20, 80, 25);
        add(chapterLabel);

        JLabel categoryLabel = new JLabel("类别:");
        categoryLabel.setBounds(20, 60, 80, 25);
        add(categoryLabel);
    }

    private void addComponentsToFrame() {
        add(chapterComboBox);
        add(startButton);
        add(nextButton);
        add(categoryComboBox);
        add(questionLabel);
        add(optionARadio);
        add(optionBRadio);
        add(optionCRadio);
        add(optionDRadio);
        add(timeLabel);
    }

    private String[] getCategories() {
        List<String> categories = new ArrayList<>();
        try (Connection conn = Database.getConnection()) {
            String sql = "SELECT DISTINCT category FROM question";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                categories.add(rs.getString("category"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return categories.toArray(new String[0]);
    }

    private String[] getChapters() {
        List<String> chapters = new ArrayList<>();
        try (Connection conn = Database.getConnection()) {
            String sql = "SELECT DISTINCT chapter FROM question";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                chapters.add(rs.getString("chapter"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return chapters.toArray(new String[0]);
    }

    private void initializeQuestions() {
        questions = new ArrayList<>();
    }

    private void startExam() {
        currentIndex = 0;
        score = 0;
        correctAnswers = 0;
        wrongAnswers = 0;
        unanswered = 10; // 设置初始未答题目数
        timeLeft = 10 * 60; // 10分钟，单位秒
        timer = new Timer();
        timer.schedule(new TimerTask() {
            @Override
            public void run() {
                timeLeft--;
                int minutes = timeLeft / 60;
                int seconds = timeLeft % 60;
                SwingUtilities.invokeLater(() -> timeLabel.setText("剩余时间：" + String.format("%02d:%02d", minutes, seconds)));
                if (timeLeft <= 0) {
                    submitExam();
                }
            }
        }, 0, 1000); // 每秒更新一次时间
        showQuestion();
    }

    private void showQuestion() {
        if (currentIndex < questions.size()) {
            Question question = questions.get(currentIndex);
            questionLabel.setText((currentIndex + 1) + ". " + question.getQuestion());
            optionARadio.setText("A. " + question.getOptionA());
            optionBRadio.setText("B. " + question.getOptionB());
            optionCRadio.setText("C. " + question.getOptionC());
            optionDRadio.setText("D. " + question.getOptionD());
        } else {
            JOptionPane.showMessageDialog(this, "您已完成练习课程！");
            this.dispose();
        }
    }

    private void nextQuestion() {
        if (optionsGroup.getSelection() == null) {
            unanswered++;
        } else {
            String selectedAnswer = "";
            if (optionARadio.isSelected()) {
                selectedAnswer = "A";
            } else if (optionBRadio.isSelected()) {
                selectedAnswer = "B";
            } else if (optionCRadio.isSelected()) {
                selectedAnswer = "C";
            } else if (optionDRadio.isSelected()) {
                selectedAnswer = "D";
            }
            checkAnswer(selectedAnswer);
        }

        currentIndex++;
        optionsGroup.clearSelection();
        showQuestion();
    }

    private void checkAnswer(String selectedAnswer) {
        Question currentQuestion = questions.get(currentIndex);
        if (currentQuestion.getAnswer().equals(selectedAnswer)) {
            correctAnswers++;
        } else {
            wrongAnswers++;
        }
    }

    private void startPractice(String chapter) {
        try (Connection conn = Database.getConnection()) {
            String sql = "SELECT * FROM question WHERE chapter = ? ORDER BY RAND() LIMIT 10";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, chapter);
            ResultSet rs = stmt.executeQuery();

            questions.clear();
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
                questions.add(question);
            }

            if (!questions.isEmpty()) {
                startExam();
            } else {
                JOptionPane.showMessageDialog(this, "找不到符合条件的题目！");
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "获取题目失败！");
        }
    }

    private void submitExam() {
        JOptionPane.showMessageDialog(this, "考试时间到！");
        this.dispose();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                new PracticeFrame().setVisible(true);
            }
        });
    }
}
