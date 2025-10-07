package view.questionnaire;

import util.DatabaseUtil;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.Vector;

public class QuestionEditorDialog extends JDialog {
    private QuestionnaireEditorFrame parent;
    private int questionnaireId;
    private int questionId;
    private JTextField questionTextField;
    private JSpinner orderSpinner;
    private JTable optionTable;
    private Vector<Integer> optionIds = new Vector<>();

    public QuestionEditorDialog(QuestionnaireEditorFrame parent, int questionnaireId, int questionId) {
        super(parent, questionId == -1 ? "添加问题" : "编辑问题", true);
        this.parent = parent;
        this.questionnaireId = questionnaireId;
        this.questionId = questionId;
        
        setSize(600, 500);
        setLocationRelativeTo(parent);
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        // 创建主面板
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 创建问题信息面板
        JPanel questionPanel = createQuestionPanel();
        mainPanel.add(questionPanel, BorderLayout.NORTH);

        // 创建选项面板
        JPanel optionPanel = createOptionPanel();
        mainPanel.add(optionPanel, BorderLayout.CENTER);

        // 创建底部按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton saveButton = new JButton("保存");
        JButton cancelButton = new JButton("取消");

        saveButton.addActionListener(e -> saveQuestion());
        cancelButton.addActionListener(e -> dispose());

        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);

        if (questionId != -1) {
            loadQuestion();
        }
    }

    private JPanel createQuestionPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // 问题内容
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("问题内容："), gbc);
        gbc.gridx = 1; gbc.gridy = 0; gbc.gridwidth = 3;
        questionTextField = new JTextField(40);
        panel.add(questionTextField, gbc);

        // 题号
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 1;
        panel.add(new JLabel("题号："), gbc);
        gbc.gridx = 1; gbc.gridy = 1;
        SpinnerNumberModel spinnerModel = new SpinnerNumberModel(1, 1, 100, 1);
        orderSpinner = new JSpinner(spinnerModel);
        panel.add(orderSpinner, gbc);

        return panel;
    }

    private JPanel createOptionPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createTitledBorder("选项列表"));

        // 创建选项表格
        Vector<String> columnNames = new Vector<>();
        columnNames.add("选项内容");
        columnNames.add("分数");
        columnNames.add("顺序");

        optionTable = new JTable(new DefaultTableModel(columnNames, 0));
        optionTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // 设置表格样式
        optionTable.setRowHeight(30);
        optionTable.getTableHeader().setReorderingAllowed(false);

        // 创建按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addButton = new JButton("添加选项");
        JButton editButton = new JButton("编辑选项");
        JButton deleteButton = new JButton("删除选项");

        addButton.addActionListener(e -> addOption());
        editButton.addActionListener(e -> editOption());
        deleteButton.addActionListener(e -> deleteOption());

        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);

        panel.add(buttonPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(optionTable), BorderLayout.CENTER);

        return panel;
    }

    private void loadQuestion() {
        try (Connection conn = DatabaseUtil.getConnection()) {
            // 加载问题信息
            String sql = "SELECT * FROM questions WHERE question_id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, questionId);
                ResultSet rs = pstmt.executeQuery();
                
                if (rs.next()) {
                    questionTextField.setText(rs.getString("question_text"));
                    orderSpinner.setValue(rs.getInt("question_order"));
                }
            }

            // 加载选项列表
            loadOptions();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "加载问题失败：" + e.getMessage());
            e.printStackTrace();
        }
    }

    private void loadOptions() {
        try (Connection conn = DatabaseUtil.getConnection()) {
            String sql = "SELECT * FROM options WHERE question_id = ? ORDER BY option_order";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, questionId);
                ResultSet rs = pstmt.executeQuery();
                
                DefaultTableModel model = (DefaultTableModel) optionTable.getModel();
                model.setRowCount(0);
                optionIds.clear();

                while (rs.next()) {
                    Vector<String> row = new Vector<>();
                    optionIds.add(rs.getInt("option_id"));
                    row.add(rs.getString("option_text"));
                    row.add(String.valueOf(rs.getInt("score")));
                    row.add(String.valueOf(rs.getInt("option_order")));
                    model.addRow(row);
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "加载选项列表失败：" + e.getMessage());
            e.printStackTrace();
        }
    }

    private void saveQuestion() {
        String questionText = questionTextField.getText().trim();
        int questionOrder = (Integer) orderSpinner.getValue();

        if (questionText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请输入问题内容");
            return;
        }

        try (Connection conn = DatabaseUtil.getConnection()) {
            if (questionId == -1) {
                // 新建问题
                String sql = "INSERT INTO questions (questionnaire_id, question_text, question_type, question_order) " +
                            "VALUES (?, ?, 'single_choice', ?)";
                
                try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    pstmt.setInt(1, questionnaireId);
                    pstmt.setString(2, questionText);
                    pstmt.setInt(3, questionOrder);
                    pstmt.executeUpdate();

                    ResultSet rs = pstmt.getGeneratedKeys();
                    if (rs.next()) {
                        questionId = rs.getInt(1);
                    }
                }
            } else {
                // 更新问题
                String sql = "UPDATE questions SET question_text = ?, question_order = ? " +
                            "WHERE question_id = ?";
                
                try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                    pstmt.setString(1, questionText);
                    pstmt.setInt(2, questionOrder);
                    pstmt.setInt(3, questionId);
                    pstmt.executeUpdate();
                }
            }

            parent.refreshQuestions();
            JOptionPane.showMessageDialog(this, "保存成功");
            dispose();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "保存失败：" + e.getMessage());
            e.printStackTrace();
        }
    }

    private void addOption() {
        if (questionId == -1) {
            JOptionPane.showMessageDialog(this, "请先保存问题");
            return;
        }
        new OptionEditorDialog(this, questionId, -1).setVisible(true);
    }

    private void editOption() {
        int selectedRow = optionTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请选择要编辑的选项");
            return;
        }

        int optionId = optionIds.get(selectedRow);
        new OptionEditorDialog(this, questionId, optionId).setVisible(true);
    }

    private void deleteOption() {
        int selectedRow = optionTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请选择要删除的选项");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
            "确定要删除选中的选项吗？删除后将无法恢复。",
            "确认删除",
            JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = DatabaseUtil.getConnection()) {
                int optionId = optionIds.get(selectedRow);
                
                // 删除答题记录
                String deleteAnswersSql = "DELETE FROM evaluation_answers WHERE selected_option_id = ?";
                
                // 删除选项
                String deleteOptionSql = "DELETE FROM options WHERE option_id = ?";

                conn.setAutoCommit(false);
                try {
                    try (PreparedStatement pstmt = conn.prepareStatement(deleteAnswersSql)) {
                        pstmt.setInt(1, optionId);
                        pstmt.executeUpdate();
                    }

                    try (PreparedStatement pstmt = conn.prepareStatement(deleteOptionSql)) {
                        pstmt.setInt(1, optionId);
                        pstmt.executeUpdate();
                    }

                    conn.commit();
                    loadOptions();
                    JOptionPane.showMessageDialog(this, "选项删除成功");
                } catch (Exception e) {
                    conn.rollback();
                    throw e;
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "删除选项失败：" + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    public void refreshOptions() {
        loadOptions();
    }
} 