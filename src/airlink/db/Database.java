package airlink.db;

import airlink.model.flight;
import airlink.model.Passenger;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

// Simple SQLite persistence layer for AirLink.
// All data is stored in a local file "airlink.db" so flights, routes and
// passengers survive between runs. The data structures (AVL tree, graph, etc.)
// are still the in-memory engine; this class just loads/saves the records.
public class Database {

    private static final String URL = "jdbc:sqlite:airlink.db";
    private static Connection connection;

    // Open the connection and create the tables if they do not exist yet.
    public static void init() {
        try {
            connection = DriverManager.getConnection(URL);
            try (Statement st = connection.createStatement()) {
                st.execute("CREATE TABLE IF NOT EXISTS flights ("
                        + "number INTEGER PRIMARY KEY,"
                        + "source TEXT,"
                        + "destination TEXT,"
                        + "departure INTEGER)");
                st.execute("CREATE TABLE IF NOT EXISTS passengers ("
                        + "id INTEGER PRIMARY KEY,"
                        + "name TEXT,"
                        + "flight_number TEXT)");
                st.execute("CREATE TABLE IF NOT EXISTS routes ("
                        + "source TEXT,"
                        + "destination TEXT,"
                        + "distance INTEGER,"
                        + "PRIMARY KEY (source, destination))");
            }
        } catch (SQLException e) {
            System.out.println("Database error (init): " + e.getMessage());
        }
    }

    public static void close() {
        try {
            if (connection != null) connection.close();
        } catch (SQLException e) {
            // ignore on shutdown
        }
    }

    // ================= FLIGHTS =================
    public static void saveFlight(flight f) {
        String sql = "INSERT OR REPLACE INTO flights(number, source, destination, departure) VALUES(?,?,?,?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, f.getFlightId());
            ps.setString(2, f.getSource());
            ps.setString(3, f.getDestination());
            ps.setInt(4, f.getDepartureTime());
            ps.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Database error (saveFlight): " + e.getMessage());
        }
    }

    public static void deleteFlight(int number) {
        String sql = "DELETE FROM flights WHERE number = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, number);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Database error (deleteFlight): " + e.getMessage());
        }
    }

    public static List<flight> loadFlights() {
        List<flight> list = new ArrayList<>();
        String sql = "SELECT number, source, destination, departure FROM flights";
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new flight(
                        rs.getInt("number"),
                        rs.getString("source"),
                        rs.getString("destination"),
                        rs.getInt("departure")));
            }
        } catch (SQLException e) {
            System.out.println("Database error (loadFlights): " + e.getMessage());
        }
        return list;
    }

    // ================= PASSENGERS =================
    public static void savePassenger(Passenger p) {
        String sql = "INSERT OR REPLACE INTO passengers(id, name, flight_number) VALUES(?,?,?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, p.getPassengerId());
            ps.setString(2, p.getName());
            ps.setString(3, p.getFlightNumber());
            ps.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Database error (savePassenger): " + e.getMessage());
        }
    }

    public static List<Passenger> loadPassengers() {
        List<Passenger> list = new ArrayList<>();
        String sql = "SELECT id, name, flight_number FROM passengers";
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Passenger(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("flight_number")));
            }
        } catch (SQLException e) {
            System.out.println("Database error (loadPassengers): " + e.getMessage());
        }
        return list;
    }

    // ================= ROUTES =================
    public static void saveRoute(String source, String destination, int distance) {
        String sql = "INSERT OR REPLACE INTO routes(source, destination, distance) VALUES(?,?,?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, source);
            ps.setString(2, destination);
            ps.setInt(3, distance);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Database error (saveRoute): " + e.getMessage());
        }
    }

    // Each row is returned as { source, destination, distance }.
    public static List<String[]> loadRoutes() {
        List<String[]> list = new ArrayList<>();
        String sql = "SELECT source, destination, distance FROM routes";
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new String[] {
                        rs.getString("source"),
                        rs.getString("destination"),
                        String.valueOf(rs.getInt("distance"))
                });
            }
        } catch (SQLException e) {
            System.out.println("Database error (loadRoutes): " + e.getMessage());
        }
        return list;
    }
}
