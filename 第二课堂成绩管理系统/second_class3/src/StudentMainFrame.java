import javax.swing.*;
import java.awt.*;
import java.sql.*;
import javax.swing.table.DefaultTableModel;
import java.util.Date;
import java.text.SimpleDateFormat;

public class StudentMainFrame extends JFrame {
    private String username;
    private JTable activityTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private JComboBox<String> filterBox;
    
    public StudentMainFrame(String username) {
        this.username = username;
        setTitle("学生主界面 - " + username);
        setSize(800, 600);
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
        filterBox = new JComboBox<>(new String[]{"全部活动", "待报名", "已报名", "已签到"});
        JButton searchBtn = new JButton("搜索");
        
        searchPanel.add(new JLabel("活动搜索："));
        searchPanel.add(searchField);
        searchPanel.add(filterBox);
        searchPanel.add(searchBtn);
        topPanel.add(searchPanel, BorderLayout.CENTER);
        
        // 创建功能按钮面板
        JPanel buttonPanel = new JPanel();
        JButton viewActivitiesBtn = new JButton("浏览活动");
        JButton myActivitiesBtn = new JButton("我的活动");
        JButton applyActivityBtn = new JButton("申请活动");
        JButton creditApplyBtn = new JButton("学分申请");
        JButton rankingBtn = new JButton("学时排行榜");
        
        buttonPanel.add(viewActivitiesBtn);
        buttonPanel.add(myActivitiesBtn);
        buttonPanel.add(applyActivityBtn);
        buttonPanel.add(creditApplyBtn);
        buttonPanel.add(rankingBtn);
        
        // 创建活动表格
        String[] columns = {"活动ID", "活动名称", "活动时间", "活动地点", "状态", "操作"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 5; // 只允许编辑"操作"列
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
                if (col == 5) { // 点击"操作"列
                    int activityId = (int) activityTable.getValueAt(row, 0);
                    String status = (String) activityTable.getValueAt(row, 4);
                    String operation = (String) activityTable.getValueAt(row, 5);
                    
                    if ("报名".equals(operation)) {
                        registerActivity(activityId);
                    } else if ("签到".equals(operation)) {
                        checkInActivity(activityId);
                    }
                } else if (col != 5) { // 点击其他列显示详情
                    int activityId = (int) activityTable.getValueAt(row, 0);
                    showActivityDetails(activityId);
                }
            }
        });
        
        // 添加按钮事件
        searchBtn.addActionListener(e -> searchActivities(searchField.getText().trim(), 
                                                        (String) filterBox.getSelectedItem()));
        viewActivitiesBtn.addActionListener(e -> refreshActivityList());
        myActivitiesBtn.addActionListener(e -> showMyActivities());
        applyActivityBtn.addActionListener(e -> showApplyActivityDialog());
        creditApplyBtn.addActionListener(e -> showCreditApplyDialog());
        rankingBtn.addActionListener(e -> showRankingList());
        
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
            String sql = "SELECT a.*, CASE WHEN ar.id IS NULL THEN '报名' ELSE '已报名' END as operation " +
                        "FROM activities a " +
                        "LEFT JOIN activity_registrations ar ON a.id = ar.activity_id AND ar.student_username = ? " +
                        "WHERE a.status = '已审核'";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Object[] row = {
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("time"),
                    rs.getString("location"),
                    rs.getString("status"),
                    rs.getString("operation")
                };
                tableModel.addRow(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载活动列表失败！");
        }
    }
    
    private void showMyActivities() {
        tableModel.setRowCount(0);
        try (Connection conn = DBUtil.getConnection()) {
            String sql = "SELECT a.*, ar.status as registration_status " +
                        "FROM activities a " +
                        "JOIN activity_registrations ar ON a.id = ar.activity_id " +
                        "WHERE ar.student_username = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                String registrationStatus = rs.getString("registration_status");
                Object[] row = {
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("time"),
                    rs.getString("location"),
                    rs.getString("status"),
                    "已签到".equals(registrationStatus) ? "已签到" : "签到"
                };
                tableModel.addRow(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载我的活动失败！");
        }
    }
    
    private void showApplyActivityDialog() {
        JDialog dialog = new JDialog(this, "申请活动", true);
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);
        JPanel panel = new JPanel(new GridLayout(5, 2, 5, 5));
        panel.add(new JLabel("活动名称："));
        JTextField nameField = new JTextField();
        panel.add(nameField);
        panel.add(new JLabel("活动时间（格式：YYYY-MM-DD HH:mm）："));
        JTextField timeField = new JTextField();
        panel.add(timeField);
        panel.add(new JLabel("活动地点："));
        JTextField locationField = new JTextField();
        panel.add(locationField);
        JButton submitBtn = new JButton("提交申请");
        submitBtn.addActionListener(e -> {
            String name = nameField.getText().trim();
            String time = timeField.getText().trim();
            String location = locationField.getText().trim();
            if (name.isEmpty() || time.isEmpty() || location.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "请填写完整信息！");
                return;
            }
            if (!time.matches("\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}")) {
                JOptionPane.showMessageDialog(dialog, "请按格式填写活动时间：YYYY-MM-DD HH:mm");
                return;
            }
            applyNewActivity(name, time, location);
            dialog.dispose();
        });
        panel.add(submitBtn);
        dialog.add(panel);
        dialog.setVisible(true);
    }
    
    private void applyNewActivity(String name, String time, String location) {
        try (Connection conn = DBUtil.getConnection()) {
            String sql = "INSERT INTO activities (name, time, location, status, creator) VALUES (?, ?, ?, '待审核', ?)";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, name);
            pstmt.setString(2, time);
            pstmt.setString(3, location);
            pstmt.setString(4, username);
            
            if (pstmt.executeUpdate() > 0) {
                JOptionPane.showMessageDialog(this, "活动申请提交成功，等待审核！");
                refreshActivityList();
            } else {
                JOptionPane.showMessageDialog(this, "活动申请提交失败！");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "活动申请提交失败！");
        }
    }
    
    private void showCreditApplyDialog() {
        JDialog dialog = new JDialog(this, "学分申请", true);
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);
        JPanel panel = new JPanel(new GridLayout(5, 2, 5, 5));
        panel.add(new JLabel("证书名称："));
        JTextField certificateField = new JTextField();
        panel.add(certificateField);
        panel.add(new JLabel("获奖级别："));
        JComboBox<String> levelCombo = new JComboBox<>(new String[]{"校级", "市级", "省级", "国家级"});
        panel.add(levelCombo);
        panel.add(new JLabel("获奖时间（格式：YYYY-MM-DD）："));
        JTextField timeField = new JTextField();
        panel.add(timeField);
        JButton submitBtn = new JButton("提交申请");
        submitBtn.addActionListener(e -> {
            String cert = certificateField.getText().trim();
            String awardTime = timeField.getText().trim();
            if (cert.isEmpty() || awardTime.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "请填写完整信息！");
                return;
            }
            if (!awardTime.matches("\\d{4}-\\d{2}-\\d{2}")) {
                JOptionPane.showMessageDialog(dialog, "请按格式填写获奖时间：YYYY-MM-DD");
                return;
            }
            applyCreditApplication(
                cert,
                (String) levelCombo.getSelectedItem(),
                awardTime
            );
            dialog.dispose();
        });
        panel.add(submitBtn);
        dialog.add(panel);
        dialog.setVisible(true);
    }
    
    private void applyCreditApplication(String certificateName, String awardLevel, String awardTime) {
        try (Connection conn = DBUtil.getConnection()) {
            String sql = "INSERT INTO credit_applications (student_username, certificate_name, award_level, award_time, status) " +
                        "VALUES (?, ?, ?, ?, '待审核')";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, username);
            pstmt.setString(2, certificateName);
            pstmt.setString(3, awardLevel);
            pstmt.setString(4, awardTime);
            
            if (pstmt.executeUpdate() > 0) {
                JOptionPane.showMessageDialog(this, "学分申请提交成功，等待审核！");
            } else {
                JOptionPane.showMessageDialog(this, "学分申请提交失败！");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "学分申请提交失败！");
        }
    }
    
    private void registerActivity(int activityId) {
        try (Connection conn = DBUtil.getConnection()) {
            // 检查是否已经报名
            String checkSql = "SELECT * FROM activity_registrations WHERE activity_id = ? AND student_username = ?";
            PreparedStatement checkStmt = conn.prepareStatement(checkSql);
            checkStmt.setInt(1, activityId);
            checkStmt.setString(2, username);
            if (checkStmt.executeQuery().next()) {
                JOptionPane.showMessageDialog(this, "您已经报名过这个活动了！");
                return;
            }
            
            // 报名活动
            String sql = "INSERT INTO activity_registrations (activity_id, student_username, status) VALUES (?, ?, '已报名')";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, activityId);
            pstmt.setString(2, username);
            
            if (pstmt.executeUpdate() > 0) {
                JOptionPane.showMessageDialog(this, "报名成功！");
                refreshActivityList();
            } else {
                JOptionPane.showMessageDialog(this, "报名失败！");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "报名失败！");
        }
    }
    
    private void checkInActivity(int activityId) {
        try (Connection conn = DBUtil.getConnection()) {
            String sql = "UPDATE activity_registrations SET status = '已签到' WHERE activity_id = ? AND student_username = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, activityId);
            pstmt.setString(2, username);
            
            if (pstmt.executeUpdate() > 0) {
                // 添加学时记录
                addActivityCredit(activityId);
                JOptionPane.showMessageDialog(this, "签到成功！");
                showMyActivities();
            } else {
                JOptionPane.showMessageDialog(this, "签到失败！");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "签到失败！");
        }
    }
    
    private void addActivityCredit(int activityId) {
        try (Connection conn = DBUtil.getConnection()) {
            String sql = "INSERT INTO activity_credits (username, activity_id, credit_hours) VALUES (?, ?, 2.0)";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, username);
            pstmt.setInt(2, activityId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void showRankingList() {
        try (Connection conn = DBUtil.getConnection()) {
            String sql = "SELECT u.username, s.name, SUM(ac.credit_hours) as total_hours " +
                        "FROM activity_credits ac " +
                        "JOIN users u ON ac.username = u.username " +
                        "JOIN students s ON u.username = s.username " +
                        "GROUP BY u.username, s.name " +
                        "ORDER BY total_hours DESC LIMIT 10";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            
            StringBuilder sb = new StringBuilder("学时排行榜：\n\n");
            int rank = 1;
            while (rs.next()) {
                sb.append(rank++).append(". ")
                  .append(rs.getString("name"))
                  .append("(").append(rs.getString("username")).append(")")
                  .append(" - ")
                  .append(rs.getDouble("total_hours"))
                  .append("学时\n");
            }
            
            JOptionPane.showMessageDialog(this, sb.toString());
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "获取排行榜失败！");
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
                dialog.setSize(400, 300);
                dialog.setLocationRelativeTo(this);
                
                JPanel panel = new JPanel(new GridLayout(6, 2, 5, 5));
                panel.add(new JLabel("活动名称："));
                panel.add(new JLabel(rs.getString("name")));
                panel.add(new JLabel("活动时间："));
                panel.add(new JLabel(rs.getString("time")));
                panel.add(new JLabel("活动地点："));
                panel.add(new JLabel(rs.getString("location")));
                panel.add(new JLabel("创建者："));
                panel.add(new JLabel(rs.getString("creator")));
                panel.add(new JLabel("报名人数："));
                panel.add(new JLabel(String.valueOf(rs.getInt("registered_count"))));
                panel.add(new JLabel("状态："));
                panel.add(new JLabel(rs.getString("status")));
                
                dialog.add(panel);
                dialog.setVisible(true);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "获取活动详情失败！");
        }
    }

    private void searchActivities(String keyword, String filter) {
        tableModel.setRowCount(0);
        try (Connection conn = DBUtil.getConnection()) {
            StringBuilder sql = new StringBuilder(
                "SELECT a.*, ar.status as registration_status " +
                "FROM activities a " +
                "LEFT JOIN activity_registrations ar ON a.id = ar.activity_id " +
                "AND ar.student_username = ? " +
                "WHERE a.status = '已审核' "
            );
            
            if (!keyword.isEmpty()) {
                sql.append("AND (a.name LIKE ? OR a.location LIKE ?) ");
            }
            
            switch (filter) {
                case "待报名":
                    sql.append("AND ar.id IS NULL ");
                    break;
                case "已报名":
                    sql.append("AND ar.status = '已报名' ");
                    break;
                case "已签到":
                    sql.append("AND ar.status = '已签到' ");
                    break;
            }
            
            PreparedStatement pstmt = conn.prepareStatement(sql.toString());
            int paramIndex = 1;
            pstmt.setString(paramIndex++, username);
            if (!keyword.isEmpty()) {
                pstmt.setString(paramIndex++, "%" + keyword + "%");
                pstmt.setString(paramIndex++, "%" + keyword + "%");
            }
            
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                String registrationStatus = rs.getString("registration_status");
                String operation = registrationStatus == null ? "报名" :
                                 "已报名".equals(registrationStatus) ? "签到" : "已完成";
                
                Object[] row = {
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("time"),
                    rs.getString("location"),
                    rs.getString("status"),
                    operation
                };
                tableModel.addRow(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "搜索活动失败！");
        }
    }
} 