package com.adminmanagement;

import com.adminmanagement.Admin;
import com.adminmanagement.AdminDAO;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class FindAdmin extends JFrame {
    private JPanel panel;
    private JTextField usernameField;
    private JButton findButton;
    private JTextArea resultArea;

    public FindAdmin() {
        setTitle("查找管理员");
        setSize(400, 300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        panel = new JPanel();
        setContentPane(panel);
        panel.setLayout(null);

        JLabel usernameLabel = new JLabel("用户名:");
        usernameLabel.setBounds(10, 20, 80, 25);
        panel.add(usernameLabel);

        usernameField = new JTextField(20);
        usernameField.setBounds(100, 20, 165, 25);
        panel.add(usernameField);

        findButton = new JButton("查找");
        findButton.setBounds(100, 60, 80, 25);
        panel.add(findButton);

        resultArea = new JTextArea();
        resultArea.setBounds(10, 100, 360, 150);
        resultArea.setEditable(false);
        panel.add(resultArea);

        findButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String username = usernameField.getText();
                AdminDAO dao = new AdminDAO();
                Admin admin = dao.findAdmin(username);
                usernameField.setText("");
                if (admin != null) {
                    resultArea.setText("ID: " + admin.getId() + "\n"
                            + "姓名: " + admin.getName() + "\n"
                            + "管理的宿舍楼 ID: " + admin.getDormitoryId() + "\n"
                            + "联系方式: " + admin.getContact());

                } else {
                    resultArea.setText("未找到管理员!");
                }
            }
        });

        setVisible(true);
    }
}

