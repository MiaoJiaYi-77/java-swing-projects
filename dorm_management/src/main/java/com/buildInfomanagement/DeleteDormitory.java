package com.buildInfomanagement;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class DeleteDormitory extends JFrame {
    private JPanel panel;
    private JTextField nameField;
    private JButton deleteButton;

    public DeleteDormitory() {
        setTitle("删除宿舍楼");
        setSize(300, 200);
        // 设置界面居中
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        panel = new JPanel();
        setContentPane(panel);
        panel.setLayout(null);

        JLabel nameLabel = new JLabel("名称:");
        nameLabel.setBounds(10, 20, 80, 25);
        panel.add(nameLabel);

        nameField = new JTextField(20);
        nameField.setBounds(100, 20, 165, 25);
        panel.add(nameField);

        deleteButton = new JButton("删除");
        deleteButton.setBounds(100, 60, 80, 25);
        panel.add(deleteButton);

        deleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String name = nameField.getText();
                DormitoryDAO dao = new DormitoryDAO();
                nameField.setText("");
                if (dao.deleteDormitory(name)) {
                    JOptionPane.showMessageDialog(null, "宿舍楼删除成功!");
                } else {
                    JOptionPane.showMessageDialog(null, "宿舍楼删除失败!");
                }
            }
        });

        setVisible(true);
    }
}

