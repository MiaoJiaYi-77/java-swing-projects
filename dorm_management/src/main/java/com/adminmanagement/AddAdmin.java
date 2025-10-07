package com.adminmanagement;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class AddAdmin extends JFrame {
    private JPanel panel;//添加管理员
    private JTextField nameField;//姓名
    private JTextField contactField;//联系
    private JTextField dormitoryField;//管理的宿舍楼
    private JButton addButton;//添加

    public AddAdmin() {
        setTitle("添加管理员");
        setSize(300, 300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        panel = new JPanel();
        setContentPane(panel);
        panel.setLayout(null);

        JLabel nameLabel = new JLabel("姓名:");
        nameLabel.setBounds(10, 20, 80, 25);
        panel.add(nameLabel);

        nameField = new JTextField(20);
        nameField.setBounds(100, 20, 165, 25);
        panel.add(nameField);

        JLabel contactLabel = new JLabel("联系方式:");
        contactLabel.setBounds(10, 60, 80, 25);
        panel.add(contactLabel);

        contactField = new JTextField(20);
        contactField.setBounds(100, 60, 165, 25);
        panel.add(contactField);

        JLabel dormitoryLabel = new JLabel("管理的宿舍楼:");
        dormitoryLabel.setBounds(10, 100, 100, 25);
        panel.add(dormitoryLabel);

        dormitoryField = new JTextField(20);
        dormitoryField.setBounds(120, 100, 145, 25);
        panel.add(dormitoryField);




        addButton = new JButton("添加");
        addButton.setBounds(100, 140, 80, 25);
        panel.add(addButton);

        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Admin admin = new Admin();
                admin.setName(nameField.getText());
                // 获取用户输入的宿舍楼 ID，并转换为整数类型
                int dormitoryId = Integer.parseInt(dormitoryField.getText());
                admin.setDormitoryId(dormitoryId);
                admin.setContact(contactField.getText());

                AdminDAO dao = new AdminDAO();
                // 点击添加后将文本框设置为空
                nameField.setText("");
                contactField.setText("");
                dormitoryField.setText("");
                if (dao.addAdmin(admin)) {
                    JOptionPane.showMessageDialog(null, "管理员添加成功!");
                } else {
                    JOptionPane.showMessageDialog(null, "管理员添加失败!请检查是否添加了宿舍楼信息");
                }
            }
        });

        setVisible(true);
    }
}

