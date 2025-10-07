package com.financialManagement;

import com.center.DatabaseConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.print.PrinterException;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.*;

public class FindFinance extends JFrame {
    private JTable table;
    private DefaultTableModel tableModel;

    public FindFinance() {
        setTitle("查询账志报表");
        setSize(800, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel panel = new JPanel(new BorderLayout());

        tableModel = new DefaultTableModel(new Object[]{"ID", "账户", "金额", "类型", "日期", "备注"}, 0);
        table = new JTable(tableModel);

        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);

        JButton exportButton = new JButton("导出");
        exportButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                exportLedger();
            }
        });
        panel.add(exportButton, BorderLayout.SOUTH);

        JButton printButton = new JButton("打印");
        printButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    boolean complete = table.print();
                    if (complete) {
                        JOptionPane.showMessageDialog(FindFinance.this, "打印成功！");
                    } else {
                        JOptionPane.showMessageDialog(FindFinance.this, "打印被取消或失败！", "打印", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (PrinterException ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(FindFinance.this, "打印失败: " + ex.getMessage(), "打印", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        panel.add(printButton, BorderLayout.NORTH);

        add(panel);

        queryLedger();
    }

    private void queryLedger() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT i.id, a.name AS account, i.amount, '收入' AS type, i.income_date AS date, i.note " +
                    "FROM income i " +
                    "JOIN account a ON i.account_id = a.id " +
                    "UNION ALL " +
                    "SELECT e.id, a.name AS account, e.amount, '支出' AS type, e.expense_date AS date, e.note " +
                    "FROM expense e " +
                    "JOIN account a ON e.account_id = a.id";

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
            JOptionPane.showMessageDialog(this, "查询失败: " + ex.getMessage());
        }
    }

    private void exportLedger() {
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

}
