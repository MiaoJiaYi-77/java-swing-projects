package ui.record;

import entity.User;
import utils.DBUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Vector;

public class RecordInfoPanel extends JPanel {
    private JTable recordTable;
    private DefaultTableModel tableModel;
    private JButton addButton;
    private JButton deleteButton;
    private JButton refreshButton;
    private final User currentUser;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    public RecordInfoPanel(User user) {
        this.currentUser = user;
        initComponents();
        setupLayout();
        loadRecords();
    }

    private void initComponents() {
        // 初始化表格
        String[] columnNames = {"ID", "项目名称", "类型", "性别", "记录保持者", "原记录", "新记录", "破记录日期"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        recordTable = new JTable(tableModel);
        recordTable.getSelectionModel().setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // 初始化按钮
        addButton = new JButton("添加破记录信息");
        deleteButton = new JButton("删除");
        refreshButton = new JButton("刷新");

        // 添加按钮事件
        addButton.addActionListener(e -> addRecord());
        deleteButton.addActionListener(e -> deleteRecord());
        refreshButton.addActionListener(e -> loadRecords());
    }

    private void setupLayout() {
        setLayout(new BorderLayout());

        // 创建按钮面板
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(addButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(refreshButton);

        // 添加组件到面板
        add(new JScrollPane(recordTable), BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void loadRecords() {
        tableModel.setRowCount(0);

        try (Connection conn = DBUtil.getConnection()) {
            String sql = """
                SELECT r.id, e.name, e.type, e.gender, u.real_name,
                       r.old_record, r.new_record, r.record_date
                FROM records r
                JOIN events e ON r.event_id = e.id
                JOIN users u ON r.user_id = u.id
                ORDER BY r.record_date DESC
            """;

            PreparedStatement pstmt = conn.prepareStatement(sql);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getInt("id"));
                row.add(rs.getString("name"));
                row.add(rs.getString("type"));
                row.add(rs.getString("gender"));
                row.add(rs.getString("real_name"));
                row.add(rs.getString("old_record"));
                row.add(rs.getString("new_record"));
                
                Timestamp recordDate = rs.getTimestamp("record_date");
                row.add(recordDate != null ? dateFormat.format(recordDate) : "");
                
                tableModel.addRow(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载破记录信息失败：" + e.getMessage());
        }
    }

    private void addRecord() {
        RecordDialog dialog = new RecordDialog(SwingUtilities.getWindowAncestor(this));
        dialog.setVisible(true);
        
        if (dialog.isConfirmed()) {
            try (Connection conn = DBUtil.getConnection()) {
                String sql = """
                    INSERT INTO records (event_id, user_id, old_record, new_record)
                    VALUES (?, ?, ?, ?)
                """;
                
                PreparedStatement pstmt = conn.prepareStatement(sql);
                pstmt.setInt(1, dialog.getSelectedEventId());
                pstmt.setInt(2, dialog.getSelectedUserId());
                pstmt.setString(3, dialog.getOldRecord());
                pstmt.setString(4, dialog.getNewRecord());
                
                int result = pstmt.executeUpdate();
                if (result > 0) {
                    // 更新项目记录
                    String updateSql = "UPDATE events SET record_holder = ?, record = ? WHERE id = ?";
                    PreparedStatement updateStmt = conn.prepareStatement(updateSql);
                    updateStmt.setString(1, dialog.getSelectedUserName());
                    updateStmt.setString(2, dialog.getNewRecord());
                    updateStmt.setInt(3, dialog.getSelectedEventId());
                    updateStmt.executeUpdate();
                    
                    JOptionPane.showMessageDialog(this, "破记录信息添加成功");
                    loadRecords();
                }
            } catch (SQLException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "添加破记录信息失败：" + e.getMessage());
            }
        }
    }

    private void deleteRecord() {
        int selectedRow = recordTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请选择要删除的记录");
            return;
        }
        
        int recordId = (int) tableModel.getValueAt(selectedRow, 0);
        String eventName = (String) tableModel.getValueAt(selectedRow, 1);
        
        int option = JOptionPane.showConfirmDialog(
            this,
            "确定要删除项目 \"" + eventName + "\" 的破记录信息吗？",
            "确认删除",
            JOptionPane.YES_NO_OPTION
        );
        
        if (option == JOptionPane.YES_OPTION) {
            try (Connection conn = DBUtil.getConnection()) {
                String sql = "DELETE FROM records WHERE id = ?";
                PreparedStatement pstmt = conn.prepareStatement(sql);
                pstmt.setInt(1, recordId);
                
                int result = pstmt.executeUpdate();
                if (result > 0) {
                    JOptionPane.showMessageDialog(this, "破记录信息删除成功");
                    loadRecords();
                }
            } catch (SQLException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "删除破记录信息失败：" + e.getMessage());
            }
        }
    }
    
    // 破记录信息对话框
    class RecordDialog extends JDialog {
        private JComboBox<String> eventComboBox;
        private JComboBox<String> userComboBox;
        private JTextField oldRecordField;
        private JTextField newRecordField;
        private JButton confirmButton;
        private JButton cancelButton;
        private boolean confirmed = false;
        
        private int selectedEventId;
        private int selectedUserId;
        private String selectedUserName;
        
        public RecordDialog(Window owner) {
            super(owner, "添加破记录信息", ModalityType.APPLICATION_MODAL);
            initComponents();
            setupLayout();
            loadEvents();
            pack();
            setLocationRelativeTo(owner);
        }
        
        private void initComponents() {
            eventComboBox = new JComboBox<>();
            eventComboBox.addActionListener(e -> loadEventParticipants());
            
            userComboBox = new JComboBox<>();
            
            oldRecordField = new JTextField(10);
            newRecordField = new JTextField(10);
            
            confirmButton = new JButton("确认");
            cancelButton = new JButton("取消");
            
            confirmButton.addActionListener(e -> {
                if (validateInput()) {
                    confirmed = true;
                    dispose();
                }
            });
            
            cancelButton.addActionListener(e -> dispose());
        }
        
        private void setupLayout() {
            JPanel panel = new JPanel(new GridBagLayout());
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(5, 5, 5, 5);
            
            gbc.gridx = 0;
            gbc.gridy = 0;
            gbc.anchor = GridBagConstraints.EAST;
            panel.add(new JLabel("选择项目:"), gbc);
            
            gbc.gridx = 1;
            gbc.fill = GridBagConstraints.HORIZONTAL;
            panel.add(eventComboBox, gbc);
            
            gbc.gridx = 0;
            gbc.gridy = 1;
            gbc.fill = GridBagConstraints.NONE;
            panel.add(new JLabel("选择运动员:"), gbc);
            
            gbc.gridx = 1;
            gbc.fill = GridBagConstraints.HORIZONTAL;
            panel.add(userComboBox, gbc);
            
            gbc.gridx = 0;
            gbc.gridy = 2;
            gbc.fill = GridBagConstraints.NONE;
            panel.add(new JLabel("原记录:"), gbc);
            
            gbc.gridx = 1;
            gbc.fill = GridBagConstraints.HORIZONTAL;
            panel.add(oldRecordField, gbc);
            
            gbc.gridx = 0;
            gbc.gridy = 3;
            gbc.fill = GridBagConstraints.NONE;
            panel.add(new JLabel("新记录:"), gbc);
            
            gbc.gridx = 1;
            gbc.fill = GridBagConstraints.HORIZONTAL;
            panel.add(newRecordField, gbc);
            
            JPanel buttonPanel = new JPanel();
            buttonPanel.add(confirmButton);
            buttonPanel.add(cancelButton);
            
            setLayout(new BorderLayout());
            add(panel, BorderLayout.CENTER);
            add(buttonPanel, BorderLayout.SOUTH);
        }
        
        private void loadEvents() {
            try (Connection conn = DBUtil.getConnection()) {
                String sql = "SELECT id, name, type, gender, record FROM events ORDER BY name";
                PreparedStatement pstmt = conn.prepareStatement(sql);
                ResultSet rs = pstmt.executeQuery();
                
                while (rs.next()) {
                    int id = rs.getInt("id");
                    String name = rs.getString("name");
                    String type = rs.getString("type");
                    String gender = rs.getString("gender");
                    String record = rs.getString("record");
                    
                    String displayText = name + " (" + gender + " " + type + ")";
                    eventComboBox.addItem(id + " - " + displayText);
                    
                    // 预填充第一个项目的原记录
                    if (eventComboBox.getItemCount() == 1 && record != null) {
                        oldRecordField.setText(record);
                    }
                }
                
                // 加载第一个项目的参赛者
                if (eventComboBox.getItemCount() > 0) {
                    loadEventParticipants();
                }
            } catch (SQLException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "加载项目数据失败：" + e.getMessage());
            }
        }
        
        private void loadEventParticipants() {
            userComboBox.removeAllItems();
            
            if (eventComboBox.getSelectedItem() == null) {
                return;
            }
            
            String selectedItem = (String) eventComboBox.getSelectedItem();
            selectedEventId = Integer.parseInt(selectedItem.split(" - ")[0]);
            
            try (Connection conn = DBUtil.getConnection()) {
                // 获取项目记录
                String recordSql = "SELECT record FROM events WHERE id = ?";
                PreparedStatement recordStmt = conn.prepareStatement(recordSql);
                recordStmt.setInt(1, selectedEventId);
                ResultSet recordRs = recordStmt.executeQuery();
                
                if (recordRs.next()) {
                    String record = recordRs.getString("record");
                    oldRecordField.setText(record != null ? record : "");
                }
                
                // 获取参赛者
                String sql = """
                    SELECT u.id, u.real_name, u.student_id, u.department
                    FROM registrations r
                    JOIN users u ON r.user_id = u.id
                    WHERE r.event_id = ? AND r.status = '已通过'
                    ORDER BY u.real_name
                """;
                
                PreparedStatement pstmt = conn.prepareStatement(sql);
                pstmt.setInt(1, selectedEventId);
                ResultSet rs = pstmt.executeQuery();
                
                while (rs.next()) {
                    int id = rs.getInt("id");
                    String realName = rs.getString("real_name");
                    String studentId = rs.getString("student_id");
                    String department = rs.getString("department");
                    
                    String displayText = realName + " (" + studentId + ", " + department + ")";
                    userComboBox.addItem(id + " - " + displayText);
                }
            } catch (SQLException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "加载参赛者数据失败：" + e.getMessage());
            }
        }
        
        private boolean validateInput() {
            if (eventComboBox.getSelectedItem() == null) {
                JOptionPane.showMessageDialog(this, "请选择项目");
                return false;
            }
            
            if (userComboBox.getSelectedItem() == null) {
                JOptionPane.showMessageDialog(this, "请选择运动员");
                return false;
            }
            
            if (newRecordField.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "请输入新记录");
                return false;
            }
            
            // 解析选中的用户ID和名称
            String selectedItem = (String) userComboBox.getSelectedItem();
            selectedUserId = Integer.parseInt(selectedItem.split(" - ")[0]);
            selectedUserName = selectedItem.split(" - ")[1].split(" \\(")[0];
            
            return true;
        }
        
        public boolean isConfirmed() {
            return confirmed;
        }
        
        public int getSelectedEventId() {
            return selectedEventId;
        }
        
        public int getSelectedUserId() {
            return selectedUserId;
        }
        
        public String getSelectedUserName() {
            return selectedUserName;
        }
        
        public String getOldRecord() {
            return oldRecordField.getText().trim();
        }
        
        public String getNewRecord() {
            return newRecordField.getText().trim();
        }
    }
} 