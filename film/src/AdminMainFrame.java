import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableCellEditor;
import javax.swing.table.DefaultTableModel;
import java.awt.geom.RoundRectangle2D;

public class AdminMainFrame extends JFrame {
    private User currentUser;
    private JPanel contentPanel;
    private Color primaryColor = new Color(60, 141, 188);  // 主色调
    private Color secondaryColor = new Color(238, 238, 238);  // 次要色调
    private Color accentColor = new Color(0, 166, 90);  // 强调色
    private Font mainFont = new Font("微软雅黑", Font.PLAIN, 14);  // 主要字体
    private Font titleFont = new Font("微软雅黑", Font.BOLD, 16);  // 标题字体

    public AdminMainFrame(User user) {
        this.currentUser = user;
        
        // 设置全局样式
        setupGlobalStyle();
        
        // 设置窗口
        setTitle("电影订票系统 - 系统管理员界面");
        setSize(1200, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        // 创建主面板
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        // 创建左侧菜单面板
        JPanel menuPanel = createMenuPanel();
        mainPanel.add(menuPanel, BorderLayout.WEST);
        
        // 创建内容面板
        contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(Color.WHITE);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        showWelcomePanel(); // 默认显示欢迎界面
        mainPanel.add(contentPanel, BorderLayout.CENTER);

        add(mainPanel);
    }

    private void setupGlobalStyle() {
        try {
            // 尝试设置Nimbus外观
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
            
            // 设置全局字体
            UIManager.put("Button.font", mainFont);
            UIManager.put("Label.font", mainFont);
            UIManager.put("TextField.font", mainFont);
            UIManager.put("Table.font", mainFont);
            UIManager.put("TableHeader.font", titleFont);
            UIManager.put("ComboBox.font", mainFont);
            
            // 设置全局颜色
            UIManager.put("Table.selectionBackground", primaryColor);
            UIManager.put("Table.selectionForeground", Color.WHITE);
            UIManager.put("TextField.background", Color.WHITE);
            UIManager.put("TextField.border", BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(secondaryColor),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)));
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private JPanel createMenuPanel() {
        JPanel menuPanel = new JPanel();
        menuPanel.setLayout(new BoxLayout(menuPanel, BoxLayout.Y_AXIS));
        menuPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 0, 1, secondaryColor),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        menuPanel.setBackground(Color.WHITE);
        menuPanel.setPreferredSize(new Dimension(200, getHeight()));

        // 创建菜单按钮
        addStyledMenuButton(menuPanel, "用户管理", this::showUserManagement);
        addStyledMenuButton(menuPanel, "影院管理员管理", this::showCinemaAdminManagement);
        addStyledMenuButton(menuPanel, "影片管理", this::showMovieManagement);
        addStyledMenuButton(menuPanel, "影厅管理", this::showHallManagement);
        addStyledMenuButton(menuPanel, "价格管理", this::showPriceManagement);
        addStyledMenuButton(menuPanel, "账单管理", this::showBillManagement);
        
        menuPanel.add(Box.createVerticalGlue());  // 添加弹性空间
        
        // 退出按钮使用不同的样式
        JButton logoutButton = createStyledButton("退出登录", new Color(221, 75, 57));
        logoutButton.addActionListener(e -> logout());
        logoutButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        menuPanel.add(logoutButton);

        return menuPanel;
    }

    private void addStyledMenuButton(JPanel panel, String text, Runnable action) {
        JButton button = createStyledButton(text, primaryColor);
        button.setMaximumSize(new Dimension(180, 40));
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.addActionListener(e -> action.run());
        panel.add(button);
        panel.add(Box.createVerticalStrut(10));
    }

    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isPressed()) {
                    g2.setColor(bgColor.darker());
                } else if (getModel().isRollover()) {
                    g2.setColor(bgColor.brighter());
                } else {
                    g2.setColor(bgColor);
                }
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 10, 10));
                g2.dispose();

                super.paintComponent(g);
            }
        };
        
        button.setFont(mainFont);
        button.setForeground(Color.WHITE);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(160, 35));
        
        return button;
    }

    private void showWelcomePanel() {
        contentPanel.removeAll();
        JPanel welcomePanel = new JPanel(new GridBagLayout());
        welcomePanel.setBackground(Color.WHITE);
        
        JLabel iconLabel = new JLabel("🎬");  // 使用Emoji作为图标
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 72));
        
        JLabel welcomeLabel = new JLabel("欢迎使用电影订票管理系统", SwingConstants.CENTER);
        welcomeLabel.setFont(new Font("微软雅黑", Font.BOLD, 28));
        welcomeLabel.setForeground(primaryColor);
        
        JLabel subtitleLabel = new JLabel("请从左侧菜单选择要进行的操作", SwingConstants.CENTER);
        subtitleLabel.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        subtitleLabel.setForeground(Color.GRAY);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(10, 0, 10, 0);

        welcomePanel.add(iconLabel, gbc);
        welcomePanel.add(welcomeLabel, gbc);
        welcomePanel.add(subtitleLabel, gbc);

        contentPanel.add(welcomePanel, BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void showUserManagement() {
        contentPanel.removeAll();
        
        // 创建用户列表面板
        JPanel userListPanel = new JPanel(new BorderLayout());
        
        // 创建工具栏
        JPanel toolBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addButton = new JButton("添加用户");
        JButton refreshButton = new JButton("刷新");
        toolBar.add(addButton);
        toolBar.add(refreshButton);
        
        // 创建表格
        String[] columnNames = {"ID", "用户名", "昵称", "手机", "邮箱", "角色", "会员状态", "会员到期时间", "操作"};
        JTable userTable = new JTable();
        JScrollPane scrollPane = new JScrollPane(userTable);
        
        userListPanel.add(toolBar, BorderLayout.NORTH);
        userListPanel.add(scrollPane, BorderLayout.CENTER);
        
        // 加载用户数据
        loadUserData(userTable);
        
        // 添加事件监听
        addButton.addActionListener(e -> showAddUserDialog());
        refreshButton.addActionListener(e -> loadUserData(userTable));
        
        contentPanel.add(userListPanel);
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void loadUserData(JTable table) {
        try (Connection conn = DBUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM user WHERE role != 'admin' ORDER BY id")) {
            
            // 使用 DefaultTableModel 来存储数据
            DefaultTableModel model = new DefaultTableModel() {
                @Override
                public boolean isCellEditable(int row, int column) {
                    // 只允许操作列可编辑
                    return column == 8;
                }
            };
            
            // 设置列名
            model.setColumnIdentifiers(new String[]{"ID", "用户名", "昵称", "手机", "邮箱", "角色", "会员状态", "会员到期时间", "操作"});
            
            // 添加数据行
            while (rs.next()) {
                String vipStatus = rs.getBoolean("is_vip") ? "是" : "否";
                Timestamp vipExpireAt = rs.getTimestamp("vip_expire_at");
                String expireTime = vipExpireAt != null ? new java.text.SimpleDateFormat("yyyy-MM-dd").format(vipExpireAt) : "-";
                
                model.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("username"),
                    rs.getString("nickname"),
                    rs.getString("phone"),
                    rs.getString("email"),
                    rs.getString("role"),
                    vipStatus,
                    expireTime,
                    "编辑"
                });
            }
            
            table.setModel(model);
            // 设置操作列的渲染器和编辑器
            table.getColumnModel().getColumn(8).setCellRenderer(new ButtonRenderer());
            table.getColumnModel().getColumn(8).setCellEditor(new ButtonEditor(new JCheckBox()));
            // 增大操作列宽度
            table.getColumnModel().getColumn(8).setPreferredWidth(80);
            // 设置表格的选择模式
            table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "加载用户数据失败：" + ex.getMessage());
            ex.printStackTrace();
        }
    }

    // 按钮渲染器
    class ButtonRenderer extends JButton implements TableCellRenderer {
        public ButtonRenderer() {
            setOpaque(true);
            setBackground(primaryColor);
            setForeground(Color.WHITE);
            setBorderPainted(false);
            setFocusPainted(false);
            setFont(mainFont);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            setText(value.toString());
            return this;
        }
    }

    // 按钮编辑器
    class ButtonEditor extends DefaultCellEditor {
        protected JButton button;
        private boolean isPushed;
        private int currentRow;
        private JTable table;
        private boolean showMenuRequested = false;

        public ButtonEditor(JCheckBox checkBox) {
            super(checkBox);
            button = new JButton();
            button.setOpaque(true);
            button.setBackground(new Color(255, 255, 255));
            button.setForeground(Color.BLACK);
            button.addActionListener(e -> fireEditingStopped());
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value,
                boolean isSelected, int row, int column) {
            this.table = table;
            this.currentRow = row;
            button.setText("编辑");
            showMenuRequested = false;
            return button;
        }

        @Override
        public Object getCellEditorValue() {
            if (!showMenuRequested) {
                showMenuRequested = true;
                SwingUtilities.invokeLater(() -> showOperationMenu());
            }
            return "编辑";
        }

        private void showOperationMenu() {
            JPopupMenu menu = new JPopupMenu();
            JMenuItem editItem = new JMenuItem("编辑信息");
            JMenuItem deleteItem = new JMenuItem("删除用户");
            JMenuItem vipItem = new JMenuItem(table.getValueAt(currentRow, 6).equals("是") ? "取消会员" : "设为会员");

            editItem.addActionListener(e -> showEditUserDialog(
                (int)table.getValueAt(currentRow, 0),  // id
                (String)table.getValueAt(currentRow, 1),  // username
                (String)table.getValueAt(currentRow, 2),  // nickname
                (String)table.getValueAt(currentRow, 3),  // phone
                (String)table.getValueAt(currentRow, 4),  // email
                (String)table.getValueAt(currentRow, 5)   // role
            ));

            deleteItem.addActionListener(e -> {
                int confirm = JOptionPane.showConfirmDialog(
                    null,
                    "确定要删除该用户吗？",
                    "确认删除",
                    JOptionPane.YES_NO_OPTION
                );
                if (confirm == JOptionPane.YES_OPTION) {
                    deleteUser((int)table.getValueAt(currentRow, 0));
                }
            });

            vipItem.addActionListener(e -> {
                boolean currentVipStatus = table.getValueAt(currentRow, 6).equals("是");
                if (currentVipStatus) {
                    cancelVip((int)table.getValueAt(currentRow, 0));
                } else {
                    showSetVipDialog((int)table.getValueAt(currentRow, 0));
                }
            });

            menu.add(editItem);
            menu.add(deleteItem);
            menu.add(vipItem);

            // 用 table 作为 anchor，定位到当前单元格
            Rectangle rect = table.getCellRect(currentRow, 8, true);
            menu.show(table, rect.x, rect.y + rect.height);
        }

        @Override
        public boolean stopCellEditing() {
            isPushed = false;
            return super.stopCellEditing();
        }
    }

    private void showEditUserDialog(int id, String username, String nickname, String phone, String email, String role) {
        JDialog dialog = new JDialog(this, "编辑用户", true);
        dialog.setSize(300, 400);
        dialog.setLocationRelativeTo(this);
        
        JPanel panel = new JPanel(new GridLayout(6, 2, 5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // 添加表单组件
        JTextField nicknameField = new JTextField(nickname);
        JTextField phoneField = new JTextField(phone);
        JTextField emailField = new JTextField(email);
        JComboBox<String> roleBox = new JComboBox<>(new String[]{"user", "vip"});
        roleBox.setSelectedItem(role);
        
        panel.add(new JLabel("用户名："));
        panel.add(new JLabel(username));  // 用户名不可修改
        panel.add(new JLabel("昵称："));
        panel.add(nicknameField);
        panel.add(new JLabel("手机："));
        panel.add(phoneField);
        panel.add(new JLabel("邮箱："));
        panel.add(emailField);
        panel.add(new JLabel("角色："));
        panel.add(roleBox);
        
        JButton saveButton = new JButton("保存");
        saveButton.addActionListener(e -> {
            try {
                updateUser(id, nicknameField.getText(), phoneField.getText(), 
                          emailField.getText(), (String)roleBox.getSelectedItem());
                dialog.dispose();
                loadUserData((JTable)((JScrollPane)((JPanel)contentPanel.getComponent(0)).getComponent(1)).getViewport().getView());
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(dialog, "更新用户失败：" + ex.getMessage());
            }
        });
        
        panel.add(saveButton);
        
        dialog.add(panel);
        dialog.setVisible(true);
    }

    private void updateUser(int id, String nickname, String phone, String email, String role) throws SQLException {
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                "UPDATE user SET nickname = ?, phone = ?, email = ?, role = ? WHERE id = ?")) {
            
            pstmt.setString(1, nickname);
            pstmt.setString(2, phone);
            pstmt.setString(3, email);
            pstmt.setString(4, role);
            pstmt.setInt(5, id);
            
            int result = pstmt.executeUpdate();
            if (result > 0) {
                JOptionPane.showMessageDialog(this, "更新用户成功！");
            } else {
                throw new SQLException("更新用户失败");
            }
        }
        loadUserData((JTable)((JScrollPane)((JPanel)contentPanel.getComponent(0)).getComponent(1)).getViewport().getView());
    }

    private void deleteUser(int id) {
        try (Connection conn = DBUtil.getConnection()) {
            conn.setAutoCommit(false);
            try {
                // 删除用户相关的所有数据
                // 删除评论
                try (PreparedStatement pstmt = conn.prepareStatement("DELETE FROM comment WHERE user_id = ?")) {
                    pstmt.setInt(1, id);
                    pstmt.executeUpdate();
                }
                
                // 删除收藏
                try (PreparedStatement pstmt = conn.prepareStatement("DELETE FROM favorite WHERE user_id = ?")) {
                    pstmt.setInt(1, id);
                    pstmt.executeUpdate();
                }
                
                // 删除账单
                try (PreparedStatement pstmt = conn.prepareStatement("DELETE FROM bill WHERE user_id = ?")) {
                    pstmt.setInt(1, id);
                    pstmt.executeUpdate();
                }
                
                // 删除影票
                try (PreparedStatement pstmt = conn.prepareStatement("DELETE FROM ticket WHERE user_id = ?")) {
                    pstmt.setInt(1, id);
                    pstmt.executeUpdate();
                }
                
                // 删除订单
                try (PreparedStatement pstmt = conn.prepareStatement("DELETE FROM `order` WHERE user_id = ?")) {
                    pstmt.setInt(1, id);
                    pstmt.executeUpdate();
                }
                
                // 最后删除用户
                try (PreparedStatement pstmt = conn.prepareStatement("DELETE FROM user WHERE id = ?")) {
                    pstmt.setInt(1, id);
                    pstmt.executeUpdate();
                }
                
                conn.commit();
                JOptionPane.showMessageDialog(this, "删除用户成功！");
                loadUserData((JTable)((JScrollPane)((JPanel)contentPanel.getComponent(0)).getComponent(1)).getViewport().getView());
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "删除用户失败：" + ex.getMessage());
            ex.printStackTrace();
        }
    }

    private void showSetVipDialog(int userId) {
        JDialog dialog = new JDialog(this, "设置会员", true);
        dialog.setSize(300, 200);
        dialog.setLocationRelativeTo(this);
        
        JPanel panel = new JPanel(new GridLayout(3, 2, 5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // 添加会员有效期选择
        JSpinner monthSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 12, 1));
        panel.add(new JLabel("会员时长（月）："));
        panel.add(monthSpinner);
        
        JButton confirmButton = new JButton("确认");
        confirmButton.addActionListener(e -> {
            try {
                setVip(userId, (int)monthSpinner.getValue());
                dialog.dispose();
                loadUserData((JTable)((JScrollPane)((JPanel)contentPanel.getComponent(0)).getComponent(1)).getViewport().getView());
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(dialog, "设置会员失败：" + ex.getMessage());
            }
        });
        
        panel.add(confirmButton);
        
        dialog.add(panel);
        dialog.setVisible(true);
    }

    private void setVip(int userId, int months) throws SQLException {
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                "UPDATE user SET is_vip = TRUE, role = 'vip', " +
                "vip_expire_at = DATE_ADD(COALESCE(vip_expire_at, NOW()), INTERVAL ? MONTH) " +
                "WHERE id = ?")) {
            
            pstmt.setInt(1, months);
            pstmt.setInt(2, userId);
            
            int result = pstmt.executeUpdate();
            if (result > 0) {
                JOptionPane.showMessageDialog(this, "设置会员成功！");
            } else {
                throw new SQLException("设置会员失败");
            }
        }
        loadUserData((JTable)((JScrollPane)((JPanel)contentPanel.getComponent(0)).getComponent(1)).getViewport().getView());
    }

    private void cancelVip(int userId) {
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                "UPDATE user SET is_vip = FALSE, role = 'user', vip_expire_at = NULL WHERE id = ?")) {
            
            pstmt.setInt(1, userId);
            
            int result = pstmt.executeUpdate();
            if (result > 0) {
                JOptionPane.showMessageDialog(this, "取消会员成功！");
                loadUserData((JTable)((JScrollPane)((JPanel)contentPanel.getComponent(0)).getComponent(1)).getViewport().getView());
            } else {
                throw new SQLException("取消会员失败");
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "取消会员失败：" + ex.getMessage());
            ex.printStackTrace();
        }
    }

    private void showAddUserDialog() {
        JDialog dialog = new JDialog(this, "添加用户", true);
        dialog.setSize(300, 400);
        dialog.setLocationRelativeTo(this);
        
        JPanel panel = new JPanel(new GridLayout(7, 2, 5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // 添加表单组件
        JTextField usernameField = new JTextField();
        JPasswordField passwordField = new JPasswordField();
        JTextField nicknameField = new JTextField();
        JTextField phoneField = new JTextField();
        JTextField emailField = new JTextField();
        JComboBox<String> roleBox = new JComboBox<>(new String[]{"user", "vip", "cinema_admin"});
        
        panel.add(new JLabel("用户名："));
        panel.add(usernameField);
        panel.add(new JLabel("密码："));
        panel.add(passwordField);
        panel.add(new JLabel("昵称："));
        panel.add(nicknameField);
        panel.add(new JLabel("手机："));
        panel.add(phoneField);
        panel.add(new JLabel("邮箱："));
        panel.add(emailField);
        panel.add(new JLabel("角色："));
        panel.add(roleBox);
        
        JButton saveButton = new JButton("保存");
        saveButton.addActionListener(e -> {
            try {
                addUser(
                    usernameField.getText(),
                    new String(passwordField.getPassword()),
                    nicknameField.getText(),
                    phoneField.getText(),
                    emailField.getText(),
                    (String) roleBox.getSelectedItem()
                );
                dialog.dispose();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(dialog, "添加用户失败：" + ex.getMessage());
            }
        });
        
        panel.add(saveButton);
        
        dialog.add(panel);
        dialog.setVisible(true);
    }

    private void addUser(String username, String password, String nickname, 
                        String phone, String email, String role) throws SQLException {
        if (username.isEmpty() || password.isEmpty()) {
            throw new SQLException("用户名和密码不能为空");
        }
        
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                "INSERT INTO user (username, password, nickname, phone, email, role, is_vip) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)")) {
            
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            pstmt.setString(3, nickname);
            pstmt.setString(4, phone);
            pstmt.setString(5, email);
            pstmt.setString(6, role);
            pstmt.setBoolean(7, role.equals("vip"));
            
            int result = pstmt.executeUpdate();
            if (result > 0) {
                JOptionPane.showMessageDialog(this, "添加用户成功！");
            } else {
                throw new SQLException("添加用户失败");
            }
        }
    }

    private void showCinemaAdminManagement() {
        contentPanel.removeAll();

        // 创建影院列表面板
        JPanel cinemaListPanel = new JPanel(new BorderLayout());

        // 工具栏
        JPanel toolBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addButton = new JButton("添加影院");
        JButton refreshButton = new JButton("刷新");
        toolBar.add(addButton);
        toolBar.add(refreshButton);

        // 表格
        String[] columnNames = {"ID", "影院名称", "地址", "管理员用户名", "管理员昵称", "操作"};
        JTable cinemaTable = new JTable();
        JScrollPane scrollPane = new JScrollPane(cinemaTable);

        cinemaListPanel.add(toolBar, BorderLayout.NORTH);
        cinemaListPanel.add(scrollPane, BorderLayout.CENTER);

        // 加载数据
        loadCinemaAdminData(cinemaTable);

        // 事件
        addButton.addActionListener(e -> showAddCinemaDialog());
        refreshButton.addActionListener(e -> loadCinemaAdminData(cinemaTable));

        contentPanel.add(cinemaListPanel);
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void loadCinemaAdminData(JTable table) {
        try (Connection conn = DBUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(
                "SELECT c.id, c.name, c.address, a.username, a.name as nickname, a.id as admin_id " +
                "FROM cinema c LEFT JOIN admin a ON c.admin_id = a.id ORDER BY c.id")) {

            DefaultTableModel model = new DefaultTableModel() {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return column == 5;
                }
            };
            model.setColumnIdentifiers(new String[]{"ID", "影院名称", "地址", "管理员用户名", "管理员昵称", "操作"});

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("address"),
                    rs.getString("username"),
                    rs.getString("nickname"),
                    "编辑"
                });
            }
            table.setModel(model);
            table.getColumnModel().getColumn(5).setCellRenderer(new ButtonRenderer());
            table.getColumnModel().getColumn(5).setCellEditor(new CinemaButtonEditor(new JCheckBox()));
            table.getColumnModel().getColumn(5).setPreferredWidth(80);
            table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "加载影院数据失败：" + ex.getMessage());
            ex.printStackTrace();
        }
    }

    // 影院操作按钮编辑器
    class CinemaButtonEditor extends DefaultCellEditor {
        protected JButton button;
        private int currentRow;
        private JTable table;
        private boolean showMenuRequested = false;

        public CinemaButtonEditor(JCheckBox checkBox) {
            super(checkBox);
            button = new JButton();
            button.setOpaque(true);
            button.setBackground(new Color(255, 255, 255));
            button.setForeground(Color.BLACK);
            button.addActionListener(e -> fireEditingStopped());
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value,
                boolean isSelected, int row, int column) {
            this.table = table;
            this.currentRow = row;
            button.setText("编辑");
            showMenuRequested = false;
            return button;
        }

        @Override
        public Object getCellEditorValue() {
            if (!showMenuRequested) {
                showMenuRequested = true;
                SwingUtilities.invokeLater(() -> showOperationMenu());
            }
            return "编辑";
        }

        private void showOperationMenu() {
            JPopupMenu menu = new JPopupMenu();
            JMenuItem editItem = new JMenuItem("编辑影院/管理员");
            JMenuItem deleteItem = new JMenuItem("删除影院");

            int cinemaId = (int) table.getValueAt(currentRow, 0);
            String cinemaName = (String) table.getValueAt(currentRow, 1);
            String address = (String) table.getValueAt(currentRow, 2);
            String adminUsername = (String) table.getValueAt(currentRow, 3);
            String adminNickname = (String) table.getValueAt(currentRow, 4);

            editItem.addActionListener(e -> showEditCinemaDialog(cinemaId, cinemaName, address, adminUsername, adminNickname));
            deleteItem.addActionListener(e -> {
                int confirm = JOptionPane.showConfirmDialog(
                    null,
                    "确定要删除该影院吗？",
                    "确认删除",
                    JOptionPane.YES_NO_OPTION
                );
                if (confirm == JOptionPane.YES_OPTION) {
                    deleteCinema(cinemaId);
                }
            });

            menu.add(editItem);
            menu.add(deleteItem);
            Rectangle rect = table.getCellRect(currentRow, 5, true);
            menu.show(table, rect.x, rect.y + rect.height);
        }
    }

    private void showAddCinemaDialog() {
        JDialog dialog = new JDialog(this, "添加影院", true);
        dialog.setSize(400, 350);
        dialog.setLocationRelativeTo(this);
        JPanel panel = new JPanel(new GridLayout(6, 2, 5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTextField nameField = new JTextField();
        JTextField addressField = new JTextField();
        JComboBox<String> adminBox = new JComboBox<>();
        loadCinemaAdminsToComboBox(adminBox, null);
        JButton addAdminButton = new JButton("新建管理员");

        panel.add(new JLabel("影院名称："));
        panel.add(nameField);
        panel.add(new JLabel("地址："));
        panel.add(addressField);
        panel.add(new JLabel("分配管理员："));
        panel.add(adminBox);
        panel.add(new JLabel(""));
        panel.add(addAdminButton);

        JButton saveButton = new JButton("保存");
        saveButton.addActionListener(e -> {
            try {
                String name = nameField.getText().trim();
                String address = addressField.getText().trim();
                String adminUsername = (String) adminBox.getSelectedItem();
                if (name.isEmpty() || address.isEmpty() || adminUsername == null) {
                    JOptionPane.showMessageDialog(dialog, "请填写完整信息并选择管理员");
                    return;
                }
                int adminId = getAdminIdByUsername(adminUsername);
                addCinema(name, address, adminId);
                dialog.dispose();
                loadCinemaAdminData((JTable)((JScrollPane)((JPanel)contentPanel.getComponent(0)).getComponent(1)).getViewport().getView());
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(dialog, "添加影院失败：" + ex.getMessage());
            }
        });
        panel.add(saveButton);
        dialog.add(panel);
        dialog.setVisible(true);
    }

    private void showEditCinemaDialog(int cinemaId, String name, String address, String adminUsername, String adminNickname) {
        JDialog dialog = new JDialog(this, "编辑影院", true);
        dialog.setSize(400, 350);
        dialog.setLocationRelativeTo(this);
        JPanel panel = new JPanel(new GridLayout(6, 2, 5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTextField nameField = new JTextField(name);
        JTextField addressField = new JTextField(address);
        JComboBox<String> adminBox = new JComboBox<>();
        loadCinemaAdminsToComboBox(adminBox, adminUsername);
        JButton addAdminButton = new JButton("新建管理员");

        panel.add(new JLabel("影院名称："));
        panel.add(nameField);
        panel.add(new JLabel("地址："));
        panel.add(addressField);
        panel.add(new JLabel("分配管理员："));
        panel.add(adminBox);
        panel.add(new JLabel(""));
        panel.add(addAdminButton);

        JButton saveButton = new JButton("保存");
        saveButton.addActionListener(e -> {
            try {
                String newName = nameField.getText().trim();
                String newAddress = addressField.getText().trim();
                String newAdminUsername = (String) adminBox.getSelectedItem();
                if (newName.isEmpty() || newAddress.isEmpty() || newAdminUsername == null) {
                    JOptionPane.showMessageDialog(dialog, "请填写完整信息并选择管理员");
                    return;
                }
                int adminId = getAdminIdByUsername(newAdminUsername);
                updateCinema(cinemaId, newName, newAddress, adminId);
                dialog.dispose();
                loadCinemaAdminData((JTable)((JScrollPane)((JPanel)contentPanel.getComponent(0)).getComponent(1)).getViewport().getView());
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(dialog, "更新影院失败：" + ex.getMessage());
            }
        });
        panel.add(saveButton);
        dialog.add(panel);
        dialog.setVisible(true);
    }

    private void loadCinemaAdminsToComboBox(JComboBox<String> comboBox, String selectedUsername) {
        comboBox.removeAllItems();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement("SELECT username FROM admin WHERE role = 'cinema_admin'")) {
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                comboBox.addItem(rs.getString("username"));
            }
            if (selectedUsername != null) {
                comboBox.setSelectedItem(selectedUsername);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    private int getAdminIdByUsername(String username) throws SQLException {
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement("SELECT id FROM admin WHERE username = ?")) {
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("id");
            } else {
                throw new SQLException("未找到该管理员");
            }
        }
    }

    private void addCinema(String name, String address, int adminId) throws SQLException {
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                "INSERT INTO cinema (name, address, admin_id) VALUES (?, ?, ?)")) {
            pstmt.setString(1, name);
            pstmt.setString(2, address);
            pstmt.setInt(3, adminId);
            pstmt.executeUpdate();
        }
    }

    private void updateCinema(int cinemaId, String name, String address, int adminId) throws SQLException {
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                "UPDATE cinema SET name = ?, address = ?, admin_id = ? WHERE id = ?")) {
            pstmt.setString(1, name);
            pstmt.setString(2, address);
            pstmt.setInt(3, adminId);
            pstmt.setInt(4, cinemaId);
            pstmt.executeUpdate();
        }
    }

    private void deleteCinema(int cinemaId) {
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement("DELETE FROM cinema WHERE id = ?")) {
            pstmt.setInt(1, cinemaId);
            int result = pstmt.executeUpdate();
            if (result > 0) {
                JOptionPane.showMessageDialog(this, "删除影院成功！");
                loadCinemaAdminData((JTable)((JScrollPane)((JPanel)contentPanel.getComponent(0)).getComponent(1)).getViewport().getView());
            } else {
                JOptionPane.showMessageDialog(this, "删除影院失败！");
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "删除影院失败：" + ex.getMessage());
            ex.printStackTrace();
        }
    }

    private void showPriceManagement() {
        contentPanel.removeAll();
        JPanel panel = new JPanel(new BorderLayout());
        // 工具栏
        JPanel toolBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton refreshButton = new JButton("刷新");
        toolBar.add(refreshButton);
        panel.add(toolBar, BorderLayout.NORTH);

        // 表格
        String[] columnNames = {"电影ID", "电影名", "当前票价", "总售票量", "操作"};
        JTable priceTable = new JTable();
        JScrollPane scrollPane = new JScrollPane(priceTable);
        panel.add(scrollPane, BorderLayout.CENTER);
        loadPriceData(priceTable);
        refreshButton.addActionListener(e -> loadPriceData(priceTable));
        contentPanel.add(panel);
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void loadPriceData(JTable table) {
        try (Connection conn = DBUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(
                "SELECT m.id, m.name, s.price, " +
                "(SELECT COUNT(*) FROM ticket t WHERE t.schedule_id = s.id) as sold_count " +
                "FROM movie m JOIN schedule s ON m.id = s.movie_id ORDER BY m.id")) {
            DefaultTableModel model = new DefaultTableModel() {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return column == 4;
                }
            };
            model.setColumnIdentifiers(new String[]{"电影ID", "电影名", "当前票价", "总售票量", "操作"});
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getDouble("price"),
                    rs.getInt("sold_count"),
                    "调整"
                });
            }
            table.setModel(model);
            table.getColumnModel().getColumn(4).setCellRenderer(new ButtonRenderer());
            table.getColumnModel().getColumn(4).setCellEditor(new PriceButtonEditor(new JCheckBox()));
            table.getColumnModel().getColumn(4).setPreferredWidth(80);
            table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "加载价格数据失败：" + ex.getMessage());
            ex.printStackTrace();
        }
    }

    class PriceButtonEditor extends DefaultCellEditor {
        protected JButton button;
        private int currentRow;
        private JTable table;
        private boolean showMenuRequested = false;
        public PriceButtonEditor(JCheckBox checkBox) {
            super(checkBox);
            button = new JButton();
            button.setOpaque(true);
            button.setBackground(new Color(255, 255, 255));
            button.setForeground(Color.BLACK);
            button.addActionListener(e -> fireEditingStopped());
        }
        @Override
        public Component getTableCellEditorComponent(JTable table, Object value,
                boolean isSelected, int row, int column) {
            this.table = table;
            this.currentRow = row;
            button.setText("调整");
            showMenuRequested = false;
            return button;
        }
        @Override
        public Object getCellEditorValue() {
            if (!showMenuRequested) {
                showMenuRequested = true;
                SwingUtilities.invokeLater(() -> showPriceMenu());
            }
            return "调整";
        }
        private void showPriceMenu() {
            JPopupMenu menu = new JPopupMenu();
            JMenuItem incItem = new JMenuItem("涨价");
            JMenuItem decItem = new JMenuItem("降价");
            int movieId = (int) table.getValueAt(currentRow, 0);
            double price = (double) table.getValueAt(currentRow, 2);
            incItem.addActionListener(e -> adjustPrice(movieId, price, true));
            decItem.addActionListener(e -> adjustPrice(movieId, price, false));
            menu.add(incItem);
            menu.add(decItem);
            Rectangle rect = table.getCellRect(currentRow, 4, true);
            menu.show(table, rect.x, rect.y + rect.height);
        }
    }
    private void adjustPrice(int movieId, double oldPrice, boolean increase) {
        String msg = increase ? "请输入涨价金额（正数）：" : "请输入降价金额（正数）：";
        String input = JOptionPane.showInputDialog(this, msg);
        if (input == null) return;
        try {
            double delta = Double.parseDouble(input);
            if (delta <= 0) throw new NumberFormatException();
            double newPrice = increase ? oldPrice + delta : oldPrice - delta;
            if (newPrice < 0) {
                JOptionPane.showMessageDialog(this, "票价不能为负数！");
                return;
            }
            try (Connection conn = DBUtil.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement("UPDATE schedule SET price = ? WHERE movie_id = ?")) {
                pstmt.setDouble(1, newPrice);
                pstmt.setInt(2, movieId);
                pstmt.executeUpdate();
                JOptionPane.showMessageDialog(this, "调整成功！");
                loadPriceData((JTable)((JScrollPane)((JPanel)contentPanel.getComponent(0)).getComponent(1)).getViewport().getView());
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "请输入有效的正数！");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "数据库操作失败：" + ex.getMessage());
        }
    }

    private void showMovieManagement() {
        contentPanel.removeAll();
        JPanel panel = new JPanel(new BorderLayout());
        // 工具栏
        JPanel toolBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addButton = new JButton("添加影片");
        JButton refreshButton = new JButton("刷新");
        JTextField searchField = new JTextField(15);
        JButton searchButton = new JButton("查找");
        toolBar.add(addButton);
        toolBar.add(refreshButton);
        toolBar.add(new JLabel("影片名："));
        toolBar.add(searchField);
        toolBar.add(searchButton);
        panel.add(toolBar, BorderLayout.NORTH);
        // 表格
        String[] columnNames = {"ID", "名称", "类型", "导演", "时长", "上映日期", "操作"};
        JTable movieTable = new JTable();
        JScrollPane scrollPane = new JScrollPane(movieTable);
        panel.add(scrollPane, BorderLayout.CENTER);
        loadMovieData(movieTable, "");
        addButton.addActionListener(e -> showAddMovieDialog());
        refreshButton.addActionListener(e -> loadMovieData(movieTable, ""));
        searchButton.addActionListener(e -> loadMovieData(movieTable, searchField.getText().trim()));
        contentPanel.add(panel);
        contentPanel.revalidate();
        contentPanel.repaint();
    }
    private void loadMovieData(JTable table, String keyword) {
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                "SELECT * FROM movie WHERE name LIKE ? ORDER BY id DESC")) {
            pstmt.setString(1, "%" + keyword + "%");
            ResultSet rs = pstmt.executeQuery();
            DefaultTableModel model = new DefaultTableModel() {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return column == 6;
                }
            };
            model.setColumnIdentifiers(new String[]{"ID", "名称", "类型", "导演", "时长", "上映日期", "操作"});
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("type"),
                    rs.getString("director"),
                    rs.getInt("duration"),
                    rs.getDate("release_date"),
                    "编辑"
                });
            }
            table.setModel(model);
            table.getColumnModel().getColumn(6).setCellRenderer(new ButtonRenderer());
            table.getColumnModel().getColumn(6).setCellEditor(new MovieButtonEditor(new JCheckBox()));
            table.getColumnModel().getColumn(6).setPreferredWidth(80);
            table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "加载影片数据失败：" + ex.getMessage());
            ex.printStackTrace();
        }
    }
    class MovieButtonEditor extends DefaultCellEditor {
        protected JButton button;
        private int currentRow;
        private JTable table;
        private boolean showMenuRequested = false;
        public MovieButtonEditor(JCheckBox checkBox) {
            super(checkBox);
            button = new JButton();
            button.setOpaque(true);
            button.setBackground(new Color(255, 255, 255));
            button.setForeground(Color.BLACK);
            button.addActionListener(e -> fireEditingStopped());
        }
        @Override
        public Component getTableCellEditorComponent(JTable table, Object value,
                boolean isSelected, int row, int column) {
            this.table = table;
            this.currentRow = row;
            button.setText("编辑");
            showMenuRequested = false;
            return button;
        }
        @Override
        public Object getCellEditorValue() {
            if (!showMenuRequested) {
                showMenuRequested = true;
                SwingUtilities.invokeLater(() -> showMovieMenu());
            }
            return "编辑";
        }
        private void showMovieMenu() {
            JPopupMenu menu = new JPopupMenu();
            JMenuItem editItem = new JMenuItem("编辑影片");
            JMenuItem deleteItem = new JMenuItem("删除影片");
            int movieId = (int) table.getValueAt(currentRow, 0);
            String name = (String) table.getValueAt(currentRow, 1);
            String type = (String) table.getValueAt(currentRow, 2);
            String director = (String) table.getValueAt(currentRow, 3);
            int duration = (int) table.getValueAt(currentRow, 4);
            java.sql.Date releaseDate = (java.sql.Date) table.getValueAt(currentRow, 5);
            editItem.addActionListener(e -> showEditMovieDialog(movieId, name, type, director, duration, releaseDate));
            deleteItem.addActionListener(e -> {
                int confirm = JOptionPane.showConfirmDialog(
                    null,
                    "确定要删除该影片吗？",
                    "确认删除",
                    JOptionPane.YES_NO_OPTION
                );
                if (confirm == JOptionPane.YES_OPTION) {
                    deleteMovie(movieId);
                }
            });
            menu.add(editItem);
            menu.add(deleteItem);
            Rectangle rect = table.getCellRect(currentRow, 6, true);
            menu.show(table, rect.x, rect.y + rect.height);
        }
    }
    private void showAddMovieDialog() {
        JDialog dialog = new JDialog(this, "添加影片", true);
        dialog.setSize(400, 400);
        dialog.setLocationRelativeTo(this);
        JPanel panel = new JPanel(new GridLayout(7, 2, 5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JTextField nameField = new JTextField();
        JTextField typeField = new JTextField();
        JTextField directorField = new JTextField();
        JTextField durationField = new JTextField();
        JTextField releaseDateField = new JTextField();
        panel.add(new JLabel("名称："));
        panel.add(nameField);
        panel.add(new JLabel("类型："));
        panel.add(typeField);
        panel.add(new JLabel("导演："));
        panel.add(directorField);
        panel.add(new JLabel("时长(分钟)："));
        panel.add(durationField);
        panel.add(new JLabel("上映日期(yyyy-MM-dd)："));
        panel.add(releaseDateField);
        JButton saveButton = new JButton("保存");
        saveButton.addActionListener(e -> {
            try {
                String name = nameField.getText().trim();
                String type = typeField.getText().trim();
                String director = directorField.getText().trim();
                int duration = Integer.parseInt(durationField.getText().trim());
                String releaseDate = releaseDateField.getText().trim();
                addMovie(name, type, director, duration, releaseDate);
                dialog.dispose();
                loadMovieData((JTable)((JScrollPane)((JPanel)contentPanel.getComponent(0)).getComponent(1)).getViewport().getView(), "");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "添加影片失败：" + ex.getMessage());
            }
        });
        panel.add(saveButton);
        dialog.add(panel);
        dialog.setVisible(true);
    }
    private void showEditMovieDialog(int movieId, String name, String type, String director, int duration, java.sql.Date releaseDate) {
        JDialog dialog = new JDialog(this, "编辑影片", true);
        dialog.setSize(400, 400);
        dialog.setLocationRelativeTo(this);
        JPanel panel = new JPanel(new GridLayout(7, 2, 5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JTextField nameField = new JTextField(name);
        JTextField typeField = new JTextField(type);
        JTextField directorField = new JTextField(director);
        JTextField durationField = new JTextField(String.valueOf(duration));
        JTextField releaseDateField = new JTextField(releaseDate.toString());
        panel.add(new JLabel("名称："));
        panel.add(nameField);
        panel.add(new JLabel("类型："));
        panel.add(typeField);
        panel.add(new JLabel("导演："));
        panel.add(directorField);
        panel.add(new JLabel("时长(分钟)："));
        panel.add(durationField);
        panel.add(new JLabel("上映日期(yyyy-MM-dd)："));
        panel.add(releaseDateField);
        JButton saveButton = new JButton("保存");
        saveButton.addActionListener(e -> {
            try {
                String newName = nameField.getText().trim();
                String newType = typeField.getText().trim();
                String newDirector = directorField.getText().trim();
                int newDuration = Integer.parseInt(durationField.getText().trim());
                String newReleaseDate = releaseDateField.getText().trim();
                updateMovie(movieId, newName, newType, newDirector, newDuration, newReleaseDate);
                dialog.dispose();
                loadMovieData((JTable)((JScrollPane)((JPanel)contentPanel.getComponent(0)).getComponent(1)).getViewport().getView(), "");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "编辑影片失败：" + ex.getMessage());
            }
        });
        panel.add(saveButton);
        dialog.add(panel);
        dialog.setVisible(true);
    }
    private void addMovie(String name, String type, String director, int duration, String releaseDate) throws SQLException {
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                "INSERT INTO movie (name, type, director, duration, release_date) VALUES (?, ?, ?, ?, ?)");) {
            pstmt.setString(1, name);
            pstmt.setString(2, type);
            pstmt.setString(3, director);
            pstmt.setInt(4, duration);
            pstmt.setDate(5, java.sql.Date.valueOf(releaseDate));
            pstmt.executeUpdate();
        }
    }
    private void updateMovie(int movieId, String name, String type, String director, int duration, String releaseDate) throws SQLException {
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                "UPDATE movie SET name = ?, type = ?, director = ?, duration = ?, release_date = ? WHERE id = ?")) {
            pstmt.setString(1, name);
            pstmt.setString(2, type);
            pstmt.setString(3, director);
            pstmt.setInt(4, duration);
            pstmt.setDate(5, java.sql.Date.valueOf(releaseDate));
            pstmt.setInt(6, movieId);
            pstmt.executeUpdate();
        }
    }
    private void deleteMovie(int movieId) {
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement("DELETE FROM movie WHERE id = ?")) {
            pstmt.setInt(1, movieId);
            int result = pstmt.executeUpdate();
            if (result > 0) {
                JOptionPane.showMessageDialog(this, "删除影片成功！");
                loadMovieData((JTable)((JScrollPane)((JPanel)contentPanel.getComponent(0)).getComponent(1)).getViewport().getView(), "");
            } else {
                JOptionPane.showMessageDialog(this, "删除影片失败！");
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "删除影片失败：" + ex.getMessage());
            ex.printStackTrace();
        }
    }

    private void showHallManagement() {
        contentPanel.removeAll();
        JPanel panel = new JPanel(new BorderLayout());
        // 工具栏
        JPanel toolBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addButton = new JButton("添加影厅");
        JButton refreshButton = new JButton("刷新");
        toolBar.add(addButton);
        toolBar.add(refreshButton);
        panel.add(toolBar, BorderLayout.NORTH);
        // 表格
        String[] columnNames = {"ID", "影厅名称", "所属影院", "座位表", "当前电影", "场次时间", "票价", "操作"};
        JTable hallTable = new JTable();
        JScrollPane scrollPane = new JScrollPane(hallTable);
        panel.add(scrollPane, BorderLayout.CENTER);
        loadHallData(hallTable);
        addButton.addActionListener(e -> showAddHallDialog());
        refreshButton.addActionListener(e -> loadHallData(hallTable));
        contentPanel.add(panel);
        contentPanel.revalidate();
        contentPanel.repaint();
    }
    private void loadHallData(JTable table) {
        try (Connection conn = DBUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(
                "SELECT h.id, h.name, c.name as cinema_name, h.seat_map, " +
                "m.name as movie_name, s.start_time, s.price, s.id as schedule_id " +
                "FROM hall h JOIN cinema c ON h.cinema_id = c.id " +
                "LEFT JOIN schedule s ON h.id = s.hall_id AND s.start_time = (SELECT MAX(start_time) FROM schedule WHERE hall_id = h.id) " +
                "LEFT JOIN movie m ON s.movie_id = m.id ORDER BY h.id")) {
            DefaultTableModel model = new DefaultTableModel() {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return column == 7;
                }
            };
            model.setColumnIdentifiers(new String[]{"ID", "影厅名称", "所属影院", "座位表", "当前电影", "场次时间", "票价", "操作"});
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("cinema_name"),
                    rs.getString("seat_map"),
                    rs.getString("movie_name"),
                    rs.getTimestamp("start_time"),
                    rs.getObject("price"),
                    "编辑"
                });
            }
            table.setModel(model);
            table.getColumnModel().getColumn(7).setCellRenderer(new ButtonRenderer());
            table.getColumnModel().getColumn(7).setCellEditor(new HallButtonEditor(new JCheckBox()));
            table.getColumnModel().getColumn(7).setPreferredWidth(80);
            table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "加载影厅数据失败：" + ex.getMessage());
            ex.printStackTrace();
        }
    }
    class HallButtonEditor extends DefaultCellEditor {
        protected JButton button;
        private int currentRow;
        private JTable table;
        private boolean showMenuRequested = false;
        public HallButtonEditor(JCheckBox checkBox) {
            super(checkBox);
            button = new JButton();
            button.setOpaque(true);
            button.setBackground(new Color(255, 255, 255));
            button.setForeground(Color.BLACK);
            button.addActionListener(e -> fireEditingStopped());
        }
        @Override
        public Component getTableCellEditorComponent(JTable table, Object value,
                boolean isSelected, int row, int column) {
            this.table = table;
            this.currentRow = row;
            button.setText("编辑");
            showMenuRequested = false;
            return button;
        }
        @Override
        public Object getCellEditorValue() {
            if (!showMenuRequested) {
                showMenuRequested = true;
                SwingUtilities.invokeLater(() -> showHallMenu());
            }
            return "编辑";
        }
        private void showHallMenu() {
            JPopupMenu menu = new JPopupMenu();
            JMenuItem editItem = new JMenuItem("编辑影厅");
            JMenuItem deleteItem = new JMenuItem("删除影厅");
            JMenuItem changeMovieItem = new JMenuItem("更换当前电影");
            int hallId = (int) table.getValueAt(currentRow, 0);
            String hallName = (String) table.getValueAt(currentRow, 1);
            String seatMap = (String) table.getValueAt(currentRow, 3);
            editItem.addActionListener(e -> showEditHallDialog(hallId, hallName, seatMap));
            deleteItem.addActionListener(e -> {
                int confirm = JOptionPane.showConfirmDialog(
                    null,
                    "确定要删除该影厅吗？",
                    "确认删除",
                    JOptionPane.YES_NO_OPTION
                );
                if (confirm == JOptionPane.YES_OPTION) {
                    deleteHall(hallId);
                }
            });
            changeMovieItem.addActionListener(e -> showChangeMovieDialog(hallId));
            menu.add(editItem);
            menu.add(deleteItem);
            menu.add(changeMovieItem);
            Rectangle rect = table.getCellRect(currentRow, 7, true);
            menu.show(table, rect.x, rect.y + rect.height);
        }
    }
    private void showAddHallDialog() {
        JDialog dialog = new JDialog(this, "添加影厅", true);
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);
        JPanel panel = new JPanel(new GridLayout(5, 2, 5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JTextField nameField = new JTextField();
        JComboBox<String> cinemaBox = new JComboBox<>();
        loadCinemasToComboBox(cinemaBox, null);
        JTextField seatMapField = new JTextField();
        panel.add(new JLabel("影厅名称："));
        panel.add(nameField);
        panel.add(new JLabel("所属影院："));
        panel.add(cinemaBox);
        panel.add(new JLabel("座位表(如A1,A2,B1,B2)："));
        panel.add(seatMapField);
        JButton saveButton = new JButton("保存");
        saveButton.addActionListener(e -> {
            try {
                String name = nameField.getText().trim();
                String cinemaName = (String) cinemaBox.getSelectedItem();
                String seatMap = seatMapField.getText().trim();
                if (name.isEmpty() || cinemaName == null || seatMap.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "请填写完整信息");
                    return;
                }
                int cinemaId = getCinemaIdByName(cinemaName);
                addHall(name, cinemaId, seatMap);
                dialog.dispose();
                loadHallData((JTable)((JScrollPane)((JPanel)contentPanel.getComponent(0)).getComponent(1)).getViewport().getView());
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(dialog, "添加影厅失败：" + ex.getMessage());
            }
        });
        panel.add(saveButton);
        dialog.add(panel);
        dialog.setVisible(true);
    }
    private void showEditHallDialog(int hallId, String name, String seatMap) {
        JDialog dialog = new JDialog(this, "编辑影厅", true);
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);
        JPanel panel = new JPanel(new GridLayout(4, 2, 5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JTextField nameField = new JTextField(name);
        JTextField seatMapField = new JTextField(seatMap);
        panel.add(new JLabel("影厅名称："));
        panel.add(nameField);
        panel.add(new JLabel("座位表(如A1,A2,B1,B2)："));
        panel.add(seatMapField);
        JButton saveButton = new JButton("保存");
        saveButton.addActionListener(e -> {
            try {
                String newName = nameField.getText().trim();
                String newSeatMap = seatMapField.getText().trim();
                updateHall(hallId, newName, newSeatMap);
                dialog.dispose();
                loadHallData((JTable)((JScrollPane)((JPanel)contentPanel.getComponent(0)).getComponent(1)).getViewport().getView());
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(dialog, "编辑影厅失败：" + ex.getMessage());
            }
        });
        panel.add(saveButton);
        dialog.add(panel);
        dialog.setVisible(true);
    }
    private void showChangeMovieDialog(int hallId) {
        JDialog dialog = new JDialog(this, "更换当前电影", true);
        dialog.setSize(400, 250);
        dialog.setLocationRelativeTo(this);
        JPanel panel = new JPanel(new GridLayout(5, 2, 5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JComboBox<String> movieBox = new JComboBox<>();
        loadMoviesToComboBox(movieBox);
        JTextField startTimeField = new JTextField();
        JTextField endTimeField = new JTextField();
        JTextField priceField = new JTextField();
        panel.add(new JLabel("电影："));
        panel.add(movieBox);
        panel.add(new JLabel("开始时间(yyyy-MM-dd HH:mm)："));
        panel.add(startTimeField);
        panel.add(new JLabel("结束时间(yyyy-MM-dd HH:mm)："));
        panel.add(endTimeField);
        panel.add(new JLabel("票价："));
        panel.add(priceField);
        JButton saveButton = new JButton("保存");
        saveButton.addActionListener(e -> {
            try {
                String movieName = (String) movieBox.getSelectedItem();
                String startTime = startTimeField.getText().trim();
                String endTime = endTimeField.getText().trim();
                double price = Double.parseDouble(priceField.getText().trim());
                int movieId = getMovieIdByName(movieName);
                addSchedule(hallId, movieId, startTime, endTime, price);
                dialog.dispose();
                loadHallData((JTable)((JScrollPane)((JPanel)contentPanel.getComponent(0)).getComponent(1)).getViewport().getView());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "更换电影失败：" + ex.getMessage());
            }
        });
        panel.add(saveButton);
        dialog.add(panel);
        dialog.setVisible(true);
    }
    private void loadCinemasToComboBox(JComboBox<String> comboBox, String selectedName) {
        comboBox.removeAllItems();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement("SELECT name FROM cinema")) {
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                comboBox.addItem(rs.getString("name"));
            }
            if (selectedName != null) {
                comboBox.setSelectedItem(selectedName);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }
    private void loadMoviesToComboBox(JComboBox<String> comboBox) {
        comboBox.removeAllItems();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement("SELECT name FROM movie")) {
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                comboBox.addItem(rs.getString("name"));
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }
    private int getCinemaIdByName(String name) throws SQLException {
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement("SELECT id FROM cinema WHERE name = ?")) {
            pstmt.setString(1, name);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("id");
            } else {
                throw new SQLException("未找到该影院");
            }
        }
    }
    private int getMovieIdByName(String name) throws SQLException {
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement("SELECT id FROM movie WHERE name = ?")) {
            pstmt.setString(1, name);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("id");
            } else {
                throw new SQLException("未找到该电影");
            }
        }
    }
    private void addHall(String name, int cinemaId, String seatMap) throws SQLException {
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                "INSERT INTO hall (name, cinema_id, seat_map) VALUES (?, ?, ?)")) {
            pstmt.setString(1, name);
            pstmt.setInt(2, cinemaId);
            pstmt.setString(3, seatMap);
            pstmt.executeUpdate();
        }
    }
    private void updateHall(int hallId, String name, String seatMap) throws SQLException {
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                "UPDATE hall SET name = ?, seat_map = ? WHERE id = ?")) {
            pstmt.setString(1, name);
            pstmt.setString(2, seatMap);
            pstmt.setInt(3, hallId);
            pstmt.executeUpdate();
        }
    }
    private void deleteHall(int hallId) {
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement("DELETE FROM hall WHERE id = ?")) {
            pstmt.setInt(1, hallId);
            int result = pstmt.executeUpdate();
            if (result > 0) {
                JOptionPane.showMessageDialog(this, "删除影厅成功！");
                loadHallData((JTable)((JScrollPane)((JPanel)contentPanel.getComponent(0)).getComponent(1)).getViewport().getView());
            } else {
                JOptionPane.showMessageDialog(this, "删除影厅失败！");
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "删除影厅失败：" + ex.getMessage());
            ex.printStackTrace();
        }
    }
    private void addSchedule(int hallId, int movieId, String startTime, String endTime, double price) throws SQLException {
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                "INSERT INTO schedule (movie_id, hall_id, start_time, end_time, price) VALUES (?, ?, ?, ?, ?)")) {
            pstmt.setInt(1, movieId);
            pstmt.setInt(2, hallId);
            pstmt.setString(3, startTime);
            pstmt.setString(4, endTime);
            pstmt.setDouble(5, price);
            pstmt.executeUpdate();
        }
    }

    private void showBillManagement() {
        contentPanel.removeAll();
        JPanel panel = new JPanel(new BorderLayout());
        // 工具栏
        JPanel toolBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton refreshButton = new JButton("刷新");
        JButton exportButton = new JButton("导出账单");
        toolBar.add(refreshButton);
        toolBar.add(exportButton);
        panel.add(toolBar, BorderLayout.NORTH);
        // 表格
        String[] columnNames = {"账单ID", "订单ID", "用户", "影片", "金额", "类型", "时间"};
        JTable billTable = new JTable();
        JScrollPane scrollPane = new JScrollPane(billTable);
        panel.add(scrollPane, BorderLayout.CENTER);
        loadBillData(billTable);
        refreshButton.addActionListener(e -> loadBillData(billTable));
        exportButton.addActionListener(e -> exportBillData(billTable));
        contentPanel.add(panel);
        contentPanel.revalidate();
        contentPanel.repaint();
    }
    private void loadBillData(JTable table) {
        try (Connection conn = DBUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(
                "SELECT b.id, b.order_id, u.username, m.name as movie_name, b.amount, b.type, b.created_at " +
                "FROM bill b JOIN `order` o ON b.order_id = o.id " +
                "JOIN user u ON b.user_id = u.id " +
                "JOIN ticket t ON t.order_id = o.id " +
                "JOIN schedule s ON t.schedule_id = s.id " +
                "JOIN movie m ON s.movie_id = m.id " +
                "GROUP BY b.id, b.order_id, u.username, m.name, b.amount, b.type, b.created_at " +
                "ORDER BY b.created_at DESC")) {
            DefaultTableModel model = new DefaultTableModel() {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };
            model.setColumnIdentifiers(new String[]{"账单ID", "订单ID", "用户", "影片", "金额", "类型", "时间"});
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getInt("order_id"),
                    rs.getString("username"),
                    rs.getString("movie_name"),
                    rs.getDouble("amount"),
                    rs.getString("type"),
                    rs.getTimestamp("created_at")
                });
            }
            table.setModel(model);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "加载账单数据失败：" + ex.getMessage());
            ex.printStackTrace();
        }
    }
    private void exportBillData(JTable table) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("导出账单");
        int userSelection = fileChooser.showSaveDialog(this);
        if (userSelection == JFileChooser.APPROVE_OPTION) {
            java.io.File file = fileChooser.getSelectedFile();
            try (java.io.PrintWriter pw = new java.io.PrintWriter(file, "UTF-8")) {
                // 写表头
                for (int i = 0; i < table.getColumnCount(); i++) {
                    pw.print(table.getColumnName(i));
                    if (i < table.getColumnCount() - 1) pw.print(",");
                }
                pw.println();
                // 写内容
                for (int row = 0; row < table.getRowCount(); row++) {
                    for (int col = 0; col < table.getColumnCount(); col++) {
                        pw.print(table.getValueAt(row, col));
                        if (col < table.getColumnCount() - 1) pw.print(",");
                    }
                    pw.println();
                }
                JOptionPane.showMessageDialog(this, "导出成功！");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "导出失败：" + ex.getMessage());
            }
        }
    }

    private void logout() {
        new LoginFrame().setVisible(true);
        dispose();
    }
} 