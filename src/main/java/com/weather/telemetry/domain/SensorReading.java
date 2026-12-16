package com.weather.telemetry.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "sensor_readings")
public class SensorReading {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "station_id", nullable = false)
    private Station station;

    @Column(name = "temperature_c", nullable = false)
    private double temperatureCelsius;

    @Column(name = "humidity_pct", nullable = false)
    private double humidityPercent;

    @Column(name = "pressure_hpa", nullable = false)
    private double pressureHpa;

    @Column(name = "recorded_at", nullable = false)
    private Instant recordedAt;

    @Column(name = "ingested_at", nullable = false, updatable = false)
    private Instant ingestedAt;

    protected SensorReading() {
    }

    public SensorReading(Station station,
                         double temperatureCelsius,
                         double humidityPercent,
                         double pressureHpa,
                         Instant recordedAt) {
        if (station == null) {
            throw new IllegalArgumentException("Station is required");
        }
        if (humidityPercent < 0.0 || humidityPercent > 100.0) {
            throw new IllegalArgumentException("Humidity must be between 0 and 100");
        }
        if (pressureHpa <= 0.0) {
            throw new IllegalArgumentException("Pressure must be positive");
        }
        if (recordedAt == null) {
            throw new IllegalArgumentException("Recorded timestamp is required");
        }
        this.station = station;
        this.temperatureCelsius = temperatureCelsius;
        this.humidityPercent = humidityPercent;
        this.pressureHpa = pressureHpa;
        this.recordedAt = recordedAt;
        this.ingestedAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public Station getStation() {
        return station;
    }

    public double getTemperatureCelsius() {
        return temperatureCelsius;
    }

    public double getHumidityPercent() {
        return humidityPercent;
    }

    public double getPressureHpa() {
        return pressureHpa;
    }

    public Instant getRecordedAt() {
        return recordedAt;
    }

    public Instant getIngestedAt() {
        return ingestedAt;
    }
}
