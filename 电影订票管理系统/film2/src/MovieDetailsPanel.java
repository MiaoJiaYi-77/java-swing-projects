import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.text.SimpleDateFormat;

public class MovieDetailsPanel extends JPanel {
    private Movie movie;
    private User currentUser;
    private MovieService movieService;
    private FavoriteService favoriteService;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
    
    public MovieDetailsPanel(Movie movie, User user) {
        this.movie = movie;
        this.currentUser = user;
        this.movieService = new MovieService();
        this.favoriteService = new FavoriteService();
        
        initComponents();
    }
    
    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // 电影标题面板
        JPanel titlePanel = new JPanel(new BorderLayout());
        JLabel titleLabel = new JLabel(movie.getTitle());
        titleLabel.setFont(new Font("宋体", Font.BOLD, 24));
        titlePanel.add(titleLabel, BorderLayout.WEST);
        
        // 收藏按钮
        JButton favoriteButton = new JButton();
        try {
            boolean isFavorite = favoriteService.isFavorite(currentUser.getId(), movie.getId());
            updateFavoriteButton(favoriteButton, isFavorite);
        } catch (SQLException e) {
            favoriteButton.setText("收藏");
        }
        
        favoriteButton.addActionListener(e -> {
            try {
                boolean isFavorite = favoriteService.isFavorite(currentUser.getId(), movie.getId());
                if (isFavorite) {
                    favoriteService.removeFavorite(currentUser.getId(), movie.getId());
                    JOptionPane.showMessageDialog(this, "已取消收藏！");
                } else {
                    favoriteService.addFavorite(currentUser.getId(), movie.getId());
                    JOptionPane.showMessageDialog(this, "收藏成功！");
                }
                updateFavoriteButton(favoriteButton, !isFavorite);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "操作失败：" + ex.getMessage());
            }
        });
        
        titlePanel.add(favoriteButton, BorderLayout.EAST);
        add(titlePanel, BorderLayout.NORTH);
        
        // 电影信息面板
        JPanel infoPanel = new JPanel(new GridBagLayout());
        infoPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        
        // 电影类型
        gbc.gridx = 0; gbc.gridy = 0;
        infoPanel.add(new JLabel("类型："), gbc);
        gbc.gridx = 1;
        infoPanel.add(new JLabel(movie.getType()), gbc);
        
        // 电影时长
        gbc.gridx = 0; gbc.gridy = 1;
        infoPanel.add(new JLabel("时长："), gbc);
        gbc.gridx = 1;
        infoPanel.add(new JLabel(movie.getDuration() + " 分钟"), gbc);
        
        // 上映日期
        gbc.gridx = 0; gbc.gridy = 2;
        infoPanel.add(new JLabel("上映日期："), gbc);
        gbc.gridx = 1;
        infoPanel.add(new JLabel(dateFormat.format(movie.getReleaseDate())), gbc);
        
        // 价格
        gbc.gridx = 0; gbc.gridy = 3;
        infoPanel.add(new JLabel("价格："), gbc);
        gbc.gridx = 1;
        infoPanel.add(new JLabel("¥" + movie.getPrice()), gbc);
        
        // VIP价格
        gbc.gridx = 0; gbc.gridy = 4;
        infoPanel.add(new JLabel("VIP价格："), gbc);
        gbc.gridx = 1;
        infoPanel.add(new JLabel("¥" + movie.getVipPrice()), gbc);
        
        // 收藏数
        gbc.gridx = 0; gbc.gridy = 5;
        infoPanel.add(new JLabel("收藏数："), gbc);
        gbc.gridx = 1;
        infoPanel.add(new JLabel(String.valueOf(movie.getFavoriteCount())), gbc);
        
        // 描述
        gbc.gridx = 0; gbc.gridy = 6;
        infoPanel.add(new JLabel("描述："), gbc);
        gbc.gridx = 1;
        gbc.gridwidth = 2;
        
        JTextArea descriptionArea = new JTextArea(movie.getDescription());
        descriptionArea.setEditable(false);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        descriptionArea.setBackground(this.getBackground());
        JScrollPane descriptionScrollPane = new JScrollPane(descriptionArea);
        descriptionScrollPane.setPreferredSize(new Dimension(400, 100));
        infoPanel.add(descriptionScrollPane, gbc);
        
        add(infoPanel, BorderLayout.CENTER);
        
        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton buyTicketButton = new JButton("购买影票");
        JButton viewCommentsButton = new JButton("查看评论");
        
        buyTicketButton.addActionListener(e -> {
            JOptionPane.showMessageDialog(this, "请前往我的订单页面购买影票");
        });
        
        viewCommentsButton.addActionListener(e -> {
            JOptionPane.showMessageDialog(this, "请前往我的评论页面查看评论");
        });
        
        buttonPanel.add(viewCommentsButton);
        buttonPanel.add(buyTicketButton);
        
        add(buttonPanel, BorderLayout.SOUTH);
    }
    
    private void updateFavoriteButton(JButton button, boolean isFavorite) {
        if (isFavorite) {
            button.setText("取消收藏");
            button.setBackground(Color.LIGHT_GRAY);
        } else {
            button.setText("收藏");
            button.setBackground(null);
        }
    }
} 