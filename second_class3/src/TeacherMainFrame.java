import javax.swing.*;
import java.awt.*;
import java.sql.*;
import javax.swing.table.DefaultTableModel;
import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

public class TeacherMainFrame extends JFrame {
    private String username;
    private JTable activityTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private JComboBox<String> statusFilter;
    
    public TeacherMainFrame(String username) {
        this.username = username;
        setTitle("教师主界面 - " + username);
        setSize(1000, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        // 创建主面板
        JPanel mainPanel = new JPanel(new BorderLayout());
        
        // 创建顶部面板
        JPanel topPanel = new JPanel(new BorderLayout());
        JLabel welcomeLabel = new JLabel("欢迎, " + username + "!");
        topPanel.add(welcomeLabel, BorderLayout.WEST);
        
        // 创建搜索面板
        JPanel searchPanel = new JPanel(new FlowLayout());
        searchField = new JTextField(20);
        statusFilter = new JComboBox<>(new String[]{"全部", "待审核", "已审核", "已拒绝"});
        JButton searchBtn = new JButton("搜索");
        
        searchPanel.add(new JLabel("活动搜索："));
        searchPanel.add(searchField);
        searchPanel.add(new JLabel("状态："));
        searchPanel.add(statusFilter);
        searchPanel.add(searchBtn);
        topPanel.add(searchPanel, BorderLayout.CENTER);
        
        // 创建功能按钮面板
        JPanel buttonPanel = new JPanel();
        String[] menuItems = {
            "活动管理",
            "学生组织管理",
            "成绩单管理",
            "学生信息管理",
            "学分审核",
            "权限管理",
            "数据统计"
        };
        
        for (String menuItem : menuItems) {
            JButton btn = new JButton(menuItem);
            buttonPanel.add(btn);
            if (menuItem.equals("活动管理")) {
                btn.addActionListener(e -> refreshActivityList());
            } else if (menuItem.equals("学生组织管理")) {
                btn.addActionListener(e -> showOrganizationManagement());
            } else if (menuItem.equals("成绩单管理")) {
                btn.addActionListener(e -> showTranscriptManagement());
            } else if (menuItem.equals("学生信息管理")) {
                btn.addActionListener(e -> showStudentManagement());
            } else if (menuItem.equals("学分审核")) {
                btn.addActionListener(e -> showCreditReview());
            } else if (menuItem.equals("权限管理")) {
                btn.addActionListener(e -> showPermissionManagement());
            } else if (menuItem.equals("数据统计")) {
                btn.addActionListener(e -> showDataStatistics());
            }
        }
        
        // 创建活动表格
        String[] columns = {"活动ID", "活动名称", "活动时间", "活动地点", "状态", "创建者", "创建时间", "操作"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 7; // 只允许编辑"操作"列
            }
        };
        activityTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(activityTable);
        
        // 添加表格点击事件
        activityTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int row = activityTable.rowAtPoint(evt.getPoint());
                int col = activityTable.columnAtPoint(evt.getPoint());
                if (col == 7) { // 点击"操作"列
                    int activityId = (int) activityTable.getValueAt(row, 0);
                    String status = (String) activityTable.getValueAt(row, 4);
                    showActivityApprovalDialog(activityId, status);
                } else if (col != 7) { // 点击其他列显示详情
                    int activityId = (int) activityTable.getValueAt(row, 0);
                    showActivityDetails(activityId);
                }
            }
        });
        
        // 添加按钮事件
        searchBtn.addActionListener(e -> searchActivities(
            searchField.getText().trim(), 
            (String) statusFilter.getSelectedItem()
        ));
        
        // 布局组件
        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(buttonPanel, BorderLayout.CENTER);
        mainPanel.add(scrollPane, BorderLayout.SOUTH);
        
        add(mainPanel);
        
        // 初始加载活动列表
        refreshActivityList();
    }
    
    private void refreshActivityList() {
        tableModel.setRowCount(0);
        try (Connection conn = DBUtil.getConnection()) {
            String sql = "SELECT a.*, u.user_type, " +
                        "(SELECT COUNT(*) FROM activity_registrations WHERE activity_id = a.id) as registered_count " +
                        "FROM activities a " +
                        "JOIN users u ON a.creator = u.username " +
                        "ORDER BY a.created_at DESC";
            
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            
            while (rs.next()) {
                Object[] row = {
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("time"),
                    rs.getString("location"),
                    rs.getString("status"),
                    rs.getString("creator"),
                    rs.getTimestamp("created_at"),
                    "待审核".equals(rs.getString("status")) ? "审核" : "查看"
                };
                tableModel.addRow(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载活动列表失败！");
        }
    }
    
    private void searchActivities(String keyword, String status) {
        tableModel.setRowCount(0);
        try (Connection conn = DBUtil.getConnection()) {
            StringBuilder sql = new StringBuilder(
                "SELECT a.*, u.user_type " +
                "FROM activities a " +
                "JOIN users u ON a.creator = u.username " +
                "WHERE 1=1 "
            );
            
            if (!keyword.isEmpty()) {
                sql.append("AND (a.name LIKE ? OR a.location LIKE ?) ");
            }
            
            if (!"全部".equals(status)) {
                sql.append("AND a.status = ? ");
            }
            
            sql.append("ORDER BY a.created_at DESC");
            
            PreparedStatement pstmt = conn.prepareStatement(sql.toString());
            int paramIndex = 1;
            
            if (!keyword.isEmpty()) {
                pstmt.setString(paramIndex++, "%" + keyword + "%");
                pstmt.setString(paramIndex++, "%" + keyword + "%");
            }
            
            if (!"全部".equals(status)) {
                pstmt.setString(paramIndex, status);
            }
            
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Object[] row = {
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("time"),
                    rs.getString("location"),
                    rs.getString("status"),
                    rs.getString("creator"),
                    rs.getTimestamp("created_at"),
                    "待审核".equals(rs.getString("status")) ? "审核" : "查看"
                };
                tableModel.addRow(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "搜索活动失败！");
        }
    }
    
    private void showActivityApprovalDialog(int activityId, String currentStatus) {
        if (!"待审核".equals(currentStatus)) {
            showActivityDetails(activityId);
            return;
        }
        
        JDialog dialog = new JDialog(this, "活动审核", true);
        dialog.setSize(400, 200);
        dialog.setLocationRelativeTo(this);
        
        JPanel panel = new JPanel(new GridLayout(3, 1, 5, 5));
        JLabel messageLabel = new JLabel("请选择审核结果：");
        JButton approveBtn = new JButton("通过");
        JButton rejectBtn = new JButton("拒绝");
        
        approveBtn.addActionListener(e -> {
            updateActivityStatus(activityId, "已审核");
            dialog.dispose();
            refreshActivityList();
        });
        
        rejectBtn.addActionListener(e -> {
            updateActivityStatus(activityId, "已拒绝");
            dialog.dispose();
            refreshActivityList();
        });
        
        panel.add(messageLabel);
        panel.add(approveBtn);
        panel.add(rejectBtn);
        
        dialog.add(panel);
        dialog.setVisible(true);
    }
    
    private void updateActivityStatus(int activityId, String status) {
        try (Connection conn = DBUtil.getConnection()) {
            String sql = "UPDATE activities SET status = ? WHERE id = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, status);
            pstmt.setInt(2, activityId);
            
            if (pstmt.executeUpdate() > 0) {
                JOptionPane.showMessageDialog(this, "活动状态更新成功！");
            } else {
                JOptionPane.showMessageDialog(this, "活动状态更新失败！");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "活动状态更新失败！");
        }
    }
    
    private void showActivityDetails(int activityId) {
        try (Connection conn = DBUtil.getConnection()) {
            String sql = "SELECT a.*, u.user_type, " +
                        "(SELECT COUNT(*) FROM activity_registrations WHERE activity_id = a.id) as registered_count " +
                        "FROM activities a " +
                        "JOIN users u ON a.creator = u.username " +
                        "WHERE a.id = ?";
            
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, activityId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                JDialog dialog = new JDialog(this, "活动详情", true);
                dialog.setSize(500, 400);
                dialog.setLocationRelativeTo(this);
                
                JPanel panel = new JPanel(new GridLayout(7, 2, 5, 5));
                panel.add(new JLabel("活动名称："));
                panel.add(new JLabel(rs.getString("name")));
                panel.add(new JLabel("活动时间："));
                panel.add(new JLabel(rs.getString("time")));
                panel.add(new JLabel("活动地点："));
                panel.add(new JLabel(rs.getString("location")));
                panel.add(new JLabel("创建者："));
                panel.add(new JLabel(rs.getString("creator")));
                panel.add(new JLabel("创建时间："));
                panel.add(new JLabel(rs.getTimestamp("created_at").toString()));
                panel.add(new JLabel("报名人数："));
                panel.add(new JLabel(String.valueOf(rs.getInt("registered_count"))));
                panel.add(new JLabel("状态："));
                panel.add(new JLabel(rs.getString("status")));
                
                // 添加报名学生列表
                if (rs.getInt("registered_count") > 0) {
                    String registrationsSql = "SELECT s.name, s.student_id, s.college, ar.status, ar.register_time " +
                                           "FROM activity_registrations ar " +
                                           "JOIN students s ON ar.student_username = s.username " +
                                           "WHERE ar.activity_id = ?";
                    PreparedStatement regPstmt = conn.prepareStatement(registrationsSql);
                    regPstmt.setInt(1, activityId);
                    ResultSet regRs = regPstmt.executeQuery();
                    
                    String[] columns = {"学号", "姓名", "学院", "状态", "报名时间"};
                    DefaultTableModel regModel = new DefaultTableModel(columns, 0);
                    JTable regTable = new JTable(regModel);
                    
                    while (regRs.next()) {
                        Object[] row = {
                            regRs.getString("student_id"),
                            regRs.getString("name"),
                            regRs.getString("college"),
                            regRs.getString("status"),
                            regRs.getTimestamp("register_time")
                        };
                        regModel.addRow(row);
                    }
                    
                    JScrollPane regScrollPane = new JScrollPane(regTable);
                    dialog.add(regScrollPane, BorderLayout.SOUTH);
                }
                
                dialog.add(panel, BorderLayout.CENTER);
                dialog.setVisible(true);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "获取活动详情失败！");
        }
    }

    // 添加学生组织管理相关方法
    private void showOrganizationManagement() {
        // 清空主面板
        getContentPane().removeAll();
        
        // 创建新的主面板
        JPanel mainPanel = new JPanel(new BorderLayout());
        
        // 创建顶部工具栏
        JPanel toolBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addOrgBtn = new JButton("添加组织");
        JButton backBtn = new JButton("返回");
        
        toolBar.add(backBtn);
        toolBar.add(addOrgBtn);
        
        // 创建搜索面板
        JPanel searchPanel = new JPanel(new FlowLayout());
        JTextField searchField = new JTextField(20);
        JButton searchBtn = new JButton("搜索");
        
        searchPanel.add(new JLabel("组织搜索："));
        searchPanel.add(searchField);
        searchPanel.add(searchBtn);
        toolBar.add(searchPanel);
        
        // 创建组织列表表格
        String[] columns = {"组织ID", "组织名称", "成立时间", "负责人", "成员数量", "操作"};
        DefaultTableModel orgModel = new DefaultTableModel(columns, 0);
        JTable orgTable = new JTable(orgModel);
        JScrollPane scrollPane = new JScrollPane(orgTable);
        
        // 添加按钮事件
        addOrgBtn.addActionListener(e -> showAddOrganizationDialog());
        backBtn.addActionListener(e -> {
            // 返回主界面
            refreshMainFrame();
        });
        searchBtn.addActionListener(e -> searchOrganizations(searchField.getText().trim()));
        
        // 添加表格点击事件
        orgTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int row = orgTable.rowAtPoint(evt.getPoint());
                int col = orgTable.columnAtPoint(evt.getPoint());
                if (col == 5) { // 点击"操作"列
                    int orgId = (int) orgTable.getValueAt(row, 0);
                    showOrganizationDetails(orgId);
                }
            }
        });
        
        mainPanel.add(toolBar, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        
        add(mainPanel);
        refreshOrganizationList(orgModel);
        revalidate();
        repaint();
    }
    
    private void showAddOrganizationDialog() {
        JDialog dialog = new JDialog(this, "添加学生组织", true);
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);
        
        JPanel panel = new JPanel(new GridLayout(5, 2, 5, 5));
        
        JTextField nameField = new JTextField();
        JTextField leaderField = new JTextField();
        JTextField establishTimeField = new JTextField(); // 改为空
        JTextArea descriptionArea = new JTextArea();
        
        panel.add(new JLabel("组织名称："));
        panel.add(nameField);
        panel.add(new JLabel("负责人："));
        panel.add(leaderField);
        panel.add(new JLabel("成立时间："));
        panel.add(establishTimeField);
        panel.add(new JLabel("组织描述："));
        panel.add(new JScrollPane(descriptionArea));
        
        JButton submitBtn = new JButton("提交");
        submitBtn.addActionListener(e -> {
            addOrganization(
                nameField.getText(),
                leaderField.getText(),
                establishTimeField.getText(),
                descriptionArea.getText()
            );
            dialog.dispose();
            showOrganizationManagement(); // 刷新组织列表
        });
        
        panel.add(submitBtn);
        dialog.add(panel);
        dialog.setVisible(true);
    }
    
    private void addOrganization(String name, String leader, String establishTime, String description) {
        try (Connection conn = DBUtil.getConnection()) {
            String sql = "INSERT INTO organizations (name, establish_time, leader, description) VALUES (?, ?, ?, ?)";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, name);
            pstmt.setString(2, establishTime);
            pstmt.setString(3, leader);
            pstmt.setString(4, description);
            
            if (pstmt.executeUpdate() > 0) {
                JOptionPane.showMessageDialog(this, "组织添加成功！");
            } else {
                JOptionPane.showMessageDialog(this, "组织添加失败！");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "组织添加失败！");
        }
    }
    
    private void showOrganizationDetails(int orgId) {
        JDialog dialog = new JDialog(this, "组织详情", true);
        dialog.setSize(800, 600);
        dialog.setLocationRelativeTo(this);
        
        JTabbedPane tabbedPane = new JTabbedPane();
        
        // 基本信息面板
        JPanel basicInfoPanel = createBasicInfoPanel(orgId);
        tabbedPane.addTab("基本信息", basicInfoPanel);
        
        // 成员管理面板
        JPanel memberPanel = createMemberManagementPanel(orgId);
        tabbedPane.addTab("成员管理", memberPanel);
        
        // 活动管理面板
        JPanel activityPanel = createActivityManagementPanel(orgId);
        tabbedPane.addTab("活动管理", activityPanel);
        
        dialog.add(tabbedPane);
        dialog.setVisible(true);
    }
    
    private JPanel createBasicInfoPanel(int orgId) {
        JPanel panel = new JPanel(new BorderLayout());
        
        try (Connection conn = DBUtil.getConnection()) {
            String sql = "SELECT * FROM organizations WHERE id = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, orgId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                JPanel infoPanel = new JPanel(new GridLayout(5, 2, 5, 5));
                
                // 创建可编辑的字段
                JTextField nameField = new JTextField(rs.getString("name"));
                JTextField leaderField = new JTextField(rs.getString("leader"));
                JTextField establishTimeField = new JTextField(rs.getString("establish_time"));
                JTextArea descriptionArea = new JTextArea(rs.getString("description"));
                
                infoPanel.add(new JLabel("组织名称："));
                infoPanel.add(nameField);
                infoPanel.add(new JLabel("负责人："));
                infoPanel.add(leaderField);
                infoPanel.add(new JLabel("成立时间："));
                infoPanel.add(establishTimeField);
                infoPanel.add(new JLabel("组织描述："));
                infoPanel.add(new JScrollPane(descriptionArea));
                
                // 添加编辑和删除按钮
                JPanel buttonPanel = new JPanel();
                JButton editBtn = new JButton("保存修改");
                JButton deleteBtn = new JButton("删除组织");
                
                editBtn.addActionListener(e -> updateOrganization(
                    orgId, nameField.getText(), leaderField.getText(),
                    establishTimeField.getText(), descriptionArea.getText()
                ));
                
                deleteBtn.addActionListener(e -> {
                    if (deleteOrganization(orgId)) {
                        ((JDialog) panel.getTopLevelAncestor()).dispose();
                        showOrganizationManagement();
                    }
                });
                
                buttonPanel.add(editBtn);
                buttonPanel.add(deleteBtn);
                
                panel.add(infoPanel, BorderLayout.CENTER);
                panel.add(buttonPanel, BorderLayout.SOUTH);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return panel;
    }
    
    private JPanel createMemberManagementPanel(int orgId) {
        JPanel panel = new JPanel(new BorderLayout());
        
        // 创建搜索面板
        JPanel searchPanel = new JPanel(new FlowLayout());
        JTextField searchField = new JTextField(20);
        JButton searchBtn = new JButton("搜索成员");
        
        searchPanel.add(new JLabel("成员搜索："));
        searchPanel.add(searchField);
        searchPanel.add(searchBtn);
        
        // 创建成员列表
        String[] columns = {"学号", "姓名", "学院", "角色", "加入时间", "操作"};
        DefaultTableModel memberModel = new DefaultTableModel(columns, 0);
        JTable memberTable = new JTable(memberModel);
        JScrollPane scrollPane = new JScrollPane(memberTable);
        
        // 添加搜索事件
        searchBtn.addActionListener(e -> searchMembers(orgId, searchField.getText().trim(), memberModel));
        
        // 添加表格点击事件
        memberTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int row = memberTable.rowAtPoint(evt.getPoint());
                int col = memberTable.columnAtPoint(evt.getPoint());
                if (col == 5) { // 点击"操作"列
                    String studentId = (String) memberTable.getValueAt(row, 0);
                    removeMember(orgId, studentId);
                    refreshMemberList(orgId, memberModel);
                }
            }
        });
        
        panel.add(searchPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        // 初始加载成员列表
        refreshMemberList(orgId, memberModel);
        
        return panel;
    }
    
    private JPanel createActivityManagementPanel(int orgId) {
        JPanel panel = new JPanel(new BorderLayout());
        
        // 创建工具栏
        JPanel toolBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addActivityBtn = new JButton("添加活动");
        toolBar.add(addActivityBtn);
        
        // 创建活动列表
        String[] columns = {"活动ID", "活动名称", "时间", "地点", "状态", "操作"};
        DefaultTableModel activityModel = new DefaultTableModel(columns, 0);
        JTable activityTable = new JTable(activityModel);
        JScrollPane scrollPane = new JScrollPane(activityTable);
        
        // 添加活动按钮事件
        addActivityBtn.addActionListener(e -> showAddActivityDialog(orgId));
        
        // 添加表格点击事件
        activityTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int row = activityTable.rowAtPoint(evt.getPoint());
                int col = activityTable.columnAtPoint(evt.getPoint());
                if (col == 5) { // 点击"操作"列
                    int activityId = (int) activityTable.getValueAt(row, 0);
                    showActivityDetails(activityId);
                }
            }
        });
        
        panel.add(toolBar, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        // 初始加载活动列表
        refreshOrganizationActivityList(orgId, activityModel);
        
        return panel;
    }
    
    private void refreshOrganizationList(DefaultTableModel model) {
        model.setRowCount(0);
        try (Connection conn = DBUtil.getConnection()) {
            String sql = "SELECT o.*, " +
                        "(SELECT COUNT(*) FROM organization_members WHERE org_id = o.id) as member_count " +
                        "FROM organizations o " +
                        "ORDER BY o.created_at DESC";
            
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            
            while (rs.next()) {
                Object[] row = {
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("establish_time"),
                    rs.getString("leader"),
                    rs.getInt("member_count"),
                    "查看详情"
                };
                model.addRow(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void searchOrganizations(String keyword) {
        try (Connection conn = DBUtil.getConnection()) {
            String sql = "SELECT o.*, " +
                        "(SELECT COUNT(*) FROM organization_members WHERE org_id = o.id) as member_count " +
                        "FROM organizations o " +
                        "WHERE o.name LIKE ? OR o.leader LIKE ? " +
                        "ORDER BY o.created_at DESC";
            
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, "%" + keyword + "%");
            pstmt.setString(2, "%" + keyword + "%");
            
            ResultSet rs = pstmt.executeQuery();
            DefaultTableModel model = (DefaultTableModel) ((JTable) ((JScrollPane) 
                ((JPanel) getContentPane().getComponent(0)).getComponent(1)).getViewport().getView()).getModel();
            model.setRowCount(0);
            
            while (rs.next()) {
                Object[] row = {
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("establish_time"),
                    rs.getString("leader"),
                    rs.getInt("member_count"),
                    "查看详情"
                };
                model.addRow(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void updateOrganization(int orgId, String name, String leader, String establishTime, String description) {
        try (Connection conn = DBUtil.getConnection()) {
            String sql = "UPDATE organizations SET name = ?, leader = ?, establish_time = ?, description = ? WHERE id = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, name);
            pstmt.setString(2, leader);
            pstmt.setString(3, establishTime);
            pstmt.setString(4, description);
            pstmt.setInt(5, orgId);
            
            if (pstmt.executeUpdate() > 0) {
                JOptionPane.showMessageDialog(this, "组织信息更新成功！");
            } else {
                JOptionPane.showMessageDialog(this, "组织信息更新失败！");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "组织信息更新失败！");
        }
    }
    
    private boolean deleteOrganization(int orgId) {
        int confirm = JOptionPane.showConfirmDialog(this,
            "确定要删除该组织吗？这将同时删除所有相关的成员和活动信息。",
            "确认删除",
            JOptionPane.YES_NO_OPTION
        );
        
        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = DBUtil.getConnection()) {
                // 开始事务
                conn.setAutoCommit(false);
                
                try {
                    // 删除成员关系
                    String deleteMembersSql = "DELETE FROM organization_members WHERE org_id = ?";
                    PreparedStatement membersPstmt = conn.prepareStatement(deleteMembersSql);
                    membersPstmt.setInt(1, orgId);
                    membersPstmt.executeUpdate();
                    
                    // 删除组织
                    String deleteOrgSql = "DELETE FROM organizations WHERE id = ?";
                    PreparedStatement orgPstmt = conn.prepareStatement(deleteOrgSql);
                    orgPstmt.setInt(1, orgId);
                    
                    if (orgPstmt.executeUpdate() > 0) {
                        conn.commit();
                        JOptionPane.showMessageDialog(this, "组织删除成功！");
                        return true;
                    } else {
                        conn.rollback();
                        JOptionPane.showMessageDialog(this, "组织删除失败！");
                    }
                } catch (SQLException e) {
                    conn.rollback();
                    throw e;
                } finally {
                    conn.setAutoCommit(true);
                }
            } catch (SQLException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "组织删除失败！");
            }
        }
        return false;
    }
    
    private void refreshMemberList(int orgId, DefaultTableModel model) {
        model.setRowCount(0);
        try (Connection conn = DBUtil.getConnection()) {
            String sql = "SELECT s.*, om.role, om.join_time " +
                        "FROM organization_members om " +
                        "JOIN students s ON om.username = s.username " +
                        "WHERE om.org_id = ? " +
                        "ORDER BY om.join_time DESC";
            
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, orgId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Object[] row = {
                    rs.getString("student_id"),
                    rs.getString("name"),
                    rs.getString("college"),
                    rs.getString("role"),
                    rs.getTimestamp("join_time"),
                    "删除"
                };
                model.addRow(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void searchMembers(int orgId, String keyword, DefaultTableModel model) {
        model.setRowCount(0);
        try (Connection conn = DBUtil.getConnection()) {
            String sql = "SELECT s.*, om.role, om.join_time " +
                        "FROM organization_members om " +
                        "JOIN students s ON om.username = s.username " +
                        "WHERE om.org_id = ? AND " +
                        "(s.name LIKE ? OR s.student_id LIKE ? OR s.college LIKE ?) " +
                        "ORDER BY om.join_time DESC";
            
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, orgId);
            pstmt.setString(2, "%" + keyword + "%");
            pstmt.setString(3, "%" + keyword + "%");
            pstmt.setString(4, "%" + keyword + "%");
            
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Object[] row = {
                    rs.getString("student_id"),
                    rs.getString("name"),
                    rs.getString("college"),
                    rs.getString("role"),
                    rs.getTimestamp("join_time"),
                    "删除"
                };
                model.addRow(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void removeMember(int orgId, String studentId) {
        try (Connection conn = DBUtil.getConnection()) {
            String sql = "DELETE FROM organization_members " +
                        "WHERE org_id = ? AND username = " +
                        "(SELECT username FROM students WHERE student_id = ?)";
            
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, orgId);
            pstmt.setString(2, studentId);
            
            if (pstmt.executeUpdate() > 0) {
                JOptionPane.showMessageDialog(this, "成员删除成功！");
            } else {
                JOptionPane.showMessageDialog(this, "成员删除失败！");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "成员删除失败！");
        }
    }
    
    private void refreshOrganizationActivityList(int orgId, DefaultTableModel model) {
        model.setRowCount(0);
        try (Connection conn = DBUtil.getConnection()) {
            String sql = "SELECT a.* FROM activities a " +
                        "WHERE a.creator IN " +
                        "(SELECT username FROM organization_members WHERE org_id = ?) " +
                        "ORDER BY a.created_at DESC";
            
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, orgId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Object[] row = {
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("time"),
                    rs.getString("location"),
                    rs.getString("status"),
                    "查看"
                };
                model.addRow(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void showAddActivityDialog(int orgId) {
        JDialog dialog = new JDialog(this, "添加活动", true);
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);
        
        JPanel panel = new JPanel(new GridLayout(5, 2, 5, 5));
        
        JTextField nameField = new JTextField();
        JTextField timeField = new JTextField(); // 改为空
        JTextField locationField = new JTextField();
        JTextArea descriptionArea = new JTextArea();
        
        panel.add(new JLabel("活动名称："));
        panel.add(nameField);
        panel.add(new JLabel("活动时间："));
        panel.add(timeField);
        panel.add(new JLabel("活动地点："));
        panel.add(locationField);
        panel.add(new JLabel("活动描述："));
        panel.add(new JScrollPane(descriptionArea));
        
        JButton submitBtn = new JButton("提交");
        submitBtn.addActionListener(e -> {
            try (Connection conn = DBUtil.getConnection()) {
                // 获取组织管理员的username
                String sql = "SELECT username FROM organization_members " +
                           "WHERE org_id = ? AND role = '管理员' LIMIT 1";
                PreparedStatement pstmt = conn.prepareStatement(sql);
                pstmt.setInt(1, orgId);
                ResultSet rs = pstmt.executeQuery();
                
                if (rs.next()) {
                    String creatorUsername = rs.getString("username");
                    // 创建活动
                    String insertSql = "INSERT INTO activities (name, time, location, status, creator) " +
                                     "VALUES (?, ?, ?, '待审核', ?)";
                    PreparedStatement insertPstmt = conn.prepareStatement(insertSql);
                    insertPstmt.setString(1, nameField.getText());
                    insertPstmt.setString(2, timeField.getText());
                    insertPstmt.setString(3, locationField.getText());
                    insertPstmt.setString(4, creatorUsername);
                    
                    if (insertPstmt.executeUpdate() > 0) {
                        JOptionPane.showMessageDialog(dialog, "活动创建成功！");
                        dialog.dispose();
                        refreshOrganizationActivityList(orgId, 
                            (DefaultTableModel) ((JTable) ((JScrollPane) 
                            ((JPanel) dialog.getParent()).getComponent(1))
                            .getViewport().getView()).getModel());
                    } else {
                        JOptionPane.showMessageDialog(dialog, "活动创建失败！");
                    }
                } else {
                    JOptionPane.showMessageDialog(dialog, "未找到组织管理员！");
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(dialog, "活动创建失败！");
            }
        });
        
        panel.add(submitBtn);
        dialog.add(panel);
        dialog.setVisible(true);
    }
    
    private void refreshMainFrame() {
        // 只清空并重建主面板内容
        getContentPane().removeAll();
        JPanel mainPanel = new JPanel(new BorderLayout());


        JPanel topPanel = new JPanel(new BorderLayout());
        JLabel welcomeLabel = new JLabel("欢迎, " + username + "!");
        topPanel.add(welcomeLabel, BorderLayout.WEST);
        JPanel searchPanel = new JPanel(new FlowLayout());
        searchField = new JTextField(20);
        statusFilter = new JComboBox<>(new String[]{"全部", "待审核", "已审核", "已拒绝"});
        JButton searchBtn = new JButton("搜索");
        searchPanel.add(new JLabel("活动搜索："));
        searchPanel.add(searchField);
        searchPanel.add(new JLabel("状态："));
        searchPanel.add(statusFilter);
        searchPanel.add(searchBtn);
        topPanel.add(searchPanel, BorderLayout.CENTER);
        JPanel buttonPanel = new JPanel();
        String[] menuItems = {
            "活动管理",
            "学生组织管理",
            "成绩单管理",
            "学生信息管理",
            "学分审核",
            "权限管理",
            "数据统计"
        };
        for (String menuItem : menuItems) {
            JButton btn = new JButton(menuItem);
            buttonPanel.add(btn);
            if (menuItem.equals("活动管理")) {
                btn.addActionListener(e -> refreshActivityList());
            } else if (menuItem.equals("学生组织管理")) {
                btn.addActionListener(e -> showOrganizationManagement());
            } else if (menuItem.equals("成绩单管理")) {
                btn.addActionListener(e -> showTranscriptManagement());
            } else if (menuItem.equals("学生信息管理")) {
                btn.addActionListener(e -> showStudentManagement());
            } else if (menuItem.equals("学分审核")) {
                btn.addActionListener(e -> showCreditReview());
            } else if (menuItem.equals("权限管理")) {
                btn.addActionListener(e -> showPermissionManagement());
            } else if (menuItem.equals("数据统计")) {
                btn.addActionListener(e -> showDataStatistics());
            }
        }
        String[] columns = {"活动ID", "活动名称", "活动时间", "活动地点", "状态", "创建者", "创建时间", "操作"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 7;
            }
        };
        activityTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(activityTable);
        activityTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int row = activityTable.rowAtPoint(evt.getPoint());
                int col = activityTable.columnAtPoint(evt.getPoint());
                if (col == 7) {
                    int activityId = (int) activityTable.getValueAt(row, 0);
                    String status = (String) activityTable.getValueAt(row, 4);
                    showActivityApprovalDialog(activityId, status);
                } else if (col != 7) {
                    int activityId = (int) activityTable.getValueAt(row, 0);
                    showActivityDetails(activityId);
                }
            }
        });
        searchBtn.addActionListener(e -> searchActivities(
            searchField.getText().trim(),
            (String) statusFilter.getSelectedItem()
        ));
        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(buttonPanel, BorderLayout.CENTER);
        mainPanel.add(scrollPane, BorderLayout.SOUTH);
        setContentPane(mainPanel);
        refreshActivityList();
        revalidate();
        repaint();
    }

    // 添加成绩单管理相关方法
    private void showTranscriptManagement() {
        // 清空主面板
        getContentPane().removeAll();
        
        // 创建新的主面板
        JPanel mainPanel = new JPanel(new BorderLayout());
        
        // 创建顶部工具栏
        JPanel toolBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton backBtn = new JButton("返回");
        toolBar.add(backBtn);
        
        // 创建筛选面板
        JPanel filterPanel = new JPanel(new FlowLayout());
        
        // 学院选择
        JComboBox<String> collegeCombo = new JComboBox<>();
        collegeCombo.addItem("全部学院");
        // 加载学院列表
        loadColleges(collegeCombo);
        
        // 专业选择
        JComboBox<String> majorCombo = new JComboBox<>();
        majorCombo.addItem("全部专业");
        
        // 添加学院选择事件监听
        collegeCombo.addActionListener(e -> {
            String selectedCollege = (String) collegeCombo.getSelectedItem();
            loadMajors(majorCombo, selectedCollege);
        });
        
        filterPanel.add(new JLabel("学院："));
        filterPanel.add(collegeCombo);
        filterPanel.add(new JLabel("专业："));
        filterPanel.add(majorCombo);
        
        // 添加导出按钮
        JButton exportBtn = new JButton("导出成绩单");
        filterPanel.add(exportBtn);
        
        toolBar.add(filterPanel);
        
        // 创建成绩表格
        String[] columns = {"学号", "姓名", "学院", "专业", "班级", "总学时", "已修活动数"};
        DefaultTableModel transcriptModel = new DefaultTableModel(columns, 0);
        JTable transcriptTable = new JTable(transcriptModel);
        JScrollPane scrollPane = new JScrollPane(transcriptTable);
        
        // 添加按钮事件
        backBtn.addActionListener(e -> refreshMainFrame());
        
        exportBtn.addActionListener(e -> {
            String college = (String) collegeCombo.getSelectedItem();
            String major = (String) majorCombo.getSelectedItem();
            exportTranscript(college, major);
        });
        
        // 添加筛选事件
        collegeCombo.addActionListener(e -> {
            String college = (String) collegeCombo.getSelectedItem();
            String major = (String) majorCombo.getSelectedItem();
            refreshTranscriptList(transcriptModel, college, major);
        });
        
        majorCombo.addActionListener(e -> {
            String college = (String) collegeCombo.getSelectedItem();
            String major = (String) majorCombo.getSelectedItem();
            refreshTranscriptList(transcriptModel, college, major);
        });
        
        mainPanel.add(toolBar, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        
        add(mainPanel);
        
        // 初始加载成绩单列表
        refreshTranscriptList(transcriptModel, "全部学院", "全部专业");
        
        revalidate();
        repaint();
    }
    
    private void loadColleges(JComboBox<String> collegeCombo) {
        try (Connection conn = DBUtil.getConnection()) {
            String sql = "SELECT DISTINCT college FROM students ORDER BY college";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            
            while (rs.next()) {
                collegeCombo.addItem(rs.getString("college"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void loadMajors(JComboBox<String> majorCombo, String college) {
        majorCombo.removeAllItems();
        if (college == null || college.isEmpty() || "全部学院".equals(college)) {
            return;
        }
        try (Connection conn = DBUtil.getConnection()) {
            String sql = "SELECT DISTINCT major FROM students WHERE college = ? ORDER BY major";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, college);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                majorCombo.addItem(rs.getString("major"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void refreshTranscriptList(DefaultTableModel model, String college, String major) {
        model.setRowCount(0);
        new javax.swing.SwingWorker<Void, Object[]>() {
            @Override
            protected Void doInBackground() throws Exception {
                try (Connection conn = DBUtil.getConnection()) {
                    StringBuilder sql = new StringBuilder(
                        "SELECT s.*, " +
                        "(SELECT COUNT(DISTINCT ac.activity_id) FROM activity_credits ac WHERE ac.username = s.username) as activity_count, " +
                        "(SELECT COALESCE(SUM(ac.credit_hours), 0) FROM activity_credits ac WHERE ac.username = s.username) as total_hours " +
                        "FROM students s WHERE 1=1 "
                    );
                    java.util.List<String> params = new java.util.ArrayList<>();
                    if (!"全部学院".equals(college)) {
                        sql.append("AND s.college = ? ");
                        params.add(college);
                    }
                    if (!"全部专业".equals(major)) {
                        sql.append("AND s.major = ? ");
                        params.add(major);
                    }
                    sql.append("ORDER BY s.college, s.major, s.class_name, s.student_id");
                    PreparedStatement pstmt = conn.prepareStatement(sql.toString());
                    for (int i = 0; i < params.size(); i++) {
                        pstmt.setString(i + 1, params.get(i));
                    }
                    ResultSet rs = pstmt.executeQuery();
                    while (rs.next()) {
                        Object[] row = {
                            rs.getString("student_id"),
                            rs.getString("name"),
                            rs.getString("college"),
                            rs.getString("major"),
                            rs.getString("class_name"),
                            rs.getDouble("total_hours"),
                            rs.getInt("activity_count")
                        };
                        publish(row);
                    }
                } catch (SQLException e) {
                    e.printStackTrace();
                    javax.swing.SwingUtilities.invokeLater(() ->
                        JOptionPane.showMessageDialog(TeacherMainFrame.this, "加载成绩单失败！")
                    );
                }
                return null;
            }
            @Override
            protected void process(java.util.List<Object[]> chunks) {
                for (Object[] row : chunks) {
                    model.addRow(row);
                }
            }
        }.execute();
    }
    
    private void exportTranscript(String college, String major) {
        try {
            // 创建文件选择器
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("选择保存位置");
            fileChooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
            fileChooser.setSelectedFile(new File("成绩单.csv"));
            
            if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                File file = fileChooser.getSelectedFile();
                
                try (Connection conn = DBUtil.getConnection();
                     FileWriter fw = new FileWriter(file);
                     BufferedWriter bw = new BufferedWriter(fw)) {
                    
                    // 写入表头
                    bw.write("学号,姓名,学院,专业,班级,总学时,活动详情\n");
                    
                    // 构建SQL查询
                    StringBuilder sql = new StringBuilder(
                        "SELECT s.*, " +
                        "(SELECT COALESCE(SUM(ac.credit_hours), 0) FROM activity_credits ac WHERE ac.username = s.username) as total_hours " +
                        "FROM students s WHERE 1=1 "
                    );
                    
                    List<String> params = new ArrayList<>();
                    
                    if (!"全部学院".equals(college)) {
                        sql.append("AND s.college = ? ");
                        params.add(college);
                    }
                    
                    if (!"全部专业".equals(major)) {
                        sql.append("AND s.major = ? ");
                        params.add(major);
                    }
                    
                    sql.append("ORDER BY s.college, s.major, s.class_name, s.student_id");
                    
                    PreparedStatement pstmt = conn.prepareStatement(sql.toString());
                    for (int i = 0; i < params.size(); i++) {
                        pstmt.setString(i + 1, params.get(i));
                    }
                    
                    ResultSet rs = pstmt.executeQuery();
                    while (rs.next()) {
                        String username = rs.getString("username");
                        
                        // 获取学生参与的活动详情
                        String activitySql = 
                            "SELECT a.name, a.time, ac.credit_hours " +
                            "FROM activity_credits ac " +
                            "JOIN activities a ON ac.activity_id = a.id " +
                            "WHERE ac.username = ?";
                        PreparedStatement activityPstmt = conn.prepareStatement(activitySql);
                        activityPstmt.setString(1, username);
                        ResultSet activityRs = activityPstmt.executeQuery();
                        
                        StringBuilder activities = new StringBuilder();
                        while (activityRs.next()) {
                            if (activities.length() > 0) {
                                activities.append(";");
                            }
                            activities.append(activityRs.getString("name"))
                                     .append("(")
                                     .append(activityRs.getDouble("credit_hours"))
                                     .append("学时)");
                        }
                        
                        // 写入学生信息和活动详情
                        bw.write(String.format("%s,%s,%s,%s,%s,%.1f,\"%s\"\n",
                            rs.getString("student_id"),
                            rs.getString("name"),
                            rs.getString("college"),
                            rs.getString("major"),
                            rs.getString("class_name"),
                            rs.getDouble("total_hours"),
                            activities.toString()
                        ));
                    }
                }
                
                JOptionPane.showMessageDialog(this, "成绩单导出成功！");
            }
        } catch (IOException | SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "成绩单导出失败！");
        }
    }

    // 添加学生信息管理相关方法
    private void showStudentManagement() {
        // 清空主面板
        getContentPane().removeAll();
        
        // 创建新的主面板
        JPanel mainPanel = new JPanel(new BorderLayout());
        
        // 创建顶部工具栏
        JPanel toolBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton backBtn = new JButton("返回");
        JButton addStudentBtn = new JButton("添加学生");
        JButton importBtn = new JButton("批量导入");
        
        toolBar.add(backBtn);
        toolBar.add(addStudentBtn);
        toolBar.add(importBtn);
        
        // 创建搜索面板
        JPanel searchPanel = new JPanel(new FlowLayout());
        JTextField searchField = new JTextField(20);
        String[] searchTypes = {"学号", "姓名", "学院", "专业", "班级"};
        String[] dbFields = {"student_id", "name", "college", "major", "class_name"};
        JComboBox<String> searchTypeCombo = new JComboBox<>(searchTypes);
        JButton searchBtn = new JButton("搜索");
        
        searchPanel.add(new JLabel("搜索类型："));
        searchPanel.add(searchTypeCombo);
        searchPanel.add(new JLabel("搜索内容："));
        searchPanel.add(searchField);
        searchPanel.add(searchBtn);
        
        toolBar.add(searchPanel);
        
        // 创建学生信息表格
        String[] columns = {"学号", "用户名", "姓名", "学院", "专业", "班级", "操作"};
        DefaultTableModel studentModel = new DefaultTableModel(columns, 0);
        JTable studentTable = new JTable(studentModel);
        JScrollPane scrollPane = new JScrollPane(studentTable);
        
        // 添加按钮事件
        backBtn.addActionListener(e -> refreshMainFrame());
        addStudentBtn.addActionListener(e -> showAddStudentDialog());
        importBtn.addActionListener(e -> showStudentImportDialog());
        
        // 添加搜索事件
        searchBtn.addActionListener(e -> {
            int idx = searchTypeCombo.getSelectedIndex();
            String searchFieldName = dbFields[idx];
            String keyword = searchField.getText().trim();
            searchStudents(studentModel, searchFieldName, keyword);
        });
        
        // 添加表格点击事件
        studentTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int row = studentTable.rowAtPoint(evt.getPoint());
                int col = studentTable.columnAtPoint(evt.getPoint());
                if (col == 6) { // 点击"操作"列
                    String studentId = (String) studentTable.getValueAt(row, 0);
                    showEditStudentDialog(studentId);
                }
            }
        });
        
        mainPanel.add(toolBar, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        
        add(mainPanel);
        
        // 初始加载学生列表
        refreshStudentList(studentModel);
        
        revalidate();
        repaint();
    }
    
    private void showAddStudentDialog() {
        JDialog dialog = new JDialog(this, "添加学生", true);
        dialog.setSize(400, 400);
        dialog.setLocationRelativeTo(this);
        
        JPanel panel = new JPanel(new GridLayout(8, 2, 5, 5));
        
        JTextField studentIdField = new JTextField();
        JTextField usernameField = new JTextField();
        JTextField nameField = new JTextField();
        JTextField passwordField = new JTextField();
        JComboBox<String> collegeCombo = new JComboBox<>();
        JComboBox<String> majorCombo = new JComboBox<>();
        JTextField classField = new JTextField();
        
        // 加载学院列表
        loadColleges(collegeCombo);
        // 自动加载第一个学院的专业
        if (collegeCombo.getItemCount() > 0) {
            String selectedCollege = (String) collegeCombo.getItemAt(0);
            loadMajors(majorCombo, selectedCollege);
        }
        // 添加学院选择事件监听
        collegeCombo.addActionListener(e -> {
            String selectedCollege = (String) collegeCombo.getSelectedItem();
            loadMajors(majorCombo, selectedCollege);
        });
        
        panel.add(new JLabel("学号："));
        panel.add(studentIdField);
        panel.add(new JLabel("用户名："));
        panel.add(usernameField);
        panel.add(new JLabel("姓名："));
        panel.add(nameField);
        panel.add(new JLabel("密码："));
        panel.add(passwordField);
        panel.add(new JLabel("学院："));
        panel.add(collegeCombo);
        panel.add(new JLabel("专业："));
        panel.add(majorCombo);
        panel.add(new JLabel("班级："));
        panel.add(classField);
        
        JButton submitBtn = new JButton("提交");
        submitBtn.addActionListener(e -> {
            if (addStudent(
                studentIdField.getText(),
                usernameField.getText(),
                nameField.getText(),
                passwordField.getText(),
                (String) collegeCombo.getSelectedItem(),
                (String) majorCombo.getSelectedItem(),
                classField.getText()
            )) {
                dialog.dispose();
                showStudentManagement(); // 刷新学生列表
            }
        });
        
        panel.add(submitBtn);
        dialog.add(panel);
        dialog.setVisible(true);
    }
    
    private boolean addStudent(String studentId, String username, String name, 
                             String password, String college, String major, String className) {
        try (Connection conn = DBUtil.getConnection()) {
            conn.setAutoCommit(false);
            try {
                // 添加用户账号
                String userSql = "INSERT INTO users (username, password, user_type) VALUES (?, ?, '学生')";
                PreparedStatement userPstmt = conn.prepareStatement(userSql);
                userPstmt.setString(1, username);
                userPstmt.setString(2, password);
                userPstmt.executeUpdate();
                
                // 添加学生信息
                String studentSql = "INSERT INTO students (student_id, username, name, college, major, class_name) " +
                                  "VALUES (?, ?, ?, ?, ?, ?)";
                PreparedStatement studentPstmt = conn.prepareStatement(studentSql);
                studentPstmt.setString(1, studentId);
                studentPstmt.setString(2, username);
                studentPstmt.setString(3, name);
                studentPstmt.setString(4, college);
                studentPstmt.setString(5, major);
                studentPstmt.setString(6, className);
                studentPstmt.executeUpdate();
                
                conn.commit();
                JOptionPane.showMessageDialog(this, "学生添加成功！");
                return true;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "学生添加失败！");
            return false;
        }
    }
    
    private void showEditStudentDialog(String studentId) {
        try (Connection conn = DBUtil.getConnection()) {
            String sql = "SELECT s.*, u.password FROM students s " +
                        "JOIN users u ON s.username = u.username " +
                        "WHERE s.student_id = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, studentId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                JDialog dialog = new JDialog(this, "编辑学生信息", true);
                dialog.setSize(400, 400);
                dialog.setLocationRelativeTo(this);
                
                JPanel panel = new JPanel(new GridLayout(8, 2, 5, 5));
                
                JTextField studentIdField = new JTextField(rs.getString("student_id"));
                JTextField usernameField = new JTextField(rs.getString("username"));
                JTextField nameField = new JTextField(rs.getString("name"));
                JTextField passwordField = new JTextField(rs.getString("password"));
                JComboBox<String> collegeCombo = new JComboBox<>();
                JComboBox<String> majorCombo = new JComboBox<>();
                JTextField classField = new JTextField(rs.getString("class_name"));
                
                // 加载学院和专业
                loadColleges(collegeCombo);
                collegeCombo.setSelectedItem(rs.getString("college"));
                loadMajors(majorCombo, rs.getString("college"));
                majorCombo.setSelectedItem(rs.getString("major"));
                
                // 添加学院选择事件监听
                collegeCombo.addActionListener(e -> {
                    String selectedCollege = (String) collegeCombo.getSelectedItem();
                    loadMajors(majorCombo, selectedCollege);
                });
                
                panel.add(new JLabel("学号："));
                panel.add(studentIdField);
                panel.add(new JLabel("用户名："));
                panel.add(usernameField);
                panel.add(new JLabel("姓名："));
                panel.add(nameField);
                panel.add(new JLabel("密码："));
                panel.add(passwordField);
                panel.add(new JLabel("学院："));
                panel.add(collegeCombo);
                panel.add(new JLabel("专业："));
                panel.add(majorCombo);
                panel.add(new JLabel("班级："));
                panel.add(classField);
                
                JButton submitBtn = new JButton("保存");
                JButton deleteBtn = new JButton("删除");
                JPanel buttonPanel = new JPanel();
                buttonPanel.add(submitBtn);
                buttonPanel.add(deleteBtn);
                
                submitBtn.addActionListener(e -> {
                    try {
                        if (updateStudent(
                            rs.getString("student_id"),
                            studentIdField.getText(),
                            usernameField.getText(),
                            nameField.getText(),
                            passwordField.getText(),
                            (String) collegeCombo.getSelectedItem(),
                            (String) majorCombo.getSelectedItem(),
                            classField.getText()
                        )) {
                            dialog.dispose();
                            showStudentManagement();
                        }
                    } catch (SQLException ex) {
                        ex.printStackTrace();
                        JOptionPane.showMessageDialog(dialog, "获取学生ID失败！");
                    }
                });
                
                deleteBtn.addActionListener(e -> {
                    if (deleteStudent(studentId)) {
                        dialog.dispose();
                        showStudentManagement(); // 刷新学生列表
                    }
                });
                
                panel.add(buttonPanel);
                dialog.add(panel);
                dialog.setVisible(true);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "获取学生信息失败！");
        }
    }
    
    private boolean updateStudent(String oldStudentId, String newStudentId, String username, 
                                String name, String password, String college, String major, String className) {
        try (Connection conn = DBUtil.getConnection()) {
            conn.setAutoCommit(false);
            try {
                // 更新用户密码
                String userSql = "UPDATE users SET password = ? WHERE username = ?";
                PreparedStatement userPstmt = conn.prepareStatement(userSql);
                userPstmt.setString(1, password);
                userPstmt.setString(2, username);
                userPstmt.executeUpdate();
                
                // 更新学生信息
                String studentSql = "UPDATE students SET student_id = ?, name = ?, " +
                                  "college = ?, major = ?, class_name = ? " +
                                  "WHERE student_id = ?";
                PreparedStatement studentPstmt = conn.prepareStatement(studentSql);
                studentPstmt.setString(1, newStudentId);
                studentPstmt.setString(2, name);
                studentPstmt.setString(3, college);
                studentPstmt.setString(4, major);
                studentPstmt.setString(5, className);
                studentPstmt.setString(6, oldStudentId);
                studentPstmt.executeUpdate();
                
                conn.commit();
                JOptionPane.showMessageDialog(this, "学生信息更新成功！");
                return true;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "学生信息更新失败！");
            return false;
        }
    }
    
    private boolean deleteStudent(String studentId) {
        int confirm = JOptionPane.showConfirmDialog(this,
            "确定要删除该学生吗？这将同时删除该学生的所有相关数据。",
            "确认删除",
            JOptionPane.YES_NO_OPTION
        );
        
        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = DBUtil.getConnection()) {
                conn.setAutoCommit(false);
                try {
                    // 获取学生用户名
                    String getUsernameSql = "SELECT username FROM students WHERE student_id = ?";
                    PreparedStatement getUsernamePstmt = conn.prepareStatement(getUsernameSql);
                    getUsernamePstmt.setString(1, studentId);
                    ResultSet rs = getUsernamePstmt.executeQuery();
                    
                    if (rs.next()) {
                        String username = rs.getString("username");
                        
                        // 删除活动报名记录
                        String deleteRegSql = "DELETE FROM activity_registrations WHERE student_username = ?";
                        PreparedStatement deleteRegPstmt = conn.prepareStatement(deleteRegSql);
                        deleteRegPstmt.setString(1, username);
                        deleteRegPstmt.executeUpdate();
                        
                        // 删除活动学时记录
                        String deleteCreditSql = "DELETE FROM activity_credits WHERE username = ?";
                        PreparedStatement deleteCreditPstmt = conn.prepareStatement(deleteCreditSql);
                        deleteCreditPstmt.setString(1, username);
                        deleteCreditPstmt.executeUpdate();
                        
                        // 删除组织成员关系
                        String deleteMemSql = "DELETE FROM organization_members WHERE username = ?";
                        PreparedStatement deleteMemPstmt = conn.prepareStatement(deleteMemSql);
                        deleteMemPstmt.setString(1, username);
                        deleteMemPstmt.executeUpdate();
                        
                        // 删除学分申请记录
                        String deleteCreditAppSql = "DELETE FROM credit_applications WHERE student_username = ?";
                        PreparedStatement deleteCreditAppPstmt = conn.prepareStatement(deleteCreditAppSql);
                        deleteCreditAppPstmt.setString(1, username);
                        deleteCreditAppPstmt.executeUpdate();
                        
                        // 删除学生信息
                        String deleteStudentSql = "DELETE FROM students WHERE student_id = ?";
                        PreparedStatement deleteStudentPstmt = conn.prepareStatement(deleteStudentSql);
                        deleteStudentPstmt.setString(1, studentId);
                        deleteStudentPstmt.executeUpdate();
                        
                        // 删除用户账号
                        String deleteUserSql = "DELETE FROM users WHERE username = ?";
                        PreparedStatement deleteUserPstmt = conn.prepareStatement(deleteUserSql);
                        deleteUserPstmt.setString(1, username);
                        deleteUserPstmt.executeUpdate();
                        
                        conn.commit();
                        JOptionPane.showMessageDialog(this, "学生删除成功！");
                        return true;
                    }
                } catch (SQLException e) {
                    conn.rollback();
                    throw e;
                } finally {
                    conn.setAutoCommit(true);
                }
            } catch (SQLException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "学生删除失败！");
            }
        }
        return false;
    }
    
    private void refreshStudentList(DefaultTableModel model) {
        model.setRowCount(0);
        try (Connection conn = DBUtil.getConnection()) {
            String sql = "SELECT * FROM students ORDER BY college, major, class_name, student_id";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            
            while (rs.next()) {
                Object[] row = {
                    rs.getString("student_id"),
                    rs.getString("username"),
                    rs.getString("name"),
                    rs.getString("college"),
                    rs.getString("major"),
                    rs.getString("class_name"),
                    "编辑"
                };
                model.addRow(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载学生列表失败！");
        }
    }
    
    private void searchStudents(DefaultTableModel model, String searchType, String keyword) {
        model.setRowCount(0);
        try (Connection conn = DBUtil.getConnection()) {
            String sql = "SELECT * FROM students WHERE " + searchType + " LIKE ? " +
                        "ORDER BY college, major, class_name, student_id";
            
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, "%" + keyword + "%");
            
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Object[] row = {
                    rs.getString("student_id"),
                    rs.getString("username"),
                    rs.getString("name"),
                    rs.getString("college"),
                    rs.getString("major"),
                    rs.getString("class_name"),
                    "编辑"
                };
                model.addRow(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "搜索学生失败！");
        }
    }
    
    private void showStudentImportDialog() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("选择CSV文件");
        fileChooser.setFileFilter(new javax.swing.filechooser.FileFilter() {
            public boolean accept(File f) {
                return f.isDirectory() || f.getName().toLowerCase().endsWith(".csv");
            }
            public String getDescription() {
                return "CSV文件 (*.csv)";
            }
        });
        
        if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            importStudentsFromCSV(file);
        }
    }
    
    private void importStudentsFromCSV(File file) {
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            boolean isFirstLine = true;
            int successCount = 0;
            int failCount = 0;
            
            while ((line = br.readLine()) != null) {
                if (isFirstLine) {
                    isFirstLine = false;
                    continue;
                }
                
                String[] data = line.split(",");
                if (data.length >= 7) {
                    try {
                        if (addStudent(
                            data[0].trim(), // 学号
                            data[1].trim(), // 用户名
                            data[2].trim(), // 姓名
                            data[3].trim(), // 密码
                            data[4].trim(), // 学院
                            data[5].trim(), // 专业
                            data[6].trim()  // 班级
                        )) {
                            successCount++;
                        } else {
                            failCount++;
                        }
                    } catch (Exception e) {
                        failCount++;
                    }
                }
            }
            
            JOptionPane.showMessageDialog(this, 
                String.format("导入完成！成功：%d，失败：%d", successCount, failCount));
            showStudentManagement(); // 刷新学生列表
        } catch (IOException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "文件读取失败！");
        }
    }

    // 添加学分审核相关方法
    private void showCreditReview() {
        // 清空主面板
        getContentPane().removeAll();
        
        // 创建新的主面板
        JPanel mainPanel = new JPanel(new BorderLayout());
        
        // 创建顶部工具栏
        JPanel toolBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton backBtn = new JButton("返回");
        JButton reviewerManageBtn = new JButton("审核员管理");
        
        toolBar.add(backBtn);
        toolBar.add(reviewerManageBtn);
        
        // 创建搜索面板
        JPanel searchPanel = new JPanel(new FlowLayout());
        JTextField searchField = new JTextField(20);
        JComboBox<String> statusCombo = new JComboBox<>(
            new String[]{"全部", "待审核", "已通过", "已拒绝"}
        );
        JButton searchBtn = new JButton("搜索");
        
        searchPanel.add(new JLabel("状态："));
        searchPanel.add(statusCombo);
        searchPanel.add(new JLabel("搜索："));
        searchPanel.add(searchField);
        searchPanel.add(searchBtn);
        
        toolBar.add(searchPanel);
        
        // 创建申请列表表格
        String[] columns = {"申请ID", "学号", "姓名", "申请类型", "学时", "申请时间", "状态", "操作"};
        DefaultTableModel creditModel = new DefaultTableModel(columns, 0);
        JTable creditTable = new JTable(creditModel);
        JScrollPane scrollPane = new JScrollPane(creditTable);
        
        // 添加按钮事件
        backBtn.addActionListener(e -> refreshMainFrame());
        reviewerManageBtn.addActionListener(e -> showReviewerManagement());
        
        // 添加搜索事件
        searchBtn.addActionListener(e -> {
            String status = (String) statusCombo.getSelectedItem();
            String keyword = searchField.getText().trim();
            searchCreditApplications(creditModel, status, keyword);
        });
        
        // 添加表格点击事件
        creditTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int row = creditTable.rowAtPoint(evt.getPoint());
                int col = creditTable.columnAtPoint(evt.getPoint());
                if (col == 7) { // 点击"操作"列
                    int applicationId = (int) creditTable.getValueAt(row, 0);
                    showCreditApplicationDetails(applicationId, creditModel);
                }
            }
        });
        
        mainPanel.add(toolBar, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        
        add(mainPanel);
        
        // 初始加载申请列表
        refreshCreditApplicationList(creditModel);
        
        revalidate();
        repaint();
    }
    
    private void showReviewerManagement() {
        JDialog dialog = new JDialog(this, "审核员管理", true);
        dialog.setSize(500, 400);
        dialog.setLocationRelativeTo(this);
        
        JPanel mainPanel = new JPanel(new BorderLayout());
        
        // 创建审核员列表
        String[] columns = {"用户名", "姓名", "学院", "权限类型", "授予人", "授予时间", "操作"};
        DefaultTableModel reviewerModel = new DefaultTableModel(columns, 0);
        JTable reviewerTable = new JTable(reviewerModel);
        JScrollPane scrollPane = new JScrollPane(reviewerTable);
        
        // 创建添加审核员面板
        JPanel addPanel = new JPanel(new FlowLayout());
        JComboBox<String> studentCombo = new JComboBox<>();
        JComboBox<String> orgCombo = new JComboBox<>();
        java.util.Map<String, Integer> orgMap = loadOrganizationList(orgCombo);
        JButton addBtn = new JButton("添加为审核员");
        
        addPanel.add(new JLabel("选择学生："));
        addPanel.add(studentCombo);
        addPanel.add(new JLabel("选择组织："));
        addPanel.add(orgCombo);
        addPanel.add(addBtn);
        
        // 加载学生列表
        loadStudentListForReviewer(studentCombo);
        
        // 添加按钮事件
        addBtn.addActionListener(e -> {
            String selectedStudent = (String) studentCombo.getSelectedItem();
            if (selectedStudent != null) {
                String username = selectedStudent.split(" - ")[0];
                String orgName = (String) orgCombo.getSelectedItem();
                int orgId = orgMap.get(orgName);
                addReviewerPermission(username, orgId);
                refreshReviewerList(reviewerModel);
            }
        });
        
        mainPanel.add(addPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        
        // 初始加载审核员列表
        refreshReviewerList(reviewerModel);
        
        dialog.add(mainPanel);
        dialog.setVisible(true);
    }
    
    private void loadStudentListForReviewer(JComboBox<String> studentCombo) {
        try (Connection conn = DBUtil.getConnection()) {
            String sql = "SELECT username, name, college FROM students WHERE username NOT IN (SELECT username FROM permissions WHERE permission_type='活动审核') ORDER BY college, name";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                String item = String.format("%s - %s (%s)",
                    rs.getString("username"),
                    rs.getString("name"),
                    rs.getString("college")
                );
                studentCombo.addItem(item);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void addReviewerPermission(String username, int orgId) {
        try (Connection conn = DBUtil.getConnection()) {
            String sql = "INSERT INTO permissions (username, org_id, permission_type, granted_by) VALUES (?, ?, '活动审核', ?)";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, username);
            pstmt.setInt(2, orgId);
            pstmt.setString(3, this.username);
            if (pstmt.executeUpdate() > 0) {
                JOptionPane.showMessageDialog(this, "审核员添加成功！");
            } else {
                JOptionPane.showMessageDialog(this, "审核员添加失败！");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "审核员添加失败！");
        }
    }
    
    private void refreshReviewerList(DefaultTableModel model) {
        model.setRowCount(0);
        try (Connection conn = DBUtil.getConnection()) {
            String sql = "SELECT p.*, s.name, s.college FROM permissions p JOIN students s ON p.username = s.username WHERE p.permission_type='活动审核' ORDER BY p.granted_at DESC";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                Object[] row = {
                    rs.getString("username"),
                    rs.getString("name"),
                    rs.getString("college"),
                    rs.getString("permission_type"),
                    rs.getString("granted_by"),
                    rs.getTimestamp("granted_at"),
                    "移除"
                };
                model.addRow(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载审核员列表失败！");
        }
    }
    
    private void refreshCreditApplicationList(DefaultTableModel model) {
        model.setRowCount(0);
        new javax.swing.SwingWorker<Void, Object[]>() {
            @Override
            protected Void doInBackground() throws Exception {
                try (Connection conn = DBUtil.getConnection()) {
                    String sql = "SELECT ca.*, s.student_id, s.name, s.college, s.major, s.class_name " +
                            "FROM credit_applications ca " +
                            "JOIN students s ON ca.student_username = s.username " +
                            "ORDER BY ca.apply_time DESC";
                    Statement stmt = conn.createStatement();
                    ResultSet rs = stmt.executeQuery(sql);
                    while (rs.next()) {
                        Object[] row = {
                            rs.getInt("id"),
                            rs.getString("student_id"),
                            rs.getString("name"),
                            rs.getString("college"),
                            rs.getString("major"),
                            rs.getString("class_name"),
                            rs.getString("certificate_name"),
                            rs.getString("award_level"),
                            rs.getDate("award_time"),
                            rs.getString("status"),
                            "查看"
                        };
                        publish(row);
                    }
                } catch (SQLException e) {
                    e.printStackTrace();
                    javax.swing.SwingUtilities.invokeLater(() ->
                        JOptionPane.showMessageDialog(TeacherMainFrame.this, "加载申请列表失败！")
                    );
                }
                return null;
            }
            @Override
            protected void process(java.util.List<Object[]> chunks) {
                for (Object[] row : chunks) {
                    model.addRow(row);
                }
            }
        }.execute();
    }
    
    private void searchCreditApplications(DefaultTableModel model, String status, String keyword) {
        model.setRowCount(0);
        try (Connection conn = DBUtil.getConnection()) {
            StringBuilder sql = new StringBuilder(
                "SELECT ca.*, s.student_id, s.name, s.college, s.major, s.class_name " +
                "FROM credit_applications ca " +
                "JOIN students s ON ca.student_username = s.username " +
                "WHERE 1=1 "
            );
            java.util.List<String> params = new java.util.ArrayList<>();
            if (!"全部".equals(status)) {
                sql.append("AND ca.status = ? ");
                params.add(status);
            }
            if (!keyword.isEmpty()) {
                sql.append("AND (s.student_id LIKE ? OR s.name LIKE ? OR ca.certificate_name LIKE ?) ");
                params.add("%" + keyword + "%");
                params.add("%" + keyword + "%");
                params.add("%" + keyword + "%");
            }
            sql.append("ORDER BY ca.apply_time DESC");
            PreparedStatement pstmt = conn.prepareStatement(sql.toString());
            for (int i = 0; i < params.size(); i++) {
                pstmt.setString(i + 1, params.get(i));
            }
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Object[] row = {
                    rs.getInt("id"),
                    rs.getString("student_id"),
                    rs.getString("name"),
                    rs.getString("college"),
                    rs.getString("major"),
                    rs.getString("class_name"),
                    rs.getString("certificate_name"),
                    rs.getString("award_level"),
                    rs.getDate("award_time"),
                    rs.getString("status"),
                    "查看"
                };
                model.addRow(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "搜索申请失败！");
        }
    }
    
    private void showCreditApplicationDetails(int applicationId, DefaultTableModel creditModel) {
        try (Connection conn = DBUtil.getConnection()) {
            String sql = "SELECT ca.*, s.student_id, s.name, s.college, s.major, s.class_name " +
                        "FROM credit_applications ca " +
                        "JOIN students s ON ca.student_username = s.username " +
                        "WHERE ca.id = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, applicationId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                JDialog dialog = new JDialog(this, "申请详情", true);
                dialog.setSize(600, 400);
                dialog.setLocationRelativeTo(this);
                JPanel mainPanel = new JPanel(new BorderLayout());
                JPanel infoPanel = new JPanel(new GridLayout(9, 2, 5, 5));
                infoPanel.add(new JLabel("学号："));
                infoPanel.add(new JLabel(rs.getString("student_id")));
                infoPanel.add(new JLabel("姓名："));
                infoPanel.add(new JLabel(rs.getString("name")));
                infoPanel.add(new JLabel("学院："));
                infoPanel.add(new JLabel(rs.getString("college")));
                infoPanel.add(new JLabel("专业："));
                infoPanel.add(new JLabel(rs.getString("major")));
                infoPanel.add(new JLabel("班级："));
                infoPanel.add(new JLabel(rs.getString("class_name")));
                infoPanel.add(new JLabel("证书名称："));
                infoPanel.add(new JLabel(rs.getString("certificate_name")));
                infoPanel.add(new JLabel("获奖级别："));
                infoPanel.add(new JLabel(rs.getString("award_level")));
                infoPanel.add(new JLabel("获奖时间："));
                infoPanel.add(new JLabel(String.valueOf(rs.getDate("award_time"))));
                infoPanel.add(new JLabel("状态："));
                infoPanel.add(new JLabel(rs.getString("status")));
                JPanel reviewPanel = new JPanel(new FlowLayout());
                if ("待审核".equals(rs.getString("status"))) {
                    JButton approveBtn = new JButton("通过");
                    JButton rejectBtn = new JButton("拒绝");
                    JTextField remarkField = new JTextField(20);
                    approveBtn.addActionListener(e -> {
                        updateApplicationStatus(applicationId, "已通过");
                        dialog.dispose();
                        refreshCreditApplicationList(creditModel);
                    });
                    rejectBtn.addActionListener(e -> {
                        updateApplicationStatus(applicationId, "已拒绝");
                        dialog.dispose();
                        refreshCreditApplicationList(creditModel);
                    });
                    reviewPanel.add(new JLabel("审核意见（仅本次显示）："));
                    reviewPanel.add(remarkField);
                    reviewPanel.add(approveBtn);
                    reviewPanel.add(rejectBtn);
                } else {
                    reviewPanel.add(new JLabel("审核状态：" + rs.getString("status")));
                    reviewPanel.add(new JLabel("申请时间：" + rs.getTimestamp("apply_time")));
                }
                mainPanel.add(infoPanel, BorderLayout.CENTER);
                mainPanel.add(reviewPanel, BorderLayout.SOUTH);
                dialog.add(mainPanel);
                dialog.setVisible(true);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "获取申请详情失败！");
        }
    }
    
    private void updateApplicationStatus(int applicationId, String status) {
        try (Connection conn = DBUtil.getConnection()) {
            conn.setAutoCommit(false);
            try {
                // 更新申请状态
                String updateSql = "UPDATE credit_applications SET " +
                                 "status = ? " +
                                 "WHERE id = ?";
                PreparedStatement updatePstmt = conn.prepareStatement(updateSql);
                updatePstmt.setString(1, status);
                updatePstmt.setInt(2, applicationId);
                updatePstmt.executeUpdate();
                conn.commit();
                JOptionPane.showMessageDialog(this, "审核完成！");
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "审核失败！");
        }
    }

    // 添加权限管理相关方法
    private void showPermissionManagement() {
        getContentPane().removeAll();
        JPanel mainPanel = new JPanel(new BorderLayout());
        JPanel toolBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton backBtn = new JButton("返回");
        JButton addManagerBtn = new JButton("添加管理员");
        toolBar.add(backBtn);
        toolBar.add(addManagerBtn);
        JPanel searchPanel = new JPanel(new FlowLayout());
        JTextField searchField = new JTextField(20);
        JComboBox<String> roleCombo = new JComboBox<>(
            new String[]{"全部角色", "活动审核", "成员管理", "信息导出"}
        );
        JButton searchBtn = new JButton("搜索");
        searchPanel.add(new JLabel("角色："));
        searchPanel.add(roleCombo);
        searchPanel.add(new JLabel("搜索："));
        searchPanel.add(searchField);
        searchPanel.add(searchBtn);
        toolBar.add(searchPanel);
        String[] columns = {"用户名", "姓名", "学院", "权限类型", "授予人", "授予时间", "操作"};
        DefaultTableModel managerModel = new DefaultTableModel(columns, 0);
        JTable managerTable = new JTable(managerModel);
        JScrollPane scrollPane = new JScrollPane(managerTable);
        backBtn.addActionListener(e -> refreshMainFrame());
        addManagerBtn.addActionListener(e -> showAddManagerDialog());
        searchBtn.addActionListener(e -> {
            String role = (String) roleCombo.getSelectedItem();
            String keyword = searchField.getText().trim();
            searchManagers(managerModel, role, keyword);
        });
        managerTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int row = managerTable.rowAtPoint(evt.getPoint());
                int col = managerTable.columnAtPoint(evt.getPoint());
                if (col == 6) { // 操作列
                    String username = (String) managerTable.getValueAt(row, 0);
                    String permissionType = (String) managerTable.getValueAt(row, 3);
                    int confirm = JOptionPane.showConfirmDialog(
                        TeacherMainFrame.this,
                        "确定要移除该权限吗？",
                        "确认操作",
                        JOptionPane.YES_NO_OPTION
                    );
                    if (confirm == JOptionPane.YES_OPTION) {
                        removePermission(username, permissionType);
                        refreshManagerList(managerModel);
                    }
                }
            }
        });
        mainPanel.add(toolBar, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        add(mainPanel);
        refreshManagerList(managerModel);
        revalidate();
        repaint();
    }
    private void showAddManagerDialog() {
        JDialog dialog = new JDialog(this, "添加管理员", true);
        dialog.setSize(400, 350);
        dialog.setLocationRelativeTo(this);
        JPanel mainPanel = new JPanel(new BorderLayout());
        JPanel formPanel = new JPanel(new GridLayout(4, 2, 5, 5));
        JComboBox<String> studentCombo = new JComboBox<>();
        loadStudentListForReviewer(studentCombo);
        JComboBox<String> roleCombo = new JComboBox<>(
            new String[]{"活动审核", "成员管理", "信息导出"}
        );
        JComboBox<String> orgCombo = new JComboBox<>();
        java.util.Map<String, Integer> orgMap = loadOrganizationList(orgCombo);
        formPanel.add(new JLabel("选择学生："));
        formPanel.add(studentCombo);
        formPanel.add(new JLabel("选择权限类型："));
        formPanel.add(roleCombo);
        formPanel.add(new JLabel("选择组织："));
        formPanel.add(orgCombo);
        JPanel buttonPanel = new JPanel();
        JButton submitBtn = new JButton("提交");
        JButton cancelBtn = new JButton("取消");
        submitBtn.addActionListener(e -> {
            String selectedStudent = (String) studentCombo.getSelectedItem();
            if (selectedStudent != null) {
                String username = selectedStudent.split(" - ")[0];
                String permissionType = (String) roleCombo.getSelectedItem();
                String orgName = (String) orgCombo.getSelectedItem();
                int orgId = orgMap.get(orgName);
                if (addPermission(username, permissionType, orgId)) {
                    dialog.dispose();
                    showPermissionManagement();
                }
            }
        });
        cancelBtn.addActionListener(e -> dialog.dispose());
        buttonPanel.add(submitBtn);
        buttonPanel.add(cancelBtn);
        mainPanel.add(formPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        dialog.add(mainPanel);
        dialog.setVisible(true);
    }
    private boolean addPermission(String username, String permissionType, int orgId) {
        try (Connection conn = DBUtil.getConnection()) {
            String sql = "INSERT INTO permissions (username, org_id, permission_type, granted_by) VALUES (?, ?, ?, ?)";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, username);
            pstmt.setInt(2, orgId);
            pstmt.setString(3, permissionType);
            pstmt.setString(4, this.username);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "添加权限失败！");
            return false;
        }
    }
    private void removePermission(String username, String permissionType) {
        try (Connection conn = DBUtil.getConnection()) {
            String sql = "DELETE FROM permissions WHERE username = ? AND permission_type = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, username);
            pstmt.setString(2, permissionType);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "移除权限失败！");
        }
    }
    private void refreshManagerList(DefaultTableModel model) {
        model.setRowCount(0);
        try (Connection conn = DBUtil.getConnection()) {
            String sql = "SELECT p.*, s.name, s.college, u.user_type FROM permissions p " +
                        "JOIN students s ON p.username = s.username " +
                        "JOIN users u ON p.username = u.username " +
                        "ORDER BY p.granted_at DESC";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                Object[] row = {
                    rs.getString("username"),
                    rs.getString("name"),
                    rs.getString("college"),
                    rs.getString("permission_type"),
                    rs.getString("granted_by"),
                    rs.getTimestamp("granted_at"),
                    "移除"
                };
                model.addRow(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载管理员列表失败！");
        }
    }
    private void searchManagers(DefaultTableModel model, String role, String keyword) {
        model.setRowCount(0);
        try (Connection conn = DBUtil.getConnection()) {
            StringBuilder sql = new StringBuilder(
                "SELECT p.*, s.name, s.college, u.user_type FROM permissions p " +
                "JOIN students s ON p.username = s.username " +
                "JOIN users u ON p.username = u.username WHERE 1=1 "
            );
            List<String> params = new ArrayList<>();
            if (!"全部角色".equals(role)) {
                sql.append("AND p.permission_type = ? ");
                params.add(role);
            }
            if (!keyword.isEmpty()) {
                sql.append("AND (p.username LIKE ? OR s.name LIKE ? OR s.college LIKE ?) ");
                params.add("%" + keyword + "%");
                params.add("%" + keyword + "%");
                params.add("%" + keyword + "%");
            }
            sql.append("ORDER BY p.granted_at DESC");
            PreparedStatement pstmt = conn.prepareStatement(sql.toString());
            for (int i = 0; i < params.size(); i++) {
                pstmt.setString(i + 1, params.get(i));
            }
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Object[] row = {
                    rs.getString("username"),
                    rs.getString("name"),
                    rs.getString("college"),
                    rs.getString("permission_type"),
                    rs.getString("granted_by"),
                    rs.getTimestamp("granted_at"),
                    "移除"
                };
                model.addRow(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "搜索管理员失败！");
        }
    }

    // 添加数据统计相关方法
    private void showDataStatistics() {
        // 清空主面板
        getContentPane().removeAll();
        
        // 创建新的主面板
        JPanel mainPanel = new JPanel(new BorderLayout());
        
        // 创建顶部工具栏
        JPanel toolBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton backBtn = new JButton("返回");
        JButton importBtn = new JButton("批量导入");
        JButton exportBtn = new JButton("导出统计");
        
        toolBar.add(backBtn);
        toolBar.add(importBtn);
        toolBar.add(exportBtn);
        
        // 创建统计面板
        JPanel statsPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        statsPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // 学生统计面板
        JPanel studentStatsPanel = createStatsPanel("学生统计", new String[]{
            "总人数", "学院数", "专业数", "班级数"
        });
        
        // 活动统计面板
        JPanel activityStatsPanel = createStatsPanel("活动统计", new String[]{
            "总活动数", "进行中", "已完成", "待审核"
        });
        
        // 组织统计面板
        JPanel orgStatsPanel = createStatsPanel("组织统计", new String[]{
            "总组织数", "总成员数", "活跃组织", "新增组织"
        });
        
        // 学分统计面板
        JPanel creditStatsPanel = createStatsPanel("学分统计", new String[]{
            "总申请数", "已通过", "已拒绝", "待审核"
        });
        
        statsPanel.add(studentStatsPanel);
        statsPanel.add(activityStatsPanel);
        statsPanel.add(orgStatsPanel);
        statsPanel.add(creditStatsPanel);
        
        // 创建图表面板
        JPanel chartPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        chartPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // 添加按钮事件
        backBtn.addActionListener(e -> refreshMainFrame());
        importBtn.addActionListener(e -> showImportDialog());
        exportBtn.addActionListener(e -> exportStatistics());
        
        mainPanel.add(toolBar, BorderLayout.NORTH);
        mainPanel.add(statsPanel, BorderLayout.CENTER);
        
        add(mainPanel);
        
        // 初始加载统计数据
        refreshStatistics(studentStatsPanel, activityStatsPanel, orgStatsPanel, creditStatsPanel);
        
        revalidate();
        repaint();
    }
    
    private JPanel createStatsPanel(String title, String[] labels) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createTitledBorder(title));
        
        for (String label : labels) {
            JPanel rowPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            rowPanel.add(new JLabel(label + "："));
            JLabel valueLabel = new JLabel("0");
            valueLabel.setName(label);
            rowPanel.add(valueLabel);
            panel.add(rowPanel);
        }
        
        return panel;
    }
    
    private void refreshStatistics(JPanel studentStats, JPanel activityStats, 
                                 JPanel orgStats, JPanel creditStats) {
        try (Connection conn = DBUtil.getConnection()) {
            // 学生统计
            String studentSql = "SELECT " +
                              "COUNT(*) as total_students, " +
                              "COUNT(DISTINCT college) as total_colleges, " +
                              "COUNT(DISTINCT major) as total_majors, " +
                              "COUNT(DISTINCT class_name) as total_classes " +
                              "FROM students";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(studentSql);
            if (rs.next()) {
                updateStatsPanel(studentStats, new String[]{
                    "总人数", "学院数", "专业数", "班级数"
                }, new String[]{
                    String.valueOf(rs.getInt("total_students")),
                    String.valueOf(rs.getInt("total_colleges")),
                    String.valueOf(rs.getInt("total_majors")),
                    String.valueOf(rs.getInt("total_classes"))
                });
            }
            // 活动统计
            String activitySql = "SELECT " +
                               "COUNT(*) as total_activities, " +
                               "SUM(CASE WHEN status = '进行中' THEN 1 ELSE 0 END) as ongoing, " +
                               "SUM(CASE WHEN status = '已完成' THEN 1 ELSE 0 END) as completed, " +
                               "SUM(CASE WHEN status = '待审核' THEN 1 ELSE 0 END) as pending " +
                               "FROM activities";
            rs = stmt.executeQuery(activitySql);
            if (rs.next()) {
                updateStatsPanel(activityStats, new String[]{
                    "总活动数", "进行中", "已完成", "待审核"
                }, new String[]{
                    String.valueOf(rs.getInt("total_activities")),
                    String.valueOf(rs.getInt("ongoing")),
                    String.valueOf(rs.getInt("completed")),
                    String.valueOf(rs.getInt("pending"))
                });
            }
            // 组织统计（去掉o.status相关SQL）
            String orgSql = "SELECT " +
                          "COUNT(DISTINCT o.id) as total_orgs, " +
                          "COUNT(DISTINCT om.username) as total_members, " +
                          "COUNT(DISTINCT CASE WHEN o.created_at >= DATE_SUB(NOW(), INTERVAL 30 DAY) THEN o.id END) as new_orgs " +
                          "FROM organizations o " +
                          "LEFT JOIN organization_members om ON o.id = om.org_id";
            rs = stmt.executeQuery(orgSql);
            if (rs.next()) {
                updateStatsPanel(orgStats, new String[]{
                    "总组织数", "总成员数", "新增组织"
                }, new String[]{
                    String.valueOf(rs.getInt("total_orgs")),
                    String.valueOf(rs.getInt("total_members")),
                    String.valueOf(rs.getInt("new_orgs"))
                });
            }
            // 学分统计
            String creditSql = "SELECT " +
                             "COUNT(*) as total_applications, " +
                             "SUM(CASE WHEN status = '已通过' THEN 1 ELSE 0 END) as approved, " +
                             "SUM(CASE WHEN status = '已拒绝' THEN 1 ELSE 0 END) as rejected, " +
                             "SUM(CASE WHEN status = '待审核' THEN 1 ELSE 0 END) as pending " +
                             "FROM credit_applications";
            rs = stmt.executeQuery(creditSql);
            if (rs.next()) {
                updateStatsPanel(creditStats, new String[]{
                    "总申请数", "已通过", "已拒绝", "待审核"
                }, new String[]{
                    String.valueOf(rs.getInt("total_applications")),
                    String.valueOf(rs.getInt("approved")),
                    String.valueOf(rs.getInt("rejected")),
                    String.valueOf(rs.getInt("pending"))
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载统计数据失败！");
        }
    }
    
    private void updateStatsPanel(JPanel panel, String[] labels, String[] values) {
        for (int i = 0; i < labels.length; i++) {
            Component[] components = panel.getComponents();
            for (Component comp : components) {
                if (comp instanceof JPanel) {
                    JPanel rowPanel = (JPanel) comp;
                    Component[] rowComponents = rowPanel.getComponents();
                    for (Component rowComp : rowComponents) {
                        if (rowComp instanceof JLabel) {
                            JLabel label = (JLabel) rowComp;
                            if (label.getName() != null && label.getName().equals(labels[i])) {
                                label.setText(values[i]);
                                break;
                            }
                        }
                    }
                }
            }
        }
    }
    
    private void showImportDialog() {
        JDialog dialog = new JDialog(this, "批量导入", true);
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);
        
        JPanel mainPanel = new JPanel(new BorderLayout());
        
        // 创建导入选项面板
        JPanel optionsPanel = new JPanel(new GridLayout(4, 1, 5, 5));
        optionsPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JButton importStudentsBtn = new JButton("导入学生信息");
        JButton importActivitiesBtn = new JButton("导入活动信息");
        JButton importOrgsBtn = new JButton("导入组织信息");
        JButton importCreditsBtn = new JButton("导入学分信息");
        
        importStudentsBtn.addActionListener(e -> {
            dialog.dispose();
            importData("students");
        });
        
        importActivitiesBtn.addActionListener(e -> {
            dialog.dispose();
            importData("activities");
        });
        
        importOrgsBtn.addActionListener(e -> {
            dialog.dispose();
            importData("organizations");
        });
        
        importCreditsBtn.addActionListener(e -> {
            dialog.dispose();
            importData("credits");
        });
        
        optionsPanel.add(importStudentsBtn);
        optionsPanel.add(importActivitiesBtn);
        optionsPanel.add(importOrgsBtn);
        optionsPanel.add(importCreditsBtn);
        
        mainPanel.add(optionsPanel, BorderLayout.CENTER);
        dialog.add(mainPanel);
        dialog.setVisible(true);
    }
    
    private void importData(String type) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("选择CSV文件");
        fileChooser.setFileFilter(new javax.swing.filechooser.FileFilter() {
            public boolean accept(File f) {
                return f.isDirectory() || f.getName().toLowerCase().endsWith(".csv");
            }
            public String getDescription() {
                return "CSV文件 (*.csv)";
            }
        });
        
        if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            try (BufferedReader br = new BufferedReader(new FileReader(file))) {
                String line;
                boolean isFirstLine = true;
                int successCount = 0;
                int failCount = 0;
                
                while ((line = br.readLine()) != null) {
                    if (isFirstLine) {
                        isFirstLine = false;
                        continue;
                    }
                    
                    String[] data = line.split(",");
                    try {
                        switch (type) {
                            case "students":
                                if (importStudent(data)) successCount++;
                                else failCount++;
                                break;
                            case "activities":
                                if (importActivity(data)) successCount++;
                                else failCount++;
                                break;
                            case "organizations":
                                if (importOrganization(data)) successCount++;
                                else failCount++;
                                break;
                            case "credits":
                                if (importCredit(data)) successCount++;
                                else failCount++;
                                break;
                        }
                    } catch (Exception e) {
                        failCount++;
                    }
                }
                
                JOptionPane.showMessageDialog(this, 
                    String.format("导入完成！成功：%d，失败：%d", successCount, failCount));
                showDataStatistics(); // 刷新统计
            } catch (IOException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "文件读取失败！");
            }
        }
    }
    
    private boolean importStudent(String[] data) {
        if (data.length < 7) return false;
        
        try (Connection conn = DBUtil.getConnection()) {
            conn.setAutoCommit(false);
            try {
                // 添加用户账号
                String userSql = "INSERT INTO users (username, password, user_type) VALUES (?, ?, '学生')";
                PreparedStatement userPstmt = conn.prepareStatement(userSql);
                userPstmt.setString(1, data[1].trim()); // username
                userPstmt.setString(2, data[2].trim()); // password
                userPstmt.executeUpdate();
                
                // 添加学生信息
                String studentSql = "INSERT INTO students (student_id, username, name, college, major, class_name) " +
                                  "VALUES (?, ?, ?, ?, ?, ?)";
                PreparedStatement studentPstmt = conn.prepareStatement(studentSql);
                studentPstmt.setString(1, data[0].trim()); // student_id
                studentPstmt.setString(2, data[1].trim()); // username
                studentPstmt.setString(3, data[3].trim()); // name
                studentPstmt.setString(4, data[4].trim()); // college
                studentPstmt.setString(5, data[5].trim()); // major
                studentPstmt.setString(6, data[6].trim()); // class_name
                studentPstmt.executeUpdate();
                
                conn.commit();
                return true;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    private boolean importActivity(String[] data) {
        if (data.length < 6) return false;
        
        try (Connection conn = DBUtil.getConnection()) {
            String sql = "INSERT INTO activities (name, time, location, status, creator) " +
                        "VALUES (?, ?, ?, '待审核', ?)";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, data[0].trim()); // name
            pstmt.setString(2, data[1].trim()); // time
            pstmt.setString(3, data[2].trim()); // location
            pstmt.setString(4, data[3].trim()); // creator
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    private boolean importOrganization(String[] data) {
        if (data.length < 5) return false;
        
        try (Connection conn = DBUtil.getConnection()) {
            String sql = "INSERT INTO organizations (name, establish_time, leader, description) " +
                        "VALUES (?, ?, ?, ?)";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, data[0].trim()); // name
            pstmt.setString(2, data[1].trim()); // establish_time
            pstmt.setString(3, data[2].trim()); // leader
            pstmt.setString(4, data[3].trim()); // description
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    private boolean importCredit(String[] data) {
        if (data.length < 5) return false;
        
        try (Connection conn = DBUtil.getConnection()) {
            String sql = "INSERT INTO credit_applications " +
                        "(student_username, type, credit_hours, description, status) " +
                        "VALUES (?, ?, ?, ?, '待审核')";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, data[0].trim()); // student_username
            pstmt.setString(2, data[1].trim()); // type
            pstmt.setDouble(3, Double.parseDouble(data[2].trim())); // credit_hours
            pstmt.setString(4, data[3].trim()); // description
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    private void exportStatistics() {
        try {
            // 创建文件选择器
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("选择保存位置");
            fileChooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
            fileChooser.setSelectedFile(new File("统计数据.csv"));
            
            if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                File file = fileChooser.getSelectedFile();
                
                try (Connection conn = DBUtil.getConnection();
                     FileWriter fw = new FileWriter(file);
                     BufferedWriter bw = new BufferedWriter(fw)) {
                    
                    // 写入学生统计
                    bw.write("学生统计\n");
                    String studentSql = "SELECT " +
                                      "COUNT(*) as total_students, " +
                                      "COUNT(DISTINCT college) as total_colleges, " +
                                      "COUNT(DISTINCT major) as total_majors, " +
                                      "COUNT(DISTINCT class_name) as total_classes " +
                                      "FROM students";
                    Statement stmt = conn.createStatement();
                    ResultSet rs = stmt.executeQuery(studentSql);
                    
                    if (rs.next()) {
                        bw.write(String.format("总人数,%d\n", rs.getInt("total_students")));
                        bw.write(String.format("学院数,%d\n", rs.getInt("total_colleges")));
                        bw.write(String.format("专业数,%d\n", rs.getInt("total_majors")));
                        bw.write(String.format("班级数,%d\n", rs.getInt("total_classes")));
                    }
                    
                    // 写入活动统计
                    bw.write("\n活动统计\n");
                    String activitySql = "SELECT " +
                                       "COUNT(*) as total_activities, " +
                                       "SUM(CASE WHEN status = '进行中' THEN 1 ELSE 0 END) as ongoing, " +
                                       "SUM(CASE WHEN status = '已完成' THEN 1 ELSE 0 END) as completed, " +
                                       "SUM(CASE WHEN status = '待审核' THEN 1 ELSE 0 END) as pending " +
                                       "FROM activities";
                    rs = stmt.executeQuery(activitySql);
                    
                    if (rs.next()) {
                        bw.write(String.format("总活动数,%d\n", rs.getInt("total_activities")));
                        bw.write(String.format("进行中,%d\n", rs.getInt("ongoing")));
                        bw.write(String.format("已完成,%d\n", rs.getInt("completed")));
                        bw.write(String.format("待审核,%d\n", rs.getInt("pending")));
                    }
                    
                    // 写入组织统计
                    bw.write("\n组织统计\n");
                    String orgSql = "SELECT " +
                                  "COUNT(DISTINCT o.id) as total_orgs, " +
                                  "COUNT(DISTINCT om.username) as total_members, " +
                                  "COUNT(DISTINCT CASE WHEN o.created_at >= DATE_SUB(NOW(), INTERVAL 30 DAY) THEN o.id END) as new_orgs " +
                                  "FROM organizations o " +
                                  "LEFT JOIN organization_members om ON o.id = om.org_id";
                    rs = stmt.executeQuery(orgSql);
                    
                    if (rs.next()) {
                        bw.write(String.format("总组织数,%d\n", rs.getInt("total_orgs")));
                        bw.write(String.format("总成员数,%d\n", rs.getInt("total_members")));
                        bw.write(String.format("活跃组织,%d\n", rs.getInt("new_orgs")));
                        bw.write(String.format("新增组织,%d\n", rs.getInt("new_orgs")));
                    }
                    
                    // 写入学分统计
                    bw.write("\n学分统计\n");
                    String creditSql = "SELECT " +
                                     "COUNT(*) as total_applications, " +
                                     "SUM(CASE WHEN status = '已通过' THEN 1 ELSE 0 END) as approved, " +
                                     "SUM(CASE WHEN status = '已拒绝' THEN 1 ELSE 0 END) as rejected, " +
                                     "SUM(CASE WHEN status = '待审核' THEN 1 ELSE 0 END) as pending " +
                                     "FROM credit_applications";
                    rs = stmt.executeQuery(creditSql);
                    
                    if (rs.next()) {
                        bw.write(String.format("总申请数,%d\n", rs.getInt("total_applications")));
                        bw.write(String.format("已通过,%d\n", rs.getInt("approved")));
                        bw.write(String.format("已拒绝,%d\n", rs.getInt("rejected")));
                        bw.write(String.format("待审核,%d\n", rs.getInt("pending")));
                    }
                }
                
                JOptionPane.showMessageDialog(this, "统计数据导出成功！");
            }
        } catch (IOException | SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "统计数据导出失败！");
        }
    }

    // 加载所有组织到下拉框，返回Map<组织名, id>
    private java.util.Map<String, Integer> loadOrganizationList(JComboBox<String> orgCombo) {
        java.util.Map<String, Integer> orgMap = new java.util.HashMap<>();
        try (Connection conn = DBUtil.getConnection()) {
            String sql = "SELECT id, name FROM organizations ORDER BY name";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                String name = rs.getString("name");
                int id = rs.getInt("id");
                orgCombo.addItem(name);
                orgMap.put(name, id);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return orgMap;
    }
} 