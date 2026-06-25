package airlink.graph;

import java.util.*;

// Minimum Spanning Tree using Kruskal's algorithm + Union-Find (Disjoint Set)
public class mst {

    // An edge between two airports with a cost/weight
    public static class Edge {
        int source;
        int destination;
        int weight;

        public Edge(int source, int destination, int weight) {
            this.source = source;
            this.destination = destination;
            this.weight = weight;
        }
    }

    // Find the root/leader of a set (with path compression)
    private static int find(int[] parent, int node) {
        if (parent[node] != node) {
            parent[node] = find(parent, parent[node]);
        }
        return parent[node];
    }

    // Merge the two sets that a and b belong to
    private static void union(int[] parent, int a, int b) {
        parent[find(parent, a)] = find(parent, b);
    }

    public static void minimumSpanningTree(int vertices, List<Edge> edges) {

        // Step 1: sort all edges by weight (smallest first)
        edges.sort(Comparator.comparingInt(e -> e.weight));

        // Step 2: every node starts in its own set
        int[] parent = new int[vertices];
        for (int i = 0; i < vertices; i++) {
            parent[i] = i;
        }

        int totalCost = 0;
        int edgesUsed = 0;

        System.out.println("Minimum Spanning Tree edges:");

        // Step 3: pick the smallest edge that does not form a cycle
        for (Edge edge : edges) {

            int rootSource = find(parent, edge.source);
            int rootDest = find(parent, edge.destination);

            if (rootSource != rootDest) {

                union(parent, rootSource, rootDest);

                totalCost += edge.weight;
                edgesUsed++;

                System.out.println(
                        edge.source + " - " + edge.destination
                                + "  (weight " + edge.weight + ")");
            }

            // An MST has exactly (vertices - 1) edges
            if (edgesUsed == vertices - 1) {
                break;
            }
        }

        System.out.println("Total MST cost: " + totalCost);
    }
}
