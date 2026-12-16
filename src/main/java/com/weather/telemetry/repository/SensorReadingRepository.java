package com.weather.telemetry.repository;

import com.weather.telemetry.domain.SensorReading;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface SensorReadingRepository extends JpaRepository<SensorReading, Long> {

    Optional<SensorReading> findTopByStationIdOrderByRecordedAtDesc(Long stationId);

    List<SensorReading> findByStationIdAndRecordedAtBetweenOrderByRecordedAtDesc(
            Long stationId, Instant from, Instant to, Pageable pageable);

    List<SensorReading> findByStationIdAndRecordedAtGreaterThanEqualOrderByRecordedAtDesc(
            Long stationId, Instant since);

    @Query("""
            SELECT AVG(r.temperatureCelsius), MIN(r.temperatureCelsius), MAX(r.temperatureCelsius), COUNT(r)
            FROM SensorReading r
            WHERE r.station.id = :stationId
              AND r.recordedAt BETWEEN :from AND :to
            """)
    Object[] summarizeWindow(@Param("stationId") Long stationId,
                           @Param("from") Instant from,
                           @Param("to") Instant to);
}
