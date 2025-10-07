package school;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class CooDormManager extends JPanel {
    private JTable table;
    private DormManagersTableModel tableModel;

    public CooDormManager() {
        setLayout(new BorderLayout());

        DormManagerDAO dormManagerDAO = new DormManagerDAO();
        List<DormManager> dormManagers = dormManagerDAO.getAllDormManagers();
        tableModel = new DormManagersTableModel(dormManagers);
        table = new JTable(tableModel);

        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel panel = new JPanel(new FlowLayout());
        JButton addButton = new JButton("添加");
        JButton editButton = new JButton("修改");
        JButton deleteButton = new JButton("删除");
        panel.add(addButton);
        panel.add(editButton);
        panel.add(deleteButton);

        add(panel, BorderLayout.SOUTH);

        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String name = JOptionPane.showInputDialog("姓名");
                String gender = JOptionPane.showInputDialog("性别");
                String phone = JOptionPane.showInputDialog("电话号码");
                DormManager dormManager = new DormManager(name, gender, phone);
                if (dormManagerDAO.addDormManager(dormManager)) {
                    loadDormManagers();
                } else {
                    JOptionPane.showMessageDialog(null, "添加失败");
                }
            }
        });

        editButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int selectedRow = table.getSelectedRow();
                if (selectedRow >= 0) {
                    int managerId = (int) tableModel.getValueAt(selectedRow, 0);
                    String name = JOptionPane.showInputDialog("新姓名");
                    String gender = JOptionPane.showInputDialog("新性别");
                    String phone = JOptionPane.showInputDialog("新电话号码");
                    DormManager dormManager = new DormManager(name, gender, phone);
                    dormManager.setManagerId(managerId);
                    if (dormManagerDAO.updateDormManager(dormManager)) {
                        loadDormManagers();
                    } else {
                        JOptionPane.showMessageDialog(null, "修改失败");
                    }
                } else {
                    JOptionPane.showMessageDialog(null, "请选择要修改的行");
                }
            }
        });

        deleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int selectedRow = table.getSelectedRow();
                if (selectedRow >= 0) {
                    int managerId = (int) tableModel.getValueAt(selectedRow, 0);
                    if (dormManagerDAO.deleteDormManager(managerId)) {
                        loadDormManagers();
                    } else {
                        JOptionPane.showMessageDialog(null, "删除失败");
                    }
                } else {
                    JOptionPane.showMessageDialog(null, "请选择要删除的行");
                }
            }
        });
    }

    private void loadDormManagers() {
        DormManagerDAO dormManagerDAO = new DormManagerDAO();
        List<DormManager> dormManagers = dormManagerDAO.getAllDormManagers();
        tableModel.setDormManagers(dormManagers);
        tableModel.fireTableDataChanged();
    }
}
