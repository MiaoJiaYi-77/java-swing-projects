package view;

import model.User;
import util.DatabaseUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.sql.*;
import java.util.Vector;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;

public class TranscriptManagementPanel extends JPanel {
    private User currentUser;
    private JTable studentTable;
    private DefaultTableModel tableModel;
    private JComboBox<String> collegeCombo;
    private JComboBox<String> majorCombo;
    private JButton exportButton;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm");

    public TranscriptManagementPanel(User user) {
        this.currentUser = user;
        setLayout(new BorderLayout());
        initializeUI();
        loadColleges();
        loadStudents();
    }

    private void initializeUI() {
        // 创建筛选面板
        JPanel filterPanel = new JPanel();
        filterPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 10));
        filterPanel.setBackground(new Color(245, 245, 245));
        filterPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        // 设置下拉框样式
        collegeCombo = createStyledComboBox();
        majorCombo = createStyledComboBox();

        // 创建标签
        JLabel collegeLabel = createStyledLabel("学院:");
        JLabel majorLabel = createStyledLabel("专业:");

        // 创建按钮
        JButton filterButton = createStyledButton("筛选", new Color(65, 105, 225));
        exportButton = createStyledButton("批量导出成绩单", new Color(46, 139, 87));

        filterPanel.add(collegeLabel);
        filterPanel.add(collegeCombo);
        filterPanel.add(majorLabel);
        filterPanel.add(majorCombo);
        filterPanel.add(filterButton);
        filterPanel.add(exportButton);

        // 创建表格
        String[] columnNames = {"学号", "姓名", "学院", "专业", "班级"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        studentTable = new JTable(tableModel);
        studentTable.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);

        // 设置表格样式
        studentTable.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        studentTable.setRowHeight(30);
        studentTable.setIntercellSpacing(new Dimension(10, 5));
        studentTable.setShowGrid(true);
        studentTable.setGridColor(new Color(230, 230, 230));
        
        // 设置表头样式
        JTableHeader header = studentTable.getTableHeader();
        header.setFont(new Font("微软雅黑", Font.BOLD, 12));
        header.setBackground(new Color(240, 240, 240));
        header.setForeground(Color.BLACK);
        header.setPreferredSize(new Dimension(header.getWidth(), 35));
        
        // 设置单元格居中对齐
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < studentTable.getColumnCount(); i++) {
            studentTable.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        // 添加事件监听
        filterButton.addActionListener(e -> loadStudents());
        collegeCombo.addActionListener(e -> loadMajors());
        exportButton.addActionListener(e -> exportTranscripts());

        // 添加组件到面板
        add(filterPanel, BorderLayout.NORTH);
        JScrollPane scrollPane = new JScrollPane(studentTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        add(scrollPane, BorderLayout.CENTER);

        // 设置面板样式
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
    }

    private JComboBox<String> createStyledComboBox() {
        JComboBox<String> comboBox = new JComboBox<>();
        comboBox.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        comboBox.setPreferredSize(new Dimension(150, 30));
        return comboBox;
    }

    private JLabel createStyledLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        return label;
    }

    private JButton createStyledButton(String text, Color backgroundColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        button.setForeground(Color.WHITE);
        button.setBackground(backgroundColor);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setPreferredSize(new Dimension(120, 30));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    private void showWarningMessage(String message) {
        JOptionPane.showMessageDialog(this, message, "警告",
                JOptionPane.WARNING_MESSAGE);
    }

    private void loadColleges() {
        collegeCombo.removeAllItems();
        try (Connection conn = DatabaseUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT DISTINCT college FROM users WHERE role = 'student' AND college IS NOT NULL ORDER BY college")) {
            collegeCombo.addItem("全部");
            while (rs.next()) {
                collegeCombo.addItem(rs.getString("college"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        loadMajors();
    }

    private void loadMajors() {
        majorCombo.removeAllItems();
        String selectedCollege = (String) collegeCombo.getSelectedItem();
        if (selectedCollege == null || "全部".equals(selectedCollege)) {
            majorCombo.addItem("全部");
            return;
        }
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT DISTINCT major FROM users WHERE role = 'student' AND college = ? AND major IS NOT NULL ORDER BY major")) {
            stmt.setString(1, selectedCollege);
            ResultSet rs = stmt.executeQuery();
            majorCombo.addItem("全部");
            while (rs.next()) {
                majorCombo.addItem(rs.getString("major"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void loadStudents() {
        tableModel.setRowCount(0);
        String selectedCollege = (String) collegeCombo.getSelectedItem();
        String selectedMajor = (String) majorCombo.getSelectedItem();
        StringBuilder sql = new StringBuilder("SELECT * FROM users WHERE role = 'student'");
        if (selectedCollege != null && !"全部".equals(selectedCollege)) {
            sql.append(" AND college = '").append(selectedCollege.replace("'", "''")).append("'");
        }
        if (selectedMajor != null && !"全部".equals(selectedMajor)) {
            sql.append(" AND major = '").append(selectedMajor.replace("'", "''")).append("'");
        }
        sql.append(" ORDER BY college, major, class_name, user_id");
        try (Connection conn = DatabaseUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql.toString())) {
            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getString("user_id"));
                row.add(rs.getString("name"));
                row.add(rs.getString("college"));
                row.add(rs.getString("major"));
                row.add(rs.getString("class_name"));
                tableModel.addRow(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void exportTranscripts() {
        int[] selectedRows = studentTable.getSelectedRows();
        if (selectedRows.length == 0) {
            JOptionPane.showMessageDialog(this, "请先选择要导出的学生！");
            return;
        }
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("选择导出文件夹");
        fileChooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            java.io.File dir = fileChooser.getSelectedFile();
            for (int row : selectedRows) {
                String userId = (String) tableModel.getValueAt(row, 0);
                String name = (String) tableModel.getValueAt(row, 1);
                exportSingleTranscript(userId, name, dir);
            }
            JOptionPane.showMessageDialog(this, "成绩单导出完成！");
        }
    }

    private void exportSingleTranscript(String userId, String name, java.io.File dir) {
        try (Connection conn = DatabaseUtil.getConnection()) {
            double totalCredit = 0.0;
            StringBuilder sb = new StringBuilder();
            sb.append("学生成绩单\n");
            sb.append("学号：").append(userId).append("\n");
            sb.append("姓名：").append(name).append("\n");
            sb.append("\n类型\t名称\t学分\t状态\t获得时间\n");
            // 活动
            try (PreparedStatement stmt = conn.prepareStatement(
                    "SELECT a.title, a.credit, ar.status, ar.register_time " +
                    "FROM activities a " +
                    "JOIN activity_registrations ar ON a.activity_id = ar.activity_id " +
                    "WHERE ar.user_id = ? AND ar.status = 'completed'")) {
                stmt.setString(1, userId);
                ResultSet rs = stmt.executeQuery();
                while (rs.next()) {
                    sb.append("活动\t");
                    sb.append(rs.getString("title")).append("\t");
                    double credit = rs.getDouble("credit");
                    sb.append(credit).append("\t");
                    sb.append(rs.getString("status")).append("\t");
                    sb.append(dateFormat.format(rs.getTimestamp("register_time"))).append("\n");
                    totalCredit += credit;
                }
            }
            // 证书
            try (PreparedStatement stmt = conn.prepareStatement(
                    "SELECT * FROM certificates WHERE user_id = ? AND status = 'approved'")) {
                stmt.setString(1, userId);
                ResultSet rs = stmt.executeQuery();
                while (rs.next()) {
                    sb.append("证书\t");
                    sb.append(rs.getString("title")).append("\t");
                    double credit = rs.getDouble("credit");
                    sb.append(credit).append("\t");
                    sb.append(rs.getString("status")).append("\t");
                    sb.append(dateFormat.format(rs.getTimestamp("create_time"))).append("\n");
                    totalCredit += credit;
                }
            }
            sb.append("\n总学分：").append(totalCredit).append("\n");
            java.io.File file = new java.io.File(dir, name + "_成绩单.txt");
            try (PrintWriter writer = new PrintWriter(file, "UTF-8")) {
                writer.print(sb.toString());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
} 