package view.forum;

import entity.User;
import utils.DBUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;

/**
 * 讨论区面板
 */
public class ForumPanel extends JPanel {
    private User currentUser;
    
    private JTable postTable;
    private DefaultTableModel tableModel;
    private JButton newPostButton;
    private JButton viewPostButton;
    private JButton refreshButton;
    
    public ForumPanel(User currentUser) {
        this.currentUser = currentUser;
        initComponents();
        loadPosts();
    }
    
    private void initComponents() {
        setLayout(new BorderLayout());
        
        // 创建标题
        JLabel titleLabel = new JLabel("实习讨论区", SwingConstants.CENTER);
        titleLabel.setFont(new Font("宋体", Font.BOLD, 20));
        add(titleLabel, BorderLayout.NORTH);
        
        // 创建表格
        String[] columnNames = {"ID", "标题", "发布者", "发布时间", "回复数"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // 设置表格不可编辑
            }
        };
        postTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(postTable);
        add(scrollPane, BorderLayout.CENTER);
        
        // 创建按钮面板
        JPanel buttonPanel = new JPanel();
        newPostButton = new JButton("发布新帖");
        viewPostButton = new JButton("查看帖子");
        refreshButton = new JButton("刷新");
        
        newPostButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showNewPostDialog();
            }
        });
        
        viewPostButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int selectedRow = postTable.getSelectedRow();
                if (selectedRow >= 0) {
                    int postId = (int) tableModel.getValueAt(selectedRow, 0);
                    showPostDetailDialog(postId);
                } else {
                    JOptionPane.showMessageDialog(ForumPanel.this, "请先选择一个帖子！", "提示", JOptionPane.INFORMATION_MESSAGE);
                }
            }
        });
        
        refreshButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadPosts();
            }
        });
        
        buttonPanel.add(newPostButton);
        buttonPanel.add(viewPostButton);
        buttonPanel.add(refreshButton);
        add(buttonPanel, BorderLayout.SOUTH);
    }
    
    private void loadPosts() {
        // 清空表格
        tableModel.setRowCount(0);
        
        try {
            Connection conn = DBUtil.getConnection();
            String sql = "SELECT p.id, p.title, u.username, p.created_at, " +
                         "(SELECT COUNT(*) FROM forum_replies r WHERE r.post_id = p.id) as reply_count " +
                         "FROM forum_posts p " +
                         "JOIN users u ON p.user_id = u.id " +
                         "ORDER BY p.created_at DESC";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            ResultSet rs = pstmt.executeQuery();
            
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            
            while (rs.next()) {
                Object[] row = new Object[5];
                row[0] = rs.getInt("id");
                row[1] = rs.getString("title");
                row[2] = rs.getString("username");
                row[3] = dateFormat.format(rs.getTimestamp("created_at"));
                row[4] = rs.getInt("reply_count");
                
                tableModel.addRow(row);
            }
            
            rs.close();
            pstmt.close();
            DBUtil.closeConnection(conn);
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载帖子失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void showNewPostDialog() {
        JDialog dialog = new JDialog();
        dialog.setTitle("发布新帖");
        dialog.setSize(500, 400);
        dialog.setLocationRelativeTo(this);
        dialog.setModal(true);
        dialog.setLayout(new BorderLayout());
        
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        
        // 帖子标题
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(new JLabel("标题:"), gbc);
        
        gbc.gridx = 1;
        JTextField titleField = new JTextField(30);
        formPanel.add(titleField, gbc);
        
        // 帖子内容
        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(new JLabel("内容:"), gbc);
        
        gbc.gridx = 1;
        JTextArea contentArea = new JTextArea(10, 30);
        JScrollPane scrollPane = new JScrollPane(contentArea);
        formPanel.add(scrollPane, gbc);
        
        dialog.add(formPanel, BorderLayout.CENTER);
        
        // 按钮面板
        JPanel buttonPanel = new JPanel();
        JButton postButton = new JButton("发布");
        JButton cancelButton = new JButton("取消");
        
        postButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    String title = titleField.getText();
                    String content = contentArea.getText();
                    
                    if (title.isEmpty() || content.isEmpty()) {
                        JOptionPane.showMessageDialog(dialog, "标题和内容不能为空！", "错误", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    
                    Connection conn = DBUtil.getConnection();
                    String sql = "INSERT INTO forum_posts (user_id, title, content) VALUES (?, ?, ?)";
                    PreparedStatement pstmt = conn.prepareStatement(sql);
                    pstmt.setInt(1, currentUser.getId());
                    pstmt.setString(2, title);
                    pstmt.setString(3, content);
                    pstmt.executeUpdate();
                    pstmt.close();
                    
                    DBUtil.closeConnection(conn);
                    dialog.dispose();
                    loadPosts();
                    JOptionPane.showMessageDialog(ForumPanel.this, "帖子发布成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
                } catch (Exception ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(dialog, "发布帖子失败: " + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        
        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dialog.dispose();
            }
        });
        
        buttonPanel.add(postButton);
        buttonPanel.add(cancelButton);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        
        dialog.setVisible(true);
    }
    
    private void showPostDetailDialog(int postId) {
        try {
            Connection conn = DBUtil.getConnection();
            
            // 获取帖子信息
            String postSql = "SELECT p.id, p.title, p.content, u.username, p.created_at " +
                            "FROM forum_posts p " +
                            "JOIN users u ON p.user_id = u.id " +
                            "WHERE p.id = ?";
            PreparedStatement postStmt = conn.prepareStatement(postSql);
            postStmt.setInt(1, postId);
            ResultSet postRs = postStmt.executeQuery();
            
            if (postRs.next()) {
                JDialog dialog = new JDialog();
                dialog.setTitle("帖子详情");
                dialog.setSize(600, 500);
                dialog.setLocationRelativeTo(this);
                dialog.setModal(true);
                dialog.setLayout(new BorderLayout());
                
                // 帖子内容面板
                JPanel postPanel = new JPanel(new BorderLayout());
                
                // 帖子标题
                JPanel titlePanel = new JPanel(new BorderLayout());
                JLabel titleLabel = new JLabel(postRs.getString("title"));
                titleLabel.setFont(new Font("宋体", Font.BOLD, 16));
                titlePanel.add(titleLabel, BorderLayout.NORTH);
                
                // 帖子信息
                SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                JLabel infoLabel = new JLabel("发布者: " + postRs.getString("username") + 
                                            "  发布时间: " + dateFormat.format(postRs.getTimestamp("created_at")));
                titlePanel.add(infoLabel, BorderLayout.SOUTH);
                
                postPanel.add(titlePanel, BorderLayout.NORTH);
                
                // 帖子内容
                JTextArea contentArea = new JTextArea(postRs.getString("content"));
                contentArea.setEditable(false);
                contentArea.setLineWrap(true);
                contentArea.setWrapStyleWord(true);
                JScrollPane contentScrollPane = new JScrollPane(contentArea);
                contentScrollPane.setPreferredSize(new Dimension(550, 150));
                postPanel.add(contentScrollPane, BorderLayout.CENTER);
                
                dialog.add(postPanel, BorderLayout.NORTH);
                
                // 回复列表
                JPanel replyPanel = new JPanel(new BorderLayout());
                replyPanel.setBorder(BorderFactory.createTitledBorder("回复列表"));
                
                DefaultListModel<String> replyListModel = new DefaultListModel<>();
                JList<String> replyList = new JList<>(replyListModel);
                JScrollPane replyScrollPane = new JScrollPane(replyList);
                replyPanel.add(replyScrollPane, BorderLayout.CENTER);
                
                // 获取回复列表
                String replySql = "SELECT r.content, u.username, r.created_at " +
                                 "FROM forum_replies r " +
                                 "JOIN users u ON r.user_id = u.id " +
                                 "WHERE r.post_id = ? " +
                                 "ORDER BY r.created_at ASC";
                PreparedStatement replyStmt = conn.prepareStatement(replySql);
                replyStmt.setInt(1, postId);
                ResultSet replyRs = replyStmt.executeQuery();
                
                while (replyRs.next()) {
                    String replyText = replyRs.getString("username") + " (" + 
                                      dateFormat.format(replyRs.getTimestamp("created_at")) + "):\n" +
                                      replyRs.getString("content");
                    replyListModel.addElement(replyText);
                }
                
                replyRs.close();
                replyStmt.close();
                
                dialog.add(replyPanel, BorderLayout.CENTER);
                
                // 添加回复面板
                JPanel addReplyPanel = new JPanel(new BorderLayout());
                addReplyPanel.setBorder(BorderFactory.createTitledBorder("添加回复"));
                
                JTextArea replyArea = new JTextArea(5, 30);
                JScrollPane replyAreaScrollPane = new JScrollPane(replyArea);
                addReplyPanel.add(replyAreaScrollPane, BorderLayout.CENTER);
                
                JButton replyButton = new JButton("回复");
                replyButton.addActionListener(new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        try {
                            String content = replyArea.getText();
                            
                            if (content.isEmpty()) {
                                JOptionPane.showMessageDialog(dialog, "回复内容不能为空！", "错误", JOptionPane.ERROR_MESSAGE);
                                return;
                            }
                            
                            Connection conn = DBUtil.getConnection();
                            String sql = "INSERT INTO forum_replies (post_id, user_id, content) VALUES (?, ?, ?)";
                            PreparedStatement pstmt = conn.prepareStatement(sql);
                            pstmt.setInt(1, postId);
                            pstmt.setInt(2, currentUser.getId());
                            pstmt.setString(3, content);
                            pstmt.executeUpdate();
                            pstmt.close();
                            
                            DBUtil.closeConnection(conn);
                            
                            // 更新回复列表
                            String username = currentUser.getUsername();
                            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                            String replyText = username + " (" + dateFormat.format(new java.util.Date()) + "):\n" + content;
                            replyListModel.addElement(replyText);
                            
                            // 清空回复框
                            replyArea.setText("");
                            
                            JOptionPane.showMessageDialog(dialog, "回复成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
                        } catch (Exception ex) {
                            ex.printStackTrace();
                            JOptionPane.showMessageDialog(dialog, "回复失败: " + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
                        }
                    }
                });
                
                JPanel replyButtonPanel = new JPanel();
                replyButtonPanel.add(replyButton);
                addReplyPanel.add(replyButtonPanel, BorderLayout.SOUTH);
                
                dialog.add(addReplyPanel, BorderLayout.SOUTH);
                
                dialog.setVisible(true);
            } else {
                JOptionPane.showMessageDialog(this, "找不到该帖子信息！", "错误", JOptionPane.ERROR_MESSAGE);
            }
            
            postRs.close();
            postStmt.close();
            DBUtil.closeConnection(conn);
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载帖子详情失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
} 