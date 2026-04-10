package repository;

import model.Customer;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// Repository<Customer> betyder: detta repository hanterar Customer-objekt
public class CustomerRepository implements Repository<Customer> {

    private final Connection connection;

    // Konstruktor – tar emot en databasanslutning utifrån (dependency injection)
    public CustomerRepository(Connection connection) {
        this.connection = connection;
    }

    // -------------------------------------------------------------
    // HJÄLPMETOD: Bygger ett Customer-objekt från en rad i ResultSet
    // Används av findAll, findById för att slippa upprepa koden.
    // -------------------------------------------------------------
    private Customer mapRow(ResultSet rs) throws SQLException {
        return new Customer(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getString("personal_number"),
                rs.getString("email"),
                rs.getString("phone")
        );
    }

    // -------------------------------------------------------------
    // METODER FRÅN INTERFACET Repository
    // -------------------------------------------------------------

    @Override
    public List<Customer> findAll() {
        List<Customer> customers = new ArrayList<>();
        String sql = "SELECT * FROM customers";

        // try-with-resources stänger automatiskt Statement och ResultSet
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                customers.add(mapRow(rs));
            }

        } catch (SQLException e) {
            System.err.println("Fel vid hämtning av kunder: " + e.getMessage());
        }
        return customers;
    }

    @Override
    public Optional<Customer> findById(int id) {
        String sql = "SELECT * FROM customers WHERE id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            System.err.println("Fel vid sökning av kund: " + e.getMessage());
        }
        return Optional.empty();
    }

    @Override
    public Customer save(Customer customer) {
        // Om kunden redan har ett id (större än 0) uppdaterar vi istället för att skapa ny
        if (customer.getId() > 0) {
            update(customer);   // anropar vår update-metod
            return customer;
        }

        // Annars: INSERT – ny kund
        String sql = "INSERT INTO customers (name, personal_number, email, phone) VALUES (?, ?, ?, ?)";

        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, customer.getName());
            stmt.setString(2, customer.getPersonalNumber());
            stmt.setString(3, customer.getEmail());
            stmt.setString(4, customer.getPhone());

            int affectedRows = stmt.executeUpdate();
            if (affectedRows > 0) {
                // Hämta det auto-genererade id:t från databasen
                ResultSet generatedKeys = stmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    customer.setId(generatedKeys.getInt(1));
                }
            }
        } catch (SQLException e) {
            System.err.println("Fel vid sparande av kund: " + e.getMessage());
        }
        return customer;  // returnera kunden (med nytt id)
    }

    @Override
    public void delete(int id) {
        String sql = "DELETE FROM customers WHERE id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();   // returnerar antalet rader, men vi bryr oss inte här
        } catch (SQLException e) {
            System.err.println("Fel vid borttagning av kund: " + e.getMessage());
        }
    }

    // -------------------------------------------------------------
    // EXTRA METODER (finns inte i interfacet, men är bra att ha)
    // -------------------------------------------------------------

    // Sök kunder vars namn innehåller en viss text (case-insensitive med LIKE)
    public List<Customer> findByName(String searchTerm) {
        List<Customer> result = new ArrayList<>();
        String sql = "SELECT * FROM customers WHERE name LIKE ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, "%" + searchTerm + "%");
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                result.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.err.println("Fel vid sökning: " + e.getMessage());
        }
        return result;
    }

    // Uppdatera en befintlig kund (returnerar true om det gick bra)
    public boolean update(Customer customer) {
        String sql = "UPDATE customers SET name = ?, personal_number = ?, email = ?, phone = ? WHERE id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, customer.getName());
            stmt.setString(2, customer.getPersonalNumber());
            stmt.setString(3, customer.getEmail());
            stmt.setString(4, customer.getPhone());
            stmt.setInt(5, customer.getId());

            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            System.err.println("Fel vid uppdatering av kund: " + e.getMessage());
        }
        return false;
    }
}