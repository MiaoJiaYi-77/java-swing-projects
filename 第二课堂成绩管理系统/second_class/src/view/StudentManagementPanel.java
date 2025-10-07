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

public class StudentManagementPanel extends JPanel {
    private JTable studentTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private User currentUser;

    public StudentManagementPanel(User user) {
        this.currentUser = user;
        setLayout(new BorderLayout());
        initializeUI();
        loadStudents("");
    }

    private void initializeUI() {
        // 创建搜索面板
        JPanel searchPanel = new JPanel();
        searchPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 10));
        searchPanel.setBackground(new Color(245, 245, 245));
        searchPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        // 创建搜索组件
        JLabel searchLabel = createStyledLabel("搜索：");
        searchField = createStyledTextField(20);
        JButton searchButton = createStyledButton("搜索", new Color(65, 105, 225));
        JButton resetButton = createStyledButton("重置", new Color(100, 149, 237));
        
        searchPanel.add(searchLabel);
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(resetButton);

        // 创建表格模型
        String[] columnNames = {"学号", "姓名", "学院", "专业", "班级"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        studentTable = new JTable(tableModel);
        studentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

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

        // 创建工具栏
        JPanel toolBar = new JPanel();
        toolBar.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 10));
        toolBar.setBackground(new Color(245, 245, 245));
        toolBar.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        JButton editButton = createStyledButton("编辑信息", new Color(46, 139, 87));
        JButton viewActivitiesButton = createStyledButton("查看活动记录", new Color(255, 140, 0));
        JButton viewTranscriptButton = createStyledButton("查看成绩单", new Color(147, 112, 219));

        toolBar.add(editButton);
        toolBar.add(viewActivitiesButton);
        toolBar.add(viewTranscriptButton);

        // 添加按钮事件
        searchButton.addActionListener(e -> loadStudents(searchField.getText()));
        resetButton.addActionListener(e -> {
            searchField.setText("");
            loadStudents("");
        });
        editButton.addActionListener(e -> {
            int selectedRow = studentTable.getSelectedRow();
            if (selectedRow != -1) {
                showEditStudentDialog(selectedRow);
            } else {
                showWarningMessage("请先选择一个学生！");
            }
        });
        viewActivitiesButton.addActionListener(e -> {
            int selectedRow = studentTable.getSelectedRow();
            if (selectedRow != -1) {
                showStudentActivities(selectedRow);
            } else {
                showWarningMessage("请先选择一个学生！");
            }
        });
        viewTranscriptButton.addActionListener(e -> {
            int selectedRow = studentTable.getSelectedRow();
            if (selectedRow != -1) {
                showStudentTranscript(selectedRow);
            } else {
                showWarningMessage("请先选择一个学生！");
            }
        });

        // 组装面板
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(245, 245, 245));
        topPanel.add(searchPanel, BorderLayout.NORTH);
        topPanel.add(toolBar, BorderLayout.CENTER);

        // 添加组件到面板
        add(topPanel, BorderLayout.NORTH);
        JScrollPane scrollPane = new JScrollPane(studentTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        add(scrollPane, BorderLayout.CENTER);

        // 设置面板样式
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
    }

    private JLabel createStyledLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        return label;
    }

    private JTextField createStyledTextField(int columns) {
        JTextField textField = new JTextField(columns);
        textField.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        textField.setPreferredSize(new Dimension(textField.getPreferredSize().width, 30));
        return textField;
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

    private void loadStudents(String searchText) {
        tableModel.setRowCount(0);
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                     "SELECT * FROM users WHERE role = 'student' " +
                     "AND (user_id LIKE ? OR name LIKE ? OR college LIKE ? OR major LIKE ? OR class_name LIKE ?) " +
                     "ORDER BY college, major, class_name, user_id")) {
            
            String searchPattern = "%" + searchText + "%";
            for (int i = 1; i <= 5; i++) {
                stmt.setString(i, searchPattern);
            }
            
            ResultSet rs = stmt.executeQuery();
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
            JOptionPane.showMessageDialog(this, "加载学生列表失败：" + e.getMessage());
        }
    }

    private void showEditStudentDialog(int row) {
        String userId = (String) tableModel.getValueAt(row, 0);
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                     "SELECT * FROM users WHERE user_id = ?")) {
            
            stmt.setString(1, userId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                User student = new User();
                student.setUserId(rs.getString("user_id"));
                student.setName(rs.getString("name"));
                student.setRole(rs.getString("role"));
                student.setCollege(rs.getString("college"));
                student.setMajor(rs.getString("major"));
                student.setClassName(rs.getString("class_name"));

                StudentDialog dialog = new StudentDialog(
                    (JFrame) SwingUtilities.getWindowAncestor(this), student);
                dialog.setVisible(true);
                loadStudents(searchField.getText());
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载学生信息失败：" + e.getMessage());
        }
    }

    private void showStudentActivities(int row) {
        String userId = (String) tableModel.getValueAt(row, 0);
        String studentName = (String) tableModel.getValueAt(row, 1);
        StudentActivitiesDialog dialog = new StudentActivitiesDialog(
            (JFrame) SwingUtilities.getWindowAncestor(this), userId, studentName);
        dialog.setVisible(true);
    }

    private void showStudentTranscript(int row) {
        String userId = (String) tableModel.getValueAt(row, 0);
        String studentName = (String) tableModel.getValueAt(row, 1);
        StudentTranscriptDialog dialog = new StudentTranscriptDialog(
            (JFrame) SwingUtilities.getWindowAncestor(this), userId, studentName);
        dialog.setVisible(true);
    }
} 