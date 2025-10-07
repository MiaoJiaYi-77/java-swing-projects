package Dormitory;

import javax.swing.*;
import java.awt.*;

public class AddDormitory extends JFrame {
    private JPanel panel;
    private JTextField nameField;
    private JTextField locationField;
    private JTextField totalRoomsField;
    private JButton addButton;

    public AddDormitory() {
        setTitle("添加宿舍楼");
        setSize(300, 250);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        panel = new JPanel(new BorderLayout(10, 10));
        setContentPane(panel);

        JPanel centerPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        JLabel nameLabel = new JLabel("名称:");
        nameField = new JTextField(20);
        JLabel locationLabel = new JLabel("位置:");
        locationField = new JTextField(20);
        JLabel totalRoomsLabel = new JLabel("总房间数:");
        totalRoomsField = new JTextField(20);

        centerPanel.add(nameLabel);
        centerPanel.add(nameField);
        centerPanel.add(locationLabel);
        centerPanel.add(locationField);
        centerPanel.add(totalRoomsLabel);
        centerPanel.add(totalRoomsField);

        addButton = new JButton("添加");

        panel.add(centerPanel, BorderLayout.CENTER);
        panel.add(addButton, BorderLayout.SOUTH);

        addButton.addActionListener(e -> {
            Dormitory dormitory = new Dormitory();
            dormitory.setName(nameField.getText());
            dormitory.setLocation(locationField.getText());
            try {
                int totalRooms = Integer.parseInt(totalRoomsField.getText());
                dormitory.setTotalRooms(totalRooms);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(null, "总房间数必须是数字!");
                return;
            }

            DormitoryDatabase dao = new DormitoryDatabase();
            nameField.setText("");
            locationField.setText("");
            totalRoomsField.setText("");
            if (dao.addDormitory(dormitory)) {
                JOptionPane.showMessageDialog(null, "宿舍楼添加成功!");
            } else {
                JOptionPane.showMessageDialog(null, "宿舍楼添加失败!");
            }
        });

        setVisible(true);
    }
}
