
package com.routex;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RouteHistoryRepository {

    private final String url;
    private final String username;
    private final String password;

    public RouteHistoryRepository() {
        this.url = System.getenv().getOrDefault(
                "ROUTEX_DB_URL",
                "jdbc:mysql://localhost:3306/routex_db"
        );

        this.username = System.getenv().getOrDefault(
                "ROUTEX_DB_USER", "root"
        );

        this.password = System.getenv().getOrDefault(
                "ROUTEX_DB_PASSWORD", ""
        );
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, username, password);
    }

    public void createTable() throws SQLException {

        String sql = """
            CREATE TABLE IF NOT EXISTS route_history (
                id BIGINT AUTO_INCREMENT PRIMARY KEY,
                source_latitude DOUBLE NOT NULL,
                source_longitude DOUBLE NOT NULL,
                destination_latitude DOUBLE NOT NULL,
                destination_longitude DOUBLE NOT NULL,
                distance_km DOUBLE NOT NULL,
                estimated_minutes DOUBLE NOT NULL,
                node_count INT NOT NULL,
                route_nodes TEXT,
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            )
            """;

        try (Connection connection = getConnection();
             Statement statement = connection.createStatement()) {

            statement.executeUpdate(sql);
        }
    }

    public void saveRoute(
            double sourceLat,
            double sourceLon,
            double destinationLat,
            double destinationLon,
            double distance,
            double estimatedMinutes,
            int nodeCount,
            List<Long> routeNodes) throws SQLException {

        String sql = """
            INSERT INTO route_history
            (source_latitude, source_longitude,
             destination_latitude, destination_longitude,
             distance_km, estimated_minutes,
             node_count, route_nodes)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            """;

        String nodes = routeNodes == null
                ? ""
                : routeNodes.toString();

        try (Connection connection = getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setDouble(1, sourceLat);
            statement.setDouble(2, sourceLon);
            statement.setDouble(3, destinationLat);
            statement.setDouble(4, destinationLon);
            statement.setDouble(5, distance);
            statement.setDouble(6, estimatedMinutes);
            statement.setInt(7, nodeCount);
            statement.setString(8, nodes);

            statement.executeUpdate();
        }
    }

    public List<RouteHistoryRecord> getRecentRoutes()
            throws SQLException {

        List<RouteHistoryRecord> records = new ArrayList<>();

        String sql = """
            SELECT id, distance_km, estimated_minutes,
                   node_count, route_nodes, created_at
            FROM route_history
            ORDER BY created_at DESC
            LIMIT 100
            """;

        try (Connection connection = getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {

                records.add(new RouteHistoryRecord(
                        result.getLong("id"),
                        result.getDouble("distance_km"),
                        result.getDouble("estimated_minutes"),
                        result.getInt("node_count"),
                        result.getString("route_nodes"),
                        result.getTimestamp("created_at")
                ));
            }
        }

        return records;
    }

    public void deleteRoute(long id) throws SQLException {

        String sql = "DELETE FROM route_history WHERE id = ?";

        try (Connection connection = getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setLong(1, id);
            statement.executeUpdate();
        }
    }
}
