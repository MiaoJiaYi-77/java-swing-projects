package view.questionnaire;

import util.DatabaseUtil;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.Vector;

public class QuestionnaireManagementFrame extends JFrame {
    private JTable questionnaireTable;
    private Vector<Integer> questionnaireIds = new Vector<>();
    private int adminId;

    public QuestionnaireManagementFrame(int adminId) {
        this.adminId = adminId;
        setTitle("问卷管理");
        setSize(1000, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // 创建主面板
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 创建顶部面板
        JPanel topPanel = new JPanel(new BorderLayout());
        JLabel titleLabel = new JLabel("问卷管理", SwingConstants.CENTER);
        titleLabel.setFont(new Font("宋体", Font.BOLD, 20));
        topPanel.add(titleLabel, BorderLayout.CENTER);

        // 创建按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addButton = new JButton("新建问卷");
        JButton editButton = new JButton("编辑问卷");
        JButton deleteButton = new JButton("删除问卷");
        JButton viewButton = new JButton("查看问卷");
        JButton closeButton = new JButton("关闭");

        addButton.addActionListener(e -> addQuestionnaire());
        editButton.addActionListener(e -> editQuestionnaire());
        deleteButton.addActionListener(e -> deleteQuestionnaire());
        viewButton.addActionListener(e -> viewQuestionnaire());
        closeButton.addActionListener(e -> dispose());

        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(viewButton);
        buttonPanel.add(closeButton);

        topPanel.add(buttonPanel, BorderLayout.SOUTH);
        mainPanel.add(topPanel, BorderLayout.NORTH);

        // 创建问卷表格
        createQuestionnaireTable(mainPanel);

        add(mainPanel);
        loadQuestionnaires();
    }

    private void createQuestionnaireTable(JPanel mainPanel) {
        // 创建表格列
        Vector<String> columnNames = new Vector<>();
        columnNames.add("问卷标题");
        columnNames.add("问卷描述");
        columnNames.add("预计用时(分钟)");
        columnNames.add("问卷类别");
        columnNames.add("状态");
        columnNames.add("创建时间");

        questionnaireTable = new JTable(new DefaultTableModel(columnNames, 0));
        questionnaireTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // 设置表格样式
        questionnaireTable.setRowHeight(30);
        questionnaireTable.getTableHeader().setReorderingAllowed(false);
        
        // 添加到滚动面板
        JScrollPane scrollPane = new JScrollPane(questionnaireTable);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
    }

    private void loadQuestionnaires() {
        try (Connection conn = DatabaseUtil.getConnection()) {
            String sql = "SELECT * FROM questionnaires ORDER BY created_at DESC";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                ResultSet rs = pstmt.executeQuery();
                DefaultTableModel model = (DefaultTableModel) questionnaireTable.getModel();
                model.setRowCount(0);
                questionnaireIds.clear();

                while (rs.next()) {
                    Vector<String> row = new Vector<>();
                    questionnaireIds.add(rs.getInt("questionnaire_id"));
                    row.add(rs.getString("title"));
                    row.add(rs.getString("description"));
                    row.add(String.valueOf(rs.getInt("estimated_time")));
                    row.add(rs.getString("category"));
                    String status = rs.getString("status");
                    String displayStatus = 
                        "draft".equals(status) ? "草稿" :
                        "published".equals(status) ? "已发布" : "已归档";
                    row.add(displayStatus);
                    row.add(rs.getTimestamp("created_at").toString());
                    model.addRow(row);
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "加载问卷列表失败：" + e.getMessage());
            e.printStackTrace();
        }
    }

    private void addQuestionnaire() {
        new QuestionnaireEditorFrame(this, -1).setVisible(true);
    }

    private void editQuestionnaire() {
        int selectedRow = questionnaireTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请选择要编辑的问卷");
            return;
        }

        int questionnaireId = questionnaireIds.get(selectedRow);
        new QuestionnaireEditorFrame(this, questionnaireId).setVisible(true);
    }

    private void deleteQuestionnaire() {
        int selectedRow = questionnaireTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请选择要删除的问卷");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
            "确定要删除选中的问卷吗？删除后将无法恢复。",
            "确认删除",
            JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = DatabaseUtil.getConnection()) {
                int questionnaireId = questionnaireIds.get(selectedRow);
                
                // 首先删除相关的答题记录
                String deleteAnswersSql = "DELETE FROM evaluation_answers WHERE question_id IN " +
                    "(SELECT question_id FROM questions WHERE questionnaire_id = ?)";
                
                // 删除评估记录
                String deleteEvaluationsSql = "DELETE FROM evaluations WHERE questionnaire_id = ?";
                
                // 删除选项
                String deleteOptionsSql = "DELETE FROM options WHERE question_id IN " +
                    "(SELECT question_id FROM questions WHERE questionnaire_id = ?)";
                
                // 删除问题
                String deleteQuestionsSql = "DELETE FROM questions WHERE questionnaire_id = ?";
                
                // 删除问卷
                String deleteQuestionnaireSql = "DELETE FROM questionnaires WHERE questionnaire_id = ?";

                conn.setAutoCommit(false);
                try {
                    try (PreparedStatement pstmt = conn.prepareStatement(deleteAnswersSql)) {
                        pstmt.setInt(1, questionnaireId);
                        pstmt.executeUpdate();
                    }

                    try (PreparedStatement pstmt = conn.prepareStatement(deleteEvaluationsSql)) {
                        pstmt.setInt(1, questionnaireId);
                        pstmt.executeUpdate();
                    }

                    try (PreparedStatement pstmt = conn.prepareStatement(deleteOptionsSql)) {
                        pstmt.setInt(1, questionnaireId);
                        pstmt.executeUpdate();
                    }

                    try (PreparedStatement pstmt = conn.prepareStatement(deleteQuestionsSql)) {
                        pstmt.setInt(1, questionnaireId);
                        pstmt.executeUpdate();
                    }

                    try (PreparedStatement pstmt = conn.prepareStatement(deleteQuestionnaireSql)) {
                        pstmt.setInt(1, questionnaireId);
                        pstmt.executeUpdate();
                    }

                    conn.commit();
                    loadQuestionnaires();
                    JOptionPane.showMessageDialog(this, "问卷删除成功");
                } catch (Exception e) {
                    conn.rollback();
                    throw e;
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "删除问卷失败：" + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    private void viewQuestionnaire() {
        int selectedRow = questionnaireTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请选择要查看的问卷");
            return;
        }

        int questionnaireId = questionnaireIds.get(selectedRow);
        new QuestionnaireViewerFrame(questionnaireId).setVisible(true);
    }

    public void refreshQuestionnaires() {
        loadQuestionnaires();
    }

    public int getAdminId() {
        return adminId;
    }
} 