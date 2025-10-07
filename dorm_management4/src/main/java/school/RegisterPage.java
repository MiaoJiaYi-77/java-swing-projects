package school;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class RegisterPage extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JTextField nameField;

    public RegisterPage() {
        setTitle("注册");
        setSize(300, 200);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(4, 2));
        JLabel usernameLabel = new JLabel("用户名:");
        JLabel passwordLabel = new JLabel("密码:");
        JLabel nameLabel = new JLabel("姓名:");
        usernameField = new JTextField();
        passwordField = new JPasswordField();
        nameField = new JTextField();

        panel.add(usernameLabel);
        panel.add(usernameField);
        panel.add(passwordLabel);
        panel.add(passwordField);
        panel.add(nameLabel);
        panel.add(nameField);

        JButton registerButton = new JButton("注册");

        panel.add(registerButton);

        add(panel);

        registerButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String username = usernameField.getText();
                String password = new String(passwordField.getPassword());
                String name = nameField.getText();

                User user = new User(username, password, name);
                UserDAO userDAO = new UserDAO();
                if (userDAO.addUser(user)) {
                    JOptionPane.showMessageDialog(null, "注册成功");
                    dispose();
                } else {
                    JOptionPane.showMessageDialog(null, "注册失败");
                }
            }
        });
    }
}
