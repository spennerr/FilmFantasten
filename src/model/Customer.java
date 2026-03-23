package model;

public class Customer {
    // 1. Attribut (privata)
    private int id;
    private String name;
    private String personalNumber;
    private String email;
    private String phone;

    // 2. Tom konstruktor (behövs ibland)
    public Customer() {
    }

    // 3. Konstruktor utan id (används när vi skapar en ny kund som inte finns i databasen än)
    public Customer(String name, String personalNumber, String email, String phone) {
        this.name = name;
        this.personalNumber = personalNumber;
        this.email = email;
        this.phone = phone;
    }

    // 4. Konstruktor med id (används när vi läser en kund från databasen)
    public Customer(int id, String name, String personalNumber, String email, String phone) {
        this.id = id;
        this.name = name;
        this.personalNumber = personalNumber;
        this.email = email;
        this.phone = phone;
    }

    // 5. Getters och setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPersonalNumber() {
        return personalNumber;
    }

    public void setPersonalNumber(String personalNumber) {
        this.personalNumber = personalNumber;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    // 6. toString – för att enkelt skriva ut kundinformation
    @Override
    public String toString() {
        return "Customer{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", personalNumber='" + personalNumber + '\'' +
                ", email='" + email + '\'' +
                ", phone='" + phone + '\'' +
                '}';
    }
}