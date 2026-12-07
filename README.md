# RouteX – Smart Map Navigation System

A Java-based desktop map navigation application that uses OpenStreetMap road data and graph algorithms to calculate routes between geographic coordinates.

## Project Overview

RouteX is designed to demonstrate how Data Structures and Algorithms can be applied to real-world navigation problems.

The application uses Java Swing for its desktop interface, OpenStreetMap for map visualization, and Dijkstra's algorithm for shortest-path calculation.

## Features

- Interactive OpenStreetMap visualization
- Source and destination coordinate input
- OpenStreetMap road-network data loading
- Graph-based road representation
- Dijkstra shortest-path algorithm
- Route distance calculation
- Estimated travel time
- Alternative route generation
- Turn instruction generation
- MySQL route history management

## Technologies Used

| Technology | Purpose |
|---|---|
| Java 23 | Core application |
| Java Swing | Desktop GUI |
| Maven | Dependency management |
| JMapViewer | Map visualization |
| OpenStreetMap | Geographic road data |
| Overpass API | Road-network retrieval |
| Jackson | JSON parsing |
| MySQL | Route history storage |
| JDBC | Database connectivity |

## Algorithms and Data Structures

- Graph using adjacency lists
- Dijkstra's shortest-path algorithm
- PriorityQueue
- Breadth-First Search (BFS)
- Depth-First Search (DFS)
- Haversine distance calculation

## Database Setup

1. Install and start MySQL Server.
2. Create a database named `routex_db`.
3. Execute the SQL script in `database/routex_schema.sql`.
4. Configure the database credentials using environment variables.

Required environment variables:

- `ROUTEX_DB_URL`
- `ROUTEX_DB_USER`
- `ROUTEX_DB_PASSWORD`

## Run the Project

Compile:

```bash
mvn clean compile
```

Run:

```bash
mvn exec:java "-Dexec.mainClass=com.routex.RouteMapTest"
```

## Project Learning Outcomes

- Practical implementation of graph algorithms
- Working with geographic coordinates
- Integrating external APIs
- Java Swing application development
- MySQL and JDBC integration
- Maven project management

## Current Limitations

- Route distance is based on geographic edge distances.
- Estimated travel time uses an average-speed assumption.
- Turn instructions are approximate geometric directions.
- Live traffic and advanced driving restrictions are not implemented.

## Author

Diya Manoj Bokade

Computer Science and Engineering

YCCE

---

**RouteX – Smart Map Navigation System**
