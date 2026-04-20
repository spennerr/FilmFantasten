package dto;

/**
 * DTO (Data Transfer Object) för Movie.
 * Syftet är att transportera enbart den data som UI behöver,
 * och i ett format som är redo att visas.
 */
public class MovieDTO {
    private final int id;
    private final String displayTitle; // Ex: "Inception (2010)"
    private final String director;
    private final String genre;
    private final String availabilityStatus; // Ex: "Tillgänglig" eller "Uthyrd"

    public MovieDTO(int id, String displayTitle, String director, String genre, String availabilityStatus) {
        this.id = id;
        this.displayTitle = displayTitle;
        this.director = director;
        this.genre = genre;
        this.availabilityStatus = availabilityStatus;
    }

    // Getters (Inga setters, en DTO är ofta "immutable")
    public int getId() { return id; }
    public String getDisplayTitle() { return displayTitle; }
    public String getDirector() { return director; }
    public String getGenre() { return genre; }
    public String getAvailabilityStatus() { return availabilityStatus; }

    @Override
    public String toString() {
        return String.format("%-3d | %-35s | %-20s | %-12s | %-10s",
                id, displayTitle, director, genre, availabilityStatus);
    }
}
