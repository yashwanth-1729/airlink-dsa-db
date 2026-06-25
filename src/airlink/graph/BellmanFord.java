package airlink.graph;

import java.util.*;

public class BellmanFord {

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

    public static void shortestPath(List<Edge> edges, int vertices, int source) {

        int[] distance = new int[vertices];

        Arrays.fill(distance, Integer.MAX_VALUE);
        distance[source] = 0;

        for (int i = 1; i < vertices; i++) {

            for (Edge edge : edges) {

                if (distance[edge.source] != Integer.MAX_VALUE &&
                    distance[edge.source] + edge.weight < distance[edge.destination]) {

                    distance[edge.destination] =
                            distance[edge.source] + edge.weight;
                }
            }
        }

        for (Edge edge : edges) {

            if (distance[edge.source] != Integer.MAX_VALUE &&
                distance[edge.source] + edge.weight < distance[edge.destination]) {

                System.out.println("Negative weight cycle detected!");
                return;
            }
        }

        System.out.println("Bellman-Ford Shortest Distances:");

        for (int i = 0; i < vertices; i++) {
            System.out.println("Node " + i + " -> " + distance[i]);
        }
    }
}