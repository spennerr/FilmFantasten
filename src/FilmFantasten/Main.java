package FilmFantasten;

import database.DatabaseConnection;
import repository.CustomerRepository;
import repository.MovieRepository;
import repository.RentalRepository;
import service.RentalService;
import ui.ConsoleUI;

import java.sql.Connection;
import java.sql.SQLException;

public class Main {
    public static void main(String[] args) {
        // Hämta databasanslutningen
        Connection connection = null;
        try {
            connection = DatabaseConnection.getConnection();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        // Skapa repositories
        CustomerRepository customerRepo = new CustomerRepository(connection);
        MovieRepository movieRepo = new MovieRepository(connection);
        RentalRepository rentalRepo = new RentalRepository(connection);

        // Skapa service – ge den de repositories den behöver
        RentalService rentalService = new RentalService(rentalRepo, movieRepo, customerRepo);

        // Starta UI
        ConsoleUI ui = new ConsoleUI(customerRepo, movieRepo, rentalRepo, rentalService);
        ui.start();
    }
}