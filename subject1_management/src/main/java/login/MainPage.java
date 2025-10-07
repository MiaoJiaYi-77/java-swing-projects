package login;
import management.QuestionBankFrame;
import test.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class MainPage extends JFrame implements ActionListener {
    JButton tkEntry = new JButton("题库管理");
    JButton ksEntry = new JButton("模拟考试");
    JButton cjEntry = new JButton("历史成绩");
    JButton zxEntry = new JButton("专项练习");
    JButton zjEntry = new JButton("章节练习");
    JButton ycEntry = new JButton("易错练习");
    JButton Entry = new JButton("错题本");
    JButton exEntry=new JButton("退出");

    public MainPage() {
        super("主页面");
        // 创建组件
        initButton();
        // 设置窗体大小
        setSize(550, 400);
        // 设置界面居中
        setLocationRelativeTo(null);
        // 设置关闭模式
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        // 使用绝对布局
        setLayout(null);
        setVisible(true);
    }

    public void initButton() {
        addButton(tkEntry, 50, 50, 200, 50);
        addButton(ksEntry, 300, 50, 200, 50);
        addButton(cjEntry, 50, 120, 200, 50);
        addButton(zxEntry, 300, 120, 200, 50);
        addButton(zjEntry, 50, 190, 200, 50);
        addButton(ycEntry, 300, 190, 200, 50);
        addButton(Entry, 50, 260, 200, 50);
        addButton(exEntry, 300, 260, 200, 50);
    }

    private void addButton(JButton button, int x, int y, int width, int height) {
        this.getContentPane().add(button);
        button.setBounds(x, y, width, height);
        button.setForeground(new Color(0x000DFF));
        button.setFont(new Font("宋体", Font.PLAIN, 25));
        button.setBorderPainted(true);
        button.addActionListener(this);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == tkEntry) {
            new QuestionBankFrame().setVisible(true);
        } else if (e.getSource() == ksEntry) {
            new MockExamFrame().setVisible(true);
        } else if (e.getSource() == cjEntry) {
            new ExamHistory().setVisible(true);
        } else if (e.getSource() == zxEntry) {
            new CategoryPracticeFrame().setVisible(true);
        } else if (e.getSource() == zjEntry) {
            new PracticeFrame().setVisible(true);
        } else if (e.getSource() == ycEntry) {
            new MistakePractice().setVisible(true);
        } else if (e.getSource() == Entry) {
            new WrongQuestionList().setVisible(true);
        }
        else if (e.getSource() == exEntry) {
            System.exit(0);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(MainPage::new);
    }
}
