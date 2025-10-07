import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;

public class ScreeningManagePanel extends JPanel {
    private ScreeningService screeningService;
    private MovieService movieService;
    private HallService hallService;
    private JTable screeningTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private JComboBox<String> searchTypeComboBox;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
    private SimpleDateFormat dateTimeFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
    
    public ScreeningManagePanel() {
        screeningService = new ScreeningService();
        movieService = new MovieService();
        hallService = new HallService();
        initComponents();
        loadScreeningData();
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
        searchTypeComboBox = new JComboBox<>(new String[]{"按日期", "按电影"});
        searchPanel.add(new JLabel("搜索："));
        searchPanel.add(searchTypeComboBox);
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(new JLabel("(日期格式: yyyy-MM-dd)"));
        
        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton addButton = new JButton("添加放映计划");
        JButton refreshButton = new JButton("刷新");
        buttonPanel.add(addButton);
        buttonPanel.add(refreshButton);
        
        topPanel.add(searchPanel, BorderLayout.WEST);
        topPanel.add(buttonPanel, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);
        
        // 创建表格
        String[] columnNames = {"ID", "电影", "影厅", "开始时间", "结束时间", "价格", "VIP价格"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        screeningTable = new JTable(tableModel);
        screeningTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // 设置表格列宽
        screeningTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        screeningTable.getColumnModel().getColumn(1).setPreferredWidth(200);
        screeningTable.getColumnModel().getColumn(2).setPreferredWidth(100);
        screeningTable.getColumnModel().getColumn(3).setPreferredWidth(150);
        screeningTable.getColumnModel().getColumn(4).setPreferredWidth(150);
        screeningTable.getColumnModel().getColumn(5).setPreferredWidth(100);
        screeningTable.getColumnModel().getColumn(6).setPreferredWidth(100);
        
        // 添加表格右键菜单
        JPopupMenu popupMenu = new JPopupMenu();
        JMenuItem editItem = new JMenuItem("编辑");
        JMenuItem deleteItem = new JMenuItem("删除");
        popupMenu.add(editItem);
        popupMenu.add(deleteItem);
        
        screeningTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseReleased(MouseEvent e) {
                if (e.isPopupTrigger()) {
                    int row = screeningTable.rowAtPoint(e.getPoint());
                    if (row >= 0) {
                        screeningTable.setRowSelectionInterval(row, row);
                        popupMenu.show(e.getComponent(), e.getX(), e.getY());
                    }
                }
            }
        });
        
        // 添加按钮事件监听
        addButton.addActionListener(e -> showScreeningDialog(null));
        editItem.addActionListener(e -> {
            int selectedRow = screeningTable.getSelectedRow();
            if (selectedRow >= 0) {
                int screeningId = (int) screeningTable.getValueAt(selectedRow, 0);
                try {
                    Screening screening = screeningService.getScreeningById(screeningId);
                    if (screening != null) {
                        showScreeningDialog(screening);
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "获取放映计划信息失败：" + ex.getMessage());
                }
            }
        });
        deleteItem.addActionListener(e -> {
            int selectedRow = screeningTable.getSelectedRow();
            if (selectedRow >= 0) {
                int screeningId = (int) screeningTable.getValueAt(selectedRow, 0);
                deleteScreening(screeningId);
            }
        });
        refreshButton.addActionListener(e -> loadScreeningData());
        searchButton.addActionListener(e -> searchScreenings());
        
        // 添加表格到滚动面板
        JScrollPane scrollPane = new JScrollPane(screeningTable);
        add(scrollPane, BorderLayout.CENTER);
    }
    
    private void loadScreeningData() {
        try {
            List<Screening> screenings = screeningService.getAllScreenings();
            updateTableData(screenings);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "加载放映计划数据失败：" + e.getMessage());
        }
    }
    
    private void updateTableData(List<Screening> screenings) {
        tableModel.setRowCount(0);
        for (Screening screening : screenings) {
            Object[] rowData = {
                screening.getId(),
                screening.getMovieTitle(),
                screening.getHallName(),
                dateTimeFormat.format(screening.getStartTime()),
                dateTimeFormat.format(screening.getEndTime()),
                screening.getPrice(),
                screening.getVipPrice()
            };
            tableModel.addRow(rowData);
        }
    }
    
    private void showScreeningDialog(Screening screening) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), 
                                   screening == null ? "添加放映计划" : "编辑放映计划", true);
        dialog.setSize(500, 400);
        dialog.setLocationRelativeTo(this);
        
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        try {
            // 获取所有电影和影厅
            List<Movie> movies = movieService.getAllMovies();
            List<Hall> halls = hallService.getAllHalls();
            
            // 创建电影和影厅下拉框
            JComboBox<String> movieComboBox = new JComboBox<>();
            JComboBox<String> hallComboBox = new JComboBox<>();
            
            // 电影ID到索引的映射
            Map<Integer, Integer> movieIdToIndex = new HashMap<>();
            int index = 0;
            for (Movie movie : movies) {
                movieComboBox.addItem(movie.getTitle());
                movieIdToIndex.put(movie.getId(), index++);
            }
            
            // 影厅ID到索引的映射
            Map<Integer, Integer> hallIdToIndex = new HashMap<>();
            index = 0;
            for (Hall hall : halls) {
                hallComboBox.addItem(hall.getName());
                hallIdToIndex.put(hall.getId(), index++);
            }
            
            // 创建表单组件
            JTextField startTimeField = new JTextField(20);
            JTextField endTimeField = new JTextField(20);
            JTextField priceField = new JTextField(20);
            JTextField vipPriceField = new JTextField(20);
            
            // 如果是编辑模式，填充现有数据
            if (screening != null) {
                movieComboBox.setSelectedIndex(movieIdToIndex.get(screening.getMovieId()));
                hallComboBox.setSelectedIndex(hallIdToIndex.get(screening.getHallId()));
                startTimeField.setText(dateTimeFormat.format(screening.getStartTime()));
                endTimeField.setText(dateTimeFormat.format(screening.getEndTime()));
                priceField.setText(screening.getPrice().toString());
                vipPriceField.setText(screening.getVipPrice().toString());
            }
            
            // 添加组件到面板
            gbc.gridx = 0; gbc.gridy = 0;
            panel.add(new JLabel("电影："), gbc);
            gbc.gridx = 1;
            panel.add(movieComboBox, gbc);
            
            gbc.gridx = 0; gbc.gridy = 1;
            panel.add(new JLabel("影厅："), gbc);
            gbc.gridx = 1;
            panel.add(hallComboBox, gbc);
            
            gbc.gridx = 0; gbc.gridy = 2;
            panel.add(new JLabel("开始时间："), gbc);
            gbc.gridx = 1;
            panel.add(startTimeField, gbc);
            
            gbc.gridx = 0; gbc.gridy = 3;
            panel.add(new JLabel("结束时间："), gbc);
            gbc.gridx = 1;
            panel.add(endTimeField, gbc);
            
            gbc.gridx = 0; gbc.gridy = 4;
            panel.add(new JLabel("价格："), gbc);
            gbc.gridx = 1;
            panel.add(priceField, gbc);
            
            gbc.gridx = 0; gbc.gridy = 5;
            panel.add(new JLabel("VIP价格："), gbc);
            gbc.gridx = 1;
            panel.add(vipPriceField, gbc);
            
            // 添加按钮
            JPanel buttonPanel = new JPanel();
            JButton saveButton = new JButton("保存");
            JButton cancelButton = new JButton("取消");
            buttonPanel.add(saveButton);
            buttonPanel.add(cancelButton);
            
            gbc.gridx = 0; gbc.gridy = 6;
            gbc.gridwidth = 2;
            panel.add(buttonPanel, gbc);
            
            // 添加按钮事件
            saveButton.addActionListener(e -> {
                try {
                    // 获取选中的电影和影厅ID
                    Movie selectedMovie = movies.get(movieComboBox.getSelectedIndex());
                    Hall selectedHall = halls.get(hallComboBox.getSelectedIndex());
                    
                    // 解析时间
                    Date startTime = dateTimeFormat.parse(startTimeField.getText().trim());
                    Date endTime = dateTimeFormat.parse(endTimeField.getText().trim());
                    
                    // 验证时间
                    if (startTime.after(endTime)) {
                        throw new IllegalArgumentException("开始时间不能晚于结束时间");
                    }
                    
                    // 验证价格
                    BigDecimal price = new BigDecimal(priceField.getText().trim());
                    BigDecimal vipPrice = new BigDecimal(vipPriceField.getText().trim());
                    
                    if (price.compareTo(BigDecimal.ZERO) <= 0 || vipPrice.compareTo(BigDecimal.ZERO) <= 0) {
                        throw new IllegalArgumentException("价格必须大于0");
                    }
                    
                    // 创建或更新放映计划对象
                    Screening newScreening = screening == null ? new Screening() : screening;
                    newScreening.setMovieId(selectedMovie.getId());
                    newScreening.setHallId(selectedHall.getId());
                    newScreening.setStartTime(startTime);
                    newScreening.setEndTime(endTime);
                    newScreening.setPrice(price);
                    newScreening.setVipPrice(vipPrice);
                    
                    boolean success;
                    if (screening == null) {
                        success = screeningService.addScreening(newScreening);
                    } else {
                        success = screeningService.updateScreening(newScreening);
                    }
                    
                    if (success) {
                        dialog.dispose();
                        loadScreeningData();
                        JOptionPane.showMessageDialog(this, "保存成功！");
                    } else {
                        JOptionPane.showMessageDialog(this, "保存失败！");
                    }
                } catch (ParseException ex) {
                    JOptionPane.showMessageDialog(this, "时间格式错误，请使用格式：yyyy-MM-dd HH:mm:ss");
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "保存失败：" + ex.getMessage());
                }
            });
            
            cancelButton.addActionListener(e -> dialog.dispose());
            
            dialog.add(panel);
            dialog.setVisible(true);
            
        } catch (Exception e) {
            dialog.dispose();
            JOptionPane.showMessageDialog(this, "初始化对话框失败：" + e.getMessage());
        }
    }
    
    private void deleteScreening(int screeningId) {
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "确定要删除这个放映计划吗？",
            "删除确认",
            JOptionPane.YES_NO_OPTION
        );
        
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                if (screeningService.deleteScreening(screeningId)) {
                    loadScreeningData();
                    JOptionPane.showMessageDialog(this, "删除成功！");
                } else {
                    JOptionPane.showMessageDialog(this, "删除失败！");
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "删除失败：" + e.getMessage());
            }
        }
    }
    
    private void searchScreenings() {
        try {
            String searchText = searchField.getText().trim();
            List<Screening> screenings;
            
            if (searchText.isEmpty()) {
                screenings = screeningService.getAllScreenings();
            } else if (searchTypeComboBox.getSelectedIndex() == 0) {
                // 按日期搜索
                try {
                    Date date = dateFormat.parse(searchText);
                    screenings = screeningService.searchScreeningsByDate(date);
                } catch (ParseException e) {
                    JOptionPane.showMessageDialog(this, "日期格式错误，请使用格式：yyyy-MM-dd");
                    return;
                }
            } else {
                // 按电影名称搜索
                screenings = screeningService.searchScreenings(searchText);
            }
            
            updateTableData(screenings);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "搜索失败：" + e.getMessage());
        }
    }
} 