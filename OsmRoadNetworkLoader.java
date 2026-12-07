


package com.routex;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class OsmRoadNetworkLoader {

    private final ObjectMapper mapper = new ObjectMapper();

    // Stores geographic nodes using OSM IDs
    private final Map<Long, RoadNode> nodes = new HashMap<>();

    // Stores road connections using an adjacency list
    private final Map<Long, List<RoadEdge>> adjacencyList =
            new HashMap<>();

    // ==========================================
    // LOAD OPENSTREETMAP JSON
    // ==========================================

    public void loadFromJson(String json) throws Exception {

        nodes.clear();
        adjacencyList.clear();

        JsonNode root = mapper.readTree(json);
        JsonNode elements = root.path("elements");

        if (!elements.isArray()) {
            throw new IllegalArgumentException(
                    "Invalid OpenStreetMap JSON: elements array missing"
            );
        }

        // STEP 1: Extract all geographic nodes
        for (JsonNode element : elements) {

            if (!"node".equals(element.path("type").asText())) {
                continue;
            }

            long id = element.path("id").asLong();
            double latitude = element.path("lat").asDouble();
            double longitude = element.path("lon").asDouble();

            RoadNode node = new RoadNode(
                    id,
                    latitude,
                    longitude
            );

            nodes.put(id, node);

            adjacencyList.put(id, new ArrayList<>());
        }

        // STEP 2: Extract roads and create graph edges
        for (JsonNode element : elements) {

            if (!"way".equals(element.path("type").asText())) {
                continue;
            }

            JsonNode tags = element.path("tags");

            // Check whether this element represents a road
            String highway = tags.path("highway").asText("");

            if (highway.isEmpty()) {
                continue;
            }

            int direction = getDirection(tags);

            JsonNode roadNodes = element.path("nodes");

            // Connect consecutive nodes in each road
            for (int i = 0; i < roadNodes.size() - 1; i++) {

                long fromId = roadNodes.get(i).asLong();
                long toId = roadNodes.get(i + 1).asLong();

                RoadNode from = nodes.get(fromId);
                RoadNode to = nodes.get(toId);

                // Skip connections with missing coordinates
                if (from == null || to == null) {
                    continue;
                }

                // Calculate distance between road nodes
                double distance = calculateDistance(
                        from.getLatitude(),
                        from.getLongitude(),
                        to.getLatitude(),
                        to.getLongitude()
                );

                // Reverse-only road
                if (direction == -1) {

                    adjacencyList.get(toId).add(
                            new RoadEdge(fromId, distance)
                    );

                } else {

                    // Forward direction
                    adjacencyList.get(fromId).add(
                            new RoadEdge(toId, distance)
                    );

                    // Two-way road
                    if (direction == 0) {

                        adjacencyList.get(toId).add(
                                new RoadEdge(fromId, distance)
                        );
                    }
                }
            }
        }

        System.out.println("\n========== ROUTEX ROAD NETWORK ==========");
        System.out.println("Road nodes loaded: " + nodes.size());
        System.out.println("Graph vertices: " + adjacencyList.size());
        System.out.println("Graph connections: " + getEdgeCount());
        System.out.println("Road network successfully created!");
        System.out.println("==========================================\n");
    }

    // ==========================================
    // ONE-WAY ROAD DETECTION
    // ==========================================

    // 0 = two-way
    // 1 = forward-only
    // -1 = reverse-only

    private int getDirection(JsonNode tags) {

        String value = tags.path("oneway").asText("no");

        if ("-1".equals(value)) {
            return -1;
        }

        if ("yes".equalsIgnoreCase(value)
                || "1".equals(value)
                || "true".equalsIgnoreCase(value)) {
            return 1;
        }

        return 0;
    }

    // ==========================================
    // HAVERSINE DISTANCE CALCULATION
    // ==========================================

    private double calculateDistance(
            double lat1,
            double lon1,
            double lat2,
            double lon2) {

        final double EARTH_RADIUS = 6371.0;

        double latDifference =
                Math.toRadians(lat2 - lat1);

        double lonDifference =
                Math.toRadians(lon2 - lon1);

        double a =
                Math.pow(Math.sin(latDifference / 2), 2)
                + Math.cos(Math.toRadians(lat1))
                * Math.cos(Math.toRadians(lat2))
                * Math.pow(Math.sin(lonDifference / 2), 2);

        double c = 2 * Math.atan2(
                Math.sqrt(a),
                Math.sqrt(1 - a)
        );

        return EARTH_RADIUS * c;
    }

    // ==========================================
    // GETTERS
    // ==========================================

    public Map<Long, RoadNode> getNodes() {

        return Collections.unmodifiableMap(nodes);
    }

    public Map<Long, List<RoadEdge>> getAdjacencyList() {

        Map<Long, List<RoadEdge>> result = new HashMap<>();

        for (Map.Entry<Long, List<RoadEdge>> entry
                : adjacencyList.entrySet()) {

            result.put(
                    entry.getKey(),
                    Collections.unmodifiableList(entry.getValue())
            );
        }

        return Collections.unmodifiableMap(result);
    }

    public int getNodeCount() {
        return nodes.size();
    }

    public int getEdgeCount() {

        int count = 0;

        for (List<RoadEdge> edges : adjacencyList.values()) {
            count += edges.size();
        }

        return count;
    }

    // ==========================================
    // DISPLAY GRAPH CONNECTIONS
    // ==========================================

    public void printNetwork(int limit) {

        int count = 0;

        for (Map.Entry<Long, List<RoadEdge>> entry
                : adjacencyList.entrySet()) {

            System.out.println(
                    "Node " + entry.getKey()
                    + " -> " + entry.getValue()
            );

            count++;

            if (count >= limit) {
                break;
            }
        }
    }
}

