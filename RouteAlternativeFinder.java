
package com.routex;

import java.util.*;

public class RouteAlternativeFinder {

    public static class AlternativeRoute {
        private final List<Long> path;
        private final double distance;

        public AlternativeRoute(List<Long> path, double distance) {
            this.path = new ArrayList<>(path);
            this.distance = distance;
        }

        public List<Long> getPath() {
            return Collections.unmodifiableList(path);
        }

        public double getDistance() {
            return distance;
        }
    }

    private static class State implements Comparable<State> {
        long node;
        double distance;

        State(long node, double distance) {
            this.node = node;
            this.distance = distance;
        }

        @Override
        public int compareTo(State other) {
            return Double.compare(distance, other.distance);
        }
    }

    private static class EdgeKey {
        long from;
        long to;

        EdgeKey(long from, long to) {
            this.from = from;
            this.to = to;
        }

        @Override
        public boolean equals(Object obj) {
            if (!(obj instanceof EdgeKey)) return false;
            EdgeKey other = (EdgeKey) obj;
            return from == other.from && to == other.to;
        }

        @Override
        public int hashCode() {
            return Objects.hash(from, to);
        }
    }

    public List<AlternativeRoute> findAlternatives(
            Map<Long, List<RoadEdge>> graph,
            List<Long> primaryPath,
            int maximumAlternatives) {

        List<AlternativeRoute> results = new ArrayList<>();

        if (graph == null || primaryPath == null
                || primaryPath.size() < 2
                || maximumAlternatives <= 0) {
            return results;
        }

        Set<String> uniquePaths = new HashSet<>();

        for (int i = 0; i < primaryPath.size() - 1; i++) {

            long from = primaryPath.get(i);
            long to = primaryPath.get(i + 1);

            Set<EdgeKey> blocked = new HashSet<>();
            blocked.add(new EdgeKey(from, to));

            List<Long> alternative =
                    findPath(graph, primaryPath.get(0),
                            primaryPath.get(primaryPath.size() - 1),
                            blocked);

            if (alternative.isEmpty()) continue;

            String key = alternative.toString();

            if (key.equals(primaryPath.toString())
                    || !uniquePaths.add(key)) {
                continue;
            }

            double distance = calculateDistance(graph, alternative);

            if (Double.isFinite(distance)) {
                results.add(new AlternativeRoute(alternative, distance));
            }
        }

        results.sort(Comparator.comparingDouble(
                AlternativeRoute::getDistance));

        if (results.size() > maximumAlternatives) {
            return new ArrayList<>(
                    results.subList(0, maximumAlternatives));
        }

        return results;
    }

    private List<Long> findPath(
            Map<Long, List<RoadEdge>> graph,
            long source,
            long destination,
            Set<EdgeKey> blocked) {

        PriorityQueue<State> queue = new PriorityQueue<>();
        Map<Long, Double> distances = new HashMap<>();
        Map<Long, Long> previous = new HashMap<>();

        distances.put(source, 0.0);
        queue.add(new State(source, 0.0));

        while (!queue.isEmpty()) {

            State current = queue.poll();

            if (current.distance >
                    distances.getOrDefault(current.node,
                            Double.POSITIVE_INFINITY)) {
                continue;
            }

            if (current.node == destination) break;

            for (RoadEdge edge :
                    graph.getOrDefault(current.node,
                            Collections.emptyList())) {

                long next = edge.getDestination();

                if (blocked.contains(
                        new EdgeKey(current.node, next))) {
                    continue;
                }

                double newDistance =
                        current.distance + edge.getDistance();

                if (newDistance <
                        distances.getOrDefault(next,
                                Double.POSITIVE_INFINITY)) {

                    distances.put(next, newDistance);
                    previous.put(next, current.node);

                    queue.add(new State(next, newDistance));
                }
            }
        }

        if (!distances.containsKey(destination)) {
            return Collections.emptyList();
        }

        LinkedList<Long> path = new LinkedList<>();
        long current = destination;

        path.addFirst(current);

        while (current != source) {
            Long parent = previous.get(current);

            if (parent == null) {
                return Collections.emptyList();
            }

            current = parent;
            path.addFirst(current);
        }

        return path;
    }

    private double calculateDistance(
            Map<Long, List<RoadEdge>> graph,
            List<Long> path) {

        double total = 0;

        for (int i = 0; i < path.size() - 1; i++) {

            long from = path.get(i);
            long to = path.get(i + 1);

            double edgeDistance = Double.POSITIVE_INFINITY;

            for (RoadEdge edge :
                    graph.getOrDefault(from,
                            Collections.emptyList())) {

                if (edge.getDestination() == to) {
                    edgeDistance = edge.getDistance();
                    break;
                }
            }

            if (!Double.isFinite(edgeDistance)) {
                return Double.POSITIVE_INFINITY;
            }

            total += edgeDistance;
        }

        return total;
    }
}
