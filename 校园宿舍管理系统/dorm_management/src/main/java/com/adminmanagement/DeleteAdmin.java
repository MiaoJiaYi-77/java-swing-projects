package com.adminmanagement;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class DeleteAdmin extends JFrame {
    private JPanel panel;
    private JTextField nameField;
    private JButton deleteButton;

    public DeleteAdmin() {
        setTitle("删除管理员");
        setSize(300, 200);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        panel = new JPanel();
        setContentPane(panel);
        panel.setLayout(null);

        JLabel nameLabel = new JLabel("用户名:");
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
                String username = nameField.getText();
                AdminDAO dao = new AdminDAO();
                nameField.setText("");
                if (dao.deleteAdmin(username)) {
                    JOptionPane.showMessageDialog(null, "管理员删除成功!");
                } else {
                    JOptionPane.showMessageDialog(null, "管理员删除失败!");
                }
            }
        });

        setVisible(true);
    }

}
