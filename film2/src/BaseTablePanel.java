import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.SimpleDateFormat;

public abstract class BaseTablePanel extends JPanel {
    protected JTable table;
    protected DefaultTableModel tableModel;
    protected JTextField searchField;
    protected SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
    
    protected BaseTablePanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        initializeComponents();
    }
    
    protected void initializeComponents() {
        // 创建顶部面板
        JPanel topPanel = createTopPanel();
        add(topPanel, BorderLayout.NORTH);
        
        // 创建表格
        createTable();
        
        // 创建底部面板
        JPanel bottomPanel = createBottomPanel();
        if (bottomPanel != null) {
            add(bottomPanel, BorderLayout.SOUTH);
        }
    }
    
    protected JPanel createTopPanel() {
        JPanel topPanel = new JPanel(new BorderLayout(10, 0));
        JPanel searchPanel = createSearchPanel();
        JPanel buttonPanel = createButtonPanel();
        
        if (searchPanel != null) {
            topPanel.add(searchPanel, BorderLayout.WEST);
        }
        if (buttonPanel != null) {
            topPanel.add(buttonPanel, BorderLayout.EAST);
        }
        
        return topPanel;
    }
    
    protected void createTable() {
        String[] columnNames = getColumnNames();
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // 设置列宽
        setColumnWidths();
        
        // 添加表格到滚动面板
        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);
    }
    
    // 子类需要实现的抽象方法
    protected abstract String[] getColumnNames();
    protected abstract void setColumnWidths();
    protected abstract JPanel createSearchPanel();
    protected abstract JPanel createButtonPanel();
    protected abstract JPanel createBottomPanel();
    protected abstract void loadData();
} 