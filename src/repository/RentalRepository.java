package repository;

import model.Rental;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class RentalRepository implements Repository<Rental> {

    private final Connection connection;

    public RentalRepository(Connection connection) {
        this.connection = connection;
    }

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
        if (rental.getId() > 0) {
            update(rental);
            return rental;
        }


        String sql = "INSERT INTO rentals (movie_id, customer_id, rental_date, due_date, returned_date) VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, rental.getMovieId());
            stmt.setInt(2, rental.getCustomerId());
            stmt.setDate(3, rental.getRentalDate() != null ? Date.valueOf(rental.getRentalDate()) : null);
            stmt.setDate(4, rental.getDueDate() != null ? Date.valueOf(rental.getDueDate()) : null);
            stmt.setDate(5, rental.getReturnedDate() != null ? Date.valueOf(rental.getReturnedDate()) : null);

            int affectedRows = stmt.executeUpdate();
            if (affectedRows > 0) {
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

    public boolean isMovieRented(int movieId) {
        String sql = "SELECT 1 FROM rentals WHERE movie_id = ? AND returned_date IS NULL LIMIT 1";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, movieId);
            ResultSet rs = stmt.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            System.err.println("Fel vid kontroll om film är uthyrd: " + e.getMessage());
        }
        return false;
    }

    public boolean markAsReturned(int rentalId) {
        String sql = "UPDATE rentals SET returned_date = ? WHERE id = ? AND returned_date IS NULL";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setDate(1, Date.valueOf(LocalDate.now()));
            stmt.setInt(2, rentalId);
            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            System.err.println("Fel vid återlämning: " + e.getMessage());
            return false;
        }
    }

    public List<Rental> findOverdue() {
        List<Rental> overdue = new ArrayList<>();
        String sql = "SELECT * FROM rentals WHERE due_date < ? AND returned_date IS NULL";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setDate(1, Date.valueOf(LocalDate.now()));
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