package test;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;

public class StudentTest extends JFrame {
    private String username;
    private ArrayList<Question> questions;
    private ArrayList<JRadioButton> options;
    private ButtonGroup group;
    private int currentQuestionIndex;
    private int score;
    private JLabel questionLabel; //显示问题文本的标签
    private JLabel questionNumberLabel; //显示当前题号的标签
    private JButton submitButton; //提交按钮

    public StudentTest(String username) {
        this.username = username;
        this.questions = new ArrayList<>();
        this.options = new ArrayList<>();
        this.group = new ButtonGroup();
        this.currentQuestionIndex = 0;
        this.score = 0;

        setTitle("考试页面"); //设置窗口标题
        setSize(400, 350); //设置窗口大小
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); //设置窗口关闭行为为关闭窗口
        setLocationRelativeTo(null); //将窗口置于屏幕中央
        initComponents(); //初始化界面组件
        loadQuestions(); //加载考试题目
        showQuestion(); //显示第一题
    }

    private void initComponents() {
        JPanel panel = new JPanel();
        panel.setLayout(null); //使用空布局管理器

        questionLabel = new JLabel("问题:");
        questionLabel.setBounds(10, 20, 380, 25); //设置问题文本标签位置和大小
        panel.add(questionLabel);

        questionNumberLabel = new JLabel("当前题号: 1");
        questionNumberLabel.setBounds(10, 50, 100, 25); //设置题号标签位置和大小
        panel.add(questionNumberLabel);

        for (int i = 0; i < 4; i++) {
            JRadioButton option = new JRadioButton();
            option.setBounds(10, 80 + i * 30, 380, 25); //设置选项按钮位置和大小
            group.add(option);
            options.add(option);
            panel.add(option);
        }

        JButton nextButton = new JButton("下一个");
        nextButton.setBounds(150, 260, 80, 25); //设置下一个按钮位置和大小
        panel.add(nextButton);
        nextButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    nextQuestion(); //调用nextQuestion()方法
                } catch (Exception ex) {
                    ex.printStackTrace(); //输出异常信息到控制台，便于调试
                }
            }
        });

        submitButton = new JButton("交卷");
        submitButton.setBounds(260, 260, 80, 25); //设置提交按钮位置和大小
        panel.add(submitButton);
        submitButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                submitResults(); //点击提交按钮时的事件处理
            }
        });

        getContentPane().add(panel); //将面板添加到窗口内容面板中
    }

    //加载考试题目的方法
    private void loadQuestions() {
        try {
            Connection connection = DatabaseConnection.getConnection(); //获取数据库连接
            String sql = "SELECT * FROM questions ORDER BY RAND() LIMIT 10"; //SQL查询语句，随机选取10道题目
            PreparedStatement statement = connection.prepareStatement(sql);
            ResultSet resultSet = statement.executeQuery();

            while (resultSet.next()) {
                int id = resultSet.getInt("id");
                String questionText = resultSet.getString("question_text");
                String correctAnswer = resultSet.getString("correct_answer");
                String optionA = resultSet.getString("option_a");
                String optionB = resultSet.getString("option_b");
                String optionC = resultSet.getString("option_c");
                String optionD = resultSet.getString("option_d");
                questions.add(new Question(id, questionText, correctAnswer, optionA, optionB, optionC, optionD));
            }

        } catch (SQLException e) {
            e.printStackTrace(); //输出SQL异常信息到控制台
        }
    }

    //显示当前题目
    private void showQuestion() {
        if (currentQuestionIndex < questions.size()) {
            Question currentQuestion = questions.get(currentQuestionIndex);
            questionLabel.setText(currentQuestion.getQuestionText()); //设置问题文本
            questionNumberLabel.setText("当前为第" + (currentQuestionIndex + 1) + "题"); //设置当前题号文本

            ArrayList<String> answers = new ArrayList<>();
            answers.add(currentQuestion.getOptionA());
            answers.add(currentQuestion.getOptionB());
            answers.add(currentQuestion.getOptionC());
            answers.add(currentQuestion.getOptionD());
            Collections.shuffle(answers); //将选项随机排序

            for (int i = 0; i < options.size(); i++) {
                options.get(i).setText(answers.get(i)); //设置选项按钮文本
            }
        } else {
            submitResults(); //如果题目已经答完，提交结果
        }
    }

    // 处理下一个题目
    private void nextQuestion() {
        if (currentQuestionIndex < questions.size()) {
            for (JRadioButton option : options) {
                if (option.isSelected() && option.getText().equals(questions.get(currentQuestionIndex).getCorrectAnswer())) {
                    score += 10; //如果选择正确，加10分
                }
            }
            currentQuestionIndex++; //当前题号加1
            group.clearSelection(); //清除选项按钮的选择状态
            showQuestion(); //显示下一题
        } else {
            submitResults(); //如果题目已经答完，提交结果
        }
    }

    //提交考试结果
    private void submitResults() {
        try {
            Connection connection = DatabaseConnection.getConnection(); //获取数据库连接
            String sql = "INSERT INTO results (user_id, score) VALUES ((SELECT id FROM users WHERE username = ?), ?)";
            PreparedStatement statement = connection.prepareStatement(sql);
            statement.setString(1, username); //设置用户名参数
            statement.setInt(2, score); //设置分数参数
            statement.executeUpdate(); //执行更新操作

            JOptionPane.showMessageDialog(this, "考试结束! 您的得分为: " + score + " 分"); // 弹出得分信息对话框
            this.dispose(); //关闭考试页面窗口
        } catch (SQLException e) {
            e.printStackTrace(); //输出SQL异常信息到控制台
        }
    }
}
