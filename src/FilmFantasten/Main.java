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
import java.awt.Color;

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

        CustomerRepository customerRepo = new CustomerRepository(connection);
        MovieRepository movieRepo = new MovieRepository(connection);
        RentalRepository rentalRepo = new RentalRepository(connection);
        DirectorRepository directorRepo = new DirectorRepository(connection);
        GenreRepository genreRepo = new GenreRepository(connection);

        RentalService rentalService = new RentalService(rentalRepo, movieRepo, customerRepo);
        MovieService movieService = new MovieService(movieRepo);
        MetadataService metadataService = new MetadataService(directorRepo, genreRepo);

        SwingUtilities.invokeLater(() -> {

            UIManager.put("Label.foreground", Color.BLACK);
            UIManager.put("TextField.foreground", Color.BLACK);
            UIManager.put("TextArea.foreground", Color.BLACK);
            UIManager.put("Table.foreground", Color.BLACK);
            UIManager.put("ComboBox.foreground", Color.BLACK);
            UIManager.put("List.foreground", Color.BLACK);
            UIManager.put("Button.foreground", Color.BLACK);
            UIManager.put("CheckBox.foreground", Color.BLACK);

            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ignored) {}

            new LoginFrame(customerRepo, movieRepo, rentalRepo, rentalService, movieService, metadataService).setVisible(true);
        });
    }
}
