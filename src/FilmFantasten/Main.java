package FilmFantasten;

import model.Customer;
import model.Movie;
import model.Rental;

import java.time.LocalDate;

public class Main {
    public static void main(String[] args) {
        // Skapa en ny kund
        Customer customer = new Customer("Anna Andersson", "19900101-1234", "anna@example.com", "070-1234567");
        System.out.println("Skapad kund: " + customer);

        // Skapa en ny film
        Movie movie = new Movie("Inception", "Christopher Nolan", 2010, "Sci-Fi", true);
        System.out.println("Skapad film: " + movie);

        // Skapa en uthyrning (använder bara test-id)
        LocalDate rentalDate = LocalDate.now();
        LocalDate dueDate = rentalDate.plusDays(7);
        Rental rental = new Rental(1, 1, rentalDate, dueDate);
        System.out.println("Skapad uthyrning: " + rental);
    }
}