package model;

/**
 * Director ÄRVER också från Person (Director extends Person).
 * Precis som Customer får Director automatiskt alla fält från Person.
 * Vi lägger till ett unikt fält för regissörer: "awards".
 * Detta visar på hur man kan återanvända kod och specialisera klasser.
 */
public class Director extends Person {
    private String awards; // Unikt fält för en regissör

    public Director() {
        super(); // Anropar tom konstruktor i Person
    }

    public Director(int id, String name, String email, String phone, String awards) {
        super(id, name, email, phone); // Skickar gemensam data till Person
        this.awards = awards; // Sparar unik data för regissören
    }

    public Director(String name, String email, String phone, String awards) {
        super(name, email, phone);
        this.awards = awards;
    }

    public String getAwards() { return awards; }
    public void setAwards(String awards) { this.awards = awards; }

    /**
     * Implementerar den abstrakta metoden från Person.
     * Nu bestämmer vi att en regissörs roll är just "Director".
     * Detta är ett exempel på POLYMORFISM – samma metod (getRole) gör olika saker
     * beroende på vilket objekt det är (Customer eller Director).
     */
    @Override
    public String getRole() {
        return "Director";
    }

    /**
     * Överskriver toString för att presentera regissören snyggt (t.ex. i dropdown-menyer).
     */
    @Override
    public String toString() {
        return getName(); // Vi vill bara se namnet i t.ex. en JComboBox
    }
}
