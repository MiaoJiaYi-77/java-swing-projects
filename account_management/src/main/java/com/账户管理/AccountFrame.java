package com.账户管理;

import com.example.Database;
import com.example.MainFrame;


import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;
import java.util.Vector;

public class AccountFrame extends JFrame {

    private JTable table;
    private DefaultTableModel model;

    public AccountFrame() {
        setTitle("账户管理");
        setSize(800, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        // 表格
        model = new DefaultTableModel();
        table = new JTable(model);
        model.addColumn("ID");
        model.addColumn("账户名称");
        model.addColumn("账户类型");
        model.addColumn("余额");

        // 加载数据
        loadAccounts();

        // 面板
        JPanel panel = new JPanel();
        JButton reButton=new JButton("刷新");
        JButton addButton = new JButton("添加账户");
        JButton editButton = new JButton("修改账户");
        JButton deleteButton = new JButton("删除账户");
        JButton importButton = new JButton("导入账户");
        JButton exportButton = new JButton("导出账户");
        JButton returnButton=new JButton("返回主页面");

        reButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
                new AccountFrame().setVisible(true);
            }
        });
        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new AddAccountFrame().setVisible(true);
            }
        });

        editButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int selectedRow = table.getSelectedRow();
                if (selectedRow >= 0) {
                    int accountId = (int) model.getValueAt(selectedRow, 0);
                    new EditAccountFrame(accountId).setVisible(true);
                } else {
                    JOptionPane.showMessageDialog(null, "请选择要修改的账户");
                }
            }
        });

        deleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int selectedRow = table.getSelectedRow();
                if (selectedRow >= 0) {
                    int accountId = (int) model.getValueAt(selectedRow, 0);
                    deleteAccount(accountId);
                    loadAccounts();
                } else {
                    JOptionPane.showMessageDialog(null, "请选择要删除的账户");
                }
            }
        });

        importButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new ImportAccountsFrame().importAccounts();
                loadAccounts();
            }
        });

        exportButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new ExportAccountsFrame().exportAccounts();
            }
        });
        returnButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // 关闭当前窗口
                dispose();
                // 打开主页面
                new MainFrame().setVisible(true);
            }
        });

        panel.add(reButton);
        panel.add(addButton);
        panel.add(editButton);
        panel.add(deleteButton);
        panel.add(importButton);
        panel.add(exportButton);
        panel.add(returnButton);

        add(new JScrollPane(table), BorderLayout.CENTER);
        add(panel, BorderLayout.SOUTH);
    }

    private void loadAccounts() {
        model.setRowCount(0);
        try (Connection conn = Database.getConnection()) {
            String sql = "SELECT * FROM accounts";
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getInt("id"));
                row.add(rs.getString("name"));
                row.add(rs.getString("type"));
                row.add(rs.getBigDecimal("balance"));
                model.addRow(row);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    private void deleteAccount(int accountId) {
        try (Connection conn = Database.getConnection()) {
            String sql = "DELETE FROM accounts WHERE id = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, accountId);
            stmt.executeUpdate();
            JOptionPane.showMessageDialog(this, "账户删除成功！");
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "删除账户失败: " + ex.getMessage());
        }
    }
}

