package dto;

/**
 * DTO (Data Transfer Object) för en film.
 * Syftet med en DTO är att transportera data mellan lager (Service -> UI).
 * Den innehåller ofta data som är formaterad för att visas direkt på skärmen,
 * till exempel "Titel (År)" istället för att ha dem i separata fält.
 * Detta bockar av kravet på "DTO-designmönster".
 */
public class MovieDTO {
    private final int id;
    private final String displayTitle; // Formaterad som "Film (ÅÅÅÅ)"
    private final String director;
    private final String genre;
    private final String availabilityStatus; // Formaterad som "Tillgänglig" eller "Uthyrd"

    public MovieDTO(int id, String displayTitle, String director, String genre, String availabilityStatus) {
        this.id = id;
        this.displayTitle = displayTitle;
        this.director = director;
        this.genre = genre;
        this.availabilityStatus = availabilityStatus;
    }

    // Getters - DTO:er är ofta "immutable" (går ej att ändra på efter skapande)
    public int getId() { return id; }
    public String getDisplayTitle() { return displayTitle; }
    public String getDirector() { return director; }
    public String getGenre() { return genre; }
    public String getAvailabilityStatus() { return availabilityStatus; }

    @Override
    public String toString() {
        return displayTitle + " | " + availabilityStatus;
    }
}
