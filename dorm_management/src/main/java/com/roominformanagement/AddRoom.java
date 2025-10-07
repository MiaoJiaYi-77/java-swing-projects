package com.roominformanagement;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class AddRoom extends JFrame {
    private JPanel panel;
    private JTextField dormitoryIdField;
    private JTextField roomNumberField;
    private JTextField capacityField;
    private JCheckBox availableCheckBox;
    private JButton addButton;

    public AddRoom() {
        setTitle("添加宿舍信息");
        setSize(400, 300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        panel = new JPanel();
        setContentPane(panel);
        panel.setLayout(null);

        JLabel dormitoryIdLabel = new JLabel("宿舍楼ID:");
        dormitoryIdLabel.setBounds(10, 20, 80, 25);
        panel.add(dormitoryIdLabel);

        dormitoryIdField = new JTextField(20);
        dormitoryIdField.setBounds(100, 20, 165, 25);
        panel.add(dormitoryIdField);

        JLabel roomNumberLabel = new JLabel("宿舍号:");
        roomNumberLabel.setBounds(10, 60, 80, 25);
        panel.add(roomNumberLabel);

        roomNumberField = new JTextField(20);
        roomNumberField.setBounds(100, 60, 165, 25);
        panel.add(roomNumberField);

        JLabel capacityLabel = new JLabel("最大容纳量:");
        capacityLabel.setBounds(10, 100, 80, 25);
        panel.add(capacityLabel);

        capacityField = new JTextField(20);
        capacityField.setBounds(100, 100, 165, 25);
        panel.add(capacityField);

        JLabel availableLabel = new JLabel("可用:");
        availableLabel.setBounds(10, 140, 80, 25);
        panel.add(availableLabel);

        availableCheckBox = new JCheckBox();
        availableCheckBox.setBounds(100, 140, 165, 25);
        panel.add(availableCheckBox);

        addButton = new JButton("添加");
        addButton.setBounds(100, 180, 80, 25);
        panel.add(addButton);

        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Room room = new Room();
                room.setDormitoryId(Integer.parseInt(dormitoryIdField.getText()));
                room.setRoomNumber(roomNumberField.getText());
                room.setCapacity(Integer.parseInt(capacityField.getText()));
                room.setAvailable(availableCheckBox.isSelected());

                RoomDAO dao = new RoomDAO();
                dormitoryIdField.setText("");
                roomNumberField.setText("");
                capacityField.setText("");
                availableCheckBox.setText("");
                if (dao.addRoom(room)) {
                    JOptionPane.showMessageDialog(null, "宿舍信息添加成功!");
                } else {
                    JOptionPane.showMessageDialog(null, "宿舍信息添加失败!请检查是否添加了宿舍楼信息");
                }
            }
        });

        setVisible(true);
    }
}
