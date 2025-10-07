package example.宿舍楼信息管理;

import javax.swing.*;
import java.awt.*;

public class 增加宿舍楼 extends JFrame {
    private JPanel panel;
    private JTextField nameField;
    private JTextField locationField;
    private JTextField totalRoomsField;
    private JButton addButton;

    public 增加宿舍楼() {
        setTitle("添加宿舍楼");
        setSize(300, 250);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        panel = new JPanel();
        panel.setLayout(new GridLayout(4, 2, 10, 10));
        setContentPane(panel);

        JLabel nameLabel = new JLabel("名称:");
        panel.add(nameLabel);

        nameField = new JTextField(20);
        panel.add(nameField);

        JLabel locationLabel = new JLabel("位置:");
        panel.add(locationLabel);

        locationField = new JTextField(20);
        panel.add(locationField);

        JLabel totalRoomsLabel = new JLabel("总房间数:");
        panel.add(totalRoomsLabel);

        totalRoomsField = new JTextField(20);
        panel.add(totalRoomsField);

        addButton = new JButton("添加");
        panel.add(addButton);

        addButton.addActionListener(e -> {
            Dormitory dormitory = new Dormitory();
            dormitory.setName(nameField.getText());
            dormitory.setLocation(locationField.getText());
            dormitory.setTotalRooms(Integer.parseInt(totalRoomsField.getText()));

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
