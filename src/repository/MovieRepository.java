package repository;

import model.Movie;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MovieRepository implements Repository<Movie> {

    private final Connection connection;

    // Konstruktor – tar emot databasanslutning utifrån
    public MovieRepository(Connection connection) {
        this.connection = connection;
    }

    // -------------------------------------------------------------
    // HJÄLPMETOD: Bygger ett Movie-objekt från en rad i ResultSet
    // -------------------------------------------------------------
    private Movie mapRow(ResultSet rs) throws SQLException {
        return new Movie(
                rs.getInt("id"),
                rs.getString("title"),
                rs.getString("director"),
                rs.getInt("release_year"),
                rs.getString("genre"),
                rs.getBoolean("available")   // available är TINYINT(1) i MySQL, mapas till boolean
        );
    }

    // -------------------------------------------------------------
    // METODER FRÅN INTERFACET Repository
    // -------------------------------------------------------------

    @Override
    public List<Movie> findAll() {
        List<Movie> movies = new ArrayList<>();
        String sql = "SELECT * FROM movies";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                movies.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.err.println("Fel vid hämtning av filmer: " + e.getMessage());
        }
        return movies;
    }

    @Override
    public Optional<Movie> findById(int id) {
        String sql = "SELECT * FROM movies WHERE id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            System.err.println("Fel vid sökning av film: " + e.getMessage());
        }
        return Optional.empty();
    }

    @Override
    public Movie save(Movie movie) {
        // Om filmen redan har id > 0, uppdatera istället för att skapa ny
        if (movie.getId() > 0) {
            update(movie);
            return movie;
        }

        // INSERT – ny film
        String sql = "INSERT INTO movies (title, director, release_year, genre, available) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, movie.getTitle());
            stmt.setString(2, movie.getDirector());
            stmt.setInt(3, movie.getReleaseYear());
            stmt.setString(4, movie.getGenre());
            stmt.setBoolean(5, movie.isAvailable());   // boolean → TINYINT

            int affectedRows = stmt.executeUpdate();
            if (affectedRows > 0) {
                ResultSet generatedKeys = stmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    movie.setId(generatedKeys.getInt(1));
                }
            }
        } catch (SQLException e) {
            System.err.println("Fel vid sparande av film: " + e.getMessage());
        }
        return movie;
    }

    @Override
    public void delete(int id) {
        String sql = "DELETE FROM movies WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Fel vid borttagning av film: " + e.getMessage());
        }
    }

    // -------------------------------------------------------------
    // EXTRA METODER (användbara för affärslogik)
    // -------------------------------------------------------------

    // Uppdatera en befintlig film (returnerar true om lyckades)
    public boolean update(Movie movie) {
        String sql = "UPDATE movies SET title=?, director=?, release_year=?, genre=?, available=? WHERE id=?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, movie.getTitle());
            stmt.setString(2, movie.getDirector());
            stmt.setInt(3, movie.getReleaseYear());
            stmt.setString(4, movie.getGenre());
            stmt.setBoolean(5, movie.isAvailable());
            stmt.setInt(6, movie.getId());

            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            System.err.println("Fel vid uppdatering av film: " + e.getMessage());
        }
        return false;
    }

    // Hitta alla tillgängliga filmer (available = true)
    public List<Movie> findAvailableMovies() {
        List<Movie> availableMovies = new ArrayList<>();
        String sql = "SELECT * FROM movies WHERE available = true";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                availableMovies.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.err.println("Fel vid hämtning av tillgängliga filmer: " + e.getMessage());
        }
        return availableMovies;
    }
    /**
     * Uppdaterar en films tillgänglighet (available true/false).
     * @param movieId filmens id
     * @param available true = tillgänglig att hyra, false = uthyrd
     * @return true om uppdateringen lyckades
     */
    public boolean updateAvailability(int movieId, boolean available) {
        String sql = "UPDATE movies SET available = ? WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setBoolean(1, available);
            stmt.setInt(2, movieId);
            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            System.err.println("Fel vid uppdatering av filmens tillgänglighet: " + e.getMessage());
            return false;
        }
    }
}