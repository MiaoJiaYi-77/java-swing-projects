package com.sturoommanagement;

import com.example.MainJFrame;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class StudentRoomManagement extends JFrame {
    private JPanel mainPanel;
    private JButton assignRoomButton;
    private JButton changeRoomButton;
    private JButton deleteRoomButton;
    private JButton viewAssignedRoomsButton;
    private JButton returnButton;

    public StudentRoomManagement() {
        setTitle("学生宿舍管理系统");
        setSize(400, 350);
        // 设置界面居中
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        mainPanel = new JPanel();
        setContentPane(mainPanel);
        mainPanel.setLayout(null);

        assignRoomButton = new JButton("分配宿舍给学生");
        assignRoomButton.setBounds(50, 50, 300, 30);
        mainPanel.add(assignRoomButton);

        changeRoomButton = new JButton("调换学生宿舍");
        changeRoomButton.setBounds(50, 90, 300, 30);
        mainPanel.add(changeRoomButton);

        deleteRoomButton = new JButton("删除学生住宿信息");
        deleteRoomButton.setBounds(50, 130, 300, 30);
        mainPanel.add(deleteRoomButton);

        viewAssignedRoomsButton = new JButton("查看分配好的宿舍");
        viewAssignedRoomsButton.setBounds(50, 170, 300, 30);
        mainPanel.add(viewAssignedRoomsButton);

        returnButton = new JButton("返回主页面");
        returnButton.setBounds(50, 210, 300, 30);
        mainPanel.add(returnButton);

        assignRoomButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // 实现分配宿舍给学生的操作
                String studentIdStr = JOptionPane.showInputDialog("请输入学生ID：");
                String roomIdStr = JOptionPane.showInputDialog("请输入宿舍ID：");
                if (studentIdStr != null && roomIdStr != null) {
                    int studentId = Integer.parseInt(studentIdStr);
                    int roomId = Integer.parseInt(roomIdStr);
                    StudentRoomDAO studentRoomDAO = new StudentRoomDAO();
                    if (studentRoomDAO.assignRoomToStudent(studentId, roomId)) {
                        JOptionPane.showMessageDialog(null, "成功为学生分配宿舍。");
                    } else {
                        JOptionPane.showMessageDialog(null, "分配宿舍失败。");
                    }
                }
            }
        });

        changeRoomButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // 实现调换学生宿舍的操作
                String studentIdStr = JOptionPane.showInputDialog("请输入学生ID：");
                String newRoomIdStr = JOptionPane.showInputDialog("请输入新宿舍ID：");
                if (studentIdStr != null && newRoomIdStr != null) {
                    int studentId = Integer.parseInt(studentIdStr);
                    int newRoomId = Integer.parseInt(newRoomIdStr);
                    StudentRoomDAO studentRoomDAO = new StudentRoomDAO();
                    if (studentRoomDAO.changeStudentRoom(studentId, newRoomId)) {
                        JOptionPane.showMessageDialog(null, "成功调换学生宿舍。");
                    } else {
                        JOptionPane.showMessageDialog(null, "调换宿舍失败。");
                    }
                }
            }
        });

        deleteRoomButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // 实现删除学生住宿信息的操作
                String studentIdStr = JOptionPane.showInputDialog("请输入学生ID：");
                if (studentIdStr != null) {
                    int studentId = Integer.parseInt(studentIdStr);
                    StudentRoomDAO studentRoomDAO = new StudentRoomDAO();
                    if (studentRoomDAO.deleteStudentRoom(studentId)) {
                        JOptionPane.showMessageDialog(null, "成功删除学生住宿信息。");
                    } else {
                        JOptionPane.showMessageDialog(null, "删除学生住宿信息失败。");
                    }
                }
            }
        });

        viewAssignedRoomsButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // 实现查看分配好的宿舍的操作
                StudentRoomDAO studentRoomDAO = new StudentRoomDAO();
                List<StudentRoom> studentRooms = studentRoomDAO.getAllStudentRooms();
                if (studentRooms.isEmpty()) {
                    JOptionPane.showMessageDialog(null, "没有分配的宿舍信息。");
                } else {
                    StringBuilder sb = new StringBuilder();
                    for (StudentRoom studentRoom : studentRooms) {
                        sb.append("学生ID: ").append(studentRoom.getStudentId())
                                .append(", 宿舍ID: ").append(studentRoom.getRoomId()).append("\n");
                    }
                    JTextArea textArea = new JTextArea(sb.toString());
                    JScrollPane scrollPane = new JScrollPane(textArea);
                    scrollPane.setPreferredSize(new Dimension(350, 200));
                    JOptionPane.showMessageDialog(null, scrollPane, "分配的宿舍信息", JOptionPane.INFORMATION_MESSAGE);
                }
            }
        });

        returnButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // 关闭当前窗口
                dispose();
                // 打开主页面
                new MainJFrame().setVisible(true);
            }
        });
    }

}
