package management;

import database.Database;
import login.MainPage;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.*;

public class QuestionBankFrame extends JFrame {
    private JTextField idField, typeField, questionField, optionAField, optionBField, optionCField, optionDField, answerField, explanationField, categoryField, chapterField;
    private JButton addButton, deleteButton, updateButton, searchButton, exportButton, returnButton;

    public QuestionBankFrame() {
        setTitle("题库管理");
        setSize(800, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(null); // 使用绝对布局

        idField = new JTextField();
        typeField = new JTextField();
        questionField = new JTextField();
        optionAField = new JTextField();
        optionBField = new JTextField();
        optionCField = new JTextField();
        optionDField = new JTextField();
        answerField = new JTextField();
        explanationField = new JTextField();
        categoryField = new JTextField();
        chapterField = new JTextField();

        addButton = new JButton("添加");
        deleteButton = new JButton("删除");
        updateButton = new JButton("修改");
        searchButton = new JButton("查询");
        exportButton = new JButton("导出CSV");
        returnButton = new JButton("返回主页面");

        // 设置组件的大小和位置
        setComponentBounds();

        // 添加组件到窗口
        addComponentsToFrame();

        // 设置按钮的事件监听器
        returnButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                new MainPage().setVisible(true);
                dispose();
            }
        });

        addButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                addQuestion();
            }
        });

        deleteButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                deleteQuestion();
            }
        });

        updateButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                updateQuestion();
            }
        });

        searchButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                searchQuestion();
            }
        });

        exportButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                exportCSV();
            }
        });
    }

    private void setComponentBounds() {
        idField.setBounds(100, 20, 150, 25);
        typeField.setBounds(100, 60, 150, 25);
        questionField.setBounds(100, 100, 600, 25);
        optionAField.setBounds(100, 140, 150, 25);
        optionBField.setBounds(350, 140, 150, 25);
        optionCField.setBounds(100, 180, 150, 25);
        optionDField.setBounds(350, 180, 150, 25);
        answerField.setBounds(100, 220, 150, 25);
        explanationField.setBounds(100, 260, 600, 25);
        categoryField.setBounds(100, 300, 150, 25);
        chapterField.setBounds(100, 340, 150, 25);

        addButton.setBounds(100, 380, 80, 30);
        deleteButton.setBounds(200, 380, 80, 30);
        updateButton.setBounds(300, 380, 80, 30);
        searchButton.setBounds(400, 380, 80, 30);
        exportButton.setBounds(500, 380, 100, 30);
        returnButton.setBounds(620, 380, 100, 30);
    }

    private void addComponentsToFrame() {
        add(new JLabel("ID:")).setBounds(20, 20, 80, 25);
        add(idField);
        add(new JLabel("题型:")).setBounds(20, 60, 80, 25);
        add(typeField);
        add(new JLabel("题干:")).setBounds(20, 100, 80, 25);
        add(questionField);
        add(new JLabel("选项A:")).setBounds(20, 140, 80, 25);
        add(optionAField);
        add(new JLabel("选项B:")).setBounds(270, 140, 80, 25);
        add(optionBField);
        add(new JLabel("选项C:")).setBounds(20, 180, 80, 25);
        add(optionCField);
        add(new JLabel("选项D:")).setBounds(270, 180, 80, 25);
        add(optionDField);
        add(new JLabel("答案:")).setBounds(20, 220, 80, 25);
        add(answerField);
        add(new JLabel("题目解析:")).setBounds(20, 260, 80, 25);
        add(explanationField);
        add(new JLabel("类别:")).setBounds(20, 300, 80, 25);
        add(categoryField);
        add(new JLabel("章节:")).setBounds(20, 340, 80, 25);
        add(chapterField);

        add(addButton);
        add(deleteButton);
        add(updateButton);
        add(searchButton);
        add(exportButton);
        add(returnButton);
    }

    private void addQuestion() {
        try (Connection conn = Database.getConnection()) {
            String sql = "INSERT INTO question (type, question, optionA, optionB, optionC, optionD, answer, explanation, category, chapter) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, typeField.getText());
            stmt.setString(2, questionField.getText());
            stmt.setString(3, optionAField.getText());
            stmt.setString(4, optionBField.getText());
            stmt.setString(5, optionCField.getText());
            stmt.setString(6, optionDField.getText());
            stmt.setString(7, answerField.getText());
            stmt.setString(8, explanationField.getText());
            stmt.setString(9, categoryField.getText());
            stmt.setString(10, chapterField.getText());
            stmt.executeUpdate();
            JOptionPane.showMessageDialog(this, "题目添加成功！");
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "题目添加失败！");
        }
    }

    private void deleteQuestion() {
        String id = idField.getText();
        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "ID不能为空！");
            return;
        }

        try (Connection conn = Database.getConnection()) {
            String sql = "DELETE FROM question WHERE id = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, Integer.parseInt(id));
            int rowsDeleted = stmt.executeUpdate();
            if (rowsDeleted > 0) {
                JOptionPane.showMessageDialog(this, "题目删除成功！");
            } else {
                JOptionPane.showMessageDialog(this, "未找到该ID的题目！");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "题目删除失败！");
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "ID必须是整数！");
        }
    }

    private void updateQuestion() {
        String id = idField.getText();
        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "ID不能为空！");
            return;
        }

        try (Connection conn = Database.getConnection()) {
            String sql = "UPDATE question SET type = ?, question = ?, optionA = ?, optionB = ?, optionC = ?, optionD = ?, answer = ?, explanation = ?, category = ?, chapter = ? WHERE id = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, typeField.getText());
            stmt.setString(2, questionField.getText());
            stmt.setString(3, optionAField.getText());
            stmt.setString(4, optionBField.getText());
            stmt.setString(5, optionCField.getText());
            stmt.setString(6, optionDField.getText());
            stmt.setString(7, answerField.getText());
            stmt.setString(8, explanationField.getText());
            stmt.setString(9, categoryField.getText());
            stmt.setString(10, chapterField.getText());
            stmt.setInt(11, Integer.parseInt(id));
            int rowsUpdated = stmt.executeUpdate();
            if (rowsUpdated > 0) {
                JOptionPane.showMessageDialog(this, "题目更新成功！");
            } else {
                JOptionPane.showMessageDialog(this, "未找到该ID的题目！");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "题目更新失败！");
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "ID必须是整数！");
        }
    }

    private void searchQuestion() {
        String id = idField.getText();
        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "ID不能为空！");
            return;
        }

        try (Connection conn = Database.getConnection()) {
            String sql = "SELECT * FROM question WHERE id = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, Integer.parseInt(id));
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                typeField.setText(rs.getString("type"));
                questionField.setText(rs.getString("question"));
                optionAField.setText(rs.getString("optionA"));
                optionBField.setText(rs.getString("optionB"));
                optionCField.setText(rs.getString("optionC"));
                optionDField.setText(rs.getString("optionD"));
                answerField.setText(rs.getString("answer"));
                explanationField.setText(rs.getString("explanation"));
                categoryField.setText(rs.getString("category"));
                chapterField.setText(rs.getString("chapter"));
            } else {
                JOptionPane.showMessageDialog(this, "未找到该ID的题目！");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "查询失败！");
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "ID必须是整数！");
        }
    }

    private void exportCSV() {
        try (Connection conn = Database.getConnection();
             FileWriter csvWriter = new FileWriter("questions.csv")) {
            String sql = "SELECT * FROM question";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            csvWriter.append("ID,题型,题干,选项A,选项B,选项C,选项D,答案,题目解析,类别,章节\n");
            while (rs.next()) {
                csvWriter.append(rs.getInt("id") + ",");
                csvWriter.append(escapeForCSV(rs.getString("type")) + ",");
                csvWriter.append(escapeForCSV(rs.getString("question")) + ",");
                csvWriter.append(escapeForCSV(rs.getString("optionA")) + ",");
                csvWriter.append(escapeForCSV(rs.getString("optionB")) + ",");
                csvWriter.append(escapeForCSV(rs.getString("optionC")) + ",");
                csvWriter.append(escapeForCSV(rs.getString("optionD")) + ",");
                csvWriter.append(escapeForCSV(rs.getString("answer")) + ",");
                csvWriter.append(escapeForCSV(rs.getString("explanation")) + ",");
                csvWriter.append(escapeForCSV(rs.getString("category")) + ",");
                csvWriter.append(escapeForCSV(rs.getString("chapter")) + "\n");
            }
            csvWriter.flush();
            JOptionPane.showMessageDialog(this, "导出成功！");
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "导出失败：" + e.getMessage());
        } catch (IOException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "文件写入失败！");
        }
    }

    private String escapeForCSV(String value) {
        if (value == null) {
            return "";
        }
        // 如果包含逗号，则用双引号包裹，并且内部的双引号用两个双引号表示转义
        if (value.contains(",")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        } else {
            return value;
        }
    }



    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                new QuestionBankFrame().setVisible(true);
            }
        });
    }
}
