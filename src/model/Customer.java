package model;

/**
 * Customer representerar en kund och håller koll på om kontot är aktivt eller spärrat.
 */
public class Customer extends Person {
    private String personalNumber;
    private boolean active = true; // true = aktivt konto, false = spärrat

    public Customer() {
        super();
    }

    public Customer(String name, String personalNumber, String email, String phone) {
        super(name, email, phone);
        this.personalNumber = personalNumber;
    }

    public Customer(int id, String name, String personalNumber, String email, String phone, boolean active) {
        super(id, name, email, phone);
        this.personalNumber = personalNumber;
        this.active = active;
    }

    public String getPersonalNumber() { return personalNumber; }
    public void setPersonalNumber(String personalNumber) { this.personalNumber = personalNumber; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    @Override
    public String getRole() {
        return "Customer";
    }

    @Override
    public String toString() {
        return String.format("%s (ID: %d) [%s]", getName(), getId(), active ? "Aktiv" : "SPÄRRAD");
    }
}
