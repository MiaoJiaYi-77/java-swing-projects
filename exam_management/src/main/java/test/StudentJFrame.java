package test;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

//学生主页面的JFrame类
class StudentJFrame extends JFrame {
    //构造函数，接收用户名作为参数
    public StudentJFrame(String username) {
        //设置窗口标题
        setTitle("学生主页面");
        //设置窗口大小
        setSize(450, 200);
        //设置默认关闭操作
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        //窗口居中显示
        setLocationRelativeTo(null);

        //创建 JPanel 并设置布局为空（绝对布局）
        JPanel panel = new JPanel();
        panel.setLayout(null);

        //创建欢迎标签并设置其位置
        JLabel welcomeLabel = new JLabel("欢迎考生" + username + "进入考试系统，请点击下方按钮开始考试");
        welcomeLabel.setBounds(25, 30, 400, 50);
        //设置欢迎标签的字体样式
        welcomeLabel.setFont(new Font("宋体", Font.BOLD, 14));
        panel.add(welcomeLabel);

        //创建“开始考试”按钮并设置其位置
        JButton startExamButton = new JButton("开始考试");
        startExamButton.setBounds(170, 100, 100, 25);
        //设置按钮的字体样式
        startExamButton.setFont(new Font("宋体", Font.BOLD, 14));
        panel.add(startExamButton);

        //为“开始考试”按钮添加事件监听器
        startExamButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                //创建新的StudentTest窗口,并将其设为可见
                new StudentTest(username).setVisible(true);
            }
        });

        //将JPanel添加到JFrame的内容窗格
        getContentPane().add(panel);
    }
}
