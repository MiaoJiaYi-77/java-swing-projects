package com.账户管理;

import com.example.Database;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class ImportAccountsFrame extends JFrame {
    public void importAccounts() {
        JFileChooser fileChooser = new JFileChooser();
        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            try (BufferedReader br = new BufferedReader(new FileReader(fileChooser.getSelectedFile()))) {
                String line;
                while ((line = br.readLine()) != null) {
                    String[] fields = line.split(",");
                    addAccount(fields[0], fields[1], fields[2]);
                }
                JOptionPane.showMessageDialog(this, "账户导入成功！");
            } catch (IOException | SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "导入账户失败: " + ex.getMessage());
            }
        }
    }

    private void addAccount(String name, String type, String balance) throws SQLException {
        try (Connection conn = Database.getConnection()) {
            String sql = "INSERT INTO accounts (name, type, balance) VALUES (?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, name);
            stmt.setString(2, type);
            stmt.setBigDecimal(3, new BigDecimal(balance));
            stmt.executeUpdate();
        }
    }
}

