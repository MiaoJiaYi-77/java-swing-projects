package view.company;

import entity.User;
import utils.DBUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Date;

public class CompanyPositionPanel extends JPanel {
    private User currentUser;
    private int companyId;
    private JTable positionTable;
    private DefaultTableModel tableModel;
    private JButton addPositionButton;
    private JButton editPositionButton;
    private JButton deletePositionButton;

    public CompanyPositionPanel(User currentUser) {
        this.currentUser = currentUser;
        this.companyId = fetchCompanyId(currentUser.getId());
        initComponents();
        loadPositions();
    }

    private int fetchCompanyId(int userId) {
        int id = -1;
        try {
            Connection conn = DBUtil.getConnection();
            String sql = "SELECT id FROM companies WHERE user_id = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                id = rs.getInt("id");
            }
            rs.close();
            pstmt.close();
            DBUtil.closeConnection(conn);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return id;
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        // 创建标题
        JLabel titleLabel = new JLabel("职位管理", SwingConstants.CENTER);
        titleLabel.setFont(new Font("宋体", Font.BOLD, 20));
        add(titleLabel, BorderLayout.NORTH);

        // 创建表格
        String[] columnNames = {"职位ID", "职位名称", "招聘要求", "招聘规模", "发布日期", "截止日期", "状态"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        positionTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(positionTable);
        add(scrollPane, BorderLayout.CENTER);

        // 创建按钮面板
        JPanel buttonPanel = new JPanel();
        addPositionButton = new JButton("发布职位");
        editPositionButton = new JButton("编辑职位");
        deletePositionButton = new JButton("删除职位");

        addPositionButton.addActionListener(e -> showAddPositionDialog());
        editPositionButton.addActionListener(e -> {
            int selectedRow = positionTable.getSelectedRow();
            if (selectedRow >= 0) {
                int positionId = (int) positionTable.getValueAt(selectedRow, 0);
                showEditPositionDialog(positionId);
            } else {
                JOptionPane.showMessageDialog(this, "请先选择一个职位！");
            }
        });
        deletePositionButton.addActionListener(e -> {
            int selectedRow = positionTable.getSelectedRow();
            if (selectedRow >= 0) {
                int positionId = (int) positionTable.getValueAt(selectedRow, 0);
                deletePosition(positionId);
            } else {
                JOptionPane.showMessageDialog(this, "请先选择一个职位！");
            }
        });

        buttonPanel.add(addPositionButton);
        buttonPanel.add(editPositionButton);
        buttonPanel.add(deletePositionButton);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void loadPositions() {
        tableModel.setRowCount(0);
        try {
            Connection conn = DBUtil.getConnection();
            String sql = "SELECT * FROM internships WHERE company_id = ? ORDER BY post_date DESC";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, companyId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Object[] row = {
                    rs.getInt("id"),
                    rs.getString("position"),
                    rs.getString("requirements"),
                    rs.getInt("quota"),
                    rs.getDate("post_date"),
                    rs.getDate("deadline"),
                    rs.getString("status")
                };
                tableModel.addRow(row);
            }

            rs.close();
            pstmt.close();
            DBUtil.closeConnection(conn);
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载职位信息失败: " + e.getMessage());
        }
    }

    private void showAddPositionDialog() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "发布职位", true);
        dialog.setSize(400, 500);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // 职位名称
        JTextField positionNameField = new JTextField(20);
        // 工作地点
        JTextField locationField = new JTextField(20);
        // 薪资
        JTextField salaryField = new JTextField(20);
        // 需求人数
        JSpinner headcountSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 100, 1));
        // 职位描述
        JTextArea descriptionArea = new JTextArea(5, 20);
        descriptionArea.setLineWrap(true);
        JScrollPane descScrollPane = new JScrollPane(descriptionArea);
        // 要求
        JTextArea requirementsArea = new JTextArea(5, 20);
        requirementsArea.setLineWrap(true);
        JScrollPane reqScrollPane = new JScrollPane(requirementsArea);

        // 添加组件到面板
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("职位名称:"), gbc);
        gbc.gridx = 1;
        formPanel.add(positionNameField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("工作地点:"), gbc);
        gbc.gridx = 1;
        formPanel.add(locationField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("薪资:"), gbc);
        gbc.gridx = 1;
        formPanel.add(salaryField, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(new JLabel("需求人数:"), gbc);
        gbc.gridx = 1;
        formPanel.add(headcountSpinner, gbc);

        gbc.gridx = 0; gbc.gridy = 4;
        formPanel.add(new JLabel("职位描述:"), gbc);
        gbc.gridx = 1;
        formPanel.add(descScrollPane, gbc);

        gbc.gridx = 0; gbc.gridy = 5;
        formPanel.add(new JLabel("职位要求:"), gbc);
        gbc.gridx = 1;
        formPanel.add(reqScrollPane, gbc);

        // 按钮面板
        JPanel buttonPanel = new JPanel();
        JButton saveButton = new JButton("保存");
        JButton cancelButton = new JButton("取消");

        saveButton.addActionListener(e -> {
            try {
                String positionName = positionNameField.getText().trim();
                String location = locationField.getText().trim();
                String salary = salaryField.getText().trim();
                int headcount = (int) headcountSpinner.getValue();
                String description = descriptionArea.getText().trim();
                String requirements = requirementsArea.getText().trim();

                if (positionName.isEmpty() || location.isEmpty() || salary.isEmpty() || 
                    description.isEmpty() || requirements.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "请填写所有必填字段！");
                    return;
                }

                savePosition(positionName, location, salary, headcount, description, requirements);
                dialog.dispose();
                loadPositions();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "保存失败: " + ex.getMessage());
            }
        });

        cancelButton.addActionListener(e -> dialog.dispose());

        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);

        dialog.add(formPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void showEditPositionDialog(int positionId) {
        try {
            Connection conn = DBUtil.getConnection();
            String sql = "SELECT * FROM internships WHERE id = ? AND company_id = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, positionId);
            pstmt.setInt(2, companyId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "编辑职位", true);
                dialog.setSize(400, 500);
                dialog.setLocationRelativeTo(this);
                dialog.setLayout(new BorderLayout());

                JPanel formPanel = new JPanel(new GridBagLayout());
                GridBagConstraints gbc = new GridBagConstraints();
                gbc.insets = new Insets(5, 5, 5, 5);
                gbc.fill = GridBagConstraints.HORIZONTAL;

                // 职位名称
                JTextField positionNameField = new JTextField(rs.getString("position"), 20);
                // 工作地点
                JTextField locationField = new JTextField(rs.getString("requirements"), 20);
                // 薪资
                JTextField salaryField = new JTextField(rs.getString("salary"), 20);
                // 需求人数
                JSpinner headcountSpinner = new JSpinner(new SpinnerNumberModel(rs.getInt("quota"), 1, 100, 1));
                // 职位描述
                JTextArea descriptionArea = new JTextArea(rs.getString("description"), 5, 20);
                descriptionArea.setLineWrap(true);
                JScrollPane descScrollPane = new JScrollPane(descriptionArea);
                // 要求
                JTextArea requirementsArea = new JTextArea(rs.getString("requirements"), 5, 20);
                requirementsArea.setLineWrap(true);
                JScrollPane reqScrollPane = new JScrollPane(requirementsArea);

                // 添加组件到面板
                gbc.gridx = 0; gbc.gridy = 0;
                formPanel.add(new JLabel("职位名称:"), gbc);
                gbc.gridx = 1;
                formPanel.add(positionNameField, gbc);

                gbc.gridx = 0; gbc.gridy = 1;
                formPanel.add(new JLabel("工作地点:"), gbc);
                gbc.gridx = 1;
                formPanel.add(locationField, gbc);

                gbc.gridx = 0; gbc.gridy = 2;
                formPanel.add(new JLabel("薪资:"), gbc);
                gbc.gridx = 1;
                formPanel.add(salaryField, gbc);

                gbc.gridx = 0; gbc.gridy = 3;
                formPanel.add(new JLabel("需求人数:"), gbc);
                gbc.gridx = 1;
                formPanel.add(headcountSpinner, gbc);

                gbc.gridx = 0; gbc.gridy = 4;
                formPanel.add(new JLabel("职位描述:"), gbc);
                gbc.gridx = 1;
                formPanel.add(descScrollPane, gbc);

                gbc.gridx = 0; gbc.gridy = 5;
                formPanel.add(new JLabel("职位要求:"), gbc);
                gbc.gridx = 1;
                formPanel.add(reqScrollPane, gbc);

                // 按钮面板
                JPanel buttonPanel = new JPanel();
                JButton saveButton = new JButton("保存");
                JButton cancelButton = new JButton("取消");

                saveButton.addActionListener(e -> {
                    try {
                        String positionName = positionNameField.getText().trim();
                        String location = locationField.getText().trim();
                        String salary = salaryField.getText().trim();
                        int headcount = (int) headcountSpinner.getValue();
                        String description = descriptionArea.getText().trim();
                        String requirements = requirementsArea.getText().trim();

                        if (positionName.isEmpty() || location.isEmpty() || salary.isEmpty() || 
                            description.isEmpty() || requirements.isEmpty()) {
                            JOptionPane.showMessageDialog(dialog, "请填写所有必填字段！");
                            return;
                        }

                        updatePosition(positionId, positionName, location, salary, headcount, description, requirements);
                        dialog.dispose();
                        loadPositions();
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(dialog, "保存失败: " + ex.getMessage());
                    }
                });

                cancelButton.addActionListener(e -> dialog.dispose());

                buttonPanel.add(saveButton);
                buttonPanel.add(cancelButton);

                dialog.add(formPanel, BorderLayout.CENTER);
                dialog.add(buttonPanel, BorderLayout.SOUTH);
                dialog.setVisible(true);
            }

            rs.close();
            pstmt.close();
            DBUtil.closeConnection(conn);
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载职位信息失败: " + e.getMessage());
        }
    }

    private void savePosition(String positionName, String location, String salary, 
                            int headcount, String description, String requirements) {
        try {
            Connection conn = DBUtil.getConnection();
            String sql = "INSERT INTO internships (company_id, position, requirements, " +
                        "quota, post_date, status) " +
                        "VALUES (?, ?, ?, ?, ?, '开放')";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, companyId);
            pstmt.setString(2, positionName);
            pstmt.setString(3, requirements);
            pstmt.setInt(4, headcount);
            pstmt.setDate(5, new java.sql.Date(new java.util.Date().getTime()));
            pstmt.executeUpdate();

            pstmt.close();
            DBUtil.closeConnection(conn);
            JOptionPane.showMessageDialog(this, "职位发布成功！");
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "职位发布失败: " + e.getMessage());
        }
    }

    private void updatePosition(int positionId, String positionName, String location, String salary, 
                              int headcount, String description, String requirements) {
        try {
            Connection conn = DBUtil.getConnection();
            String sql = "UPDATE internships SET position = ?, requirements = ?, " +
                        "quota = ? WHERE id = ? AND company_id = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, positionName);
            pstmt.setString(2, requirements);
            pstmt.setInt(3, headcount);
            pstmt.setInt(4, positionId);
            pstmt.setInt(5, companyId);
            pstmt.executeUpdate();

            pstmt.close();
            DBUtil.closeConnection(conn);
            JOptionPane.showMessageDialog(this, "职位更新成功！");
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "职位更新失败: " + e.getMessage());
        }
    }

    private void deletePosition(int positionId) {
        int confirm = JOptionPane.showConfirmDialog(this,
            "确定要删除这个职位吗？这将同时删除所有相关的申请记录。",
            "确认删除",
            JOptionPane.YES_NO_OPTION);
            
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                Connection conn = DBUtil.getConnection();
                
                // 首先删除相关的申请记录
                String deleteApplicationsSql = "DELETE FROM applications WHERE internship_id = ?";
                PreparedStatement pstmt = conn.prepareStatement(deleteApplicationsSql);
                pstmt.setInt(1, positionId);
                pstmt.executeUpdate();
                
                // 然后删除职位
                String deletePositionSql = "DELETE FROM internships WHERE id = ? AND company_id = ?";
                pstmt = conn.prepareStatement(deletePositionSql);
                pstmt.setInt(1, positionId);
                pstmt.setInt(2, companyId);
                pstmt.executeUpdate();

                pstmt.close();
                DBUtil.closeConnection(conn);
                
                loadPositions();
                JOptionPane.showMessageDialog(this, "职位删除成功！");
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "职位删除失败: " + e.getMessage());
            }
        }
    }
} 