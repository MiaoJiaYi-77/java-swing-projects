package com.科目管理;

import com.example.Database;

import javax.swing.*;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ExportCategoriesFrame extends JFrame {
    public void exportCategories() {
        JFileChooser fileChooser = new JFileChooser();
        int result = fileChooser.showSaveDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            try (BufferedWriter bw = new BufferedWriter(new FileWriter(fileChooser.getSelectedFile()))) {
                try (Connection conn = Database.getConnection()) {
                    String sql = "SELECT * FROM category";
                    PreparedStatement stmt = conn.prepareStatement(sql);
                    ResultSet rs = stmt.executeQuery();
                    while (rs.next()) {
                        bw.write(rs.getString("name"));
                        bw.newLine();
                    }
                }
                JOptionPane.showMessageDialog(this, "科目导出成功！");
            } catch (IOException | SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "科目导出失败: " + ex.getMessage());
            }
        }
    }
}

