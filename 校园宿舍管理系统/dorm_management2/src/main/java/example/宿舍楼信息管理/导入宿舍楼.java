package example.宿舍楼信息管理;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class 导入宿舍楼 extends JFrame {
    private JPanel panel;
    private JButton importButton;

    public 导入宿舍楼() {
        setTitle("导入宿舍楼信息");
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
                    importDormitories(filePath);
                }
            }
        });

        setVisible(true);
    }

    private void importDormitories(String filePath) {
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            DormitoryDatabase dao = new DormitoryDatabase();
            while ((line = br.readLine()) != null) {
                String[] data = line.split(",");
                Dormitory dormitory = new Dormitory();
                dormitory.setName(data[0]);
                dormitory.setLocation(data[1]);
                dormitory.setTotalRooms(Integer.parseInt(data[2].trim())); // 去除数据中可能存在的空格
                dao.addDormitory(dormitory);
            }
            JOptionPane.showMessageDialog(null, "宿舍楼信息导入成功!");
        } catch (IOException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "宿舍楼信息导入失败!");
        } catch (NumberFormatException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "数据格式错误，请检查文件内容!");
        }
    }

}
