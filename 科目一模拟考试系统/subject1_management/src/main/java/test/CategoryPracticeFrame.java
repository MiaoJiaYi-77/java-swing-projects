package test;

import database.Database;
import login.MainPage;

import javax.swing.*;
import java.awt.event.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

public class CategoryPracticeFrame extends JFrame {
    private JTextField categoryField;
    private JButton startButton,returnButton;
    private List<Question> questions;
    private int currentIndex;
    private int timeLeft;
    private Timer timer;
    private JLabel questionLabel;
    private JRadioButton optionARadio;
    private JRadioButton optionBRadio;
    private JRadioButton optionCRadio;
    private JRadioButton optionDRadio;
    private ButtonGroup optionsGroup;
    private JLabel timeLabel;
    private JButton nextButton;

    public CategoryPracticeFrame() {
        setTitle("专项练习");
        setSize(600, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(null);

        categoryField = new JTextField();
        startButton = new JButton("开始练习");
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
        nextButton = new JButton("下一题");
        returnButton=new JButton("返回主页面");

        setComponentBounds();


        addComponentsToFrame();

        returnButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                new MainPage().setVisible(true);
                dispose();
            }
        });
        startButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                startPractice(categoryField.getText());
            }
        });

        nextButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                currentIndex++;
                showQuestion();
            }
        });

        initializeQuestions();
    }

    private void setComponentBounds() {
        int labelWidth = 80;
        int fieldWidth = 200;
        int buttonWidth = 100;
        int height = 25;

        addComponent(new JLabel("类别:"), 20, 20, labelWidth, height);
        categoryField.setBounds(100, 20, fieldWidth, height);

        startButton.setBounds(320, 20, buttonWidth, height);
        questionLabel.setBounds(20, 60, 560, height);

        optionARadio.setBounds(20, 100, 560, height);
        optionBRadio.setBounds(20, 130, 560, height);
        optionCRadio.setBounds(20, 160, 560, height);
        optionDRadio.setBounds(20, 190, 560, height);

        timeLabel.setBounds(20, 230, 200, height);
        nextButton.setBounds(460, 230, buttonWidth, height);
        returnButton.setBounds(460,280,buttonWidth,height);
    }

    private void addComponentsToFrame() {
        add(categoryField);
        add(startButton);
        add(questionLabel);
        add(optionARadio);
        add(optionBRadio);
        add(optionCRadio);
        add(optionDRadio);
        add(timeLabel);
        add(nextButton);
        add(returnButton);
    }

    private void addComponent(JComponent component, int x, int y, int width, int height) {
        component.setBounds(x, y, width, height);
        add(component);
    }

    private void initializeQuestions() {
        questions = new ArrayList<>();
    }

    private void startPractice(String category) {
        try (Connection conn = Database.getConnection()) {
            String sql = "SELECT * FROM question WHERE category = ? ORDER BY RAND() LIMIT 10";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, category);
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

    private void startExam() {
        currentIndex = 0;
        timeLeft = 10 * 60;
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
        }, 0, 1000);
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
            JOptionPane.showMessageDialog(this, "你已完成练习！");
            timer.cancel();
            this.dispose();
        }
    }

    private void submitExam() {
        JOptionPane.showMessageDialog(this, "考试时间到！");
        this.dispose();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                new CategoryPracticeFrame().setVisible(true);
            }
        });
    }
}
