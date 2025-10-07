package com.财志报表管理;

import com.example.Database;
import com.example.MainFrame;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.*;

public class LedgerFrame extends JFrame {
    private JTable table;
    private DefaultTableModel tableModel;

    public LedgerFrame() {
        setTitle("账志报表管理");
        setSize(800, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel panel = new JPanel(new GridLayout(1, 3));
        JButton queryButton = new JButton("查询");
        queryButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                queryLedger();
            }
        });
        panel.add(queryButton);

        JButton addButton = new JButton("添加");
        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new AddLedgerFrame(LedgerFrame.this).setVisible(true);
            }
        });
        panel.add(addButton);

        JButton printButton = new JButton("打印");
        printButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    table.print();
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        });
        panel.add(printButton);

        JButton exportButton = new JButton("导出");
        exportButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                exportLedger();
            }
        });
        panel.add(exportButton);

        // 创建返回主页面按钮
        JButton returnButton = new JButton("返回主页面");
        returnButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // 关闭当前窗口
                dispose();
                // 打开主页面
                new MainFrame().setVisible(true);
            }
        });
        panel.add(returnButton);


        add(panel, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new Object[]{"ID", "账户", "金额", "类型", "日期", "备注"}, 0);
        table = new JTable(tableModel);
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 2) {
                    int selectedRow = table.getSelectedRow();
                    int id = (int) tableModel.getValueAt(selectedRow, 0);
                    String type = (String) tableModel.getValueAt(selectedRow, 3);
                    new EditLedgerFrame(LedgerFrame.this, id, type).setVisible(true);
                }
            }
        });

        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    public void queryLedger() {
        try (Connection conn = Database.getConnection()) {
            String sql = "SELECT i.id, a.name AS account, i.amount, '收入' AS type, i.income_date AS date, i.note " +
                    "FROM income i " +
                    "JOIN accounts a ON i.account_id = a.id " +
                    "UNION ALL " +
                    "SELECT e.id, a.name AS account, e.amount, '支出' AS type, e.expense_date AS date, e.note " +
                    "FROM expense e " +
                    "JOIN accounts a ON e.account_id = a.id";

            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();

            tableModel.setRowCount(0);
            while (rs.next()) {
                int id = rs.getInt("id");
                String account = rs.getString("account");
                double amount = rs.getDouble("amount");
                String type = rs.getString("type");
                Date date = rs.getDate("date");
                String note = rs.getString("note");

                tableModel.addRow(new Object[]{id, account, amount, type, date, note});
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    public void exportLedger() {
        JFileChooser fileChooser = new JFileChooser();
        int result = fileChooser.showSaveDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            try (BufferedWriter bw = new BufferedWriter(new FileWriter(fileChooser.getSelectedFile()))) {
                for (int i = 0; i < tableModel.getRowCount(); i++) {
                    for (int j = 0; j < tableModel.getColumnCount(); j++) {
                        bw.write(tableModel.getValueAt(i, j).toString());
                        if (j < tableModel.getColumnCount() - 1) {
                            bw.write(",");
                        }
                    }
                    bw.newLine();
                }
                JOptionPane.showMessageDialog(this, "导出成功！");
            } catch (IOException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "导出失败: " + ex.getMessage());
            }
        }
    }

    public static void main(String[] args) {
        new LedgerFrame().setVisible(true);
    }
}

