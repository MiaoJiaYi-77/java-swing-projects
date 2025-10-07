package com.example;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class RegisterJFrame extends JFrame implements ActionListener {
    JTextField userJTe;//用户名文本框
    JPasswordField jPasswordField;//密码文本框
    JButton register = new JButton();//注册按钮

    public RegisterJFrame() {
        //初始化界面
        initJFrame();
        //初始化标签
        initLabel();
        this.setVisible(true);
    }

    public void initJFrame() {
        //设置桌面的高
        this.setSize(340, 250);
        //设置桌面的标题
        this.setTitle("注册界面");
        //设置界面置顶
        this.setAlwaysOnTop(true);
        //设置界面居中
        this.setLocationRelativeTo(null);
        //设置关闭模式
        this.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        //使用流布局
        this.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 10));
    }

    public void initLabel() {
        JLabel username = new JLabel("用户名");
        //将用户名标签添加到界面中
        this.getContentPane().add(username);
        // 实例化JTextField标签对象
        userJTe = new JTextField();
        Dimension dim1 = new Dimension(300, 30);
        userJTe.setPreferredSize(dim1);//设置除顶级容器组件其他组件的大小
        // 将textName标签添加到窗体上
        this.getContentPane().add(userJTe);

        JLabel password = new JLabel("密码");
        this.getContentPane().add(password);
        //实例化JPasswordField
        this.jPasswordField = new JPasswordField();
        //设置大小
        jPasswordField.setPreferredSize(dim1);
        //添加jPasswordField到窗体上
        this.getContentPane().add(jPasswordField);

        register.setText("注册");
        register.addActionListener(this);

        this.getContentPane().add(register);
    }

    //判断文本框是否为空的方法
    public void judgeEmpty() {
        String user = userJTe.getText();
        String password = new String(jPasswordField.getPassword());
        if (user.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请输入用户名或密码。");
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Connection connection = null;
        PreparedStatement statement = null;

        try {
            judgeEmpty();//调用判断文本框是否为空的方法

            // 建立数据库连接
            connection = DBConnection.getConnection();

            // 准备插入语句
            String query = "INSERT INTO users (username, password) VALUES (?, ?)";
            statement = connection.prepareStatement(query);
            statement.setString(1, userJTe.getText());
            statement.setString(2, String.valueOf(jPasswordField.getPassword()));

            // 执行插入
            int rowsInserted = statement.executeUpdate();
            if (rowsInserted > 0) {
                JOptionPane.showMessageDialog(this, "注册成功!");
            } else {
                JOptionPane.showMessageDialog(this, "注册失败，请重试。");
            }

            //关闭当前界面
            dispose();

            //打开登录界面
            LoginJFrame loginJFrame = new LoginJFrame();
            loginJFrame.setVisible(true);

        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "注册失败，请检查数据库连接和输入的数据。");
        } finally {
            try {
                if (statement != null) statement.close();
                if (connection != null) connection.close();
            } catch (SQLException e1) {
                e1.printStackTrace();
            }
        }
    }
}
