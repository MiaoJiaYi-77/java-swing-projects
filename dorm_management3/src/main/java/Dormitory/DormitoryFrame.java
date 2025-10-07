package Dormitory;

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
import java.util.Vector;

public class DormitoryFrame extends JFrame {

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
        new DormitoryFrame();
    }

    public DormitoryFrame() {
        setTitle("宿舍楼信息管理系统");
        setSize(600, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        panel = new JPanel(new BorderLayout(10, 10));
        setContentPane(panel);

        JLabel titleLabel = new JLabel("宿舍楼信息", JLabel.CENTER);
        titleLabel.setFont(new Font("宋体", Font.BOLD, 25));
        panel.add(titleLabel, BorderLayout.NORTH);

        model = new DefaultTableModel();
        table = new JTable(model);
        model.addColumn("ID");
        model.addColumn("名称");
        model.addColumn("地址");
        model.addColumn("宿舍数");

        addDormitoryButton = new JButton("添加");
        deleteDormitoryButton = new JButton("删除");
        updateDormitoryButton = new JButton("修改");
        findDormitoryButton = new JButton("刷新");
        importDormitoryButton = new JButton("导入");
        exportDormitoryButton = new JButton("导出");
        returnButton = new JButton("返回");

        JPanel buttonPanel = new JPanel(new GridLayout(1, 7, 10, 10));
        buttonPanel.add(addDormitoryButton);
        buttonPanel.add(deleteDormitoryButton);
        buttonPanel.add(updateDormitoryButton);
        buttonPanel.add(findDormitoryButton);
        buttonPanel.add(importDormitoryButton);
        buttonPanel.add(exportDormitoryButton);
        buttonPanel.add(returnButton);

        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        findDormitory();

        setVisible(true);

        // 添加事件监听器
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
                new MainFrame().setVisible(true);
            }
        });

        addDormitoryButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new AddDormitory().setVisible(true);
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
                    new ModifyDormitory().setVisible(true);
                } else {
                    JOptionPane.showMessageDialog(null, "请选择要修改的宿舍楼");
                }
            }
        });

        importDormitoryButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new ImportDormitory().setVisible(true);
                findDormitory();
            }
        });

        exportDormitoryButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new ExportDormitory().setVisible(true);
            }
        });
    }

    private void findDormitory() {
        model.setRowCount(0);

        try (Connection conn = Database.getConnection()) {
            String sql = "SELECT * FROM dormitory";
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getInt("id"));
                row.add(rs.getString("name"));
                row.add(rs.getString("location"));
                row.add(rs.getInt("rooms"));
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
                findDormitory();
            } else {
                JOptionPane.showMessageDialog(this, "删除宿舍楼失败：找不到对应的宿舍楼");
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "删除宿舍楼失败: " + ex.getMessage());
        }
    }
}
