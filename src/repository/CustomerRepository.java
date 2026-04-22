package repository;

import model.Customer;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CustomerRepository implements Repository<Customer> {
    private final Connection connection;

    public CustomerRepository(Connection connection) {
        this.connection = connection;
    }

    private Customer mapRow(ResultSet rs) throws SQLException {
        return new Customer(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getString("personal_number"),
                rs.getString("email"),
                rs.getString("phone"),
                rs.getBoolean("is_active") // Läser status från DB
        );
    }

    @Override
    public List<Customer> findAll() {
        List<Customer> customers = new ArrayList<>();
        String sql = "SELECT * FROM customers";
        try (Statement stmt = connection.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                customers.add(mapRow(rs));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return customers;
    }

    @Override
    public Optional<Customer> findById(int id) {
        String sql = "SELECT * FROM customers WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return Optional.of(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return Optional.empty();
    }

    public List<Customer> findByName(String name) {
        List<Customer> result = new ArrayList<>();
        String sql = "SELECT * FROM customers WHERE name LIKE ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, "%" + name + "%");
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) result.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return result;
    }

    @Override
    public Customer save(Customer c) {
        if (c.getId() > 0) {
            String sql = "UPDATE customers SET name=?, personal_number=?, email=?, phone=?, is_active=? WHERE id=?";
            try (PreparedStatement stmt = connection.prepareStatement(sql)) {
                stmt.setString(1, c.getName());
                stmt.setString(2, c.getPersonalNumber());
                stmt.setString(3, c.getEmail());
                stmt.setString(4, c.getPhone());
                stmt.setBoolean(5, c.isActive());
                stmt.setInt(6, c.getId());
                stmt.executeUpdate();
            } catch (SQLException e) { e.printStackTrace(); }
        } else {
            String sql = "INSERT INTO customers (name, personal_number, email, phone, is_active) VALUES (?, ?, ?, ?, ?)";
            try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setString(1, c.getName());
                stmt.setString(2, c.getPersonalNumber());
                stmt.setString(3, c.getEmail());
                stmt.setString(4, c.getPhone());
                stmt.setBoolean(5, c.isActive());
                stmt.executeUpdate();
                ResultSet keys = stmt.getGeneratedKeys();
                if (keys.next()) c.setId(keys.getInt(1));
            } catch (SQLException e) { e.printStackTrace(); }
        }
        return c;
    }

    @Override
    public void delete(int id) {
        String sql = "DELETE FROM customers WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }
}
