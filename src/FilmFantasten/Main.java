package FilmFantasten;

import database.DatabaseConnection;
import repository.*;
import service.MetadataService;
import service.MovieService;
import service.RentalService;
import ui.LoginFrame;

import javax.swing.*;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * Huvudklass som startar FilmFantasten Premium.
 * Initierar databaskoppling, repositories, services och startar det grafiska gränssnittet.
 */
public class Main {
    public static void main(String[] args) {
        Connection connection;
        try {
            connection = DatabaseConnection.getConnection();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Kunde inte ansluta till databasen:\n" + e.getMessage(), 
                    "Systemfel", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Datatillgång (Repositories)
        CustomerRepository customerRepo = new CustomerRepository(connection);
        MovieRepository movieRepo = new MovieRepository(connection);
        RentalRepository rentalRepo = new RentalRepository(connection);
        DirectorRepository directorRepo = new DirectorRepository(connection);
        GenreRepository genreRepo = new GenreRepository(connection);

        // Affärslogik (Services)
        RentalService rentalService = new RentalService(rentalRepo, movieRepo, customerRepo);
        MovieService movieService = new MovieService(movieRepo);
        MetadataService metadataService = new MetadataService(directorRepo, genreRepo);

        // Starta det grafiska gränssnittet (Swing)
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}

            new LoginFrame(customerRepo, movieRepo, rentalRepo, rentalService, movieService, metadataService).setVisible(true);
        });
    }
}
