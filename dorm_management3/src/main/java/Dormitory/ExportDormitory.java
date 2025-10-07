package Dormitory;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

public class ExportDormitory extends JFrame {
    private JPanel panel;
    private JButton exportButton;

    public ExportDormitory() {
        setTitle("导出宿舍楼信息");
        setSize(300, 150);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        panel = new JPanel();
        panel.setLayout(new GridLayout(2, 1, 10, 10));
        setContentPane(panel);

        JLabel infoLabel = new JLabel("点击按钮导出宿舍楼信息", JLabel.CENTER);
        panel.add(infoLabel);

        exportButton = new JButton("导出");
        panel.add(exportButton);

        exportButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                JFileChooser fileChooser = new JFileChooser();
                int returnValue = fileChooser.showSaveDialog(null);
                if (returnValue == JFileChooser.APPROVE_OPTION) {
                    String filePath = fileChooser.getSelectedFile().getPath();
                    exportDormitories(filePath);
                }
            }
        });

        setVisible(true);
    }

    private void exportDormitories(String filePath) {
        DormitoryDatabase dao = new DormitoryDatabase();
        List<Dormitory> dormitories = dao.getAllDormitories();
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(filePath))) {
            for (Dormitory dormitory : dormitories) {
                bw.write(dormitory.getName() + "," + dormitory.getLocation() + ","
                        + dormitory.getTotalRooms());
                bw.newLine();
            }
            JOptionPane.showMessageDialog(null, "宿舍楼信息导出成功!");
        } catch (IOException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "宿舍楼信息导出失败!");
        }
    }

}
