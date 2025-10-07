package view.student;

import dao.JournalDao;
import dao.impl.JournalDaoImpl;
import entity.Journal;
import entity.Student;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Date;
import java.util.List;

/**
 * 学生日志管理面板
 */
public class StudentJournalPanel extends JPanel {
    private Student student;
    private JournalDao journalDao = new JournalDaoImpl();
    private JTable journalTable;
    private DefaultTableModel tableModel;
    private JButton addButton;
    private JButton editButton;
    private JButton deleteButton;
    private JButton refreshButton;
    
    public StudentJournalPanel(Student student) {
        this.student = student;
        setLayout(new BorderLayout());
        
        // 创建标题面板
        JPanel titlePanel = new JPanel();
        JLabel titleLabel = new JLabel("日志管理");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 24));
        titlePanel.add(titleLabel);
        add(titlePanel, BorderLayout.NORTH);
        
        // 创建表格面板
        String[] columnNames = {"ID", "标题", "内容", "创建时间"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        journalTable = new JTable(tableModel);
        journalTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // 设置表格列宽
        journalTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        journalTable.getColumnModel().getColumn(1).setPreferredWidth(150);
        journalTable.getColumnModel().getColumn(2).setPreferredWidth(400);
        journalTable.getColumnModel().getColumn(3).setPreferredWidth(150);
        
        // 添加表格滚动面板
        JScrollPane scrollPane = new JScrollPane(journalTable);
        add(scrollPane, BorderLayout.CENTER);
        
        // 创建按钮面板
        JPanel buttonPanel = new JPanel();
        
        // 添加按钮
        addButton = new JButton("添加日志");
        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                addJournal();
            }
        });
        buttonPanel.add(addButton);
        
        // 编辑按钮
        editButton = new JButton("编辑日志");
        editButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                editJournal();
            }
        });
        buttonPanel.add(editButton);
        
        // 删除按钮
        deleteButton = new JButton("删除日志");
        deleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                deleteJournal();
            }
        });
        buttonPanel.add(deleteButton);
        
        // 刷新按钮
        refreshButton = new JButton("刷新");
        refreshButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                refreshJournalList();
            }
        });
        buttonPanel.add(refreshButton);
        
        add(buttonPanel, BorderLayout.SOUTH);
        
        // 加载日志列表
        refreshJournalList();
    }
    
    /**
     * 刷新日志列表
     */
    private void refreshJournalList() {
        // 清空表格
        tableModel.setRowCount(0);
        
        // 获取学生的所有日志
        List<Journal> journals = journalDao.findByStudentId(student.getId());
        for (Journal journal : journals) {
            Object[] rowData = {
                journal.getId(),
                journal.getTitle(),
                journal.getContent(),
                journal.getCreateTime()
            };
            tableModel.addRow(rowData);
        }
    }
    
    /**
     * 添加日志
     */
    private void addJournal() {
        Window window = SwingUtilities.getWindowAncestor(this);
        JDialog dialog;
        if (window instanceof Frame) {
            dialog = new JDialog((Frame) window, "添加日志", true);
        } else if (window instanceof Dialog) {
            dialog = new JDialog((Dialog) window, "添加日志", true);
        } else {
            dialog = new JDialog();
            dialog.setTitle("添加日志");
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
        JButton saveButton = new JButton("保存");
        saveButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String title = titleField.getText().trim();
                String content = contentArea.getText().trim();
                
                if (title.isEmpty() || content.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "标题和内容不能为空", "错误", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                Journal journal = new Journal();
                journal.setStudentId(student.getId());
                journal.setTitle(title);
                journal.setContent(content);
                journal.setCreateTime(new Date());
                
                int result = journalDao.add(journal);
                if (result > 0) {
                    JOptionPane.showMessageDialog(dialog, "添加成功", "提示", JOptionPane.INFORMATION_MESSAGE);
                    dialog.dispose();
                    refreshJournalList();
                } else {
                    JOptionPane.showMessageDialog(dialog, "添加失败", "错误", JOptionPane.ERROR_MESSAGE);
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
     * 编辑日志
     */
    private void editJournal() {
        int selectedRow = journalTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请选择要编辑的日志", "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        int journalId = (int) tableModel.getValueAt(selectedRow, 0);
        Journal journal = journalDao.findById(journalId);
        if (journal == null) {
            JOptionPane.showMessageDialog(this, "日志不存在", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        Window window = SwingUtilities.getWindowAncestor(this);
        JDialog dialog;
        if (window instanceof Frame) {
            dialog = new JDialog((Frame) window, "编辑日志", true);
        } else if (window instanceof Dialog) {
            dialog = new JDialog((Dialog) window, "编辑日志", true);
        } else {
            dialog = new JDialog();
            dialog.setTitle("编辑日志");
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
        JTextField titleField = new JTextField(journal.getTitle(), 20);
        formPanel.add(titleField, gbc);
        
        // 内容输入区域
        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(new JLabel("内容:"), gbc);
        
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1;
        JTextArea contentArea = new JTextArea(journal.getContent(), 10, 20);
        contentArea.setLineWrap(true);
        formPanel.add(new JScrollPane(contentArea), gbc);
        
        dialog.add(formPanel, BorderLayout.CENTER);
        
        // 创建按钮面板
        JPanel buttonPanel = new JPanel();
        JButton saveButton = new JButton("保存");
        saveButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String title = titleField.getText().trim();
                String content = contentArea.getText().trim();
                
                if (title.isEmpty() || content.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "标题和内容不能为空", "错误", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                journal.setTitle(title);
                journal.setContent(content);
                
                int result = journalDao.update(journal);
                if (result > 0) {
                    JOptionPane.showMessageDialog(dialog, "保存成功", "提示", JOptionPane.INFORMATION_MESSAGE);
                    dialog.dispose();
                    refreshJournalList();
                } else {
                    JOptionPane.showMessageDialog(dialog, "保存失败", "错误", JOptionPane.ERROR_MESSAGE);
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
     * 删除日志
     */
    private void deleteJournal() {
        int selectedRow = journalTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请选择要删除的日志", "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this, "确定要删除选中的日志吗？", "确认", 
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            int journalId = (int) tableModel.getValueAt(selectedRow, 0);
            int result = journalDao.deleteById(journalId);
            if (result > 0) {
                JOptionPane.showMessageDialog(this, "删除成功", "提示", JOptionPane.INFORMATION_MESSAGE);
                refreshJournalList();
            } else {
                JOptionPane.showMessageDialog(this, "删除失败", "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
} 