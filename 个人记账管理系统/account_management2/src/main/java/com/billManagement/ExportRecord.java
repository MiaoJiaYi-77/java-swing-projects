package com.billManagement;

import com.center.DatabaseConnection;

import javax.swing.*;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class ExportRecord {
    public void exportRecords() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("选择导出文件路径");
        int userSelection = fileChooser.showSaveDialog(null);

        if (userSelection == JFileChooser.APPROVE_OPTION) {
            try (Connection conn = DatabaseConnection.getConnection();
                 Statement stmt = conn.createStatement();
                 FileWriter csvWriter = new FileWriter(fileChooser.getSelectedFile() + ".csv")) {

                ResultSet rs = stmt.executeQuery(
                        "SELECT 'expense' AS type, amount, account_id, category, expense_date, note FROM expense " +
                                "UNION ALL " +
                                "SELECT 'income', amount, account_id, source, income_date, note FROM income");

                csvWriter.append("类型,金额,账户,类别/来源,日期,备注\n");
                while (rs.next()) {
                    csvWriter.append(rs.getString("type"))
                            .append(",")
                            .append(rs.getString("amount"))
                            .append(",")
                            .append(rs.getString("account_id"))
                            .append(",")
                            .append(rs.getString("category") != null ? rs.getString("category") : rs.getString("source"))
                            .append(",")
                            .append(rs.getString("expense_date") != null ? rs.getString("expense_date") : rs.getString("income_date"))
                            .append(",")
                            .append(rs.getString("note") != null ? rs.getString("note") : "")
                            .append("\n");
                }

                JOptionPane.showMessageDialog(null, "记录导出成功！");
            } catch (SQLException | IOException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(null, "导出记录失败: " + ex.getMessage());
            }
        }
    }

}
