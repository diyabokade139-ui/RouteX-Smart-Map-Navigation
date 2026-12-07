

package com.routex;

public class GraphTest {

    public static void main(String[] args) {

        Graph graph = new Graph();

        // Create sample road network
        graph.addRoad("Nagpur Railway Station",
                "Sitabuldi", 2.5);

        graph.addRoad("Sitabuldi",
                "Dharampeth", 3.0);

        graph.addRoad("Sitabuldi",
                "Ramdaspeth", 2.0);

        graph.addRoad("Ramdaspeth",
                "Dharampeth", 1.5);

        graph.addRoad("Dharampeth",
                "Futala Lake", 4.0);

        graph.addRoad("Ramdaspeth",
                "Futala Lake", 6.0);

        // Display graph
        graph.displayGraph();

        // Find shortest path
        Dijkstra.findShortestPath(
                graph,
                "Nagpur Railway Station",
                "Futala Lake"
        );
    }
}
