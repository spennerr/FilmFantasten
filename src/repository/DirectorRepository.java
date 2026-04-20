package repository;

import model.Director;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class DirectorRepository implements Repository<Director> {
    private final Connection connection;

    public DirectorRepository(Connection connection) {
        this.connection = connection;
    }

    @Override
    public List<Director> findAll() {
        List<Director> list = new ArrayList<>();
        String sql = "SELECT * FROM directors ORDER BY name";
        try (Statement stmt = connection.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Director(rs.getInt("id"), rs.getString("name"), 
                         rs.getString("email"), rs.getString("phone"), rs.getString("awards")));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    @Override
    public Optional<Director> findById(int id) {
        String sql = "SELECT * FROM directors WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return Optional.of(new Director(rs.getInt("id"), rs.getString("name"), 
                                  rs.getString("email"), rs.getString("phone"), rs.getString("awards")));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return Optional.empty();
    }

    @Override
    public Director save(Director d) {
        if (d.getId() > 0) {
            String sql = "UPDATE directors SET name=?, email=?, phone=?, awards=? WHERE id=?";
            try (PreparedStatement stmt = connection.prepareStatement(sql)) {
                stmt.setString(1, d.getName());
                stmt.setString(2, d.getEmail());
                stmt.setString(3, d.getPhone());
                stmt.setString(4, d.getAwards());
                stmt.setInt(5, d.getId());
                stmt.executeUpdate();
            } catch (SQLException e) { e.printStackTrace(); }
        } else {
            String sql = "INSERT INTO directors (name, email, phone, awards) VALUES (?, ?, ?, ?)";
            try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setString(1, d.getName());
                stmt.setString(2, d.getEmail());
                stmt.setString(3, d.getPhone());
                stmt.setString(4, d.getAwards());
                stmt.executeUpdate();
                ResultSet keys = stmt.getGeneratedKeys();
                if (keys.next()) d.setId(keys.getInt(1));
            } catch (SQLException e) { e.printStackTrace(); }
        }
        return d;
    }

    @Override
    public void delete(int id) {
        String sql = "DELETE FROM directors WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }
}
