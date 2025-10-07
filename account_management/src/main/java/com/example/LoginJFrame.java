package com.example;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

class LoginJFrame extends JFrame implements ActionListener {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new LoginJFrame();
        });
    }

    JTextField usernameField;
    JPasswordField passwordField;
    JButton login = new JButton();
    JButton register = new JButton();

    public LoginJFrame() {
        this.setSize(340, 250);
        this.setTitle("登陆界面");
        this.setAlwaysOnTop(true);
        this.setLocationRelativeTo(null);
        this.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        this.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 10));


        JLabel username = new JLabel("用户名");
        this.getContentPane().add(username);
        usernameField = new JTextField();
        usernameField.setPreferredSize(new Dimension(300, 30));
        this.getContentPane().add(usernameField);


        JLabel password = new JLabel("密码");
        this.getContentPane().add(password);
        passwordField = new JPasswordField();
        passwordField.setPreferredSize(new Dimension(300, 30));
        this.getContentPane().add(passwordField);

        login.setText("登录");
        login.addActionListener(this);
        this.getContentPane().add(login);


        register.setText("前往注册页面");
        register.addActionListener(this);
        this.getContentPane().add(register);


        this.setVisible(true);
    }

    public boolean checkCredentials(String username, String password) {
        try {
            Connection connection = Database.getConnection();
            String query = "SELECT * FROM users WHERE username=? AND password=?";
            PreparedStatement statement = connection.prepareStatement(query);
            statement.setString(1, username);
            statement.setString(2, password);
            ResultSet resultSet = statement.executeQuery();
            return resultSet.next();
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();

        if (source == login) {
            String username = usernameField.getText();
            String password = new String(passwordField.getPassword());

            if (checkCredentials(username, password)) {
                MainFrame mainJFrame = new MainFrame();
                mainJFrame.setVisible(true);
                dispose();
                JOptionPane.showMessageDialog(this, "登陆成功!");
            } else {
                JOptionPane.showMessageDialog(this, "登陆失败，请检查您的用户名或密码");
                usernameField.setText("");
                passwordField.setText("");
            }
        } else if (source == register) {
            RegisterJFrame registerJFrame = new RegisterJFrame();
            registerJFrame.setVisible(true);
            dispose();
        }
    }
}
