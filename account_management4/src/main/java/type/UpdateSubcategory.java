package type;

import main.DatabaseConnection;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UpdateSubcategory extends JFrame {
    private JComboBox<String> categoryComboBox;
    private JTextField nameField;
    private int subcategoryId;
    private TypeJPanel parent;

    public UpdateSubcategory(TypeJPanel parent, int subcategoryId) {
        this.parent = parent;
        this.subcategoryId = subcategoryId;

        setTitle("修改小类科目");
        setSize(400, 200);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(3, 2));

        add(new JLabel("大类科目:"));
        categoryComboBox = new JComboBox<>();
        loadCategories();
        add(categoryComboBox);

        add(new JLabel("小类科目名称:"));
        nameField = new JTextField();
        add(nameField);

        JButton updateButton = new JButton("修改");
        updateButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                updateSubcategory();
            }
        });
        add(updateButton);

        JButton cancelButton = new JButton("取消");
        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
        add(cancelButton);

        loadSubcategory();
    }

    private void loadCategories() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT * FROM category";
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                categoryComboBox.addItem(rs.getInt("id") + ": " + rs.getString("name"));
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    private void loadSubcategory() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT * FROM subcategory WHERE id = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, subcategoryId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                nameField.setText(rs.getString("name"));
                int categoryId = rs.getInt("category_id");
                for (int i = 0; i < categoryComboBox.getItemCount(); i++) {
                    String item = (String) categoryComboBox.getItemAt(i);
                    if (Integer.parseInt(item.split(":")[0]) == categoryId) {
                        categoryComboBox.setSelectedIndex(i);
                        break;
                    }
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    private void updateSubcategory() {
        String category = (String) categoryComboBox.getSelectedItem();
        assert category != null;
        int categoryId = Integer.parseInt(category.split(":")[0]);
        String name = nameField.getText();

        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "UPDATE subcategory SET category_id = ?, name = ? WHERE id = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, categoryId);
            stmt.setString(2, name);
            stmt.setInt(3, subcategoryId);
            stmt.executeUpdate();
            JOptionPane.showMessageDialog(this, "小类科目修改成功！");
            parent.queryLedger();
            dispose();
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "修改小类科目失败: " + ex.getMessage());
        }
    }
}
