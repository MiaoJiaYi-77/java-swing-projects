package com.adminmanagement;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class UpdateAdmin extends JFrame {
    private JPanel panel;
    private JTextField nameField;
    private JTextField dormitoryField; // 管理的宿舍楼
    private JTextField contactField;
    private JButton updateButton;

    public UpdateAdmin() {
        setTitle("修改管理员");
        setSize(400, 300);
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

        JLabel dormitoryLabel = new JLabel("管理的宿舍楼:");
        dormitoryLabel.setBounds(10, 60, 100, 25);
        panel.add(dormitoryLabel);

        dormitoryField = new JTextField(20);
        dormitoryField.setBounds(120, 60, 145, 25);
        panel.add(dormitoryField);

        JLabel contactLabel = new JLabel("联系方式:");
        contactLabel.setBounds(10, 100, 80, 25);
        panel.add(contactLabel);

        contactField = new JTextField(20);
        contactField.setBounds(100, 100, 165, 25);
        panel.add(contactField);

        updateButton = new JButton("修改");
        updateButton.setBounds(100, 140, 80, 25);
        panel.add(updateButton);

        updateButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Admin admin = new Admin();
                admin.setName(nameField.getText());
                try {
                    int dormitoryId = Integer.parseInt(dormitoryField.getText());
                    admin.setDormitoryId(dormitoryId); // 设置管理的宿舍楼ID
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(null, "宿舍楼ID必须是数字!");
                    return;
                }
                admin.setContact(contactField.getText());

                AdminDAO dao = new AdminDAO();
                if (dao.updateAdmin(admin)) {
                    JOptionPane.showMessageDialog(null, "管理员信息修改成功!");
                } else {
                    JOptionPane.showMessageDialog(null, "管理员信息修改失败!");
                }

                nameField.setText("");
                dormitoryField.setText("");
                contactField.setText("");
            }
        });

        setVisible(true);
    }
}
