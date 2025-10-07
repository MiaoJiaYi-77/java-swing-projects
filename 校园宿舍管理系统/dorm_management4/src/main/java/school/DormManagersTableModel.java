package school;

import javax.swing.table.AbstractTableModel;
import java.util.List;

public class DormManagersTableModel extends AbstractTableModel {
    private List<DormManager> dormManagers;
    private String[] columnNames = {"ID", "姓名", "性别", "电话号码"};

    public DormManagersTableModel(List<DormManager> dormManagers) {
        this.dormManagers = dormManagers;
    }

    @Override
    public int getRowCount() {
        return dormManagers.size();
    }

    @Override
    public int getColumnCount() {
        return columnNames.length;
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        DormManager dormManager = dormManagers.get(rowIndex);
        switch (columnIndex) {
            case 0:
                return dormManager.getManagerId();
            case 1:
                return dormManager.getName();
            case 2:
                return dormManager.getGender();
            case 3:
                return dormManager.getPhone();
        }
        return null;
    }

    @Override
    public String getColumnName(int column) {
        return columnNames[column];
    }

    public void setDormManagers(List<DormManager> dormManagers) {
        this.dormManagers = dormManagers;
    }
}
