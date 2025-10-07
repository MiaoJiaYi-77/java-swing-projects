package view;

import entity.ForumPost;
import entity.ForumReply;
import utils.ForumManager;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.List;

public class ForumDetailView extends JFrame {
    private final int userId;
    private final int postId;
    private ForumPost post;
    private JTable replyTable;
    private DefaultTableModel tableModel;
    private JButton replyButton;
    private JButton editButton;
    private JButton deleteButton;
    private JButton refreshButton;
    private JTextArea postContentArea;
    private JLabel titleLabel;
    private JLabel authorLabel;
    
    public ForumDetailView(int userId, int postId) {
        this.userId = userId;
        this.postId = postId;
        loadPostDetail();
        initComponents();
        loadReplies();
    }
    
    private void loadPostDetail() {
        post = ForumManager.getPostById(postId);
        if (post == null) {
            JOptionPane.showMessageDialog(this, "帖子不存在或已被删除！", "错误", JOptionPane.ERROR_MESSAGE);
            dispose();
        }
    }
    
    private void initComponents() {
        setTitle("帖子详情");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        
        // 创建帖子详情面板
        JPanel postPanel = new JPanel(new BorderLayout(5, 5));
        postPanel.setBorder(BorderFactory.createTitledBorder("帖子详情"));
        
        // 帖子标题和作者信息
        JPanel headerPanel = new JPanel(new GridLayout(2, 1));
        titleLabel = new JLabel("标题: " + post.getTitle());
        titleLabel.setFont(new Font("Dialog", Font.BOLD, 16));
        
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        authorLabel = new JLabel("作者: " + post.getUsername() + " (" + post.getUserRole() + ")  发布时间: " + dateFormat.format(post.getCreatedAt()));
        
        headerPanel.add(titleLabel);
        headerPanel.add(authorLabel);
        
        // 帖子内容
        postContentArea = new JTextArea(post.getContent());
        postContentArea.setEditable(false);
        postContentArea.setLineWrap(true);
        postContentArea.setWrapStyleWord(true);
        JScrollPane postScrollPane = new JScrollPane(postContentArea);
        postScrollPane.setPreferredSize(new Dimension(750, 150));
        
        postPanel.add(headerPanel, BorderLayout.NORTH);
        postPanel.add(postScrollPane, BorderLayout.CENTER);
        
        // 创建回复列表面板
        JPanel replyPanel = new JPanel(new BorderLayout(5, 5));
        replyPanel.setBorder(BorderFactory.createTitledBorder("回复列表"));
        
        // 创建表格模型
        String[] columnNames = {"回复人", "身份", "内容", "回复时间"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        // 创建表格
        replyTable = new JTable(tableModel);
        replyTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        replyTable.getColumnModel().getColumn(2).setPreferredWidth(400); // 内容列宽一些
        JScrollPane replyScrollPane = new JScrollPane(replyTable);
        
        // 按钮面板
        JPanel buttonPanel = new JPanel();
        replyButton = new JButton("回复");
        editButton = new JButton("编辑帖子");
        deleteButton = new JButton("删除帖子");
        refreshButton = new JButton("刷新");
        
        buttonPanel.add(replyButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(refreshButton);
        
        // 如果不是帖子作者，隐藏编辑和删除按钮
        if (post.getUserId() != userId) {
            editButton.setVisible(false);
            deleteButton.setVisible(false);
        }
        
        replyPanel.add(replyScrollPane, BorderLayout.CENTER);
        
        add(postPanel, BorderLayout.NORTH);
        add(replyPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
        
        // 添加事件监听
        setupListeners();
    }
    
    private void setupListeners() {
        // 回复按钮事件
        replyButton.addActionListener(e -> showReplyDialog());
        
        // 编辑帖子按钮事件
        editButton.addActionListener(e -> {
            ForumListView parentView = (ForumListView) getOwner();
            if (parentView != null) {
                dispose();
                parentView.showPostDialog(post);
            } else {
                showEditPostDialog();
            }
        });
        
        // 删除帖子按钮事件
        deleteButton.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(
                this,
                "确定要删除该帖子吗？\n删除后将无法恢复，且所有回复也会被删除！",
                "确认删除",
                JOptionPane.YES_NO_OPTION
            );
            
            if (confirm == JOptionPane.YES_OPTION) {
                if (ForumManager.deletePost(postId, userId)) {
                    JOptionPane.showMessageDialog(this, "帖子删除成功！");
                    dispose();
                } else {
                    JOptionPane.showMessageDialog(this, "帖子删除失败！", "错误", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        
        // 刷新按钮事件
        refreshButton.addActionListener(e -> {
            loadPostDetail();
            loadReplies();
            updatePostDisplay();
        });
        
        // 表格双击事件
        replyTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 2) {
                    int row = replyTable.getSelectedRow();
                    if (row >= 0) {
                        int replyId = (int) replyTable.getValueAt(row, 4); // 隐藏的ID列
                        int replyUserId = (int) replyTable.getValueAt(row, 5); // 隐藏的用户ID列
                        
                        // 只有回复的作者才能修改或删除回复
                        if (replyUserId == userId) {
                            showReplyOptionsDialog(replyId);
                        }
                    }
                }
            }
        });
    }
    
    private void loadReplies() {
        // 清空表格
        tableModel.setRowCount(0);
        
        // 获取帖子的所有回复
        List<ForumReply> replies = ForumManager.getPostReplies(postId);
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        
        // 添加数据到表格
        for (ForumReply reply : replies) {
            Object[] rowData = {
                reply.getUsername(),
                reply.getUserRole(),
                reply.getContent(),
                dateFormat.format(reply.getCreatedAt()),
                reply.getId(), // 隐藏的ID列
                reply.getUserId() // 隐藏的用户ID列
            };
            tableModel.addRow(rowData);
        }
        
        // 隐藏ID列和用户ID列
        if (replyTable.getColumnCount() > 4) {
            replyTable.getColumnModel().getColumn(4).setMinWidth(0);
            replyTable.getColumnModel().getColumn(4).setMaxWidth(0);
            replyTable.getColumnModel().getColumn(4).setWidth(0);
            
            replyTable.getColumnModel().getColumn(5).setMinWidth(0);
            replyTable.getColumnModel().getColumn(5).setMaxWidth(0);
            replyTable.getColumnModel().getColumn(5).setWidth(0);
        }
    }
    
    private void updatePostDisplay() {
        if (post != null) {
            titleLabel.setText("标题: " + post.getTitle());
            
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm");
            authorLabel.setText("作者: " + post.getUsername() + " (" + post.getUserRole() + ")  发布时间: " + dateFormat.format(post.getCreatedAt()));
            
            postContentArea.setText(post.getContent());
            
            // 如果不是帖子作者，隐藏编辑和删除按钮
            if (post.getUserId() != userId) {
                editButton.setVisible(false);
                deleteButton.setVisible(false);
            } else {
                editButton.setVisible(true);
                deleteButton.setVisible(true);
            }
        }
    }
    
    private void showReplyDialog() {
        // 创建对话框
        JDialog dialog = new JDialog(this, "回复帖子", true);
        dialog.setSize(400, 300);
        dialog.setLayout(new BorderLayout(10, 10));
        
        // 创建表单面板
        JPanel formPanel = new JPanel(new BorderLayout(5, 5));
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        formPanel.add(new JLabel("回复内容:"), BorderLayout.NORTH);
        JTextArea contentArea = new JTextArea(10, 20);
        contentArea.setLineWrap(true);
        JScrollPane contentScrollPane = new JScrollPane(contentArea);
        formPanel.add(contentScrollPane, BorderLayout.CENTER);
        
        // 按钮面板
        JPanel buttonPanel = new JPanel();
        JButton submitButton = new JButton("提交");
        JButton cancelButton = new JButton("取消");
        buttonPanel.add(submitButton);
        buttonPanel.add(cancelButton);
        
        // 添加到对话框
        dialog.add(formPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        
        // 提交按钮事件
        submitButton.addActionListener(e -> {
            // 验证内容
            String content = contentArea.getText().trim();
            if (content.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "请输入回复内容！", "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // 添加回复
            ForumReply reply = new ForumReply(postId, userId, content);
            if (ForumManager.addReply(reply)) {
                JOptionPane.showMessageDialog(dialog, "回复成功！");
                dialog.dispose();
                loadReplies();
            } else {
                JOptionPane.showMessageDialog(dialog, "回复失败！", "错误", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        // 取消按钮事件
        cancelButton.addActionListener(e -> dialog.dispose());
        
        // 显示对话框
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }
    
    private void showEditPostDialog() {
        // 创建对话框
        JDialog dialog = new JDialog(this, "编辑帖子", true);
        dialog.setSize(500, 400);
        dialog.setLayout(new BorderLayout(10, 10));
        
        // 创建表单面板
        JPanel formPanel = new JPanel(new GridLayout(0, 1, 5, 5));
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        formPanel.add(new JLabel("标题:"));
        JTextField titleField = new JTextField(post.getTitle(), 20);
        formPanel.add(titleField);
        
        formPanel.add(new JLabel("内容:"));
        JTextArea contentArea = new JTextArea(post.getContent(), 10, 20);
        contentArea.setLineWrap(true);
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
            
            // 修改帖子
            post.setTitle(title);
            post.setContent(content);
            if (ForumManager.updatePost(post)) {
                JOptionPane.showMessageDialog(dialog, "帖子修改成功！");
                dialog.dispose();
                updatePostDisplay();
            } else {
                JOptionPane.showMessageDialog(dialog, "帖子修改失败！", "错误", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        // 取消按钮事件
        cancelButton.addActionListener(e -> dialog.dispose());
        
        // 显示对话框
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }
    
    private void showReplyOptionsDialog(int replyId) {
        // 获取回复详情
        ForumReply reply = ForumManager.getReplyById(replyId);
        if (reply == null) {
            JOptionPane.showMessageDialog(this, "回复不存在或已被删除！", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // 创建对话框
        JDialog dialog = new JDialog(this, "回复操作", true);
        dialog.setSize(400, 300);
        dialog.setLayout(new BorderLayout(10, 10));
        
        // 创建表单面板
        JPanel formPanel = new JPanel(new BorderLayout(5, 5));
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        formPanel.add(new JLabel("回复内容:"), BorderLayout.NORTH);
        JTextArea contentArea = new JTextArea(reply.getContent(), 10, 20);
        contentArea.setLineWrap(true);
        JScrollPane contentScrollPane = new JScrollPane(contentArea);
        formPanel.add(contentScrollPane, BorderLayout.CENTER);
        
        // 按钮面板
        JPanel buttonPanel = new JPanel();
        JButton updateButton = new JButton("修改");
        JButton deleteButton = new JButton("删除");
        JButton cancelButton = new JButton("取消");
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(cancelButton);
        
        // 添加到对话框
        dialog.add(formPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        
        // 修改按钮事件
        updateButton.addActionListener(e -> {
            // 验证内容
            String content = contentArea.getText().trim();
            if (content.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "请输入回复内容！", "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // 修改回复
            reply.setContent(content);
            if (ForumManager.updateReply(reply)) {
                JOptionPane.showMessageDialog(dialog, "回复修改成功！");
                dialog.dispose();
                loadReplies();
            } else {
                JOptionPane.showMessageDialog(dialog, "回复修改失败！", "错误", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        // 删除按钮事件
        deleteButton.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(
                dialog,
                "确定要删除该回复吗？",
                "确认删除",
                JOptionPane.YES_NO_OPTION
            );
            
            if (confirm == JOptionPane.YES_OPTION) {
                if (ForumManager.deleteReply(replyId, userId)) {
                    JOptionPane.showMessageDialog(dialog, "回复删除成功！");
                    dialog.dispose();
                    loadReplies();
                } else {
                    JOptionPane.showMessageDialog(dialog, "回复删除失败！", "错误", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        
        // 取消按钮事件
        cancelButton.addActionListener(e -> dialog.dispose());
        
        // 显示对话框
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }
    
    public static void main(String[] args) {
        // 测试用例
        SwingUtilities.invokeLater(() -> {
            ForumDetailView view = new ForumDetailView(1, 1);
            view.setVisible(true);
        });
    }
} 