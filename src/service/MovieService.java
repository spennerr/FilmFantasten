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
                .map(this::mapToDTO) // Metodreferens (kortform av lambda: movie -> mapToDTO(movie))
                .collect(Collectors.toList());
    }


    public List<MovieDTO> getAvailableMoviesAsDTO() {
        return movieRepository.findAvailableMovies().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }


    public List<MovieStatsDTO> getMostRentedMovies(RentalRepository rentalRepo) {
        List<Rental> allRentals = rentalRepo.findAll();


        Map<Integer, Long> rentalCounts = allRentals.stream()
                .collect(Collectors.groupingBy(Rental::getMovieId, Collectors.counting()));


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
