package repository;

import model.Movie;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * MovieRepository implementerar Repository<Movie>.
 * Detta är "Datalagret" som sköter all SQL-kommunikation för "movies"-tabellen.
 * Här sköter vi all CRUD: Create, Read, Update, Delete.
 */
public class MovieRepository implements Repository<Movie> {

    private final Connection connection; // Databaskopplingen vi får från DatabaseConnection

    public MovieRepository(Connection connection) {
        this.connection = connection;
    }

    /**
     * Hjälpmetod för att bygga ett Movie-objekt från en rad i databasens resultat (ResultSet).
     * Detta bockar av MAPPNING (Data -> Objekt).
     */
    private Movie mapRow(ResultSet rs) throws SQLException {
        return new Movie(
                rs.getInt("id"),
                rs.getString("title"),
                rs.getString("director"),
                rs.getInt("release_year"),
                rs.getString("genre"),
                rs.getBoolean("available")
        );
    }

    /**
     * Hämta ALLA filmer i sortimentet.
     * Vi skapar en SQL-fråga, kör den och skapar en lista av Movie-objekt.
     */
    @Override
    public List<Movie> findAll() {
        List<Movie> movies = new ArrayList<>();
        String sql = "SELECT * FROM movies";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                movies.add(mapRow(rs)); // Använd hjälpmetoden mapRow
            }
        } catch (SQLException e) {
            System.err.println("Fel vid hämtning av filmer: " + e.getMessage());
        }
        return movies;
    }

    /**
     * Hitta en SPECIFIK film via dess unika ID.
     * Returnerar en Optional<Movie> för att visa att filmen KANSKE inte finns.
     */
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

    /**
     * SPARAR en film till databasen.
     * Om filmen redan har ett ID > 0 gör vi en UPDATE, annars en INSERT.
     */
    @Override
    public Movie save(Movie movie) {
        if (movie.getId() > 0) {
            update(movie); // Om den har ett ID finns den redan i DB
            return movie;
        }

        String sql = "INSERT INTO movies (title, director, release_year, genre, available) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, movie.getTitle());
            stmt.setString(2, movie.getDirector());
            stmt.setInt(3, movie.getReleaseYear());
            stmt.setString(4, movie.getGenre());
            stmt.setBoolean(5, movie.isAvailable());

            int affectedRows = stmt.executeUpdate();
            if (affectedRows > 0) {
                // Hämta det nya auto-genererade ID:t från databasen och spara i objektet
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

    /**
     * Tar BORT en film från databasen via dess ID.
     */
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

    /**
     * UPPDATERAR en film som redan finns i databasen.
     */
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

    /**
     * Specialmetod för att hämta BARA filmer som är tillgängliga (available = true).
     */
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
     * Snabbuppdaterar en films tillgänglighetsstatus (t.ex. vid hyra/återlämning).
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
