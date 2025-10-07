package test;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class LoginFrame extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JComboBox<String> roleComboBox;

    //构造函数,初始化登录界面
    public LoginFrame() {
        setTitle("登陆界面"); //设置窗口标题
        setSize(300, 200); //设置窗口大小
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); //设置窗口关闭行为
        setLocationRelativeTo(null); //将窗口置于屏幕中央
        initComponents(); //初始化界面组件
    }

    //初始化界面组件的方法
    private void initComponents() {
        JPanel panel = new JPanel();
        panel.setLayout(null); //使用空布局管理器

        //创建并设置用户名标签及其位置
        JLabel usernameLabel = new JLabel("用户名:");
        usernameLabel.setBounds(10, 20, 80, 25);
        panel.add(usernameLabel);

        //创建并设置用户名文本框及其位置
        usernameField = new JTextField(20);
        usernameField.setBounds(100, 20, 165, 25);
        panel.add(usernameField);

        //创建并设置密码标签及其位置
        JLabel passwordLabel = new JLabel("密码:");
        passwordLabel.setBounds(10, 50, 80, 25);
        panel.add(passwordLabel);

        //创建并设置密码文本框及其位置
        passwordField = new JPasswordField(20);
        passwordField.setBounds(100, 50, 165, 25);
        panel.add(passwordField);

        //创建并设置身份标签及其位置
        JLabel roleLabel = new JLabel("身份:");
        roleLabel.setBounds(10, 80, 80, 25);
        panel.add(roleLabel);

        //创建并设置身份下拉框及其位置
        roleComboBox = new JComboBox<>(new String[]{"学生", "教师"});
        roleComboBox.setBounds(100, 80, 165, 25);
        panel.add(roleComboBox);

        //创建并设置登录按钮及其位置
        JButton loginButton = new JButton("登陆");
        loginButton.setBounds(50, 130, 80, 25);
        panel.add(loginButton);

        //登陆按钮的事件监听器
        loginButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    login(); //调用登陆方法
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(LoginFrame.this, "登陆失败，请稍后重试或联系管理员");
                    ex.printStackTrace(); //输出异常信息到控制台
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(LoginFrame.this, "登陆失败，请稍后重试或联系管理员");
                    ex.printStackTrace();
                }
            }
        });

        //创建并设置注册按钮及其位置
        JButton registerButton = new JButton("注册");
        registerButton.setBounds(160, 130, 80, 25);
        panel.add(registerButton);

        //注册按钮的事件监听器
        registerButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    register(); //调用注册方法
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(LoginFrame.this, "注册失败，请稍后重试或联系管理员");
                    ex.printStackTrace(); //输出异常信息到控制台，便于调试
                }
            }
        });

        //将面板添加到窗口内容面板中
        getContentPane().add(panel);
    }

    //登陆方法
    private void login() throws Exception {
        String username = usernameField.getText(); // 获取用户名
        String password = new String(passwordField.getPassword()); // 获取密码
        String role = (String) roleComboBox.getSelectedItem(); // 获取身份

        Connection connection = null;
        PreparedStatement statement = null;
        ResultSet resultSet = null;

        try {
            connection = DatabaseConnection.getConnection(); //获取数据库连接
            String sql = "SELECT * FROM users WHERE username = ? AND password = ? AND role = ?";
            statement = connection.prepareStatement(sql);
            //设置查询参数
            statement.setString(1, username);
            statement.setString(2, password);
            statement.setString(3, role);

            resultSet = statement.executeQuery(); //执行查询

            if (resultSet.next()) { //如果查询结果不为空，表示登陆成功
                JOptionPane.showMessageDialog(this, "登陆成功！");
                if (role.equals("学生")) {
                    new StudentJFrame(username).setVisible(true); //打开学生界面
                } else {
                    new TeacherJFrame(username).setVisible(true); //打开教师界面
                }
                this.dispose(); //关闭登陆界面
            } else { //如果查询结果为空，表示用户名或密码不正确
                JOptionPane.showMessageDialog(this, "用户名或密码不正确");
            }
        } finally {
            //关闭数据库资源
            try {
                if (resultSet != null) {
                    resultSet.close();
                }
                if (statement != null) {
                    statement.close();
                }
                if (connection != null) {
                    connection.close();
                }
            } catch (SQLException ex) {
                ex.printStackTrace(); //输出异常信息到控制台，便于调试
            }
        }
    }

    // 注册方法
    private void register() throws SQLException {
        String username = usernameField.getText(); //获取用户名
        String password = new String(passwordField.getPassword()); //获取密码
        String role = (String) roleComboBox.getSelectedItem(); //获取身份

        if (username.isEmpty() || password.isEmpty()) { //检查用户名和密码是否为空
            JOptionPane.showMessageDialog(this, "用户名和密码不能为空");
            return;
        }

        Connection connection = null;
        PreparedStatement statement = null;

        try {
            connection = DatabaseConnection.getConnection(); //获取数据库连接
            String sql = "INSERT INTO users (username, password, role) VALUES (?, ?, ?)";
            statement = connection.prepareStatement(sql);
            //设置插入参数
            statement.setString(1, username);
            statement.setString(2, password);
            statement.setString(3, role);

            int rowsInserted = statement.executeUpdate(); //执行插入操作
            if (rowsInserted > 0) {
                JOptionPane.showMessageDialog(this, "注册成功！请使用新账号登陆");
            } else {
                JOptionPane.showMessageDialog(this, "注册失败，请重试");
            }
        } finally {
            //关闭数据库资源
            try {
                if (statement != null) {
                    statement.close();
                }
                if (connection != null) {
                    connection.close();
                }
            } catch (SQLException ex) {
                ex.printStackTrace(); //输出异常信息到控制台
            }
        }
    }

    public static void main(String[] args) {
        new LoginFrame().setVisible(true); //创建并显示登陆界面
    }
}
