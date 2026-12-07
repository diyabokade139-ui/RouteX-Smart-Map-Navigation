
package com.routex;

import java.util.*;

public class RoadDijkstra {

    private final Map<Long, List<RoadEdge>> graph;

    private Map<Long, Double> distances;
    private Map<Long, Long> previous;

    public RoadDijkstra(Map<Long, List<RoadEdge>> graph) {
        this.graph = graph;
    }

    // Stores a node and its current shortest distance
    private static class NodeDistance
            implements Comparable<NodeDistance> {

        long nodeId;
        double distance;

        NodeDistance(long nodeId, double distance) {
            this.nodeId = nodeId;
            this.distance = distance;
        }

        @Override
        public int compareTo(NodeDistance other) {
            return Double.compare(this.distance, other.distance);
        }
    }

    // Find shortest path between two OSM node IDs
    public List<Long> findShortestPath(
            long source,
            long destination) {

        if (!graph.containsKey(source)
                || !graph.containsKey(destination)) {
            throw new IllegalArgumentException(
                    "Source or destination node does not exist."
            );
        }

        distances = new HashMap<>();
        previous = new HashMap<>();

        PriorityQueue<NodeDistance> queue =
                new PriorityQueue<>();

        // Initialize distances
        for (Long node : graph.keySet()) {
            distances.put(node, Double.POSITIVE_INFINITY);
        }

        distances.put(source, 0.0);

        queue.add(new NodeDistance(source, 0.0));

        // Dijkstra's algorithm
        while (!queue.isEmpty()) {

            NodeDistance current = queue.poll();

            long currentId = current.nodeId;

            // Ignore outdated queue entries
            if (current.distance > distances.get(currentId)) {
                continue;
            }

            // Destination reached
            if (currentId == destination) {
                break;
            }

            for (RoadEdge edge : graph.get(currentId)) {

                long neighbor = edge.getDestination();
                double newDistance =
                        current.distance + edge.getDistance();

                if (newDistance < distances.getOrDefault(
                        neighbor, Double.POSITIVE_INFINITY)) {

                    distances.put(neighbor, newDistance);

                    previous.put(neighbor, currentId);

                    queue.add(
                            new NodeDistance(neighbor, newDistance)
                    );
                }
            }
        }

        // No route found
        if (Double.isInfinite(distances.get(destination))) {
            return Collections.emptyList();
        }

        // Reconstruct shortest path
        List<Long> path = new ArrayList<>();

        Long current = destination;

        while (current != null) {
            path.add(current);
            current = previous.get(current);
        }

        Collections.reverse(path);

        return path;
    }

    // Return shortest distance in kilometers
    public double getShortestDistance(long destination) {

        if (distances == null) {
            throw new IllegalStateException(
                    "Run findShortestPath() first."
            );
        }

        return distances.getOrDefault(
                destination,
                Double.POSITIVE_INFINITY
        );
    }
}
