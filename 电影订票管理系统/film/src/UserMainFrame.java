import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.*;
import java.util.HashSet;
import java.util.Set;
import java.awt.geom.RoundRectangle2D;

public class UserMainFrame extends JFrame {
    private User currentUser;
    private JPanel contentPanel;
    
    // 定义主题颜色
    private Color primaryColor = new Color(24, 144, 255);    // 主色调
    private Color secondaryColor = new Color(250, 250, 250); // 次要色调
    private Color accentColor = new Color(82, 196, 26);      // 强调色
    private Color dangerColor = new Color(255, 77, 79);      // 危险色
    private Color textColor = new Color(51, 51, 51);         // 主文本色
    private Color lightTextColor = new Color(140, 140, 140); // 次要文本色
    
    // 定义字体
    private Font mainFont = new Font("微软雅黑", Font.PLAIN, 14);
    private Font titleFont = new Font("微软雅黑", Font.BOLD, 24);
    private Font subtitleFont = new Font("微软雅黑", Font.BOLD, 16);
    private Font smallFont = new Font("微软雅黑", Font.PLAIN, 12);

    public UserMainFrame(User user) {
        this.currentUser = user;
        
        // 设置全局UI样式
        setupGlobalStyle();
        
        // 设置窗口
        setTitle("电影订票系统 - " + (user.isVip() ? "VIP会员" : "普通用户") + "界面");
        setSize(1300, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        // 创建主面板
        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // 创建左侧菜单面板
        JPanel menuPanel = createMenuPanel();
        mainPanel.add(menuPanel, BorderLayout.WEST);
        
        // 创建内容面板
        contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(Color.WHITE);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        showWelcomePanel(); // 默认显示欢迎界面
        mainPanel.add(contentPanel, BorderLayout.CENTER);

        add(mainPanel);
    }

    private void setupGlobalStyle() {
        try {
            // 设置Nimbus外观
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
            UIManager.put("TextArea.font", mainFont);
            UIManager.put("Table.font", mainFont);
            UIManager.put("TableHeader.font", mainFont);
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
            BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(240, 240, 240)),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        menuPanel.setBackground(Color.WHITE);
        menuPanel.setPreferredSize(new Dimension(200, getHeight()));

        // 添加用户信息面板
        JPanel userInfoPanel = new JPanel();
        userInfoPanel.setLayout(new BoxLayout(userInfoPanel, BoxLayout.Y_AXIS));
        userInfoPanel.setBackground(Color.WHITE);
        userInfoPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        userInfoPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // 用户头像（使用圆形标签）
        JLabel avatarLabel = new JLabel(currentUser.isVip() ? "👑" : "👤");
        avatarLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 48));
        avatarLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // 用户名和身份
        JLabel usernameLabel = new JLabel(currentUser.getUsername());
        usernameLabel.setFont(subtitleFont);
        usernameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel roleLabel = new JLabel(currentUser.isVip() ? "VIP会员" : "普通用户");
        roleLabel.setFont(smallFont);
        roleLabel.setForeground(currentUser.isVip() ? accentColor : lightTextColor);
        roleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        userInfoPanel.add(avatarLabel);
        userInfoPanel.add(Box.createVerticalStrut(10));
        userInfoPanel.add(usernameLabel);
        userInfoPanel.add(Box.createVerticalStrut(5));
        userInfoPanel.add(roleLabel);

        menuPanel.add(userInfoPanel);
        menuPanel.add(Box.createVerticalStrut(20));

        // 创建菜单按钮
        addStyledMenuButton(menuPanel, "查询电影", "🎬", this::showMovieSearch);
        addStyledMenuButton(menuPanel, "我的订单", "📋", this::showMyOrders);
        addStyledMenuButton(menuPanel, "我的收藏", "⭐", this::showMyFavorites);
        addStyledMenuButton(menuPanel, "我的评论", "💬", this::showMyComments);
        addStyledMenuButton(menuPanel, "个人信息", "👤", this::showPersonalInfo);
        
        menuPanel.add(Box.createVerticalGlue());
        
        // 退出登录按钮使用不同的样式
        JButton logoutButton = createStyledButton("退出登录", dangerColor);
        logoutButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        logoutButton.addActionListener(e -> logout());
        menuPanel.add(logoutButton);
        menuPanel.add(Box.createVerticalStrut(20));

        return menuPanel;
    }

    private void addStyledMenuButton(JPanel panel, String text, String icon, Runnable action) {
        JButton button = createStyledMenuButton(text, icon);
        button.setMaximumSize(new Dimension(180, 40));
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.addActionListener(e -> action.run());
        panel.add(button);
        panel.add(Box.createVerticalStrut(10));
    }

    private JButton createStyledMenuButton(String text, String icon) {
        JButton button = new JButton(icon + " " + text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                if (getModel().isPressed()) {
                    g2.setColor(primaryColor.darker());
                } else if (getModel().isRollover()) {
                    g2.setColor(primaryColor.brighter());
                } else {
                    g2.setColor(Color.WHITE);
                }
                
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 10, 10));
                g2.dispose();
                
                super.paintComponent(g);
            }
        };
        
        button.setFont(mainFont);
        button.setForeground(textColor);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // 添加悬停效果
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setForeground(primaryColor);
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                button.setForeground(textColor);
            }
        });
        
        return button;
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
        button.setPreferredSize(new Dimension(120, 35));
        
        return button;
    }

    private void showWelcomePanel() {
        contentPanel.removeAll();
        JLabel welcomeLabel = new JLabel("欢迎使用电影订票系统", SwingConstants.CENTER);
        welcomeLabel.setFont(new Font("宋体", Font.BOLD, 24));
        contentPanel.add(welcomeLabel);
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void showMovieSearch() {
        contentPanel.removeAll();
        
        // 创建标题面板
        JPanel titlePanel = new JPanel(new BorderLayout());
        JLabel titleLabel = new JLabel("电影查询", SwingConstants.CENTER);
        titleLabel.setFont(titleFont);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        titlePanel.add(titleLabel, BorderLayout.CENTER);

        // 创建搜索面板
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        searchPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        // 电影名称搜索
        searchPanel.add(new JLabel("电影名称："));
        JTextField searchField = new JTextField(15);
        searchPanel.add(searchField);

        // 电影类型筛选
        searchPanel.add(new JLabel("电影类型："));
        JComboBox<String> typeComboBox = new JComboBox<>();
        typeComboBox.addItem("全部");
        // 从数据库加载电影类型
        loadMovieTypes(typeComboBox);
        searchPanel.add(typeComboBox);

        // 搜索按钮
        JButton searchButton = createStyledButton("搜索", primaryColor);
        searchButton.setPreferredSize(new Dimension(80, 30));
        searchPanel.add(searchButton);

        // 创建一个包含所有内容的主面板
        JPanel mainContentPanel = new JPanel(new BorderLayout());
        mainContentPanel.add(titlePanel, BorderLayout.NORTH);
        mainContentPanel.add(searchPanel, BorderLayout.CENTER);

        // 创建电影列表面板，使用网格布局
        JPanel movieListPanel = new JPanel();
        movieListPanel.setLayout(new WrapLayout(FlowLayout.LEFT, 15, 15)); // 使用WrapLayout替代GridLayout
        movieListPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        movieListPanel.setBackground(Color.WHITE);

        // 创建滚动面板
        JScrollPane scrollPane = new JScrollPane(movieListPanel);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        // 设置内容面板的布局
        contentPanel.setLayout(new BorderLayout());
        contentPanel.add(mainContentPanel, BorderLayout.NORTH);
        contentPanel.add(scrollPane, BorderLayout.CENTER);

        // 加载电影数据
        loadMovies(movieListPanel, "", "全部");

        // 搜索按钮事件
        searchButton.addActionListener(e -> {
            String keyword = searchField.getText();
            String selectedType = (String) typeComboBox.getSelectedItem();
            loadMovies(movieListPanel, keyword, selectedType);
        });

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    // 添加WrapLayout内部类，用于实现自动换行的布局管理器
    class WrapLayout extends FlowLayout {
        private Dimension preferredLayoutSize;

        public WrapLayout() {
            super();
        }

        public WrapLayout(int align) {
            super(align);
        }

        public WrapLayout(int align, int hgap, int vgap) {
            super(align, hgap, vgap);
        }

        @Override
        public Dimension preferredLayoutSize(Container target) {
            return layoutSize(target, true);
        }

        @Override
        public Dimension minimumLayoutSize(Container target) {
            Dimension minimum = layoutSize(target, false);
            minimum.width -= (getHgap() + 1);
            return minimum;
        }

        private Dimension layoutSize(Container target, boolean preferred) {
            synchronized (target.getTreeLock()) {
                int targetWidth = target.getSize().width;
                Container container = target;

                while (container.getSize().width == 0 && container.getParent() != null) {
                    container = container.getParent();
                }

                targetWidth = container.getSize().width;

                if (targetWidth == 0) {
                    targetWidth = Integer.MAX_VALUE;
                }

                int hgap = getHgap();
                int vgap = getVgap();
                Insets insets = target.getInsets();
                int horizontalInsetsAndGap = insets.left + insets.right + (hgap * 2);
                int maxWidth = targetWidth - horizontalInsetsAndGap;

                Dimension dim = new Dimension(0, 0);
                int rowWidth = 0;
                int rowHeight = 0;

                int nmembers = target.getComponentCount();

                for (int i = 0; i < nmembers; i++) {
                    Component m = target.getComponent(i);

                    if (m.isVisible()) {
                        Dimension d = preferred ? m.getPreferredSize() : m.getMinimumSize();

                        if (rowWidth + d.width > maxWidth) {
                            addRow(dim, rowWidth, rowHeight);
                            rowWidth = 0;
                            rowHeight = 0;
                        }

                        if (rowWidth != 0) {
                            rowWidth += hgap;
                        }

                        rowWidth += d.width;
                        rowHeight = Math.max(rowHeight, d.height);
                    }
                }

                addRow(dim, rowWidth, rowHeight);

                dim.width += horizontalInsetsAndGap;
                dim.height += insets.top + insets.bottom + vgap * 2;

                return dim;
            }
        }

        private void addRow(Dimension dim, int rowWidth, int rowHeight) {
            dim.width = Math.max(dim.width, rowWidth);

            if (dim.height > 0) {
                dim.height += getVgap();
            }

            dim.height += rowHeight;
        }
    }

    private void loadMovieTypes(JComboBox<String> typeComboBox) {
        try (Connection conn = DBUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT DISTINCT type FROM movie")) {
            
            while (rs.next()) {
                typeComboBox.addItem(rs.getString("type"));
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "加载电影类型失败：" + ex.getMessage());
            ex.printStackTrace();
        }
    }

    private void loadMovies(JPanel movieListPanel, String keyword, String type) {
        movieListPanel.removeAll();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                     "SELECT m.*, " +
                     "(SELECT COUNT(*) FROM favorite f WHERE f.movie_id = m.id AND f.user_id = ?) > 0 as is_favorite " +
                     "FROM movie m " +
                     "WHERE (m.name LIKE ? OR m.director LIKE ?) " +
                     (type.equals("全部") ? "" : "AND m.type = ? ") +
                     "ORDER BY m.release_date DESC")) {
            
            pstmt.setInt(1, currentUser.getId());
            pstmt.setString(2, "%" + keyword + "%");
            pstmt.setString(3, "%" + keyword + "%");
            if (!type.equals("全部")) {
                pstmt.setString(4, type);
            }
            
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                JPanel moviePanel = createMoviePanel(rs);
                movieListPanel.add(moviePanel);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "加载电影信息失败：" + ex.getMessage());
            ex.printStackTrace();
        }
        movieListPanel.revalidate();
        movieListPanel.repaint();
    }

    private JPanel createMoviePanel(ResultSet rs) throws SQLException {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        panel.setPreferredSize(new Dimension(280, 350));

        // 电影信息
        JLabel nameLabel = new JLabel(rs.getString("name"));
        nameLabel.setFont(new Font("宋体", Font.BOLD, 14));
        nameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel typeLabel = new JLabel("类型：" + rs.getString("type"));
        typeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel directorLabel = new JLabel("导演：" + rs.getString("director"));
        directorLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel durationLabel = new JLabel("时长：" + rs.getInt("duration") + "分钟");
        durationLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel releaseDateLabel = new JLabel("上映日期：" + rs.getDate("release_date"));
        releaseDateLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // 简介（限制显示长度）
        String description = rs.getString("description");
        if (description != null && description.length() > 100) {
            description = description.substring(0, 97) + "...";
        }
        JTextArea descArea = new JTextArea(description);
        descArea.setWrapStyleWord(true);
        descArea.setLineWrap(true);
        descArea.setEditable(false);
        descArea.setBackground(panel.getBackground());
        descArea.setAlignmentX(Component.CENTER_ALIGNMENT);
        descArea.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        buttonPanel.setMaximumSize(new Dimension(280, 35));

        JButton detailsButton = createStyledButton("查看详情", primaryColor);
        final int movieIdFinal = rs.getInt("id");
        detailsButton.addActionListener(e -> showMovieDetails(movieIdFinal));

        // 收藏按钮
        boolean isFavorite = rs.getInt("is_favorite") > 0;
        JButton favoriteButton = createStyledButton(isFavorite ? "取消收藏" : "收藏", isFavorite ? dangerColor : accentColor);
        favoriteButton.addActionListener(e -> toggleFavorite(movieIdFinal, favoriteButton));

        buttonPanel.add(detailsButton);
        buttonPanel.add(favoriteButton);

        // 添加组件
        panel.add(Box.createVerticalStrut(10));
        panel.add(nameLabel);
        panel.add(Box.createVerticalStrut(5));
        panel.add(typeLabel);
        panel.add(Box.createVerticalStrut(5));
        panel.add(directorLabel);
        panel.add(Box.createVerticalStrut(5));
        panel.add(durationLabel);
        panel.add(Box.createVerticalStrut(5));
        panel.add(releaseDateLabel);
        panel.add(Box.createVerticalStrut(10));
        panel.add(descArea);
        panel.add(Box.createVerticalStrut(10));
        panel.add(buttonPanel);
        panel.add(Box.createVerticalStrut(10));

        return panel;
    }

    private void toggleFavorite(int movieId, JButton favoriteButton) {
        try (Connection conn = DBUtil.getConnection()) {
            boolean isFavorite = false;
            
            // 检查是否已收藏
            try (PreparedStatement checkStmt = conn.prepareStatement(
                    "SELECT id FROM favorite WHERE user_id = ? AND movie_id = ?")) {
                checkStmt.setInt(1, currentUser.getId());
                checkStmt.setInt(2, movieId);
                ResultSet rs = checkStmt.executeQuery();
                isFavorite = rs.next();
            }

            if (isFavorite) {
                // 取消收藏
                try (PreparedStatement deleteStmt = conn.prepareStatement(
                        "DELETE FROM favorite WHERE user_id = ? AND movie_id = ?")) {
                    deleteStmt.setInt(1, currentUser.getId());
                    deleteStmt.setInt(2, movieId);
                    deleteStmt.executeUpdate();
                }
                favoriteButton.setText("收藏");
                JOptionPane.showMessageDialog(this, "已取消收藏！");
            } else {
                // 添加收藏
                try (PreparedStatement insertStmt = conn.prepareStatement(
                        "INSERT INTO favorite (user_id, movie_id) VALUES (?, ?)")) {
                    insertStmt.setInt(1, currentUser.getId());
                    insertStmt.setInt(2, movieId);
                    insertStmt.executeUpdate();
                }
                favoriteButton.setText("取消收藏");
                JOptionPane.showMessageDialog(this, "收藏成功！");
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "操作失败：" + ex.getMessage());
            ex.printStackTrace();
        }
    }

    private void showMovieDetails(int movieId) {
        JDialog dialog = new JDialog(this, "电影详情", true);
        dialog.setSize(800, 600);
        dialog.setLocationRelativeTo(this);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // 使用选项卡组织内容
        JTabbedPane tabbedPane = new JTabbedPane();

        // 电影信息面板
        JPanel movieInfoPanel = new JPanel(new BorderLayout(10, 10));
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                     "SELECT m.*, " +
                     "(SELECT COUNT(*) FROM favorite f WHERE f.movie_id = m.id AND f.user_id = ?) > 0 as is_favorite " +
                     "FROM movie m WHERE m.id = ?")) {
            
            pstmt.setInt(1, currentUser.getId());
            pstmt.setInt(2, movieId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                // 基本信息面板
                JPanel infoPanel = new JPanel(new GridLayout(0, 1, 5, 5));
                infoPanel.add(createInfoLabel("片名：", rs.getString("name"), true));
                infoPanel.add(createInfoLabel("类型：", rs.getString("type"), false));
                infoPanel.add(createInfoLabel("导演：", rs.getString("director"), false));
                infoPanel.add(createInfoLabel("演员：", rs.getString("actors"), false));
                infoPanel.add(createInfoLabel("时长：", rs.getInt("duration") + "分钟", false));
                infoPanel.add(createInfoLabel("上映日期：", rs.getDate("release_date").toString(), false));
                
                // 简介面板
                JPanel descPanel = new JPanel(new BorderLayout(5, 5));
                descPanel.add(new JLabel("剧情简介："), BorderLayout.NORTH);
                JTextArea descArea = new JTextArea(rs.getString("description"));
                descArea.setWrapStyleWord(true);
                descArea.setLineWrap(true);
                descArea.setEditable(false);
                descArea.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
                descPanel.add(new JScrollPane(descArea), BorderLayout.CENTER);
                
                movieInfoPanel.add(infoPanel, BorderLayout.NORTH);
                movieInfoPanel.add(descPanel, BorderLayout.CENTER);

                // 收藏按钮
                boolean isFavorite = rs.getBoolean("is_favorite");
                JButton favoriteButton = createStyledButton(isFavorite ? "取消收藏" : "收藏", isFavorite ? dangerColor : accentColor);
                favoriteButton.addActionListener(e -> toggleFavorite(movieId, favoriteButton));
                JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
                buttonPanel.add(favoriteButton);
                movieInfoPanel.add(buttonPanel, BorderLayout.SOUTH);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }

        // 放映场次信息
        JPanel schedulePanel = new JPanel(new BorderLayout(5, 5));
        schedulePanel.setBorder(BorderFactory.createTitledBorder("放映场次"));
        
        // 创建场次表格
        String[] columnNames = {"影院", "影厅", "时间", "价格", "座位", "操作", "场次ID"};
        DefaultTableModel tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 5; // 只有"操作"列可编辑
            }
        };
        JTable scheduleTable = new JTable(tableModel);
        
        // 设置表格样式
        scheduleTable.setRowHeight(30);
        scheduleTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        scheduleTable.getColumnModel().getColumn(0).setPreferredWidth(150); // 影院名称
        scheduleTable.getColumnModel().getColumn(1).setPreferredWidth(80);  // 影厅
        scheduleTable.getColumnModel().getColumn(2).setPreferredWidth(150); // 时间
        scheduleTable.getColumnModel().getColumn(3).setPreferredWidth(150);  // 价格，增加宽度以显示VIP价格
        scheduleTable.getColumnModel().getColumn(4).setPreferredWidth(80);  // 座位
        scheduleTable.getColumnModel().getColumn(5).setPreferredWidth(60);  // 操作
        scheduleTable.getColumnModel().getColumn(6).setMinWidth(0);         // 隐藏场次ID列
        scheduleTable.getColumnModel().getColumn(6).setMaxWidth(0);
        scheduleTable.getColumnModel().getColumn(6).setWidth(0);

        // 设置"操作"列的渲染器和编辑器
        scheduleTable.getColumnModel().getColumn(5).setCellRenderer(new ButtonRenderer());
        scheduleTable.getColumnModel().getColumn(5).setCellEditor(new ButtonEditor(new JCheckBox()));

        // 加载场次数据
        loadScheduleData(movieId, tableModel);
        
        schedulePanel.add(new JScrollPane(scheduleTable), BorderLayout.CENTER);

        // 评论面板
        JPanel commentPanel = new JPanel(new BorderLayout(5, 5));
        /*commentPanel.setBorder(BorderFactory.createTitledBorder("观众评论"));*/
        
        // 加载评论列表
        JPanel commentListPanel = new JPanel();

        commentListPanel.setLayout(new BoxLayout(commentListPanel, BoxLayout.Y_AXIS));
        loadMovieComments(movieId, commentListPanel);
        

        JTextArea commentArea = new JTextArea(3, 40);
        commentArea.setLineWrap(true);
        commentArea.setWrapStyleWord(true);
        // 添加评论输入框
        JPanel addCommentPanel = new JPanel(new BorderLayout(5, 5));
        /*JButton submitButton = new JButton("发表评论");
        final JPanel finalCommentListPanel = commentListPanel; // 创建一个final变量用于lambda表达式
        submitButton.addActionListener(e -> {
            String content = commentArea.getText().trim();
            if (content.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "评论内容不能为空！");
                return;
            }
            addComment(movieId, content, null);
            loadMovieComments(movieId, finalCommentListPanel); // 使用final变量
        });
        addCommentPanel.add(new JScrollPane(commentArea), BorderLayout.CENTER);
        addCommentPanel.add(submitButton, BorderLayout.EAST);*/
        


        commentPanel.add(new JScrollPane(commentListPanel), BorderLayout.CENTER);
        commentPanel.add(addCommentPanel, BorderLayout.SOUTH);

        // 添加选项卡
        tabbedPane.addTab("电影信息", movieInfoPanel);
        tabbedPane.addTab("放映场次", schedulePanel);
        tabbedPane.addTab("观众评论", commentPanel);

        mainPanel.add(tabbedPane, BorderLayout.CENTER);
        dialog.add(mainPanel);
        dialog.setVisible(true);
    }

    private JLabel createInfoLabel(String label, String value, boolean isTitle) {
        JLabel jLabel = new JLabel(label + value);
        if (isTitle) {
            jLabel.setFont(new Font("宋体", Font.BOLD, 16));
        }
        return jLabel;
    }

    private void loadScheduleData(int movieId, DefaultTableModel tableModel) {
        // 清空表格数据
        while (tableModel.getRowCount() > 0) {
            tableModel.removeRow(0);
        }

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                     "SELECT s.id, s.start_time, s.end_time, s.price, " +
                     "c.name as cinema_name, h.name as hall_name, h.seat_map, " +
                     "(SELECT COUNT(*) FROM ticket t WHERE t.schedule_id = s.id) as sold_seats " +
                     "FROM schedule s " +
                     "JOIN hall h ON s.hall_id = h.id " +
                     "JOIN cinema c ON h.cinema_id = c.id " +
                     "WHERE s.movie_id = ? " +
                     "ORDER BY s.start_time")) {
            
            pstmt.setInt(1, movieId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                // 计算总座位数
                String seatMap = rs.getString("seat_map");
                int totalSeats = seatMap.split(",").length;
                int soldSeats = rs.getInt("sold_seats");
                int availableSeats = totalSeats - soldSeats;

                // 格式化时间
                Timestamp startTime = rs.getTimestamp("start_time");
                Timestamp endTime = rs.getTimestamp("end_time");
                String timeStr = String.format("%s - %s",
                    new java.text.SimpleDateFormat("MM-dd HH:mm").format(startTime),
                    new java.text.SimpleDateFormat("HH:mm").format(endTime));

                // 获取价格并计算VIP优惠价
                double originalPrice = rs.getDouble("price");
                String priceStr;
                if (currentUser.isVip()) {
                    double vipPrice = calculateVipPrice(originalPrice);
                    priceStr = String.format("￥%.2f (VIP:￥%.2f)", originalPrice, vipPrice);
                } else {
                    priceStr = String.format("￥%.2f", originalPrice);
                }

                Object[] row = {
                    rs.getString("cinema_name"),
                    rs.getString("hall_name"),
                    timeStr,
                    priceStr,
                    availableSeats + "/" + totalSeats,
                    "购票",
                    rs.getInt("id")  // 添加场次ID作为隐藏列
                };
                tableModel.addRow(row);
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(null, "加载场次信息失败：" + ex.getMessage());
            ex.printStackTrace();
        }
    }

    // 计算VIP优惠价格
    private double calculateVipPrice(double originalPrice) {
        // VIP享受8折优惠
        return originalPrice * 0.8;
    }

    // 自定义按钮渲染器
    class ButtonRenderer extends JButton implements TableCellRenderer {
        public ButtonRenderer() {
            setOpaque(true);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            setText((value == null) ? "" : value.toString());
            return this;
        }
    }

    // 自定义按钮编辑器
    class ButtonEditor extends DefaultCellEditor {
        protected JButton button;
        private String label;
        private boolean isPushed;
        private int currentRow;
        private JTable table;
        private int scheduleId; // 添加场次ID字段

        public ButtonEditor(JCheckBox checkBox) {
            super(checkBox);
            button = new JButton();
            button.setOpaque(true);
            button.addActionListener(e -> fireEditingStopped());
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value,
                boolean isSelected, int row, int column) {
            label = (value == null) ? "" : value.toString();
            button.setText(label);
            isPushed = true;
            currentRow = row;
            this.table = table;
            // 获取场次ID
            scheduleId = (int) ((DefaultTableModel) table.getModel()).getValueAt(row, 6); // 从隐藏列获取场次ID
            return button;
        }

        @Override
        public Object getCellEditorValue() {
            if (isPushed) {
                showSeatSelection(scheduleId);
            }
            isPushed = false;
            return label;
        }

        @Override
        public boolean stopCellEditing() {
            isPushed = false;
            return super.stopCellEditing();
        }
    }

    private void showSeatSelection(int scheduleId) {
        JDialog dialog = new JDialog(this, "选择座位", true);
        dialog.setSize(800, 600);
        dialog.setLocationRelativeTo(this);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // 创建场次信息面板
        JPanel infoPanel = new JPanel(new GridLayout(0, 2, 5, 5));
        infoPanel.setBorder(BorderFactory.createTitledBorder("场次信息"));
        
        // 加载场次信息
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                     "SELECT s.*, m.name as movie_name, c.name as cinema_name, h.name as hall_name, " +
                     "h.seat_map " +
                     "FROM schedule s " +
                     "JOIN movie m ON s.movie_id = m.id " +
                     "JOIN hall h ON s.hall_id = h.id " +
                     "JOIN cinema c ON h.cinema_id = c.id " +
                     "WHERE s.id = ?")) {
            
            pstmt.setInt(1, scheduleId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                String movieName = rs.getString("movie_name");
                String cinemaName = rs.getString("cinema_name");
                String hallName = rs.getString("hall_name");
                Timestamp startTime = rs.getTimestamp("start_time");
                double originalPrice = rs.getDouble("price");
                String seatMap = rs.getString("seat_map");

                // 计算最终价格（如果是VIP用户则应用折扣）
                double finalPrice = currentUser.isVip() ? calculateVipPrice(originalPrice) : originalPrice;

                // 计算行数和列数
                String[] seats = seatMap.split(",");
                int maxRow = 0;
                int maxCol = 0;
                for (String seat : seats) {
                    int row = seat.charAt(0) - 'A' + 1;
                    int col = Integer.parseInt(seat.substring(1));
                    maxRow = Math.max(maxRow, row);
                    maxCol = Math.max(maxCol, col);
                }

                infoPanel.add(new JLabel("电影：" + movieName));
                infoPanel.add(new JLabel("影院：" + cinemaName));
                infoPanel.add(new JLabel("影厅：" + hallName));
                infoPanel.add(new JLabel("时间：" + startTime));
                
                // 显示价格信息
                if (currentUser.isVip()) {
                    infoPanel.add(new JLabel(String.format("原价：￥%.2f", originalPrice)));
                    infoPanel.add(new JLabel(String.format("VIP票价：￥%.2f", finalPrice)));
                } else {
                    infoPanel.add(new JLabel(String.format("票价：￥%.2f", finalPrice)));
                }

                final double finalPriceFinal = finalPrice; // 用于lambda表达式

                // 创建座位选择面板
                JPanel seatPanel = createSeatPanel(scheduleId, maxRow, maxCol, seatMap);
                JScrollPane scrollPane = new JScrollPane(seatPanel);
                scrollPane.setBorder(BorderFactory.createTitledBorder("座位选择"));

                mainPanel.add(infoPanel, BorderLayout.NORTH);
                mainPanel.add(scrollPane, BorderLayout.CENTER);

                // 创建底部面板
                JPanel bottomPanel = new JPanel(new BorderLayout(10, 0));
                bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

                // 已选座位和总价信息
                JPanel selectedPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
                JLabel selectedLabel = new JLabel("已选座位：");
                JLabel priceLabel = new JLabel("总价：￥0");
                selectedPanel.add(selectedLabel);
                selectedPanel.add(new JLabel("     "));
                selectedPanel.add(priceLabel);

                // 确认购买按钮
                JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
                JButton confirmButton = new JButton("确认购买");
                confirmButton.setEnabled(false);
                buttonPanel.add(confirmButton);

                bottomPanel.add(selectedPanel, BorderLayout.WEST);
                bottomPanel.add(buttonPanel, BorderLayout.EAST);
                mainPanel.add(bottomPanel, BorderLayout.SOUTH);

                // 座位选择监听器
                final Set<Point> selectedSeats = new HashSet<>();
                
                // 座位点击事件
                MouseAdapter seatClickListener = new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        JLabel seatLabel = (JLabel) e.getSource();
                        Point seat = (Point) seatLabel.getClientProperty("seat");
                        
                        if (seatLabel.getBackground() == Color.GREEN) {
                            // 取消选择
                            seatLabel.setBackground(Color.WHITE);
                            selectedSeats.remove(seat);
                        } else if (seatLabel.getBackground() == Color.WHITE) {
                            // 选择座位
                            seatLabel.setBackground(Color.GREEN);
                            selectedSeats.add(seat);
                        }
                        
                        // 更新已选座位和总价信息
                        StringBuilder sb = new StringBuilder("已选座位：");
                        for (Point p : selectedSeats) {
                            sb.append(String.format("%c%d号 ", (char)('A' + p.x), p.y));
                        }
                        selectedLabel.setText(sb.toString());
                        priceLabel.setText(String.format("总价：￥%.2f", selectedSeats.size() * finalPriceFinal));
                        
                        // 更新确认按钮状态
                        confirmButton.setEnabled(!selectedSeats.isEmpty());
                    }
                };

                // 为所有座位添加点击事件
                for (Component c : seatPanel.getComponents()) {
                    if (c instanceof JLabel && c.getBackground() == Color.WHITE) {
                        c.addMouseListener(seatClickListener);
                    }
                }

                // 确认购买按钮点击事件
                confirmButton.addActionListener(e -> {
                    if (selectedSeats.isEmpty()) {
                        JOptionPane.showMessageDialog(dialog, "请选择座位！");
                        return;
                    }

                    // 显示支付对话框，传入选座信息而不是直接创建订单
                    showPaymentDialog(scheduleId, selectedSeats, finalPriceFinal, dialog);
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(dialog, "加载场次信息失败：" + ex.getMessage());
            ex.printStackTrace();
        }

        dialog.add(mainPanel);
        dialog.setVisible(true);
    }

    private JPanel createSeatPanel(int scheduleId, int rows, int cols, String seatMap) {
        JPanel panel = new JPanel(new GridLayout(rows + 1, cols + 1, 5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 添加列标题（座位号）
        panel.add(new JLabel(""));  // 左上角空白
        for (int col = 1; col <= cols; col++) {
            JLabel label = new JLabel(String.valueOf(col), SwingConstants.CENTER);
            label.setBorder(BorderFactory.createLineBorder(Color.GRAY));
            panel.add(label);
        }

        // 解析有效座位
        Set<String> validSeats = new HashSet<>();
        for (String seat : seatMap.split(",")) {
            validSeats.add(seat.trim());
        }

        // 加载已售座位
        Set<String> soldSeats = new HashSet<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                     "SELECT seat_no FROM ticket WHERE schedule_id = ?")) {
            
            pstmt.setInt(1, scheduleId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                soldSeats.add(rs.getString("seat_no"));
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }

        // 添加座位
        for (int row = 0; row < rows; row++) {
            // 添加行标题
            JLabel rowLabel = new JLabel(String.valueOf((char)('A' + row)), SwingConstants.CENTER);
            rowLabel.setBorder(BorderFactory.createLineBorder(Color.GRAY));
            panel.add(rowLabel);

            // 添加座位
            for (int col = 1; col <= cols; col++) {
                String seatNo = String.format("%c%d", (char)('A' + row), col);
                JLabel seatLabel = new JLabel("", SwingConstants.CENTER);
                seatLabel.setOpaque(true);
                seatLabel.setBorder(BorderFactory.createLineBorder(Color.GRAY));
                seatLabel.putClientProperty("seat", new Point(row, col));

                if (!validSeats.contains(seatNo)) {
                    // 无效座位
                    seatLabel.setBackground(Color.GRAY);
                    seatLabel.setToolTipText("无效座位");
                } else if (soldSeats.contains(seatNo)) {
                    // 已售座位
                    seatLabel.setBackground(Color.RED);
                    seatLabel.setToolTipText("已售");
                } else {
                    // 可选座位
                    seatLabel.setBackground(Color.WHITE);
                    seatLabel.setToolTipText(seatNo);
                }

                panel.add(seatLabel);
            }
        }

        return panel;
    }

    private void showPaymentDialog(int scheduleId, Set<Point> selectedSeats, double price, JDialog parentDialog) {
        JDialog dialog = new JDialog(this, "订单支付", true);
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // 订单信息
        JPanel infoPanel = new JPanel(new GridLayout(0, 1, 5, 5));
        infoPanel.setBorder(BorderFactory.createTitledBorder("订单信息"));
        
        // 显示座位信息
        StringBuilder seatInfo = new StringBuilder("已选座位：");
        for (Point seat : selectedSeats) {
            seatInfo.append(String.format("%c%d号 ", (char)('A' + seat.x), seat.y));
        }
        infoPanel.add(new JLabel(seatInfo.toString()));
        
        // 显示价格信息
        double totalPrice = selectedSeats.size() * price;
        if (currentUser.isVip()) {
            double originalPrice = totalPrice / 0.8; // 反推原价
            infoPanel.add(new JLabel(String.format("原价：￥%.2f", originalPrice)));
            infoPanel.add(new JLabel(String.format("VIP优惠价：￥%.2f", totalPrice)));
        } else {
            infoPanel.add(new JLabel(String.format("总金额：￥%.2f", totalPrice)));
        }

        // 支付方式选择
        JPanel paymentPanel = new JPanel(new GridLayout(0, 1, 5, 5));
        paymentPanel.setBorder(BorderFactory.createTitledBorder("选择支付方式"));
        
        ButtonGroup paymentGroup = new ButtonGroup();
        JRadioButton wechatButton = new JRadioButton("微信支付");
        JRadioButton alipayButton = new JRadioButton("支付宝");
        JRadioButton unionpayButton = new JRadioButton("银联卡");
        
        paymentGroup.add(wechatButton);
        paymentGroup.add(alipayButton);
        paymentGroup.add(unionpayButton);
        
        paymentPanel.add(wechatButton);
        paymentPanel.add(alipayButton);
        paymentPanel.add(unionpayButton);
        
        wechatButton.setSelected(true);

        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton payButton = createStyledButton("确认支付", accentColor);
        JButton cancelButton = createStyledButton("取消", dangerColor);

        payButton.addActionListener(e -> {
            String paymentMethod = wechatButton.isSelected() ? "wechat" :
                                 alipayButton.isSelected() ? "alipay" : "unionpay";
            
            // 创建订单并处理支付
            int orderId = createOrderAndProcessPayment(scheduleId, selectedSeats, price, paymentMethod);
            if (orderId != -1) {
                JOptionPane.showMessageDialog(dialog, "支付成功！");
                dialog.dispose();
                parentDialog.dispose();
                showMyOrders();  // 刷新订单列表
            }
        });

        cancelButton.addActionListener(e -> {
            dialog.dispose();
            parentDialog.dispose();
        });

        buttonPanel.add(payButton);
        buttonPanel.add(cancelButton);

        mainPanel.add(infoPanel, BorderLayout.NORTH);
        mainPanel.add(paymentPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        dialog.add(mainPanel);
        dialog.setVisible(true);
    }

    private int createOrderAndProcessPayment(int scheduleId, Set<Point> selectedSeats, double price, String paymentMethod) {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            conn.setAutoCommit(false);  // 开启事务

            // 检查座位是否仍然可用
            if (!checkSeatsAvailability(conn, scheduleId, selectedSeats)) {
                throw new SQLException("所选座位已被其他用户预订，请重新选择");
            }

            // 创建订单
            int orderId;
            try (PreparedStatement pstmt = conn.prepareStatement(
                    "INSERT INTO `order` (user_id, total_amount, status, pay_time) VALUES (?, ?, '已支付', NOW())",
                    Statement.RETURN_GENERATED_KEYS)) {
                
                pstmt.setInt(1, currentUser.getId());
                pstmt.setDouble(2, selectedSeats.size() * price);
                pstmt.executeUpdate();

                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    orderId = rs.getInt(1);
                } else {
                    throw new SQLException("创建订单失败，未获取到订单ID");
                }
            }

            // 创建影票
            try (PreparedStatement pstmt = conn.prepareStatement(
                    "INSERT INTO ticket (order_id, schedule_id, user_id, seat_no, price, status) VALUES (?, ?, ?, ?, ?, '已支付')")) {
                
                for (Point seat : selectedSeats) {
                    pstmt.setInt(1, orderId);
                    pstmt.setInt(2, scheduleId);
                    pstmt.setInt(3, currentUser.getId());
                    pstmt.setString(4, String.format("%c%d", (char)('A' + seat.x), seat.y));
                    pstmt.setDouble(5, price);
                    pstmt.executeUpdate();
                }
            }

            // 创建支付记录 - 修改为匹配数据库结构
            try (PreparedStatement pstmt = conn.prepareStatement(
                    "INSERT INTO bill (order_id, user_id, amount, type) VALUES (?, ?, ?, '购票')")) {
                
                pstmt.setInt(1, orderId);
                pstmt.setInt(2, currentUser.getId());
                pstmt.setDouble(3, selectedSeats.size() * price);
                pstmt.executeUpdate();
            }

            conn.commit();
            return orderId;
        } catch (SQLException ex) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
            JOptionPane.showMessageDialog(null, "订单创建失败：" + ex.getMessage());
            ex.printStackTrace();
            return -1;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    private boolean checkSeatsAvailability(Connection conn, int scheduleId, Set<Point> selectedSeats) throws SQLException {
        try (PreparedStatement pstmt = conn.prepareStatement(
                "SELECT seat_no FROM ticket WHERE schedule_id = ? AND status != '已取消'")) {
            pstmt.setInt(1, scheduleId);
            ResultSet rs = pstmt.executeQuery();
            
            Set<String> occupiedSeats = new HashSet<>();
            while (rs.next()) {
                occupiedSeats.add(rs.getString("seat_no"));
            }
            
            // 检查所选座位是否已被占用
            for (Point seat : selectedSeats) {
                String seatNo = String.format("%c%d", (char)('A' + seat.x), seat.y);
                if (occupiedSeats.contains(seatNo)) {
                    return false;
                }
            }
            return true;
        }
    }

    private void showMyOrders() {
        contentPanel.removeAll();
        
        // 创建标题面板
        JPanel titlePanel = new JPanel(new BorderLayout());
        JLabel titleLabel = new JLabel("我的订单", SwingConstants.CENTER);
        titleLabel.setFont(new Font("宋体", Font.BOLD, 24));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        titlePanel.add(titleLabel, BorderLayout.CENTER);

        // 创建订单列表面板
        JPanel orderListPanel = new JPanel();
        orderListPanel.setLayout(new BoxLayout(orderListPanel, BoxLayout.Y_AXIS));
        orderListPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                     "SELECT o.*, m.name as movie_name, c.name as cinema_name, h.name as hall_name, " +
                     "s.start_time, s.end_time, GROUP_CONCAT(t.seat_no) as seats " +
                     "FROM `order` o " +
                     "JOIN ticket t ON o.id = t.order_id " +
                     "JOIN schedule s ON t.schedule_id = s.id " +
                     "JOIN movie m ON s.movie_id = m.id " +
                     "JOIN hall h ON s.hall_id = h.id " +
                     "JOIN cinema c ON h.cinema_id = c.id " +
                     "WHERE o.user_id = ? " +
                     "GROUP BY o.id, o.user_id, o.total_amount, o.status, o.pay_time, o.created_at, " +
                     "m.name, c.name, h.name, s.start_time, s.end_time " +
                     "ORDER BY o.created_at DESC")) {
            
            pstmt.setInt(1, currentUser.getId());
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                JPanel orderPanel = createOrderPanel(rs);
                orderListPanel.add(orderPanel);
                orderListPanel.add(Box.createVerticalStrut(15));
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "加载订单失败：" + ex.getMessage());
            ex.printStackTrace();
        }

        JScrollPane scrollPane = new JScrollPane(orderListPanel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        contentPanel.setLayout(new BorderLayout());
        contentPanel.add(titlePanel, BorderLayout.NORTH);
        contentPanel.add(scrollPane, BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private JPanel createOrderPanel(ResultSet rs) throws SQLException {
        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        panel.setBackground(Color.WHITE);

        // 创建左侧信息面板
        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setBackground(Color.WHITE);

        // 电影名称（大字体）
        JLabel movieLabel = new JLabel(rs.getString("movie_name"));
        movieLabel.setFont(new Font("宋体", Font.BOLD, 16));
        infoPanel.add(movieLabel);
        infoPanel.add(Box.createVerticalStrut(10));

        // 影院和影厅信息
        JLabel cinemaLabel = new JLabel(rs.getString("cinema_name") + " - " + rs.getString("hall_name"));
        cinemaLabel.setForeground(new Color(100, 100, 100));
        infoPanel.add(cinemaLabel);
        infoPanel.add(Box.createVerticalStrut(5));

        // 放映时间
        Timestamp startTime = rs.getTimestamp("start_time");
        Timestamp endTime = rs.getTimestamp("end_time");
        String timeStr = String.format("%s - %s",
            new java.text.SimpleDateFormat("MM-dd HH:mm").format(startTime),
            new java.text.SimpleDateFormat("HH:mm").format(endTime));
        JLabel timeLabel = new JLabel(timeStr);
        timeLabel.setForeground(new Color(100, 100, 100));
        infoPanel.add(timeLabel);
        infoPanel.add(Box.createVerticalStrut(5));

        // 座位信息
        JLabel seatsLabel = new JLabel("座位：" + rs.getString("seats"));
        seatsLabel.setForeground(new Color(100, 100, 100));
        infoPanel.add(seatsLabel);

        panel.add(infoPanel, BorderLayout.CENTER);

        // 创建右侧状态面板
        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        statusPanel.setBackground(Color.WHITE);
        
        String status = rs.getString("status");
        JLabel statusLabel = new JLabel(status);
        statusLabel.setForeground(getStatusColor(status));
        statusLabel.setFont(new Font("宋体", Font.BOLD, 14));
        statusPanel.add(statusLabel);

        panel.add(statusPanel, BorderLayout.EAST);

        return panel;
    }

    private Color getStatusColor(String status) {
        switch (status) {
            case "已支付": return new Color(50, 205, 50);     // 绿色
            case "未支付": return new Color(255, 140, 0);     // 橙色
            case "已取消": return new Color(169, 169, 169);   // 灰色
            default: return Color.BLACK;
        }
    }

    private void showMyComments() {
        contentPanel.removeAll();
        
        // 创建标题面板
        JPanel titlePanel = new JPanel(new BorderLayout());
        JLabel titleLabel = new JLabel("我的评论", SwingConstants.CENTER);
        titleLabel.setFont(new Font("宋体", Font.BOLD, 24));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        titlePanel.add(titleLabel, BorderLayout.CENTER);

        // 创建评论列表面板
        JPanel commentListPanel = new JPanel();
        commentListPanel.setLayout(new BoxLayout(commentListPanel, BoxLayout.Y_AXIS));
        commentListPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                     "SELECT c.*, m.name as movie_name, m.type as movie_type, " +
                     "m.director, m.release_date, u1.nickname as nickname, " +
                     "pc.content as parent_content, u2.nickname as parent_nickname " +
                     "FROM comment c " +
                     "JOIN user u1 ON c.user_id = u1.id " +
                     "JOIN movie m ON c.movie_id = m.id " +
                     "LEFT JOIN comment pc ON c.parent_id = pc.id " +
                     "LEFT JOIN user u2 ON pc.user_id = u2.id " +
                     "WHERE c.user_id = ? " +
                     "ORDER BY c.created_at DESC")) {
            
            pstmt.setInt(1, currentUser.getId());
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                JPanel commentPanel = createCommentPanel(rs);
                commentListPanel.add(commentPanel);
                commentListPanel.add(Box.createVerticalStrut(15));
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "加载评论失败：" + ex.getMessage());
            ex.printStackTrace();
        }

        JScrollPane scrollPane = new JScrollPane(commentListPanel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        contentPanel.setLayout(new BorderLayout());
        contentPanel.add(titlePanel, BorderLayout.NORTH);
        contentPanel.add(scrollPane, BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private JPanel createCommentPanel(ResultSet rs) throws SQLException {
        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        panel.setBackground(Color.WHITE);

        // 创建用户信息和时间面板
        JPanel headerPanel = new JPanel(new BorderLayout(10, 0));
        headerPanel.setBackground(Color.WHITE);

        // 用户信息（左侧）
        final String displayName = rs.getString("nickname");
        JLabel userLabel = new JLabel(displayName);
        userLabel.setFont(new Font("宋体", Font.BOLD, 14));
        headerPanel.add(userLabel, BorderLayout.WEST);

        // 评论时间（右侧）
        JLabel timeLabel = new JLabel(new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm")
            .format(rs.getTimestamp("created_at")));
        timeLabel.setForeground(new Color(150, 150, 150));
        headerPanel.add(timeLabel, BorderLayout.EAST);

        panel.add(headerPanel, BorderLayout.NORTH);

        // 如果是回复评论，显示原评论内容
        String parentContent = rs.getString("parent_content");
        String parentNickname = rs.getString("parent_nickname");
        if (parentContent != null && parentNickname != null) {
            JPanel replyPanel = new JPanel(new BorderLayout());
            replyPanel.setBackground(new Color(245, 245, 245));
            replyPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 3, 0, 0, new Color(180, 180, 180)),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
            ));
            
            JLabel replyLabel = new JLabel("回复 @" + parentNickname + "：" + parentContent);
            replyLabel.setForeground(new Color(100, 100, 100));
            replyPanel.add(replyLabel, BorderLayout.CENTER);
            
            panel.add(replyPanel, BorderLayout.CENTER);
        }

        // 评论内容
        JTextArea contentArea = new JTextArea(rs.getString("content"));
        contentArea.setEditable(false);
        contentArea.setLineWrap(true);
        contentArea.setWrapStyleWord(true);
        contentArea.setBackground(Color.WHITE);
        contentArea.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        contentArea.setFont(new Font("宋体", Font.PLAIN, 14));

        // 创建评论内容和操作按钮面板
        JPanel contentPanel = new JPanel(new BorderLayout(10, 10));
        contentPanel.setBackground(Color.WHITE);
        contentPanel.add(contentArea, BorderLayout.CENTER);

        // 创建操作按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setBackground(Color.WHITE);

        try {
            // 回复按钮
            JButton replyButton = createStyledButton("回复", primaryColor);
            final int movieId = rs.getInt("movie_id");
            final int commentId = rs.getInt("id");
            replyButton.addActionListener(e -> showReplyDialog(movieId, commentId, displayName));
            buttonPanel.add(replyButton);

            // 如果是当前用户的评论，显示编辑和删除按钮
            if (rs.getInt("user_id") == currentUser.getId()) {
                // 保存按钮（初始时隐藏）
                JButton saveButton = createStyledButton("保存", primaryColor);
                saveButton.setVisible(false);
                saveButton.addActionListener(e -> {
                    String newContent = contentArea.getText().trim();
                    if (newContent.isEmpty()) {
                        JOptionPane.showMessageDialog(null, "评论内容不能为空！");
                        return;
                    }
                    updateComment(commentId, newContent);
                    contentArea.setEditable(false);
                    saveButton.setVisible(false);
                });

                // 编辑按钮
                JButton editButton = createStyledButton("编辑", primaryColor);
                editButton.addActionListener(e -> {
                    contentArea.setEditable(true);
                    contentArea.requestFocus();
                    saveButton.setVisible(true);
                });
                
                // 删除按钮
                JButton deleteButton = createStyledButton("删除", dangerColor);
                deleteButton.setForeground(Color.WHITE);
                deleteButton.addActionListener(e -> {
                    int confirm = JOptionPane.showConfirmDialog(
                        null,
                        "确定要删除这条评论吗？",
                        "确认删除",
                        JOptionPane.YES_NO_OPTION
                    );
                    
                    if (confirm == JOptionPane.YES_OPTION) {
                        deleteComment(commentId);
                        loadMovieComments(movieId, (JPanel)panel.getParent());
                    }
                });

                buttonPanel.add(saveButton);
                buttonPanel.add(editButton);
                buttonPanel.add(deleteButton);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(null, "加载评论操作失败：" + ex.getMessage());
        }

        contentPanel.add(buttonPanel, BorderLayout.SOUTH);
        panel.add(contentPanel, BorderLayout.SOUTH);

        return panel;
    }

    private void updateComment(int commentId, String content) {
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                     "UPDATE comment SET content = ? WHERE id = ? AND user_id = ?")) {
            
            pstmt.setString(1, content);
            pstmt.setInt(2, commentId);
            pstmt.setInt(3, currentUser.getId());
            
            int result = pstmt.executeUpdate();
            if (result > 0) {
                JOptionPane.showMessageDialog(this, "评论更新成功！");
                showMyComments(); // 刷新评论列表
            } else {
                JOptionPane.showMessageDialog(this, "评论更新失败！");
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "更新失败：" + ex.getMessage());
            ex.printStackTrace();
        }
    }

    private void deleteComment(int commentId) {
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                     "DELETE FROM comment WHERE id = ? AND user_id = ?")) {
            
            pstmt.setInt(1, commentId);
            pstmt.setInt(2, currentUser.getId());
            
            int result = pstmt.executeUpdate();
            if (result > 0) {
                JOptionPane.showMessageDialog(this, "评论删除成功！");
                showMyComments(); // 刷新评论列表
            } else {
                JOptionPane.showMessageDialog(this, "评论删除失败！");
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "删除失败：" + ex.getMessage());
            ex.printStackTrace();
        }
    }

    // 在电影详情页面添加评论的方法
    private void addComment(int movieId, String content, Integer parentId) {
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                     "INSERT INTO comment (user_id, movie_id, content, parent_id) VALUES (?, ?, ?, ?)")) {
            
            pstmt.setInt(1, currentUser.getId());
            pstmt.setInt(2, movieId);
            pstmt.setString(3, content);
            if (parentId != null) {
                pstmt.setInt(4, parentId);
            } else {
                pstmt.setNull(4, Types.INTEGER);
            }
            
            int result = pstmt.executeUpdate();
            if (result > 0) {
                JOptionPane.showMessageDialog(this, "评论发布成功！");
            } else {
                JOptionPane.showMessageDialog(this, "评论发布失败！");
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "发布失败：" + ex.getMessage());
            ex.printStackTrace();
        }
    }

    private void showPersonalInfo() {
        contentPanel.removeAll();
        
        // 创建主面板，使用 MigLayout 进行布局
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // 创建标题
        JLabel titleLabel = new JLabel("个人信息管理", SwingConstants.CENTER);
        titleLabel.setFont(new Font("宋体", Font.BOLD, 24));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        // 创建信息面板
        JPanel infoPanel = new JPanel(new GridBagLayout());
        infoPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);

        // 用户名（不可修改）
        addFormField(infoPanel, gbc, 0, "用户名：", 
            new JLabel(currentUser.getUsername()));

        // 昵称
        JTextField nicknameField = new JTextField(currentUser.getNickname(), 20);
        addFormField(infoPanel, gbc, 1, "昵称：", nicknameField);

        // 手机号
        JTextField phoneField = new JTextField(currentUser.getPhone(), 20);
        addFormField(infoPanel, gbc, 2, "手机号：", phoneField);

        // 邮箱
        JTextField emailField = new JTextField(currentUser.getEmail(), 20);
        addFormField(infoPanel, gbc, 3, "邮箱：", emailField);

        // 会员状态（不可修改）
        addFormField(infoPanel, gbc, 4, "会员状态：", 
            new JLabel(currentUser.isVip() ? "会员" : "普通用户"));

        mainPanel.add(infoPanel, BorderLayout.CENTER);

        // 创建按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));

        JButton saveButton = new JButton("保存修改");
        saveButton.setPreferredSize(new Dimension(100, 35));
        saveButton.addActionListener(e -> {
            // 验证输入
            if (!validateInput(nicknameField.getText(), phoneField.getText(), emailField.getText())) {
                return;
            }
            
            // 更新信息
            updatePersonalInfo(
                nicknameField.getText(),
                phoneField.getText(),
                emailField.getText()
            );
        });

        buttonPanel.add(saveButton);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        contentPanel.add(mainPanel);
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void addFormField(JPanel panel, GridBagConstraints gbc, int row, 
                            String labelText, JComponent field) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 1;
        gbc.anchor = GridBagConstraints.EAST;
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("宋体", Font.PLAIN, 14));
        panel.add(label, gbc);

        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.WEST;
        field.setFont(new Font("宋体", Font.PLAIN, 14));
        panel.add(field, gbc);
    }

    private boolean validateInput(String nickname, String phone, String email) {
        if (nickname.isEmpty()) {
            JOptionPane.showMessageDialog(this, "昵称不能为空！");
            return false;
        }

        // 验证手机号格式
        if (!phone.isEmpty() && !phone.matches("^1[3-9]\\d{9}$")) {
            JOptionPane.showMessageDialog(this, "请输入正确的手机号码！");
            return false;
        }

        // 验证邮箱格式
        if (!email.isEmpty() && !email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            JOptionPane.showMessageDialog(this, "请输入正确的邮箱地址！");
            return false;
        }

        return true;
    }

    private void updatePersonalInfo(String nickname, String phone, String email) {
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                     "UPDATE user SET nickname = ?, phone = ?, email = ? WHERE id = ?")) {
            
            pstmt.setString(1, nickname);
            pstmt.setString(2, phone);
            pstmt.setString(3, email);
            pstmt.setInt(4, currentUser.getId());
            
            int result = pstmt.executeUpdate();
            if (result > 0) {
                // 更新当前用户对象的信息
                currentUser.setNickname(nickname);
                currentUser.setPhone(phone);
                currentUser.setEmail(email);
                
                JOptionPane.showMessageDialog(this, "个人信息更新成功！");
            } else {
                JOptionPane.showMessageDialog(this, "个人信息更新失败！");
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "更新失败：" + ex.getMessage());
            ex.printStackTrace();
        }
    }

    private void logout() {
        new LoginFrame().setVisible(true);
        dispose();
    }

    private void loadMovieComments(int movieId, JPanel commentListPanel) {
        commentListPanel.removeAll();

        // 创建评论列表
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                     "SELECT c.*, m.name as movie_name, " +
                     "u1.nickname as nickname, " +
                     "pc.content as parent_content, u2.nickname as parent_nickname " +
                     "FROM comment c " +
                     "JOIN user u1 ON c.user_id = u1.id " +
                     "JOIN movie m ON c.movie_id = m.id " +
                     "LEFT JOIN comment pc ON c.parent_id = pc.id " +
                     "LEFT JOIN user u2 ON pc.user_id = u2.id " +
                     "WHERE c.movie_id = ? " +
                     "ORDER BY c.created_at DESC")) {
            
            pstmt.setInt(1, movieId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                JPanel commentPanel = createCommentPanel(rs);
                commentListPanel.add(commentPanel);
                commentListPanel.add(Box.createVerticalStrut(15));
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(null, "加载评论失败：" + ex.getMessage());
            ex.printStackTrace();
        }

        // 添加评论输入框
        JPanel addCommentPanel = new JPanel(new BorderLayout(5, 5));
        addCommentPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        
        JTextArea commentArea = new JTextArea(3, 40);
        commentArea.setLineWrap(true);
        commentArea.setWrapStyleWord(true);
        commentArea.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        
        JButton submitButton = new JButton("发表评论");
        submitButton.setPreferredSize(new Dimension(100, 35));
        submitButton.addActionListener(e -> {
            String content = commentArea.getText().trim();
            if (content.isEmpty()) {
                JOptionPane.showMessageDialog(null, "评论内容不能为空！");
                return;
            }
            addComment(movieId, content, null);
            commentArea.setText("");
            loadMovieComments(movieId, commentListPanel); // 刷新评论列表
        });

        addCommentPanel.add(new JScrollPane(commentArea), BorderLayout.CENTER);
        addCommentPanel.add(submitButton, BorderLayout.EAST);
        
        commentListPanel.add(addCommentPanel);
        
        commentListPanel.revalidate();
        commentListPanel.repaint();
    }

    private void showReplyDialog(int movieId, int parentId, String parentUsername) {
        JDialog dialog = new JDialog(this, "回复评论", true);
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel replyLabel = new JLabel("回复 @" + parentUsername + "：");
        panel.add(replyLabel, BorderLayout.NORTH);

        JTextArea contentArea = new JTextArea();
        contentArea.setLineWrap(true);
        contentArea.setWrapStyleWord(true);
        panel.add(new JScrollPane(contentArea), BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton submitButton = createStyledButton("发表回复", primaryColor);
        submitButton.addActionListener(e -> {
            String content = contentArea.getText().trim();
            if (content.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "回复内容不能为空！");
                return;
            }
            
            addComment(movieId, content, parentId);
            dialog.dispose();
            // 刷新电影详情页面
            showMovieDetails(movieId);
        });
        buttonPanel.add(submitButton);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        dialog.add(panel);
        dialog.setVisible(true);
    }

    private void showMyFavorites() {
        contentPanel.removeAll();
        
        // 创建标题面板
        JPanel titlePanel = new JPanel(new BorderLayout());
        JLabel titleLabel = new JLabel("我的收藏", SwingConstants.CENTER);
        titleLabel.setFont(new Font("宋体", Font.BOLD, 24));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        titlePanel.add(titleLabel, BorderLayout.CENTER);

        // 创建收藏列表面板
        JPanel favoriteListPanel = new JPanel(new GridLayout(0, 2, 15, 15));
        favoriteListPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        favoriteListPanel.setBackground(Color.WHITE);

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                     "SELECT m.*, f.created_at as favorite_time " +
                     "FROM movie m " +
                     "JOIN favorite f ON m.id = f.movie_id " +
                     "WHERE f.user_id = ? " +
                     "ORDER BY f.created_at DESC")) {
            
            pstmt.setInt(1, currentUser.getId());
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                JPanel movieCard = createFavoriteMovieCard(rs);
                favoriteListPanel.add(movieCard);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "加载收藏失败：" + ex.getMessage());
            ex.printStackTrace();
        }

        JScrollPane scrollPane = new JScrollPane(favoriteListPanel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        contentPanel.setLayout(new BorderLayout());
        contentPanel.add(titlePanel, BorderLayout.NORTH);
        contentPanel.add(scrollPane, BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private JPanel createFavoriteMovieCard(ResultSet rs) throws SQLException {
        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        panel.setBackground(Color.WHITE);

        // 创建电影信息面板
        JPanel movieInfoPanel = new JPanel();
        movieInfoPanel.setLayout(new BoxLayout(movieInfoPanel, BoxLayout.Y_AXIS));
        movieInfoPanel.setBackground(Color.WHITE);

        // 电影名称（大字体）
        JLabel nameLabel = new JLabel(rs.getString("name"));
        nameLabel.setFont(new Font("宋体", Font.BOLD, 16));
        movieInfoPanel.add(nameLabel);
        movieInfoPanel.add(Box.createVerticalStrut(10));

        // 电影类型
        JLabel typeLabel = new JLabel("类型：" + rs.getString("type"));
        typeLabel.setForeground(new Color(100, 100, 100));
        movieInfoPanel.add(typeLabel);
        movieInfoPanel.add(Box.createVerticalStrut(5));

        // 导演
        JLabel directorLabel = new JLabel("导演：" + rs.getString("director"));
        directorLabel.setForeground(new Color(100, 100, 100));
        movieInfoPanel.add(directorLabel);
        movieInfoPanel.add(Box.createVerticalStrut(5));

        // 上映日期
        JLabel dateLabel = new JLabel("上映日期：" + rs.getDate("release_date"));
        dateLabel.setForeground(new Color(100, 100, 100));
        movieInfoPanel.add(dateLabel);
        movieInfoPanel.add(Box.createVerticalStrut(5));

        // 收藏时间
        JLabel favoriteTimeLabel = new JLabel("收藏于：" + 
            new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm")
                .format(rs.getTimestamp("favorite_time")));
        favoriteTimeLabel.setForeground(new Color(150, 150, 150));
        movieInfoPanel.add(favoriteTimeLabel);

        panel.add(movieInfoPanel, BorderLayout.CENTER);

        // 创建按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setBackground(Color.WHITE);

        // 查看详情按钮
        JButton detailsButton = createStyledButton("查看详情", primaryColor);
        final int movieIdFinal = rs.getInt("id");
        detailsButton.addActionListener(e -> showMovieDetails(movieIdFinal));

        // 取消收藏按钮
        JButton unfavoriteButton = createStyledButton("取消收藏", dangerColor);
        unfavoriteButton.addActionListener(e -> {
            toggleFavorite(movieIdFinal, unfavoriteButton);
            showMyFavorites(); // 刷新收藏列表
        });

        buttonPanel.add(detailsButton);
        buttonPanel.add(unfavoriteButton);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }
} 