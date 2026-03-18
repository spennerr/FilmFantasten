package database;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DatabaseConnection {
    private static String URL;
    private static String USER;
    private static String PASSWORD;

    static {
        Properties props = new Properties();
        try (FileInputStream fis = new FileInputStream("config.properties")) {
            props.load(fis);
            URL = props.getProperty("db.url");
            USER = props.getProperty("db.user");
            PASSWORD = props.getProperty("db.password");
        } catch (IOException e) {
            System.err.println("Kunde inte läsa config.properties. Använder standardvärden (för utveckling).");
            // Fallback – bara för att inte krascha under utveckling
            URL = "jdbc:mysql://localhost:3306/filmfantasten";
            USER = "root";
            PASSWORD = "";
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static void main(String[] args) {
        try (Connection conn = getConnection()) {
            System.out.println("Anslutning lyckades! " + conn.getMetaData().getDatabaseProductName());
        } catch (SQLException e) {
            System.err.println("Anslutning misslyckades: " + e.getMessage());
        }
    }
}