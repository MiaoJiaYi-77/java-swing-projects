package log;

import Dormitory.DormitoryFrame;
import absence.AbsenceFrame;
import accommodation.AccomodationFrame;
import admin.AdminFrame;
import room.RoomFrame;
import student.StudentFrame;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class MainFrame extends JFrame {

    public MainFrame() {
        setTitle("校园宿舍管理系统");
        setSize(400, 300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(3, 2, 10, 10));

        JButton adminButton = new JButton("宿舍管理员管理");
        JButton studentInfoButton = new JButton("学生信息管理");
        JButton buildingInfoButton = new JButton("宿舍楼信息管理");
        JButton dormInfoButton = new JButton("宿舍信息管理");
        JButton studentAccommodationButton = new JButton("学生住宿管理");
        JButton studentAbsenceButton = new JButton("学生缺寝管理");

        // 设置按钮字体和颜色
        Font font = new Font("宋体", Font.PLAIN, 16);
        adminButton.setFont(font);
        studentInfoButton.setFont(font);
        buildingInfoButton.setFont(font);
        dormInfoButton.setFont(font);
        studentAccommodationButton.setFont(font);
        studentAbsenceButton.setFont(font);

        Color buttonColor = new Color(70, 130, 180); // 按钮背景颜色
        adminButton.setBackground(buttonColor);
        studentInfoButton.setBackground(buttonColor);
        buildingInfoButton.setBackground(buttonColor);
        dormInfoButton.setBackground(buttonColor);
        studentAccommodationButton.setBackground(buttonColor);
        studentAbsenceButton.setBackground(buttonColor);

        adminButton.setForeground(Color.WHITE); // 按钮文字颜色
        studentInfoButton.setForeground(Color.WHITE);
        buildingInfoButton.setForeground(Color.WHITE);
        dormInfoButton.setForeground(Color.WHITE);
        studentAccommodationButton.setForeground(Color.WHITE);
        studentAbsenceButton.setForeground(Color.WHITE);

        adminButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new AdminFrame().setVisible(true);
            }
        });

        studentInfoButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new StudentFrame().setVisible(true);
            }
        });

        buildingInfoButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new DormitoryFrame().setVisible(true);
            }
        });

        dormInfoButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new RoomFrame().setVisible(true);
            }
        });

        studentAccommodationButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new AccomodationFrame().setVisible(true);
            }
        });

        studentAbsenceButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new AbsenceFrame().setVisible(true);
            }
        });

        panel.add(adminButton);
        panel.add(studentInfoButton);
        panel.add(buildingInfoButton);
        panel.add(dormInfoButton);
        panel.add(studentAccommodationButton);
        panel.add(studentAbsenceButton);

        add(panel);

        setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new MainFrame();
            }
        });
    }
}
