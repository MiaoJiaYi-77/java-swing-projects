package account;

import log.Database;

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

public class Account extends JPanel {

    private JTable table;
    private DefaultTableModel model;

    public Account() {
        setSize(800, 600);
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
        JButton addButton = new JButton("添加账户");
        JButton editButton = new JButton("修改账户");
        JButton deleteButton = new JButton("删除账户");
        JButton importButton = new JButton("导入账户");
        JButton exportButton = new JButton("导出账户");

        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new Add(Account.this).setVisible(true);
            }
        });

        editButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int selectedRow = table.getSelectedRow();
                if (selectedRow >= 0) {
                    int accountId = (int) model.getValueAt(selectedRow, 0);
                    new Edit(Account.this, accountId).setVisible(true);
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
                } else {
                    JOptionPane.showMessageDialog(null, "请选择要删除的账户");
                }
            }
        });

        importButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new Import().importAccounts();
                queryLedger(); // 导入后重新加载数据
            }
        });

        exportButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new Export().exportAccounts();
            }
        });

        panel.add(addButton);
        panel.add(editButton);
        panel.add(deleteButton);
        panel.add(importButton);
        panel.add(exportButton);

        add(new JScrollPane(table), BorderLayout.CENTER);
        add(panel, BorderLayout.SOUTH);
    }

    public void queryLedger() {
        loadAccounts(); // 查询数据时重新加载账户数据
    }

    private void loadAccounts() {
        model.setRowCount(0);
        try (Connection conn = Database.getConnection()) {
            String sql = "SELECT * FROM account";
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
            String sql = "DELETE FROM account WHERE id = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, accountId);
            stmt.executeUpdate();
            JOptionPane.showMessageDialog(this, "账户删除成功！");
            queryLedger(); // 删除后重新加载数据
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "删除账户失败: " + ex.getMessage());
        }
    }
}
