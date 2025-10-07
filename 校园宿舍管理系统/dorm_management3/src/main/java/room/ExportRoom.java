package room;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

public class ExportRoom extends JFrame {
    private JPanel panel;
    private JButton exportButton;

    public ExportRoom() {
        setTitle("导出宿舍信息");
        setSize(300, 150);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        panel = new JPanel();
        panel.setLayout(new GridLayout(2, 1, 10, 10));
        setContentPane(panel);

        exportButton = new JButton("导出");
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
        panel.add(exportButton);

        setVisible(true);
    }

    private void exportRooms(String filePath) {
        RoomDatabase dao = new RoomDatabase();
        List<Room> rooms = dao.getAllRooms();
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(filePath))) {
            for (Room room : rooms) {
                bw.write(room.getDormitoryId() + "," + room.getRoomNumber() + ","
                        + room.getCapacity());
                bw.newLine();
            }
            JOptionPane.showMessageDialog(this, "宿舍信息导出成功!");
        } catch (IOException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "宿舍信息导出失败!");
        }
    }


}
