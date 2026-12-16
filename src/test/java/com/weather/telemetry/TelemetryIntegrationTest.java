package com.weather.telemetry;

import com.weather.telemetry.domain.AlertType;
import com.weather.telemetry.dto.AlertResponse;
import com.weather.telemetry.dto.BatchIngestResponse;
import com.weather.telemetry.dto.BatchReadingsRequest;
import com.weather.telemetry.dto.CreateStationRequest;
import com.weather.telemetry.dto.ReadingInput;
import com.weather.telemetry.dto.ReadingResponse;
import com.weather.telemetry.dto.StationResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
class TelemetryIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void ingestsBatchPersistsToPostgresAndEvaluatesAlertsAsynchronously() {
        CreateStationRequest stationReq = new CreateStationRequest("ST-INT-01", "Integration Peak", 46.5, 7.9, 2000.0);
        ResponseEntity<StationResponse> createResp = restTemplate.postForEntity(
                "/api/v1/stations", stationReq, StationResponse.class);
        assertThat(createResp.getStatusCode()).isEqualTo(HttpStatus.CREATED);

        ResponseEntity<String> dupResp = restTemplate.postForEntity(
                "/api/v1/stations", stationReq, String.class);
        assertThat(dupResp.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);

        Instant t1 = Instant.parse("2026-12-16T10:00:00Z");
        Instant t2 = Instant.parse("2026-12-16T11:00:00Z");
        BatchReadingsRequest batchReq = new BatchReadingsRequest(List.of(
                new ReadingInput(2.0, 75.0, 1012.0, t1),
                new ReadingInput(-2.0, 88.0, 1007.0, t2)
        ));

        ResponseEntity<BatchIngestResponse> ingestResp = restTemplate.postForEntity(
                "/api/v1/stations/ST-INT-01/readings/batch", batchReq, BatchIngestResponse.class);
        assertThat(ingestResp.getStatusCode()).isEqualTo(HttpStatus.ACCEPTED);
        assertThat(ingestResp.getBody()).isNotNull();
        assertThat(ingestResp.getBody().ingestedCount()).isEqualTo(2);

        ResponseEntity<ReadingResponse> latestResp = restTemplate.getForEntity(
                "/api/v1/stations/ST-INT-01/readings/latest", ReadingResponse.class);
        assertThat(latestResp.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(latestResp.getBody()).isNotNull();
        assertThat(latestResp.getBody().recordedAt()).isEqualTo(t2);

        await().atMost(Duration.ofSeconds(5)).untilAsserted(() -> {
            ResponseEntity<AlertResponse[]> alertsResp = restTemplate.getForEntity(
                    "/api/v1/stations/ST-INT-01/alerts", AlertResponse[].class);
            assertThat(alertsResp.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(alertsResp.getBody()).isNotNull();
            assertThat(alertsResp.getBody())
                    .extracting(AlertResponse::alertType)
                    .containsExactlyInAnyOrder(AlertType.FROST_WARNING, AlertType.RAPID_PRESSURE_DROP);
        });

        ResponseEntity<String> duplicateReadingResp = restTemplate.postForEntity(
                "/api/v1/stations/ST-INT-01/readings/batch", batchReq, String.class);
        assertThat(duplicateReadingResp.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
    }
}
