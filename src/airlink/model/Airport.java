package airlink.model;

public class Airport {

    private String airportCode;
    private String airportName;
    private String city;

    public Airport(String airportCode, String airportName, String city) {
        this.airportCode = airportCode;
        this.airportName = airportName;
        this.city = city;
    }

    public String getAirportCode() {
        return airportCode;
    }

    public String getAirportName() {
        return airportName;
    }

    public String getCity() {
        return city;
    }

    @Override
    public String toString() {
        return "Airport Code: " + airportCode +
               ", Airport Name: " + airportName +
               ", City: " + city;
    }
}