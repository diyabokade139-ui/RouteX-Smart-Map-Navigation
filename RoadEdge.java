
package com.routex;

public class RoadEdge {

    private final long destination;
    private final double distance;

    public RoadEdge(long destination, double distance) {
        this.destination = destination;
        this.distance = distance;
    }

    public long getDestination() {
        return destination;
    }

    public double getDistance() {
        return distance;
    }

    @Override
    public String toString() {
        return "RoadEdge{" +
                "destination=" + destination +
                ", distance=" + distance +
                " km}";
    }
}
