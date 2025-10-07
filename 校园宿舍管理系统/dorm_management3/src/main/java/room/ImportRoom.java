package room;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class ImportRoom extends JFrame {
    private JPanel panel;
    private JButton importButton;

    public ImportRoom() {
        setTitle("导入宿舍信息");
        setSize(300, 150);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        panel = new JPanel();
        panel.setLayout(new GridLayout(2, 1, 10, 10));
        setContentPane(panel);

        importButton = new JButton("导入");
        importButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                JFileChooser fileChooser = new JFileChooser();
                int returnValue = fileChooser.showOpenDialog(null);
                if (returnValue == JFileChooser.APPROVE_OPTION) {
                    String filePath = fileChooser.getSelectedFile().getPath();
                    importRooms(filePath);
                }
            }
        });
        panel.add(importButton);

        setVisible(true);
    }

    private void importRooms(String filePath) {
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            RoomDatabase dao = new RoomDatabase();
            while ((line = br.readLine()) != null) {
                String[] data = line.split(",");
                Room room = new Room();
                room.setDormitoryId(Integer.parseInt(data[0]));
                room.setRoomNumber(data[1]);
                room.setCapacity(Integer.parseInt(data[2]));
                dao.addRoom(room);
            }
            JOptionPane.showMessageDialog(this, "宿舍信息导入成功!");
        } catch (IOException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "宿舍信息导入失败!");
        }
    }

}
