package com.weather.telemetry.controller;

import com.weather.telemetry.dto.CreateStationRequest;
import com.weather.telemetry.dto.StationResponse;
import com.weather.telemetry.service.StationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/stations")
public class StationController {

    private final StationService stationService;

    public StationController(StationService stationService) {
        this.stationService = stationService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public StationResponse createStation(@Valid @RequestBody CreateStationRequest request) {
        return stationService.create(request);
    }

    @GetMapping
    public List<StationResponse> listStations() {
        return stationService.listAll();
    }
}
