package com.roominformanagement;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

public class ExportRooms extends JFrame {
    private JPanel panel;
    private JButton exportButton;

    public ExportRooms() {
        setTitle("导出宿舍信息");
        setSize(300, 150);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        panel = new JPanel();
        setContentPane(panel);
        panel.setLayout(null);

        exportButton = new JButton("导出");
        exportButton.setBounds(100, 60, 80, 25);
        panel.add(exportButton);

        exportButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                JFileChooser fileChooser = new JFileChooser();
                int returnValue = fileChooser.showSaveDialog(null);
                if (returnValue == JFileChooser.APPROVE_OPTION) {
                    String filePath = fileChooser.getSelectedFile().getPath();
                    exportRooms(filePath);
                }
            }
        });

        setVisible(true);
    }

    private void exportRooms(String filePath) {
        RoomDAO dao = new RoomDAO();
        List<Room> rooms = dao.getAllRooms();
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(filePath))) {
            for (Room room : rooms) {
                bw.write(room.getDormitoryId() + "," + room.getRoomNumber() + ","
                        + room.getCapacity() + "," + room.isAvailable());
                bw.newLine();
            }
            JOptionPane.showMessageDialog(null, "宿舍信息导出成功!");
        } catch (IOException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "宿舍信息导出失败!");
        }
    }
}

