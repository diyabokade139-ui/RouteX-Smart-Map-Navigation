
package com.routex;

public class NearestRoadNodeTest {

    public static void main(String[] args) {

        try {
            // 1. Download OpenStreetMap data
            OverpassService service = new OverpassService();

            String json = service.fetchRoadData(
                    21.1458,
                    79.0882,
                    1000
            );

            // 2. Build road network
            OsmRoadNetworkLoader loader =
                    new OsmRoadNetworkLoader();

            loader.loadFromJson(json);

            // 3. Create nearest-node finder
            NearestRoadNodeFinder finder =
                    new NearestRoadNodeFinder(
                            loader.getNodes()
                    );

            // 4. Example source coordinates
            double sourceLat = 21.1458;
            double sourceLon = 79.0882;

            // 5. Example destination coordinates
            double destinationLat = 21.1530;
            double destinationLon = 79.0900;

            RoadNode source = finder.findNearestNode(
                    sourceLat,
                    sourceLon
            );

            RoadNode destination = finder.findNearestNode(
                    destinationLat,
                    destinationLon
            );

            // 6. Display results
            if (source == null || destination == null) {
                System.out.println("No road nodes found.");
                return;
            }

            System.out.println("\n===== NEAREST ROAD NODES =====");

            System.out.println("Source node: " + source);
            System.out.println(
                    "Source distance: "
                    + finder.getDistanceToNode(
                            sourceLat, sourceLon, source
                    ) + " km"
            );

            System.out.println("\nDestination node: " + destination);
            System.out.println(
                    "Destination distance: "
                    + finder.getDistanceToNode(
                            destinationLat,
                            destinationLon,
                            destination
                    ) + " km"
            );

        } catch (Exception e) {
            System.out.println("Navigation test failed:");
            e.printStackTrace();
        }
    }
}
