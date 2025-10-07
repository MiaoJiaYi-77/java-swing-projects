package bill;

import main.DatabaseConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.*;
import java.sql.*;

public class IncomeJPanel extends JPanel {
    private JTable table;
    private DefaultTableModel tableModel;

    public void refreshTable() {
        queryIncome();
        tableModel.fireTableDataChanged();
    }

    public IncomeJPanel() {
        setSize(800, 600);
        setLayout(new BorderLayout());

        // 按钮面板
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new BoxLayout(buttonPanel, BoxLayout.Y_AXIS));

        JButton addButton = new JButton("添加收入");
        JButton editButton = new JButton("修改收入");
        JButton deleteButton = new JButton("删除收入");
        JButton exportButton = new JButton("导出收入");
        JButton importButton = new JButton("导入收入");

        deleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String input = JOptionPane.showInputDialog("请输入要删除的收入记录ID:");
                if (input != null && !input.isEmpty()) {
                    int id = Integer.parseInt(input);
                    deleteIncome(id);
                    refreshTable();
                }
            }
        });

        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new AddIncome(IncomeJPanel.this).setVisible(true);
            }
        });

        editButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int selectedRow = table.getSelectedRow();
                if (selectedRow >= 0) {
                    int id = (int) tableModel.getValueAt(selectedRow, 0);
                    new UpdateIncome(IncomeJPanel.this, id).setVisible(true);
                } else {
                    JOptionPane.showMessageDialog(IncomeJPanel.this, "请选择要修改的记录");
                }
            }
        });

        exportButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                exportIncome();
            }
        });

        importButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                importIncome();
            }
        });

        // 添加按钮到面板
        buttonPanel.add(addButton);
        buttonPanel.add(Box.createRigidArea(new Dimension(0, 0))); // 按钮间隔
        buttonPanel.add(editButton);
        buttonPanel.add(Box.createRigidArea(new Dimension(0, 0)));
        buttonPanel.add(deleteButton);
        buttonPanel.add(Box.createRigidArea(new Dimension(0, 0)));
        buttonPanel.add(exportButton);
        buttonPanel.add(Box.createRigidArea(new Dimension(0, 0)));
        buttonPanel.add(importButton);

        add(buttonPanel, BorderLayout.EAST);

        tableModel = new DefaultTableModel(new Object[]{"ID", "账户", "金额", "来源", "日期", "备注"}, 0);
        table = new JTable(tableModel);
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 2) {
                    int selectedRow = table.getSelectedRow();
                    int id = (int) tableModel.getValueAt(selectedRow, 0);
                    new UpdateIncome(IncomeJPanel.this, id).setVisible(true);
                }
            }
        });

        add(new JScrollPane(table), BorderLayout.CENTER);

        // 加载数据
        queryIncome();
    }

    public void queryIncome() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT i.id, a.name AS account, i.amount, i.source, i.income_date AS date, i.note " +
                    "FROM income i " +
                    "JOIN account a ON i.account_id = a.id";

            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();

            tableModel.setRowCount(0);
            while (rs.next()) {
                int id = rs.getInt("id");
                String account = rs.getString("account");
                double amount = rs.getDouble("amount");
                String source = rs.getString("source");
                Date date = rs.getDate("date");
                String note = rs.getString("note");

                tableModel.addRow(new Object[]{id, account, amount, source, date, note});
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    private void deleteIncome(int incomeId) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "DELETE FROM income WHERE id = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, incomeId);
            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
                JOptionPane.showMessageDialog(this, "收入删除成功！");
            } else {
                JOptionPane.showMessageDialog(this, "没有找到对应的收入记录！");
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "删除收入失败: " + ex.getMessage());
        }
    }

    public void exportIncome() {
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

    public void importIncome() {
        JFileChooser fileChooser = new JFileChooser();
        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            try (BufferedReader br = new BufferedReader(new FileReader(fileChooser.getSelectedFile()))) {
                String line;
                while ((line = br.readLine()) != null) {
                    String[] values = line.split(",");
                    insertIncome(values);
                }
                JOptionPane.showMessageDialog(this, "导入成功！");
                refreshTable();
            } catch (IOException | SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "导入失败: " + ex.getMessage());
            }
        }
    }

    private void insertIncome(String[] values) throws SQLException {
        if (values.length != 6) {
            throw new IllegalArgumentException("CSV格式不正确");
        }

        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "INSERT INTO income (account_id, amount, source, income_date, note) VALUES ((SELECT id FROM account WHERE name = ?), ?, ?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, values[1]);
            stmt.setDouble(2, Double.parseDouble(values[2]));
            stmt.setString(3, values[3]);
            stmt.setDate(4, Date.valueOf(values[4]));
            stmt.setString(5, values[5]);
            stmt.executeUpdate();
        }
    }
}
