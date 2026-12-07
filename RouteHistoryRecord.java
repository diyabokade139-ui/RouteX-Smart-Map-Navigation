
package com.routex;

import java.sql.Timestamp;

public class RouteHistoryRecord {

    private final long id;
    private final double distance;
    private final double estimatedMinutes;
    private final int nodeCount;
    private final String routeNodes;
    private final Timestamp createdAt;

    public RouteHistoryRecord(
            long id,
            double distance,
            double estimatedMinutes,
            int nodeCount,
            String routeNodes,
            Timestamp createdAt) {

        this.id = id;
        this.distance = distance;
        this.estimatedMinutes = estimatedMinutes;
        this.nodeCount = nodeCount;
        this.routeNodes = routeNodes;
        this.createdAt = createdAt;
    }

    public long getId() {
        return id;
    }

    public double getDistance() {
        return distance;
    }

    public double getEstimatedMinutes() {
        return estimatedMinutes;
    }

    public int getNodeCount() {
        return nodeCount;
    }

    public String getRouteNodes() {
        return routeNodes;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }
}
