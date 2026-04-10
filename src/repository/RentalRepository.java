package repository;

import model.Rental;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * RentalRepository hanterar alla databasoperationer för tabellen "rentals".
 * Implementerar Repository<Rental> så att den har samma grundmetoder som andra repositories.
 */
public class RentalRepository implements Repository<Rental> {

    private final Connection connection;

    // Konstruktor – får en databasanslutning utifrån (dependency injection)
    public RentalRepository(Connection connection) {
        this.connection = connection;
    }

    // -------------------------------------------------------------
    // HJÄLPMETOD: Bygger ett Rental-objekt från en rad i ResultSet
    // -------------------------------------------------------------
    private Rental mapRow(ResultSet rs) throws SQLException {
        // Konvertera java.sql.Date (från databasen) till LocalDate (Java-objekt)
        // Om värdet är NULL i databasen blir LocalDate null
        LocalDate rentalDate = rs.getDate("rental_date") != null
                ? rs.getDate("rental_date").toLocalDate() : null;
        LocalDate dueDate = rs.getDate("due_date") != null
                ? rs.getDate("due_date").toLocalDate() : null;
        LocalDate returnedDate = rs.getDate("returned_date") != null
                ? rs.getDate("returned_date").toLocalDate() : null;

        return new Rental(
                rs.getInt("id"),
                rs.getInt("movie_id"),
                rs.getInt("customer_id"),
                rentalDate,
                dueDate,
                returnedDate
        );
    }

    // -------------------------------------------------------------
    // METODER FRÅN INTERFACET Repository
    // -------------------------------------------------------------

    @Override
    public List<Rental> findAll() {
        List<Rental> rentals = new ArrayList<>();
        String sql = "SELECT * FROM rentals";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                rentals.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.err.println("Fel vid hämtning av alla uthyrningar: " + e.getMessage());
        }
        return rentals;
    }

    @Override
    public Optional<Rental> findById(int id) {
        String sql = "SELECT * FROM rentals WHERE id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            System.err.println("Fel vid sökning av uthyrning med id " + id + ": " + e.getMessage());
        }
        return Optional.empty();
    }

    @Override
    public Rental save(Rental rental) {
        // Om uthyrningen redan har ett id (finns i databasen) -> uppdatera
        if (rental.getId() > 0) {
            update(rental);
            return rental;
        }

        // Ny uthyrning: INSERT
        String sql = "INSERT INTO rentals (movie_id, customer_id, rental_date, due_date, returned_date) VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            // Konvertera LocalDate till java.sql.Date (databasens format)
            stmt.setInt(1, rental.getMovieId());
            stmt.setInt(2, rental.getCustomerId());
            stmt.setDate(3, rental.getRentalDate() != null ? Date.valueOf(rental.getRentalDate()) : null);
            stmt.setDate(4, rental.getDueDate() != null ? Date.valueOf(rental.getDueDate()) : null);
            stmt.setDate(5, rental.getReturnedDate() != null ? Date.valueOf(rental.getReturnedDate()) : null);

            int affectedRows = stmt.executeUpdate();
            if (affectedRows > 0) {
                // Hämta det auto-genererade id:t
                ResultSet generatedKeys = stmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    rental.setId(generatedKeys.getInt(1));
                }
            }
        } catch (SQLException e) {
            System.err.println("Fel vid sparande av uthyrning: " + e.getMessage());
        }
        return rental;
    }

    @Override
    public void delete(int id) {
        String sql = "DELETE FROM rentals WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Fel vid borttagning av uthyrning: " + e.getMessage());
        }
    }

    // -------------------------------------------------------------
    // EXTRA METODER (användbara för affärslogik i service-lagret)
    // -------------------------------------------------------------

    /**
     * Uppdaterar en befintlig uthyrning (t.ex. för att registrera återlämning).
     * @return true om uppdateringen lyckades (minst en rad påverkades)
     */
    public boolean update(Rental rental) {
        String sql = "UPDATE rentals SET movie_id=?, customer_id=?, rental_date=?, due_date=?, returned_date=? WHERE id=?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, rental.getMovieId());
            stmt.setInt(2, rental.getCustomerId());
            stmt.setDate(3, rental.getRentalDate() != null ? Date.valueOf(rental.getRentalDate()) : null);
            stmt.setDate(4, rental.getDueDate() != null ? Date.valueOf(rental.getDueDate()) : null);
            stmt.setDate(5, rental.getReturnedDate() != null ? Date.valueOf(rental.getReturnedDate()) : null);
            stmt.setInt(6, rental.getId());

            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            System.err.println("Fel vid uppdatering av uthyrning: " + e.getMessage());
        }
        return false;
    }

    /**
     * Hitta alla aktiva uthyrningar (ej återlämnade) för en specifik kund.
     * Används för att kontrollera att kunden inte har för många filmer samtidigt.
     */
    public List<Rental> findActiveByCustomerId(int customerId) {
        List<Rental> rentals = new ArrayList<>();
        String sql = "SELECT * FROM rentals WHERE customer_id = ? AND returned_date IS NULL";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, customerId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                rentals.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.err.println("Fel vid hämtning av aktiva uthyrningar: " + e.getMessage());
        }
        return rentals;
    }

    /**
     * Hitta alla uthyrningar för en specifik film.
     * Används för att se om filmen är uthyrd (om den har en aktiv uthyrning).
     */
    public List<Rental> findByMovieId(int movieId) {
        List<Rental> rentals = new ArrayList<>();
        String sql = "SELECT * FROM rentals WHERE movie_id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, movieId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                rentals.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.err.println("Fel vid hämtning av uthyrningar för film: " + e.getMessage());
        }
        return rentals;
    }

    /**
     * Kolla om en film för tillfället är uthyrd (returned_date IS NULL).
     */
    public boolean isMovieRented(int movieId) {
        String sql = "SELECT 1 FROM rentals WHERE movie_id = ? AND returned_date IS NULL LIMIT 1";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, movieId);
            ResultSet rs = stmt.executeQuery();
            return rs.next(); // om det finns minst en rad är filmen uthyrd
        } catch (SQLException e) {
            System.err.println("Fel vid kontroll om film är uthyrd: " + e.getMessage());
        }
        return false;
    }
    /**
     * Markerar en uthyrning som återlämnad genom att sätta returned_date till dagens datum.
     * @param rentalId uthyrningens id
     * @return true om uppdateringen lyckades
     */
    public boolean markAsReturned(int rentalId) {
        String sql = "UPDATE rentals SET returned_date = ? WHERE id = ? AND returned_date IS NULL";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setDate(1, Date.valueOf(LocalDate.now())); // dagens datum
            stmt.setInt(2, rentalId);
            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            System.err.println("Fel vid återlämning: " + e.getMessage());
            return false;
        }
    }
    /**
     * Hittar alla uthyrningar som är försenade (due_date passerad och inte återlämnade).
     * @return lista med försenade uthyrningar
     */
    public List<Rental> findOverdue() {
        List<Rental> overdue = new ArrayList<>();
        String sql = "SELECT * FROM rentals WHERE due_date < ? AND returned_date IS NULL";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setDate(1, Date.valueOf(LocalDate.now())); // dagens datum
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                overdue.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.err.println("Fel vid sökning av försenade uthyrningar: " + e.getMessage());
        }
        return overdue;
    }
}