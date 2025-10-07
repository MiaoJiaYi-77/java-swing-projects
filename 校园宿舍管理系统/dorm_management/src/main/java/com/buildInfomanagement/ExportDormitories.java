package com.buildInfomanagement;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

public class ExportDormitories extends JFrame {
    private JPanel panel;
    private JButton exportButton;

    public ExportDormitories() {
        setTitle("导出宿舍楼信息");
        setSize(300, 150);
        //设置界面居中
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
                    exportDormitories(filePath);
                }
            }
        });

        setVisible(true);
    }

    private void exportDormitories(String filePath) {
        DormitoryDAO dao = new DormitoryDAO();
        List<Dormitory> dormitories = dao.getAllDormitories();
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(filePath))) {
            for (Dormitory dormitory : dormitories) {
                bw.write(dormitory.getName() + "," + dormitory.getLocation() + ","
                        + dormitory.getTotalRooms() + "," + dormitory.getAvailableRooms()
                );
                bw.newLine();
            }
            JOptionPane.showMessageDialog(null, "宿舍楼信息导出成功!");
        } catch (IOException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "宿舍楼信息导出失败!");
        }
    }
}

