import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class HallManagePanel extends JPanel {
    private HallService hallService;
    private JTable hallTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    
    public HallManagePanel() {
        hallService = new HallService();
        initComponents();
        loadHallData();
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
        searchPanel.add(new JLabel("影厅名称："));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        
        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton addButton = new JButton("添加影厅");
        JButton refreshButton = new JButton("刷新");
        buttonPanel.add(addButton);
        buttonPanel.add(refreshButton);
        
        topPanel.add(searchPanel, BorderLayout.WEST);
        topPanel.add(buttonPanel, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);
        
        // 创建表格
        String[] columnNames = {"ID", "影厅名称", "座位数", "创建时间", "更新时间"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        hallTable = new JTable(tableModel);
        hallTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // 设置表格列宽
        hallTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        hallTable.getColumnModel().getColumn(1).setPreferredWidth(150);
        hallTable.getColumnModel().getColumn(2).setPreferredWidth(100);
        hallTable.getColumnModel().getColumn(3).setPreferredWidth(150);
        hallTable.getColumnModel().getColumn(4).setPreferredWidth(150);
        
        // 添加表格右键菜单
        JPopupMenu popupMenu = new JPopupMenu();
        JMenuItem editItem = new JMenuItem("编辑");
        JMenuItem deleteItem = new JMenuItem("删除");
        popupMenu.add(editItem);
        popupMenu.add(deleteItem);
        
        hallTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseReleased(MouseEvent e) {
                if (e.isPopupTrigger()) {
                    int row = hallTable.rowAtPoint(e.getPoint());
                    if (row >= 0) {
                        hallTable.setRowSelectionInterval(row, row);
                        popupMenu.show(e.getComponent(), e.getX(), e.getY());
                    }
                }
            }
        });
        
        // 添加按钮事件监听
        addButton.addActionListener(e -> showHallDialog(null));
        editItem.addActionListener(e -> {
            int selectedRow = hallTable.getSelectedRow();
            if (selectedRow >= 0) {
                int hallId = (int) hallTable.getValueAt(selectedRow, 0);
                try {
                    Hall hall = hallService.getHallById(hallId);
                    if (hall != null) {
                        showHallDialog(hall);
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "获取影厅信息失败：" + ex.getMessage());
                }
            }
        });
        deleteItem.addActionListener(e -> {
            int selectedRow = hallTable.getSelectedRow();
            if (selectedRow >= 0) {
                int hallId = (int) hallTable.getValueAt(selectedRow, 0);
                deleteHall(hallId);
            }
        });
        refreshButton.addActionListener(e -> loadHallData());
        searchButton.addActionListener(e -> searchHalls());
        
        // 添加表格到滚动面板
        JScrollPane scrollPane = new JScrollPane(hallTable);
        add(scrollPane, BorderLayout.CENTER);
    }
    
    private void loadHallData() {
        try {
            List<Hall> halls = hallService.getAllHalls();
            updateTableData(halls);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "加载影厅数据失败：" + e.getMessage());
        }
    }
    
    private void updateTableData(List<Hall> halls) {
        tableModel.setRowCount(0);
        for (Hall hall : halls) {
            Object[] rowData = {
                hall.getId(),
                hall.getName(),
                hall.getCapacity(),
                hall.getCreateTime(),
                hall.getUpdateTime()
            };
            tableModel.addRow(rowData);
        }
    }
    
    private void showHallDialog(Hall hall) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), 
                                   hall == null ? "添加影厅" : "编辑影厅", true);
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);
        
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // 创建表单组件
        JTextField nameField = new JTextField(20);
        JSpinner capacitySpinner = new JSpinner(new SpinnerNumberModel(100, 1, 999, 1));
        
        // 如果是编辑模式，填充现有数据
        if (hall != null) {
            nameField.setText(hall.getName());
            capacitySpinner.setValue(hall.getCapacity());
        }
        
        // 添加组件到面板
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("影厅名称："), gbc);
        gbc.gridx = 1;
        panel.add(nameField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("座位数："), gbc);
        gbc.gridx = 1;
        panel.add(capacitySpinner, gbc);
        
        // 添加按钮
        JPanel buttonPanel = new JPanel();
        JButton saveButton = new JButton("保存");
        JButton cancelButton = new JButton("取消");
        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);
        
        gbc.gridx = 0; gbc.gridy = 2;
        gbc.gridwidth = 2;
        panel.add(buttonPanel, gbc);
        
        // 添加按钮事件
        saveButton.addActionListener(e -> {
            try {
                String name = nameField.getText().trim();
                int capacity = (int) capacitySpinner.getValue();
                
                if (name.isEmpty()) {
                    throw new IllegalArgumentException("请填写影厅名称");
                }
                
                // 创建或更新影厅对象
                Hall newHall = hall == null ? new Hall() : hall;
                newHall.setName(name);
                newHall.setCapacity(capacity);
                
                boolean success;
                if (hall == null) {
                    success = hallService.addHall(newHall);
                } else {
                    success = hallService.updateHall(newHall);
                }
                
                if (success) {
                    dialog.dispose();
                    loadHallData();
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
    
    private void deleteHall(int hallId) {
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "确定要删除这个影厅吗？",
            "删除确认",
            JOptionPane.YES_NO_OPTION
        );
        
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                if (hallService.deleteHall(hallId)) {
                    loadHallData();
                    JOptionPane.showMessageDialog(this, "删除成功！");
                } else {
                    JOptionPane.showMessageDialog(this, "删除失败！");
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "删除失败：" + e.getMessage());
            }
        }
    }
    
    private void searchHalls() {
        String keyword = searchField.getText().trim();
        try {
            List<Hall> halls;
            if (keyword.isEmpty()) {
                halls = hallService.getAllHalls();
            } else {
                halls = hallService.searchHalls(keyword);
            }
            updateTableData(halls);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "搜索失败：" + e.getMessage());
        }
    }
} 