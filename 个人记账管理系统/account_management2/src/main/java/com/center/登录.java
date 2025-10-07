package com.center;

import java.awt.Container;
import java.awt.FlowLayout;
import java.awt.Label;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

public class 登录 implements ActionListener {
    private JFrame app;
    private JButton 登录,清除,注册,重新输入,退出;
    private JLabel 用户账号,用户密码;
    private JTextField 用户名;
    private JPasswordField 密码;
    private JDialog 提醒;
    private int message=0;
    public 登录() {
        app=new JFrame("个人记账管理系统");
        app.setSize(200,200);
        app.setLocation(460,200);
        app.setDefaultCloseOperation(app.EXIT_ON_CLOSE);
        Container c=app.getContentPane();
        c.setLayout(new FlowLayout());
        用户账号=new JLabel("用户账号");
        c.add(用户账号);
        用户名=new JTextField(10);
        c.add(用户名);
        用户密码=new JLabel("用户密码");
        c.add(用户密码);
        密码=new JPasswordField(10);
        c.add(密码);
        登录=new JButton("登录");
        c.add(登录);
        登录.addActionListener(this);
        清除=new JButton("清除");
        c.add(清除);
        清除.addActionListener(this);
        提醒=new JDialog();
        提醒.setSize(440,100);
        提醒.setLocation(app.getX()+100,app.getY()+100);
        提醒.setLayout(new FlowLayout());
        提醒.add(new Label("重新输入还是退出"));
        重新输入=new JButton("重新输入");
        重新输入.addActionListener(this);
        提醒.add(重新输入);
        退出=new JButton("退出");
        提醒.add(退出);
        退出.addActionListener(this);
        c.add(new JLabel("如果还没注册，请注册"));
        注册=new JButton("注册");
        c.add(注册);
        注册.addActionListener(this);
        app.setVisible(true);
    }
    public void actionPerformed(ActionEvent e) {
        if(e.getSource()==登录) {
            Connection con;
            java.sql.Statement stmt;
            ResultSet rs;
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
            }catch(ClassNotFoundException f) {
                System.out.println("SQLException:"+f.getLocalizedMessage());
            }
            try {
                con=DriverManager.getConnection("jdbc:mysql://localhost:3306/accounts","root","04200226a");
                stmt=con.createStatement();
                rs= stmt.executeQuery("select * from users");
                while(rs.next()) {
                    String st1=rs.getString("username");
                    String st2=rs.getString("password");
                    char[] ps=密码.getPassword();
                    String st3="";
                    for(int i=0;i<ps.length;i++)
                        st3+=ps[i];
                    if((用户名.getText().equals(st1))&&(st3.equals(st2))) {
                        message=1;
                        new MainJFrame().setVisible(true);
                        app.setVisible(false);
                        rs.close();
                        stmt.close();
                        con.close();
                        break;
                    }
                }
                if(message==0) {
                    JOptionPane.showMessageDialog(app,"输入的账号或密码有误，请重新输入","系统提示",JOptionPane.ERROR_MESSAGE);
                }
                con.close();
            }catch(SQLException f) {
                System.out.println(f);
            }
        }
        if(e.getSource()==清除) {
            提醒.setVisible(true);
        }
        if(e.getSource()==退出) {
            System.exit(0);
        }
        if(e.getSource()==重新输入) {
            用户名.setText("");
            密码.setText("");
            提醒.setVisible(false);
        }
        if(e.getSource()==注册) {
            new 注册();
            app.setVisible(false);
        }
    }
    public static void main(String[] args) {
        new 登录();
    }
}
