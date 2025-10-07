package ui.user;

import entity.User;
import utils.DBUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.Vector;

public class UserManagementPanel extends JPanel {
    private JTable userTable;
    private DefaultTableModel tableModel;
    private JButton addButton;
    private JButton editButton;
    private JButton deleteButton;
    private JButton refreshButton;
    private JTextField searchField;
    private JButton searchButton;
    private final User currentUser;

    public UserManagementPanel(User user) {
        this.currentUser = user;
        initComponents();
        setupLayout();
        loadUsers();
    }

    private void initComponents() {
        // 初始化表格
        String[] columnNames = {"ID", "用户名", "姓名", "学号", "院系", "角色"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        userTable = new JTable(tableModel);
        userTable.getSelectionModel().setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // 初始化搜索组件
        searchField = new JTextField(20);
        searchButton = new JButton("搜索");
        searchButton.addActionListener(e -> searchUsers());

        // 初始化按钮
        addButton = new JButton("添加用户");
        editButton = new JButton("编辑");
        deleteButton = new JButton("删除");
        refreshButton = new JButton("刷新");

        // 添加按钮事件
        addButton.addActionListener(e -> addUser());
        editButton.addActionListener(e -> editUser());
        deleteButton.addActionListener(e -> deleteUser());
        refreshButton.addActionListener(e -> loadUsers());
    }

    private void setupLayout() {
        setLayout(new BorderLayout());

        // 创建搜索面板
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.add(new JLabel("搜索："));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(refreshButton);

        // 创建按钮面板
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);

        // 创建顶部面板
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(searchPanel, BorderLayout.WEST);
        topPanel.add(buttonPanel, BorderLayout.EAST);

        // 添加组件到面板
        add(topPanel, BorderLayout.NORTH);
        add(new JScrollPane(userTable), BorderLayout.CENTER);
    }

    private void loadUsers() {
        tableModel.setRowCount(0);

        try (Connection conn = DBUtil.getConnection()) {
            String sql = """
                SELECT id, username, real_name, student_id, department, role
                FROM users
                ORDER BY id
            """;

            PreparedStatement pstmt = conn.prepareStatement(sql);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getInt("id"));
                row.add(rs.getString("username"));
                row.add(rs.getString("real_name"));
                row.add(rs.getString("student_id"));
                row.add(rs.getString("department"));
                
                int role = rs.getInt("role");
                row.add(role == 1 ? "管理员" : "普通用户");
                
                tableModel.addRow(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载用户数据失败：" + e.getMessage());
        }
    }
    
    private void searchUsers() {
        String keyword = searchField.getText().trim();
        if (keyword.isEmpty()) {
            loadUsers();
            return;
        }

        tableModel.setRowCount(0);

        try (Connection conn = DBUtil.getConnection()) {
            String sql = """
                SELECT id, username, real_name, student_id, department, role
                FROM users
                WHERE username LIKE ? OR real_name LIKE ? OR student_id LIKE ? OR department LIKE ?
                ORDER BY id
            """;

            PreparedStatement pstmt = conn.prepareStatement(sql);
            String searchPattern = "%" + keyword + "%";
            pstmt.setString(1, searchPattern);
            pstmt.setString(2, searchPattern);
            pstmt.setString(3, searchPattern);
            pstmt.setString(4, searchPattern);
            
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getInt("id"));
                row.add(rs.getString("username"));
                row.add(rs.getString("real_name"));
                row.add(rs.getString("student_id"));
                row.add(rs.getString("department"));
                
                int role = rs.getInt("role");
                row.add(role == 1 ? "管理员" : "普通用户");
                
                tableModel.addRow(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "搜索用户失败：" + e.getMessage());
        }
    }

    private void addUser() {
        UserDialog dialog = new UserDialog(SwingUtilities.getWindowAncestor(this), null);
        dialog.setVisible(true);
        
        if (dialog.isConfirmed()) {
            loadUsers();
        }
    }

    private void editUser() {
        int selectedRow = userTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请选择要编辑的用户");
            return;
        }
        
        int userId = (int) tableModel.getValueAt(selectedRow, 0);
        
        try (Connection conn = DBUtil.getConnection()) {
            String sql = "SELECT * FROM users WHERE id = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                User user = new User();
                user.setId(rs.getInt("id"));
                user.setUsername(rs.getString("username"));
                user.setPassword(rs.getString("password"));
                user.setRealName(rs.getString("real_name"));
                user.setStudentId(rs.getString("student_id"));
                user.setDepartment(rs.getString("department"));
                user.setRole(rs.getInt("role"));
                
                UserDialog dialog = new UserDialog(SwingUtilities.getWindowAncestor(this), user);
                dialog.setVisible(true);
                
                if (dialog.isConfirmed()) {
                    loadUsers();
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "获取用户信息失败：" + e.getMessage());
        }
    }

    private void deleteUser() {
        int selectedRow = userTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请选择要删除的用户");
            return;
        }
        
        int userId = (int) tableModel.getValueAt(selectedRow, 0);
        String username = (String) tableModel.getValueAt(selectedRow, 1);
        
        // 不允许删除自己
        if (userId == currentUser.getId()) {
            JOptionPane.showMessageDialog(this, "不能删除当前登录的用户");
            return;
        }
        
        int option = JOptionPane.showConfirmDialog(
            this,
            "确定要删除用户 \"" + username + "\" 吗？",
            "确认删除",
            JOptionPane.YES_NO_OPTION
        );
        
        if (option == JOptionPane.YES_OPTION) {
            try (Connection conn = DBUtil.getConnection()) {
                // 检查是否有关联的报名记录
                String checkSql = "SELECT COUNT(*) FROM registrations WHERE user_id = ?";
                PreparedStatement checkStmt = conn.prepareStatement(checkSql);
                checkStmt.setInt(1, userId);
                ResultSet checkRs = checkStmt.executeQuery();
                
                if (checkRs.next() && checkRs.getInt(1) > 0) {
                    JOptionPane.showMessageDialog(this, 
                        "该用户有关联的报名记录，无法删除。请先删除相关报名记录。",
                        "删除失败",
                        JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                // 执行删除操作
                String sql = "DELETE FROM users WHERE id = ?";
                PreparedStatement pstmt = conn.prepareStatement(sql);
                pstmt.setInt(1, userId);
                
                int result = pstmt.executeUpdate();
                if (result > 0) {
                    JOptionPane.showMessageDialog(this, "用户删除成功");
                    loadUsers();
                }
            } catch (SQLException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "删除用户失败：" + e.getMessage());
            }
        }
    }
    
    // 用户信息对话框
    class UserDialog extends JDialog {
        private JTextField usernameField;
        private JPasswordField passwordField;
        private JTextField realNameField;
        private JTextField studentIdField;
        private JTextField departmentField;
        private JComboBox<String> roleComboBox;
        private JButton confirmButton;
        private JButton cancelButton;
        private boolean confirmed = false;
        private User user;
        
        public UserDialog(Window owner, User user) {
            super(owner, user == null ? "添加用户" : "编辑用户", ModalityType.APPLICATION_MODAL);
            this.user = user;
            initComponents();
            setupLayout();
            if (user != null) {
                loadUserData();
            }
            pack();
            setLocationRelativeTo(owner);
        }
        
        private void initComponents() {
            usernameField = new JTextField(20);
            passwordField = new JPasswordField(20);
            realNameField = new JTextField(20);
            studentIdField = new JTextField(20);
            departmentField = new JTextField(20);
            
            String[] roles = {"普通用户", "管理员"};
            roleComboBox = new JComboBox<>(roles);
            
            confirmButton = new JButton("确认");
            cancelButton = new JButton("取消");
            
            confirmButton.addActionListener(e -> {
                if (validateInput()) {
                    saveUser();
                    confirmed = true;
                    dispose();
                }
            });
            
            cancelButton.addActionListener(e -> dispose());
        }
        
        private void setupLayout() {
            JPanel panel = new JPanel(new GridBagLayout());
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(5, 5, 5, 5);
            
            gbc.gridx = 0;
            gbc.gridy = 0;
            gbc.anchor = GridBagConstraints.EAST;
            panel.add(new JLabel("用户名:"), gbc);
            
            gbc.gridx = 1;
            gbc.fill = GridBagConstraints.HORIZONTAL;
            panel.add(usernameField, gbc);
            
            gbc.gridx = 0;
            gbc.gridy = 1;
            gbc.fill = GridBagConstraints.NONE;
            panel.add(new JLabel("密码:"), gbc);
            
            gbc.gridx = 1;
            gbc.fill = GridBagConstraints.HORIZONTAL;
            panel.add(passwordField, gbc);
            
            gbc.gridx = 0;
            gbc.gridy = 2;
            gbc.fill = GridBagConstraints.NONE;
            panel.add(new JLabel("姓名:"), gbc);
            
            gbc.gridx = 1;
            gbc.fill = GridBagConstraints.HORIZONTAL;
            panel.add(realNameField, gbc);
            
            gbc.gridx = 0;
            gbc.gridy = 3;
            gbc.fill = GridBagConstraints.NONE;
            panel.add(new JLabel("学号:"), gbc);
            
            gbc.gridx = 1;
            gbc.fill = GridBagConstraints.HORIZONTAL;
            panel.add(studentIdField, gbc);
            
            gbc.gridx = 0;
            gbc.gridy = 4;
            gbc.fill = GridBagConstraints.NONE;
            panel.add(new JLabel("院系:"), gbc);
            
            gbc.gridx = 1;
            gbc.fill = GridBagConstraints.HORIZONTAL;
            panel.add(departmentField, gbc);
            
            gbc.gridx = 0;
            gbc.gridy = 5;
            gbc.fill = GridBagConstraints.NONE;
            panel.add(new JLabel("角色:"), gbc);
            
            gbc.gridx = 1;
            gbc.fill = GridBagConstraints.HORIZONTAL;
            panel.add(roleComboBox, gbc);
            
            JPanel buttonPanel = new JPanel();
            buttonPanel.add(confirmButton);
            buttonPanel.add(cancelButton);
            
            setLayout(new BorderLayout());
            add(panel, BorderLayout.CENTER);
            add(buttonPanel, BorderLayout.SOUTH);
        }
        
        private void loadUserData() {
            usernameField.setText(user.getUsername());
            usernameField.setEnabled(false); // 不允许修改用户名
            passwordField.setText(user.getPassword());
            realNameField.setText(user.getRealName());
            studentIdField.setText(user.getStudentId());
            departmentField.setText(user.getDepartment());
            roleComboBox.setSelectedIndex(user.getRole());
        }
        
        private boolean validateInput() {
            if (usernameField.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "请输入用户名");
                return false;
            }
            
            if (passwordField.getPassword().length == 0) {
                JOptionPane.showMessageDialog(this, "请输入密码");
                return false;
            }
            
            if (realNameField.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "请输入姓名");
                return false;
            }
            
            if (studentIdField.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "请输入学号");
                return false;
            }
            
            if (departmentField.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "请输入院系");
                return false;
            }
            
            return true;
        }
        
        private void saveUser() {
            try (Connection conn = DBUtil.getConnection()) {
                if (user == null) {
                    // 添加新用户
                    String sql = """
                        INSERT INTO users (username, password, real_name, student_id, department, role)
                        VALUES (?, ?, ?, ?, ?, ?)
                    """;
                    
                    PreparedStatement pstmt = conn.prepareStatement(sql);
                    pstmt.setString(1, usernameField.getText().trim());
                    pstmt.setString(2, new String(passwordField.getPassword()));
                    pstmt.setString(3, realNameField.getText().trim());
                    pstmt.setString(4, studentIdField.getText().trim());
                    pstmt.setString(5, departmentField.getText().trim());
                    pstmt.setInt(6, roleComboBox.getSelectedIndex());
                    
                    int result = pstmt.executeUpdate();
                    if (result > 0) {
                        JOptionPane.showMessageDialog(this, "用户添加成功");
                    }
                } else {
                    // 更新现有用户
                    String sql = """
                        UPDATE users
                        SET password = ?, real_name = ?, student_id = ?, department = ?, role = ?
                        WHERE id = ?
                    """;
                    
                    PreparedStatement pstmt = conn.prepareStatement(sql);
                    pstmt.setString(1, new String(passwordField.getPassword()));
                    pstmt.setString(2, realNameField.getText().trim());
                    pstmt.setString(3, studentIdField.getText().trim());
                    pstmt.setString(4, departmentField.getText().trim());
                    pstmt.setInt(5, roleComboBox.getSelectedIndex());
                    pstmt.setInt(6, user.getId());
                    
                    int result = pstmt.executeUpdate();
                    if (result > 0) {
                        JOptionPane.showMessageDialog(this, "用户更新成功");
                    }
                }
            } catch (SQLException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "保存用户信息失败：" + e.getMessage());
            }
        }
        
        public boolean isConfirmed() {
            return confirmed;
        }
    }
} 