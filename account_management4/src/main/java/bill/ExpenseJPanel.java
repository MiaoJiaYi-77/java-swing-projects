package bill;

import main.DatabaseConnection;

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

public class ExpenseJPanel extends JPanel {
    public void refreshTable() {
        loadExpenses();
        expenseModel.fireTableDataChanged();
    }
    private JTable expenseTable;
    private DefaultTableModel expenseModel;

    public ExpenseJPanel() {
        setLayout(new BorderLayout());

        // 支出表格模型
        expenseModel = new DefaultTableModel();
        expenseTable = new JTable(expenseModel);
        expenseModel.addColumn("ID");
        expenseModel.addColumn("金额");
        expenseModel.addColumn("账户ID");
        expenseModel.addColumn("分类");
        expenseModel.addColumn("日期");
        expenseModel.addColumn("科目");

        // 加载数据
        loadExpenses();

        // 面板
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS)); // 设置为垂直布局

        JButton addExpenseButton = new JButton("添加支出");
        JButton editExpenseButton = new JButton("修改支出");
        JButton deleteExpenseButton = new JButton("删除支出");
        JButton exportButton = new JButton("导出记录");
        JButton importButton = new JButton("导入记录");

        addExpenseButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new AddExpense(ExpenseJPanel.this).setVisible(true);
            }
        });


        editExpenseButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String input = JOptionPane.showInputDialog("请输入要修改的支出记录ID:");
                if (input != null && !input.isEmpty()) {
                    int id = Integer.parseInt(input);
                    new UpdateExpense(ExpenseJPanel.this,id).setVisible(true);
                }
            }
        });


        deleteExpenseButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String input = JOptionPane.showInputDialog("请输入要删除的支出记录ID:");
                if (input != null && !input.isEmpty()) {
                    int id = Integer.parseInt(input);
                    deleteExpense(id);
                }
            }
        });


        exportButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new ExportExpense().exportRecords();
            }
        });

        importButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new ImportExpense().importRecords();
            }
        });

        panel.add(addExpenseButton);
        panel.add(editExpenseButton);
        panel.add(deleteExpenseButton);
        panel.add(exportButton);
        panel.add(importButton);

        add(new JScrollPane(expenseTable), BorderLayout.CENTER);
        add(panel, BorderLayout.EAST); // 将按钮面板添加到布局的东侧
    }

    private void loadExpenses() {
        expenseModel.setRowCount(0);
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT * FROM expense";
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getInt("id"));
                row.add(rs.getBigDecimal("amount"));
                row.add(rs.getInt("account_id"));
                row.add(rs.getString("category"));
                row.add(rs.getDate("expense_date"));
                row.add(rs.getString("note"));
                expenseModel.addRow(row);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    private void deleteExpense(int expenseId) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "DELETE FROM expense WHERE id = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, expenseId);
            stmt.executeUpdate();
            JOptionPane.showMessageDialog(this, "支出删除成功！");
            loadExpenses(); // 刷新表格数据
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "删除支出失败: " + ex.getMessage());
        }
    }



}
