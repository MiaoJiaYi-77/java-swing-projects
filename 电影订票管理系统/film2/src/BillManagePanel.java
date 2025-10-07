import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.File;
import java.io.FileWriter;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

public class BillManagePanel extends BaseTablePanel {
    private BillService billService;
    private User currentUser;
    private JLabel totalAmountLabel;
    private JComboBox<String> timeRangeComboBox;
    
    public BillManagePanel(User user) {
        this.currentUser = user;
        billService = new BillService();
        loadData();
    }
    
    @Override
    protected String[] getColumnNames() {
        return new String[]{"订单ID", "用户名", "电影名称", "座位号", "放映时间", "金额", "创建时间"};
    }
    
    @Override
    protected void setColumnWidths() {
        table.getColumnModel().getColumn(0).setPreferredWidth(80);
        table.getColumnModel().getColumn(1).setPreferredWidth(100);
        table.getColumnModel().getColumn(2).setPreferredWidth(200);
        table.getColumnModel().getColumn(3).setPreferredWidth(80);
        table.getColumnModel().getColumn(4).setPreferredWidth(150);
        table.getColumnModel().getColumn(5).setPreferredWidth(80);
        table.getColumnModel().getColumn(6).setPreferredWidth(150);
    }
    
    @Override
    protected JPanel createSearchPanel() {
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchField = new JTextField(15);
        timeRangeComboBox = new JComboBox<>(new String[]{
            "全部", "今天", "最近7天", "最近30天", "本月", "上月"
        });
        JButton searchButton = new JButton("搜索");
        
        searchPanel.add(new JLabel("用户名："));
        searchPanel.add(searchField);
        searchPanel.add(new JLabel("时间范围："));
        searchPanel.add(timeRangeComboBox);
        searchPanel.add(searchButton);
        
        searchButton.addActionListener(e -> searchBills());
        return searchPanel;
    }
    
    @Override
    protected JPanel createButtonPanel() {
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton exportButton = new JButton("导出账单");
        JButton refreshButton = new JButton("刷新");
        
        buttonPanel.add(exportButton);
        buttonPanel.add(refreshButton);
        
        exportButton.addActionListener(this::exportBills);
        refreshButton.addActionListener(e -> loadData());
        
        return buttonPanel;
    }
    
    @Override
    protected JPanel createBottomPanel() {
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        totalAmountLabel = new JLabel("总金额：¥0.00");
        bottomPanel.add(totalAmountLabel);
        return bottomPanel;
    }
    
    @Override
    protected void loadData() {
        try {
            List<Bill> bills = billService.getAllBills();
            updateTableData(bills);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "加载账单数据失败：" + e.getMessage());
        }
    }
    
    private void updateTableData(List<Bill> bills) {
        tableModel.setRowCount(0);
        for (Bill bill : bills) {
            Object[] rowData = {
                bill.getOrderId(),
                bill.getUsername(),
                bill.getMovieTitle(),
                bill.getSeatNumber(),
                dateFormat.format(bill.getScreeningTime()),
                String.format("%.2f", bill.getAmount()),
                dateFormat.format(bill.getCreateTime())
            };
            tableModel.addRow(rowData);
        }
        
        // 更新总金额
        double totalAmount = billService.getTotalAmount(bills);
        totalAmountLabel.setText(String.format("总金额：¥%.2f", totalAmount));
    }
    
    private void searchBills() {
        try {
            String username = searchField.getText().trim();
            String timeRange = (String) timeRangeComboBox.getSelectedItem();
            
            Date startDate = null;
            Date endDate = new Date();
            Calendar cal = Calendar.getInstance();
            
            // 设置时间范围
            switch (timeRange) {
                case "今天":
                    cal.set(Calendar.HOUR_OF_DAY, 0);
                    cal.set(Calendar.MINUTE, 0);
                    cal.set(Calendar.SECOND, 0);
                    startDate = cal.getTime();
                    break;
                case "最近7天":
                    cal.add(Calendar.DAY_OF_MONTH, -7);
                    startDate = cal.getTime();
                    break;
                case "最近30天":
                    cal.add(Calendar.DAY_OF_MONTH, -30);
                    startDate = cal.getTime();
                    break;
                case "本月":
                    cal.set(Calendar.DAY_OF_MONTH, 1);
                    startDate = cal.getTime();
                    break;
                case "上月":
                    cal.add(Calendar.MONTH, -1);
                    cal.set(Calendar.DAY_OF_MONTH, 1);
                    startDate = cal.getTime();
                    cal.add(Calendar.MONTH, 1);
                    cal.add(Calendar.SECOND, -1);
                    endDate = cal.getTime();
                    break;
            }
            
            List<Bill> bills;
            if (startDate != null) {
                bills = billService.getBillsByDateRange(startDate, endDate);
            } else {
                bills = billService.getAllBills();
            }
            
            // 按用户名过滤
            if (!username.isEmpty()) {
                bills.removeIf(bill -> 
                    !bill.getUsername().toLowerCase().contains(username.toLowerCase())
                );
            }
            
            updateTableData(bills);
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "搜索失败：" + e.getMessage());
        }
    }
    
    private void exportBills(ActionEvent e) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("导出账单");
        fileChooser.setSelectedFile(new File("账单报表.csv"));
        
        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                File file = fileChooser.getSelectedFile();
                if (!file.getName().toLowerCase().endsWith(".csv")) {
                    file = new File(file.getAbsolutePath() + ".csv");
                }
                
                try (FileWriter writer = new FileWriter(file)) {
                    // 写入表头
                    writer.write("订单ID,用户名,电影名称,座位号,放映时间,金额,创建时间\n");
                    
                    // 写入数据
                    for (int i = 0; i < tableModel.getRowCount(); i++) {
                        for (int j = 0; j < tableModel.getColumnCount(); j++) {
                            writer.write(tableModel.getValueAt(i, j).toString());
                            if (j < tableModel.getColumnCount() - 1) {
                                writer.write(",");
                            }
                        }
                        writer.write("\n");
                    }
                    
                    JOptionPane.showMessageDialog(this, "账单导出成功！");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "导出失败：" + ex.getMessage());
            }
        }
    }
} 