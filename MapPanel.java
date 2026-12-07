
package com.routex;

import javax.swing.*;
import java.awt.*;

import org.openstreetmap.gui.jmapviewer.JMapViewer;
import org.openstreetmap.gui.jmapviewer.Coordinate;
import org.openstreetmap.gui.jmapviewer.MapMarkerDot;

public class MapPanel extends JPanel {

    private JMapViewer map;

    public MapPanel() {

        setLayout(new BorderLayout());

        map = new JMapViewer();

        // Set initial map position: Nagpur
        Coordinate center =
                new Coordinate(21.1458, 79.0882);

        // Zoom level
        map.setDisplayPosition(center, 12);

        // Add sample locations
        addMarker("Zero Mile Stone",
                21.1458, 79.0800);

        addMarker("Nagpur Railway Station",
                21.1500, 79.0800);

        addMarker("Deekshabhoomi",
                21.1245, 79.0510);

        addMarker("Sitabuldi",
                21.1450, 79.0830);

        add(map, BorderLayout.CENTER);
    }

    public void addMarker(String name,
                          double latitude,
                          double longitude) {

        Coordinate coordinate =
                new Coordinate(latitude, longitude);

        MapMarkerDot marker =
                new MapMarkerDot(name, coordinate);

        map.addMapMarker(marker);
    }

    public void resetMap() {

        map.setDisplayPosition(
                new Coordinate(21.1458, 79.0882),
                12
        );
    }
}
