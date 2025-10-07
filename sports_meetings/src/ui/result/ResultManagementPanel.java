package ui.result;

import entity.User;
import utils.DBUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.io.*;
import java.util.List;

public class ResultManagementPanel extends JPanel {
    private JTabbedPane tabbedPane;
    private ResultEntryPanel resultEntryPanel;
    private TeamScorePanel teamScorePanel;
    private ResultQueryPanel resultQueryPanel;
    private final User currentUser;

    public ResultManagementPanel(User user) {
        this.currentUser = user;
        initComponents();
        setupLayout();
    }

    private void initComponents() {
        tabbedPane = new JTabbedPane();
        resultEntryPanel = new ResultEntryPanel(currentUser);
        teamScorePanel = new TeamScorePanel(currentUser);
        resultQueryPanel = new ResultQueryPanel(currentUser);

        tabbedPane.addTab("成绩录入", resultEntryPanel);
        tabbedPane.addTab("团体积分", teamScorePanel);
        tabbedPane.addTab("成绩查询", resultQueryPanel);
    }

    private void setupLayout() {
        setLayout(new BorderLayout());
        add(tabbedPane, BorderLayout.CENTER);
    }

    // 成绩录入面板
    class ResultEntryPanel extends JPanel {
        private JComboBox<String> eventComboBox;
        private JTable resultTable;
        private DefaultTableModel tableModel;
        private JButton importButton;
        private JButton saveButton;
        private JButton calculateRankingButton;
        private final User currentUser;

        public ResultEntryPanel(User user) {
            this.currentUser = user;
            initComponents();
            setupLayout();
            loadEvents();
        }

        private void initComponents() {
            // 初始化项目下拉框
            eventComboBox = new JComboBox<>();
            eventComboBox.addActionListener(e -> loadParticipants());

            // 初始化表格
            String[] columnNames = {"ID", "姓名", "学号", "院系", "分组", "赛道", "成绩", "排名"};
            tableModel = new DefaultTableModel(columnNames, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return column == 6; // 只允许编辑成绩列
                }
            };
            resultTable = new JTable(tableModel);

            // 初始化按钮
            importButton = new JButton("导入成绩");
            saveButton = new JButton("保存成绩");
            calculateRankingButton = new JButton("计算排名");

            // 添加按钮事件
            importButton.addActionListener(e -> importResults());
            saveButton.addActionListener(e -> saveResults());
            calculateRankingButton.addActionListener(e -> calculateRanking());
        }

        private void setupLayout() {
            setLayout(new BorderLayout());

            // 创建顶部面板
            JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            topPanel.add(new JLabel("选择项目："));
            topPanel.add(eventComboBox);
            topPanel.add(importButton);
            topPanel.add(calculateRankingButton);
            topPanel.add(saveButton);

            // 添加组件到面板
            add(topPanel, BorderLayout.NORTH);
            add(new JScrollPane(resultTable), BorderLayout.CENTER);
        }

        private void loadEvents() {
            eventComboBox.removeAllItems();

            try (Connection conn = DBUtil.getConnection()) {
                String sql = """
                    SELECT id, name, type, gender
                    FROM events
                    WHERE status = '已结束'
                    ORDER BY event_date
                """;

                PreparedStatement pstmt = conn.prepareStatement(sql);
                ResultSet rs = pstmt.executeQuery();

                while (rs.next()) {
                    String eventItem = rs.getInt("id") + " - " +
                            rs.getString("name") + " (" +
                            rs.getString("gender") + " " +
                            rs.getString("type") + ")";
                    eventComboBox.addItem(eventItem);
                }
            } catch (SQLException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "加载项目数据失败：" + e.getMessage());
            }
        }

        private void loadParticipants() {
            tableModel.setRowCount(0);

            if (eventComboBox.getSelectedItem() == null) {
                return;
            }

            try (Connection conn = DBUtil.getConnection()) {
                String eventId = ((String) eventComboBox.getSelectedItem()).split(" - ")[0];

                String sql = """
                    SELECT r.id, u.real_name, u.student_id, u.department,
                           r.group_number, r.track_number, r.result, r.ranking
                    FROM registrations r
                    JOIN users u ON r.user_id = u.id
                    WHERE r.event_id = ? AND r.status = '已通过'
                    ORDER BY r.group_number, r.track_number
                """;

                PreparedStatement pstmt = conn.prepareStatement(sql);
                pstmt.setInt(1, Integer.parseInt(eventId));
                ResultSet rs = pstmt.executeQuery();

                while (rs.next()) {
                    Vector<Object> row = new Vector<>();
                    row.add(rs.getInt("id"));
                    row.add(rs.getString("real_name"));
                    row.add(rs.getString("student_id"));
                    row.add(rs.getString("department"));
                    row.add(rs.getString("group_number"));
                    row.add(rs.getString("track_number"));
                    row.add(rs.getString("result"));
                    row.add(rs.getInt("ranking") == 0 ? null : rs.getInt("ranking"));

                    tableModel.addRow(row);
                }
            } catch (SQLException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "加载参赛者数据失败：" + e.getMessage());
            }
        }

        private void importResults() {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("选择成绩文件");
            fileChooser.setFileFilter(new javax.swing.filechooser.FileFilter() {
                public boolean accept(File f) {
                    return f.isDirectory() || f.getName().toLowerCase().endsWith(".csv");
                }

                public String getDescription() {
                    return "CSV文件 (*.csv)";
                }
            });

            int result = fileChooser.showOpenDialog(this);
            if (result == JFileChooser.APPROVE_OPTION) {
                try {
                    File file = fileChooser.getSelectedFile();
                    BufferedReader reader = new BufferedReader(new FileReader(file));
                    String line;
                    int successCount = 0;

                    // 跳过表头
                    reader.readLine();

                    while ((line = reader.readLine()) != null) {
                        String[] data = line.split(",");
                        if (data.length >= 2) {
                            String studentId = data[0].trim();
                            String scoreResult = data[1].trim();

                            // 更新表格中对应学号的成绩
                            for (int i = 0; i < tableModel.getRowCount(); i++) {
                                if (studentId.equals(tableModel.getValueAt(i, 2))) {
                                    tableModel.setValueAt(scoreResult, i, 6);
                                    successCount++;
                                    break;
                                }
                            }
                        }
                    }

                    reader.close();
                    JOptionPane.showMessageDialog(this, "成功导入 " + successCount + " 条成绩记录");
                } catch (Exception e) {
                    e.printStackTrace();
                    JOptionPane.showMessageDialog(this, "导入成绩失败：" + e.getMessage());
                }
            }
        }

        private void calculateRanking() {
            if (eventComboBox.getSelectedItem() == null) {
                JOptionPane.showMessageDialog(this, "请先选择一个项目");
                return;
            }

            // 获取项目类型（田赛/径赛）
            String eventItem = (String) eventComboBox.getSelectedItem();
            String eventType = eventItem.contains("田赛") ? "田赛" : "径赛";

            // 创建成绩-行号映射列表
            List<Map.Entry<Integer, Double>> resultList = new java.util.ArrayList<>();
            for (int i = 0; i < tableModel.getRowCount(); i++) {
                String resultStr = (String) tableModel.getValueAt(i, 6);
                if (resultStr != null && !resultStr.trim().isEmpty()) {
                    try {
                        double resultValue = Double.parseDouble(resultStr);
                        resultList.add(new AbstractMap.SimpleEntry<>(i, resultValue));
                    } catch (NumberFormatException e) {
                        JOptionPane.showMessageDialog(this,
                                "第 " + (i + 1) + " 行的成绩格式无效：" + resultStr,
                                "错误", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                }
            }

            // 根据项目类型排序
            if ("田赛".equals(eventType)) {
                // 田赛成绩大者排名靠前
                resultList.sort((a, b) -> Double.compare(b.getValue(), a.getValue()));
            } else {
                // 径赛成绩小者排名靠前
                resultList.sort((a, b) -> Double.compare(a.getValue(), b.getValue()));
            }

            // 更新排名
            for (int i = 0; i < resultList.size(); i++) {
                int rowIndex = resultList.get(i).getKey();
                tableModel.setValueAt(i + 1, rowIndex, 7);
            }

            JOptionPane.showMessageDialog(this, "排名计算完成");
        }

        private void saveResults() {
            if (eventComboBox.getSelectedItem() == null) {
                JOptionPane.showMessageDialog(this, "请先选择一个项目");
                return;
            }

            try (Connection conn = DBUtil.getConnection()) {
                conn.setAutoCommit(false);

                String sql = "UPDATE registrations SET result = ?, ranking = ? WHERE id = ?";
                PreparedStatement pstmt = conn.prepareStatement(sql);

                int updatedCount = 0;

                for (int i = 0; i < tableModel.getRowCount(); i++) {
                    int id = (int) tableModel.getValueAt(i, 0);
                    String result = (String) tableModel.getValueAt(i, 6);
                    Object ranking = tableModel.getValueAt(i, 7);

                    pstmt.setString(1, result);
                    if (ranking != null) {
                        pstmt.setInt(2, (Integer) ranking);
                    } else {
                        pstmt.setNull(2, Types.INTEGER);
                    }
                    pstmt.setInt(3, id);

                    updatedCount += pstmt.executeUpdate();
                }

                // 更新团体积分
                updateTeamScores(conn);

                conn.commit();
                JOptionPane.showMessageDialog(this, "成功保存 " + updatedCount + " 条成绩记录");
                loadParticipants();
            } catch (SQLException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "保存成绩失败：" + e.getMessage());
            }
        }

        private void updateTeamScores(Connection conn) throws SQLException {
            if (eventComboBox.getSelectedItem() == null) return;

            String eventId = ((String) eventComboBox.getSelectedItem()).split(" - ")[0];

            // 清除原有积分
            String deleteSql = "DELETE FROM team_scores WHERE event_id = ?";
            PreparedStatement deleteStmt = conn.prepareStatement(deleteSql);
            deleteStmt.setInt(1, Integer.parseInt(eventId));
            deleteStmt.executeUpdate();

            // 计算新积分
            Map<String, Integer> departmentScores = new HashMap<>();
            int[] scores = {7, 5, 3, 2, 1}; // 前五名积分：7,5,3,2,1

            for (int i = 0; i < tableModel.getRowCount(); i++) {
                Object rankingObj = tableModel.getValueAt(i, 7);
                if (rankingObj != null) {
                    int ranking = (Integer) rankingObj;
                    if (ranking <= 5) {
                        String department = (String) tableModel.getValueAt(i, 3);
                        int score = scores[ranking - 1];
                        departmentScores.merge(department, score, Integer::sum);
                    }
                }
            }

            // 保存积分
            String insertSql = "INSERT INTO team_scores (department, event_id, score) VALUES (?, ?, ?)";
            PreparedStatement insertStmt = conn.prepareStatement(insertSql);

            for (Map.Entry<String, Integer> entry : departmentScores.entrySet()) {
                insertStmt.setString(1, entry.getKey());
                insertStmt.setInt(2, Integer.parseInt(eventId));
                insertStmt.setInt(3, entry.getValue());
                insertStmt.executeUpdate();
            }
        }
    }

    // 团体积分面板
    class TeamScorePanel extends JPanel {
        private JTable scoreTable;
        private DefaultTableModel tableModel;
        private final User currentUser;

        public TeamScorePanel(User user) {
            this.currentUser = user;
            initComponents();
            setupLayout();
            loadTeamScores();
        }

        private void initComponents() {
            String[] columnNames = {"院系", "总积分", "项目数", "平均积分"};
            tableModel = new DefaultTableModel(columnNames, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };
            scoreTable = new JTable(tableModel);
        }

        private void setupLayout() {
            setLayout(new BorderLayout());
            add(new JScrollPane(scoreTable), BorderLayout.CENTER);
        }

        private void loadTeamScores() {
            tableModel.setRowCount(0);

            try (Connection conn = DBUtil.getConnection()) {
                String sql = """
                    SELECT department,
                           SUM(score) as total_score,
                           COUNT(DISTINCT event_id) as event_count,
                           ROUND(AVG(score), 2) as avg_score
                    FROM team_scores
                    GROUP BY department
                    ORDER BY total_score DESC
                """;

                PreparedStatement pstmt = conn.prepareStatement(sql);
                ResultSet rs = pstmt.executeQuery();

                while (rs.next()) {
                    Vector<Object> row = new Vector<>();
                    row.add(rs.getString("department"));
                    row.add(rs.getInt("total_score"));
                    row.add(rs.getInt("event_count"));
                    row.add(rs.getDouble("avg_score"));

                    tableModel.addRow(row);
                }
            } catch (SQLException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "加载团体积分失败：" + e.getMessage());
            }
        }
    }

    // 成绩查询面板
    class ResultQueryPanel extends JPanel {
        private JComboBox<String> eventComboBox;
        private JComboBox<String> departmentComboBox;
        private JTable resultTable;
        private DefaultTableModel tableModel;
        private JButton queryButton;
        private JButton exportButton;
        private final User currentUser;

        public ResultQueryPanel(User user) {
            this.currentUser = user;
            initComponents();
            setupLayout();
            loadEvents();
            loadDepartments();
        }

        private void initComponents() {
            // 初始化下拉框
            eventComboBox = new JComboBox<>();
            eventComboBox.addItem("全部项目");
            
            departmentComboBox = new JComboBox<>();
            departmentComboBox.addItem("全部院系");

            // 初始化表格
            String[] columnNames = {"项目名称", "类型", "姓名", "学号", "院系", "成绩", "排名"};
            tableModel = new DefaultTableModel(columnNames, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };
            resultTable = new JTable(tableModel);

            // 初始化按钮
            queryButton = new JButton("查询");
            exportButton = new JButton("导出成绩");

            // 添加按钮事件
            queryButton.addActionListener(e -> queryResults());
            exportButton.addActionListener(e -> exportResults());
        }

        private void setupLayout() {
            setLayout(new BorderLayout());

            // 创建顶部面板
            JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            topPanel.add(new JLabel("项目："));
            topPanel.add(eventComboBox);
            topPanel.add(Box.createHorizontalStrut(20));
            topPanel.add(new JLabel("院系："));
            topPanel.add(departmentComboBox);
            topPanel.add(Box.createHorizontalStrut(20));
            topPanel.add(queryButton);
            topPanel.add(exportButton);

            // 添加组件到面板
            add(topPanel, BorderLayout.NORTH);
            add(new JScrollPane(resultTable), BorderLayout.CENTER);
        }

        private void loadEvents() {
            try (Connection conn = DBUtil.getConnection()) {
                String sql = """
                    SELECT DISTINCT id, name, type, gender, event_date
                    FROM events
                    WHERE status = '已结束'
                    ORDER BY event_date
                """;

                PreparedStatement pstmt = conn.prepareStatement(sql);
                ResultSet rs = pstmt.executeQuery();

                while (rs.next()) {
                    String eventItem = rs.getInt("id") + " - " +
                            rs.getString("name") + " (" +
                            rs.getString("gender") + " " +
                            rs.getString("type") + ")";
                    eventComboBox.addItem(eventItem);
                }
            } catch (SQLException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "加载项目数据失败：" + e.getMessage());
            }
        }

        private void loadDepartments() {
            try (Connection conn = DBUtil.getConnection()) {
                String sql = "SELECT DISTINCT department FROM users WHERE department != '系统管理员' ORDER BY department";
                PreparedStatement pstmt = conn.prepareStatement(sql);
                ResultSet rs = pstmt.executeQuery();

                while (rs.next()) {
                    departmentComboBox.addItem(rs.getString("department"));
                }
            } catch (SQLException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "加载院系数据失败：" + e.getMessage());
            }
        }

        private void queryResults() {
            tableModel.setRowCount(0);

            try (Connection conn = DBUtil.getConnection()) {
                StringBuilder sqlBuilder = new StringBuilder();
                sqlBuilder.append("""
                    SELECT e.name, e.type, u.real_name, u.student_id, u.department,
                           r.result, r.ranking
                    FROM registrations r
                    JOIN events e ON r.event_id = e.id
                    JOIN users u ON r.user_id = u.id
                    WHERE r.status = '已通过' AND r.result IS NOT NULL
                """);

                // 添加筛选条件
                List<Object> params = new java.util.ArrayList<>();
                String selectedEvent = (String) eventComboBox.getSelectedItem();
                String selectedDepartment = (String) departmentComboBox.getSelectedItem();

                if (selectedEvent != null && !selectedEvent.equals("全部项目")) {
                    String eventId = selectedEvent.split(" - ")[0];
                    sqlBuilder.append(" AND e.id = ?");
                    params.add(Integer.parseInt(eventId));
                }

                if (selectedDepartment != null && !selectedDepartment.equals("全部院系")) {
                    sqlBuilder.append(" AND u.department = ?");
                    params.add(selectedDepartment);
                }

                sqlBuilder.append(" ORDER BY e.name, r.ranking");

                PreparedStatement pstmt = conn.prepareStatement(sqlBuilder.toString());
                for (int i = 0; i < params.size(); i++) {
                    pstmt.setObject(i + 1, params.get(i));
                }

                ResultSet rs = pstmt.executeQuery();

                while (rs.next()) {
                    Vector<Object> row = new Vector<>();
                    row.add(rs.getString("name"));
                    row.add(rs.getString("type"));
                    row.add(rs.getString("real_name"));
                    row.add(rs.getString("student_id"));
                    row.add(rs.getString("department"));
                    row.add(rs.getString("result"));
                    row.add(rs.getInt("ranking"));

                    tableModel.addRow(row);
                }
            } catch (SQLException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "查询成绩失败：" + e.getMessage());
            }
        }

        private void exportResults() {
            if (tableModel.getRowCount() == 0) {
                JOptionPane.showMessageDialog(this, "没有可导出的成绩数据");
                return;
            }

            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("导出成绩");
            fileChooser.setSelectedFile(new File("比赛成绩.csv"));

            int result = fileChooser.showSaveDialog(this);
            if (result == JFileChooser.APPROVE_OPTION) {
                try {
                    File file = fileChooser.getSelectedFile();
                    String filePath = file.getAbsolutePath();
                    if (!filePath.toLowerCase().endsWith(".csv")) {
                        filePath += ".csv";
                    }

                    FileWriter writer = new FileWriter(filePath);

                    // 写入表头
                    for (int i = 0; i < tableModel.getColumnCount(); i++) {
                        writer.append(tableModel.getColumnName(i));
                        if (i < tableModel.getColumnCount() - 1) {
                            writer.append(",");
                        }
                    }
                    writer.append("\n");

                    // 写入数据
                    for (int i = 0; i < tableModel.getRowCount(); i++) {
                        for (int j = 0; j < tableModel.getColumnCount(); j++) {
                            writer.append(String.valueOf(tableModel.getValueAt(i, j)));
                            if (j < tableModel.getColumnCount() - 1) {
                                writer.append(",");
                            }
                        }
                        writer.append("\n");
                    }

                    writer.close();
                    JOptionPane.showMessageDialog(this, "成绩数据已成功导出到：" + filePath);
                } catch (IOException e) {
                    e.printStackTrace();
                    JOptionPane.showMessageDialog(this, "导出成绩失败：" + e.getMessage());
                }
            }
        }
    }
} 