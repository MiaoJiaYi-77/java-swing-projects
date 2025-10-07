package accommodation;

import log.MainFrame;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class AccomodationFrame extends JFrame {
    public static void main(String[] args) {
        new AccomodationFrame().setVisible(true);
    }

    private JPanel mainPanel;
    private JButton assignRoomButton;
    private JButton changeRoomButton;
    private JButton deleteRoomButton;
    private JTextArea assignedRoomsTextArea;
    private JButton returnButton;
    private JButton reButton;
    private AccommodationDatabase studentAccommodationDatabase;

    public AccomodationFrame() {
        setTitle("学生宿舍管理系统");
        setSize(500, 350);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        mainPanel = new JPanel(new BorderLayout(10, 10));
        setContentPane(mainPanel);


        JLabel titleLabel = new JLabel("学生住宿信息", JLabel.CENTER);
        titleLabel.setFont(new Font("宋体", Font.BOLD, 25));
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        assignedRoomsTextArea = new JTextArea();
        assignedRoomsTextArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(assignedRoomsTextArea);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new GridLayout(2, 3, 10, 10));
        reButton = new JButton("刷新");
        assignRoomButton = new JButton("分配");
        changeRoomButton = new JButton("调换");
        deleteRoomButton = new JButton("删除");
        returnButton = new JButton("返回");

        buttonPanel.add(reButton);
        buttonPanel.add(assignRoomButton);
        buttonPanel.add(changeRoomButton);
        buttonPanel.add(deleteRoomButton);
        buttonPanel.add(returnButton);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        reButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
                new AccomodationFrame().setVisible(true);
            }
        });

        returnButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
                new MainFrame().setVisible(true);
            }
        });

        assignRoomButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String studentIdStr = JOptionPane.showInputDialog("请输入学生ID：");
                String roomIdStr = JOptionPane.showInputDialog("请输入宿舍ID：");
                if (studentIdStr != null && roomIdStr != null) {
                    int studentId = Integer.parseInt(studentIdStr);
                    int roomId = Integer.parseInt(roomIdStr);
                    AccommodationDatabase studentRoomDAO = new AccommodationDatabase();
                    if (studentRoomDAO.assignRoomToStudent(studentId, roomId)) {
                        JOptionPane.showMessageDialog(null, "成功为学生分配宿舍。");
                        updateAssignedRoomsTextArea();
                    } else {
                        JOptionPane.showMessageDialog(null, "分配宿舍失败。");
                    }
                }
            }
        });

        changeRoomButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String studentIdStr = JOptionPane.showInputDialog("请输入学生ID：");
                String newRoomIdStr = JOptionPane.showInputDialog("请输入新宿舍ID：");
                if (studentIdStr != null && newRoomIdStr != null) {
                    int studentId = Integer.parseInt(studentIdStr);
                    int newRoomId = Integer.parseInt(newRoomIdStr);
                    AccommodationDatabase studentRoomDAO = new AccommodationDatabase();
                    if (studentRoomDAO.changeStudentRoom(studentId, newRoomId)) {
                        JOptionPane.showMessageDialog(null, "成功调换学生宿舍。");
                        updateAssignedRoomsTextArea();
                    } else {
                        JOptionPane.showMessageDialog(null, "调换宿舍失败。");
                    }
                }
            }
        });

        deleteRoomButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String studentIdStr = JOptionPane.showInputDialog("请输入学生ID：");
                if (studentIdStr != null) {
                    int studentId = Integer.parseInt(studentIdStr);
                    AccommodationDatabase studentRoomDAO = new AccommodationDatabase();
                    if (studentRoomDAO.deleteStudentRoom(studentId)) {
                        JOptionPane.showMessageDialog(null, "成功删除学生住宿信息。");
                        updateAssignedRoomsTextArea();
                    } else {
                        JOptionPane.showMessageDialog(null, "删除学生住宿信息失败。");
                    }
                }
            }
        });

        studentAccommodationDatabase = new AccommodationDatabase();
        updateAssignedRoomsTextArea();
        setVisible(true);
    }

    private void updateAssignedRoomsTextArea() {
        List<StudentRoom> studentRooms = studentAccommodationDatabase.getAllStudentRooms();
        if (studentRooms.isEmpty()) {
            assignedRoomsTextArea.setText("没有分配的宿舍信息。");
        } else {
            StringBuilder sb = new StringBuilder();
            for (StudentRoom studentRoom : studentRooms) {
                sb.append("学生的ID为: ").append(studentRoom.getStudentId())
                        .append(", 宿舍的ID为: ").append(studentRoom.getRoomId()).append("\n");
            }
            assignedRoomsTextArea.setText(sb.toString());
        }
    }
}
