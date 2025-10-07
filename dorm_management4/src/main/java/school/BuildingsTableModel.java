package school;

import javax.swing.table.AbstractTableModel;
import java.util.List;

public class BuildingsTableModel extends AbstractTableModel {
    private List<Building> buildings;
    private String[] columnNames = {"宿舍楼名称", "楼层", "管理员", "容量"};

    public BuildingsTableModel(List<Building> buildings) {
        this.buildings = buildings;
    }

    @Override
    public int getRowCount() {
        return buildings.size();
    }

    @Override
    public int getColumnCount() {
        return columnNames.length;
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Building building = buildings.get(rowIndex);
        switch (columnIndex) {
            case 0:
                return building.getBname();
            case 1:
                return building.getFloors();
            case 2:
                return building.getManager();
            case 3:
                return building.getCapacity();
        }
        return null;
    }

    @Override
    public String getColumnName(int column) {
        return columnNames[column];
    }

    public void setBuildings(List<Building> buildings) {
        this.buildings = buildings;
    }
}
