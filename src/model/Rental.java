package model;

import java.time.LocalDate;

public class Rental {
    private int id;
    private int movieId;      // främmande nyckel till movie
    private int customerId;   // främmande nyckel till customer
    private LocalDate rentalDate;
    private LocalDate dueDate;
    private LocalDate returnedDate; // kan vara null om filmen inte är återlämnad

    public Rental() {
    }

    public Rental(int movieId, int customerId, LocalDate rentalDate, LocalDate dueDate) {
        this.movieId = movieId;
        this.customerId = customerId;
        this.rentalDate = rentalDate;
        this.dueDate = dueDate;
        this.returnedDate = null; // inte återlämnad än
    }

    public Rental(int id, int movieId, int customerId, LocalDate rentalDate, LocalDate dueDate, LocalDate returnedDate) {
        this.id = id;
        this.movieId = movieId;
        this.customerId = customerId;
        this.rentalDate = rentalDate;
        this.dueDate = dueDate;
        this.returnedDate = returnedDate;
    }

    // Getters och setters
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
        String returned = (getReturnedDate() == null ? "Inte än" : getReturnedDate().toString());
        return String.format("%-3d | %-5d | %-5d | %-10s | %-10s | %-12s",
                getId(),
                getMovieId(),
                getCustomerId(),
                getRentalDate(),
                getDueDate(),
                returned);
    }
}