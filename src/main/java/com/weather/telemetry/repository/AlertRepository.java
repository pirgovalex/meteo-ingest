package com.weather.telemetry.repository;

import com.weather.telemetry.domain.Alert;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AlertRepository extends JpaRepository<Alert, Long> {

    List<Alert> findByStationIdOrderByTriggeredAtDesc(Long stationId, Pageable pageable);
}
