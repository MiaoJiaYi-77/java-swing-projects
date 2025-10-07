package admin;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class DeleteAdmin extends JFrame {
    private JPanel panel;
    private JTextField nameField;
    private JButton deleteButton;

    public DeleteAdmin() {
        setTitle("删除管理员");
        setSize(300, 150);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        panel = new JPanel(new BorderLayout(10, 10)); // Add gaps between components
        setContentPane(panel);

        JPanel centerPanel = new JPanel(new GridLayout(1, 2, 10, 10));
        JLabel nameLabel = new JLabel("姓名:");
        nameField = new JTextField(20);

        centerPanel.add(nameLabel);
        centerPanel.add(nameField);

        deleteButton = new JButton("删除");

        panel.add(centerPanel, BorderLayout.CENTER);
        panel.add(deleteButton, BorderLayout.SOUTH);

        deleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String username = nameField.getText();
                AdminDatabase dao = new AdminDatabase();
                nameField.setText("");
                if (dao.deleteAdmin(username)) {
                    JOptionPane.showMessageDialog(null, "管理员删除成功!");
                } else {
                    JOptionPane.showMessageDialog(null, "管理员删除失败!");
                }
            }
        });

        setVisible(true);

        deleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String username = nameField.getText();
                AdminDatabase dao = new AdminDatabase();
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
