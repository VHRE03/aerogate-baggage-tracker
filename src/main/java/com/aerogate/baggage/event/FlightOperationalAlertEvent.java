package com.aerogate.baggage.event;

import java.time.Instant;

/**
 * Emitted when an operational alert affects a flight (gate change, delay,
 * carousel change, cancellation, ...).
 *
 * <p>Target topic: {@code aerogate.flight.operational-alerts} - message key: {@code flightNumber}
 * (all alerts of one flight stay ordered in the same partition). Produced in
 * Increment 7 with an {@code X-Ops-Center} header.</p>
 *
 * @param eventId      unique event identifier (UUID)
 * @param flightNumber flight affected by the alert
 * @param alertType    GATE_CHANGE, DELAYED, CANCELLED or CAROUSEL_CHANGE
 * @param previousGate gate before the change (nullable)
 * @param newGate      gate after the change (nullable, mandatory for GATE_CHANGE)
 * @param reason       human-readable reason of the alert
 * @param occurredAt   instant when the alert was raised
 */
public record FlightOperationalAlertEvent(
        String eventId,
        String flightNumber,
        String alertType,
        String previousGate,
        String newGate,
        String reason,
        Instant occurredAt) {
}
