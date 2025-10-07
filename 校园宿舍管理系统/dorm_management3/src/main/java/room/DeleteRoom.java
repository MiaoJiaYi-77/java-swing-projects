package room;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class DeleteRoom extends JFrame implements ActionListener {
    private JPanel panel;
    private JTextField roomIdField;
    private JButton deleteButton;

    public DeleteRoom() {
        setTitle("删除宿舍信息");
        setSize(300, 150);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        panel = new JPanel();
        panel.setLayout(new GridLayout(2, 2, 10, 10));
        setContentPane(panel);

        JLabel roomIdLabel = new JLabel("宿舍ID:");
        panel.add(roomIdLabel);

        roomIdField = new JTextField(20);
        panel.add(roomIdField);

        deleteButton = new JButton("删除");
        deleteButton.addActionListener(this);
        panel.add(deleteButton);

        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == deleteButton) {
            int roomId = Integer.parseInt(roomIdField.getText());
            RoomDatabase dao = new RoomDatabase();
            if (dao.deleteRoom(roomId)) {
                JOptionPane.showMessageDialog(this, "宿舍信息删除成功!");
                // 清空文本框
                roomIdField.setText("");
            } else {
                JOptionPane.showMessageDialog(this, "宿舍信息删除失败!");
            }
        }
    }


}
