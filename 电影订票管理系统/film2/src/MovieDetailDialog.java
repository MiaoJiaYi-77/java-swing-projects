import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;

public class MovieDetailDialog extends JDialog {
    private Movie movie;
    private User currentUser;
    private MainFrame mainFrame;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
    
    public MovieDetailDialog(Frame owner, Movie movie, User currentUser) {
        super(owner, "电影详情", true);
        this.movie = movie;
        this.currentUser = currentUser;
        this.mainFrame = (MainFrame) owner;
        
        initComponents();
        setSize(400, 500);
        setLocationRelativeTo(owner);
    }
    
    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        
        // 创建内容面板
        JPanel contentPanel = new JPanel(new GridBagLayout());
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(0, 0, 20, 0);
        
        // 标题
        JLabel titleLabel = new JLabel(movie.getTitle());
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 24));
        contentPanel.add(titleLabel, gbc);
        
        // 电影信息
        gbc.gridy++;
        gbc.gridwidth = 1;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(5, 5, 5, 5);
        
        addField(contentPanel, gbc, "类型:", movie.getType());
        addField(contentPanel, gbc, "时长:", movie.getDuration() + " 分钟");
        addField(contentPanel, gbc, "上映日期:", dateFormat.format(movie.getReleaseDate()));
        addField(contentPanel, gbc, "价格:", "¥" + movie.getPrice());
        addField(contentPanel, gbc, "VIP价格:", "¥" + movie.getVipPrice());
        addField(contentPanel, gbc, "收藏数:", String.valueOf(movie.getFavoriteCount()));
        
        // 描述
        gbc.gridy++;
        gbc.gridwidth = 2;
        contentPanel.add(new JLabel("描述:"), gbc);
        
        gbc.gridy++;
        JTextArea descArea = new JTextArea(movie.getDescription());
        descArea.setWrapStyleWord(true);
        descArea.setLineWrap(true);
        descArea.setEditable(false);
        descArea.setBackground(null);
        descArea.setRows(4);
        
        JScrollPane scrollPane = new JScrollPane(descArea);
        scrollPane.setPreferredSize(new Dimension(300, 100));
        contentPanel.add(scrollPane, gbc);
        
        add(contentPanel, BorderLayout.CENTER);
        
        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        
        JButton commentButton = new JButton("查看评论");
        JButton buyButton = new JButton("购买影票");
        JButton favoriteButton = new JButton(movie.isFavorited() ? "取消收藏" : "收藏");
        JButton closeButton = new JButton("关闭");
        
        buttonPanel.add(commentButton);
        buttonPanel.add(buyButton);
        buttonPanel.add(favoriteButton);
        buttonPanel.add(closeButton);
        
        // 添加按钮事件
        commentButton.addActionListener(e -> {
            dispose(); // 关闭当前对话框
            // 跳转到评论界面，并传递当前电影ID
            mainFrame.showPanel("myComments");
            // 如果有MyCommentsPanel并支持加载指定电影评论，可以在此处调用相关方法
            Component currentPanel = mainFrame.getCurrentPanel();
            if (currentPanel instanceof MyCommentsPanel) {
                ((MyCommentsPanel) currentPanel).selectMovieById(movie.getId());
            }
        });
        
        buyButton.addActionListener(e -> {
            dispose(); // 关闭当前对话框
            mainFrame.showPanel("myOrders"); // 跳转到订单界面
            // 如果是MyOrdersPanel，则自动打开购票对话框
            Component currentPanel = mainFrame.getCurrentPanel();
            if (currentPanel instanceof MyOrdersPanel) {
                ((MyOrdersPanel) currentPanel).showBuyTicketDialog();
            }
        });
        
        favoriteButton.addActionListener(e -> {
            try {
                boolean success;
                if (movie.isFavorited()) {
                    success = new FavoriteService().removeFavorite(currentUser.getId(), movie.getId());
                    if (success) {
                        movie.setFavorited(false);
                        favoriteButton.setText("收藏");
                    }
                } else {
                    success = new FavoriteService().addFavorite(currentUser.getId(), movie.getId());
                    if (success) {
                        movie.setFavorited(true);
                        favoriteButton.setText("取消收藏");
                    }
                }
                
                if (!success) {
                    JOptionPane.showMessageDialog(this, 
                        movie.isFavorited() ? "取消收藏失败" : "收藏失败", 
                        "错误", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, 
                    "操作失败：" + ex.getMessage(), 
                    "错误", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        closeButton.addActionListener(e -> dispose());
        
        add(buttonPanel, BorderLayout.SOUTH);
    }
    
    private void addField(JPanel panel, GridBagConstraints gbc, String label, String value) {
        panel.add(new JLabel(label), gbc);
        gbc.gridx = 1;
        panel.add(new JLabel(value), gbc);
        gbc.gridx = 0;
        gbc.gridy++;
    }
} 