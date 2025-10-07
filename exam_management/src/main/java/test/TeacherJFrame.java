package test;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class TeacherJFrame extends JFrame {
    public TeacherJFrame(String username) {
        setTitle("教师主页面");
        setSize(450, 300); //设置窗口大小
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); //设置窗口关闭行为
        setLocationRelativeTo(null); //将窗口置于屏幕中央
        initComponents(username); //初始化界面组件
    }

    private void initComponents(String username) {
        JPanel panel = new JPanel();
        panel.setLayout(null); //使用空布局管理器

        JLabel welcomeLabel = new JLabel("欢迎" + username + "老师进入考试系统，请点击下方按钮查看学生成绩");
        welcomeLabel.setBounds(25, 30, 400, 50); //设置组件位置和大小
        //设置欢迎标签的字体样式
        welcomeLabel.setFont(new Font("宋体", Font.BOLD, 14));
        panel.add(welcomeLabel); //将组件添加到面板上

        JButton viewGradesButton = new JButton("查看成绩");
        viewGradesButton.setBounds(150, 150, 100, 25); //设置按钮位置和大小
        viewGradesButton.setFont(new Font("宋体", Font.BOLD, 14));
        panel.add(viewGradesButton); //将按钮添加到面板上

        //查看成绩按钮的事件监听器
        viewGradesButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                //打开查看成绩页面
                new LookScores().setVisible(true);
            }
        });

        getContentPane().add(panel); //将面板添加到窗口内容面板中
    }

}
