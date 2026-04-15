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
    // -------------------------------------------------------------
    // Fält och konstruktor
    // -------------------------------------------------------------
    private final CustomerRepository customerRepo;
    private final MovieRepository movieRepo;
    private final RentalRepository rentalRepo;
    private final RentalService rentalService;
    private final Scanner scanner = new Scanner(System.in);
    private boolean isAdmin = false;
    private static final String ADMIN_PASSWORD = "admin";

    public ConsoleUI(CustomerRepository customerRepo, MovieRepository movieRepo,
                     RentalRepository rentalRepo, RentalService rentalService) {
        this.customerRepo = customerRepo;
        this.movieRepo = movieRepo;
        this.rentalRepo = rentalRepo;
        this.rentalService = rentalService;
    }

    // -------------------------------------------------------------
    // Hjälpmetoder
    // -------------------------------------------------------------
    private int readInt(String prompt) {
        System.out.print(prompt);
        while (!scanner.hasNextInt()) {
            System.out.println("Ange ett heltal.");
            scanner.next();
        }
        int value = scanner.nextInt();
        scanner.nextLine();
        return value;
    }

    private void waitForEnter() {
        System.out.print("\nTryck Enter för att fortsätta...");
        scanner.nextLine();
    }

    // Trunkerar en sträng till max antal tecken, lägger till "..." om för lång
    private String truncate(String text, int maxLength) {
        if (text == null) return "";
        if (text.length() <= maxLength) return text;
        return text.substring(0, maxLength - 3) + "...";
    }

    // -------------------------------------------------------------
    // Admin-inloggning
    // -------------------------------------------------------------
    private void adminLogin() {
        System.out.print("Ange admin-lösenord (eller tryck Enter för att fortsätta som gäst): ");
        String password = scanner.nextLine();
        if (password.equals(ADMIN_PASSWORD)) {
            isAdmin = true;
            System.out.println("Inloggad som admin!");
        } else if (!password.isEmpty()) {
            System.out.println("Fel lösenord. Fortsätter som gäst.");
        }
        waitForEnter();
    }

    // -------------------------------------------------------------
    // Menyer
    // -------------------------------------------------------------
    public void start() {
        System.out.println("\n===== FILMFANTASTEN =====");
        System.out.println("Vill du logga in som admin? (j/n)");
        String answer = scanner.nextLine().trim();
        if (answer.equalsIgnoreCase("j")) {
            adminLogin();
        }

        while (true) {
            if (isAdmin) {
                showAdminMenu();
            } else {
                showCustomerMenu();
            }
            int choice = readInt("Välj: ");
            if (isAdmin) {
                if (!handleAdminChoice(choice)) break;
            } else {
                if (!handleCustomerChoice(choice)) break;
            }
        }
    }

    private void showCustomerMenu() {
        System.out.println("\n===== FILMFANTASTEN (KUND) =====");
        System.out.println("1. Se alla tillgängliga filmer");
        System.out.println("2. Hyra film");
        System.out.println("3. Lämna tillbaka film");
        System.out.println("4. Mina uthyrningar (ange kund-ID)");
        System.out.println("0. Avsluta");
    }

    private void showAdminMenu() {
        System.out.println("\n===== FILMFANTASTEN (ADMIN) =====");
        System.out.println("1. Lista alla kunder");
        System.out.println("2. Lägg till ny kund");
        System.out.println("3. Ta bort kund");
        System.out.println("4. Uppdatera kund");
        System.out.println("5. Lista alla filmer");
        System.out.println("6. Lägg till ny film");
        System.out.println("7. Ta bort film");
        System.out.println("8. Uppdatera film");
        System.out.println("9. Lista tillgängliga filmer");
        System.out.println("10. Hyr ut film");
        System.out.println("11. Lämna tillbaka film");
        System.out.println("12. Lista alla uthyrningar");
        System.out.println("13. Lista försenade uthyrningar");
        System.out.println("14. Logga ut");
        System.out.println("0. Avsluta");
    }

    private boolean handleAdminChoice(int choice) {
        switch (choice) {
            case 1 -> listCustomers();
            case 2 -> addCustomer();
            case 3 -> deleteCustomer();
            case 4 -> updateCustomer();
            case 5 -> listMovies();
            case 6 -> addMovie();
            case 7 -> deleteMovie();
            case 8 -> updateMovie();
            case 9 -> listAvailableMovies();
            case 10 -> rentMovie();
            case 11 -> returnMovie();
            case 12 -> listRentals();
            case 13 -> listOverdue();
            case 14 -> {
                isAdmin = false;
                System.out.println("Utloggad. Fortsätter som gäst.");
                waitForEnter();
                return true;
            }
            case 0 -> { return false; }
            default -> System.out.println("Ogiltigt val.");
        }
        return true;
    }

    private boolean handleCustomerChoice(int choice) {
        switch (choice) {
            case 1 -> listAvailableMovies();
            case 2 -> rentMovie();
            case 3 -> returnMovie();
            case 4 -> listMyRentals();
            case 0 -> { return false; }
            default -> System.out.println("Ogiltigt val.");
        }
        return true;
    }

    // -------------------------------------------------------------
    // Kundoperationer (admin och kund)
    // -------------------------------------------------------------
    private void listCustomers() {
        List<Customer> customers = customerRepo.findAll();
        if (customers.isEmpty()) {
            System.out.println("Inga kunder hittades.");
        } else {
            System.out.printf("%-3s | %-20s | %-13s | %-25s | %-15s%n",
                    "ID", "Namn", "Personnummer", "E-post", "Telefon");
            System.out.println("----+----------------------+---------------+---------------------------+-----------------");
            customers.forEach(System.out::println);
        }
        waitForEnter();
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
        waitForEnter();
    }

    private void deleteCustomer() {
        System.out.print("Ange kund-ID att ta bort: ");
        int id = readInt("");
        Optional<Customer> customer = customerRepo.findById(id);
        if (customer.isEmpty()) {
            System.out.println("Kund med id " + id + " finns inte.");
        } else {
            customerRepo.delete(id);
            System.out.println("Kund borttagen.");
        }
        waitForEnter();
    }

    private void updateCustomer() {
        System.out.print("Ange kund-ID att uppdatera: ");
        int id = readInt("");
        Optional<Customer> existing = customerRepo.findById(id);
        if (existing.isEmpty()) {
            System.out.println("Kund finns inte.");
            waitForEnter();
            return;
        }
        Customer c = existing.get();
        System.out.println("Nuvarande uppgifter: " + c);
        System.out.println("Lämna fält tomt för att behålla nuvarande värde.");

        System.out.print("Nytt namn (" + c.getName() + "): ");
        String name = scanner.nextLine();
        if (!name.isEmpty()) c.setName(name);

        System.out.print("Nytt personnummer (" + c.getPersonalNumber() + "): ");
        String pnr = scanner.nextLine();
        if (!pnr.isEmpty()) c.setPersonalNumber(pnr);

        System.out.print("Ny e-post (" + c.getEmail() + "): ");
        String email = scanner.nextLine();
        if (!email.isEmpty()) c.setEmail(email);

        System.out.print("Ny telefon (" + c.getPhone() + "): ");
        String phone = scanner.nextLine();
        if (!phone.isEmpty()) c.setPhone(phone);

        customerRepo.save(c);
        System.out.println("Kund uppdaterad.");
        waitForEnter();
    }

    // -------------------------------------------------------------
    // Filmoperationer (admin och kund)
    // -------------------------------------------------------------
    private void listMovies() {
        List<Movie> movies = movieRepo.findAll();
        if (movies.isEmpty()) {
            System.out.println("Inga filmer hittades.");
        } else {
            System.out.printf("%-3s | %-30s | %-20s | %-4s | %-12s | %-8s%n",
                    "ID", "Titel", "Regissör", "År", "Genre", "Tillgänglig");
            System.out.println("----+--------------------------------+----------------------+------+--------------+----------");
            movies.forEach(System.out::println);
        }
        waitForEnter();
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
        Movie movie = new Movie(title, director, year, genre, true);
        Movie saved = movieRepo.save(movie);
        if (saved.getId() > 0) {
            System.out.println("Film tillagd med id: " + saved.getId());
        } else {
            System.out.println("Misslyckades att lägga till film.");
        }
        waitForEnter();
    }

    private void deleteMovie() {
        System.out.print("Ange film-ID att ta bort: ");
        int id = readInt("");
        Optional<Movie> movie = movieRepo.findById(id);
        if (movie.isEmpty()) {
            System.out.println("Film med id " + id + " finns inte.");
        } else {
            movieRepo.delete(id);
            System.out.println("Film borttagen.");
        }
        waitForEnter();
    }

    private void updateMovie() {
        System.out.print("Ange film-ID att uppdatera: ");
        int id = readInt("");
        Optional<Movie> existing = movieRepo.findById(id);
        if (existing.isEmpty()) {
            System.out.println("Film finns inte.");
            waitForEnter();
            return;
        }
        Movie m = existing.get();
        System.out.println("Nuvarande uppgifter: " + m);
        System.out.println("Lämna fält tomt för att behålla nuvarande värde.");

        System.out.print("Ny titel (" + m.getTitle() + "): ");
        String title = scanner.nextLine();
        if (!title.isEmpty()) m.setTitle(title);

        System.out.print("Ny regissör (" + m.getDirector() + "): ");
        String director = scanner.nextLine();
        if (!director.isEmpty()) m.setDirector(director);

        System.out.print("Nytt år (" + m.getReleaseYear() + "): ");
        String yearStr = scanner.nextLine();
        if (!yearStr.isEmpty()) {
            try {
                m.setReleaseYear(Integer.parseInt(yearStr));
            } catch (NumberFormatException e) {
                System.out.println("Ogiltigt år, behåller tidigare.");
            }
        }

        System.out.print("Ny genre (" + m.getGenre() + "): ");
        String genre = scanner.nextLine();
        if (!genre.isEmpty()) m.setGenre(genre);

        movieRepo.save(m);
        System.out.println("Film uppdaterad.");
        waitForEnter();
    }

    private void listAvailableMovies() {
        List<Movie> available = movieRepo.findAvailableMovies();
        if (available.isEmpty()) {
            System.out.println("Inga tillgängliga filmer just nu.");
        } else {
            System.out.println("Tillgängliga filmer:");
            System.out.printf("%-3s | %-30s | %-20s | %-4s | %-12s%n",
                    "ID", "Titel", "Regissör", "År", "Genre");
            System.out.println("----+--------------------------------+----------------------+------+--------------");
            for (Movie m : available) {
                String truncatedTitle = truncate(m.getTitle(), 30);
                String truncatedDirector = truncate(m.getDirector(), 20);
                System.out.printf("%-3d | %-30s | %-20s | %-4d | %-12s%n",
                        m.getId(), truncatedTitle, truncatedDirector, m.getReleaseYear(), m.getGenre());
            }
        }
        waitForEnter();
    }

    // -------------------------------------------------------------
    // Uthyrningsoperationer
    // -------------------------------------------------------------
    private void rentMovie() {
        // 1. Hitta kund via namn
        System.out.print("Ange ditt namn (eller del av namn): ");
        String nameSearch = scanner.nextLine().trim();

        List<Customer> matchingCustomers = customerRepo.findByName(nameSearch);
        if (matchingCustomers.isEmpty()) {
            System.out.println("Ingen kund hittades med det namnet.");
            waitForEnter();
            return;
        }

        Customer customer;
        if (matchingCustomers.size() == 1) {
            customer = matchingCustomers.get(0);
        } else {
            System.out.println("Flera kunder matchar:");
            for (int i = 0; i < matchingCustomers.size(); i++) {
                System.out.println((i + 1) + ". " + matchingCustomers.get(i).getName() + " (ID: " + matchingCustomers.get(i).getId() + ")");
            }
            System.out.print("Välj nummer: ");
            int choice = readInt("");
            if (choice < 1 || choice > matchingCustomers.size()) {
                System.out.println("Avbrutet.");
                waitForEnter();
                return;
            }
            customer = matchingCustomers.get(choice - 1);
        }

        // 2. Visa tillgängliga filmer att hyra
        List<Movie> availableMovies = movieRepo.findAvailableMovies();
        if (availableMovies.isEmpty()) {
            System.out.println("Det finns inga tillgängliga filmer just nu.");
            waitForEnter();
            return;
        }

        System.out.println("\nTillgängliga filmer att hyra:");
        System.out.printf("%-3s | %-30s | %-20s | %-4s | %-12s%n",
                "Nr", "Titel", "Regissör", "År", "Genre");
        System.out.println("----+--------------------------------+----------------------+------+--------------");
        for (int i = 0; i < availableMovies.size(); i++) {
            Movie m = availableMovies.get(i);
            System.out.printf("%-3d | %-30s | %-20s | %-4d | %-12s%n",
                    i + 1,
                    truncate(m.getTitle(), 30),
                    truncate(m.getDirector(), 20),
                    m.getReleaseYear(),
                    m.getGenre());
        }

        System.out.print("\nVälj nummer på filmen du vill hyra (eller 0 för att avbryta): ");
        int choice = readInt("");
        if (choice < 1 || choice > availableMovies.size()) {
            System.out.println("Uthyrning avbruten.");
            waitForEnter();
            return;
        }

        Movie selectedMovie = availableMovies.get(choice - 1);

        // 3. Utför uthyrningen
        RentalService.RentalResult result = rentalService.rentMovie(customer.getId(), selectedMovie.getId());
        System.out.println(result.getMessage());
        if (result.isSuccess() && result.getRental() != null) {
            System.out.println("Uthyrnings-ID: " + result.getRental().getId());
        }
        waitForEnter();
    }

    private void returnMovie() {
        System.out.print("Ange ditt namn (eller del av namn): ");
        String nameSearch = scanner.nextLine().trim();

        List<Customer> matchingCustomers = customerRepo.findByName(nameSearch);

        if (matchingCustomers.isEmpty()) {
            System.out.println("Ingen kund hittades med det namnet.");
            waitForEnter();
            return;
        }

        Customer customer;
        if (matchingCustomers.size() == 1) {
            customer = matchingCustomers.get(0);
        } else {
            System.out.println("Flera kunder matchar:");
            for (int i = 0; i < matchingCustomers.size(); i++) {
                System.out.println((i+1) + ". " + matchingCustomers.get(i).getName() + " (ID: " + matchingCustomers.get(i).getId() + ")");
            }
            System.out.print("Välj nummer: ");
            int choice = readInt("");
            if (choice < 1 || choice > matchingCustomers.size()) {
                System.out.println("Avbrutet.");
                waitForEnter();
                return;
            }
            customer = matchingCustomers.get(choice - 1);
        }

        // Hämta alla aktiva lån för kunden
        List<Rental> activeRentals = rentalService.getActiveRentalsForCustomer(customer.getId());

        // *** LÄGG TILL DENNA KONTROLL ***
        if (activeRentals.isEmpty()) {
            System.out.println("\n" + customer.getName() + " har inga filmer att lämna tillbaka just nu.");
            System.out.println("(Kunden har antingen inga lån eller alla filmer är redan återlämnade.)");
            waitForEnter();
            return;
        }

        // Visa aktiva lån i en tabell
        System.out.println("\n" + customer.getName() + "s aktuella lån:");
        System.out.printf("%-3s | %-30s | %-10s%n", "Nr", "Film", "Sista datum");
        System.out.println("----+--------------------------------+------------");
        for (int i = 0; i < activeRentals.size(); i++) {
            Rental r = activeRentals.get(i);
            String title = movieRepo.findById(r.getMovieId())
                    .map(Movie::getTitle)
                    .orElse("Okänd film");
            System.out.printf("%-3d | %-30s | %-10s%n", i + 1, truncate(title, 30), r.getDueDate());
        }

        System.out.print("\nVälj nummer på filmen som ska lämnas tillbaka (eller 0 för att avbryta): ");
        int choice = readInt("");
        if (choice < 1 || choice > activeRentals.size()) {
            System.out.println("Återlämning avbruten.");
            waitForEnter();
            return;
        }

        Rental selected = activeRentals.get(choice - 1);
        RentalService.RentalResult result = rentalService.returnMovie(selected.getId());
        System.out.println(result.getMessage());
        waitForEnter();
    }

    private void listRentals() {
        List<Rental> rentals = rentalService.getAllRentals();
        if (rentals.isEmpty()) {
            System.out.println("Inga uthyrningar.");
        } else {
            System.out.printf("%-3s | %-5s | %-5s | %-10s | %-10s | %-12s%n",
                    "ID", "FilmID", "KundID", "Hyresdatum", "Sista datum", "Återlämnad");
            System.out.println("----+-------+-------+------------+------------+--------------");
            rentals.forEach(System.out::println);
        }
        waitForEnter();
    }

    private void listOverdue() {
        List<Rental> overdue = rentalService.getOverdueRentals();
        if (overdue.isEmpty()) {
            System.out.println("Inga försenade uthyrningar.");
        } else {
            System.out.println("Försenade uthyrningar:");
            System.out.printf("%-3s | %-5s | %-5s | %-10s | %-10s%n",
                    "ID", "FilmID", "KundID", "Sista datum", "Dagar försenad");
            System.out.println("----+-------+-------+------------+---------------");
            LocalDate today = LocalDate.now();
            overdue.forEach(r -> {
                long daysLate = r.getDueDate().until(today).getDays();
                System.out.printf("%-3d | %-5d | %-5d | %-10s | %-11d%n",
                        r.getId(), r.getMovieId(), r.getCustomerId(), r.getDueDate(), daysLate);
            });
        }
        waitForEnter();
    }

    private void listMyRentals() {
        System.out.print("Ange ditt namn (eller del av namn): ");
        String nameSearch = scanner.nextLine().trim();

        List<Customer> matchingCustomers = customerRepo.findByName(nameSearch);

        if (matchingCustomers.isEmpty()) {
            System.out.println("Ingen kund hittades med det namnet.");
            waitForEnter();
            return;
        }

        Customer customer;
        if (matchingCustomers.size() == 1) {
            customer = matchingCustomers.get(0);
            System.out.println("Hittade: " + customer.getName() + " (ID: " + customer.getId() + ")");
        } else {
            System.out.println("Flera kunder matchar:");
            for (int i = 0; i < matchingCustomers.size(); i++) {
                Customer c = matchingCustomers.get(i);
                System.out.println((i+1) + ". " + c.getName() + " (ID: " + c.getId() + ", " + c.getEmail() + ")");
            }
            System.out.print("Välj nummer: ");
            int choice = readInt("");
            if (choice < 1 || choice > matchingCustomers.size()) {
                System.out.println("Avbrutet.");
                waitForEnter();
                return;
            }
            customer = matchingCustomers.get(choice - 1);
        }

        List<Rental> rentals = rentalService.getActiveRentalsForCustomer(customer.getId());
        if (rentals.isEmpty()) {
            System.out.println(customer.getName() + " har inga aktiva lån.");
        } else {
            System.out.println("\n" + customer.getName() + "s aktiva lån:");
            System.out.printf("%-3s | %-30s | %-10s%n", "ID", "Film", "Sista datum");
            System.out.println("----+--------------------------------+------------");
            for (Rental r : rentals) {
                String title = movieRepo.findById(r.getMovieId())
                        .map(Movie::getTitle)
                        .orElse("Okänd film");
                System.out.printf("%-3d | %-30s | %-10s%n", r.getId(), truncate(title, 30), r.getDueDate());
            }
        }
        waitForEnter();
    }
}