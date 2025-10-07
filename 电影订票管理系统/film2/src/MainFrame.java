import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {
    private User currentUser;
    private JPanel contentPanel;
    private CardLayout cardLayout;

    public MainFrame(User user) {
        this.currentUser = user;
        initComponents();
    }

    private void initComponents() {
        setTitle("电影订票管理系统");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 800);
        setLocationRelativeTo(null);

        // 创建主面板，使用BorderLayout布局
        JPanel mainPanel = new JPanel(new BorderLayout());

        // 创建左侧导航栏
        JPanel navPanel = createNavPanel();
        mainPanel.add(navPanel, BorderLayout.WEST);

        // 创建内容面板，使用CardLayout布局
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        mainPanel.add(contentPanel, BorderLayout.CENTER);

        // 添加内容面板
        addContentPanels();

        add(mainPanel);
    }

    private JPanel createNavPanel() {
        JPanel navPanel = new JPanel();
        navPanel.setPreferredSize(new Dimension(200, 0));
        navPanel.setBackground(new Color(51, 51, 51));
        navPanel.setLayout(new BoxLayout(navPanel, BoxLayout.Y_AXIS));

        // 添加用户信息面板
        JPanel userInfoPanel = new JPanel();
        userInfoPanel.setBackground(new Color(51, 51, 51));
        userInfoPanel.setLayout(new BoxLayout(userInfoPanel, BoxLayout.Y_AXIS));
        
        JLabel welcomeLabel = new JLabel("欢迎, " + currentUser.getNickname());
        welcomeLabel.setForeground(Color.WHITE);
        welcomeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        userInfoPanel.add(welcomeLabel);
        
        JLabel typeLabel = new JLabel("(" + currentUser.getUserType().getDescription() + ")");
        typeLabel.setForeground(Color.WHITE);
        typeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        userInfoPanel.add(typeLabel);
        
        navPanel.add(userInfoPanel);
        navPanel.add(Box.createVerticalStrut(20));

        // 添加导航按钮
        addNavButton(navPanel, "个人信息", "userInfo");
        addNavButton(navPanel, "电影查询", "movieSearch");
        
        if (currentUser.getUserType() != User.UserType.ADMIN) {
            addNavButton(navPanel, "我的订单", "myOrders");
            addNavButton(navPanel, "我的评论", "myComments");
            addNavButton(navPanel, "我的收藏", "myFavorites");
        }
        
        if (currentUser.getUserType() == User.UserType.ADMIN) {
            addNavButton(navPanel, "用户管理", "userManage");
            addNavButton(navPanel, "影院管理", "cinemaManage");
            addNavButton(navPanel, "影片管理", "movieManage");
            addNavButton(navPanel, "影厅管理", "hallManage");
            addNavButton(navPanel, "放映计划", "screeningManage");
            addNavButton(navPanel, "订单管理", "orderManage");
            addNavButton(navPanel, "评论管理", "commentManage");
            addNavButton(navPanel, "账单管理", "billManage");
        }

        // 添加退出按钮
        navPanel.add(Box.createVerticalGlue());
        addNavButton(navPanel, "退出系统", "logout");

        return navPanel;
    }

    private void addNavButton(JPanel navPanel, String text, String command) {
        JButton button = new JButton(text);
        button.setMaximumSize(new Dimension(180, 40));
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setBackground(new Color(51, 51, 51));
        button.setForeground(Color.WHITE);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setActionCommand(command);
        
        button.addActionListener(e -> {
            switch (e.getActionCommand()) {
                case "logout":
                    handleLogout();
                    break;
                default:
                    showPanel(e.getActionCommand());
            }
        });
        
        navPanel.add(button);
        navPanel.add(Box.createVerticalStrut(10));
    }

    private void addContentPanels() {
        // 添加各个功能面板
        contentPanel.add(new UserInfoPanel(currentUser), "userInfo"); // 个人信息管理面板
        contentPanel.add(new MovieSearchPanel(currentUser), "movieSearch"); // 添加电影查询面板
        
        if (currentUser.getUserType() != User.UserType.ADMIN) {
            contentPanel.add(new MyOrdersPanel(currentUser), "myOrders"); // 添加我的订单面板
            contentPanel.add(new MyCommentsPanel(currentUser), "myComments"); // 添加我的评论面板
            contentPanel.add(new MyFavoritesPanel(currentUser), "myFavorites"); // 添加我的收藏面板
        }
        
        if (currentUser.getUserType() == User.UserType.ADMIN) {
            contentPanel.add(new UserManagePanel(), "userManage"); // 用户管理面板
            contentPanel.add(new CinemaManagePanel(), "cinemaManage"); // 影院管理面板
            contentPanel.add(new MovieManagePanel(), "movieManage"); // 添加电影管理面板
            contentPanel.add(new HallManagePanel(), "hallManage"); // 添加影厅管理面板
            contentPanel.add(new ScreeningManagePanel(), "screeningManage"); // 添加放映计划管理面板
            contentPanel.add(new OrderManagePanel(), "orderManage"); // 添加订单管理面板
            contentPanel.add(new CommentManagePanel(), "commentManage"); // 添加评论管理面板
            contentPanel.add(new BillManagePanel(currentUser), "billManage"); // 添加账单管理面板
        }
    }

    private void handleLogout() {
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "确定要退出系统吗？",
            "退出确认",
            JOptionPane.YES_NO_OPTION
        );
        
        if (confirm == JOptionPane.YES_OPTION) {
            dispose();
            new LoginFrame().setVisible(true);
        }
    }

    // 添加显示面板的方法
    public void showPanel(String panelName) {
        cardLayout.show(contentPanel, panelName);
    }
    
    // 添加获取当前面板的方法
    public Component getCurrentPanel() {
        for (Component comp : contentPanel.getComponents()) {
            if (comp.isVisible()) {
                return comp;
            }
        }
        return null;
    }
} 