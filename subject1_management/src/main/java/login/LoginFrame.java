package login;
import database.Database;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class LoginFrame extends JFrame implements ActionListener {
    private JLabel username = new JLabel("用户名：");
    private JTextField usernameJTe = new JTextField(15);
    private JLabel password = new JLabel("密码：");
    private JPasswordField passwordJPa = new JPasswordField(15);
    private JButton denglu = new JButton("登录");
    private JButton zhuce = new JButton("注册");

    public LoginFrame() {
        super("登录界面");
        this.setSize(240, 200);
        this.setLayout(new FlowLayout());
        add(username);
        add(usernameJTe);
        add(password);
        add(passwordJPa);
        add(zhuce);
        add(denglu);
        denglu.addActionListener(this);
        zhuce.addActionListener(this);
        setVisible(true);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
    }

    public static void main(String[] args) {
        new LoginFrame();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == zhuce) {
            // 用户注册过程
            String u = usernameJTe.getText();
            String p = String.valueOf(passwordJPa.getPassword());

            try (Connection conn = Database.getConnection()) {
                String sql = "INSERT INTO users (username, password) VALUES (?, ?)";
                PreparedStatement pstmt = conn.prepareStatement(sql);
                pstmt.setString(1, u);
                pstmt.setString(2, p);
                pstmt.executeUpdate();
                JOptionPane.showMessageDialog(null, "注册成功");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(null, "注册失败: " + ex.getMessage());
            }
        } else if (e.getSource() == denglu) {
            // 用户登录过程
            String u = usernameJTe.getText();
            String p = String.valueOf(passwordJPa.getPassword());

            try (Connection conn = Database.getConnection()) {
                String sql = "SELECT * FROM users WHERE username = ? AND password = ?";
                PreparedStatement pstmt = conn.prepareStatement(sql);
                pstmt.setString(1, u);
                pstmt.setString(2, p);
                ResultSet rs = pstmt.executeQuery();

                if (rs.next()) {
                    new MainPage();
                    dispose(); // 关闭登录窗口
                } else {
                    JOptionPane.showMessageDialog(null, "登录失败");
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(null, "登录失败: " + ex.getMessage());
            }
        }
    }
}
