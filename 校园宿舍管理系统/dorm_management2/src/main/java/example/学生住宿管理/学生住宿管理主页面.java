package example.学生住宿管理;
import example.管理员登陆.主界面;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class 学生住宿管理主页面 extends JFrame {
    public static void main(String[] args) {
        new 学生住宿管理主页面().setVisible(true);
    }
    private JPanel mainPanel;
    private JButton assignRoomButton;
    private JButton changeRoomButton;
    private JButton deleteRoomButton;
    private JTextArea assignedRoomsTextArea;
    private JButton returnButton;
    private JButton reButton;
    private StudentRoomDatabase studentRoomDatabase;

    public 学生住宿管理主页面() {
        setTitle("学生宿舍管理系统");
        setSize(500, 350);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        mainPanel = new JPanel();
        setContentPane(mainPanel);
        mainPanel.setLayout(new BorderLayout());

        JPanel buttonPanel = new JPanel(new FlowLayout());
        reButton=new JButton("刷新");
        assignRoomButton = new JButton("分配宿舍给学生");
        changeRoomButton = new JButton("调换学生宿舍");
        deleteRoomButton = new JButton("删除学生住宿信息");
        returnButton = new JButton("返回主页面");

        buttonPanel.add(reButton);
        buttonPanel.add(assignRoomButton);
        buttonPanel.add(changeRoomButton);
        buttonPanel.add(deleteRoomButton);
        buttonPanel.add(returnButton);

        mainPanel.add(buttonPanel, BorderLayout.NORTH);

        assignedRoomsTextArea = new JTextArea();
        assignedRoomsTextArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(assignedRoomsTextArea);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        reButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
                new 学生住宿管理主页面().setVisible(true);
            }
        });

        returnButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
                new 主界面().setVisible(true);
            }
        });
        assignRoomButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // 实现分配宿舍给学生的操作
                String studentIdStr = JOptionPane.showInputDialog("请输入学生ID：");
                String roomIdStr = JOptionPane.showInputDialog("请输入宿舍ID：");
                if (studentIdStr != null && roomIdStr != null) {
                    int studentId = Integer.parseInt(studentIdStr);
                    int roomId = Integer.parseInt(roomIdStr);
                    StudentRoomDatabase studentRoomDAO = new StudentRoomDatabase();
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
                    StudentRoomDatabase studentRoomDAO = new StudentRoomDatabase();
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
                    StudentRoomDatabase studentRoomDAO = new StudentRoomDatabase();
                    if (studentRoomDAO.deleteStudentRoom(studentId)) {
                        JOptionPane.showMessageDialog(null, "成功删除学生住宿信息。");
                    } else {
                        JOptionPane.showMessageDialog(null, "删除学生住宿信息失败。");
                    }
                }
            }
        });
        studentRoomDatabase = new StudentRoomDatabase();
        updateAssignedRoomsTextArea();
        setVisible(true);
    }

    // 更新显示的已分配宿舍信息
    private void updateAssignedRoomsTextArea() {
        List<StudentRoom> studentRooms = studentRoomDatabase.getAllStudentRooms();
        if (studentRooms.isEmpty()) {
            assignedRoomsTextArea.setText("没有分配的宿舍信息。");
        } else {
            StringBuilder sb = new StringBuilder();
            for (StudentRoom studentRoom : studentRooms) {
                sb.append("学生ID: ").append(studentRoom.getStudentId())
                        .append(", 宿舍ID: ").append(studentRoom.getRoomId()).append("\n");
            }
            assignedRoomsTextArea.setText(sb.toString());
        }
    }
}
