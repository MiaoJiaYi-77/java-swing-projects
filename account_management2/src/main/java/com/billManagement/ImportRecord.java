package com.billManagement;

import com.center.DatabaseConnection;

import javax.swing.*;
import java.awt.*;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class ImportRecord extends JFrame {
    private JButton importButton;

    public ImportRecord() {
        setTitle("导入记录");
        setSize(300, 100);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(null);

        importButton = new JButton("导入");
        importButton.setBounds(100, 30, 100, 30);
        importButton.addActionListener(e -> importRecords());
        add(importButton);
    }

    public void importRecords() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("选择导入文件");
        int userSelection = fileChooser.showOpenDialog(null);

        if (userSelection == JFileChooser.APPROVE_OPTION) {
            try (BufferedReader br = new BufferedReader(new FileReader(fileChooser.getSelectedFile()))) {
                String line;
                try (Connection conn = DatabaseConnection.getConnection()) {
                    conn.setAutoCommit(false);

                    PreparedStatement expenseStmt = conn.prepareStatement(
                            "INSERT INTO expense (amount, account_id, category, expense_date, note) VALUES (?, ?, ?, ?, ?)");
                    PreparedStatement incomeStmt = conn.prepareStatement(
                            "INSERT INTO income (amount, account_id, source, income_date, note) VALUES (?, ?, ?, ?, ?)");

                    br.readLine();
                    while ((line = br.readLine()) != null) {
                        String[] values = line.split(",");
                        if ("expense".equalsIgnoreCase(values[0])) {
                            expenseStmt.setBigDecimal(1, new BigDecimal(values[1]));
                            expenseStmt.setInt(2, Integer.parseInt(values[2]));
                            expenseStmt.setString(3, values[3]);
                            expenseStmt.setDate(4, Date.valueOf(values[4]));
                            expenseStmt.setString(5, values[5]);
                            expenseStmt.addBatch();
                        } else if ("income".equalsIgnoreCase(values[0])) {
                            incomeStmt.setBigDecimal(1, new BigDecimal(values[1]));
                            incomeStmt.setInt(2, Integer.parseInt(values[2]));
                            incomeStmt.setString(3, values[3]);
                            incomeStmt.setDate(4, Date.valueOf(values[4]));
                            incomeStmt.setString(5, values[5]);
                            incomeStmt.addBatch();
                        }
                    }

                    expenseStmt.executeBatch();
                    incomeStmt.executeBatch();
                    conn.commit();
                    JOptionPane.showMessageDialog(null, "记录导入成功！");
                } catch (SQLException ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(null, "导入记录失败: " + ex.getMessage());
                }
            } catch (IOException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(null, "读取文件失败: " + ex.getMessage());
            }
        }
    }

}
