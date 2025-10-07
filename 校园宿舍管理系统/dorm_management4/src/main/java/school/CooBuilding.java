package school;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class CooBuilding extends JPanel {
    private JTable table;
    private BuildingsTableModel tableModel;

    public CooBuilding() {
        setLayout(new BorderLayout());

        BuildingDAO buildingDAO = new BuildingDAO();
        List<Building> buildings = buildingDAO.getBuildings();
        tableModel = new BuildingsTableModel(buildings);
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
            public void actionPerformed(ActionEvent e) {
                Building building = new Building(JOptionPane.showInputDialog("宿舍楼名称"),
                        JOptionPane.showInputDialog("楼层"),
                        JOptionPane.showInputDialog("管理员"),
                        JOptionPane.showInputDialog("容量"));
                if (buildingDAO.addBuilding(building)) {
                    loadBuildings();
                } else {
                    JOptionPane.showMessageDialog(null, "添加失败");
                }
            }
        });

        editButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                int selectedRow = table.getSelectedRow();
                if (selectedRow >= 0) {
                    String bname = (String) tableModel.getValueAt(selectedRow, 0);
                    Building building = new Building(bname,
                            JOptionPane.showInputDialog("新楼层", tableModel.getValueAt(selectedRow, 1)),
                            JOptionPane.showInputDialog("新管理员", tableModel.getValueAt(selectedRow, 2)),
                            JOptionPane.showInputDialog("新容量", tableModel.getValueAt(selectedRow, 3)));
                    if (buildingDAO.updateBuilding(building)) {
                        loadBuildings();
                    } else {
                        JOptionPane.showMessageDialog(null, "修改失败");
                    }
                } else {
                    JOptionPane.showMessageDialog(null, "请选择要修改的行");
                }
            }
        });

        deleteButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                int selectedRow = table.getSelectedRow();
                if (selectedRow >= 0) {
                    String bname = (String) tableModel.getValueAt(selectedRow, 0);
                    if (buildingDAO.deleteBuilding(bname)) {
                        loadBuildings();
                    } else {
                        JOptionPane.showMessageDialog(null, "删除失败");
                    }
                } else {
                    JOptionPane.showMessageDialog(null, "请选择要删除的行");
                }
            }
        });
    }

    private void loadBuildings() {
        BuildingDAO buildingDAO = new BuildingDAO();
        List<Building> buildings = buildingDAO.getBuildings();
        tableModel.setBuildings(buildings);
        tableModel.fireTableDataChanged();
    }
}
