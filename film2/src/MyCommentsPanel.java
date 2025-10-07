import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.List;

public class MyCommentsPanel extends JPanel {
    private CommentService commentService;
    private MovieService movieService;
    private JTable commentTable;
    private DefaultTableModel tableModel;
    private JComboBox<String> movieComboBox;
    private SimpleDateFormat dateTimeFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
    private User currentUser;
    
    public MyCommentsPanel(User user) {
        this.currentUser = user;
        commentService = new CommentService();
        movieService = new MovieService();
        initComponents();
        loadCommentData();
    }
    
    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // 顶部过滤和按钮面板
        JPanel topPanel = new JPanel(new BorderLayout(10, 0));
        
        // 过滤面板
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        
        try {
            // 加载电影下拉框
            List<Movie> movies = movieService.getAllMovies();
            String[] movieTitles = new String[movies.size() + 1];
            movieTitles[0] = "所有电影";
            for (int i = 0; i < movies.size(); i++) {
                movieTitles[i + 1] = movies.get(i).getTitle();
            }
            movieComboBox = new JComboBox<>(movieTitles);
        } catch (Exception e) {
            movieComboBox = new JComboBox<>(new String[]{"所有电影"});
            JOptionPane.showMessageDialog(this, "加载电影列表失败：" + e.getMessage());
        }
        
        JButton filterButton = new JButton("筛选");
        filterPanel.add(new JLabel("电影："));
        filterPanel.add(movieComboBox);
        filterPanel.add(filterButton);
        
        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton addCommentButton = new JButton("发表评论");
        JButton refreshButton = new JButton("刷新");
        buttonPanel.add(addCommentButton);
        buttonPanel.add(refreshButton);
        
        topPanel.add(filterPanel, BorderLayout.WEST);
        topPanel.add(buttonPanel, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);
        
        // 创建表格
        String[] columnNames = {"ID", "电影", "评论内容", "回复评论", "创建时间"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        commentTable = new JTable(tableModel);
        commentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // 设置表格列宽
        commentTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        commentTable.getColumnModel().getColumn(1).setPreferredWidth(150);
        commentTable.getColumnModel().getColumn(2).setPreferredWidth(300);
        commentTable.getColumnModel().getColumn(3).setPreferredWidth(200);
        commentTable.getColumnModel().getColumn(4).setPreferredWidth(150);
        
        // 添加表格右键菜单
        JPopupMenu popupMenu = new JPopupMenu();
        JMenuItem deleteItem = new JMenuItem("删除评论");
        JMenuItem replyItem = new JMenuItem("回复评论");
        popupMenu.add(replyItem);
        popupMenu.add(deleteItem);
        
        commentTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseReleased(MouseEvent e) {
                if (e.isPopupTrigger()) {
                    int row = commentTable.rowAtPoint(e.getPoint());
                    if (row >= 0) {
                        commentTable.setRowSelectionInterval(row, row);
                        popupMenu.show(e.getComponent(), e.getX(), e.getY());
                    }
                }
            }
        });
        
        // 添加按钮事件监听
        addCommentButton.addActionListener(e -> showAddCommentDialog());
        
        deleteItem.addActionListener(e -> {
            int selectedRow = commentTable.getSelectedRow();
            if (selectedRow >= 0) {
                int commentId = (int) commentTable.getValueAt(selectedRow, 0);
                deleteComment(commentId);
            }
        });
        
        replyItem.addActionListener(e -> {
            int selectedRow = commentTable.getSelectedRow();
            if (selectedRow >= 0) {
                int commentId = (int) commentTable.getValueAt(selectedRow, 0);
                String movieTitle = (String) commentTable.getValueAt(selectedRow, 1);
                showReplyDialog(commentId, movieTitle);
            }
        });
        
        refreshButton.addActionListener(e -> loadCommentData());
        filterButton.addActionListener(e -> filterComments());
        
        // 添加表格到滚动面板
        JScrollPane scrollPane = new JScrollPane(commentTable);
        add(scrollPane, BorderLayout.CENTER);
    }
    
    private void loadCommentData() {
        try {
            List<Comment> comments = commentService.getCommentsByUser(currentUser.getId());
            updateTableData(comments);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "加载评论数据失败：" + e.getMessage());
        }
    }
    
    private void updateTableData(List<Comment> comments) {
        tableModel.setRowCount(0);
        for (Comment comment : comments) {
            Object[] rowData = {
                comment.getId(),
                comment.getMovieTitle(),
                comment.getContent(),
                comment.getParentContent() != null ? "回复: " + comment.getParentContent() : "",
                dateTimeFormat.format(comment.getCreateTime())
            };
            tableModel.addRow(rowData);
        }
    }
    
    private void showAddCommentDialog() {
        try {
            // 获取所有电影
            List<Movie> movies = movieService.getAllMovies();
            if (movies.isEmpty()) {
                JOptionPane.showMessageDialog(this, "当前没有可评论的电影");
                return;
            }
            
            // 创建对话框
            JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "发表评论", true);
            dialog.setSize(400, 300);
            dialog.setLocationRelativeTo(this);
            
            JPanel panel = new JPanel(new GridBagLayout());
            panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(5, 5, 5, 5);
            gbc.fill = GridBagConstraints.HORIZONTAL;
            
            // 创建电影选择下拉框
            JComboBox<String> movieComboBox = new JComboBox<>();
            for (Movie movie : movies) {
                movieComboBox.addItem(movie.getTitle());
            }
            
            // 创建评论文本区域
            JTextArea commentArea = new JTextArea(5, 30);
            commentArea.setLineWrap(true);
            commentArea.setWrapStyleWord(true);
            JScrollPane commentScrollPane = new JScrollPane(commentArea);
            
            // 添加组件到面板
            gbc.gridx = 0; gbc.gridy = 0;
            panel.add(new JLabel("选择电影："), gbc);
            gbc.gridx = 1;
            panel.add(movieComboBox, gbc);
            
            gbc.gridx = 0; gbc.gridy = 1;
            gbc.gridwidth = 2;
            panel.add(new JLabel("评论内容："), gbc);
            
            gbc.gridy = 2;
            panel.add(commentScrollPane, gbc);
            
            // 添加按钮
            JPanel buttonPanel = new JPanel();
            JButton submitButton = new JButton("提交");
            JButton cancelButton = new JButton("取消");
            buttonPanel.add(submitButton);
            buttonPanel.add(cancelButton);
            
            gbc.gridy = 3;
            panel.add(buttonPanel, gbc);
            
            // 添加按钮事件
            submitButton.addActionListener(e -> {
                try {
                    String content = commentArea.getText().trim();
                    if (content.isEmpty()) {
                        throw new IllegalArgumentException("请输入评论内容");
                    }
                    
                    // 获取选中的电影
                    int selectedIndex = movieComboBox.getSelectedIndex();
                    Movie selectedMovie = movies.get(selectedIndex);
                    
                    // 创建评论
                    Comment comment = new Comment();
                    comment.setUserId(currentUser.getId());
                    comment.setMovieId(selectedMovie.getId());
                    comment.setContent(content);
                    
                    // 保存评论
                    if (commentService.addComment(comment)) {
                        dialog.dispose();
                        loadCommentData();
                        JOptionPane.showMessageDialog(this, "评论发表成功！");
                    } else {
                        JOptionPane.showMessageDialog(this, "评论发表失败！");
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "发表评论失败：" + ex.getMessage());
                }
            });
            
            cancelButton.addActionListener(e -> dialog.dispose());
            
            dialog.add(panel);
            dialog.setVisible(true);
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "加载电影列表失败：" + e.getMessage());
        }
    }
    
    private void showReplyDialog(int parentCommentId, String movieTitle) {
        // 创建对话框
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "回复评论", true);
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);
        
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // 创建评论文本区域
        JTextArea commentArea = new JTextArea(5, 30);
        commentArea.setLineWrap(true);
        commentArea.setWrapStyleWord(true);
        JScrollPane commentScrollPane = new JScrollPane(commentArea);
        
        // 添加组件到面板
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("电影：" + movieTitle), gbc);
        
        gbc.gridy = 1;
        panel.add(new JLabel("回复内容："), gbc);
        
        gbc.gridy = 2;
        panel.add(commentScrollPane, gbc);
        
        // 添加按钮
        JPanel buttonPanel = new JPanel();
        JButton submitButton = new JButton("提交");
        JButton cancelButton = new JButton("取消");
        buttonPanel.add(submitButton);
        buttonPanel.add(cancelButton);
        
        gbc.gridy = 3;
        panel.add(buttonPanel, gbc);
        
        // 添加按钮事件
        submitButton.addActionListener(e -> {
            try {
                String content = commentArea.getText().trim();
                if (content.isEmpty()) {
                    throw new IllegalArgumentException("请输入回复内容");
                }
                
                // 创建回复评论
                Comment comment = new Comment();
                comment.setUserId(currentUser.getId());
                comment.setMovieId(getMovieIdByTitle(movieTitle));
                comment.setContent(content);
                comment.setParentId(parentCommentId);
                
                // 保存评论
                if (commentService.addComment(comment)) {
                    dialog.dispose();
                    loadCommentData();
                    JOptionPane.showMessageDialog(this, "回复成功！");
                } else {
                    JOptionPane.showMessageDialog(this, "回复失败！");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "回复失败：" + ex.getMessage());
            }
        });
        
        cancelButton.addActionListener(e -> dialog.dispose());
        
        dialog.add(panel);
        dialog.setVisible(true);
    }
    
    private void deleteComment(int commentId) {
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "确定要删除这条评论吗？如果是父评论，所有回复也将被删除。",
            "删除确认",
            JOptionPane.YES_NO_OPTION
        );
        
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                commentService.deleteComment(commentId);
                loadCommentData();
                JOptionPane.showMessageDialog(this, "评论已删除！");
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "删除评论失败：" + e.getMessage());
            }
        }
    }
    
    private void filterComments() {
        String movieTitle = (String) movieComboBox.getSelectedItem();
        
        try {
            List<Comment> comments = commentService.getCommentsByUser(currentUser.getId());
            
            // 根据电影过滤
            if (!"所有电影".equals(movieTitle)) {
                comments.removeIf(comment -> 
                    !comment.getMovieTitle().equals(movieTitle)
                );
            }
            
            updateTableData(comments);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "筛选失败：" + e.getMessage());
        }
    }
    
    private int getMovieIdByTitle(String title) throws SQLException {
        List<Movie> movies = movieService.getAllMovies();
        for (Movie movie : movies) {
            if (movie.getTitle().equals(title)) {
                return movie.getId();
            }
        }
        throw new SQLException("找不到电影：" + title);
    }
    
    // 支持外部跳转时选中指定电影
    public void selectMovieById(Integer movieId) {
        if (movieId == null || movieComboBox == null) return;
        try {
            List<Movie> movies = movieService.getAllMovies();
            for (int i = 0; i < movies.size(); i++) {
                if (movies.get(i).getId().equals(movieId)) {
                    movieComboBox.setSelectedIndex(i + 1); // +1 因为第0项是"所有电影"
                    filterComments();
                    break;
                }
            }
        } catch (Exception e) {
            // 忽略异常
        }
    }
} 