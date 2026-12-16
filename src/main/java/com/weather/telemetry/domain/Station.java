package com.weather.telemetry.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "stations")
public class Station {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 64)
    private String code;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(nullable = false)
    private double latitude;

    @Column(nullable = false)
    private double longitude;

    @Column(name = "elevation_m", nullable = false)
    private double elevationMeters;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected Station() {
    }

    public Station(String code, String name, double latitude, double longitude, double elevationMeters) {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("Station code must not be blank");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Station name must not be blank");
        }
        if (latitude < -90.0 || latitude > 90.0) {
            throw new IllegalArgumentException("Latitude must be between -90 and 90");
        }
        if (longitude < -180.0 || longitude > 180.0) {
            throw new IllegalArgumentException("Longitude must be between -180 and 180");
        }
        this.code = code.trim();
        this.name = name.trim();
        this.latitude = latitude;
        this.longitude = longitude;
        this.elevationMeters = elevationMeters;
        this.createdAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public double getElevationMeters() {
        return elevationMeters;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
