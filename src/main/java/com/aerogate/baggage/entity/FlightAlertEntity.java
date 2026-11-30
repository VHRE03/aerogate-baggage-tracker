package com.aerogate.baggage.entity;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Operational alert emitted for a flight (gate change, delay, carousel change, ...).
 */
@Entity
@Table(name = "flight_alerts")
public class FlightAlertEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Public unique alert identifier, e.g. ALT-3f2c... */
    @Column(name = "alert_id", nullable = false, unique = true, length = 40)
    private String alertId;

    @Column(name = "flight_number", nullable = false, length = 10)
    private String flightNumber;

    /** Alert type, e.g. GATE_CHANGE, DELAYED, CANCELLED, CAROUSEL_CHANGE. */
    @Column(name = "alert_type", nullable = false, length = 40)
    private String alertType;

    /** Gate before the change (only meaningful for GATE_CHANGE). */
    @Column(name = "previous_gate", length = 8)
    private String previousGate;

    /** Gate after the change (only meaningful for GATE_CHANGE). */
    @Column(name = "new_gate", length = 8)
    private String newGate;

    /** Human-readable reason for the alert. */
    @Column(length = 255)
    private String reason;

    @Column(name = "occurred_at", nullable = false)
    private Instant occurredAt;

    public FlightAlertEntity() {
        // Required by JPA.
    }

    public FlightAlertEntity(String alertId, String flightNumber, String alertType,
                             String previousGate, String newGate, String reason, Instant occurredAt) {
        this.alertId = alertId;
        this.flightNumber = flightNumber;
        this.alertType = alertType;
        this.previousGate = previousGate;
        this.newGate = newGate;
        this.reason = reason;
        this.occurredAt = occurredAt;
    }

    public Long getId() {
        return id;
    }

    public String getAlertId() {
        return alertId;
    }

    public void setAlertId(String alertId) {
        this.alertId = alertId;
    }

    public String getFlightNumber() {
        return flightNumber;
    }

    public void setFlightNumber(String flightNumber) {
        this.flightNumber = flightNumber;
    }

    public String getAlertType() {
        return alertType;
    }

    public void setAlertType(String alertType) {
        this.alertType = alertType;
    }

    public String getPreviousGate() {
        return previousGate;
    }

    public void setPreviousGate(String previousGate) {
        this.previousGate = previousGate;
    }

    public String getNewGate() {
        return newGate;
    }

    public void setNewGate(String newGate) {
        this.newGate = newGate;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public Instant getOccurredAt() {
        return occurredAt;
    }

    public void setOccurredAt(Instant occurredAt) {
        this.occurredAt = occurredAt;
    }
}
