package com.example;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

class LoginJFrame extends JFrame implements ActionListener {

    public static void main(String[] args) {
            new LoginJFrame();
    }

    JTextField userJTe;//用户名文本框
    JPasswordField jPasswordField;//密码文本框
    JButton login = new JButton();//登陆按钮
    JButton register = new JButton();//注册按钮

    public LoginJFrame() {
        //初始化界面
        initJFrame();
        //添加标签（用户名 密码）
        initLabel();
        //添加按钮（登陆 注册）
        initButton();
        //显示界面
        this.setVisible(true);
    }

    //初始化界面
    public void initJFrame() {
        //设置桌面的高
        this.setSize(340, 250);
        //设置桌面的标题
        this.setTitle("登陆界面");
        //设置界面置顶
        this.setAlwaysOnTop(true);
        //设置界面居中
        this.setLocationRelativeTo(null);
        //设置关闭模式
        this.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        //流布局特点组件位置根据添加的组件顺序来
        // 实例化流式布局类的对象
        this.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 10));
    }

    //添加标签（用户名 密码）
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
        jPasswordField.setPreferredSize(dim1);//设置组件大小
        //添加jPasswordField到窗体上
        this.getContentPane().add(jPasswordField);
    }

    public void initButton() {
        //实例化JButton组件
        login.setText("登录");
        login.addActionListener(this);//绑定动作监听事件
        register.setText("前往注册");
        register.addActionListener(this);//绑定动作监听事件
        this.getContentPane().add(login);//将登陆按钮添加到页面中
        this.getContentPane().add(register);//将前往注册按钮添加到页面中
    }

    public boolean checkCredentials(String username, String password) {
        Connection connection = null;
        PreparedStatement statement = null;
        ResultSet resultSet = null;

        try {
            // 建立数据库连接
            connection = DBConnection.getConnection();
            // 准备查询语句
            String query = "SELECT * FROM users WHERE username=? AND password=?";
            statement = connection.prepareStatement(query);
            statement.setString(1, username);
            statement.setString(2, password);
            // 执行查询
            resultSet = statement.executeQuery();
            // 如果存在结果，则返回true
            return resultSet.next();
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            try {
                if (resultSet != null) resultSet.close();
                if (statement != null) statement.close();
                if (connection != null) connection.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();

        if (source == login) {
            String username = userJTe.getText();
            String password = new String(jPasswordField.getPassword());

            if (checkCredentials(username, password)) {
                //登录成功,打开主界面
                MainJFrame mainJFrame = new MainJFrame();
                mainJFrame.setVisible(true);
                //关闭当前登陆界面
                dispose();
                //产生弹窗
                JOptionPane.showMessageDialog(this, "登陆成功!");

            } else {
                //产生弹窗
                JOptionPane.showMessageDialog(this, "登陆失败，请检查您的用户名或密码");
                userJTe.setText("");
                jPasswordField.setText("");
            }
        } else if (source == register) {
            RegisterJFrame registerJFrame = new RegisterJFrame();
            registerJFrame.setVisible(true);
            //关闭当前登陆界面
            dispose();
        }
    }
}
