package admin;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class AddAdmin extends JFrame {
    private JPanel panel;
    private JTextField nameField;
    private JTextField phoneField;
    private JTextField dormitoryField;
    private JButton addButton;

    public AddAdmin() {
        setTitle("添加管理员");
        setSize(300, 200);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        panel = new JPanel(new BorderLayout(10, 10));
        setContentPane(panel);

        JPanel centerPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        JLabel nameLabel = new JLabel("姓名:");
        nameField = new JTextField(20);
        JLabel contactLabel = new JLabel("电话号码:");
        phoneField = new JTextField(20);
        JLabel dormitoryLabel = new JLabel("管理的宿舍楼:");
        dormitoryField = new JTextField(20);

        centerPanel.add(nameLabel);
        centerPanel.add(nameField);
        centerPanel.add(contactLabel);
        centerPanel.add(phoneField);
        centerPanel.add(dormitoryLabel);
        centerPanel.add(dormitoryField);

        addButton = new JButton("添加");

        panel.add(centerPanel, BorderLayout.CENTER);
        panel.add(addButton, BorderLayout.SOUTH);

        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Admin admin = new Admin();
                admin.setName(nameField.getText());
                try {
                    int dormitoryId = Integer.parseInt(dormitoryField.getText());
                    admin.setDormitoryId(dormitoryId);
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(null, "宿舍楼ID必须是数字!");
                    return;
                }
                admin.setPhone(phoneField.getText());

                AdminDatabase dao = new AdminDatabase();
                nameField.setText("");
                phoneField.setText("");
                dormitoryField.setText("");
                if (dao.addAdmin(admin)) {
                    JOptionPane.showMessageDialog(null, "管理员添加成功!");
                } else {
                    JOptionPane.showMessageDialog(null, "管理员添加失败!请检查是否添加了宿舍楼信息");
                }
            }
        });

        setVisible(true);

        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Admin admin = new Admin();
                admin.setName(nameField.getText());
                try {
                    int dormitoryId = Integer.parseInt(dormitoryField.getText());
                    admin.setDormitoryId(dormitoryId);
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(null, "宿舍楼ID必须是数字!");
                    return;
                }
                admin.setPhone(phoneField.getText());

                AdminDatabase dao = new AdminDatabase();
                nameField.setText("");
                phoneField.setText("");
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
