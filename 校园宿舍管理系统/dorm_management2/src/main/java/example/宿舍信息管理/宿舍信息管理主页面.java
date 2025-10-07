package example.宿舍信息管理;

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

public class 宿舍信息管理主页面 extends JFrame {
    public static void main(String[] args) {
        new 宿舍信息管理主页面().setVisible(true);
    }

    private JPanel mainPanel;
    private JButton addButton;
    private JButton deleteButton;
    private JButton findButton;
    private JButton updateButton;
    private JButton importButton;
    private JButton exportButton;
    private JButton returnButton;
    private JTable table;
    private DefaultTableModel model;

    public 宿舍信息管理主页面() {
        setTitle("宿舍信息管理系统");
        setSize(900, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        mainPanel = new JPanel(new BorderLayout());
        setContentPane(mainPanel);

        model = new DefaultTableModel();
        table = new JTable(model);
        model.addColumn("宿舍ID");
        model.addColumn("宿舍楼ID");
        model.addColumn("宿舍号");
        model.addColumn("最大容纳量");

        mainPanel.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new GridLayout(1, 7, 10, 10));
        addButton = new JButton("添加宿舍信息");
        deleteButton = new JButton("删除宿舍信息");
        findButton = new JButton("查找宿舍信息");
        updateButton = new JButton("修改宿舍信息");
        importButton = new JButton("导入宿舍信息");
        exportButton = new JButton("导出宿舍信息");
        returnButton = new JButton("返回主页面");

        buttonPanel.add(addButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(findButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(importButton);
        buttonPanel.add(exportButton);
        buttonPanel.add(returnButton);

        mainPanel.add(buttonPanel, BorderLayout.NORTH);

        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new 增加宿舍().setVisible(true);
            }
        });

        deleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new 删除宿舍().setVisible(true);
            }
        });

        findButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                findRoom();
            }
        });

        updateButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new 修改宿舍().setVisible(true);
            }
        });

        importButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new 导入宿舍().setVisible(true);
            }
        });

        exportButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new 导出宿舍().setVisible(true);
            }
        });

        returnButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
                new 主界面().setVisible(true);
            }
        });

        findRoom();

        setVisible(true);
    }

    private void findRoom() {
        model.setRowCount(0);

        try (Connection conn = Database.getConnection()) {
            String sql = "SELECT * FROM room";
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                int id = rs.getInt("id");
                int dormitoryId = rs.getInt("dormitory_id");
                String roomNumber = rs.getString("room_number");
                int capacity = rs.getInt("capacity");
                model.addRow(new Object[]{id, dormitoryId, roomNumber, capacity});
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "查询宿舍信息失败: " + ex.getMessage());
        }
    }
}
