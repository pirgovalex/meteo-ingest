# Weather Station Telemetry & Alert Engine

A Spring Boot service that ingests batches of weather station sensor readings, stores them transactionally in PostgreSQL, and evaluates meteorological alert rules asynchronously after commit.

## Running Locally

Start PostgreSQL and the application with Docker Compose:

```bash
docker compose up --build
```

The API is available at `http://localhost:8080`, and Swagger UI is at `http://localhost:8080/swagger-ui.html`.

To run tests locally (requires Docker for Testcontainers):

```bash
mvn test
```

## Key Design Decisions

- **Sync vs. Async Boundary**: `POST /api/v1/stations/{code}/readings/batch` persists the batch inside a single `@Transactional` boundary and returns `202 Accepted` immediately. Alert evaluation (`AlertEvaluationService`) is triggered via `@TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)` and `@Async("alertExecutor")` so stations never wait on rule evaluation and async workers never read uncommitted data.
- **Pluggable Alert Rules**: `AlertRule` implementations (`FrostWarningRule`, `RapidPressureDropRule`) are injected as `List<AlertRule>` into `AlertEvaluationService`, keeping rule evaluation extensible without `if/else` chains.
- **PostgreSQL Indexing**: `sensor_readings` has a composite index on `(station_id, recorded_at DESC)` and a unique constraint on `(station_id, recorded_at)` to serve latest-per-station lookups and time-window aggregations without full-table sorts, while preventing duplicate readings on retries.
- **Error Handling**: `GlobalExceptionHandler` maps domain and validation errors to RFC 7807 `ProblemDetail` responses (`400`, `404`, `409`, `500`).

## Sample Requests

Register a station:

```bash
curl -X POST http://localhost:8080/api/v1/stations \
  -H "Content-Type: application/json" \
  -d '{"code":"ST-ALP-01","name":"Alpine Ridge","latitude":46.54,"longitude":7.98,"elevationMeters":2100}'
```

Ingest a batch of readings:

```bash
curl -X POST http://localhost:8080/api/v1/stations/ST-ALP-01/readings/batch \
  -H "Content-Type: application/json" \
  -d '{"readings":[{"temperatureCelsius":-1.5,"humidityPercent":88.0,"pressureHpa":1007.5,"recordedAt":"2026-12-16T11:00:00Z"}]}'
```

Fetch alerts:

```bash
curl http://localhost:8080/api/v1/stations/ST-ALP-01/alerts
```
