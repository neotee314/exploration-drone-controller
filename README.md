# Space Exploration Drone Control System

This Spring Boot service provides a REST API for exploring a connected planetary map with autonomous drones. It supports uranium mining and one-way hyperspace energy tunnels, and persists application data in PostgreSQL.

![Overall IT landscape](images/Overall-IT-Landscape.png)

## Features

- Create planets and generate connected maps with a space station.
- Spawn drones at a space station, explore, move, return home, and travel through tunnels.
- Mine and carry uranium, with capacity limits and mining priority based on the drones' current loads.
- Install, relocate, list, and shut down one-way hyperspace energy tunnels.
- Review and clear each drone's command history.
- Explore the REST API through generated OpenAPI documentation and Swagger UI.

## Domain rules

- Drones move north, south, east, or west only when a neighbouring planet exists in that direction.
- A newly created drone has a uranium capacity of 20 units; its load cannot exceed that capacity.
- On a planet, the drone with the lowest uranium load has priority to mine.
- A planet can be the entry point of at most one tunnel. Tunnel entry and exit planets must be different.
- Tunnels are directional: a drone can use a tunnel from its entry planet to its exit planet.

## Technology

- Java 25 toolchain
- Spring Boot 4.1.1 (Web, Validation, Actuator, and Data JPA)
- PostgreSQL 16
- Gradle 9.4.1 via the Gradle wrapper
- JUnit and Testcontainers
- Springdoc OpenAPI / Swagger UI

## Prerequisites

- JDK 25
- Docker (for the local PostgreSQL container and Testcontainers-based tests)

Check the installed Java version:

```text
java -version
```

## Run locally

Start PostgreSQL 16. The named volume preserves its data when the container stops:

```text
docker run --name exploration-drone-db -e POSTGRES_DB=exploration_drone_db -e POSTGRES_USER=hiccup -e POSTGRES_PASSWORD=hiccup123 -p 5432:5432 -v exploration_drone_postgres_data:/var/lib/postgresql/data -d postgres:16-alpine
```

Start the application from the project root:

```bash
# macOS/Linux
./gradlew bootRun

# Windows PowerShell
.\gradlew.bat bootRun
```

The API is available at `http://localhost:8080`. The default database connection and credentials are configured in `src/main/resources/application.yml` for local development; override the Spring datasource settings for other environments. Do not use the example credentials in production.

Stop and restart the database container with `docker stop exploration-drone-db` and `docker start exploration-drone-db`.

### Build and run the Docker image

Build the image:

```text
docker build -t exploration-drone-controller .
```

To run the application in Docker with PostgreSQL, place both containers on the same Docker network and point the application at the database container by name. For example, with the database container above:

```text
docker network create exploration-drone-network
docker network connect exploration-drone-network exploration-drone-db
docker run --name exploration-drone-app --network exploration-drone-network -p 8080:8080 -e SPRING_DATASOURCE_URL=jdbc:postgresql://exploration-drone-db:5432/exploration_drone_db -e SPRING_DATASOURCE_USERNAME=hiccup -e SPRING_DATASOURCE_PASSWORD=hiccup123 exploration-drone-controller
```

## API documentation

With the application running:

- Swagger UI: [http://localhost:8080/mission-control](http://localhost:8080/mission-control)
- OpenAPI JSON: [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs)
- Health check: [http://localhost:8080/actuator/health](http://localhost:8080/actuator/health)

## REST API overview

All business endpoints use the `/api/v1` prefix.

### Exploration drones

| Method | Endpoint | Description |
| --- | --- | --- |
| `GET` | `/api/v1/explorationDrones` | List all drones |
| `POST` | `/api/v1/explorationDrones/spawn` | Spawn a drone at a space station |
| `GET` | `/api/v1/explorationDrones/{droneId}` | Get a drone by ID |
| `DELETE` | `/api/v1/explorationDrones/{droneId}` | Delete a drone |
| `POST` | `/api/v1/explorationDrones/{droneId}/commands` | Send a command |
| `GET` | `/api/v1/explorationDrones/{droneId}/commands` | Get command history |
| `DELETE` | `/api/v1/explorationDrones/{droneId}/commands` | Clear command history |

Send a command as a bare command name; the API associates it with the drone ID in the URL:

```http
POST /api/v1/explorationDrones/{droneId}/commands
Content-Type: application/json
```

```json
{
  "commandString": "north"
}
```

Supported command names are `north`, `south`, `east`, `west`, `explore`, `gohome`, `transport`, and `mine`.

### Planets

| Method | Endpoint | Description |
| --- | --- | --- |
| `GET` | `/api/v1/planets` | List all planets |
| `POST` | `/api/v1/planets` | Create a planet |
| `POST` | `/api/v1/planets/generate/{planetCount}` | Generate a random map |
| `POST` | `/api/v1/planets/{planetId}/neighbours` | Add a neighbour in a direction |
| `POST` | `/api/v1/planets/{planetId}/uraniums` | Add uranium to a planet |
| `POST` | `/api/v1/planets/reset` | Reset all planets |

### Hyperspace energy tunnels

| Method | Endpoint | Description |
| --- | --- | --- |
| `POST` | `/api/v1/hyperspaceenergytunnels` | Install a tunnel |
| `GET` | `/api/v1/hyperspaceenergytunnels` | List all tunnels |
| `GET` | `/api/v1/hyperspaceenergytunnels/{tunnelId}` | Get tunnel details |
| `PUT` | `/api/v1/hyperspaceenergytunnels/{tunnelId}/relocate` | Relocate a tunnel |
| `DELETE` | `/api/v1/hyperspaceenergytunnels/{tunnelId}/shutdown` | Shut down a tunnel |
| `DELETE` | `/api/v1/hyperspaceenergytunnels` | Delete all tunnels |

Install or relocate a tunnel with planet IDs from the API:

```json
{
  "entryPlanetId": "00000000-0000-0000-0000-000000000001",
  "exitPlanetId": "00000000-0000-0000-0000-000000000002"
}
```

## Development

Run the test suite (Docker must be running for Testcontainers):

```bash
# macOS/Linux
./gradlew test

# Windows PowerShell
.\gradlew.bat test
```

Build the application:

```bash
# macOS/Linux
./gradlew clean build

# Windows PowerShell
.\gradlew.bat clean build
```

The Dockerfile builds the Spring Boot application and packages it as `app.jar`.

## Architecture

![System architecture](images/class-diagram.jpg)

The code is organized by feature (`explorationdrone`, `planet`, and `hyperspaceenergytunnel`), with API, application, and domain components. Shared domain primitives, persistence repositories, and certification interfaces support these feature areas.

## License

All rights reserved by the author, **Abolfazl Heidari**.
