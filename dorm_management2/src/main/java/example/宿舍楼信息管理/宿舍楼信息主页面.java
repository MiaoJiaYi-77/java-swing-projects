package example.宿舍楼信息管理;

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
import java.util.Vector;

public class 宿舍楼信息主页面 extends JFrame {

    private JPanel panel;
    private JButton addDormitoryButton;
    private JButton deleteDormitoryButton;
    private JButton updateDormitoryButton;
    private JButton findDormitoryButton;
    private JButton importDormitoryButton;
    private JButton exportDormitoryButton;
    private JButton returnButton;

    private JTable table;
    private DefaultTableModel model;

    public static void main(String[] args) {
        new 宿舍楼信息主页面();
    }

    public 宿舍楼信息主页面() {
        setTitle("宿舍楼信息管理系统");
        setSize(900, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        panel = new JPanel();
        setContentPane(panel);
        panel.setLayout(new BorderLayout());

        model = new DefaultTableModel();
        table = new JTable(model);
        model.addColumn("ID");
        model.addColumn("宿舍楼名称");
        model.addColumn("宿舍楼地址");
        model.addColumn("宿舍楼电话");

        addDormitoryButton = new JButton("添加宿舍楼信息");
        deleteDormitoryButton = new JButton("删除宿舍楼信息");
        updateDormitoryButton = new JButton("修改宿舍楼信息");
        findDormitoryButton=new JButton("查找宿舍楼信息");
        importDormitoryButton = new JButton("导入宿舍楼信息");
        exportDormitoryButton = new JButton("导出宿舍楼信息");
        returnButton = new JButton("返回主页面");

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(addDormitoryButton);
        buttonPanel.add(deleteDormitoryButton);
        buttonPanel.add(updateDormitoryButton);
        buttonPanel.add(findDormitoryButton);
        buttonPanel.add(importDormitoryButton);
        buttonPanel.add(exportDormitoryButton);
        buttonPanel.add(returnButton);

        findDormitoryButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                findDormitory();
            }
        });


        returnButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
                new 主界面().setVisible(true);
            }
        });

        addDormitoryButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new 增加宿舍楼().setVisible(true);
            }
        });

        deleteDormitoryButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int selectedRow = table.getSelectedRow();
                if (selectedRow >= 0) {
                    int dormitoryId = (int) model.getValueAt(selectedRow, 0);
                    deleteDormitory(dormitoryId);
                } else {
                    JOptionPane.showMessageDialog(null, "请选择要删除的宿舍楼");
                }
            }
        });

        updateDormitoryButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int selectedRow = table.getSelectedRow();
                if (selectedRow >= 0) {
                    int dormitoryId = (int) model.getValueAt(selectedRow, 0);
                    new 修改宿舍楼().setVisible(true);
                } else {
                    JOptionPane.showMessageDialog(null, "请选择要修改的宿舍楼");
                }
            }
        });

        importDormitoryButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new 导入宿舍楼().setVisible(true);
                findDormitory(); // 重新加载数据
            }
        });

        exportDormitoryButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new 导出宿舍楼().setVisible(true);
            }
        });

        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        // 初始化时加载宿舍楼信息
        findDormitory();

        setVisible(true);
    }

    private void findDormitory() {
        model.setRowCount(0); // 清空现有行

        try (Connection conn = Database.getConnection()) {
            String sql = "SELECT * FROM dormitory";
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getInt("id"));
                row.add(rs.getString("name"));
                row.add(rs.getString("location"));
                row.add(rs.getInt("total_rooms"));
                model.addRow(row);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "查询宿舍楼信息失败: " + ex.getMessage());
        }
    }

    private void deleteDormitory(int dormitoryId) {
        try (Connection conn = Database.getConnection()) {
            String sql = "DELETE FROM dormitory WHERE id = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, dormitoryId);
            int affectedRows = stmt.executeUpdate();
            if (affectedRows > 0) {
                JOptionPane.showMessageDialog(this, "宿舍楼删除成功！");
                findDormitory(); // 重新加载数据
            } else {
                JOptionPane.showMessageDialog(this, "删除宿舍楼失败：找不到对应的宿舍楼");
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "删除宿舍楼失败: " + ex.getMessage());
        }
    }
}
