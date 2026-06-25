package airlink.model;

public class Passenger {

    private int passengerId;
    private String name;
    private String flightNumber;

    public Passenger(int passengerId, String name, String flightNumber) {
        this.passengerId = passengerId;
        this.name = name;
        this.flightNumber = flightNumber;
    }

    public int getPassengerId() {
        return passengerId;
    }

    public String getName() {
        return name;
    }

    public String getFlightNumber() {
        return flightNumber;
    }

    @Override
    public String toString() {
        return "Passenger ID: " + passengerId +
               ", Name: " + name +
               ", Flight: " + flightNumber;
    }
}