package room;

import log.Database;
import log.MainFrame;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class RoomFrame extends JFrame {
    public static void main(String[] args) {
        new RoomFrame().setVisible(true);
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

    public RoomFrame() {
        setTitle("宿舍信息管理系统");
        setSize(600, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        mainPanel = new JPanel(new BorderLayout());
        setContentPane(mainPanel);

        JLabel titleLabel = new JLabel("宿舍信息", JLabel.CENTER);
        titleLabel.setFont(new Font("宋体", Font.BOLD, 25));
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        model = new DefaultTableModel();
        table = new JTable(model);
        model.addColumn("宿舍的ID");
        model.addColumn("宿舍楼的ID");
        model.addColumn("宿舍号");
        model.addColumn("可容纳人数");

        mainPanel.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new GridLayout(1, 7, 10, 10));
        addButton = new JButton("添加");
        deleteButton = new JButton("删除");
        findButton = new JButton("刷新");
        updateButton = new JButton("修改");
        importButton = new JButton("导入");
        exportButton = new JButton("导出");
        returnButton = new JButton("返回");

        buttonPanel.add(addButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(findButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(importButton);
        buttonPanel.add(exportButton);
        buttonPanel.add(returnButton);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new AddRoom().setVisible(true);
            }
        });

        deleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new DeleteRoom().setVisible(true);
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
                new ModifyRoom().setVisible(true);
            }
        });

        importButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new ImportRoom().setVisible(true);
            }
        });

        exportButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new ExportRoom().setVisible(true);
            }
        });

        returnButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
                new MainFrame().setVisible(true);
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
