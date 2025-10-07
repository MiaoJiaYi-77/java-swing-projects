package example.宿舍管理员管理;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class 修改管理员 extends JFrame {
    private JPanel panel;
    private JTextField nameField;
    private JTextField dormitoryField;
    private JTextField contactField;
    private JButton updateButton;

    public 修改管理员() {
        setTitle("修改管理员");
        setSize(300, 250);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        panel = new JPanel();
        panel.setLayout(new GridLayout(4, 2, 10, 10));
        setContentPane(panel);

        JLabel nameLabel = new JLabel("姓名:");
        panel.add(nameLabel);

        nameField = new JTextField(20);
        panel.add(nameField);

        JLabel dormitoryLabel = new JLabel("管理的宿舍楼:");
        panel.add(dormitoryLabel);

        dormitoryField = new JTextField(20);
        panel.add(dormitoryField);

        JLabel contactLabel = new JLabel("联系方式:");
        panel.add(contactLabel);

        contactField = new JTextField(20);
        panel.add(contactField);

        updateButton = new JButton("修改");
        panel.add(updateButton);

        updateButton.addActionListener(new ActionListener() {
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
                admin.setContact(contactField.getText());

                AdminDatabase dao = new AdminDatabase();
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
