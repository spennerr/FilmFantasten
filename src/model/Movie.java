package model;

/**
 * Representerar en Film i vårt system.
 * Detta är en "Entity" eller "Modell" som speglar en rad i vår databastabell "movies".
 */
public class Movie {
    private int id;
    private String title;
    private String director; // Sparas som text (namn)
    private int releaseYear;
    private String genre;    // Sparas som text (namn)
    private boolean available; // Status om filmen kan hyras ut eller inte

    public Movie() {}

    // För nya filmer (databasen sätter ID)
    public Movie(String title, String director, int releaseYear, String genre, boolean available) {
        this.title = title;
        this.director = director;
        this.releaseYear = releaseYear;
        this.genre = genre;
        this.available = available;
    }

    // För befintliga filmer från databasen
    public Movie(int id, String title, String director, int releaseYear, String genre, boolean available) {
        this.id = id;
        this.title = title;
        this.director = director;
        this.releaseYear = releaseYear;
        this.genre = genre;
        this.available = available;
    }

    // Getters och Setters - Standard för inkapsling
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDirector() { return director; }
    public void setDirector(String director) { this.director = director; }

    public int getReleaseYear() { return releaseYear; }
    public void setReleaseYear(int releaseYear) { this.releaseYear = releaseYear; }

    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }

    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }

    @Override
    public String toString() {
        return String.format("%s (%d) - %s", title, releaseYear, director);
    }
}
