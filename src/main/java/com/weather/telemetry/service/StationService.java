package com.weather.telemetry.service;

import com.weather.telemetry.domain.Station;
import com.weather.telemetry.dto.CreateStationRequest;
import com.weather.telemetry.dto.StationResponse;
import com.weather.telemetry.exception.DuplicateStationException;
import com.weather.telemetry.exception.ResourceNotFoundException;
import com.weather.telemetry.repository.StationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class StationService {

    private final StationRepository stationRepository;

    public StationService(StationRepository stationRepository) {
        this.stationRepository = stationRepository;
    }

    @Transactional
    public StationResponse create(CreateStationRequest request) {
        if (stationRepository.existsByCode(request.code().trim())) {
            throw new DuplicateStationException("Station already exists with code: " + request.code());
        }
        Station station = new Station(
                request.code(),
                request.name(),
                request.latitude(),
                request.longitude(),
                request.elevationMeters()
        );
        return StationResponse.from(stationRepository.save(station));
    }

    @Transactional(readOnly = true)
    public List<StationResponse> listAll() {
        return stationRepository.findAllByOrderByCodeAsc().stream()
                .map(StationResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public Station findEntityByCode(String code) {
        return stationRepository.findByCode(code)
                .orElseThrow(() -> new ResourceNotFoundException("Station not found: " + code));
    }
}
