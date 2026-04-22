package model;

/**
 * Representerar en filmgenre (t.ex. "Action", "Komedi").
 * Denna klass är enkel och innehåller bara ID och namn.
 */
public class Genre {
    private int id;
    private String name;

    public Genre() {}

    public Genre(int id, String name) {
        this.id = id;
        this.name = name;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    /**
     * Överskriver toString för att presentera genren snyggt i t.ex. en JComboBox.
     */
    @Override
    public String toString() {
        return name;
    }
}
