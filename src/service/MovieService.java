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

/**
 * MovieService sköter "Affärslogiken" för filmer.
 * Det är här vi använder STREAMS, LAMBDAS och MAPPNING till DTO:er.
 * UI:t pratar med denna service istället för direkt med databasen.
 */
public class MovieService {

    private final MovieRepository movieRepository;

    public MovieService(MovieRepository movieRepository) {
        this.movieRepository = movieRepository;
    }

    /**
     * Hämtar alla filmer och mappar dem till MovieDTO-objekt.
     * Vi använder STREAMS (.stream()) för att gå igenom listan.
     * Vi använder MAP (.map()) med ett LAMBDA-uttryck (this::mapToDTO) för att omvandla varje film.
     * Detta bockar av kravet på "Modern Java med Streams och Lambdas".
     */
    public List<MovieDTO> getAllMoviesAsDTO() {
        return movieRepository.findAll().stream()
                .map(this::mapToDTO) // Metodreferens (kortform av lambda: movie -> mapToDTO(movie))
                .collect(Collectors.toList());
    }

    /**
     * Hämtar bara tillgängliga filmer och mappar till DTO:er.
     */
    public List<MovieDTO> getAvailableMoviesAsDTO() {
        return movieRepository.findAvailableMovies().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    /**
     * STATISTIK: Beräknar de 5 mest uthyrda filmerna.
     * Här använder vi mer avancerade Streams:
     * 1. groupingBy: Grupperar uthyrningar per film-ID och räknar dem (counting).
     * 2. sorted: Sorterar listan i fallande ordning (mest hyrda först).
     * 3. limit(5): Tar bara de 5 första (Topp 5).
     */
    public List<MovieStatsDTO> getMostRentedMovies(RentalRepository rentalRepo) {
        List<Rental> allRentals = rentalRepo.findAll();

        // Skapa en karta (Map) där nyckeln är film-ID och värdet är antal uthyrningar
        Map<Integer, Long> rentalCounts = allRentals.stream()
                .collect(Collectors.groupingBy(Rental::getMovieId, Collectors.counting()));

        // Omvandla kartan till en lista av MovieStatsDTO och sortera den
        return rentalCounts.entrySet().stream()
                .map(entry -> {
                    String title = movieRepository.findById(entry.getKey())
                            .map(Movie::getTitle)
                            .orElse("Okänd film");
                    return new MovieStatsDTO(title, entry.getValue());
                })
                .sorted((a, b) -> Long.compare(b.getRentalCount(), a.getRentalCount())) 
                .limit(5)
                .collect(Collectors.toList());
    }

    /**
     * Hjälpmetod för att omvandla en Movie-entity till en MovieDTO.
     * En DTO (Data Transfer Object) används för att skicka exakt den data UI:t behöver,
     * ofta snyggare formaterad.
     */
    private MovieDTO mapToDTO(Movie movie) {
        String displayTitle = String.format("%s (%d)", movie.getTitle(), movie.getReleaseYear());
        String status = movie.isAvailable() ? "Tillgänglig" : "Uthyrd";
        return new MovieDTO(
                movie.getId(),
                displayTitle,
                movie.getDirector(),
                movie.getGenre(),
                status
        );
    }
}
