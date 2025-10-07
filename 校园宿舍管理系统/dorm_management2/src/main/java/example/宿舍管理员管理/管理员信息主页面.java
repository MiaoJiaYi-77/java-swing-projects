package example.宿舍管理员管理;

import example.管理员登陆.Database;
import example.管理员登陆.主界面;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class 管理员信息主页面 extends JFrame {
    public static void main(String[] args) {
        new 管理员信息主页面().setVisible(true);
    }

    private JPanel mainPanel;
    private JButton addButton;
    private JButton deleteButton;
    private JButton findButton;
    private JButton updateButton;
    private JButton returnButton;
    private JTable table;
    private DefaultTableModel model;

    public 管理员信息主页面() {
        setTitle("宿舍管理员管理系统");
        setSize(600, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        mainPanel = new JPanel(new BorderLayout());
        setContentPane(mainPanel);

        model = new DefaultTableModel();
        table = new JTable(model);
        model.addColumn("管理员ID");
        model.addColumn("姓名");
        model.addColumn("联系方式");
        model.addColumn("所属宿舍楼ID");

        mainPanel.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new GridLayout(1, 5, 10, 10));
        addButton = new JButton("添加管理员");
        deleteButton = new JButton("删除管理员");
        findButton = new JButton("查找管理员");
        updateButton = new JButton("修改管理员");
        returnButton = new JButton("返回主页面");

        buttonPanel.add(addButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(findButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(returnButton);

        mainPanel.add(buttonPanel, BorderLayout.NORTH);

        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new 增加管理员().setVisible(true);
            }
        });

        deleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new 删除管理员().setVisible(true);
            }
        });

        findButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                findAdmin();
            }
        });

        updateButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new 修改管理员().setVisible(true);
            }
        });

        returnButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
                new 主界面().setVisible(true);
            }
        });

        findAdmin();

        setVisible(true);
    }

    private void findAdmin() {
        model.setRowCount(0);

        try (Connection conn = Database.getConnection()) {
            String sql = "SELECT * FROM admin";
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                int id = rs.getInt("id");
                String name = rs.getString("name");
                String contact = rs.getString("contact");
                int dormitoryId = rs.getInt("dormitory_id");
                model.addRow(new Object[]{id, name, contact, dormitoryId});
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "查询管理员信息失败: " + ex.getMessage());
        }
    }
}
