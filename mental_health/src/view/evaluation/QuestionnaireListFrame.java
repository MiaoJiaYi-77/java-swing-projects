package view.evaluation;

import util.DatabaseUtil;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Vector;

public class QuestionnaireListFrame extends JFrame {
    private int userId;
    private JTable questionnaireTable;
    private Vector<Integer> questionnaireIds = new Vector<>();

    public QuestionnaireListFrame(int userId) {
        this.userId = userId;
        setTitle("心理健康测评 - 问卷列表");
        setSize(800, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // 创建主面板
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 创建顶部标题
        JLabel titleLabel = new JLabel("可用的测评问卷", SwingConstants.CENTER);
        titleLabel.setFont(new Font("宋体", Font.BOLD, 24));
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        // 创建问卷表格
        createQuestionnaireTable(mainPanel);

        // 创建底部按钮面板
        JPanel buttonPanel = new JPanel();
        JButton startButton = new JButton("开始测评");
        JButton backButton = new JButton("返回");

        startButton.addActionListener(e -> startQuestionnaire());
        backButton.addActionListener(e -> dispose());

        buttonPanel.add(startButton);
        buttonPanel.add(backButton);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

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

        Vector<Vector<String>> data = new Vector<>();
        questionnaireTable = new JTable(data, columnNames);
        questionnaireTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // 设置表格样式
        questionnaireTable.setRowHeight(30);
        questionnaireTable.getTableHeader().setReorderingAllowed(false);
        questionnaireTable.getTableHeader().setResizingAllowed(false);

        // 添加到滚动面板
        JScrollPane scrollPane = new JScrollPane(questionnaireTable);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
    }

    private void loadQuestionnaires() {
        try (Connection conn = DatabaseUtil.getConnection()) {
            String sql = "SELECT questionnaire_id, title, description, estimated_time, category " +
                        "FROM questionnaires WHERE status = 'published'";
            
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                ResultSet rs = pstmt.executeQuery();
                Vector<Vector<String>> data = new Vector<>();
                
                while (rs.next()) {
                    Vector<String> row = new Vector<>();
                    questionnaireIds.add(rs.getInt("questionnaire_id"));
                    row.add(rs.getString("title"));
                    row.add(rs.getString("description"));
                    row.add(String.valueOf(rs.getInt("estimated_time")));
                    row.add(rs.getString("category"));
                    data.add(row);
                }
                
                questionnaireTable.setModel(new DefaultTableModel(data, getColumnNames()));
                setColumnWidths();
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "加载问卷列表失败：" + e.getMessage());
            e.printStackTrace();
        }
    }

    private Vector<String> getColumnNames() {
        Vector<String> columnNames = new Vector<>();
        columnNames.add("问卷标题");
        columnNames.add("问卷描述");
        columnNames.add("预计用时(分钟)");
        columnNames.add("问卷类别");
        return columnNames;
    }

    private void setColumnWidths() {
        questionnaireTable.getColumnModel().getColumn(0).setPreferredWidth(150);
        questionnaireTable.getColumnModel().getColumn(1).setPreferredWidth(300);
        questionnaireTable.getColumnModel().getColumn(2).setPreferredWidth(100);
        questionnaireTable.getColumnModel().getColumn(3).setPreferredWidth(100);
    }

    private void startQuestionnaire() {
        int selectedRow = questionnaireTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请选择一个问卷");
            return;
        }

        int questionnaireId = questionnaireIds.get(selectedRow);
        new QuestionnaireFrame(userId, questionnaireId).setVisible(true);
        this.dispose();
    }
} 