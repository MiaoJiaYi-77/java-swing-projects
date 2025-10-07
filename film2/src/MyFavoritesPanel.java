import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.SimpleDateFormat;
import java.util.List;

public class MyFavoritesPanel extends JPanel {
    private FavoriteService favoriteService;
    private User currentUser;
    private JTable favoriteTable;
    private DefaultTableModel tableModel;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
    
    public MyFavoritesPanel(User user) {
        this.currentUser = user;
        this.favoriteService = new FavoriteService();
        initComponents();
        loadFavorites();
    }
    
    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // 标题
        JLabel titleLabel = new JLabel("我的收藏");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 18));
        add(titleLabel, BorderLayout.NORTH);
        
        // 创建表格
        String[] columnNames = {"ID", "电影名称", "类型", "时长", "上映日期", "价格", "VIP价格"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        favoriteTable = new JTable(tableModel);
        favoriteTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // 设置表格列宽
        favoriteTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        favoriteTable.getColumnModel().getColumn(1).setPreferredWidth(200);
        favoriteTable.getColumnModel().getColumn(2).setPreferredWidth(100);
        favoriteTable.getColumnModel().getColumn(3).setPreferredWidth(80);
        favoriteTable.getColumnModel().getColumn(4).setPreferredWidth(100);
        favoriteTable.getColumnModel().getColumn(5).setPreferredWidth(80);
        favoriteTable.getColumnModel().getColumn(6).setPreferredWidth(80);
        
        // 添加表格双击事件
        favoriteTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int row = favoriteTable.getSelectedRow();
                    if (row >= 0) {
                        int movieId = (int) favoriteTable.getValueAt(row, 0);
                        showMovieDetails(movieId);
                    }
                }
            }
        });
        
        // 添加表格右键菜单
        JPopupMenu popupMenu = new JPopupMenu();
        JMenuItem detailsItem = new JMenuItem("查看详情");
        JMenuItem unfavoriteItem = new JMenuItem("取消收藏");
        popupMenu.add(detailsItem);
        popupMenu.add(unfavoriteItem);
        
        favoriteTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseReleased(MouseEvent e) {
                if (e.isPopupTrigger()) {
                    int row = favoriteTable.rowAtPoint(e.getPoint());
                    if (row >= 0) {
                        favoriteTable.setRowSelectionInterval(row, row);
                        popupMenu.show(e.getComponent(), e.getX(), e.getY());
                    }
                }
            }
        });
        
        // 添加菜单项事件
        detailsItem.addActionListener(e -> {
            int selectedRow = favoriteTable.getSelectedRow();
            if (selectedRow >= 0) {
                int movieId = (int) favoriteTable.getValueAt(selectedRow, 0);
                showMovieDetails(movieId);
            }
        });
        
        unfavoriteItem.addActionListener(e -> {
            int selectedRow = favoriteTable.getSelectedRow();
            if (selectedRow >= 0) {
                int movieId = (int) favoriteTable.getValueAt(selectedRow, 0);
                String movieTitle = (String) favoriteTable.getValueAt(selectedRow, 1);
                removeFavorite(movieId, movieTitle);
            }
        });
        
        // 添加表格到滚动面板
        JScrollPane scrollPane = new JScrollPane(favoriteTable);
        add(scrollPane, BorderLayout.CENTER);
        
        // 底部按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton refreshButton = new JButton("刷新");
        buttonPanel.add(refreshButton);
        
        refreshButton.addActionListener(e -> loadFavorites());
        
        add(buttonPanel, BorderLayout.SOUTH);
    }
    
    private void loadFavorites() {
        try {
            List<Movie> favorites = favoriteService.getUserFavorites(currentUser.getId());
            updateTableData(favorites);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "加载收藏失败：" + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void updateTableData(List<Movie> movies) {
        tableModel.setRowCount(0);
        for (Movie movie : movies) {
            Object[] rowData = {
                movie.getId(),
                movie.getTitle(),
                movie.getType(),
                movie.getDuration() + " 分钟",
                dateFormat.format(movie.getReleaseDate()),
                "¥" + movie.getPrice(),
                "¥" + movie.getVipPrice()
            };
            tableModel.addRow(rowData);
        }
    }
    
    private void showMovieDetails(int movieId) {
        try {
            MovieService movieService = new MovieService();
            Movie movie = movieService.getMovieById(movieId);
            
            if (movie != null) {
                // 设置为已收藏
                movie.setFavorited(true);
                
                // 显示电影详情对话框
                MovieDetailDialog dialog = new MovieDetailDialog(
                    (Frame) SwingUtilities.getWindowAncestor(this), 
                    movie, 
                    currentUser
                );
                dialog.setVisible(true);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "获取电影详情失败：" + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void removeFavorite(int movieId, String movieTitle) {
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "确定要取消收藏 " + movieTitle + " 吗？",
            "确认取消收藏",
            JOptionPane.YES_NO_OPTION
        );
        
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                boolean success = favoriteService.removeFavorite(currentUser.getId(), movieId);
                if (success) {
                    loadFavorites();
                    JOptionPane.showMessageDialog(this, "已取消收藏", "成功", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, "取消收藏失败", "错误", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "操作失败：" + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
} 