package com.example;

import com.absencemanagement.AbsenceRecordManagement;
import com.adminmanagement.AdminManagement;
import com.buildInfomanagement.BuildInfoManagement;
import com.roominformanagement.RoomInfoManagement;
import com.stuinfomanagement.StuInfoManagement;
import com.sturoommanagement.StudentRoomManagement;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class MainJFrame extends JFrame implements ActionListener {
    JTabbedPane jTabbedPane = new JTabbedPane();
    //宿舍管理员管理 学生信息管理 宿舍楼信息管理 宿舍信息管理
    //学生住宿管理 学生缺寝管理 系统退出
    JButton adminManagement = new JButton();//创建宿舍管理员管理按钮
    JButton stuInfoManagement = new JButton();//创建学生信息管理按钮
    JButton buildInfoManagement = new JButton();//创建宿舍楼信息管理按钮
    JButton dormitoryInfoManagement = new JButton();//创建宿舍信息管理按钮
    JButton stuAccommodationManagement = new JButton();//创建学生住宿管理按钮
    JButton stuLackManagement = new JButton();//创建学生缺寝管理按钮
    JButton exitManagement = new JButton();//创建系统退出按钮

    public MainJFrame() {
        super("主页面");
        //初始化界面
        initJFrame();
        //初始化标签
        initLabel();
        //创建组件
        initButton();
        this.setVisible(true);
    }

    public void initJFrame() {
        //设置桌面的高
        this.setSize(500, 300);
        //设置界面居中
        this.setLocationRelativeTo(null);
        //设置关闭模式
        this.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        this.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 10));
    }

    public void initLabel() {
        JLabel titleLabel = new JLabel("校园宿舍管理系统");
        titleLabel.setFont(new Font("华文行楷", Font.PLAIN, 40));//设置字体大小
        this.getContentPane().add(titleLabel);
    }

    public void initButton() {
        buildInfoManagement.setText("宿舍楼信息管理");
        buildInfoManagement.setFont(new Font("华文新魏", Font.PLAIN, 25));
        buildInfoManagement.setBorderPainted(true);//组件是否设置边框
        this.getContentPane().add(buildInfoManagement);
        buildInfoManagement.addActionListener(this);

        adminManagement.setText("宿舍管理员管理");
        adminManagement.setFont(new Font("华文新魏", Font.PLAIN, 25));
        adminManagement.setBorderPainted(true);//组件是否设置边框
        this.getContentPane().add(adminManagement);
        adminManagement.addActionListener(this);

        dormitoryInfoManagement.setText("宿舍信息管理");
        dormitoryInfoManagement.setFont(new Font("华文新魏", Font.PLAIN, 25));
        dormitoryInfoManagement.setBorderPainted(true);//组件是否设置边框
        this.getContentPane().add(dormitoryInfoManagement);
        dormitoryInfoManagement.addActionListener(this);


        stuInfoManagement.setText("学生信息管理");
        stuInfoManagement.setFont(new Font("华文新魏", Font.PLAIN, 25));
        stuInfoManagement.setBorderPainted(true);//组件是否设置边框
        this.getContentPane().add(stuInfoManagement);
        stuInfoManagement.addActionListener(this);

        stuAccommodationManagement.setText("学生住宿管理");
        stuAccommodationManagement.setFont(new Font("华文新魏", Font.PLAIN, 25));
        stuAccommodationManagement.setBorderPainted(true);//组件是否设置边框
        this.getContentPane().add(stuAccommodationManagement);
        stuAccommodationManagement.addActionListener(this);

        stuLackManagement.setText("学生缺寝管理");
        stuLackManagement.setFont(new Font("华文新魏", Font.PLAIN, 25));
        stuLackManagement.setBorderPainted(true);//组件是否设置边框
        this.getContentPane().add(stuLackManagement);
        stuLackManagement.addActionListener(this);

        exitManagement.setText("退出系统");
        exitManagement.setFont(new Font("华文新魏", Font.PLAIN, 25));
        exitManagement.setBorderPainted(true);//组件是否设置边框
        this.getContentPane().add(exitManagement);
        exitManagement.addActionListener(this);
    }

    public static void main(String[] args) {
        new MainJFrame();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();
        if (source == adminManagement) {
            //打开宿舍管理员管理界面
            AdminManagement adminManagement1 = new AdminManagement();
            adminManagement1.setVisible(true);
            //关闭该界面
            dispose();
        } else if (source == stuInfoManagement) {
            //打开学生信息管理界面
            StuInfoManagement stuInfoManagement1 = new StuInfoManagement();
            stuInfoManagement1.setVisible(true);
            //关闭该界面
            dispose();
        } else if (source == buildInfoManagement) {
            //打开宿舍楼信息管理界面
            BuildInfoManagement buildInfoManagement1 = new BuildInfoManagement();
            buildInfoManagement1.setVisible(true);
            dispose();

        } else if (source == dormitoryInfoManagement) {
            //宿舍信息管理
            RoomInfoManagement roomInfoManagement = new RoomInfoManagement();
            roomInfoManagement.setVisible(true);
            dispose();
        } else if (source == stuAccommodationManagement) {
            //学生住宿管理
            StudentRoomManagement studentRoomManagement = new StudentRoomManagement();
            studentRoomManagement.setVisible(true);
            dispose();
        } else if (source == stuLackManagement) {
            //学生缺寝管理
            AbsenceRecordManagement absenceRecordManagement = new AbsenceRecordManagement();
            absenceRecordManagement.setVisible(true);
        } else if (source == exitManagement) {
            //系统退出
            System.exit(0);
        }

    }
}
