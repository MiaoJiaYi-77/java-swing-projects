package com.center;

import java.awt.Container;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
import javax.swing.JRadioButton;
import javax.swing.JTextField;

public class 注册 implements ActionListener,ItemListener {
    private JFrame app;
    private JTextField 用户名,设置密码,确认密码;
    private JRadioButton 男,女;
    private JButton 确认;
    private JDialog 对话;
    public 注册() {
        app=new JFrame("注册");
        app.setSize(190,190);
        app.setLocation(380,240);
        app.setDefaultCloseOperation(app.EXIT_ON_CLOSE);
        Container c=app.getContentPane();
        c.setLayout(new FlowLayout());
        c.add(new JLabel("  用户名"));
        用户名=new JTextField(10);
        c.add(用户名);
        c.add(new JLabel("设置密码"));
        设置密码=new  JTextField(10);
        c.add(设置密码);
        c.add(new JLabel("确认密码"));
        确认密码=new JPasswordField(10);
        c.add(确认密码);
        c.add(new JLabel("性  别"));
        ButtonGroup  性别=new ButtonGroup();
        男=new JRadioButton("男",true);
        性别.add(男);
        c.add(男);
        女=new JRadioButton("女",true);
        性别.add(女);
        c.add(女);
        确认=new JButton("确认");
        c.add(确认);
        确认.addActionListener(this);
        app.setVisible(true);
    }
    public void itemStateChanged(ItemEvent f) {
    }
    public void actionPerformed(ActionEvent e) {
        if(设置密码.getText().equals(确认密码.getText())) {
            if(e.getSource()==确认) {
                Connection con;
                java.sql.Statement st;
                try {
                    Class.forName("com.mysql.idbc.Driver");
                }catch(ClassNotFoundException ce) {
                    System.out.println("SQLException:"+ce.getLocalizedMessage());
                }
                try {
                    con=DriverManager.getConnection("jdbc:mysql://localhost:3306/ip ttm","root","root");
                    st=con.createStatement();
                    String s="";
                    if(男.isSelected())
                        s=男.getText();
                    if(女.isSelected())
                        s=女.getText();
                    String sq="insert into users"+"(id,sex,password)"+"values("+"'"+用户名.getText()+"'"+","+"'"+s+"'"+","+"'"+设置密码.getText()+"'"+")";
                    st.executeUpdate(sq);
                    st.close();
                    con.close();
                    new 登录();
                    app.setVisible(false);
                }
                catch (SQLException f) {
                    System.out.println("SQLException:"+f.getMessage());
                }
            }
        }
        else
        {
            JOptionPane.showMessageDialog(app, "两次输入密码不同，请重新输入","系统提示",JOptionPane.INFORMATION_MESSAGE);
            用户名.setText("");
            设置密码.setText("");
            确认密码.setText("");
            app.setVisible(false);
        }
    }
}
