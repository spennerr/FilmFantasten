package ui;

import model.Customer;
import model.Movie;
import model.Rental;
import repository.CustomerRepository;
import repository.MovieRepository;
import repository.RentalRepository;
import service.RentalService;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class ConsoleUI {
    private final CustomerRepository customerRepo;
    private final MovieRepository movieRepo;
    private final RentalRepository rentalRepo;
    private final RentalService rentalService;
    private final Scanner scanner = new Scanner(System.in);

    public ConsoleUI(CustomerRepository customerRepo, MovieRepository movieRepo,
                     RentalRepository rentalRepo, RentalService rentalService) {
        this.customerRepo = customerRepo;
        this.movieRepo = movieRepo;
        this.rentalRepo = rentalRepo;
        this.rentalService = rentalService;
    }

    public void start() {
        while (true) {
            showMenu();
            int choice = readInt("Välj: ");
            switch (choice) {
                case 1 -> listCustomers();
                case 2 -> addCustomer();
                case 3 -> listMovies();
                case 4 -> addMovie();
                case 5 -> rentMovie();
                case 6 -> returnMovie();
                case 7 -> listRentals();
                case 8 -> listOverdue();
                case 9 -> listAvailableMovies();
                case 0 -> {
                    System.out.println("Hej då!");
                    return;
                }
                default -> System.out.println("Ogiltigt val, försök igen.");
            }
        }
    }

    private void showMenu() {
        System.out.println("\n===== FILMFANTASTEN =====");
        System.out.println("1. Lista alla kunder");
        System.out.println("2. Lägg till ny kund");
        System.out.println("3. Lista alla filmer");
        System.out.println("4. Lägg till ny film");
        System.out.println("5. Hyr ut film");
        System.out.println("6. Lämna tillbaka film");
        System.out.println("7. Lista alla uthyrningar");
        System.out.println("8. Lista försenade uthyrningar");
        System.out.println("9. Lista tillgängliga filmer");
        System.out.println("0. Avsluta");
    }

    // ---- Customer metoder ----
    private void listCustomers() {
        List<Customer> customers = customerRepo.findAll();
        if (customers.isEmpty()) {
            System.out.println("Inga kunder hittades.");
        } else {
            customers.forEach(System.out::println);
        }
    }

    private void addCustomer() {
        System.out.print("Namn: ");
        String name = scanner.nextLine();
        System.out.print("Personnummer (ÅÅÅÅMMDD-XXXX): ");
        String pnr = scanner.nextLine();
        System.out.print("E-post: ");
        String email = scanner.nextLine();
        System.out.print("Telefon: ");
        String phone = scanner.nextLine();

        Customer customer = new Customer(name, pnr, email, phone);
        Customer saved = customerRepo.save(customer);
        if (saved.getId() > 0) {
            System.out.println("Kund tillagd med id: " + saved.getId());
        } else {
            System.out.println("Misslyckades att lägga till kund.");
        }
    }

    // ---- Movie metoder ----
    private void listMovies() {
        List<Movie> movies = movieRepo.findAll();
        if (movies.isEmpty()) {
            System.out.println("Inga filmer hittades.");
        } else {
            movies.forEach(System.out::println);
        }
    }

    private void addMovie() {
        System.out.print("Titel: ");
        String title = scanner.nextLine();
        System.out.print("Regissör: ");
        String director = scanner.nextLine();
        System.out.print("År: ");
        int year = readInt("");
        System.out.print("Genre: ");
        String genre = scanner.nextLine();
        // Nya filmer är alltid tillgängliga
        Movie movie = new Movie(title, director, year, genre, true);
        Movie saved = movieRepo.save(movie);
        if (saved.getId() > 0) {
            System.out.println("Film tillagd med id: " + saved.getId());
        } else {
            System.out.println("Misslyckades att lägga till film.");
        }
    }

    private void listAvailableMovies() {
        List<Movie> available = movieRepo.findAvailableMovies();
        if (available.isEmpty()) {
            System.out.println("Inga tillgängliga filmer just nu.");
        } else {
            System.out.println("Tillgängliga filmer:");
            available.forEach(System.out::println);
        }
    }

    // ---- Rental metoder ----
    private void rentMovie() {
        System.out.print("Kund-ID: ");
        int customerId = readInt("");
        System.out.print("Film-ID: ");
        int movieId = readInt("");

        RentalService.RentalResult result = rentalService.rentMovie(customerId, movieId);
        System.out.println(result.getMessage());
        if (result.isSuccess() && result.getRental() != null) {
            System.out.println("Uthyrnings-ID: " + result.getRental().getId());
        }
    }

    private void returnMovie() {
        System.out.print("Uthyrnings-ID: ");
        int rentalId = readInt("");
        RentalService.RentalResult result = rentalService.returnMovie(rentalId);
        System.out.println(result.getMessage());
    }

    private void listRentals() {
        List<Rental> rentals = rentalService.getAllRentals();
        if (rentals.isEmpty()) {
            System.out.println("Inga uthyrningar.");
        } else {
            rentals.forEach(System.out::println);
        }
    }

    private void listOverdue() {
        List<Rental> overdue = rentalService.getOverdueRentals();
        if (overdue.isEmpty()) {
            System.out.println("Inga försenade uthyrningar.");
        } else {
            System.out.println("Försenade uthyrningar:");
            overdue.forEach(System.out::println);
        }
    }

    // ---- Hjälpmetod för att läsa heltal ----
    private int readInt(String prompt) {
        System.out.print(prompt);
        while (!scanner.hasNextInt()) {
            System.out.println("Ange ett heltal.");
            scanner.next();
        }
        int value = scanner.nextInt();
        scanner.nextLine(); // konsumera radbrytning
        return value;
    }
}