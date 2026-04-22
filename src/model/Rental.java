package model;

import java.time.LocalDate;

/**
 * Representerar en uthyrning (ett lån).
 * Denna klass kopplar ihop en Film med en Kund och håller koll på datum.
 * Det är hjärtat i vår affärslogik.
 */
public class Rental {
    private int id;
    private int movieId;    // Vilken film hyrs ut?
    private int customerId; // Vem hyr filmen?
    private LocalDate rentalDate; // När hyrdes den?
    private LocalDate dueDate;    // När ska den lämnas tillbaka?
    private LocalDate returnedDate; // När lämnades den faktiskt tillbaka? (null om ej återlämnad)

    public Rental(int id, int movieId, int customerId, LocalDate rentalDate, LocalDate dueDate, LocalDate returnedDate) {
        this.id = id;
        this.movieId = movieId;
        this.customerId = customerId;
        this.rentalDate = rentalDate;
        this.dueDate = dueDate;
        this.returnedDate = returnedDate;
    }

    // Getters och Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getMovieId() { return movieId; }
    public void setMovieId(int movieId) { this.movieId = movieId; }

    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }

    public LocalDate getRentalDate() { return rentalDate; }
    public void setRentalDate(LocalDate rentalDate) { this.rentalDate = rentalDate; }

    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }

    public LocalDate getReturnedDate() { return returnedDate; }
    public void setReturnedDate(LocalDate returnedDate) { this.returnedDate = returnedDate; }

    @Override
    public String toString() {
        return String.format("Lån ID: %d | Film ID: %d | Kund ID: %d | Förfaller: %s", id, movieId, customerId, dueDate);
    }
}
