
package com.routex;

import java.util.*;

public class RoadDijkstraTest {

    public static void main(String[] args) {

        Map<Long, List<RoadEdge>> graph = new HashMap<>();

        // Create graph vertices
        for (long id = 1; id <= 5; id++) {
            graph.put(id, new ArrayList<>());
        }

        // Add two-way roads
        addRoad(graph, 1, 2, 2.0);
        addRoad(graph, 1, 3, 5.0);
        addRoad(graph, 2, 3, 1.0);
        addRoad(graph, 2, 4, 4.0);
        addRoad(graph, 3, 4, 2.0);
        addRoad(graph, 4, 5, 3.0);

        RoadDijkstra dijkstra = new RoadDijkstra(graph);

        List<Long> path = dijkstra.findShortestPath(1, 5);

        System.out.println("Shortest path: " + path);

        System.out.println(
                "Total distance: "
                + dijkstra.getShortestDistance(5)
                + " km"
        );
    }

    private static void addRoad(
            Map<Long, List<RoadEdge>> graph,
            long from,
            long to,
            double distance) {

        graph.get(from).add(new RoadEdge(to, distance));
        graph.get(to).add(new RoadEdge(from, distance));
    }
}
