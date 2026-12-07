


package com.routex;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class RouteCalculator {

    private final OverpassService overpassService;
    private final OsmRoadNetworkLoader roadLoader;
    private final ObjectMapper mapper;

    public RouteCalculator() {
        overpassService = new OverpassService();
        roadLoader = new OsmRoadNetworkLoader();
        mapper = new ObjectMapper();
    }

    public RouteResult calculateRoute(
            double sourceLatitude,
            double sourceLongitude,
            double destinationLatitude,
            double destinationLongitude,
            int radius) throws Exception {

        validateCoordinates(sourceLatitude, sourceLongitude);
        validateCoordinates(destinationLatitude, destinationLongitude);

        if (radius <= 0) {
            throw new IllegalArgumentException("Radius must be positive.");
        }

        // Fetch road data around the source and destination.
        String sourceJson = overpassService.fetchRoadData(
                sourceLatitude,
                sourceLongitude,
                radius
        );

        String destinationJson = overpassService.fetchRoadData(
                destinationLatitude,
                destinationLongitude,
                radius
        );

        // Combine both Overpass responses.
        String combinedJson = combineJson(sourceJson, destinationJson);

        // Build the road graph.
        roadLoader.loadFromJson(combinedJson);

        Map<Long, RoadNode> nodes = roadLoader.getNodes();
        Map<Long, List<RoadEdge>> graph = roadLoader.getAdjacencyList();

        if (nodes.isEmpty() || graph.isEmpty()) {
            throw new IllegalStateException(
                    "No road network was loaded. Try different locations."
            );
        }

        // Find nearest road nodes.
        NearestRoadNodeFinder finder =
                new NearestRoadNodeFinder(nodes);

        RoadNode sourceNode = finder.findNearestNode(
                sourceLatitude,
                sourceLongitude
        );

        RoadNode destinationNode = finder.findNearestNode(
                destinationLatitude,
                destinationLongitude
        );

        if (sourceNode == null || destinationNode == null) {
            throw new IllegalStateException(
                    "Could not find nearby road nodes."
            );
        }

        // Calculate shortest route.
        RoadDijkstra dijkstra = new RoadDijkstra(graph);

        List<Long> path = dijkstra.findShortestPath(
                sourceNode.getId(),
                destinationNode.getId()
        );

        if (path == null || path.isEmpty()) {
            throw new IllegalStateException(
                    "No route found. The selected road nodes may not be connected."
            );
        }

        double distance = dijkstra.getShortestDistance(
                destinationNode.getId()
        );

        if (Double.isInfinite(distance) || Double.isNaN(distance)) {
            throw new IllegalStateException(
                    "Unable to calculate route distance."
            );
        }

        return new RouteResult(
                sourceNode,
                destinationNode,
                path,
                distance,
                nodes,
                graph
        );
    }

    private String combineJson(
            String firstJson,
            String secondJson) throws Exception {

        JsonNode firstRoot = mapper.readTree(firstJson);
        JsonNode secondRoot = mapper.readTree(secondJson);

        ArrayNode combinedElements = mapper.createArrayNode();

        Set<String> seenElements = new HashSet<>();

        appendElements(firstRoot, combinedElements, seenElements);
        appendElements(secondRoot, combinedElements, seenElements);

        ObjectNode combinedRoot = mapper.createObjectNode();
        combinedRoot.set("elements", combinedElements);

        return mapper.writeValueAsString(combinedRoot);
    }

    private void appendElements(
            JsonNode root,
            ArrayNode combinedElements,
            Set<String> seenElements) {

        JsonNode elements = root.path("elements");

        if (!elements.isArray()) {
            throw new IllegalArgumentException(
                    "Invalid Overpass response: elements array missing."
            );
        }

        for (JsonNode element : elements) {
            String type = element.path("type").asText();
            long id = element.path("id").asLong();

            String key = type + ":" + id;

            if (seenElements.add(key)) {
                combinedElements.add(element);
            }
        }
    }

    private void validateCoordinates(
            double latitude,
            double longitude) {

        if (!Double.isFinite(latitude)
                || !Double.isFinite(longitude)
                || latitude < -90
                || latitude > 90
                || longitude < -180
                || longitude > 180) {

            throw new IllegalArgumentException(
                    "Invalid latitude or longitude."
            );
        }
    }

    public static class RouteResult {

        private final RoadNode source;
        private final RoadNode destination;
        private final List<Long> path;
        private final double distance;
        private final Map<Long, RoadNode> nodes;
        private final Map<Long, List<RoadEdge>> graph;

        // Backward-compatible five-argument constructor.
        public RouteResult(
                RoadNode source,
                RoadNode destination,
                List<Long> path,
                double distance,
                Map<Long, RoadNode> nodes) {

            this(
                    source,
                    destination,
                    path,
                    distance,
                    nodes,
                    Collections.emptyMap()
            );
        }

        // Six-argument constructor.
        public RouteResult(
                RoadNode source,
                RoadNode destination,
                List<Long> path,
                double distance,
                Map<Long, RoadNode> nodes,
                Map<Long, List<RoadEdge>> graph) {

            this.source = source;
            this.destination = destination;

            this.path = path == null
                    ? new ArrayList<>()
                    : new ArrayList<>(path);

            this.distance = distance;

            this.nodes = nodes == null
                    ? new HashMap<>()
                    : new HashMap<>(nodes);

            this.graph = copyGraph(graph);
        }

        private static Map<Long, List<RoadEdge>> copyGraph(
                Map<Long, List<RoadEdge>> original) {

            Map<Long, List<RoadEdge>> copy = new HashMap<>();

            if (original != null) {
                for (Map.Entry<Long, List<RoadEdge>> entry
                        : original.entrySet()) {

                    copy.put(
                            entry.getKey(),
                            new ArrayList<>(entry.getValue())
                    );
                }
            }

            return copy;
        }

        public RoadNode getSource() {
            return source;
        }

        public RoadNode getDestination() {
            return destination;
        }

        public List<Long> getPath() {
            return Collections.unmodifiableList(path);
        }

        public double getDistance() {
            return distance;
        }

        public Map<Long, RoadNode> getNodes() {
            return Collections.unmodifiableMap(nodes);
        }

        public Map<Long, List<RoadEdge>> getGraph() {
            return Collections.unmodifiableMap(graph);
        }
    }
}
