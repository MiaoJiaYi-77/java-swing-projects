package view.questionnaire;

import util.DatabaseUtil;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.Vector;

public class QuestionnaireEditorFrame extends JFrame {
    private QuestionnaireManagementFrame parent;
    private int questionnaireId;
    private int adminId;
    private JTextField titleField;
    private JTextArea descriptionArea;
    private JTextField estimatedTimeField;
    private JTextField categoryField;
    private JComboBox<String> statusComboBox;
    private JTable questionTable;
    private Vector<Integer> questionIds = new Vector<>();

    public QuestionnaireEditorFrame(QuestionnaireManagementFrame parent, int questionnaireId) {
        this.parent = parent;
        this.questionnaireId = questionnaireId;
        this.adminId = parent.getAdminId();
        setTitle(questionnaireId == -1 ? "新建问卷" : "编辑问卷");
        setSize(1000, 800);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // 创建主面板
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 创建问卷信息面板
        JPanel infoPanel = createInfoPanel();
        mainPanel.add(infoPanel, BorderLayout.NORTH);

        // 创建问题列表面板
        JPanel questionPanel = createQuestionPanel();
        mainPanel.add(questionPanel, BorderLayout.CENTER);

        // 创建底部按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton saveButton = new JButton("保存");
        JButton cancelButton = new JButton("取消");

        saveButton.addActionListener(e -> saveQuestionnaire());
        cancelButton.addActionListener(e -> dispose());

        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);

        if (questionnaireId != -1) {
            loadQuestionnaire();
        }
    }

    private JPanel createInfoPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // 标题
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("问卷标题："), gbc);
        gbc.gridx = 1; gbc.gridy = 0; gbc.gridwidth = 3;
        titleField = new JTextField(40);
        panel.add(titleField, gbc);

        // 描述
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 1;
        panel.add(new JLabel("问卷描述："), gbc);
        gbc.gridx = 1; gbc.gridy = 1; gbc.gridwidth = 3;
        descriptionArea = new JTextArea(3, 40);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        panel.add(new JScrollPane(descriptionArea), gbc);

        // 预计用时
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 1;
        panel.add(new JLabel("预计用时(分钟)："), gbc);
        gbc.gridx = 1; gbc.gridy = 2;
        estimatedTimeField = new JTextField(10);
        panel.add(estimatedTimeField, gbc);

        // 类别
        gbc.gridx = 2; gbc.gridy = 2;
        panel.add(new JLabel("问卷类别："), gbc);
        gbc.gridx = 3; gbc.gridy = 2;
        categoryField = new JTextField(20);
        panel.add(categoryField, gbc);

        // 状态
        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(new JLabel("问卷状态："), gbc);
        gbc.gridx = 1; gbc.gridy = 3;
        statusComboBox = new JComboBox<>(new String[]{"草稿", "已发布"});
        panel.add(statusComboBox, gbc);

        return panel;
    }

    private JPanel createQuestionPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createTitledBorder("问题列表"));

        // 创建问题表格
        Vector<String> columnNames = new Vector<>();
        columnNames.add("题号");
        columnNames.add("问题内容");
        columnNames.add("选项数量");

        questionTable = new JTable(new DefaultTableModel(columnNames, 0));
        questionTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // 设置表格样式
        questionTable.setRowHeight(30);
        questionTable.getTableHeader().setReorderingAllowed(false);

        // 创建按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addButton = new JButton("添加问题");
        JButton editButton = new JButton("编辑问题");
        JButton deleteButton = new JButton("删除问题");

        addButton.addActionListener(e -> addQuestion());
        editButton.addActionListener(e -> editQuestion());
        deleteButton.addActionListener(e -> deleteQuestion());

        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);

        panel.add(buttonPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(questionTable), BorderLayout.CENTER);

        return panel;
    }

    private void loadQuestionnaire() {
        try (Connection conn = DatabaseUtil.getConnection()) {
            // 加载问卷基本信息
            String sql = "SELECT * FROM questionnaires WHERE questionnaire_id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, questionnaireId);
                ResultSet rs = pstmt.executeQuery();
                
                if (rs.next()) {
                    titleField.setText(rs.getString("title"));
                    descriptionArea.setText(rs.getString("description"));
                    estimatedTimeField.setText(String.valueOf(rs.getInt("estimated_time")));
                    categoryField.setText(rs.getString("category"));
                    String status = rs.getString("status");
                    statusComboBox.setSelectedItem(
                        "draft".equals(status) ? "草稿" :
                        "published".equals(status) ? "已发布" : "已归档"
                    );
                }
            }

            // 加载问题列表
            loadQuestions();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "加载问卷失败：" + e.getMessage());
            e.printStackTrace();
        }
    }

    private void loadQuestions() {
        try (Connection conn = DatabaseUtil.getConnection()) {
            String sql = "SELECT q.*, (SELECT COUNT(*) FROM options o WHERE o.question_id = q.question_id) as option_count " +
                        "FROM questions q WHERE q.questionnaire_id = ? ORDER BY q.question_order";
            
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, questionnaireId);
                ResultSet rs = pstmt.executeQuery();
                
                DefaultTableModel model = (DefaultTableModel) questionTable.getModel();
                model.setRowCount(0);
                questionIds.clear();

                while (rs.next()) {
                    Vector<String> row = new Vector<>();
                    questionIds.add(rs.getInt("question_id"));
                    row.add(String.valueOf(rs.getInt("question_order")));
                    row.add(rs.getString("question_text"));
                    row.add(String.valueOf(rs.getInt("option_count")));
                    model.addRow(row);
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "加载问题列表失败：" + e.getMessage());
            e.printStackTrace();
        }
    }

    private void saveQuestionnaire() {
        String title = titleField.getText().trim();
        String description = descriptionArea.getText().trim();
        String estimatedTime = estimatedTimeField.getText().trim();
        String category = categoryField.getText().trim();
        String statusDisplay = (String) statusComboBox.getSelectedItem();
        String status = 
            "草稿".equals(statusDisplay) ? "draft" :
            "已发布".equals(statusDisplay) ? "published" : "archived";

        if (title.isEmpty() || description.isEmpty() || estimatedTime.isEmpty() || category.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请填写所有必填字段");
            return;
        }

        try {
            int time = Integer.parseInt(estimatedTime);
            if (time <= 0) {
                JOptionPane.showMessageDialog(this, "预计用时必须大于0");
                return;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "预计用时必须是有效的数字");
            return;
        }

        try (Connection conn = DatabaseUtil.getConnection()) {
            if (questionnaireId == -1) {
                // 新建问卷
                String sql = "INSERT INTO questionnaires (title, description, estimated_time, category, status, created_by) " +
                            "VALUES (?, ?, ?, ?, ?, ?)";
                
                try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    pstmt.setString(1, title);
                    pstmt.setString(2, description);
                    pstmt.setInt(3, Integer.parseInt(estimatedTime));
                    pstmt.setString(4, category);
                    pstmt.setString(5, status);
                    pstmt.setInt(6, adminId);
                    pstmt.executeUpdate();

                    ResultSet rs = pstmt.getGeneratedKeys();
                    if (rs.next()) {
                        questionnaireId = rs.getInt(1);
                    }
                }
            } else {
                // 更新问卷
                String sql = "UPDATE questionnaires SET title = ?, description = ?, estimated_time = ?, " +
                            "category = ?, status = ? WHERE questionnaire_id = ?";
                
                try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                    pstmt.setString(1, title);
                    pstmt.setString(2, description);
                    pstmt.setInt(3, Integer.parseInt(estimatedTime));
                    pstmt.setString(4, category);
                    pstmt.setString(5, status);
                    pstmt.setInt(6, questionnaireId);
                    pstmt.executeUpdate();
                }
            }

            parent.refreshQuestionnaires();
            JOptionPane.showMessageDialog(this, "保存成功");
            dispose();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "保存失败：" + e.getMessage());
            e.printStackTrace();
        }
    }

    private void addQuestion() {
        if (questionnaireId == -1) {
            JOptionPane.showMessageDialog(this, "请先保存问卷基本信息");
            return;
        }
        new QuestionEditorDialog(this, questionnaireId, -1).setVisible(true);
    }

    private void editQuestion() {
        int selectedRow = questionTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请选择要编辑的问题");
            return;
        }

        int questionId = questionIds.get(selectedRow);
        new QuestionEditorDialog(this, questionnaireId, questionId).setVisible(true);
    }

    private void deleteQuestion() {
        int selectedRow = questionTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请选择要删除的问题");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
            "确定要删除选中的问题吗？删除后将无法恢复。",
            "确认删除",
            JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = DatabaseUtil.getConnection()) {
                int questionId = questionIds.get(selectedRow);
                
                // 首先删除答题记录
                String deleteAnswersSql = "DELETE FROM evaluation_answers WHERE question_id = ?";
                
                // 删除选项
                String deleteOptionsSql = "DELETE FROM options WHERE question_id = ?";
                
                // 删除问题
                String deleteQuestionSql = "DELETE FROM questions WHERE question_id = ?";

                conn.setAutoCommit(false);
                try {
                    try (PreparedStatement pstmt = conn.prepareStatement(deleteAnswersSql)) {
                        pstmt.setInt(1, questionId);
                        pstmt.executeUpdate();
                    }

                    try (PreparedStatement pstmt = conn.prepareStatement(deleteOptionsSql)) {
                        pstmt.setInt(1, questionId);
                        pstmt.executeUpdate();
                    }

                    try (PreparedStatement pstmt = conn.prepareStatement(deleteQuestionSql)) {
                        pstmt.setInt(1, questionId);
                        pstmt.executeUpdate();
                    }

                    conn.commit();
                    loadQuestions();
                    JOptionPane.showMessageDialog(this, "问题删除成功");
                } catch (Exception e) {
                    conn.rollback();
                    throw e;
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "删除问题失败：" + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    public void refreshQuestions() {
        loadQuestions();
    }
} 