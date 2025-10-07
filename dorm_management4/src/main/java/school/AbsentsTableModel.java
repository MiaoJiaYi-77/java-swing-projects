package school;

import javax.swing.table.AbstractTableModel;
import java.util.List;
import java.text.SimpleDateFormat;

public class AbsentsTableModel extends AbstractTableModel {
    private List<Absent> absents;
    private String[] columnNames = {"学号", "姓名", "寝室号", "缺寝时间", "缺寝原因"};
    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");

    public AbsentsTableModel(List<Absent> absents) {
        this.absents = absents;
    }

    public void setAbsents(List<Absent> absents) {
        this.absents = absents;
        fireTableDataChanged();
    }

    @Override
    public int getRowCount() {
        return absents.size();
    }

    @Override
    public int getColumnCount() {
        return columnNames.length;
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Absent absent = absents.get(rowIndex);
        switch (columnIndex) {
            case 0:
                return absent.getSno();
            case 1:
                return absent.getSname();
            case 2:
                return absent.getDno();
            case 3:
                return dateFormat.format(absent.getAtime());
            case 4:
                return absent.getAreason();
            default:
                return null;
        }
    }

    @Override
    public String getColumnName(int column) {
        return columnNames[column];
    }
}
