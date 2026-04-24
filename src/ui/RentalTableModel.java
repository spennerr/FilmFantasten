package ui;

import model.Rental;
import repository.MovieRepository;
import javax.swing.table.AbstractTableModel;
import java.util.List;

public class RentalTableModel extends AbstractTableModel {
    private final String[] columnNames = {"Uthyrnings ID", "Film", "Lånedatum", "Sista datum"};
    private List<Rental> rentals;
    private final MovieRepository movieRepo;

    public RentalTableModel(List<Rental> rentals, MovieRepository movieRepo) {
        this.rentals = rentals;
        this.movieRepo = movieRepo;
    }

    public void setRentals(List<Rental> rentals) {
        this.rentals = rentals;
        fireTableDataChanged();
    }

    @Override
    public int getRowCount() { return rentals.size(); }
    @Override
    public int getColumnCount() { return columnNames.length; }
    @Override
    public String getColumnName(int col) { return columnNames[col]; }

    @Override
    public Object getValueAt(int row, int col) {
        Rental r = rentals.get(row);
        return switch (col) {
            case 0 -> r.getId();
            case 1 -> movieRepo.findById(r.getMovieId()).map(m -> m.getTitle()).orElse("Okänd film");
            case 2 -> r.getRentalDate();
            case 3 -> r.getDueDate();
            default -> null;
        };
    }
}
