package Dormitory;


import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class ModifyDormitory extends JFrame {
    private JPanel panel;
    private JTextField nameField;
    private JTextField locationField;
    private JTextField totalRoomsField;
    private JButton updateButton;

    public ModifyDormitory() {
        setTitle("修改宿舍楼信息");
        setSize(300, 250);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        panel = new JPanel(new BorderLayout());
        setContentPane(panel);

        JPanel inputPanel = new JPanel(new GridLayout(3, 2, 10, 10));

        JLabel nameLabel = new JLabel("名称:");
        inputPanel.add(nameLabel);

        nameField = new JTextField(20);
        inputPanel.add(nameField);

        JLabel locationLabel = new JLabel("位置:");
        inputPanel.add(locationLabel);

        locationField = new JTextField(20);
        inputPanel.add(locationField);

        JLabel totalRoomsLabel = new JLabel("总房间数:");
        inputPanel.add(totalRoomsLabel);

        totalRoomsField = new JTextField(20);
        inputPanel.add(totalRoomsField);

        panel.add(inputPanel, BorderLayout.CENTER);

        updateButton = new JButton("修改");
        panel.add(updateButton, BorderLayout.SOUTH);

        updateButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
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
                if (dao.updateDormitory(dormitory)) {
                    JOptionPane.showMessageDialog(null, "宿舍楼信息修改成功!");
                } else {
                    JOptionPane.showMessageDialog(null, "宿舍楼信息修改失败!");
                }
            }
        });

        setVisible(true);
    }


}
