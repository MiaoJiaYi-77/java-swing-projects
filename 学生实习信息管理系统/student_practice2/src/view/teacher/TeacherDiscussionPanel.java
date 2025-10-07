package view.teacher;

import dao.DiscussionDao;
import dao.impl.DiscussionDaoImpl;
import entity.Discussion;
import entity.Teacher;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Date;
import java.util.List;

/**
 * 教师讨论区面板
 */
public class TeacherDiscussionPanel extends JPanel {
    private Teacher teacher;
    private DiscussionDao discussionDao = new DiscussionDaoImpl();
    private JTable discussionTable;
    private DefaultTableModel tableModel;
    private JButton newTopicButton;
    private JButton refreshButton;
    
    public TeacherDiscussionPanel(Teacher teacher) {
        this.teacher = teacher;
        setLayout(new BorderLayout());
        
        // 创建标题面板
        JPanel titlePanel = new JPanel();
        JLabel titleLabel = new JLabel("讨论区");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 24));
        titlePanel.add(titleLabel);
        add(titlePanel, BorderLayout.NORTH);
        
        // 创建表格面板
        String[] columnNames = {"ID", "标题", "发布者", "发布时间", "回复数"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        discussionTable = new JTable(tableModel);
        discussionTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // 设置表格列宽
        discussionTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        discussionTable.getColumnModel().getColumn(1).setPreferredWidth(300);
        discussionTable.getColumnModel().getColumn(2).setPreferredWidth(100);
        discussionTable.getColumnModel().getColumn(3).setPreferredWidth(150);
        discussionTable.getColumnModel().getColumn(4).setPreferredWidth(80);
        
        // 添加表格双击事件
        discussionTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    viewDiscussion();
                }
            }
        });
        
        // 添加表格滚动面板
        JScrollPane scrollPane = new JScrollPane(discussionTable);
        add(scrollPane, BorderLayout.CENTER);
        
        // 创建按钮面板
        JPanel buttonPanel = new JPanel();
        
        // 新建主题按钮
        newTopicButton = new JButton("新建主题");
        newTopicButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                newTopic();
            }
        });
        buttonPanel.add(newTopicButton);
        
        // 刷新按钮
        refreshButton = new JButton("刷新");
        refreshButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                refreshDiscussionList();
            }
        });
        buttonPanel.add(refreshButton);
        
        add(buttonPanel, BorderLayout.SOUTH);
        
        // 加载讨论列表
        refreshDiscussionList();
    }
    
    /**
     * 刷新讨论列表
     */
    private void refreshDiscussionList() {
        // 清空表格
        tableModel.setRowCount(0);
        
        // 获取所有主题讨论（不包含回复）
        List<Discussion> discussions = discussionDao.findAll();
        for (Discussion discussion : discussions) {
            Object[] rowData = {
                discussion.getId(),
                discussion.getTitle(),
                discussion.getPublisherName(),
                discussion.getCreateTime(),
                discussion.getReplyCount()
            };
            tableModel.addRow(rowData);
        }
    }
    
    /**
     * 新建主题
     */
    private void newTopic() {
        Window window = SwingUtilities.getWindowAncestor(this);
        JDialog dialog;
        if (window instanceof Frame) {
            dialog = new JDialog((Frame) window, "新建主题", true);
        } else if (window instanceof Dialog) {
            dialog = new JDialog((Dialog) window, "新建主题", true);
        } else {
            dialog = new JDialog();
            dialog.setTitle("新建主题");
            dialog.setModal(true);
        }
        dialog.setLayout(new BorderLayout());
        dialog.setSize(500, 400);
        dialog.setLocationRelativeTo(null);
        
        // 创建表单面板
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        
        // 标题输入框
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(new JLabel("标题:"), gbc);
        
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;
        JTextField titleField = new JTextField(20);
        formPanel.add(titleField, gbc);
        
        // 内容输入区域
        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(new JLabel("内容:"), gbc);
        
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1;
        JTextArea contentArea = new JTextArea(10, 20);
        contentArea.setLineWrap(true);
        formPanel.add(new JScrollPane(contentArea), gbc);
        
        dialog.add(formPanel, BorderLayout.CENTER);
        
        // 创建按钮面板
        JPanel buttonPanel = new JPanel();
        JButton saveButton = new JButton("发布");
        saveButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String title = titleField.getText().trim();
                String content = contentArea.getText().trim();
                
                if (title.isEmpty() || content.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "标题和内容不能为空", "错误", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                Discussion discussion = new Discussion();
                discussion.setParentId(null);
                discussion.setPublisherId(teacher.getUserId());
                discussion.setTitle(title);
                discussion.setContent(content);
                discussion.setCreateTime(new Date());
                discussion.setReplyCount(0);
                
                int result = discussionDao.add(discussion);
                if (result > 0) {
                    JOptionPane.showMessageDialog(dialog, "发布成功", "提示", JOptionPane.INFORMATION_MESSAGE);
                    dialog.dispose();
                    refreshDiscussionList();
                } else {
                    JOptionPane.showMessageDialog(dialog, "发布失败", "错误", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        buttonPanel.add(saveButton);
        
        JButton cancelButton = new JButton("取消");
        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dialog.dispose();
            }
        });
        buttonPanel.add(cancelButton);
        
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }
    
    /**
     * 查看讨论详情
     */
    private void viewDiscussion() {
        int selectedRow = discussionTable.getSelectedRow();
        if (selectedRow == -1) {
            return;
        }
        
        int discussionId = (int) tableModel.getValueAt(selectedRow, 0);
        Discussion discussion = discussionDao.findById(discussionId);
        if (discussion == null) {
            JOptionPane.showMessageDialog(this, "讨论不存在", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // 创建讨论详情对话框
        Window window = SwingUtilities.getWindowAncestor(this);
        JDialog dialog;
        if (window instanceof Frame) {
            dialog = new JDialog((Frame) window, discussion.getTitle(), true);
        } else if (window instanceof Dialog) {
            dialog = new JDialog((Dialog) window, discussion.getTitle(), true);
        } else {
            dialog = new JDialog();
            dialog.setTitle(discussion.getTitle());
            dialog.setModal(true);
        }
        dialog.setLayout(new BorderLayout());
        dialog.setSize(600, 500);
        dialog.setLocationRelativeTo(null);
        
        // 创建主题面板
        JPanel topicPanel = new JPanel(new BorderLayout());
        topicPanel.setBorder(BorderFactory.createTitledBorder("主题"));
        
        // 主题信息
        JPanel topicInfoPanel = new JPanel(new BorderLayout());
        JLabel publisherLabel = new JLabel("发布者: " + discussion.getPublisherName() + "    发布时间: " + discussion.getCreateTime());
        topicInfoPanel.add(publisherLabel, BorderLayout.NORTH);
        
        JTextArea contentArea = new JTextArea(discussion.getContent());
        contentArea.setLineWrap(true);
        contentArea.setEditable(false);
        contentArea.setRows(5);
        topicInfoPanel.add(new JScrollPane(contentArea), BorderLayout.CENTER);
        
        topicPanel.add(topicInfoPanel, BorderLayout.CENTER);
        dialog.add(topicPanel, BorderLayout.NORTH);
        
        // 创建回复列表面板
        JPanel repliesPanel = new JPanel(new BorderLayout());
        repliesPanel.setBorder(BorderFactory.createTitledBorder("回复"));
        
        // 获取所有回复
        List<Discussion> replies = discussionDao.findByParentId(discussionId);
        JPanel replyListPanel = new JPanel();
        replyListPanel.setLayout(new BoxLayout(replyListPanel, BoxLayout.Y_AXIS));
        
        for (Discussion reply : replies) {
            JPanel replyPanel = new JPanel(new BorderLayout());
            replyPanel.setBorder(BorderFactory.createEtchedBorder());
            
            JLabel replyInfoLabel = new JLabel("回复者: " + reply.getPublisherName() + "    回复时间: " + reply.getCreateTime());
            replyPanel.add(replyInfoLabel, BorderLayout.NORTH);
            
            JTextArea replyContentArea = new JTextArea(reply.getContent());
            replyContentArea.setLineWrap(true);
            replyContentArea.setEditable(false);
            replyContentArea.setRows(3);
            replyPanel.add(new JScrollPane(replyContentArea), BorderLayout.CENTER);
            
            replyListPanel.add(replyPanel);
            replyListPanel.add(Box.createVerticalStrut(10));
        }
        
        JScrollPane repliesScrollPane = new JScrollPane(replyListPanel);
        repliesPanel.add(repliesScrollPane, BorderLayout.CENTER);
        dialog.add(repliesPanel, BorderLayout.CENTER);
        
        // 创建回复输入面板
        JPanel replyInputPanel = new JPanel(new BorderLayout());
        replyInputPanel.setBorder(BorderFactory.createTitledBorder("发表回复"));
        
        JTextArea replyArea = new JTextArea(3, 20);
        replyArea.setLineWrap(true);
        replyInputPanel.add(new JScrollPane(replyArea), BorderLayout.CENTER);
        
        JButton replyButton = new JButton("回复");
        replyButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String content = replyArea.getText().trim();
                if (content.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "回复内容不能为空", "错误", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                Discussion reply = new Discussion();
                reply.setParentId(discussionId);
                reply.setPublisherId(teacher.getUserId());
                reply.setTitle(null);
                reply.setContent(content);
                reply.setCreateTime(new Date());
                reply.setReplyCount(0);
                
                int result = discussionDao.add(reply);
                if (result > 0) {
                    // 更新主题的回复数
                    discussion.setReplyCount(discussion.getReplyCount() + 1);
                    discussionDao.update(discussion);
                    
                    JOptionPane.showMessageDialog(dialog, "回复成功", "提示", JOptionPane.INFORMATION_MESSAGE);
                    replyArea.setText("");
                    dialog.dispose();
                    viewDiscussion(); // 重新打开对话框以刷新回复
                } else {
                    JOptionPane.showMessageDialog(dialog, "回复失败", "错误", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        JPanel replyButtonPanel = new JPanel();
        replyButtonPanel.add(replyButton);
        replyInputPanel.add(replyButtonPanel, BorderLayout.SOUTH);
        
        dialog.add(replyInputPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }
} 