package view;

import entity.ForumPost;
import utils.ForumManager;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.List;

public class ForumListView extends JFrame {
    private final int userId;
    private JTable postTable;
    private DefaultTableModel tableModel;
    private JButton newPostButton;
    private JButton myPostsButton;
    private JButton allPostsButton;
    private JButton refreshButton;
    
    public ForumListView(int userId) {
        this.userId = userId;
        initComponents();
        loadAllPosts();
    }
    
    private void initComponents() {
        setTitle("讨论区");
        setSize(800, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        
        // 创建表格模型
        String[] columnNames = {"标题", "作者", "身份", "回复数", "发布时间"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        // 创建表格
        postTable = new JTable(tableModel);
        postTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(postTable);
        
        // 按钮面板
        JPanel buttonPanel = new JPanel();
        newPostButton = new JButton("发布新帖");
        myPostsButton = new JButton("我的帖子");
        allPostsButton = new JButton("所有帖子");
        refreshButton = new JButton("刷新列表");
        
        buttonPanel.add(newPostButton);
        buttonPanel.add(myPostsButton);
        buttonPanel.add(allPostsButton);
        buttonPanel.add(refreshButton);
        
        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
        
        // 添加事件监听
        setupListeners();
    }
    
    private void setupListeners() {
        // 发布新帖按钮事件
        newPostButton.addActionListener(e -> showPostDialog(null));
        
        // 我的帖子按钮事件
        myPostsButton.addActionListener(e -> loadMyPosts());
        
        // 所有帖子按钮事件
        allPostsButton.addActionListener(e -> loadAllPosts());
        
        // 刷新列表按钮事件
        refreshButton.addActionListener(e -> loadAllPosts());
        
        // 表格双击事件
        postTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 2) {
                    int row = postTable.getSelectedRow();
                    if (row >= 0) {
                        int postId = (int) postTable.getValueAt(row, 5); // 隐藏的ID列
                        openPostDetail(postId);
                    }
                }
            }
        });
    }
    
    private void loadAllPosts() {
        // 清空表格
        tableModel.setRowCount(0);
        
        // 获取所有帖子
        List<ForumPost> posts = ForumManager.getAllPosts();
        addPostsToTable(posts);
    }
    
    private void loadMyPosts() {
        // 清空表格
        tableModel.setRowCount(0);
        
        // 获取用户的帖子
        List<ForumPost> posts = ForumManager.getUserPosts(userId);
        addPostsToTable(posts);
    }
    
    private void addPostsToTable(List<ForumPost> posts) {
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        
        // 添加数据到表格
        for (ForumPost post : posts) {
            Object[] rowData = {
                post.getTitle(),
                post.getUsername(),
                post.getUserRole(),
                post.getReplyCount(),
                dateFormat.format(post.getCreatedAt()),
                post.getId() // 隐藏的ID列
            };
            tableModel.addRow(rowData);
        }
        
        // 隐藏ID列
        if (postTable.getColumnCount() > 5) {
            postTable.getColumnModel().getColumn(5).setMinWidth(0);
            postTable.getColumnModel().getColumn(5).setMaxWidth(0);
            postTable.getColumnModel().getColumn(5).setWidth(0);
        }
    }
    
    public void showPostDialog(ForumPost post) {
        // 创建对话框
        JDialog dialog = new JDialog(this, post == null ? "发布新帖" : "修改帖子", true);
        dialog.setSize(500, 400);
        dialog.setLayout(new BorderLayout(10, 10));
        
        // 创建表单面板
        JPanel formPanel = new JPanel(new GridLayout(0, 1, 5, 5));
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        formPanel.add(new JLabel("标题:"));
        JTextField titleField = new JTextField(20);
        if (post != null) {
            titleField.setText(post.getTitle());
        }
        formPanel.add(titleField);
        
        formPanel.add(new JLabel("内容:"));
        JTextArea contentArea = new JTextArea(10, 20);
        contentArea.setLineWrap(true);
        if (post != null) {
            contentArea.setText(post.getContent());
        }
        JScrollPane contentScrollPane = new JScrollPane(contentArea);
        
        // 按钮面板
        JPanel buttonPanel = new JPanel();
        JButton submitButton = new JButton("提交");
        JButton cancelButton = new JButton("取消");
        buttonPanel.add(submitButton);
        buttonPanel.add(cancelButton);
        
        // 添加到对话框
        dialog.add(formPanel, BorderLayout.NORTH);
        dialog.add(contentScrollPane, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        
        // 提交按钮事件
        submitButton.addActionListener(e -> {
            // 验证标题
            String title = titleField.getText().trim();
            if (title.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "请输入标题！", "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // 验证内容
            String content = contentArea.getText().trim();
            if (content.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "请输入内容！", "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            if (post == null) {
                // 添加帖子
                ForumPost newPost = new ForumPost(userId, title, content);
                if (ForumManager.addPost(newPost)) {
                    JOptionPane.showMessageDialog(dialog, "帖子发布成功！");
                    dialog.dispose();
                    loadAllPosts();
                } else {
                    JOptionPane.showMessageDialog(dialog, "帖子发布失败！", "错误", JOptionPane.ERROR_MESSAGE);
                }
            } else {
                // 修改帖子
                post.setTitle(title);
                post.setContent(content);
                if (ForumManager.updatePost(post)) {
                    JOptionPane.showMessageDialog(dialog, "帖子修改成功！");
                    dialog.dispose();
                    loadAllPosts();
                } else {
                    JOptionPane.showMessageDialog(dialog, "帖子修改失败！", "错误", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        
        // 取消按钮事件
        cancelButton.addActionListener(e -> dialog.dispose());
        
        // 显示对话框
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }
    
    private void openPostDetail(int postId) {
        ForumDetailView detailView = new ForumDetailView(userId, postId);
        detailView.setLocationRelativeTo(this);
        detailView.setVisible(true);
    }
    
    public static void main(String[] args) {
        // 测试用例
        SwingUtilities.invokeLater(() -> {
            ForumListView view = new ForumListView(1);
            view.setVisible(true);
        });
    }
} 