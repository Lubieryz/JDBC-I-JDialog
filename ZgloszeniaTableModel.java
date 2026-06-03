package serwis;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;


public class ZgloszeniaTableModel extends AbstractTableModel {

    private static final String[] NAZWY_KOLUMN = {"ID", "Sprzęt", "Koszt naprawy (zł)"};
    private List<Zgloszenie> dane;

    public ZgloszeniaTableModel() {
        this.dane = new ArrayList<>();
    }


    public void odswiez() {
        this.dane = DatabaseManager.pobierzWszystkie();
        fireTableDataChanged();
    }

    @Override
    public int getRowCount() {
        return dane.size();
    }

    @Override
    public int getColumnCount() {
        return NAZWY_KOLUMN.length;
    }

    @Override
    public String getColumnName(int column) {
        return NAZWY_KOLUMN[column];
    }

    @Override
    public Class<?> getColumnClass(int columnIndex) {
        return switch (columnIndex) {
            case 0 -> Integer.class;
            case 2 -> Double.class;
            default -> String.class;
        };
    }

    @Override
    public boolean isCellEditable(int row, int col) {
        return false; // tabela tylko do odczytu
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Zgloszenie z = dane.get(rowIndex);
        return switch (columnIndex) {
            case 0 -> z.getId();
            case 1 -> z.getSprzet();
            case 2 -> z.getKosztNaprawy();
            default -> null;
        };
    }
}
