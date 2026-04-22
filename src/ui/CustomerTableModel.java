package ui;

import model.Customer;
import javax.swing.table.AbstractTableModel;
import java.util.List;

public class CustomerTableModel extends AbstractTableModel {
    private final String[] columnNames = {"ID", "Namn", "Personnummer", "Status"};
    private List<Customer> customers;

    public CustomerTableModel(List<Customer> customers) {
        this.customers = customers;
    }

    public void setCustomers(List<Customer> customers) {
        this.customers = customers;
        fireTableDataChanged();
    }

    @Override
    public int getRowCount() { return customers.size(); }
    @Override
    public int getColumnCount() { return columnNames.length; }
    @Override
    public String getColumnName(int col) { return columnNames[col]; }

    @Override
    public Object getValueAt(int row, int col) {
        Customer c = customers.get(row);
        return switch (col) {
            case 0 -> c.getId();
            case 1 -> c.getName();
            case 2 -> c.getPersonalNumber();
            case 3 -> c.isActive() ? "Aktiv" : "🔴 SPÄRRAD";
            default -> null;
        };
    }
}
