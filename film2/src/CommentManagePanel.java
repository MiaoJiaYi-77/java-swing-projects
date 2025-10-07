import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.SimpleDateFormat;
import java.util.List;

public class CommentManagePanel extends JPanel {
    private CommentService commentService;
    private MovieService movieService;
    private JTable commentTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private JComboBox<String> movieComboBox;
    private SimpleDateFormat dateTimeFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
    
    public CommentManagePanel() {
        commentService = new CommentService();
        movieService = new MovieService();
        initComponents();
        loadCommentData();
    }
    
    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // 顶部搜索和按钮面板
        JPanel topPanel = new JPanel(new BorderLayout(10, 0));
        
        // 搜索面板
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchField = new JTextField(15);
        JButton searchButton = new JButton("搜索");
        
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
        
        searchPanel.add(new JLabel("用户名："));
        searchPanel.add(searchField);
        searchPanel.add(new JLabel("电影："));
        searchPanel.add(movieComboBox);
        searchPanel.add(searchButton);
        
        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton refreshButton = new JButton("刷新");
        buttonPanel.add(refreshButton);
        
        topPanel.add(searchPanel, BorderLayout.WEST);
        topPanel.add(buttonPanel, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);
        
        // 创建表格
        String[] columnNames = {"ID", "用户", "电影", "评论内容", "回复评论", "创建时间"};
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
        commentTable.getColumnModel().getColumn(1).setPreferredWidth(100);
        commentTable.getColumnModel().getColumn(2).setPreferredWidth(150);
        commentTable.getColumnModel().getColumn(3).setPreferredWidth(300);
        commentTable.getColumnModel().getColumn(4).setPreferredWidth(200);
        commentTable.getColumnModel().getColumn(5).setPreferredWidth(150);
        
        // 添加表格右键菜单
        JPopupMenu popupMenu = new JPopupMenu();
        JMenuItem deleteItem = new JMenuItem("删除评论");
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
        deleteItem.addActionListener(e -> {
            int selectedRow = commentTable.getSelectedRow();
            if (selectedRow >= 0) {
                int commentId = (int) commentTable.getValueAt(selectedRow, 0);
                deleteComment(commentId);
            }
        });
        
        refreshButton.addActionListener(e -> loadCommentData());
        searchButton.addActionListener(e -> searchComments());
        
        // 添加表格到滚动面板
        JScrollPane scrollPane = new JScrollPane(commentTable);
        add(scrollPane, BorderLayout.CENTER);
    }
    
    private void loadCommentData() {
        try {
            List<Comment> comments = commentService.getAllComments();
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
                comment.getUsername(),
                comment.getMovieTitle(),
                comment.getContent(),
                comment.getParentContent() != null ? "回复: " + comment.getParentContent() : "",
                dateTimeFormat.format(comment.getCreateTime())
            };
            tableModel.addRow(rowData);
        }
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
    
    private void searchComments() {
        String username = searchField.getText().trim();
        String movieTitle = (String) movieComboBox.getSelectedItem();
        
        try {
            List<Comment> comments = commentService.getAllComments();
            
            // 根据用户名过滤
            if (!username.isEmpty()) {
                comments.removeIf(comment -> 
                    !comment.getUsername().toLowerCase().contains(username.toLowerCase())
                );
            }
            
            // 根据电影过滤
            if (!"所有电影".equals(movieTitle)) {
                comments.removeIf(comment -> 
                    !comment.getMovieTitle().equals(movieTitle)
                );
            }
            
            updateTableData(comments);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "搜索失败：" + e.getMessage());
        }
    }
} 