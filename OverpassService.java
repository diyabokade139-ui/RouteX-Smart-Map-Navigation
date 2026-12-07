

package com.routex;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

public class OverpassService {

    private static final String API_URL =
        "https://ovp.dresel.systems/api-as/interpreter";

    private final HttpClient client;

    public OverpassService() {
        client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(25))
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();
    }

    public String fetchRoadData(
            double latitude,
            double longitude,
            int radiusMeters) throws Exception {

        if (!Double.isFinite(latitude)
                || !Double.isFinite(longitude)
                || latitude < -90 || latitude > 90
                || longitude < -180 || longitude > 180
                || radiusMeters <= 0) {

            throw new IllegalArgumentException(
                    "Invalid coordinates or radius."
            );
        }

        String query =
                "[out:json][timeout:25];"
                + "("
                + "way(around:" + radiusMeters + ","
                + latitude + "," + longitude + ")[highway];"
                + ");"
                + "out body;"
                + ">;"
                + "out skel qt;";

        String encodedQuery = URLEncoder.encode(
                query,
                StandardCharsets.UTF_8
        );

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(API_URL))
                .timeout(Duration.ofSeconds(60))
                .header(
                        "User-Agent",
                        "RouteX-Java-Navigation/1.0"
                )
                .header("Accept", "application/json")
                .header(
                        "Content-Type",
                        "application/x-www-form-urlencoded"
                )
                .POST(
                        HttpRequest.BodyPublishers.ofString(
                                "data=" + encodedQuery
                        )
                )
                .build();

        HttpResponse<String> response = client.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        String body = response.body();

        System.out.println("Overpass HTTP status: "
                + response.statusCode());

        if (response.statusCode() != 200) {
            throw new RuntimeException(
                    "Overpass API returned HTTP "
                    + response.statusCode()
                    + ". Response: "
                    + preview(body)
            );
        }

        if (body == null || body.trim().isEmpty()) {
            throw new RuntimeException(
                    "Overpass API returned an empty response."
            );
        }

        String trimmedBody = body.trim();

        if (!trimmedBody.startsWith("{")) {
            throw new RuntimeException(
                    "Overpass returned non-JSON content. "
                    + "Check the API response: "
                    + preview(trimmedBody)
            );
        }

        if (!trimmedBody.contains("\"elements\"")) {
            throw new RuntimeException(
                    "Overpass JSON response does not contain elements."
            );
        }

        System.out.println(
                "Overpass JSON received successfully."
        );

        return trimmedBody;
    }

    private String preview(String body) {

        if (body == null || body.isEmpty()) {
            return "(empty response)";
        }

        String clean = body.replaceAll("\\s+", " ");

        if (clean.length() > 300) {
            return clean.substring(0, 300) + "...";
        }

        return clean;
    }
}

