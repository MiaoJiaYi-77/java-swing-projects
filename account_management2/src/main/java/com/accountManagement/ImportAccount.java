package com.accountManagement;

import com.center.DatabaseConnection;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class ImportAccount extends JFrame {
    private JTextArea importTextArea;

    public ImportAccount() {
        setTitle("导入账户");
        setSize(400, 200);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(null);  // 使用绝对布局

        JButton importButton = new JButton("导入");
        importButton.setBounds(150, 70, 100, 30);  // 设置按钮位置和大小
        importButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                JFileChooser fileChooser = new JFileChooser();
                fileChooser.setDialogTitle("选择要导入的文件");
                int userSelection = fileChooser.showOpenDialog(ImportAccount.this);

                if (userSelection == JFileChooser.APPROVE_OPTION) {
                    File fileToImport = fileChooser.getSelectedFile();
                    importAccountsFromFile(fileToImport);
                }
            }
        });

        add(importButton);
    }

    private void importAccountsFromFile(File file) {
        Connection connection = null;
        BufferedReader reader = null;
        try {
            connection = DatabaseConnection.getConnection();
            String sql = "INSERT INTO account (name, type, balance) VALUES (?, ?, ?)";
            PreparedStatement statement = connection.prepareStatement(sql);

            reader = new BufferedReader(new FileReader(file));
            String line;
            while ((line = reader.readLine()) != null) {
                String[] fields = line.split(",");
                if (fields.length == 3) {
                    statement.setString(1, fields[0].trim());
                    statement.setString(2, fields[1].trim());
                    statement.setDouble(3, Double.parseDouble(fields[2].trim()));
                    statement.addBatch();
                }
            }

            statement.executeBatch();
            JOptionPane.showMessageDialog(ImportAccount.this, "账户导入成功！");
            dispose();

        } catch (SQLException | IOException | NumberFormatException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(ImportAccount.this, "导入账户失败：" + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        } finally {
            try {
                if (reader != null) {
                    reader.close();
                }
                if (connection != null) {
                    connection.close();
                }
            } catch (SQLException | IOException ex) {
                ex.printStackTrace();
            }
        }
    }


}
