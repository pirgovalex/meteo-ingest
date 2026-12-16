package com.weather.telemetry.service;

import com.weather.telemetry.domain.Alert;
import com.weather.telemetry.domain.SensorReading;
import com.weather.telemetry.domain.Station;
import com.weather.telemetry.domain.TelemetryBatchIngestedEvent;
import com.weather.telemetry.repository.AlertRepository;
import com.weather.telemetry.repository.SensorReadingRepository;
import com.weather.telemetry.repository.StationRepository;
import com.weather.telemetry.service.rule.AlertRule;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
public class AlertEvaluationService {

    private static final Duration LOOKBACK_WINDOW = Duration.ofHours(3);

    private final StationRepository stationRepository;
    private final SensorReadingRepository readingRepository;
    private final AlertRepository alertRepository;
    private final List<AlertRule> alertRules;

    public AlertEvaluationService(StationRepository stationRepository,
                                  SensorReadingRepository readingRepository,
                                  AlertRepository alertRepository,
                                  List<AlertRule> alertRules) {
        this.stationRepository = stationRepository;
        this.readingRepository = readingRepository;
        this.alertRepository = alertRepository;
        this.alertRules = alertRules;
    }

    @Async("alertExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void onBatchIngested(TelemetryBatchIngestedEvent event) {
        Station station = stationRepository.findById(event.stationId()).orElse(null);
        if (station == null) {
            return;
        }
        Instant since = event.windowEnd().minus(LOOKBACK_WINDOW);
        List<SensorReading> recentReadings = readingRepository
                .findByStationIdAndRecordedAtGreaterThanEqualOrderByRecordedAtDesc(station.getId(), since);

        List<Alert> triggered = alertRules.stream()
                .map(rule -> rule.evaluate(station, recentReadings))
                .flatMap(Optional::stream)
                .toList();

        if (!triggered.isEmpty()) {
            alertRepository.saveAll(triggered);
        }
    }
}
