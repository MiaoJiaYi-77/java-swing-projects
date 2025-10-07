package com.roominformanagement;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class ImportRooms extends JFrame {
    private JPanel panel;
    private JButton importButton;

    public ImportRooms() {
        setTitle("导入宿舍信息");
        setSize(300, 150);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        panel = new JPanel();
        setContentPane(panel);
        panel.setLayout(null);

        importButton = new JButton("导入");
        importButton.setBounds(100, 60, 80, 25);
        panel.add(importButton);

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

        setVisible(true);
    }

    private void importRooms(String filePath) {
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            RoomDAO dao = new RoomDAO();
            while ((line = br.readLine()) != null) {
                String[] data = line.split(",");
                Room room = new Room();
                room.setDormitoryId(Integer.parseInt(data[0]));
                room.setRoomNumber(data[1]);
                room.setCapacity(Integer.parseInt(data[2]));
                room.setAvailable(Boolean.parseBoolean(data[3]));
                dao.addRoom(room);
            }
            JOptionPane.showMessageDialog(null, "宿舍信息导入成功!");
        } catch (IOException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "宿舍信息导入失败!");
        }
    }
}

