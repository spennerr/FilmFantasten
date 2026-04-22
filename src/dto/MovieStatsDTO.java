package dto;

/**
 * DTO för att visa statistik i FilmFantasten Premium.
 * Syftet är att visa en films titel och hur många gånger den hyrts (count).
 * Detta visar hur man kan bygga specifika objekt för att svara på affärsfrågor.
 */
public class MovieStatsDTO {
    private final String title;
    private final long rentalCount; // Hur många gånger den hyrts

    public MovieStatsDTO(String title, long rentalCount) {
        this.title = title;
        this.rentalCount = rentalCount;
    }

    public String getTitle() { return title; }
    public long getRentalCount() { return rentalCount; }

    /**
     * Överskriver toString för att visa statistiken i en lista (JList).
     */
    @Override
    public String toString() {
        return String.format("%-30s | %d uthyrningar", title, rentalCount);
    }
}
