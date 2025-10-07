package ui.result;

import entity.User;
import utils.DBUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Vector;

public class ResultQueryUserPanel extends JPanel {
    private JComboBox<String> eventComboBox;
    private JComboBox<String> departmentComboBox;
    private JTable resultTable;
    private DefaultTableModel tableModel;
    private JButton queryButton;
    private JButton exportButton;
    private JRadioButton allResultsRadio;
    private JRadioButton myResultsRadio;
    private final User currentUser;

    public ResultQueryUserPanel(User user) {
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

        // 初始化单选按钮
        allResultsRadio = new JRadioButton("所有成绩", true);
        myResultsRadio = new JRadioButton("我的成绩");
        
        ButtonGroup group = new ButtonGroup();
        group.add(allResultsRadio);
        group.add(myResultsRadio);

        // 初始化表格
        String[] columnNames = {"项目名称", "类型", "性别", "姓名", "学号", "院系", "成绩", "排名"};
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
        
        // 添加单选按钮
        JPanel radioPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        radioPanel.add(allResultsRadio);
        radioPanel.add(myResultsRadio);
        
        // 创建按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttonPanel.add(queryButton);
        buttonPanel.add(exportButton);
        
        // 组合顶部控件
        JPanel controlPanel = new JPanel(new BorderLayout());
        controlPanel.add(topPanel, BorderLayout.NORTH);
        controlPanel.add(radioPanel, BorderLayout.CENTER);
        controlPanel.add(buttonPanel, BorderLayout.SOUTH);

        // 添加组件到面板
        add(controlPanel, BorderLayout.NORTH);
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
                SELECT e.name, e.type, e.gender, u.real_name, u.student_id, u.department,
                       r.result, r.ranking
                FROM registrations r
                JOIN events e ON r.event_id = e.id
                JOIN users u ON r.user_id = u.id
                WHERE r.status = '已通过' AND r.result IS NOT NULL
            """);

            // 添加筛选条件
            List<Object> params = new ArrayList<>();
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
            
            // 如果选择了"我的成绩"，则只显示当前用户的成绩
            if (myResultsRadio.isSelected()) {
                sqlBuilder.append(" AND u.id = ?");
                params.add(currentUser.getId());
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
                row.add(rs.getString("gender"));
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