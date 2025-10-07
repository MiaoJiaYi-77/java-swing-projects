package finance;

import main.DatabaseConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.*;

public class FinanceJPanel extends JPanel {
    private JTable table;
    private DefaultTableModel tableModel;

    public FinanceJPanel() {
        setLayout(new BorderLayout());

        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new BoxLayout(buttonPanel, BoxLayout.Y_AXIS));

        JButton addButton = new JButton("添加");
        JButton editButton = new JButton("修改");
        JButton printButton = new JButton("打印");
        JButton exportButton = new JButton("导出");

        // 添加按钮的动作监听器
        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new AddFinance(FinanceJPanel.this).setVisible(true);
            }
        });

        editButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int selectedRow = table.getSelectedRow();
                if (selectedRow >= 0) {
                    int id = (int) tableModel.getValueAt(selectedRow, 0);
                    String type = (String) tableModel.getValueAt(selectedRow, 3);
                    new UpdateFinance(FinanceJPanel.this, id, type).setVisible(true);
                } else {
                    JOptionPane.showMessageDialog(FinanceJPanel.this, "请选择要修改的记录");
                }
            }
        });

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

        exportButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                exportLedger();
            }
        });

        // 添加按钮到按钮面板
        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(printButton);
        buttonPanel.add(exportButton);

        // 将按钮面板添加到布局的东侧
        add(buttonPanel, BorderLayout.EAST);

        // 创建表格模型和表格
        tableModel = new DefaultTableModel(new Object[]{"ID", "账户", "金额", "类型", "日期", "科目"}, 0);
        table = new JTable(tableModel);
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 2) {
                    int selectedRow = table.getSelectedRow();
                    int id = (int) tableModel.getValueAt(selectedRow, 0);
                    String type = (String) tableModel.getValueAt(selectedRow, 3);
                    new UpdateFinance(FinanceJPanel.this, id, type).setVisible(true);
                }
            }
        });

        add(new JScrollPane(table), BorderLayout.CENTER);

        // 加载数据
        queryLedger();
    }

    // 查询总账数据的方法
    public void queryLedger() {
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
        }
    }

    // 导出总账数据的方法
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
}
