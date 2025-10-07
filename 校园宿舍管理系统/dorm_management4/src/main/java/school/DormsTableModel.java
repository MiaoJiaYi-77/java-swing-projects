package school;


import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;

public class DormsTableModel extends AbstractTableModel {
    private ArrayList<Dorm> dorms;
    private String[] columnNames = {"寝室号", "寝室主管", "寝室电话", "寝室容量"};

    public DormsTableModel() {
        dorms = new ArrayList<>();
    }

    public void setDorms(ArrayList<Dorm> dorms) {
        this.dorms = dorms;
        fireTableDataChanged();
    }

    @Override
    public int getRowCount() {
        return dorms.size();
    }

    @Override
    public int getColumnCount() {
        return columnNames.length;
    }

    @Override
    public String getColumnName(int column) {
        return columnNames[column];
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Dorm dorm = dorms.get(rowIndex);
        switch (columnIndex) {
            case 0:
                return dorm.getDno();
            case 1:
                return dorm.getDpo();
            case 2:
                return dorm.getDphone();
            case 3:
                return dorm.getDcap();
        }
        return null;
    }
}

