package example.宿舍管理员管理;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class 删除管理员 extends JFrame {
    private JPanel panel;
    private JTextField nameField;
    private JButton deleteButton;

    public 删除管理员() {
        setTitle("删除管理员");
        setSize(300, 150);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        panel = new JPanel();
        panel.setLayout(new GridLayout(2, 2, 10, 10));
        setContentPane(panel);

        JLabel nameLabel = new JLabel("姓名:");
        panel.add(nameLabel);

        nameField = new JTextField(20);
        panel.add(nameField);

        deleteButton = new JButton("删除");
        panel.add(deleteButton);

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
