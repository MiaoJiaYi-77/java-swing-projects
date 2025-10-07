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

public class AddSubcategory extends JFrame {
    private JComboBox<String> categoryComboBox;
    private JTextField nameField;
    private TypeJPanel parent;

    public AddSubcategory(TypeJPanel parent) {
        this.parent = parent;

        setTitle("添加小类科目");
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

        JButton addButton = new JButton("添加");
        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                addSubcategory();
            }
        });
        add(addButton);

        JButton cancelButton = new JButton("取消");
        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
        add(cancelButton);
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

    private void addSubcategory() {
        String category = (String) categoryComboBox.getSelectedItem();
        assert category != null;
        int categoryId = Integer.parseInt(category.split(":")[0]);
        String name = nameField.getText();

        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "INSERT INTO subcategory (category_id, name) VALUES (?, ?)";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, categoryId);
            stmt.setString(2, name);
            stmt.executeUpdate();
            JOptionPane.showMessageDialog(this, "小类科目添加成功！");
            parent.queryLedger(); // 调用父窗口的方法刷新数据
            dispose();
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "添加小类科目失败: " + ex.getMessage());
        }
    }
}
