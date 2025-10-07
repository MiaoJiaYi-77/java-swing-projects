package com.buildInfomanagement;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class FindDormitory extends JFrame {
    private JPanel panel;
    private JTextField locationField;
    private JButton findButton;
    private JTextArea resultArea;

    public FindDormitory() {
        setTitle("查找宿舍楼");
        setSize(400, 300);
        //设置界面居中
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        panel = new JPanel();
        setContentPane(panel);
        panel.setLayout(null);

        JLabel locationLabel = new JLabel("地点:");
        locationLabel.setBounds(10, 20, 80, 25);
        panel.add(locationLabel);

        locationField = new JTextField(20);
        locationField.setBounds(100, 20, 165, 25);
        panel.add(locationField);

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
                String location = locationField.getText();
                DormitoryDAO dao = new DormitoryDAO();
                locationField.setText("");
                Dormitory dormitory = dao.findDormitory(location);
                if (dormitory != null) {
                    resultArea.setText("ID: " + dormitory.getId() + "\n"
                            + "名称: " + dormitory.getName() + "\n"
                            + "地点: " + dormitory.getLocation() + "\n"
                            + "总房间数: " + dormitory.getTotalRooms() + "\n"
                            + "可用房间数: " + dormitory.getAvailableRooms() );
                } else {
                    resultArea.setText("未找到宿舍楼!");
                }
            }
        });

        setVisible(true);
    }
}
