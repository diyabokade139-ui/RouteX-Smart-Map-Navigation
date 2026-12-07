
package com.routex;

import java.util.*;

public class RouteXSmokeTest {

    public static void main(String[] args) {

        Map<Long, RoadNode> nodes = new HashMap<>();
        Map<Long, List<RoadEdge>> graph = new HashMap<>();

        nodes.put(1L, new RoadNode(1, 21.1458, 79.0882));
        nodes.put(2L, new RoadNode(2, 21.1500, 79.0900));
        nodes.put(3L, new RoadNode(3, 21.1470, 79.0950));
        nodes.put(4L, new RoadNode(4, 21.1550, 79.0960));

        addEdge(graph, 1, 2, 2.0);
        addEdge(graph, 2, 1, 2.0);

        addEdge(graph, 2, 4, 2.0);
        addEdge(graph, 4, 2, 2.0);

        addEdge(graph, 1, 3, 2.0);
        addEdge(graph, 3, 1, 2.0);

        addEdge(graph, 3, 4, 3.0);
        addEdge(graph, 4, 3, 3.0);

        addEdge(graph, 2, 3, 1.0);
        addEdge(graph, 3, 2, 1.0);

        RoadDijkstra dijkstra = new RoadDijkstra(graph);

        List<Long> shortestPath =
                dijkstra.findShortestPath(1L, 4L);

        double shortestDistance =
                dijkstra.getShortestDistance(4L);

        if (!shortestPath.equals(
                Arrays.asList(1L, 2L, 4L))) {
            throw new AssertionError(
                    "Unexpected shortest path: " + shortestPath);
        }

        if (Math.abs(shortestDistance - 4.0) > 0.0001) {
            throw new AssertionError(
                    "Unexpected distance: " + shortestDistance);
        }

        RouteAlternativeFinder finder =
                new RouteAlternativeFinder();

        List<RouteAlternativeFinder.AlternativeRoute> alternatives =
                finder.findAlternatives(graph, shortestPath, 3);

        TurnInstructionGenerator generator =
                new TurnInstructionGenerator();

        List<String> instructions =
                generator.generate(shortestPath, nodes);

        System.out.println("Shortest path: " + shortestPath);
        System.out.println("Distance: " + shortestDistance + " km");

        System.out.println("\nAlternative routes:");

        for (var alternative : alternatives) {
            System.out.println(
                    alternative.getPath()
                    + " | "
                    + alternative.getDistance()
                    + " km"
            );
        }

        System.out.println("\nInstructions:");

        for (String instruction : instructions) {
            System.out.println(instruction);
        }

        System.out.println("\nAll RouteX smoke tests passed.");
    }

    private static void addEdge(
            Map<Long, List<RoadEdge>> graph,
            long from,
            long to,
            double distance) {

        graph.computeIfAbsent(
                from, key -> new ArrayList<>()
        ).add(new RoadEdge(to, distance));
    }
}
