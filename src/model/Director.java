package model;

/**
 * Director representerar en regissör och ärver från Person.
 * Detta bockar av kravet på arv och visar hur vi kan specialisera en klass.
 */
public class Director extends Person {
    private String awards; // Exempel på unikt fält för en regissör

    public Director() {
        super();
    }

    public Director(int id, String name, String email, String phone, String awards) {
        super(id, name, email, phone);
        this.awards = awards;
    }

    public Director(String name, String email, String phone, String awards) {
        super(name, email, phone);
        this.awards = awards;
    }

    public String getAwards() {
        return awards;
    }

    public void setAwards(String awards) {
        this.awards = awards;
    }

    @Override
    public String getRole() {
        return "Director";
    }

    @Override
    public String toString() {
        return String.format("%-3d | %-20s | %-20s", getId(), getName(), awards != null ? awards : "");
    }
}
