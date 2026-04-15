package model;

public class Customer extends Person {
    private String personalNumber;   // unikt för kund

    // Tom konstruktor
    public Customer() {
        super();   // anropar Person:s tomma konstruktor
    }

    // Konstruktor utan id (ny kund)
    public Customer(String name, String personalNumber, String email, String phone) {
        super(name, email, phone);   // skickar name, email, phone till Person
        this.personalNumber = personalNumber;
    }

    // Konstruktor med id (från databasen)
    public Customer(int id, String name, String personalNumber, String email, String phone) {
        super(id, name, email, phone);   // skickar alla gemensamma fält till Person
        this.personalNumber = personalNumber;
    }

    // Getter och setter för personalNumber
    public String getPersonalNumber() { return personalNumber; }
    public void setPersonalNumber(String personalNumber) { this.personalNumber = personalNumber; }

    // Implementera den abstrakta metoden från Person
    @Override
    public String getRole() {
        return "Customer";
    }

    @Override
    public String toString() {
        return String.format("%-3d | %-20s | %-13s | %-25s | %-15s",
                getId(),
                getName(),
                getPersonalNumber(),
                getEmail(),
                getPhone());
    }
}