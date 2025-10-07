package test;

import database.Database;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MistakePractice extends JFrame {
    private JButton startButton;
    private List<Question> questions;
    private int currentIndex;
    private JLabel questionLabel;
    private JRadioButton optionARadio;
    private JRadioButton optionBRadio;
    private JRadioButton optionCRadio;
    private JRadioButton optionDRadio;
    private ButtonGroup optionsGroup;
    private JButton nextButton;
    private JButton submitButton;

    public MistakePractice() {
        setTitle("易错题练习");
        setSize(600, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        initializeComponents();
        initializeQuestions();

        setVisible(true);
    }

    private void initializeComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel questionPanel = new JPanel(new GridLayout(5, 1));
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
        nextButton = new JButton("下一题");
        submitButton = new JButton("提交练习");

        questionPanel.add(questionLabel);
        questionPanel.add(optionARadio);
        questionPanel.add(optionBRadio);
        questionPanel.add(optionCRadio);
        questionPanel.add(optionDRadio);

        mainPanel.add(questionPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.add(nextButton);
        buttonPanel.add(submitButton);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel, BorderLayout.CENTER);

        startButton = new JButton("开始练习");
        startButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                startPractice();
            }
        });

        add(startButton, BorderLayout.NORTH);

        nextButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                currentIndex++;
                if (currentIndex < questions.size()) {
                    showQuestion();
                } else {
                    JOptionPane.showMessageDialog(MistakePractice.this, "你已完成练习！");
                    nextButton.setEnabled(false);
                    submitButton.setEnabled(true);
                }
            }
        });

        submitButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                submitExam();
            }
        });
    }

    private void initializeQuestions() {
        questions = new ArrayList<>();
    }

    private void startPractice() {
        try (Connection conn = Database.getConnection()) {
            String sql = "SELECT * FROM wrong_questions ORDER BY RAND() LIMIT 10";
            PreparedStatement stmt = conn.prepareStatement(sql);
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
                currentIndex = 0;
                showQuestion();
                startButton.setEnabled(false);
                nextButton.setEnabled(true);
                submitButton.setEnabled(false);
            } else {
                JOptionPane.showMessageDialog(this, "找不到符合条件的易错题目！");
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "获取题目失败：" + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showQuestion() {
        Question question = questions.get(currentIndex);
        questionLabel.setText((currentIndex + 1) + ". " + question.getQuestion());
        optionARadio.setText("A. " + question.getOptionA());
        optionBRadio.setText("B. " + question.getOptionB());
        optionCRadio.setText("C. " + question.getOptionC());
        optionDRadio.setText("D. " + question.getOptionD());
        optionsGroup.clearSelection();
    }

    private void submitExam() {
        JOptionPane.showMessageDialog(this, "提交练习结果！");
        dispose();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new MistakePractice();
            }
        });
    }
}
