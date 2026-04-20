package dto;

/**
 * DTO för att visa statistik om hur många gånger en film har hyrts.
 */
public class MovieStatsDTO {
    private final String title;
    private final long rentalCount;

    public MovieStatsDTO(String title, long rentalCount) {
        this.title = title;
        this.rentalCount = rentalCount;
    }

    public String getTitle() { return title; }
    public long getRentalCount() { return rentalCount; }

    @Override
    public String toString() {
        return String.format("%-30s | %d uthyrningar", title, rentalCount);
    }
}
