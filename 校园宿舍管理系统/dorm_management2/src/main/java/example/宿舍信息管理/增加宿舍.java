package example.宿舍信息管理;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class 增加宿舍 extends JFrame implements ActionListener {
    private JPanel panel;
    private JTextField dormitoryIdField, roomNumberField, capacityField;
    private JButton addButton;

    public 增加宿舍() {
        setTitle("添加宿舍信息");
        setSize(400, 300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        panel = new JPanel();
        panel.setLayout(new GridLayout(4, 2, 10, 10));
        setContentPane(panel);

        JLabel dormitoryIdLabel = new JLabel("宿舍楼ID:");
        panel.add(dormitoryIdLabel);
        dormitoryIdField = new JTextField(20);
        panel.add(dormitoryIdField);

        JLabel roomNumberLabel = new JLabel("宿舍号:");
        panel.add(roomNumberLabel);
        roomNumberField = new JTextField(20);
        panel.add(roomNumberField);

        JLabel capacityLabel = new JLabel("最大容纳量:");
        panel.add(capacityLabel);
        capacityField = new JTextField(20);
        panel.add(capacityField);

        addButton = new JButton("添加");
        addButton.addActionListener(this);
        panel.add(addButton);

        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == addButton) {
            Room room = new Room();
            room.setDormitoryId(Integer.parseInt(dormitoryIdField.getText()));
            room.setRoomNumber(roomNumberField.getText());
            room.setCapacity(Integer.parseInt(capacityField.getText()));

            RoomDatabase dao = new RoomDatabase();
            if (dao.addRoom(room)) {
                JOptionPane.showMessageDialog(this, "宿舍信息添加成功!");
                // 清空文本框
                dormitoryIdField.setText("");
                roomNumberField.setText("");
                capacityField.setText("");
            } else {
                JOptionPane.showMessageDialog(this, "宿舍信息添加失败!请检查是否添加了宿舍楼信息");
            }
        }
    }

}
