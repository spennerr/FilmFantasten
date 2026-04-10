package service;

import model.Customer;
import model.Movie;
import model.Rental;
import repository.CustomerRepository;
import repository.MovieRepository;
import repository.RentalRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class RentalService {

    private static final int MAX_ACTIVE_RENTALS = 3;
    private static final int RENTAL_PERIOD_DAYS = 7;

    private final RentalRepository rentalRepository;
    private final MovieRepository movieRepository;
    private final CustomerRepository customerRepository;

    public RentalService(RentalRepository rentalRepository,
                         MovieRepository movieRepository,
                         CustomerRepository customerRepository) {
        this.rentalRepository = rentalRepository;
        this.movieRepository = movieRepository;
        this.customerRepository = customerRepository;
    }

    // Hyr ut film
    public RentalResult rentMovie(int customerId, int movieId) {

        // 1. Kolla kund
        Optional<Customer> customerOpt = customerRepository.findById(customerId);
        if (customerOpt.isEmpty()) {
            return RentalResult.failure("Kund med id " + customerId + " finns inte.");
        }
        Customer customer = customerOpt.get();

        // 2. Kolla film
        Optional<Movie> movieOpt = movieRepository.findById(movieId);
        if (movieOpt.isEmpty()) {
            return RentalResult.failure("Film med id " + movieId + " finns inte.");
        }
        Movie movie = movieOpt.get();

        // 3. Finns filmen att hyra?
        if (!movie.isAvailable()) {
            return RentalResult.failure("Filmen \"" + movie.getTitle() + "\" är redan uthyrd.");
        }

        // 4. Max antal aktiva lån?
        List<Rental> activeRentals = rentalRepository.findActiveByCustomerId(customerId);
        if (activeRentals.size() >= MAX_ACTIVE_RENTALS) {
            return RentalResult.failure(customer.getName() + " har redan " + activeRentals.size() +
                    " lån (max " + MAX_ACTIVE_RENTALS + ").");
        }

        // 5. Skapa uthyrning
        LocalDate today = LocalDate.now();
        LocalDate dueDate = today.plusDays(RENTAL_PERIOD_DAYS);
        Rental rental = new Rental(0, movieId, customerId, today, dueDate, null);

        // OBS! rentalRepository.save(Rental) returnerar Rental, inte boolean
        Rental savedRental = rentalRepository.save(rental);
        if (savedRental.getId() == 0) {
            return RentalResult.failure("Databasfel: kunde inte spara uthyrningen.");
        }

        // 6. Uppdatera filmens status
        movieRepository.updateAvailability(movieId, false);

        return RentalResult.success(
                "Filmen \"" + movie.getTitle() + "\" hyrdes ut till " + customer.getName() +
                        ". Återlämnas senast: " + dueDate,
                savedRental
        );
    }

    // Lämna tillbaka film
    public RentalResult returnMovie(int rentalId) {

        // 1. Hitta uthyrningen
        Optional<Rental> rentalOpt = rentalRepository.findById(rentalId);
        if (rentalOpt.isEmpty()) {
            return RentalResult.failure("Uthyrning med id " + rentalId + " finns inte.");
        }
        Rental rental = rentalOpt.get();

        // 2. Redan återlämnad?
        if (rental.getReturnedDate() != null) {
            return RentalResult.failure("Denna uthyrning är redan avslutad.");
        }

        // 3. Markera som återlämnad (repository sätter dagens datum automatiskt)
        boolean marked = rentalRepository.markAsReturned(rentalId);
        if (!marked) {
            return RentalResult.failure("Databasfel: kunde inte återlämna filmen.");
        }

        // 4. Gör filmen tillgänglig igen
        movieRepository.updateAvailability(rental.getMovieId(), true);

        // 5. Försenad?
        LocalDate today = LocalDate.now();
        String message;
        if (today.isAfter(rental.getDueDate())) {
            long daysLate = rental.getDueDate().until(today).getDays();
            message = "Filmen återlämnad! Den var " + daysLate + " dag(ar) försenad.";
        } else {
            message = "Filmen återlämnad i tid. Tack!";
        }

        // Hämta uppdaterad uthyrning (med returned_date ifyllt)
        Optional<Rental> updatedRental = rentalRepository.findById(rentalId);
        return RentalResult.success(message, updatedRental.orElse(rental));
    }

    // Hjälpmetoder
    public List<Rental> getAllRentals() {
        return rentalRepository.findAll();
    }

    public List<Rental> getActiveRentalsForCustomer(int customerId) {
        return rentalRepository.findActiveByCustomerId(customerId);
    }

    public List<Rental> getOverdueRentals() {
        return rentalRepository.findOverdue();
    }

    // Inre resultatklass
    public static class RentalResult {
        private final boolean success;
        private final String message;
        private final Rental rental;

        private RentalResult(boolean success, String message, Rental rental) {
            this.success = success;
            this.message = message;
            this.rental = rental;
        }

        public static RentalResult success(String message, Rental rental) {
            return new RentalResult(true, message, rental);
        }

        public static RentalResult failure(String message) {
            return new RentalResult(false, message, null);
        }

        public boolean isSuccess() { return success; }
        public String getMessage() { return message; }
        public Rental getRental() { return rental; }
    }
}