package com.weather.telemetry.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "alerts")
public class Alert {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "station_id", nullable = false)
    private Station station;

    @Enumerated(EnumType.STRING)
    @Column(name = "alert_type", nullable = false, length = 40)
    private AlertType alertType;

    @Column(nullable = false, length = 500)
    private String message;

    @Column(name = "triggered_at", nullable = false)
    private Instant triggeredAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected Alert() {
    }

    public Alert(Station station, AlertType alertType, String message, Instant triggeredAt) {
        if (station == null || alertType == null || message == null || message.isBlank() || triggeredAt == null) {
            throw new IllegalArgumentException("Alert fields must not be null or blank");
        }
        this.station = station;
        this.alertType = alertType;
        this.message = message;
        this.triggeredAt = triggeredAt;
        this.createdAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public Station getStation() {
        return station;
    }

    public AlertType getAlertType() {
        return alertType;
    }

    public String getMessage() {
        return message;
    }

    public Instant getTriggeredAt() {
        return triggeredAt;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
