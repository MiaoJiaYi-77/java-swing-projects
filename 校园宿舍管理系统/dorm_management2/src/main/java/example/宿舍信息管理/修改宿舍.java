package example.宿舍信息管理;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class 修改宿舍 extends JFrame implements ActionListener {
    private JPanel panel;
    private JTextField roomIdField, dormitoryIdField, roomNumberField, capacityField;
    private JButton updateButton;

    public 修改宿舍() {
        setTitle("修改宿舍信息");
        setSize(400, 300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        panel = new JPanel();
        panel.setLayout(new GridLayout(5, 2, 10, 10));
        setContentPane(panel);

        JLabel roomIdLabel = new JLabel("宿舍ID:");
        panel.add(roomIdLabel);
        roomIdField = new JTextField(20);
        panel.add(roomIdField);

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

        updateButton = new JButton("修改");
        updateButton.addActionListener(this);
        panel.add(updateButton);

        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == updateButton) {
            Room room = new Room();
            room.setId(Integer.parseInt(roomIdField.getText()));
            room.setDormitoryId(Integer.parseInt(dormitoryIdField.getText()));
            room.setRoomNumber(roomNumberField.getText());
            room.setCapacity(Integer.parseInt(capacityField.getText()));

            RoomDatabase dao = new RoomDatabase();
            if (dao.updateRoom(room)) {
                JOptionPane.showMessageDialog(this, "宿舍信息修改成功!");
                roomIdField.setText("");
                dormitoryIdField.setText("");
                roomNumberField.setText("");
                capacityField.setText("");
            } else {
                JOptionPane.showMessageDialog(this, "宿舍信息修改失败!");
            }
        }
    }

}
