# Space Exploration Drone Control System

The **High Command Control of the Universe and Planets (HICCUP)** uses this Spring Boot application to manage exploration drones, planets, uranium mining, and one-way hyperspace energy tunnels.

The project follows Clean Code, SOLID, and Domain-Driven Design principles. External certification contracts are isolated from the domain through an anti-corruption layer.

![Overall IT landscape](images/Overall-IT-Landscape.png)

## Features

- Create and generate connected planetary maps.
- Spawn, move, command, and delete exploration drones.
- Mine uranium while enforcing drone capacity and mining fairness.
- Install, relocate, list, and shut down one-way hyperspace energy tunnels.
- Track every command sent to a drone, including failed commands.
- Expose REST endpoints with OpenAPI documentation.
- Persist application data in PostgreSQL.

## Domain model

| Entity | Description |
| --- | --- |
| `Planet` | A regular planet or space station that can contain drones, uranium, neighbours, and tunnel endpoints. |
| `ExplorationDrone` | An autonomous drone that can explore, move, mine, transport, and keep command history. |
| `HyperspaceEnergyTunnel` | A unidirectional connection that transports drones instantly between two different planets. |

### Core rules

- Drones move north, south, east, or west only when a valid neighbouring planet exists.
- A drone cannot exceed its uranium capacity.
- The drone with the lowest uranium load has priority when mining.
- Each entry planet can have at most one hyperspace tunnel.
- Tunnel entry and exit planets must be different.
- Drone names are unique for ASPCR compliance.

## Technology stack

- Java 26
- Spring Boot 4.1.1
- Spring Web, Validation, Actuator, and Data JPA
- PostgreSQL 16
- Gradle 9.4.1 via the Gradle wrapper
- JUnit 5 and Testcontainers
- OpenAPI 3 / Swagger UI

## Prerequisites

- JDK 26
- Docker Desktop (required for PostgreSQL and integration tests)

Check the installed Java version:

```bash
java -version
```

## Run locally

Start PostgreSQL with Docker Compose:

```bash
docker compose up -d
```

Start the Spring Boot application:

```bash
# macOS/Linux
./gradlew bootRun

# Windows
.\gradlew.bat bootRun
```

The API is available at `http://localhost:8080`.

Stop PostgreSQL when finished:

```bash
docker compose down
```

The database uses the following local development configuration:

| Setting | Value |
| --- | --- |
| Database | `exploration_drone_db` |
| Username | `hiccup` |
| Password | `hiccup123` |
| Host port | `5432` |

PostgreSQL data is stored in the `postgres_data` Docker volume. Remove the volume only when a clean database is required:

```bash
docker compose down -v
```

## API documentation

With the application running:

- Swagger UI: [http://localhost:8080/mission-control](http://localhost:8080/mission-control)
- OpenAPI JSON: [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs)
- Actuator endpoints: [http://localhost:8080/actuator](http://localhost:8080/actuator)

## REST API overview

All business endpoints use the `/api/v1` prefix.

### Exploration drones

| Method | Endpoint | Description |
| --- | --- | --- |
| `GET` | `/api/v1/explorationDrones` | List all drones |
| `POST` | `/api/v1/explorationDrones/spawn` | Spawn a drone at a space station |
| `GET` | `/api/v1/explorationDrones/{droneId}` | Get a drone |
| `DELETE` | `/api/v1/explorationDrones/{droneId}` | Delete a drone |
| `POST` | `/api/v1/explorationDrones/{droneId}/commands` | Send a command |
| `GET` | `/api/v1/explorationDrones/{droneId}/commands` | Get command history |
| `DELETE` | `/api/v1/explorationDrones/{droneId}/commands` | Clear command history |

Send a command with:

```json
{
  "commandString": "[spawn,{uuid}]"
}
```

### Planets

| Method | Endpoint | Description |
| --- | --- | --- |
| `GET` | `/api/v1/planets` | List all planets |
| `POST` | `/api/v1/planets` | Create a planet |
| `POST` | `/api/v1/planets/generate/{planetCount}` | Generate a random map |
| `GET` | `/api/v1/planets/map` | Get the HTML map visualization |
| `POST` | `/api/v1/planets/{planetId}/neighbours` | Add a neighbour |
| `POST` | `/api/v1/planets/{planetId}/uraniums` | Add uranium |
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

Install or relocate a tunnel with:

```json
{
  "entryPlanetId": "00000000-0000-0000-0000-000000000001",
  "exitPlanetId": "00000000-0000-0000-0000-000000000002"
}
```

## Development

Run the full test suite:

```bash
# macOS/Linux
./gradlew test

# Windows
.\gradlew.bat test
```

Tests use Testcontainers and therefore require Docker to be running.

Build the application:

```bash
# macOS/Linux
./gradlew clean build

# Windows
.\gradlew.bat clean build
```

## Architecture

![System architecture](images/class-diagram.jpg)

The codebase is organized around domain, application, and API layers. The certification interfaces in the `certification` package and their adapters remain outside the core domain model so external requirements can evolve independently.

## License

All rights reserved by the author, **Abolfazl Heidari**.
