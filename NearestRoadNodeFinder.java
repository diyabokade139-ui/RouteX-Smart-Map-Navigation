
package com.routex;

import java.util.Map;

public class NearestRoadNodeFinder {

    private static final double EARTH_RADIUS = 6371.0;

    private final Map<Long, RoadNode> nodes;

    public NearestRoadNodeFinder(Map<Long, RoadNode> nodes) {
        this.nodes = nodes;
    }

    // Find the closest OSM road node to given coordinates
    public RoadNode findNearestNode(
            double latitude,
            double longitude) {

        if (latitude < -90 || latitude > 90
                || longitude < -180 || longitude > 180) {
            throw new IllegalArgumentException(
                    "Invalid latitude or longitude."
            );
        }

        RoadNode nearestNode = null;
        double minimumDistance = Double.MAX_VALUE;

        for (RoadNode node : nodes.values()) {

            double distance = calculateDistance(
                    latitude,
                    longitude,
                    node.getLatitude(),
                    node.getLongitude()
            );

            if (distance < minimumDistance) {
                minimumDistance = distance;
                nearestNode = node;
            }
        }

        return nearestNode;
    }

    // Calculate straight-line distance using Haversine
    public double calculateDistance(
            double lat1,
            double lon1,
            double lat2,
            double lon2) {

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

    public double getDistanceToNode(
            double latitude,
            double longitude,
            RoadNode node) {

        if (node == null) {
            return Double.POSITIVE_INFINITY;
        }

        return calculateDistance(
                latitude,
                longitude,
                node.getLatitude(),
                node.getLongitude()
        );
    }
}
