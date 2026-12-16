package com.weather.telemetry.controller;

import com.weather.telemetry.dto.AlertResponse;
import com.weather.telemetry.dto.BatchIngestResponse;
import com.weather.telemetry.dto.BatchReadingsRequest;
import com.weather.telemetry.dto.ReadingResponse;
import com.weather.telemetry.dto.StationSummaryResponse;
import com.weather.telemetry.service.TelemetryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/v1/stations/{stationCode}")
public class TelemetryController {

    private final TelemetryService telemetryService;

    public TelemetryController(TelemetryService telemetryService) {
        this.telemetryService = telemetryService;
    }

    @PostMapping("/readings/batch")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public BatchIngestResponse ingestBatch(@PathVariable String stationCode,
                                           @Valid @RequestBody BatchReadingsRequest request) {
        return telemetryService.ingestBatch(stationCode, request);
    }

    @GetMapping("/readings/latest")
    public ReadingResponse getLatestReading(@PathVariable String stationCode) {
        return telemetryService.getLatestReading(stationCode);
    }

    @GetMapping("/readings")
    public List<ReadingResponse> getReadings(@PathVariable String stationCode,
                                             @RequestParam Instant from,
                                             @RequestParam Instant to,
                                             @RequestParam(defaultValue = "100") int limit) {
        return telemetryService.getReadings(stationCode, from, to, limit);
    }

    @GetMapping("/summary")
    public StationSummaryResponse getSummary(@PathVariable String stationCode,
                                             @RequestParam Instant from,
                                             @RequestParam Instant to) {
        return telemetryService.getSummary(stationCode, from, to);
    }

    @GetMapping("/alerts")
    public List<AlertResponse> getAlerts(@PathVariable String stationCode,
                                         @RequestParam(defaultValue = "50") int limit) {
        return telemetryService.getAlerts(stationCode, limit);
    }
}
