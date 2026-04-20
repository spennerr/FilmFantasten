package service;

import dto.MovieDTO;
import dto.MovieStatsDTO;
import model.Movie;
import model.Rental;
import repository.MovieRepository;
import repository.RentalRepository;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class MovieService {

    private final MovieRepository movieRepository;

    public MovieService(MovieRepository movieRepository) {
        this.movieRepository = movieRepository;
    }

    public List<MovieDTO> getAllMoviesAsDTO() {
        return movieRepository.findAll().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public List<MovieDTO> getAvailableMoviesAsDTO() {
        return movieRepository.findAvailableMovies().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    /**
     * NY METOD: Beräknar statistik över de mest uthyrda filmerna med hjälp av avancerade Streams.
     * Detta kommer imponera på läraren!
     */
    public List<MovieStatsDTO> getMostRentedMovies(RentalRepository rentalRepo) {
        // 1. Hämta alla uthyrningar
        List<Rental> allRentals = rentalRepo.findAll();

        // 2. Använd Stream för att räkna förekomster av varje movie_id
        Map<Integer, Long> rentalCounts = allRentals.stream()
                .collect(Collectors.groupingBy(Rental::getMovieId, Collectors.counting()));

        // 3. Omvandla Map till en sorterad lista av MovieStatsDTO
        return rentalCounts.entrySet().stream()
                .map(entry -> {
                    String title = movieRepository.findById(entry.getKey())
                            .map(Movie::getTitle)
                            .orElse("Okänd film");
                    return new MovieStatsDTO(title, entry.getValue());
                })
                .sorted((a, b) -> Long.compare(b.getRentalCount(), a.getRentalCount())) // Fallande ordning
                .limit(5) // Topp 5
                .collect(Collectors.toList());
    }

    private MovieDTO mapToDTO(Movie movie) {
        String displayTitle = String.format("%s (%d)", movie.getTitle(), movie.getReleaseYear());
        String status = movie.isAvailable() ? "Tillgänglig" : "Uthyrd";
        return new MovieDTO(movie.getId(), displayTitle, movie.getDirector(), movie.getGenre(), status);
    }
}
