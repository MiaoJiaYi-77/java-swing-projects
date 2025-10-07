package com.roominformanagement;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class UpdateRoom extends JFrame {
    private JPanel panel;
    private JTextField roomIdField;
    private JTextField dormitoryIdField;
    private JTextField roomNumberField;
    private JTextField capacityField;
    private JCheckBox availableCheckBox;
    private JButton updateButton;

    public UpdateRoom() {
        setTitle("修改宿舍信息");
        setSize(400, 300);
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

        JLabel dormitoryIdLabel = new JLabel("宿舍楼ID:");
        dormitoryIdLabel.setBounds(10, 60, 80, 25);
        panel.add(dormitoryIdLabel);

        dormitoryIdField = new JTextField(20);
        dormitoryIdField.setBounds(100, 60, 165, 25);
        panel.add(dormitoryIdField);

        JLabel roomNumberLabel = new JLabel("宿舍号:");
        roomNumberLabel.setBounds(10, 100, 80, 25);
        panel.add(roomNumberLabel);

        roomNumberField = new JTextField(20);
        roomNumberField.setBounds(100, 100, 165, 25);
        panel.add(roomNumberField);

        JLabel capacityLabel = new JLabel("最大容纳量:");
        capacityLabel.setBounds(10, 140, 80, 25);
        panel.add(capacityLabel);

        capacityField = new JTextField(20);
        capacityField.setBounds(100, 140, 165, 25);
        panel.add(capacityField);

        JLabel availableLabel = new JLabel("可用:");
        availableLabel.setBounds(10, 180, 80, 25);
        panel.add(availableLabel);

        availableCheckBox = new JCheckBox();
        availableCheckBox.setBounds(100, 180, 165, 25);
        panel.add(availableCheckBox);

        updateButton = new JButton("修改");
        updateButton.setBounds(100, 220, 80, 25);
        panel.add(updateButton);

        updateButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Room room = new Room();
                room.setId(Integer.parseInt(roomIdField.getText()));
                room.setDormitoryId(Integer.parseInt(dormitoryIdField.getText()));
                room.setRoomNumber(roomNumberField.getText());
                room.setCapacity(Integer.parseInt(capacityField.getText()));
                room.setAvailable(availableCheckBox.isSelected());

                RoomDAO dao = new RoomDAO();
                dormitoryIdField.setText("");
                roomNumberField.setText("");
                capacityField.setText("");
                availableCheckBox.setText("");
                if (dao.updateRoom(room)) {
                    JOptionPane.showMessageDialog(null, "宿舍信息修改成功!");
                } else {
                    JOptionPane.showMessageDialog(null, "宿舍信息修改失败!");
                }
            }
        });

        setVisible(true);
    }
}

