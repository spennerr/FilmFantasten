package ui;

import model.Customer;
import javax.swing.table.AbstractTableModel;
import java.util.List;

public class CustomerTableModel extends AbstractTableModel {
    private final String[] columnNames = {"ID", "Namn", "Personnummer", "E-post", "Telefon"};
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
    public String getColumnName(int column) { return columnNames[column]; }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Customer customer = customers.get(rowIndex);
        return switch (columnIndex) {
            case 0 -> customer.getId();
            case 1 -> customer.getName();
            case 2 -> customer.getPersonalNumber();
            case 3 -> customer.getEmail();
            case 4 -> customer.getPhone();
            default -> null;
        };
    }
}
