package com.weather.telemetry.service;

import com.weather.telemetry.domain.Station;
import com.weather.telemetry.domain.TelemetryBatchIngestedEvent;
import com.weather.telemetry.dto.BatchIngestResponse;
import com.weather.telemetry.dto.BatchReadingsRequest;
import com.weather.telemetry.dto.ReadingInput;
import com.weather.telemetry.exception.ResourceNotFoundException;
import com.weather.telemetry.repository.AlertRepository;
import com.weather.telemetry.repository.SensorReadingRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TelemetryServiceTest {

    @Mock
    private StationService stationService;
    @Mock
    private SensorReadingRepository readingRepository;
    @Mock
    private AlertRepository alertRepository;
    @Mock
    private ApplicationEventPublisher eventPublisher;

    @InjectMocks
    private TelemetryService telemetryService;

    @Test
    void ingestBatchSavesReadingsAndPublishesEvent() {
        Station station = new Station("ST-01", "Alpine", 46.5, 7.9, 1500.0);
        when(stationService.findEntityByCode("ST-01")).thenReturn(station);

        Instant t1 = Instant.parse("2026-12-16T10:00:00Z");
        Instant t2 = Instant.parse("2026-12-16T11:00:00Z");
        BatchReadingsRequest request = new BatchReadingsRequest(List.of(
                new ReadingInput(1.0, 80.0, 1012.0, t1),
                new ReadingInput(-1.0, 85.0, 1008.0, t2)
        ));

        BatchIngestResponse response = telemetryService.ingestBatch("ST-01", request);

        assertThat(response.stationCode()).isEqualTo("ST-01");
        assertThat(response.ingestedCount()).isEqualTo(2);
        assertThat(response.latestRecordedAt()).isEqualTo(t2);

        verify(readingRepository).saveAll(anyList());
        ArgumentCaptor<TelemetryBatchIngestedEvent> eventCaptor =
                ArgumentCaptor.forClass(TelemetryBatchIngestedEvent.class);
        verify(eventPublisher).publishEvent(eventCaptor.capture());
        assertThat(eventCaptor.getValue().windowStart()).isEqualTo(t1);
        assertThat(eventCaptor.getValue().windowEnd()).isEqualTo(t2);
    }

    @Test
    void ingestBatchThrowsWhenStationNotFound() {
        when(stationService.findEntityByCode("UNKNOWN"))
                .thenThrow(new ResourceNotFoundException("Station not found: UNKNOWN"));

        BatchReadingsRequest request = new BatchReadingsRequest(List.of(
                new ReadingInput(1.0, 80.0, 1012.0, Instant.parse("2026-12-16T10:00:00Z"))
        ));

        assertThatThrownBy(() -> telemetryService.ingestBatch("UNKNOWN", request))
                .isInstanceOf(ResourceNotFoundException.class);
        verifyNoInteractions(readingRepository, eventPublisher);
    }

    @Test
    void getReadingsRejectsReversedTimeRange() {
        Instant from = Instant.parse("2026-12-16T11:00:00Z");
        Instant to = Instant.parse("2026-12-16T10:00:00Z");

        assertThatThrownBy(() -> telemetryService.getReadings("ST-01", from, to, 10))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("from must be before or equal to to");
        verifyNoInteractions(stationService, readingRepository);
    }

    @Test
    void getSummaryRejectsReversedTimeRange() {
        Instant from = Instant.parse("2026-12-16T11:00:00Z");
        Instant to = Instant.parse("2026-12-16T10:00:00Z");

        assertThatThrownBy(() -> telemetryService.getSummary("ST-01", from, to))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("from must be before or equal to to");
        verifyNoInteractions(stationService, readingRepository);
    }

    @Test
    void getReadingsRejectsNonpositiveLimit() {
        Instant from = Instant.parse("2026-12-16T10:00:00Z");
        Instant to = Instant.parse("2026-12-16T11:00:00Z");

        assertThatThrownBy(() -> telemetryService.getReadings("ST-01", from, to, 0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("limit must be at least 1");
        verifyNoInteractions(stationService, readingRepository);
    }

    @Test
    void getAlertsRejectsNonpositiveLimit() {
        assertThatThrownBy(() -> telemetryService.getAlerts("ST-01", -1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("limit must be at least 1");
        verifyNoInteractions(stationService, alertRepository);
    }
}
