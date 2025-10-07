import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.SimpleDateFormat;
import java.util.List;

public class MovieSearchPanel extends JPanel {
    private MovieService movieService;
    private FavoriteService favoriteService;
    private JTable movieTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private JComboBox<String> typeComboBox;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
    private User currentUser;
    
    public MovieSearchPanel(User user) {
        this.currentUser = user;
        movieService = new MovieService();
        favoriteService = new FavoriteService();
        initComponents();
        loadMovieData();
    }
    
    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // 顶部搜索和按钮面板
        JPanel topPanel = new JPanel(new BorderLayout(10, 0));
        
        // 搜索面板
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchField = new JTextField(15);
        typeComboBox = new JComboBox<>(new String[]{"全部类型", "科幻", "动作", "喜剧", "爱情", "恐怖", "历史", "战争", "动画"});
        JButton searchButton = new JButton("搜索");
        
        searchPanel.add(new JLabel("电影名称："));
        searchPanel.add(searchField);
        searchPanel.add(new JLabel("类型："));
        searchPanel.add(typeComboBox);
        searchPanel.add(searchButton);
        
        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton refreshButton = new JButton("刷新");
        buttonPanel.add(refreshButton);
        
        topPanel.add(searchPanel, BorderLayout.WEST);
        topPanel.add(buttonPanel, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);
        
        // 创建表格
        String[] columnNames = {"ID", "电影名称", "类型", "时长(分钟)", "上映日期", "价格", "VIP价格"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        movieTable = new JTable(tableModel);
        movieTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // 设置表格列宽
        movieTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        movieTable.getColumnModel().getColumn(1).setPreferredWidth(200);
        movieTable.getColumnModel().getColumn(2).setPreferredWidth(100);
        movieTable.getColumnModel().getColumn(3).setPreferredWidth(80);
        movieTable.getColumnModel().getColumn(4).setPreferredWidth(100);
        movieTable.getColumnModel().getColumn(5).setPreferredWidth(80);
        movieTable.getColumnModel().getColumn(6).setPreferredWidth(80);
        
        // 添加表格双击事件
        movieTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int selectedRow = movieTable.getSelectedRow();
                    if (selectedRow >= 0) {
                        int movieId = (int) movieTable.getValueAt(selectedRow, 0);
                        showMovieDetails(movieId);
                    }
                }
            }
        });
        
        // 添加表格右键菜单
        JPopupMenu popupMenu = new JPopupMenu();
        JMenuItem detailsItem = new JMenuItem("查看详情");
        JMenuItem favoriteItem = new JMenuItem("收藏电影");
        popupMenu.add(detailsItem);
        popupMenu.add(favoriteItem);
        
        movieTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseReleased(MouseEvent e) {
                if (e.isPopupTrigger()) {
                    int row = movieTable.rowAtPoint(e.getPoint());
                    if (row >= 0) {
                        movieTable.setRowSelectionInterval(row, row);
                        
                        // 根据收藏状态更新菜单项
                        int movieId = (int) movieTable.getValueAt(row, 0);
                        try {
                            boolean isFavorite = favoriteService.isFavorite(currentUser.getId(), movieId);
                            favoriteItem.setText(isFavorite ? "取消收藏" : "收藏电影");
                        } catch (Exception ex) {
                            favoriteItem.setText("收藏电影");
                        }
                        
                        popupMenu.show(e.getComponent(), e.getX(), e.getY());
                    }
                }
            }
        });
        
        // 添加按钮事件监听
        detailsItem.addActionListener(e -> {
            int selectedRow = movieTable.getSelectedRow();
            if (selectedRow >= 0) {
                int movieId = (int) movieTable.getValueAt(selectedRow, 0);
                showMovieDetails(movieId);
            }
        });
        
        favoriteItem.addActionListener(e -> {
            int selectedRow = movieTable.getSelectedRow();
            if (selectedRow >= 0) {
                int movieId = (int) movieTable.getValueAt(selectedRow, 0);
                toggleFavorite(movieId);
            }
        });
        
        refreshButton.addActionListener(e -> loadMovieData());
        searchButton.addActionListener(e -> searchMovies());
        
        // 添加表格到滚动面板
        JScrollPane scrollPane = new JScrollPane(movieTable);
        add(scrollPane, BorderLayout.CENTER);
    }
    
    private void loadMovieData() {
        try {
            List<Movie> movies = movieService.getAllMovies();
            updateTableData(movies);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "加载电影数据失败：" + e.getMessage());
        }
    }
    
    private void updateTableData(List<Movie> movies) {
        tableModel.setRowCount(0);
        for (Movie movie : movies) {
            Object[] rowData = {
                movie.getId(),
                movie.getTitle(),
                movie.getType(),
                movie.getDuration(),
                dateFormat.format(movie.getReleaseDate()),
                movie.getPrice(),
                movie.getVipPrice()
            };
            tableModel.addRow(rowData);
        }
    }
    
    private void showMovieDetails(int movieId) {
        try {
            Movie movie = movieService.getMovieById(movieId);
            if (movie != null) {
                JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "电影详情", true);
                dialog.setSize(600, 500);
                dialog.setLocationRelativeTo(this);
                
                MovieDetailsPanel detailsPanel = new MovieDetailsPanel(movie, currentUser);
                dialog.add(detailsPanel);
                
                dialog.setVisible(true);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "获取电影详情失败：" + e.getMessage());
        }
    }
    
    private void toggleFavorite(int movieId) {
        try {
            boolean isFavorite = favoriteService.isFavorite(currentUser.getId(), movieId);
            if (isFavorite) {
                if (favoriteService.removeFavorite(currentUser.getId(), movieId)) {
                    JOptionPane.showMessageDialog(this, "已取消收藏！");
                } else {
                    JOptionPane.showMessageDialog(this, "取消收藏失败！");
                }
            } else {
                if (favoriteService.addFavorite(currentUser.getId(), movieId)) {
                    JOptionPane.showMessageDialog(this, "收藏成功！");
                } else {
                    JOptionPane.showMessageDialog(this, "收藏失败！");
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "操作失败：" + e.getMessage());
        }
    }
    
    private void searchMovies() {
        String title = searchField.getText().trim();
        String type = (String) typeComboBox.getSelectedItem();
        
        try {
            List<Movie> movies = movieService.getAllMovies();
            
            // 根据电影名称过滤
            if (!title.isEmpty()) {
                movies.removeIf(movie -> 
                    !movie.getTitle().toLowerCase().contains(title.toLowerCase())
                );
            }
            
            // 根据类型过滤
            if (!"全部类型".equals(type)) {
                movies.removeIf(movie -> 
                    !type.equals(movie.getType())
                );
            }
            
            updateTableData(movies);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "搜索失败：" + e.getMessage());
        }
    }
}