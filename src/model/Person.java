package model;

/**
 * Detta är en ABSTRAKT klass. Det betyder att man inte kan skapa en "Person" direkt,
 * utan den fungerar som en mall för andra klasser (som Customer och Director).
 * Genom att ha gemensamma fält här (namn, e-post) slipper vi skriva samma kod flera gånger (ARV).
 */
public abstract class Person {
    private int id; // Unikt ID för databasen
    private String name;
    private String email;
    private String phone;

    // Tom konstruktor - behövs ibland av vissa ramverk
    public Person() {}

    // Konstruktor för nya personer (utan ID, eftersom databasen skapar ID:t)
    public Person(String name, String email, String phone) {
        this.name = name;
        this.email = email;
        this.phone = phone;
    }

    // Konstruktor för befintliga personer (med ID från databasen)
    public Person(int id, String name, String email, String phone) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
    }

    // Getters och Setters - Inkapsling (vi döljer variablerna och använder metoder istället)
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    /**
     * Detta är en ABSTRAKT metod. Det betyder att alla klasser som ärver från Person
     * MÅSTE bestämma vad den här metoden ska returnera (Polymorfism).
     */
    public abstract String getRole(); 
}
