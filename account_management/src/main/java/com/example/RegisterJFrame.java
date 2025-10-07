package com.example;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class RegisterJFrame extends JFrame implements ActionListener {
    JTextField usernameField;
    JPasswordField passwordField;
    JButton register = new JButton();

    public RegisterJFrame() {
        this.setSize(340, 250);
        this.setTitle("注册界面");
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

        register.setText("注册");
        register.addActionListener(this);
        this.getContentPane().add(register);

        this.setVisible(true);
    }

    public void judgeEmpty() {
        String user = usernameField.getText();
        String password = new String(passwordField.getPassword());
        if (user.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请输入用户名或密码。");
            System.exit(0);
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        try {
            judgeEmpty();

            Connection connection = Database.getConnection();
            String query = "INSERT INTO users (username, password) VALUES (?, ?)";
            PreparedStatement statement = connection.prepareStatement(query);
            statement.setString(1, usernameField.getText());
            statement.setString(2, String.valueOf(passwordField.getPassword()));

            int rowsInserted = statement.executeUpdate();
            if (rowsInserted > 0) {
                JOptionPane.showMessageDialog(this, "注册成功!");
            } else {
                JOptionPane.showMessageDialog(this, "注册失败，请重试。");
            }

            dispose();
            LoginJFrame loginJFrame = new LoginJFrame();
            loginJFrame.setVisible(true);

            statement.close();
            connection.close();

        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "注册失败，请检查数据库连接和输入的数据。");
        }
    }
}
