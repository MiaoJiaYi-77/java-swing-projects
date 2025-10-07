package example.管理员登陆;

import example.学生缺寝管理.学生缺寝管理主页面;
import example.宿舍管理员管理.管理员信息主页面;
import example.宿舍楼信息管理.宿舍楼信息主页面;
import example.宿舍信息管理.宿舍信息管理主页面;
import example.学生信息管理.学生信息管理主页面;
import example.学生住宿管理.学生住宿管理主页面;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class 主界面 extends JFrame {

    public 主界面() {
        super("校园宿舍管理系统");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(500, 300);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new FlowLayout(FlowLayout.CENTER));
        JLabel titleLabel = new JLabel("校园宿舍管理系统");
        titleLabel.setFont(new Font("宋体", Font.BOLD, 24));
        titlePanel.add(titleLabel);

        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new GridLayout(3, 2, 10, 10));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JButton adminManagement = createButton("宿舍管理员管理", new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new 管理员信息主页面().setVisible(true);
                dispose();
            }
        });
        buttonPanel.add(adminManagement);

        JButton stuInfoManagement = createButton("学生信息管理", new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new 学生信息管理主页面().setVisible(true);
                dispose();
            }
        });
        buttonPanel.add(stuInfoManagement);

        JButton buildInfoManagement = createButton("宿舍楼信息管理", new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new 宿舍楼信息主页面().setVisible(true);
                dispose();
            }
        });
        buttonPanel.add(buildInfoManagement);

        JButton dormitoryInfoManagement = createButton("宿舍信息管理", new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new 宿舍信息管理主页面().setVisible(true);
                dispose();
            }
        });
        buttonPanel.add(dormitoryInfoManagement);

        JButton stuAccommodationManagement = createButton("学生住宿管理", new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new 学生住宿管理主页面().setVisible(true);
                dispose();
            }
        });
        buttonPanel.add(stuAccommodationManagement);

        JButton stuLackManagement = createButton("学生缺寝管理", new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new 学生缺寝管理主页面().setVisible(true);
                dispose();
            }
        });
        buttonPanel.add(stuLackManagement);


        add(titlePanel, BorderLayout.NORTH);
        add(buttonPanel, BorderLayout.CENTER);

        pack();
        setVisible(true);
    }

    // 创建按钮的方法
    private JButton createButton(String text, ActionListener actionListener) {
        JButton button = new JButton(text);
        button.setFont(new Font("宋体", Font.PLAIN, 20));
        button.setBackground(new Color(0x00FDA4));
        button.setBorderPainted(true);
        button.addActionListener(actionListener);
        return button;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new 主界面();
            }
        });
    }
}
