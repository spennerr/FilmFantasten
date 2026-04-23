package dto;

public class MovieStatsDTO {
    private final String title;
    private final long rentalCount; // Hur många gånger den hyrts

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
