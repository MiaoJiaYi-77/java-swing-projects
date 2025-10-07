package com.buildInfomanagement;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class UpdateDormitory extends JFrame {
    private JPanel panel;
    private JTextField nameField;
    private JTextField locationField;
    private JTextField totalRoomsField;
    private JTextField availableRoomsField;
    private JButton updateButton;

    public UpdateDormitory() {
        setTitle("修改宿舍信息");
        setSize(300, 300);
        // 设置界面居中
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        panel = new JPanel();
        setContentPane(panel);
        panel.setLayout(null);

        JLabel nameLabel = new JLabel("名称:");
        nameLabel.setBounds(10, 20, 80, 25);
        panel.add(nameLabel);

        nameField = new JTextField(20);
        nameField.setBounds(100, 20, 165, 25);
        panel.add(nameField);

        JLabel locationLabel = new JLabel("位置:");
        locationLabel.setBounds(10, 60, 80, 25);
        panel.add(locationLabel);

        locationField = new JTextField(20);
        locationField.setBounds(100, 60, 165, 25);
        panel.add(locationField);

        JLabel totalRoomsLabel = new JLabel("总房间数:");
        totalRoomsLabel.setBounds(10, 100, 80, 25);
        panel.add(totalRoomsLabel);

        totalRoomsField = new JTextField(20);
        totalRoomsField.setBounds(100, 100, 165, 25);
        panel.add(totalRoomsField);

        JLabel availableRoomsLabel = new JLabel("可用房间数:");
        availableRoomsLabel.setBounds(10, 140, 80, 25);
        panel.add(availableRoomsLabel);

        availableRoomsField = new JTextField(20);
        availableRoomsField.setBounds(100, 140, 165, 25);
        panel.add(availableRoomsField);

        updateButton = new JButton("修改");
        updateButton.setBounds(100, 180, 80, 25);
        panel.add(updateButton);

        updateButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Dormitory dormitory = new Dormitory();
                dormitory.setName(nameField.getText());
                dormitory.setLocation(locationField.getText());
                dormitory.setTotalRooms(Integer.parseInt(totalRoomsField.getText()));
                dormitory.setAvailableRooms(Integer.parseInt(availableRoomsField.getText()));

                DormitoryDAO dao = new DormitoryDAO();
                if (dao.updateDormitory(dormitory)) {
                    JOptionPane.showMessageDialog(null, "宿舍信息修改成功!");
                } else {
                    JOptionPane.showMessageDialog(null, "宿舍信息修改失败!");
                }
            }
        });

        setVisible(true);
    }
}
