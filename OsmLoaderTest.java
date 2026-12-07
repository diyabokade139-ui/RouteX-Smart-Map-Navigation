
package com.routex;

public class OsmLoaderTest {

    public static void main(String[] args) {

        try {
            OverpassService service = new OverpassService();

            String json = service.fetchRoadData(
                    21.1458,
                    79.0882,
                    1000
            );

            OsmRoadNetworkLoader loader =
                    new OsmRoadNetworkLoader();

            loader.loadFromJson(json);

            loader.printNetwork(10);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
