package repository;

import model.Genre;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class GenreRepository implements Repository<Genre> {
    private final Connection connection;

    public GenreRepository(Connection connection) {
        this.connection = connection;
    }

    @Override
    public List<Genre> findAll() {
        List<Genre> list = new ArrayList<>();
        String sql = "SELECT * FROM genres ORDER BY name";
        try (Statement stmt = connection.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Genre(rs.getInt("id"), rs.getString("name")));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    @Override
    public Optional<Genre> findById(int id) {
        String sql = "SELECT * FROM genres WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return Optional.of(new Genre(rs.getInt("id"), rs.getString("name")));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return Optional.empty();
    }

    @Override
    public Genre save(Genre g) {
        if (g.getId() > 0) {
            String sql = "UPDATE genres SET name=? WHERE id=?";
            try (PreparedStatement stmt = connection.prepareStatement(sql)) {
                stmt.setString(1, g.getName());
                stmt.setInt(2, g.getId());
                stmt.executeUpdate();
            } catch (SQLException e) { e.printStackTrace(); }
        } else {
            String sql = "INSERT INTO genres (name) VALUES (?)";
            try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setString(1, g.getName());
                stmt.executeUpdate();
                ResultSet keys = stmt.getGeneratedKeys();
                if (keys.next()) g.setId(keys.getInt(1));
            } catch (SQLException e) { e.printStackTrace(); }
        }
        return g;
    }

    @Override
    public void delete(int id) {
        String sql = "DELETE FROM genres WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }
}
