package com.roominformanagement;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class FindRoom extends JFrame {
    private JPanel panel;
    private JTextField roomNumberField;
    private JButton findButton;
    private JTextArea resultArea;

    public FindRoom() {
        setTitle("查找宿舍信息");
        setSize(400, 300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        panel = new JPanel();
        setContentPane(panel);
        panel.setLayout(null);

        JLabel roomNumberLabel = new JLabel("宿舍号:");
        roomNumberLabel.setBounds(10, 20, 80, 25);
        panel.add(roomNumberLabel);

        roomNumberField = new JTextField(20);
        roomNumberField.setBounds(100, 20, 165, 25);
        panel.add(roomNumberField);

        findButton = new JButton("查找");
        findButton.setBounds(100, 60, 80, 25);
        panel.add(findButton);

        resultArea = new JTextArea();
        resultArea.setBounds(10, 100, 360, 150);
        resultArea.setEditable(false);
        panel.add(resultArea);

        findButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String roomNumber = roomNumberField.getText();
                RoomDAO dao = new RoomDAO();
                roomNumberField.setText("");
                Room room = dao.findRoom(roomNumber);
                if (room != null) {
                    resultArea.setText("ID: " + room.getId() + "\n"
                            + "宿舍楼ID: " + room.getDormitoryId() + "\n"
                            + "宿舍号: " + room.getRoomNumber() + "\n"
                            + "最大容纳量: " + room.getCapacity() + "\n"
                            + "可住人数: " + (room.isAvailable() ? "是" : "否"));
                } else {
                    resultArea.setText("未找到宿舍!");
                }
            }
        });

        setVisible(true);
    }
}

