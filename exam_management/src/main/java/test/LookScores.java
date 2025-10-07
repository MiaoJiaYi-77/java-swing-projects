package test;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class LookScores extends JFrame {
    public LookScores() {
        setTitle("查看考试成绩"); //设置窗口标题
        setSize(400, 300); //设置窗口大小
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); //设置窗口关闭行为为关闭窗口
        setLocationRelativeTo(null); //将窗口置于屏幕中央
        initComponents(); //初始化界面组件
    }

    private void initComponents() {
        JPanel panel = new JPanel();
        panel.setLayout(null); //使用空布局管理器

        JTextArea resultArea = new JTextArea();
        resultArea.setBounds(10, 10, 360, 240); //设置文本区域位置和大小
        panel.add(resultArea);

        JButton refreshButton = new JButton("刷新");
        refreshButton.setBounds(150, 260, 80, 25); //设置刷新按钮位置和大小
        panel.add(refreshButton);

        refreshButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    loadResults(resultArea); //点击刷新按钮时的事件处理
                } catch (Exception ex) {
                    ex.printStackTrace(); //输出异常信息到控制台，便于调试
                }
            }
        });

        getContentPane().add(panel); //将面板添加到窗口内容面板中
        loadResults(resultArea); //初始化时加载考试结果
    }

    //加载考试结果并显示在文本区域中
    private void loadResults(JTextArea resultArea) {
        try {
            Connection connection = DatabaseConnection.getConnection(); //获取数据库连接
            String sql = "SELECT u.username, r.score FROM results r JOIN users u ON r.user_id = u.id"; //SQL查询语句，获取学生用户名和得分
            PreparedStatement statement = connection.prepareStatement(sql);
            ResultSet resultSet = statement.executeQuery();

            StringBuilder results = new StringBuilder();
            while (resultSet.next()) {
                String username = resultSet.getString("username");
                int score = resultSet.getInt("score");
                results.append("学生").append(username).append("的得分为").append(score).append("\n");
            }
            resultArea.setText(results.toString()); //讲查询结果设置到文本区域中

        } catch (SQLException e) {
            e.printStackTrace(); //输出SQL异常信息到控制台
        }
    }

}
