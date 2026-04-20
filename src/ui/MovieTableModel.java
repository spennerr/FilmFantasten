package ui;

import dto.MovieDTO;
import javax.swing.table.AbstractTableModel;
import java.util.List;

/**
 * En specialiserad bordsmodell för att visa MovieDTO i en JTable.
 * Detta är "best practice" i Swing för att hålla isär data och vy.
 */
public class MovieTableModel extends AbstractTableModel {
    private final String[] columnNames = {"ID", "Titel (År)", "Regissör", "Genre", "Status"};
    private List<MovieDTO> movies;

    public MovieTableModel(List<MovieDTO> movies) {
        this.movies = movies;
    }

    public void setMovies(List<MovieDTO> movies) {
        this.movies = movies;
        fireTableDataChanged(); // Säger till tabellen att rita om sig
    }

    @Override
    public int getRowCount() { return movies.size(); }

    @Override
    public int getColumnCount() { return columnNames.length; }

    @Override
    public String getColumnName(int column) { return columnNames[column]; }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        MovieDTO movie = movies.get(rowIndex);
        return switch (columnIndex) {
            case 0 -> movie.getId();
            case 1 -> movie.getDisplayTitle();
            case 2 -> movie.getDirector();
            case 3 -> movie.getGenre();
            case 4 -> movie.getAvailabilityStatus();
            default -> null;
        };
    }
}
