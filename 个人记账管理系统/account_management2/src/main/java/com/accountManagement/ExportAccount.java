package com.accountManagement;

import com.center.DatabaseConnection;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ExportAccount extends JFrame {
    public ExportAccount() {
        setTitle("导出账户");
        setSize(300, 150);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(null);  // 使用绝对布局

        JButton exportButton = new JButton("导出");
        exportButton.setBounds(100, 50, 100, 30);  // 设置位置和大小
        exportButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // 导出到文件
                Connection connection = null;
                PrintWriter writer = null;
                try {
                    connection = DatabaseConnection.getConnection();
                    String sql = "SELECT * FROM account";
                    PreparedStatement statement = connection.prepareStatement(sql);
                    ResultSet resultSet = statement.executeQuery();

                    JFileChooser fileChooser = new JFileChooser();
                    fileChooser.setDialogTitle("选择保存位置");
                    int userSelection = fileChooser.showSaveDialog(ExportAccount.this);

                    if (userSelection == JFileChooser.APPROVE_OPTION) {
                        String filePath = fileChooser.getSelectedFile().getAbsolutePath();
                        if (!filePath.toLowerCase().endsWith(".csv")) {
                            filePath += ".csv";
                        }

                        writer = new PrintWriter(new FileWriter(filePath));
                        while (resultSet.next()) {
                            String id = resultSet.getString("id");
                            String name = resultSet.getString("name");
                            String type = resultSet.getString("type");
                            String balance = resultSet.getString("balance");

                            writer.println(id + "," + name + "," + type + "," + balance);
                        }

                        JOptionPane.showMessageDialog(ExportAccount.this, "账户导出成功！");
                        dispose();
                    }

                } catch (SQLException | IOException ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(ExportAccount.this, "导出账户失败：" + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
                } finally {
                    try {
                        if (writer != null) {
                            writer.close();
                        }
                        if (connection != null) {
                            connection.close();
                        }
                    } catch (SQLException ex) {
                        ex.printStackTrace();
                    }
                }
            }
        });

        add(exportButton);
    }


}
