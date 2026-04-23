package model;


public class Director extends Person {
    private String awards;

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

    public String getAwards() { return awards; }
    public void setAwards(String awards) { this.awards = awards; }

    @Override
    public String getRole() {
        return "Director";
    }

    @Override
    public String toString() {
        return getName(); // Vi vill bara se namnet i t.ex. en JComboBox
    }
}
