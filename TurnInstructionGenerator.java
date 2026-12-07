
package com.routex;

import java.util.*;

public class TurnInstructionGenerator {

    public List<String> generate(
            List<Long> path,
            Map<Long, RoadNode> nodes) {

        List<String> instructions = new ArrayList<>();

        if (path == null || path.isEmpty()) {
            return instructions;
        }

        instructions.add("Start your journey.");

        if (path.size() == 1) {
            instructions.add("You have arrived.");
            return instructions;
        }

        for (int i = 1; i < path.size() - 1; i++) {

            RoadNode previous = nodes.get(path.get(i - 1));
            RoadNode current = nodes.get(path.get(i));
            RoadNode next = nodes.get(path.get(i + 1));

            if (previous == null || current == null || next == null) {
                continue;
            }

            double first = bearing(previous, current);
            double second = bearing(current, next);

            double difference = (second - first + 360) % 360;

            if (difference > 180) {
                difference -= 360;
            }

            String instruction;

            if (Math.abs(difference) < 25) {
                instruction = "Continue straight.";
            } else if (difference < -135) {
                instruction = "Make a U-turn.";
            } else if (difference < -25) {
                instruction = difference < -100
                        ? "Turn left."
                        : "Bear left.";
            } else if (difference > 135) {
                instruction = "Make a U-turn.";
            } else {
                instruction = difference > 100
                        ? "Turn right."
                        : "Bear right.";
            }

            instructions.add(instruction);
        }

        instructions.add("You have arrived at your destination.");

        return instructions;
    }

    private double bearing(RoadNode a, RoadNode b) {

        double lat1 = Math.toRadians(a.getLatitude());
        double lat2 = Math.toRadians(b.getLatitude());

        double deltaLon = Math.toRadians(
                b.getLongitude() - a.getLongitude());

        double y = Math.sin(deltaLon) * Math.cos(lat2);

        double x = Math.cos(lat1) * Math.sin(lat2)
                - Math.sin(lat1) * Math.cos(lat2)
                * Math.cos(deltaLon);

        return (Math.toDegrees(Math.atan2(y, x)) + 360) % 360;
    }
}
