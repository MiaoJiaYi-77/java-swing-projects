import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class CinemaManagePanel extends BaseTablePanel {
    private CinemaService cinemaService;
    
    public CinemaManagePanel() {
        cinemaService = new CinemaService();
        loadData();
    }
    
    @Override
    protected String[] getColumnNames() {
        return new String[]{"ID", "影院名称", "地址", "联系电话", "创建时间", "更新时间"};
    }
    
    @Override
    protected void setColumnWidths() {
        table.getColumnModel().getColumn(0).setPreferredWidth(50);
        table.getColumnModel().getColumn(1).setPreferredWidth(150);
        table.getColumnModel().getColumn(2).setPreferredWidth(250);
        table.getColumnModel().getColumn(3).setPreferredWidth(120);
        table.getColumnModel().getColumn(4).setPreferredWidth(150);
        table.getColumnModel().getColumn(5).setPreferredWidth(150);
    }
    
    @Override
    protected JPanel createSearchPanel() {
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchField = new JTextField(20);
        JButton searchButton = new JButton("搜索");
        
        searchPanel.add(new JLabel("影院名称："));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        
        searchButton.addActionListener(e -> searchCinemas());
        return searchPanel;
    }
    
    @Override
    protected JPanel createButtonPanel() {
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton addButton = new JButton("添加影院");
        JButton editButton = new JButton("编辑影院");
        JButton deleteButton = new JButton("删除影院");
        JButton refreshButton = new JButton("刷新");
        
        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(refreshButton);
        
        addButton.addActionListener(e -> showCinemaDialog(null));
        editButton.addActionListener(e -> editSelectedCinema());
        deleteButton.addActionListener(e -> deleteSelectedCinema());
        refreshButton.addActionListener(e -> loadData());
        
        return buttonPanel;
    }
    
    @Override
    protected void loadData() {
        try {
            List<Cinema> cinemas = cinemaService.getAllCinemas();
            updateTableData(cinemas);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "加载影院数据失败：" + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void updateTableData(List<Cinema> cinemas) {
        tableModel.setRowCount(0);
        for (Cinema cinema : cinemas) {
            Object[] rowData = {
                cinema.getId(),
                cinema.getName(),
                cinema.getAddress(),
                cinema.getPhone(),
                cinema.getCreateTime(),
                cinema.getUpdateTime()
            };
            tableModel.addRow(rowData);
        }
    }
    
    private void searchCinemas() {
        String keyword = searchField.getText().trim();
        try {
            List<Cinema> cinemas = cinemaService.searchCinemas(keyword);
            updateTableData(cinemas);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "搜索影院失败：" + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void showCinemaDialog(Cinema cinema) {
        boolean isAdd = (cinema == null);
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), 
            isAdd ? "添加影院" : "编辑影院", true);
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);
        
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);
        
        // 影院名称
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("影院名称："), gbc);
        JTextField nameField = new JTextField(20);
        if (!isAdd) nameField.setText(cinema.getName());
        gbc.gridx = 1;
        panel.add(nameField, gbc);
        
        // 地址
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("地址："), gbc);
        JTextField addressField = new JTextField(20);
        if (!isAdd) addressField.setText(cinema.getAddress());
        gbc.gridx = 1;
        panel.add(addressField, gbc);
        
        // 联系电话
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("联系电话："), gbc);
        JTextField phoneField = new JTextField(20);
        if (!isAdd) phoneField.setText(cinema.getPhone());
        gbc.gridx = 1;
        panel.add(phoneField, gbc);
        
        // 按钮面板
        JPanel buttonPanel = new JPanel();
        JButton saveButton = new JButton("保存");
        JButton cancelButton = new JButton("取消");
        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);
        
        gbc.gridx = 0; gbc.gridy = 3;
        gbc.gridwidth = 2;
        panel.add(buttonPanel, gbc);
        
        saveButton.addActionListener(e -> {
            try {
                String name = nameField.getText().trim();
                String address = addressField.getText().trim();
                String phone = phoneField.getText().trim();
                
                if (name.isEmpty() || address.isEmpty() || phone.isEmpty()) {
                    throw new IllegalArgumentException("请填写所有必填字段");
                }
                
                Cinema newCinema = isAdd ? new Cinema() : cinema;
                newCinema.setName(name);
                newCinema.setAddress(address);
                newCinema.setPhone(phone);
                
                boolean success;
                if (isAdd) {
                    success = cinemaService.addCinema(newCinema);
                } else {
                    success = cinemaService.updateCinema(newCinema);
                }
                
                if (success) {
                    dialog.dispose();
                    loadData();
                    JOptionPane.showMessageDialog(this, 
                        isAdd ? "影院添加成功" : "影院更新成功", 
                        "成功", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, 
                        isAdd ? "影院添加失败" : "影院更新失败", 
                        "错误", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, 
                    "操作失败：" + ex.getMessage(), 
                    "错误", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        cancelButton.addActionListener(e -> dialog.dispose());
        
        dialog.add(panel);
        dialog.setVisible(true);
    }
    
    private void editSelectedCinema() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请先选择一个影院", "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        int cinemaId = (int) table.getValueAt(selectedRow, 0);
        try {
            Cinema cinema = cinemaService.getCinemaById(cinemaId);
            if (cinema != null) {
                showCinemaDialog(cinema);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "获取影院信息失败：" + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void deleteSelectedCinema() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请先选择一个影院", "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        int cinemaId = (int) table.getValueAt(selectedRow, 0);
        String cinemaName = (String) table.getValueAt(selectedRow, 1);
        
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "确定要删除影院 " + cinemaName + " 吗？",
            "确认删除",
            JOptionPane.YES_NO_OPTION
        );
        
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                boolean success = cinemaService.deleteCinema(cinemaId);
                if (success) {
                    loadData();
                    JOptionPane.showMessageDialog(this, "影院删除成功", "成功", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, "影院删除失败", "错误", JOptionPane.ERROR_MESSAGE);
                }
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "删除影院失败：" + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    @Override
    protected JPanel createBottomPanel() {
        return null; // 不需要底部面板
    }
} 