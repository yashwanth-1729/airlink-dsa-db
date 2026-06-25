package airlink.model;

public class flight {

    private int flightId;
    private String source;
    private String destination;
    private int departureTime;

    public flight(int flightId, String source, String destination, int departureTime) {
        this.flightId = flightId;
        this.source = source;
        this.destination = destination;
        this.departureTime = departureTime;
    }

    public int getFlightId() {
        return flightId;
    }

    public String getSource() {
        return source;
    }

    public String getDestination() {
        return destination;
    }

    public int getDepartureTime() {
        return departureTime;
    }

    @Override
    public String toString() {
        return "Flight ID: " + flightId +
               ", Source: " + source +
               ", Destination: " + destination +
               ", Departure: " + departureTime;
    }
}