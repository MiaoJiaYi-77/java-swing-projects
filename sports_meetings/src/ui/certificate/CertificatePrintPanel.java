package ui.certificate;

import entity.User;
import utils.DBUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.print.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Vector;

public class CertificatePrintPanel extends JPanel {
    private JComboBox<String> eventComboBox;
    private JTable resultTable;
    private DefaultTableModel tableModel;
    private JButton previewButton;
    private JButton printButton;
    private JButton refreshButton;
    private final User currentUser;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy年MM月dd日");

    public CertificatePrintPanel(User user) {
        this.currentUser = user;
        initComponents();
        setupLayout();
        loadEvents();
    }

    private void initComponents() {
        // 初始化项目下拉框
        eventComboBox = new JComboBox<>();
        eventComboBox.addActionListener(e -> loadResults());

        // 初始化表格
        String[] columnNames = {"ID", "姓名", "学号", "院系", "项目名称", "成绩", "排名"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        resultTable = new JTable(tableModel);
        resultTable.getSelectionModel().setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // 双击表格行预览奖状
        resultTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    previewCertificate();
                }
            }
        });

        // 初始化按钮
        previewButton = new JButton("预览奖状");
        printButton = new JButton("打印奖状");
        refreshButton = new JButton("刷新");

        // 添加按钮事件
        previewButton.addActionListener(e -> previewCertificate());
        printButton.addActionListener(e -> printCertificate());
        refreshButton.addActionListener(e -> loadResults());
    }

    private void setupLayout() {
        setLayout(new BorderLayout());

        // 创建顶部面板
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(new JLabel("选择项目："));
        topPanel.add(eventComboBox);
        topPanel.add(refreshButton);

        // 创建按钮面板
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(previewButton);
        buttonPanel.add(printButton);

        // 添加组件到面板
        add(topPanel, BorderLayout.NORTH);
        add(new JScrollPane(resultTable), BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void loadEvents() {
        eventComboBox.removeAllItems();
        eventComboBox.addItem("全部项目");

        try (Connection conn = DBUtil.getConnection()) {
            String sql = """
                SELECT DISTINCT e.id, e.name, e.type, e.gender
                FROM events e
                JOIN registrations r ON e.id = r.event_id
                WHERE r.ranking IS NOT NULL AND r.ranking <= 3
                ORDER BY e.name
            """;

            PreparedStatement pstmt = conn.prepareStatement(sql);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                String eventItem = rs.getInt("id") + " - " +
                        rs.getString("name") + " (" +
                        rs.getString("gender") + " " +
                        rs.getString("type") + ")";
                eventComboBox.addItem(eventItem);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载项目数据失败：" + e.getMessage());
        }
    }

    private void loadResults() {
        tableModel.setRowCount(0);

        try (Connection conn = DBUtil.getConnection()) {
            StringBuilder sqlBuilder = new StringBuilder();
            sqlBuilder.append("""
                SELECT r.id, u.real_name, u.student_id, u.department,
                       e.name, e.type, e.gender, r.result, r.ranking
                FROM registrations r
                JOIN users u ON r.user_id = u.id
                JOIN events e ON r.event_id = e.id
                WHERE r.ranking IS NOT NULL AND r.ranking <= 3
            """);

            // 如果选择了特定项目，添加筛选条件
            String selectedEvent = (String) eventComboBox.getSelectedItem();
            if (selectedEvent != null && !selectedEvent.equals("全部项目")) {
                String eventId = selectedEvent.split(" - ")[0];
                sqlBuilder.append(" AND e.id = ").append(eventId);
            }

            sqlBuilder.append(" ORDER BY e.name, r.ranking");

            PreparedStatement pstmt = conn.prepareStatement(sqlBuilder.toString());
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getInt("id"));
                row.add(rs.getString("real_name"));
                row.add(rs.getString("student_id"));
                row.add(rs.getString("department"));
                
                String eventName = rs.getString("name") + " (" + 
                                  rs.getString("gender") + " " + 
                                  rs.getString("type") + ")";
                row.add(eventName);
                
                row.add(rs.getString("result"));
                row.add(rs.getInt("ranking"));

                tableModel.addRow(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载获奖数据失败：" + e.getMessage());
        }
    }

    private void previewCertificate() {
        int selectedRow = resultTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请选择要预览奖状的获奖记录");
            return;
        }

        CertificatePreviewDialog dialog = new CertificatePreviewDialog(
            SwingUtilities.getWindowAncestor(this),
            (String) tableModel.getValueAt(selectedRow, 1),  // 姓名
            (String) tableModel.getValueAt(selectedRow, 3),  // 院系
            (String) tableModel.getValueAt(selectedRow, 4),  // 项目名称
            (Integer) tableModel.getValueAt(selectedRow, 6)  // 排名
        );
        dialog.setVisible(true);
    }

    private void printCertificate() {
        int selectedRow = resultTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请选择要打印奖状的获奖记录");
            return;
        }

        String name = (String) tableModel.getValueAt(selectedRow, 1);
        String department = (String) tableModel.getValueAt(selectedRow, 3);
        String eventName = (String) tableModel.getValueAt(selectedRow, 4);
        int ranking = (Integer) tableModel.getValueAt(selectedRow, 6);

        // 创建打印任务
        PrinterJob job = PrinterJob.getPrinterJob();
        job.setPrintable(new CertificatePrintable(name, department, eventName, ranking));

        // 显示打印对话框
        if (job.printDialog()) {
            try {
                job.print();
                JOptionPane.showMessageDialog(this, "奖状打印成功");
            } catch (PrinterException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "打印失败：" + e.getMessage());
            }
        }
    }

    // 奖状预览对话框
    class CertificatePreviewDialog extends JDialog {
        private final String name;
        private final String department;
        private final String eventName;
        private final int ranking;

        public CertificatePreviewDialog(Window owner, String name, String department, String eventName, int ranking) {
            super(owner, "奖状预览", ModalityType.APPLICATION_MODAL);
            this.name = name;
            this.department = department;
            this.eventName = eventName;
            this.ranking = ranking;
            
            initComponents();
            setSize(600, 400);
            setLocationRelativeTo(owner);
        }

        private void initComponents() {
            setLayout(new BorderLayout());
            
            // 创建奖状预览面板
            JPanel previewPanel = new JPanel() {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    drawCertificate(g, getWidth(), getHeight());
                }
            };
            previewPanel.setBackground(Color.WHITE);
            
            // 创建按钮面板
            JPanel buttonPanel = new JPanel();
            JButton printButton = new JButton("打印");
            JButton closeButton = new JButton("关闭");
            
            printButton.addActionListener(e -> {
                PrinterJob job = PrinterJob.getPrinterJob();
                job.setPrintable(new CertificatePrintable(name, department, eventName, ranking));
                
                if (job.printDialog()) {
                    try {
                        job.print();
                        JOptionPane.showMessageDialog(CertificatePreviewDialog.this, "奖状打印成功");
                    } catch (PrinterException ex) {
                        ex.printStackTrace();
                        JOptionPane.showMessageDialog(CertificatePreviewDialog.this, "打印失败：" + ex.getMessage());
                    }
                }
            });
            
            closeButton.addActionListener(e -> dispose());
            
            buttonPanel.add(printButton);
            buttonPanel.add(closeButton);
            
            add(previewPanel, BorderLayout.CENTER);
            add(buttonPanel, BorderLayout.SOUTH);
        }

        private void drawCertificate(Graphics g, int width, int height) {
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            
            // 绘制边框
            g2d.setColor(new Color(0, 102, 204));
            g2d.setStroke(new BasicStroke(2));
            g2d.drawRect(20, 20, width - 40, height - 40);
            
            // 绘制标题
            g2d.setFont(new Font("黑体", Font.BOLD, 36));
            g2d.drawString("获 奖 证 书", width / 2 - 100, 80);
            
            // 绘制内容
            g2d.setColor(Color.BLACK);
            g2d.setFont(new Font("宋体", Font.PLAIN, 18));
            
            // 获奖者信息
            String text1 = department + " " + name + " 同学：";
            g2d.drawString(text1, 60, 130);
            
            // 获奖信息
            String rankText = "";
            switch (ranking) {
                case 1: rankText = "一等奖"; break;
                case 2: rankText = "二等奖"; break;
                case 3: rankText = "三等奖"; break;
                default: rankText = "优胜奖";
            }
            
            String text2 = "    在郑州轻工业大学第一届运动会" + eventName + "比赛中，";
            String text3 = "荣获" + rankText + "，特发此证。";
            
            g2d.drawString(text2, 60, 170);
            g2d.drawString(text3, 60, 210);
            
            // 日期和落款
            String dateStr = "日期：" + dateFormat.format(new Date());
            g2d.drawString(dateStr, 60, 270);
            
            g2d.drawString("郑州轻工业大学体育部", width - 250, 270);
        }
    }

    // 奖状打印类
    class CertificatePrintable implements Printable {
        private final String name;
        private final String department;
        private final String eventName;
        private final int ranking;

        public CertificatePrintable(String name, String department, String eventName, int ranking) {
            this.name = name;
            this.department = department;
            this.eventName = eventName;
            this.ranking = ranking;
        }

        @Override
        public int print(Graphics graphics, PageFormat pageFormat, int pageIndex) throws PrinterException {
            if (pageIndex > 0) {
                return NO_SUCH_PAGE;
            }

            Graphics2D g2d = (Graphics2D) graphics;
            g2d.translate(pageFormat.getImageableX(), pageFormat.getImageableY());
            
            // 获取可打印区域
            double width = pageFormat.getImageableWidth();
            double height = pageFormat.getImageableHeight();
            
            // 绘制奖状
            g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            
            // 绘制边框
            g2d.setColor(new Color(0, 102, 204));
            g2d.setStroke(new BasicStroke(2));
            g2d.drawRect(20, 20, (int)width - 40, (int)height - 40);
            
            // 绘制标题
            g2d.setFont(new Font("黑体", Font.BOLD, 36));
            g2d.drawString("获 奖 证 书", (int)(width / 2) - 100, 80);
            
            // 绘制内容
            g2d.setColor(Color.BLACK);
            g2d.setFont(new Font("宋体", Font.PLAIN, 18));
            
            // 获奖者信息
            String text1 = department + " " + name + " 同学：";
            g2d.drawString(text1, 60, 130);
            
            // 获奖信息
            String rankText = "";
            switch (ranking) {
                case 1: rankText = "一等奖"; break;
                case 2: rankText = "二等奖"; break;
                case 3: rankText = "三等奖"; break;
                default: rankText = "优胜奖";
            }
            
            String text2 = "    在郑州轻工业大学第一届运动会" + eventName + "比赛中，";
            String text3 = "荣获" + rankText + "，特发此证。";
            
            g2d.drawString(text2, 60, 170);
            g2d.drawString(text3, 60, 210);
            
            // 日期和落款
            String dateStr = "日期：" + dateFormat.format(new Date());
            g2d.drawString(dateStr, 60, 270);
            
            g2d.drawString("郑州轻工业大学体育部", (int)width - 250, 270);
            
            return PAGE_EXISTS;
        }
    }
} 