import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class MovieManagePanel extends JPanel {
    private MovieService movieService;
    private JTable movieTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
    
    public MovieManagePanel() {
        movieService = new MovieService();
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
        searchField = new JTextField(20);
        JButton searchButton = new JButton("搜索");
        searchPanel.add(new JLabel("电影名称："));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        
        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton addButton = new JButton("添加电影");
        JButton refreshButton = new JButton("刷新");
        buttonPanel.add(addButton);
        buttonPanel.add(refreshButton);
        
        topPanel.add(searchPanel, BorderLayout.WEST);
        topPanel.add(buttonPanel, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);
        
        // 创建表格
        String[] columnNames = {"ID", "电影名称", "类型", "时长(分钟)", "价格", "VIP价格", "上映日期", "是否提前上映"};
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
        movieTable.getColumnModel().getColumn(3).setPreferredWidth(100);
        movieTable.getColumnModel().getColumn(4).setPreferredWidth(100);
        movieTable.getColumnModel().getColumn(5).setPreferredWidth(100);
        movieTable.getColumnModel().getColumn(6).setPreferredWidth(100);
        movieTable.getColumnModel().getColumn(7).setPreferredWidth(100);
        
        // 添加表格右键菜单
        JPopupMenu popupMenu = new JPopupMenu();
        JMenuItem editItem = new JMenuItem("编辑");
        JMenuItem deleteItem = new JMenuItem("删除");
        popupMenu.add(editItem);
        popupMenu.add(deleteItem);
        
        movieTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseReleased(MouseEvent e) {
                if (e.isPopupTrigger()) {
                    int row = movieTable.rowAtPoint(e.getPoint());
                    if (row >= 0) {
                        movieTable.setRowSelectionInterval(row, row);
                        popupMenu.show(e.getComponent(), e.getX(), e.getY());
                    }
                }
            }
        });
        
        // 添加按钮事件监听
        addButton.addActionListener(e -> showMovieDialog(null));
        editItem.addActionListener(e -> {
            int selectedRow = movieTable.getSelectedRow();
            if (selectedRow >= 0) {
                int movieId = (int) movieTable.getValueAt(selectedRow, 0);
                try {
                    Movie movie = movieService.getMovieById(movieId);
                    if (movie != null) {
                        showMovieDialog(movie);
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "获取电影信息失败：" + ex.getMessage());
                }
            }
        });
        deleteItem.addActionListener(e -> {
            int selectedRow = movieTable.getSelectedRow();
            if (selectedRow >= 0) {
                int movieId = (int) movieTable.getValueAt(selectedRow, 0);
                deleteMovie(movieId);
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
                movie.getPrice(),
                movie.getVipPrice(),
                dateFormat.format(movie.getReleaseDate()),
                movie.getIsPreview() ? "是" : "否"
            };
            tableModel.addRow(rowData);
        }
    }
    
    private void showMovieDialog(Movie movie) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), 
                                   movie == null ? "添加电影" : "编辑电影", true);
        dialog.setSize(400, 500);
        dialog.setLocationRelativeTo(this);
        
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // 创建表单组件
        JTextField titleField = new JTextField(20);
        JTextField typeField = new JTextField(20);
        JSpinner durationSpinner = new JSpinner(new SpinnerNumberModel(90, 1, 999, 1));
        JTextField priceField = new JTextField(20);
        JTextField vipPriceField = new JTextField(20);
        JTextField releaseDateField = new JTextField(20);
        JCheckBox previewCheckBox = new JCheckBox("提前上映");
        JTextArea descriptionArea = new JTextArea(5, 20);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        
        // 如果是编辑模式，填充现有数据
        if (movie != null) {
            titleField.setText(movie.getTitle());
            typeField.setText(movie.getType());
            durationSpinner.setValue(movie.getDuration());
            priceField.setText(movie.getPrice().toString());
            vipPriceField.setText(movie.getVipPrice().toString());
            releaseDateField.setText(dateFormat.format(movie.getReleaseDate()));
            previewCheckBox.setSelected(movie.getIsPreview());
            descriptionArea.setText(movie.getDescription());
        }
        
        // 添加组件到面板
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("电影名称："), gbc);
        gbc.gridx = 1;
        panel.add(titleField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("电影类型："), gbc);
        gbc.gridx = 1;
        panel.add(typeField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("时长(分钟)："), gbc);
        gbc.gridx = 1;
        panel.add(durationSpinner, gbc);
        
        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(new JLabel("价格："), gbc);
        gbc.gridx = 1;
        panel.add(priceField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 4;
        panel.add(new JLabel("VIP价格："), gbc);
        gbc.gridx = 1;
        panel.add(vipPriceField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 5;
        panel.add(new JLabel("上映日期："), gbc);
        gbc.gridx = 1;
        panel.add(releaseDateField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 6;
        gbc.gridwidth = 2;
        panel.add(previewCheckBox, gbc);
        
        gbc.gridx = 0; gbc.gridy = 7;
        panel.add(new JLabel("电影简介："), gbc);
        
        gbc.gridx = 0; gbc.gridy = 8;
        panel.add(new JScrollPane(descriptionArea), gbc);
        
        // 添加按钮
        JPanel buttonPanel = new JPanel();
        JButton saveButton = new JButton("保存");
        JButton cancelButton = new JButton("取消");
        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);
        
        gbc.gridx = 0; gbc.gridy = 9;
        panel.add(buttonPanel, gbc);
        
        // 添加按钮事件
        saveButton.addActionListener(e -> {
            try {
                // 验证输入
                String title = titleField.getText().trim();
                String type = typeField.getText().trim();
                int duration = (int) durationSpinner.getValue();
                BigDecimal price = new BigDecimal(priceField.getText().trim());
                BigDecimal vipPrice = new BigDecimal(vipPriceField.getText().trim());
                Date releaseDate = dateFormat.parse(releaseDateField.getText().trim());
                boolean isPreview = previewCheckBox.isSelected();
                String description = descriptionArea.getText().trim();
                
                if (title.isEmpty() || type.isEmpty() || description.isEmpty()) {
                    throw new IllegalArgumentException("请填写所有必填字段");
                }
                
                // 创建或更新电影对象
                Movie newMovie = movie == null ? new Movie() : movie;
                newMovie.setTitle(title);
                newMovie.setType(type);
                newMovie.setDuration(duration);
                newMovie.setPrice(price);
                newMovie.setVipPrice(vipPrice);
                newMovie.setReleaseDate(releaseDate);
                newMovie.setIsPreview(isPreview);
                newMovie.setDescription(description);
                
                boolean success;
                if (movie == null) {
                    success = movieService.addMovie(newMovie);
                } else {
                    success = movieService.updateMovie(newMovie);
                }
                
                if (success) {
                    dialog.dispose();
                    loadMovieData();
                    JOptionPane.showMessageDialog(this, "保存成功！");
                } else {
                    JOptionPane.showMessageDialog(this, "保存失败！");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "保存失败：" + ex.getMessage());
            }
        });
        
        cancelButton.addActionListener(e -> dialog.dispose());
        
        dialog.add(panel);
        dialog.setVisible(true);
    }
    
    private void deleteMovie(int movieId) {
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "确定要删除这部电影吗？",
            "删除确认",
            JOptionPane.YES_NO_OPTION
        );
        
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                if (movieService.deleteMovie(movieId)) {
                    loadMovieData();
                    JOptionPane.showMessageDialog(this, "删除成功！");
                } else {
                    JOptionPane.showMessageDialog(this, "删除失败！");
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "删除失败：" + e.getMessage());
            }
        }
    }
    
    private void searchMovies() {
        String keyword = searchField.getText().trim();
        try {
            List<Movie> movies = movieService.getAllMovies();
            if (!keyword.isEmpty()) {
                movies.removeIf(movie -> 
                    !movie.getTitle().toLowerCase().contains(keyword.toLowerCase()) &&
                    !movie.getType().toLowerCase().contains(keyword.toLowerCase())
                );
            }
            updateTableData(movies);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "搜索失败：" + e.getMessage());
        }
    }
} 