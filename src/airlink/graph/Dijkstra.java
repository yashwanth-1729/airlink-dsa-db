package airlink.graph;

import java.util.*;

public class Dijkstra {

    public static class Edge {
        int destination;
        int weight;

        public Edge(int destination, int weight) {
            this.destination = destination;
            this.weight = weight;
        }
    }

    public static void shortestPath(List<List<Edge>> graph, int source) {

        int n = graph.size();

        int[] distance = new int[n];
        Arrays.fill(distance, Integer.MAX_VALUE);

        distance[source] = 0;

        PriorityQueue<int[]> pq =
                new PriorityQueue<>(Comparator.comparingInt(a -> a[1]));

        pq.add(new int[] { source, 0 });

        while (!pq.isEmpty()) {

            int[] current = pq.poll();

            int node = current[0];
            int dist = current[1];

            if (dist > distance[node])
                continue;

            for (Edge edge : graph.get(node)) {

                int newDistance = distance[node] + edge.weight;

                if (newDistance < distance[edge.destination]) {

                    distance[edge.destination] = newDistance;

                    pq.add(new int[] {
                            edge.destination,
                            newDistance
                    });
                }
            }
        }

        System.out.println("Shortest distances from source:");

        for (int i = 0; i < n; i++) {
            System.out.println(
                    "Node " + i + " -> " + distance[i]);
        }
    }
}