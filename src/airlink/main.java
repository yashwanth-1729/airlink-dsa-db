package airlink;

import airlink.tress.AVLTree;
import airlink.tress.SegmentTree;
import airlink.tress.FenwickTree;
import airlink.graph.AirportGraph;
import airlink.graph.Dijkstra;
import airlink.graph.BellmanFord;
import airlink.graph.FloydWarshall;
import airlink.graph.mst;
import airlink.sorting.MergeSort;
import airlink.sorting.QuickSort;
import airlink.sorting.HeapSort;
import airlink.model.Airport;
import airlink.model.Passenger;
import airlink.model.flight;
import airlink.db.Database;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

// AirLink — an airline management system.
// The menu shows what the user does (manage flights, routes, passengers).
// Behind the scenes each action is powered by a data structure / algorithm:
//   Flights     -> AVL tree (sorted, fast add/search/delete)
//   Routes      -> graph + Dijkstra / Floyd-Warshall / Kruskal / BFS
//   Passengers  -> list + merge sort
//   Load report -> segment tree (range sums)
public class main {

    static Scanner sc = new Scanner(System.in);

    // ---- session data (persists while the program runs) ----
    static AVLTree flights = new AVLTree();          // flights by number
    static List<String> airports = new ArrayList<>(); // airport code per index
    static List<int[]> routes = new ArrayList<>();    // {fromId, toId, distance}
    static List<Passenger> passengers = new ArrayList<>();

    public static void main(String[] args) {

        System.out.println("==================================================");
        System.out.println("        AIRLINK - AIRLINE MANAGEMENT SYSTEM       ");
        System.out.println("==================================================");

        // Connect to SQLite and load any saved data into the structures.
        Database.init();
        loadFromDatabase();

        boolean running = true;
        while (running) {

            printMenu();
            int choice = readInt("Enter your choice: ");

            switch (choice) {
                case 1:  addFlight();           break;
                case 2:  searchFlight();        break;
                case 3:  deleteFlight();        break;
                case 4:  displayFlights();      break;
                case 5:  addRoute();            break;
                case 6:  cheapestRoute();       break;
                case 7:  distanceTable();       break;
                case 8:  minimumNetwork();      break;
                case 9:  reachableAirports();   break;
                case 10: bookPassenger();       break;
                case 11: displayPassengers();   break;
                case 12: passengerLoadReport(); break;
                case 13: runFullDemo();         break;
                case 0:
                    running = false;
                    System.out.println("\nThank you for using AirLink. Safe travels!");
                    break;
                default:
                    System.out.println("Invalid choice. Please pick a number from the menu.");
            }
        }
        Database.close();
        sc.close();
    }

    // Pull saved flights, routes and passengers from SQLite into memory.
    static void loadFromDatabase() {
        List<flight> savedFlights = Database.loadFlights();
        for (flight f : savedFlights)
            flights.insert(f.getFlightId(), f);

        List<String[]> savedRoutes = Database.loadRoutes();
        for (String[] r : savedRoutes)
            addRouteToMemory(r[0], r[1], Integer.parseInt(r[2]));

        passengers.addAll(Database.loadPassengers());

        System.out.println("Loaded from database: "
                + savedFlights.size() + " flight(s), "
                + savedRoutes.size() + " route(s), "
                + passengers.size() + " passenger(s).");
    }

    static void printMenu() {
        System.out.println("\n=========== AIRLINK MAIN MENU ===========");
        System.out.println("  FLIGHTS");
        System.out.println("   1. Add a flight");
        System.out.println("   2. Search for a flight");
        System.out.println("   3. Delete a flight");
        System.out.println("   4. Display all flights");
        System.out.println("  AIRPORTS & ROUTES");
        System.out.println("   5. Add a route between airports");
        System.out.println("   6. Find the cheapest route from an airport");
        System.out.println("   7. Show the distance table (all airports)");
        System.out.println("   8. Plan the minimum-cost network");
        System.out.println("   9. Show airports reachable from an airport");
        System.out.println("  PASSENGERS");
        System.out.println("  10. Book a passenger");
        System.out.println("  11. Display all passengers");
        System.out.println("  REPORTS");
        System.out.println("  12. Passenger-load report");
        System.out.println("  OTHER");
        System.out.println("  13. Run full system demo (sample data)");
        System.out.println("   0. Exit");
        System.out.println("=========================================");
    }

    // ===================================================================
    //  FLIGHTS  (backed by the AVL tree)
    // ===================================================================
    static void addFlight() {
        System.out.println("\n--- Add a flight ---");
        int id = readInt("Flight number: ");
        String src = readLine("Source airport: ");
        String dst = readLine("Destination airport: ");
        int dep = readInt("Departure time (e.g. 600): ");
        flight f = new flight(id, src, dst, dep);
        flights.insert(id, f);
        Database.saveFlight(f);
        System.out.println("Flight " + id + " added.");
    }

    static void searchFlight() {
        System.out.println("\n--- Search for a flight ---");
        int id = readInt("Flight number to search: ");
        flight f = flights.search(id);
        if (f == null)
            System.out.println("No flight found with number " + id + ".");
        else
            System.out.println("Found -> " + f);
    }

    static void deleteFlight() {
        System.out.println("\n--- Delete a flight ---");
        int id = readInt("Flight number to delete: ");
        if (flights.delete(id)) {
            Database.deleteFlight(id);
            System.out.println("Flight " + id + " deleted.");
        } else {
            System.out.println("No flight found with number " + id + ".");
        }
    }

    static void displayFlights() {
        System.out.println("\n--- All flights (sorted by flight number) ---");
        flights.displayInOrder();
    }

    // ===================================================================
    //  AIRPORTS & ROUTES  (backed by graph algorithms)
    // ===================================================================
    static void addRoute() {
        System.out.println("\n--- Add a route ---");
        String from = readLine("From airport: ").toUpperCase();
        String to = readLine("To airport: ").toUpperCase();
        int dist = readInt("Distance / fare: ");
        addRouteToMemory(from, to, dist);
        Database.saveRoute(from, to, dist);
        System.out.println("Route added: " + from + " <-> " + to + " (" + dist + ")");
    }

    // Add a route to the in-memory graph (both directions). Used by the menu
    // and when loading saved routes from the database.
    static void addRouteToMemory(String from, String to, int dist) {
        int u = airportId(from);
        int v = airportId(to);
        routes.add(new int[] { u, v, dist });
        routes.add(new int[] { v, u, dist });
    }

    static void cheapestRoute() {
        System.out.println("\n--- Cheapest route from an airport ---");
        if (airports.isEmpty()) { System.out.println("No routes yet. Add some first."); return; }
        printAirportLegend();
        String from = readLine("From which airport? ").toUpperCase();
        int src = existingAirportId(from);
        if (src < 0) { System.out.println("Unknown airport '" + from + "'."); return; }

        int n = airports.size();
        List<List<Dijkstra.Edge>> g = new ArrayList<>();
        for (int i = 0; i < n; i++) g.add(new ArrayList<>());
        for (int[] e : routes) g.get(e[0]).add(new Dijkstra.Edge(e[1], e[2]));

        Dijkstra.shortestPath(g, src);
    }

    static void distanceTable() {
        System.out.println("\n--- Distance table (all airports) ---");
        if (airports.isEmpty()) { System.out.println("No routes yet. Add some first."); return; }
        printAirportLegend();

        int n = airports.size();
        final int INF = 99999;
        int[][] dist = new int[n][n];
        for (int i = 0; i < n; i++)
            for (int j = 0; j < n; j++)
                dist[i][j] = (i == j) ? 0 : INF;
        for (int[] e : routes) dist[e[0]][e[1]] = e[2];

        FloydWarshall.shortestPaths(dist);
    }

    static void minimumNetwork() {
        System.out.println("\n--- Minimum-cost network to connect all airports ---");
        if (airports.size() < 2) { System.out.println("Add at least two airports (routes) first."); return; }
        printAirportLegend();

        List<mst.Edge> edges = new ArrayList<>();
        for (int[] e : routes) edges.add(new mst.Edge(e[0], e[1], e[2]));

        mst.minimumSpanningTree(airports.size(), edges);
    }

    static void reachableAirports() {
        System.out.println("\n--- Airports reachable from an airport ---");
        if (airports.isEmpty()) { System.out.println("No routes yet. Add some first."); return; }
        String from = readLine("From which airport? ").toUpperCase();
        int src = existingAirportId(from);
        if (src < 0) { System.out.println("Unknown airport '" + from + "'."); return; }

        AirportGraph g = new AirportGraph();
        for (int[] e : routes) g.addRoute(airports.get(e[0]), airports.get(e[1]));

        System.out.print("Reachable from " + from + ": ");
        g.bfs(from);
    }

    // ===================================================================
    //  PASSENGERS  (list + merge sort for display)
    // ===================================================================
    static void bookPassenger() {
        System.out.println("\n--- Book a passenger ---");
        int id = readInt("Passenger ID: ");
        String name = readLine("Name: ");
        String fno = readLine("Flight number: ");
        Passenger p = new Passenger(id, name, fno);
        passengers.add(p);
        Database.savePassenger(p);
        System.out.println("Passenger booked.");
    }

    static void displayPassengers() {
        System.out.println("\n--- All passengers (sorted by ID) ---");
        if (passengers.isEmpty()) { System.out.println("  (no passengers)"); return; }

        int[] ids = new int[passengers.size()];
        for (int i = 0; i < passengers.size(); i++)
            ids[i] = passengers.get(i).getPassengerId();
        MergeSort.sort(ids);

        for (int id : ids) {
            for (Passenger p : passengers) {
                if (p.getPassengerId() == id) {
                    System.out.println("  " + p);
                    break;
                }
            }
        }
    }

    // ===================================================================
    //  REPORTS  (segment tree range sums)
    // ===================================================================
    static void passengerLoadReport() {
        System.out.println("\n--- Passenger-load report ---");
        int n = readInt("How many flights to track? ");
        int[] loads = new int[n];
        for (int i = 0; i < n; i++)
            loads[i] = readInt("  passengers on flight #" + (i + 1) + ": ");

        SegmentTree st = new SegmentTree(loads);

        boolean back = false;
        while (!back) {
            System.out.println("\n  1. Total passengers between two flights");
            System.out.println("  2. Update a flight's passenger count");
            System.out.println("  0. Back to main menu");
            int c = readInt("  choice: ");
            switch (c) {
                case 1: {
                    int a = readIndex("    first flight slot", n);
                    int b = readIndex("    last flight slot", n);
                    if (a > b) { int t = a; a = b; b = t; }
                    System.out.println("    Total passengers on flights " + (a + 1) + ".." + (b + 1)
                            + " = " + st.query(a, b));
                    break;
                }
                case 2: {
                    int idx = readIndex("    flight slot", n);
                    int val = readInt("    new passenger count: ");
                    st.update(idx, val);
                    System.out.println("    Updated flight #" + (idx + 1) + " to " + val + " passengers.");
                    break;
                }
                case 0: back = true; break;
                default: System.out.println("    Invalid choice.");
            }
        }
    }

    // ===================================================================
    //  FULL DEMO  (exercises every data structure & algorithm)
    // ===================================================================
    static void runFullDemo() {
        System.out.println("\n===== AIRLINK FULL SYSTEM DEMO (sample data) =====");

        System.out.println("\n[Flights — stored sorted, with search & delete]");
        AVLTree demo = new AVLTree();
        demo.insert(103, new flight(103, "HYD", "DEL", 600));
        demo.insert(101, new flight(101, "BLR", "MUM", 730));
        demo.insert(105, new flight(105, "DEL", "BLR", 845));
        demo.insert(102, new flight(102, "MUM", "HYD", 915));
        demo.displayInOrder();
        System.out.println("Search 105 -> " + demo.search(105));
        demo.delete(101);
        System.out.println("After deleting flight 101:");
        demo.displayInOrder();

        int V = 4; // 0=HYD, 1=DEL, 2=MUM, 3=BLR
        System.out.println("\n[Route network: 0=HYD 1=DEL 2=MUM 3=BLR]");

        System.out.println("Cheapest routes from HYD (Dijkstra):");
        List<List<Dijkstra.Edge>> dg = new ArrayList<>();
        for (int i = 0; i < V; i++) dg.add(new ArrayList<>());
        dg.get(0).add(new Dijkstra.Edge(1, 10));
        dg.get(0).add(new Dijkstra.Edge(2, 30));
        dg.get(1).add(new Dijkstra.Edge(2, 10));
        dg.get(2).add(new Dijkstra.Edge(3, 20));
        Dijkstra.shortestPath(dg, 0);

        System.out.println("Shortest routes from HYD allowing discounts (Bellman-Ford):");
        List<BellmanFord.Edge> be = new ArrayList<>();
        be.add(new BellmanFord.Edge(0, 1, 10));
        be.add(new BellmanFord.Edge(0, 2, 30));
        be.add(new BellmanFord.Edge(1, 2, 10));
        be.add(new BellmanFord.Edge(2, 3, 20));
        BellmanFord.shortestPath(be, V, 0);

        System.out.println("Distance table (Floyd-Warshall):");
        int INF = 99999;
        int[][] m = {
                { 0, 10, 30, INF },
                { INF, 0, 10, INF },
                { INF, INF, 0, 20 },
                { INF, INF, INF, 0 }
        };
        FloydWarshall.shortestPaths(m);

        System.out.println("Minimum network connecting all airports (Kruskal):");
        List<mst.Edge> me = new ArrayList<>();
        me.add(new mst.Edge(0, 1, 10));
        me.add(new mst.Edge(0, 2, 30));
        me.add(new mst.Edge(1, 2, 10));
        me.add(new mst.Edge(2, 3, 20));
        mst.minimumSpanningTree(V, me);

        System.out.println("Reachability (BFS) and a route trace (DFS) from HYD:");
        AirportGraph ag = new AirportGraph();
        ag.addRoute("HYD", "DEL");
        ag.addRoute("DEL", "MUM");
        ag.addRoute("MUM", "BLR");
        System.out.print("BFS: "); ag.bfs("HYD");
        System.out.print("DFS: "); ag.dfs("HYD");

        System.out.println("\n[Passenger lists — sorted three ways]");
        int[] a1 = { 45, 12, 78, 23, 9 };
        MergeSort.sort(a1); System.out.print("Merge: "); MergeSort.printArray(a1);
        int[] a2 = { 55, 11, 99, 22, 44 };
        QuickSort.sort(a2); System.out.print("Quick: "); QuickSort.printArray(a2);
        int[] a3 = { 70, 20, 90, 10, 50 };
        HeapSort.sort(a3); System.out.print("Heap:  "); HeapSort.printArray(a3);

        System.out.println("\n[Passenger-load analytics]");
        int[] loads = { 100, 150, 200, 250, 300 };
        SegmentTree st = new SegmentTree(loads);
        System.out.println("Passengers on flights 2..4 (Segment Tree): " + st.query(1, 3));
        FenwickTree fw = new FenwickTree(5);
        for (int i = 0; i < 5; i++) fw.update(i, loads[i]);
        System.out.println("Passengers on flights 1..5 (Fenwick Tree): " + fw.rangeSum(0, 4));

        System.out.println("\n[Sample records]");
        System.out.println(new Airport("HYD", "Rajiv Gandhi Intl", "Hyderabad"));
        System.out.println(new Passenger(1, "Yashwanth", "AI101"));

        System.out.println("\n===== DEMO COMPLETE =====");
    }

    // ===================================================================
    //  AIRPORT NAME <-> INDEX HELPERS
    // ===================================================================
    static int airportId(String name) {
        int id = existingAirportId(name);
        if (id >= 0) return id;
        airports.add(name);
        return airports.size() - 1;
    }

    static int existingAirportId(String name) {
        for (int i = 0; i < airports.size(); i++)
            if (airports.get(i).equalsIgnoreCase(name))
                return i;
        return -1;
    }

    static void printAirportLegend() {
        System.out.print("Airports: ");
        for (int i = 0; i < airports.size(); i++) {
            System.out.print(i + "=" + airports.get(i));
            if (i < airports.size() - 1) System.out.print(", ");
        }
        System.out.println();
    }

    // ===================================================================
    //  INPUT HELPERS  (everything is read line-by-line, then parsed)
    // ===================================================================
    static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = sc.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException ex) {
                System.out.println("  Please enter a valid whole number.");
            }
        }
    }

    static int readIndex(String prompt, int size) {
        while (true) {
            int v = readInt(prompt + " (0.." + (size - 1) + "): ");
            if (v >= 0 && v < size) return v;
            System.out.println("  Value must be between 0 and " + (size - 1) + ".");
        }
    }

    static String readLine(String prompt) {
        System.out.print(prompt);
        return sc.nextLine().trim();
    }
}
