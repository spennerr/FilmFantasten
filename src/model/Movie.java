package model;

public class Movie {
    private int id;
    private String title;
    private String director;
    private int releaseYear;
    private String genre;
    private boolean available;   // true = finns att hyra, false = uthyrd

    public Movie() {
    }

    public Movie(String title, String director, int releaseYear, String genre, boolean available) {
        this.title = title;
        this.director = director;
        this.releaseYear = releaseYear;
        this.genre = genre;
        this.available = available;
    }

    public Movie(int id, String title, String director, int releaseYear, String genre, boolean available) {
        this.id = id;
        this.title = title;
        this.director = director;
        this.releaseYear = releaseYear;
        this.genre = genre;
        this.available = available;
    }

    // Getters och setters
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
        return "Movie{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", director='" + director + '\'' +
                ", releaseYear=" + releaseYear +
                ", genre='" + genre + '\'' +
                ", available=" + (available ? "Ja" : "Nej") +
                '}';
    }
}