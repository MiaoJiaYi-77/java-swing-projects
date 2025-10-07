package account;

import main.DatabaseConnection;

import javax.swing.*;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ExportAccount extends JFrame {
    public void exportAccounts() {
        JFileChooser fileChooser = new JFileChooser();
        int result = fileChooser.showSaveDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            try (BufferedWriter bw = new BufferedWriter(new FileWriter(fileChooser.getSelectedFile()))) {
                Connection conn = DatabaseConnection.getConnection();
                String sql = "SELECT * FROM account";
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery();
                while (rs.next()) {
                    String line = rs.getInt("id") + "," + rs.getString("name") + "," + rs.getString("type") + "," + rs.getBigDecimal("balance").toString();
                    bw.write(line);
                    bw.newLine();
                }
                JOptionPane.showMessageDialog(this, "账户导出成功！");
            } catch (IOException | SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "导出账户失败: " + ex.getMessage());
            }
        }
    }
}

