package view.questionnaire;

import util.DatabaseUtil;
import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class OptionEditorDialog extends JDialog {
    private QuestionEditorDialog parent;
    private int questionId;
    private int optionId;
    private JTextField optionTextField;
    private JSpinner scoreSpinner;
    private JSpinner orderSpinner;

    public OptionEditorDialog(QuestionEditorDialog parent, int questionId, int optionId) {
        super(parent, optionId == -1 ? "添加选项" : "编辑选项", true);
        this.parent = parent;
        this.questionId = questionId;
        this.optionId = optionId;
        
        setSize(400, 300);
        setLocationRelativeTo(parent);
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        // 创建主面板
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 创建选项信息面板
        JPanel optionPanel = createOptionPanel();
        mainPanel.add(optionPanel, BorderLayout.CENTER);

        // 创建底部按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton saveButton = new JButton("保存");
        JButton cancelButton = new JButton("取消");

        saveButton.addActionListener(e -> saveOption());
        cancelButton.addActionListener(e -> dispose());

        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);

        if (optionId != -1) {
            loadOption();
        }
    }

    private JPanel createOptionPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // 选项内容
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("选项内容："), gbc);
        gbc.gridx = 1; gbc.gridy = 0;
        optionTextField = new JTextField(30);
        panel.add(optionTextField, gbc);

        // 分数
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("分数："), gbc);
        gbc.gridx = 1; gbc.gridy = 1;
        scoreSpinner = new JSpinner(new SpinnerNumberModel(0, 0, 100, 1));
        panel.add(scoreSpinner, gbc);

        // 顺序
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("顺序："), gbc);
        gbc.gridx = 1; gbc.gridy = 2;
        orderSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 10, 1));
        panel.add(orderSpinner, gbc);

        return panel;
    }

    private void loadOption() {
        try (Connection conn = DatabaseUtil.getConnection()) {
            String sql = "SELECT * FROM options WHERE option_id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, optionId);
                ResultSet rs = pstmt.executeQuery();
                
                if (rs.next()) {
                    optionTextField.setText(rs.getString("option_text"));
                    scoreSpinner.setValue(rs.getInt("score"));
                    orderSpinner.setValue(rs.getInt("option_order"));
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "加载选项失败：" + e.getMessage());
            e.printStackTrace();
        }
    }

    private void saveOption() {
        String optionText = optionTextField.getText().trim();
        int score = (Integer) scoreSpinner.getValue();
        int optionOrder = (Integer) orderSpinner.getValue();

        if (optionText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请输入选项内容");
            return;
        }

        try (Connection conn = DatabaseUtil.getConnection()) {
            if (optionId == -1) {
                // 新建选项
                String sql = "INSERT INTO options (question_id, option_text, score, option_order) " +
                            "VALUES (?, ?, ?, ?)";
                
                try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                    pstmt.setInt(1, questionId);
                    pstmt.setString(2, optionText);
                    pstmt.setInt(3, score);
                    pstmt.setInt(4, optionOrder);
                    pstmt.executeUpdate();
                }
            } else {
                // 更新选项
                String sql = "UPDATE options SET option_text = ?, score = ?, option_order = ? " +
                            "WHERE option_id = ?";
                
                try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                    pstmt.setString(1, optionText);
                    pstmt.setInt(2, score);
                    pstmt.setInt(3, optionOrder);
                    pstmt.setInt(4, optionId);
                    pstmt.executeUpdate();
                }
            }

            parent.refreshOptions();
            JOptionPane.showMessageDialog(this, "保存成功");
            dispose();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "保存失败：" + e.getMessage());
            e.printStackTrace();
        }
    }
} 