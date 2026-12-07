
package com.routex;

import java.util.*;

public class Graph {

    private final Map<String, List<Edge>> adjacencyList =
            new HashMap<>();

    public void addLocation(String location) {
        adjacencyList.putIfAbsent(location, new ArrayList<>());
    }

    public void addRoad(String source, String destination,
                        double distance) {

        addLocation(source);
        addLocation(destination);

        adjacencyList.get(source)
                .add(new Edge(destination, distance));

        adjacencyList.get(destination)
                .add(new Edge(source, distance));
    }

    public Map<String, List<Edge>> getAdjacencyList() {
        return Collections.unmodifiableMap(adjacencyList);
    }

    public void displayGraph() {

        System.out.println("\n===== ROUTEX ROAD NETWORK =====");

        for (String location : adjacencyList.keySet()) {

            System.out.print(location + " -> ");

            for (Edge edge : adjacencyList.get(location)) {
                System.out.print(edge + " | ");
            }

            System.out.println();
        }
    }
}
