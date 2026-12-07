

package com.routex;

import org.openstreetmap.gui.jmapviewer.Coordinate;
import org.openstreetmap.gui.jmapviewer.JMapViewer;
import org.openstreetmap.gui.jmapviewer.MapMarkerDot;
import org.openstreetmap.gui.jmapviewer.MapPolygonImpl;
import org.openstreetmap.gui.jmapviewer.interfaces.ICoordinate;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.geom.Path2D;
import java.util.ArrayList;
import java.util.List;

public class RouteMapPanel extends javax.swing.JPanel {

    private final JMapViewer mapViewer;

    public RouteMapPanel() {
        setLayout(new java.awt.BorderLayout());

        mapViewer = new JMapViewer();
        mapViewer.setZoomControlsVisible(true);
        mapViewer.setScrollWrapEnabled(false);

        add(mapViewer, java.awt.BorderLayout.CENTER);
    }

    public void displayRoute(RouteCalculator.RouteResult result) {

        mapViewer.removeAllMapPolygons();
        mapViewer.removeAllMapMarkers();

        List<Coordinate> coordinates = new ArrayList<>();

        for (Long nodeId : result.getPath()) {

            RoadNode node = result.getNodes().get(nodeId);

            if (node != null) {
                coordinates.add(
                    new Coordinate(
                        node.getLatitude(),
                        node.getLongitude()
                    )
                );
            }
        }

        if (coordinates.isEmpty()) {
            throw new IllegalArgumentException(
                "The route contains no map coordinates."
            );
        }

        // Draw route when at least two coordinates exist.
        if (coordinates.size() >= 2) {

            RoutePolyline routeLine =
                new RoutePolyline(coordinates);

            routeLine.setColor(new Color(0, 115, 255));
            routeLine.setBackColor(null);
            routeLine.setStroke(
                new BasicStroke(
                    5.0f,
                    BasicStroke.CAP_ROUND,
                    BasicStroke.JOIN_ROUND
                )
            );

            mapViewer.addMapPolygon(routeLine);
        }

        // Green source marker
        mapViewer.addMapMarker(
            new MapMarkerDot(
                new Color(0, 180, 90),
                result.getSource().getLatitude(),
                result.getSource().getLongitude()
            )
        );

        // Red destination marker
        mapViewer.addMapMarker(
            new MapMarkerDot(
                new Color(235, 65, 65),
                result.getDestination().getLatitude(),
                result.getDestination().getLongitude()
            )
        );

        // Fit route and markers inside the visible map.
        mapViewer.setDisplayToFitMapElements(
            true, false, true
        );

        mapViewer.repaint();
    }

    public void clearRoute() {
        mapViewer.removeAllMapPolygons();
        mapViewer.removeAllMapMarkers();
        mapViewer.repaint();
    }

    public JMapViewer getMapViewer() {
        return mapViewer;
    }

    // Custom open polyline: does not connect the last point
    // back to the first point.
    private static class RoutePolyline extends MapPolygonImpl {

        public RoutePolyline(List<Coordinate> points) {
            super(points);
        }

        @Override
        public void paint(Graphics graphics, List<Point> points) {

            if (points == null || points.size() < 2) {
                return;
            }

            Graphics2D g2 = (Graphics2D) graphics.create();

            try {
                Path2D path = new Path2D.Double();

                Point first = points.get(0);
                path.moveTo(first.x, first.y);

                for (int i = 1; i < points.size(); i++) {
                    Point point = points.get(i);
                    path.lineTo(point.x, point.y);
                }

                g2.setColor(getColor());
                g2.setStroke(getStroke());
                g2.draw(path);

            } finally {
                g2.dispose();
            }
        }
    }
}
