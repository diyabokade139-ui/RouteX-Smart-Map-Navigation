
package com.routex;

import java.util.List;

public class RouteCalculatorTest {

    public static void main(String[] args) {

        try {
            RouteCalculator calculator = new RouteCalculator();

            // Example coordinates around Nagpur
            double sourceLatitude = 21.1458;
            double sourceLongitude = 79.0882;

            double destinationLatitude = 21.1530;
            double destinationLongitude = 79.0900;

            System.out.println("================================");
            System.out.println("       ROUTEX NAVIGATION");
            System.out.println("================================");

            RouteCalculator.RouteResult result =
                    calculator.calculateRoute(
                            sourceLatitude,
                            sourceLongitude,
                            destinationLatitude,
                            destinationLongitude,
                            3000
                    );

            System.out.println("\n========== ROUTE RESULT ==========");

            System.out.println(
                    "Source Node: " + result.getSource().getId()
            );

            System.out.println(
                    "Destination Node: "
                    + result.getDestination().getId()
            );

            System.out.println(
                    "Total Distance: "
                    + String.format("%.3f km", result.getDistance())
            );

            System.out.println("\nRoute Node Sequence:");

            List<Long> path = result.getPath();

            for (int i = 0; i < path.size(); i++) {

                long nodeId = path.get(i);

                RoadNode node = result.getNodes().get(nodeId);

                System.out.println(
                        (i + 1) + ". Node " + nodeId
                        + " | Latitude: " + node.getLatitude()
                        + " | Longitude: " + node.getLongitude()
                );
            }

            System.out.println("\nTotal road nodes in route: " + path.size());

            System.out.println("\nRoute calculation completed!");

        } catch (Exception e) {

            System.out.println("Route calculation failed!");
            System.out.println("Reason: " + e.getMessage());

            e.printStackTrace();
        }
    }
}
