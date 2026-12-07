
package com.routex;

import java.util.*;

public class Dijkstra {

    private static class Node implements Comparable<Node> {
        String location;
        double distance;

        Node(String location, double distance) {
            this.location = location;
            this.distance = distance;
        }

        @Override
        public int compareTo(Node other) {
            return Double.compare(this.distance, other.distance);
        }
    }

    public static void findShortestPath(
            Graph graph, String source, String destination) {

        Map<String, List<Edge>> adjacencyList =
                graph.getAdjacencyList();

        if (!adjacencyList.containsKey(source)
                || !adjacencyList.containsKey(destination)) {
            System.out.println("Invalid source or destination!");
            return;
        }

        Map<String, Double> distances = new HashMap<>();
        Map<String, String> previous = new HashMap<>();

        PriorityQueue<Node> pq = new PriorityQueue<>();

        // Initialize all distances
        for (String location : adjacencyList.keySet()) {
            distances.put(location, Double.POSITIVE_INFINITY);
        }

        distances.put(source, 0.0);
        pq.offer(new Node(source, 0.0));

        // Dijkstra's algorithm
        while (!pq.isEmpty()) {

            Node current = pq.poll();

            if (current.distance >
                    distances.get(current.location)) {
                continue;
            }

            if (current.location.equals(destination)) {
                break;
            }

            for (Edge edge :
                    adjacencyList.get(current.location)) {

                String neighbour = edge.getDestination();

                double newDistance =
                        distances.get(current.location)
                        + edge.getDistance();

                if (newDistance < distances.get(neighbour)) {

                    distances.put(neighbour, newDistance);

                    previous.put(neighbour, current.location);

                    pq.offer(new Node(neighbour, newDistance));
                }
            }
        }

        // Check whether destination is reachable
        if (distances.get(destination) ==
                Double.POSITIVE_INFINITY) {

            System.out.println("No route found!");
            return;
        }

        // Reconstruct shortest path
        List<String> path = new ArrayList<>();

        String current = destination;

        while (current != null) {
            path.add(current);
            current = previous.get(current);
        }

        Collections.reverse(path);

        // Display result
        System.out.println("\n===== ROUTEX SHORTEST ROUTE =====");

        System.out.println("Source: " + source);
        System.out.println("Destination: " + destination);

        System.out.println("\nShortest Path:");

        for (int i = 0; i < path.size(); i++) {

            System.out.print(path.get(i));

            if (i < path.size() - 1) {
                System.out.print(" -> ");
            }
        }

        System.out.printf(
                "\n\nTotal Distance: %.2f km%n",
                distances.get(destination));
    }
}
