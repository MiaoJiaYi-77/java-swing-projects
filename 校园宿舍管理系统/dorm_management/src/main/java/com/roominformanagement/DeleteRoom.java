package com.roominformanagement;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class DeleteRoom extends JFrame {
    private JPanel panel;
    private JTextField roomIdField;
    private JButton deleteButton;

    public DeleteRoom() {
        setTitle("删除宿舍信息");
        setSize(300, 150);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        panel = new JPanel();
        setContentPane(panel);
        panel.setLayout(null);

        JLabel roomIdLabel = new JLabel("宿舍ID:");
        roomIdLabel.setBounds(10, 20, 80, 25);
        panel.add(roomIdLabel);

        roomIdField = new JTextField(20);
        roomIdField.setBounds(100, 20, 165, 25);
        panel.add(roomIdField);

        deleteButton = new JButton("删除");
        deleteButton.setBounds(100, 60, 80, 25);
        panel.add(deleteButton);

        deleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int roomId = Integer.parseInt(roomIdField.getText());
                RoomDAO dao = new RoomDAO();
                if (dao.deleteRoom(roomId)) {
                    JOptionPane.showMessageDialog(null, "宿舍信息删除成功!");
                } else {
                    JOptionPane.showMessageDialog(null, "宿舍信息删除失败!");
                }
            }
        });

        setVisible(true);
    }
}

