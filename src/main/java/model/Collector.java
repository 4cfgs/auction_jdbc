package model;

public class Collector {
    private int collectorId;
    private String firstName;
    private String lastName;

    public Collector(int collectorId, String firstName, String lastName) {
        this.collectorId = collectorId;
        this.firstName = firstName;
        this.lastName = lastName;
    }

    public Collector(String firstName, String lastName) {
        this.firstName = firstName;
        this.lastName = lastName;
    }

    public int getCollectorId() { return collectorId; }
    public void setCollectorId(int collectorId) { this.collectorId = collectorId; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    @Override
    public String toString() {
        return "Collector{id=" + collectorId + ", name=" + firstName + " " + lastName + "}";
    }
}