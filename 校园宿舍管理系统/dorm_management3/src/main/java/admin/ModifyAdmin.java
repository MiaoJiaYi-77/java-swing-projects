package admin;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class ModifyAdmin extends JFrame {
    private JPanel panel;
    private JTextField nameField;
    private JTextField dormitoryField;
    private JTextField phoneField;
    private JButton updateButton;

    public ModifyAdmin() {
        setTitle("修改管理员");
        setSize(300, 250);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        panel = new JPanel(new BorderLayout(10, 10)); // Add gaps between components
        setContentPane(panel);

        JPanel centerPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        JLabel nameLabel = new JLabel("姓名:");
        nameField = new JTextField(20);
        JLabel dormitoryLabel = new JLabel("管理的宿舍楼:");
        dormitoryField = new JTextField(20);
        JLabel contactLabel = new JLabel("电话号码:");
        phoneField = new JTextField(20);

        centerPanel.add(nameLabel);
        centerPanel.add(nameField);
        centerPanel.add(dormitoryLabel);
        centerPanel.add(dormitoryField);
        centerPanel.add(contactLabel);
        centerPanel.add(phoneField);

        updateButton = new JButton("修改");

        panel.add(centerPanel, BorderLayout.CENTER);
        panel.add(updateButton, BorderLayout.SOUTH);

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
                admin.setPhone(phoneField.getText());

                AdminDatabase dao = new AdminDatabase();
                if (dao.updateAdmin(admin)) {
                    JOptionPane.showMessageDialog(null, "管理员信息修改成功!");
                } else {
                    JOptionPane.showMessageDialog(null, "管理员信息修改失败!");
                }

                nameField.setText("");
                dormitoryField.setText("");
                phoneField.setText("");
            }
        });

        setVisible(true);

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
                admin.setPhone(phoneField.getText());

                AdminDatabase dao = new AdminDatabase();
                if (dao.updateAdmin(admin)) {
                    JOptionPane.showMessageDialog(null, "管理员信息修改成功!");
                } else {
                    JOptionPane.showMessageDialog(null, "管理员信息修改失败!");
                }

                nameField.setText("");
                dormitoryField.setText("");
                phoneField.setText("");
            }
        });

        setVisible(true);
    }


}
