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
    private static final int EXTENSION_DAYS = 7; // Förläng med en vecka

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

    public RentalResult rentMovie(int customerId, int movieId) {
        Optional<Customer> customerOpt = customerRepository.findById(customerId);
        if (customerOpt.isEmpty()) return RentalResult.failure("Kund finns inte.");
        
        Optional<Movie> movieOpt = movieRepository.findById(movieId);
        if (movieOpt.isEmpty()) return RentalResult.failure("Film finns inte.");
        Movie movie = movieOpt.get();

        if (!movie.isAvailable()) return RentalResult.failure("Filmen är redan uthyrd.");

        List<Rental> activeRentals = rentalRepository.findActiveByCustomerId(customerId);
        if (activeRentals.size() >= MAX_ACTIVE_RENTALS) {
            return RentalResult.failure("Max " + MAX_ACTIVE_RENTALS + " lån tillåtna.");
        }

        LocalDate today = LocalDate.now();
        LocalDate dueDate = today.plusDays(RENTAL_PERIOD_DAYS);
        Rental rental = new Rental(0, movieId, customerId, today, dueDate, null);

        Rental savedRental = rentalRepository.save(rental);
        if (savedRental.getId() == 0) return RentalResult.failure("Databasfel.");

        movieRepository.updateAvailability(movieId, false);
        return RentalResult.success("Filmen hyrd! Återlämnas: " + dueDate, savedRental);
    }

    public RentalResult returnMovie(int rentalId) {
        Optional<Rental> rentalOpt = rentalRepository.findById(rentalId);
        if (rentalOpt.isEmpty()) return RentalResult.failure("Uthyrning finns inte.");
        Rental rental = rentalOpt.get();

        if (rental.getReturnedDate() != null) return RentalResult.failure("Redan återlämnad.");

        boolean marked = rentalRepository.markAsReturned(rentalId);
        if (!marked) return RentalResult.failure("Databasfel.");

        movieRepository.updateAvailability(rental.getMovieId(), true);
        return RentalResult.success("Filmen återlämnad!", null);
    }

    /**
     * NY METOD: Förläng ett lån (Krav: Som låntagare vill jag kunna förlänga mina lån)
     */
    public RentalResult extendRental(int rentalId) {
        Optional<Rental> rentalOpt = rentalRepository.findById(rentalId);
        if (rentalOpt.isEmpty()) return RentalResult.failure("Uthyrning hittades inte.");
        
        Rental rental = rentalOpt.get();
        if (rental.getReturnedDate() != null) return RentalResult.failure("Filmen är redan återlämnad.");

        // Förläng due_date
        LocalDate newDueDate = rental.getDueDate().plusDays(EXTENSION_DAYS);
        rental.setDueDate(newDueDate);
        
        boolean updated = rentalRepository.update(rental);
        if (updated) {
            return RentalResult.success("Lånet förlängt till: " + newDueDate, rental);
        } else {
            return RentalResult.failure("Kunde inte uppdatera databasen.");
        }
    }

    public List<Rental> getAllRentals() { return rentalRepository.findAll(); }
    public List<Rental> getActiveRentalsForCustomer(int customerId) { return rentalRepository.findActiveByCustomerId(customerId); }
    public List<Rental> getOverdueRentals() { return rentalRepository.findOverdue(); }

    public static class RentalResult {
        private final boolean success;
        private final String message;
        private final Rental rental;

        private RentalResult(boolean success, String message, Rental rental) {
            this.success = success; this.message = message; this.rental = rental;
        }

        public static RentalResult success(String message, Rental rental) { return new RentalResult(true, message, rental); }
        public static RentalResult failure(String message) { return new RentalResult(false, message, null); }
        public boolean isSuccess() { return success; }
        public String getMessage() { return message; }
        public Rental getRental() { return rental; }
    }
}
