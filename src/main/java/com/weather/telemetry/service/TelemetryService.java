package com.weather.telemetry.service;

import com.weather.telemetry.domain.SensorReading;
import com.weather.telemetry.domain.Station;
import com.weather.telemetry.domain.TelemetryBatchIngestedEvent;
import com.weather.telemetry.dto.AlertResponse;
import com.weather.telemetry.dto.BatchIngestResponse;
import com.weather.telemetry.dto.BatchReadingsRequest;
import com.weather.telemetry.dto.ReadingResponse;
import com.weather.telemetry.dto.StationSummaryResponse;
import com.weather.telemetry.exception.ResourceNotFoundException;
import com.weather.telemetry.repository.AlertRepository;
import com.weather.telemetry.repository.SensorReadingRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;

@Service
public class TelemetryService {

    private final StationService stationService;
    private final SensorReadingRepository readingRepository;
    private final AlertRepository alertRepository;
    private final ApplicationEventPublisher eventPublisher;

    public TelemetryService(StationService stationService,
                            SensorReadingRepository readingRepository,
                            AlertRepository alertRepository,
                            ApplicationEventPublisher eventPublisher) {
        this.stationService = stationService;
        this.readingRepository = readingRepository;
        this.alertRepository = alertRepository;
        this.eventPublisher = eventPublisher;
    }

    // Transaction boundary sits here so the batch is persisted atomically before
    // publishing the after-commit event for async alert evaluation.
    @Transactional
    public BatchIngestResponse ingestBatch(String stationCode, BatchReadingsRequest request) {
        Station station = stationService.findEntityByCode(stationCode);
        List<SensorReading> readings = request.readings().stream()
                .map(input -> new SensorReading(
                        station,
                        input.temperatureCelsius(),
                        input.humidityPercent(),
                        input.pressureHpa(),
                        input.recordedAt()
                ))
                .toList();

        readingRepository.saveAll(readings);

        Instant windowStart = readings.stream()
                .map(SensorReading::getRecordedAt)
                .min(Comparator.naturalOrder())
                .orElseThrow();
        Instant windowEnd = readings.stream()
                .map(SensorReading::getRecordedAt)
                .max(Comparator.naturalOrder())
                .orElseThrow();

        eventPublisher.publishEvent(new TelemetryBatchIngestedEvent(station.getId(), windowStart, windowEnd));

        return new BatchIngestResponse(station.getCode(), readings.size(), windowEnd);
    }

    @Transactional(readOnly = true)
    public ReadingResponse getLatestReading(String stationCode) {
        Station station = stationService.findEntityByCode(stationCode);
        SensorReading latest = readingRepository.findTopByStationIdOrderByRecordedAtDesc(station.getId())
                .orElseThrow(() -> new ResourceNotFoundException("No readings found for station: " + stationCode));
        return ReadingResponse.from(latest);
    }

    @Transactional(readOnly = true)
    public List<ReadingResponse> getReadings(String stationCode, Instant from, Instant to, int limit) {
        validateTimeRange(from, to);
        validateLimit(limit);
        Station station = stationService.findEntityByCode(stationCode);
        return readingRepository.findByStationIdAndRecordedAtBetweenOrderByRecordedAtDesc(
                        station.getId(), from, to, PageRequest.of(0, Math.min(limit, 500)))
                .stream()
                .map(ReadingResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public StationSummaryResponse getSummary(String stationCode, Instant from, Instant to) {
        validateTimeRange(from, to);
        Station station = stationService.findEntityByCode(stationCode);
        Object[] row = readingRepository.summarizeWindow(station.getId(), from, to);
        Object[] stats = (row.length > 0 && row[0] instanceof Object[] nested) ? nested : row;
        long count = ((Number) stats[3]).longValue();
        Double avg = count > 0 && stats[0] != null ? ((Number) stats[0]).doubleValue() : null;
        Double min = count > 0 && stats[1] != null ? ((Number) stats[1]).doubleValue() : null;
        Double max = count > 0 && stats[2] != null ? ((Number) stats[2]).doubleValue() : null;
        return new StationSummaryResponse(station.getCode(), from, to, count, avg, min, max);
    }

    @Transactional(readOnly = true)
    public List<AlertResponse> getAlerts(String stationCode, int limit) {
        validateLimit(limit);
        Station station = stationService.findEntityByCode(stationCode);
        return alertRepository.findByStationIdOrderByTriggeredAtDesc(
                        station.getId(), PageRequest.of(0, Math.min(limit, 100)))
                .stream()
                .map(AlertResponse::from)
                .toList();
    }

    private void validateTimeRange(Instant from, Instant to) {
        if (from.isAfter(to)) {
            throw new IllegalArgumentException("from must be before or equal to to");
        }
    }

    private void validateLimit(int limit) {
        if (limit < 1) {
            throw new IllegalArgumentException("limit must be at least 1");
        }
    }
}
